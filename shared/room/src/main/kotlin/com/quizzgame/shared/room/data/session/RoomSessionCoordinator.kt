package com.quizzgame.shared.room.data.session

import com.quizzgame.core.coroutines.DispatcherProvider
import com.quizzgame.core.error.failure.AppFailure
import com.quizzgame.core.error.failure.StorageKind
import com.quizzgame.core.session.lifecycle.SessionState
import com.quizzgame.shared.room.data.api.AcquiredRoom
import com.quizzgame.shared.room.data.api.RoomRemoteDataSource
import com.quizzgame.shared.room.data.command.ROOM_VERSION_CONFLICTS
import com.quizzgame.shared.room.data.command.RoomCommands
import com.quizzgame.shared.room.data.command.endsMembership
import com.quizzgame.shared.room.data.storage.RoomCredentialStore
import com.quizzgame.shared.room.data.storage.StoredRoom
import com.quizzgame.shared.room.data.stream.RoomConnectionLoop
import com.quizzgame.shared.room.data.stream.RoomConnectionObserver
import com.quizzgame.shared.room.data.stream.RoomStreamConnector
import com.quizzgame.shared.room.data.stream.RoomStreamEvent
import com.quizzgame.shared.room.domain.entity.command.RoomCommand
import com.quizzgame.shared.room.domain.entity.result.RoomFailure
import com.quizzgame.shared.room.domain.entity.result.RoomFailureReason
import com.quizzgame.shared.room.domain.entity.result.RoomResult
import com.quizzgame.shared.room.domain.entity.session.ParticipantId
import com.quizzgame.shared.room.domain.entity.session.RoomId
import com.quizzgame.shared.room.domain.entity.session.RoomSession
import com.quizzgame.shared.room.domain.entity.session.RoomStreamState
import com.quizzgame.shared.room.domain.entity.snapshot.RoomSnapshot
import com.quizzgame.shared.room.domain.repository.RoomAccountState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.IOException
import java.time.Duration
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.toKotlinDuration

