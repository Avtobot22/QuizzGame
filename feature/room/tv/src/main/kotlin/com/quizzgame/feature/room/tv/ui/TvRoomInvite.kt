package com.quizzgame.feature.room.tv.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.quizzgame.core.ui.QuizzIconLabel
import com.quizzgame.feature.room.tv.R
import com.quizzgame.feature.room.tv.ui.tags.TvLobbyTags
import com.quizzgame.shared.room.domain.entity.snapshot.RoomInvite
import kotlin.math.floor
import com.quizzgame.core.ui.R as UiR

private const val LARGE_PIN_LENGTH = 6
private const val QR_QUIET_ZONE_MODULES = 4
private val InviteQrMaxSize = 192.dp

@Composable
internal fun TvRoomInvite(invite: RoomInvite?, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    BoxWithConstraints(
        modifier.fillMaxSize().clip(MaterialTheme.shapes.extraLarge).background(
            Brush.verticalGradient(
                listOf(
                    lerp(colors.surface, colors.primaryContainer, 0.75f),
                    lerp(colors.surface, colors.primaryContainer, 0.35f),
                ),
            ),
        ),
    ) {
        val compact = maxHeight < 340.dp
        val gap = if (compact) 12.dp else 20.dp
        Column(
            Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = if (compact) 12.dp else 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(gap, Alignment.CenterVertically),
        ) {
            val qrUrl = invite?.url
            if (qrUrl != null) {
                if (compact) {
                    TvCompactInvite(invite.code, qrUrl, Modifier.weight(1f))
                } else {
                    TvRoomPin(invite.code)
                    Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        RoomQr(qrUrl)
                    }
                }
                TvQrHint()
            } else {
                TvRoomPin(invite?.code)
                if (invite != null) {
                    Text(
                        stringResource(R.string.room_pin_help),
                        color = colors.onSurface,
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }
    }
}

@Composable
private fun TvCompactInvite(code: String, url: String, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TvRoomPin(code, Modifier.weight(1f), compact = true)
        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { RoomQr(url) }
    }
}

@Composable
private fun TvRoomPin(code: String?, modifier: Modifier = Modifier, compact: Boolean = false) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            stringResource(R.string.room_pin),
            Modifier.semantics { heading() },
            color = colors.onSurfaceVariant,
            style = MaterialTheme.typography.labelLarge,
            textAlign = TextAlign.Center,
        )
        if (code == null) {
            Text(
                stringResource(R.string.room_invite_unavailable),
                color = colors.onSurface,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium,
            )
        } else {
            TvInviteCode(code, compact)
        }
    }
}

@Composable
private fun TvInviteCode(code: String, compact: Boolean) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val style = if (!compact && code.length <= LARGE_PIN_LENGTH) typography.displayLarge else typography.headlineMedium
    BasicText(
        code,
        Modifier.testTag(TvLobbyTags.CODE)
            .clip(MaterialTheme.shapes.medium)
            .background(colors.surface.copy(alpha = 0.32f))
            .padding(horizontal = if (compact) 6.dp else 16.dp, vertical = 2.dp),
        style = style.copy(
            color = colors.onPrimaryContainer,
            fontFamily = FontFamily.Monospace,
            letterSpacing = if (compact) 1.sp else 2.sp,
            textAlign = TextAlign.Center,
        ),
        maxLines = 1,
        softWrap = false,
        autoSize = TextAutoSize.StepBased(minFontSize = 14.sp, maxFontSize = style.fontSize, stepSize = 1.sp),
    )
}

@Composable
private fun TvQrHint() {
    val color = MaterialTheme.colorScheme.onSurfaceVariant
    QuizzIconLabel(UiR.drawable.ic_quizz_scan, tint = color) {
        Text(
            stringResource(R.string.room_invite_help),
            color = color,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun RoomQr(link: String) {
    val matrix = remember(link) {
        QRCodeWriter().encode(link, BarcodeFormat.QR_CODE, 1, 1, mapOf(EncodeHintType.MARGIN to QR_QUIET_ZONE_MODULES))
    }
    val description = stringResource(R.string.room_qr)
    Canvas(
        Modifier.sizeIn(maxWidth = InviteQrMaxSize, maxHeight = InviteQrMaxSize).aspectRatio(1f)
            .clip(MaterialTheme.shapes.small)
            .background(Color.White).semantics { contentDescription = description },
    ) {
        val pixel = floor(size.width / matrix.width)
        val shift = floor((size.width - pixel * matrix.width) / 2)
        for (y in 0 until matrix.height) {
            for (x in 0 until matrix.width) {
                if (matrix[x, y]) {
                    drawRect(
                        Color.Black,
                        Offset(shift + x * pixel, shift + y * pixel),
                        Size(pixel, pixel),
                    )
                }
            }
        }
    }
}
