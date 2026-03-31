package com.codetech.adaptivecompose.data

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

data class NeonToggleConfig(
    val trackBrush: Brush,
    val borderBrush:    Brush?  = null,
    val borderWidth: Dp = 2.5.dp,
    val glowColor: Color = Color.Transparent,
    val glowRadius:     Dp      = 20.dp,
    val thumbBrush:     Brush   = SolidColor(Color.White),
    val thumbSize:      Dp      = 44.dp,
    val thumbGlowColor: Color   = Color.Transparent,
    val innerDotColor:  Color   = Color.Transparent,
    val innerDotSize:   Dp      = 0.dp,
    val showDots:       Boolean = false,
    val showMinimalDot: Boolean = false,
    val showDotPattern: Boolean = false,
)