@Singleton
internal class RoomSessionCoordinator @Inject constructor(
    private val store: RoomCredentialStore,
    remote: RoomRemoteDataSource,
    connector: RoomStreamConnector,
    accounts: RoomAccountState,
    dispatchers: DispatcherProvider,
) {

    private val scope = CoroutineScope(SupervisorJob() + dispatchers.io)
    private val accountState = accounts.state()
    private val mutations = Mutex()
    private val lock = Mutex()
    private val mutableSession = MutableStateFlow<RoomSession?>(null)
    private val gamePublication = RoomGamePublication()
    private val connection = RoomConnectionLoop(remote::snapshot, connector::observe)
    private var expiration: Job? = null
    private var room: ActiveRoom? = null
        set(value) {
            field = value
            expiration?.cancel()
            expiration = value?.let { current ->
                scope.launch {
                    val ttl = Duration.between(Instant.now(), current.saved.credential.expiresAt)
                    delay(ttl.toKotlinDuration())
                    lock.withLock {
                        if (room === current) end(current, RoomFailureReason.EXPIRED)
                    }
                }
            }
            mutableSession.value = value?.saved?.session
            gamePublication.invalidate()
            gamePublication.publish(room)
        }
    private var hydrated = false
    private var stream: Job? = null
    private var connectionEpoch = 0L
    private val commands = RoomCommands(remote)

    val session = mutableSession.asStateFlow()
    val gameRoom = gamePublication.state
    val foreground = RoomForegroundLease(scope, lock, accountState, onAcquire = {
        when (val result = restoreLocked()) {
            is RoomResult.Failed -> gamePublication.fail(result)
            is RoomResult.Success -> {
                gamePublication.publish(room)
                room?.let(::startConnection)
            }
        }
    }, onRelease = {
        val current = room
        if (current == null || current.attendance == 0) {
            stopConnection()
            current?.updateConnectionState(RoomStreamState.Reconnecting(current.snapshot))
            gamePublication.publish(room)
        }
    }, onReconnect = { active ->
        val current = room
        if (current == null) {
            when (val result = restoreLocked()) {
                is RoomResult.Failed -> gamePublication.fail(result)
                is RoomResult.Success -> room?.takeIf { active }?.let(::startConnection)
            }
        } else {
            stopConnection()
            current.updateConnectionState(RoomStreamState.Reconnecting(current.snapshot))
            gamePublication.publish(room)
            if (active || current.attendance > 0) startConnection(current)
        }
    })
    val gameAdmission = RoomGameAdmission(lock, accountState, gamePublication, { room }, ::end)

    init {
        scope.launch {
            accountState.collect {
                lock.withLock {
                    val current = room ?: return@withLock
                    val owner = current.saved.accountGeneration
                    if (owner != null && accountState.value.conflictsWith(owner)) {
                        end(current, RoomFailureReason.ACCOUNT_CHANGED)
                    }
                }
            }
        }
    }

    suspend fun restore(): RoomResult<RoomSession?> = lock.withLock { restoreLocked() }

    private suspend fun restoreLocked(): RoomResult<RoomSession?> =
        try {
            if (!hydrated) {
                val saved = store.load()
                if (saved != null && saved.invalidReason(accountState.value) == null) {
                    room = ActiveRoom(saved, null)
                } else if (saved != null) store.clear()
                hydrated = true
            }
            val current = room
            current?.saved?.invalidReason(accountState.value)?.let { end(current, it) }
            RoomResult.Success(room?.saved?.session)
        } catch (_: IOException) {
            storageFailure(StorageKind.READ)
        }

    suspend fun enterLobby(id: RoomId): RoomResult<RoomLobbySubscription> = lock.withLock {
        val restored = restoreLocked()
        if (restored is RoomResult.Failed) return@withLock restored
        val current = room?.takeIf { it.saved.id == id } ?: return@withLock expiredRoom()
        current.attendance++
        startConnection(current)
        RoomResult.Success(current.subscription)
    }

    suspend fun exitLobby(subscription: RoomLobbySubscription) = lock.withLock {
        val current = room?.takeIf { it.subscription === subscription } ?: return@withLock
        current.attendance--
        if (current.attendance == 0 && !foreground.held) {
            stopConnection()
            current.updateConnectionState(RoomStreamState.Reconnecting(current.snapshot))
            gamePublication.publish(room)
        }
    }

    internal suspend fun persist(acquired: AcquiredRoom): RoomResult<RoomSession> = withContext(NonCancellable) {
        lock.withLock {
            val saved = acquired.room
            saved.invalidReason(accountState.value)?.let { return@withLock endedRoom(it) }
            try {
                store.save(saved)
                val invalid = saved.invalidReason(accountState.value)
                if (invalid == null) {
                    room = ActiveRoom(saved, acquired.snapshot)
                    if (foreground.active) room?.let(::startConnection)
                    RoomResult.Success(saved.session)
                } else {
                    store.clear()
                    endedRoom(invalid)
                }
            } catch (_: IOException) {
                storageFailure(StorageKind.WRITE)
            }
        }
    }

    private fun startConnection(current: ActiveRoom) {
        if (stream?.isActive == true) return
        val epoch = ++connectionEpoch
        val reconcileFirst = current.state.value != RoomStreamState.Connecting || current.snapshot == null
        val observer = object : RoomConnectionObserver {
            private fun currentConnection(): Boolean =
                room === current && connectionEpoch == epoch && current.isValid(accountState.value)

            override suspend fun lastSnapshot(): RoomSnapshot? = lock.withLock {
                current.snapshot.takeIf { currentConnection() }
            }

            override suspend fun lastVersion(): Long = lock.withLock { current.latestVersion }

            override suspend fun publish(value: RoomSnapshot, connected: Boolean) {
                lock.withLock {
                    if (currentConnection()) {
                        current.applySnapshot(value, connected)?.let { end(current, it) }
                        if (room === current) gamePublication.publish(room)
                    }
                }
            }

            override suspend fun started(event: RoomStreamEvent.Started) = lock.withLock {
                if (currentConnection()) {
                    current.applyStarted(event)
                    gamePublication.publish(room)
                }
            }

            override suspend fun game(event: RoomStreamEvent.Game) = lock.withLock {
                if (currentConnection() && current.applyGame(event)) gamePublication.publish(room)
            }

            override suspend fun update(state: RoomStreamState) = lock.withLock {
                if (currentConnection()) {
                    gamePublication.invalidate()
                    current.frame = null
                    current.updateConnectionState(state)
                    gamePublication.publish(room)
                }
            }

            override suspend fun end(reason: RoomFailureReason, version: Long?): Boolean = lock.withLock {
                if (room !== current || connectionEpoch != epoch) return@withLock true
                if (version != null && version < current.latestVersion) return@withLock false
                end(current, reason)
                true
            }
        }
        stream = scope.launch { connection.run(current.saved, observer, reconcileFirst) }
    }

    suspend fun sendCommand(id: RoomId, command: RoomCommand): RoomResult<Unit> = mutations.withLock {
        val (admitted, snapshot) = lock.withLock admission@{
            val current = room?.takeIf { it.saved.id == id && it.isValid(accountState.value) } ?: return@admission null
            current to current.commandSnapshot(command)
        } ?: return@withLock expiredRoom()
        val isCurrent: suspend () -> Boolean = {
            lock.withLock { admitted === room && admitted.isValid(accountState.value) }
        }
        val result = commands.run(admitted.saved, snapshot, command, isCurrent)
        val reconciled = if (result is RoomResult.Failed) {
            commands.reconcileExit(admitted.saved, command, result.failure, isCurrent)
        } else {
            null
        }
        lock.withLock commit@{
            if (admitted !== room || !admitted.isValid(accountState.value)) {
                return@commit closedCommandResult(command, admitted.state.value)
            }
            admitted.applyExitSnapshot(reconciled)?.let { end(admitted, it) }
            if (admitted !== room) return@commit closedCommandResult(command, admitted.state.value)
            applyCommandResult(admitted, command, result)
        }
    }

    private suspend fun applyCommandResult(
        admitted: ActiveRoom,
        command: RoomCommand,
        result: RoomResult<RoomSnapshot?>,
    ): RoomResult<Unit> = when (result) {
        is RoomResult.Failed -> when {
            result.failure.terminal -> {
                end(admitted, requireNotNull(result.failure.reason))
                if (command.endsMembership()) closedCommandResult(command, admitted.state.value) else result
            }
            !command.endsMembership() && result.failure.reason in ROOM_VERSION_CONFLICTS -> {
                stopConnection()
                admitted.updateConnectionState(RoomStreamState.Reconnecting(admitted.snapshot))
                gamePublication.publish(room)
                if (foreground.active || admitted.attendance > 0) startConnection(admitted)
                result
            }
            else -> result
        }

        is RoomResult.Success -> {
            when (command) {
                RoomCommand.Close, RoomCommand.Leave -> {
                    end(admitted, RoomFailureReason.CLOSED)
                    closedCommandResult(command, admitted.state.value)
                }
                else -> {
                    val reason = result.value?.let {
                        admitted.applySnapshot(it, admitted.connected, provisional = command is RoomCommand.Start)
                    }
                    if (reason != null) end(admitted, reason) else gamePublication.publish(room)
                    RoomResult.Success(Unit)
                }
            }
        }
    }

    private suspend fun end(current: ActiveRoom, reason: RoomFailureReason) = withContext(NonCancellable) {
        commands.cancel()
        room = null
        stopConnection()
        current.state.value = try {
            store.clear()
            RoomStreamState.Ended(current.saved.id, reason)
        } catch (_: IOException) {
            RoomStreamState.Failed(storageFailure(StorageKind.WRITE).failure)
        }
    }

    private fun stopConnection() {
        connectionEpoch++
        gamePublication.invalidate()
        room?.frame = null
        stream?.cancel()
        stream = null
    }
}

