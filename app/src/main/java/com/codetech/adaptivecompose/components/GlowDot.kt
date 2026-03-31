package com.codetech.adaptivecompose.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp

@Composable
fun GlowDot(color: Color, size: Dp) {
    Box(
        Modifier
            .size(size)
            .drawBehind {
                drawCircle(color.copy(0.85f), this.size.minDimension * 1.5f)
            }
            .clip(CircleShape)
            .background(color)
    )
}