package com.quizzgame.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Геометрия шапки профиля и строки ника во время загрузки. */
@Composable
fun QuizzProfileSkeleton(surface: Color, shape: Shape, avatarSize: Dp, nicknameHeight: Dp, nicknameShape: Shape) {
    Column(
        Modifier.fillMaxWidth().background(surface, shape).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        QuizzProfileIdentity(
            avatar = { Box(Modifier.size(avatarSize).quizzSkeleton(CircleShape)) },
        ) {
            Box(Modifier.fillMaxWidth(0.46f).height(24.dp).quizzSkeleton())
            Box(Modifier.fillMaxWidth(0.68f).height(16.dp).quizzSkeleton())
        }
        Box(Modifier.fillMaxWidth().height(nicknameHeight).quizzSkeleton(nicknameShape))
    }
}