internal class RoomLobbySubscription(val self: ParticipantId?, val states: StateFlow<RoomStreamState>)

internal fun StoredRoom.invalidReason(account: SessionState): RoomFailureReason? = when {
    accountGeneration != null && account.conflictsWith(accountGeneration) -> RoomFailureReason.ACCOUNT_CHANGED
    !credential.expiresAt.isAfter(Instant.now()) -> RoomFailureReason.EXPIRED
    else -> null
}

private fun SessionState.conflictsWith(owner: Long): Boolean = when (this) {
    is SessionState.Authenticated                                 -> sessionGeneration != owner
    SessionState.Guest, SessionState.Expired, SessionState.Closed -> true
    is SessionState.Blocked                                       -> lastKnown.hasDifferentOwner(owner)
    is SessionState.Unavailable                                   -> lastKnown.hasDifferentOwner(owner)
    else                                                          -> false
}

private fun SessionState.Ready?.hasDifferentOwner(owner: Long): Boolean =
    this != null && this != SessionState.Authenticated(owner)

internal fun storageFailure(kind: StorageKind) = RoomResult.Failed(
    RoomFailure(AppFailure.Storage(kind), uncertain = true),
)

private fun expiredRoom() = endedRoom(RoomFailureReason.EXPIRED)

private fun endedRoom(reason: RoomFailureReason) =
    RoomResult.Failed(RoomFailure(AppFailure.OperationInterrupted, reason))

private fun closedCommandResult(command: RoomCommand, state: RoomStreamState): RoomResult<Unit> {
    return when {
        state is RoomStreamState.Failed -> RoomResult.Failed(state.failure)
        command.endsMembership() && state is RoomStreamState.Ended &&
            state.reason != RoomFailureReason.ACCOUNT_CHANGED -> RoomResult.Success(Unit)
        state is RoomStreamState.Ended -> endedRoom(state.reason)
        else -> expiredRoom()
    }
}
