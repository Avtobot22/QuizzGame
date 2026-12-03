package com.quizzgame.feature.room.tv

import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteractionsProvider
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.pressKey
import androidx.test.espresso.matcher.RootMatchers.isDialog
import androidx.test.espresso.matcher.ViewMatchers.isRoot
import com.google.zxing.BinaryBitmap
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeReader
import com.quizzgame.core.designsystem.tv.preview.QuizzTvPreviewScreen
import com.quizzgame.feature.room.tv.presentation.TvLobbyIntent
import com.quizzgame.feature.room.tv.ui.TvLobbyContent
import com.quizzgame.feature.room.tv.ui.preview.TvLobbyPreviewProvider
import com.quizzgame.feature.room.tv.ui.tags.TvLobbyTags
import com.quizzgame.shared.room.domain.entity.session.RoomStreamState
import com.quizzgame.shared.room.domain.entity.snapshot.RoomPhase
import io.github.kakaocup.compose.node.element.ComposeScreen
import io.github.kakaocup.compose.node.element.KNode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import com.quizzgame.shared.room.R as RoomR

class TvLobbyUiTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun pinKeepsLeadingZeroAndCloseIsConfirmed() {
        val state = TvLobbyPreviewProvider().values.first { it.stream is RoomStreamState.Active }
        val sent = mutableListOf<TvLobbyIntent>()
        val screen = TvLobbyScreenObject(compose)
        val confirmation = compose.activity.getString(R.string.room_close_description)
        showLobby { TvLobbyContent(state, {}, sent::add) }
        screen.code.assertTextEquals("031482")
        onView(isRoot()).perform(pressKey(KeyEvent.KEYCODE_DPAD_RIGHT))
        screen.close.assertIsFocused()
        onView(isRoot()).perform(pressKey(KeyEvent.KEYCODE_DPAD_CENTER))
        screen.confirmation(confirmation).assertIsDisplayed()
        onView(isRoot()).inRoot(isDialog()).perform(pressKey(KeyEvent.KEYCODE_BACK))
        screen.confirmation(confirmation).assertDoesNotExist()
        screen.code.assertIsDisplayed()
        compose.runOnIdle { assertEquals(emptyList<TvLobbyIntent>(), sent) }
    }

    @Test
    fun compactWindowKeepsThePinQrAndInstructionVisible() {
        val state = TvLobbyPreviewProvider().values.first {
            val room = it.snapshot
            room?.join?.url != null && room.players.isEmpty()
        }
        val screen = TvLobbyScreenObject(compose)
        val qrLabel = compose.activity.getString(R.string.room_qr)
        val instruction = compose.activity.getString(R.string.room_invite_help)
        showLobby(width = 820.dp, height = 360.dp) { TvLobbyContent(state, {}, {}) }

        screen.code.assertIsDisplayed()
        screen.inviteQr(qrLabel).assertIsDisplayed()
        screen.confirmation(instruction).assertIsDisplayed()
        val pin = screen.bounds(hasTestTag(TvLobbyTags.CODE))
        val qr = screen.bounds(hasContentDescription(qrLabel))
        val hint = screen.bounds(hasText(instruction))
        screen.confirmation(compose.activity.getString(R.string.room_roster_empty_compact)).assertIsDisplayed()
        assertEquals(qr.width, qr.height, 1f)
        assertTrue(qr.width >= MIN_COMPACT_QR_WIDTH)
        assertTrue(qr.left > pin.right)
        assertTrue(hint.top > qr.bottom)
        assertEquals(state.snapshot?.join?.url, screen.decodeQr(qrLabel))
    }

    @Test
    fun playerCardOpensAConfirmationWithoutRemovingThePlayer() {
        val state = TvLobbyPreviewProvider().values.first { it.stream is RoomStreamState.Active }
        val player = requireNotNull(state.snapshot).players.last()
        val sent = mutableListOf<TvLobbyIntent>()
        val screen = TvLobbyScreenObject(compose)
        val confirmation = compose.activity.getString(R.string.room_kick_description, player.displayName)
        showLobby { TvLobbyContent(state, {}, sent::add) }
        onView(isRoot()).perform(pressKey(KeyEvent.KEYCODE_DPAD_RIGHT))
        screen.close.assertIsFocused()
        onView(isRoot()).perform(pressKey(KeyEvent.KEYCODE_DPAD_DOWN))
        screen.player(player.id.toString()).assertIsFocused()
        onView(isRoot()).perform(pressKey(KeyEvent.KEYCODE_DPAD_CENTER))
        screen.confirmation(confirmation).assertIsDisplayed()
        onView(isRoot()).inRoot(isDialog()).perform(pressKey(KeyEvent.KEYCODE_BACK))
        screen.confirmation(confirmation).assertDoesNotExist()
        screen.player(player.id.toString()).assertIsFocused()
        compose.runOnIdle { assertEquals(emptyList<TvLobbyIntent>(), sent) }
    }

    @Test
    fun readinessUpdateKeepsFocusOnTheSamePlayer() {
        val state = mutableStateOf(TvLobbyPreviewProvider().values.first { it.stream is RoomStreamState.Active })
        val room = requireNotNull(state.value.snapshot)
        val player = room.players.first()
        val screen = TvLobbyScreenObject(compose)
        showLobby { TvLobbyContent(state.value, {}, {}) }
        onView(isRoot()).perform(pressKey(KeyEvent.KEYCODE_DPAD_RIGHT))
        onView(isRoot()).perform(pressKey(KeyEvent.KEYCODE_DPAD_DOWN))
        onView(isRoot()).perform(pressKey(KeyEvent.KEYCODE_DPAD_LEFT))
        screen.player(player.id.toString()).assertIsFocused()

        compose.runOnIdle {
            val players = room.players.map { if (it.id == player.id) it.copy(ready = !it.ready) else it }
            state.value = state.value.copy(stream = RoomStreamState.Active(room.copy(players = players)))
        }
        screen.player(player.id.toString()).assertIsFocused()
    }

    @Test
    fun startedScreenKeepsBackFocusable() {
        val state = TvLobbyPreviewProvider().values.first { it.snapshot?.phase == RoomPhase.IN_GAME }
        val screen = TvLobbyScreenObject(compose)
        val back = compose.activity.getString(RoomR.string.room_back)
        showLobby { TvLobbyContent(state, {}, {}) }

        screen.confirmation(back).assertIsFocused()
        screen.confirmation(requireNotNull(state.entry).title).assertIsDisplayed()
    }

    @Test
    fun startingExplainsTheWaitAndKeepsTheRoomControls() {
        val state = TvLobbyPreviewProvider().values.first { it.snapshot?.phase == RoomPhase.STARTING }
        val screen = TvLobbyScreenObject(compose)
        showLobby { TvLobbyContent(state, {}, {}) }

        screen.confirmation(compose.activity.getString(RoomR.string.room_starting)).assertIsDisplayed()
        screen.confirmation(compose.activity.getString(R.string.room_starting_description)).assertIsDisplayed()
        screen.confirmation(compose.activity.getString(RoomR.string.room_back)).assertIsDisplayed()
        onView(isRoot()).perform(pressKey(KeyEvent.KEYCODE_DPAD_RIGHT))
        screen.close.assertIsFocused()
    }

    @Test
    fun keepsCommandFeedbackVisibleDuringReconnectAndEnablesRetryAfterwards() {
        val reconnecting = TvLobbyPreviewProvider().values.first {
            it.stream is RoomStreamState.Reconnecting && it.commandError != null
        }
        val state = mutableStateOf(reconnecting)
        val screen = TvLobbyScreenObject(compose)
        val title = compose.activity.getString(RoomR.string.room_kick_failed)
        val connection = compose.activity.getString(RoomR.string.room_reconnecting)
        var retried = false
        showLobby { TvLobbyContent(state.value, {}) { retried = it == TvLobbyIntent.RetryCommand } }

        screen.confirmation(title).assertIsDisplayed()
        screen.confirmation(connection).assertIsDisplayed()
        screen.retry.assertDoesNotExist()
        compose.runOnIdle {
            state.value = reconnecting.copy(stream = RoomStreamState.Active(requireNotNull(reconnecting.snapshot)))
        }
        onView(isRoot()).perform(pressKey(KeyEvent.KEYCODE_DPAD_RIGHT))
        onView(isRoot()).perform(pressKey(KeyEvent.KEYCODE_DPAD_DOWN))
        onView(isRoot()).perform(pressKey(KeyEvent.KEYCODE_DPAD_DOWN))
        screen.retry.assertIsFocused()
        onView(isRoot()).perform(pressKey(KeyEvent.KEYCODE_DPAD_CENTER))
        compose.runOnIdle { assertEquals(true, retried) }
    }

    private fun showLobby(width: Dp = 960.dp, height: Dp = 540.dp, content: @Composable () -> Unit) {
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                QuizzTvPreviewScreen(Modifier.size(width, height)) { content() }
            }
        }
    }
}

