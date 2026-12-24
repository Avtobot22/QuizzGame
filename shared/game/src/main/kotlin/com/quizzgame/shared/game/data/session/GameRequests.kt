package com.quizzgame.shared.game.data.session

import com.quizzgame.shared.game.domain.entity.AnswerInteraction
import com.quizzgame.shared.game.domain.entity.GameCommand
import com.quizzgame.shared.game.domain.entity.GameSnapshot
import com.quizzgame.shared.game.domain.entity.QuestionContent
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.util.UUID

internal class AnswerAttempt(
    val phaseId: UUID,
    val instanceId: UUID,
    val selection: List<String>,
    val body: JsonObject,
    val commandId: UUID = UUID.randomUUID(),
)

internal fun answerAttempt(snapshot: GameSnapshot, question: QuestionContent, selection: List<String>): AnswerAttempt {
    val body = buildJsonObject {
        put("phaseId", snapshot.phaseId.toString())
        put("questionInstanceId", question.instanceId.toString())
        put(
            "answer",
            buildJsonObject {
                when (question.interaction) {
                    AnswerInteraction.SingleChoice -> {
                        put("kind", "singleChoice")
                        put("optionId", selection.single())
                    }
                    is AnswerInteraction.MultiChoice -> {
                        put("kind", "multiChoice")
                        put("optionIds", buildJsonArray { selection.forEach { add(JsonPrimitive(it)) } })
                    }
                }
            },
        )
    }
    return AnswerAttempt(snapshot.phaseId, question.instanceId, selection, body)
}

internal class HostCommandAttempt(
    val kind: GameCommand,
    val phaseId: UUID,
    val lease: UUID?,
    val body: JsonObject,
    val commandId: UUID = UUID.randomUUID(),
)

internal fun hostCommand(snapshot: GameSnapshot, command: GameCommand, lease: UUID?): HostCommandAttempt {
    val body = buildJsonObject {
        put("phaseId", snapshot.phaseId.toString())
        put(
            "kind",
            when (command) {
                GameCommand.ADVANCE     -> "advance"
                GameCommand.MEDIA_READY -> "mediaReady"
                GameCommand.RESUME      -> "resume"
                GameCommand.ABORT       -> "abort"
            },
        )
        if (command == GameCommand.MEDIA_READY) {
            put(
                "questionInstanceId",
                requireNotNull(snapshot.question).instanceId.toString(),
            )
        }
        if (command == GameCommand.RESUME) put("presenceLeaseId", requireNotNull(lease).toString())
        if (command == GameCommand.ABORT) put("confirmed", true)
    }
    return HostCommandAttempt(command, snapshot.phaseId, lease, body)
}