private const val MIN_COMPACT_QR_WIDTH = 96f

private class TvLobbyScreenObject(private val provider: SemanticsNodeInteractionsProvider) :
    ComposeScreen<TvLobbyScreenObject>(provider) {
    val code = KNode(provider) { hasTestTag(TvLobbyTags.CODE) }
    val close = KNode(provider) { hasTestTag(TvLobbyTags.EXIT) }
    val retry = KNode(provider) { hasTestTag(TvLobbyTags.RETRY) }

    fun player(id: String) = KNode(provider) { hasTestTag(TvLobbyTags.player(id)) }

    fun inviteQr(label: String) = KNode(provider) { hasContentDescription(label) }

    fun bounds(matcher: SemanticsMatcher): Rect = provider.onNode(matcher).fetchSemanticsNode().boundsInRoot

    fun decodeQr(label: String): String {
        val bitmap = provider.onNode(hasContentDescription(label)).captureToImage().asAndroidBitmap()
        val pixels = IntArray(bitmap.width * bitmap.height)
        bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
        val source = RGBLuminanceSource(bitmap.width, bitmap.height, pixels)
        return QRCodeReader().decode(BinaryBitmap(HybridBinarizer(source))).text
    }

    fun confirmation(message: String) = KNode(provider) { hasText(message) }
}
