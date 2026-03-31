package com.codetech.adaptivecompose.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.codetech.adaptivecompose.data.NeonToggleConfig
import com.codetech.adaptivecompose.data.ToggleStyle

@Composable
fun NeonToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    style: ToggleStyle,
    width: Dp  = 136.dp,
    height: Dp = 60.dp,
) {
    val cfg = remember(style) { buildConfig(style) }

    val thumbProgress by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness    = Spring.StiffnessMedium
        ),
        label = "thumb"
    )
    val glowAlpha by animateFloatAsState(
        targetValue = if (checked) 1f else 0.18f,
        animationSpec = tween(350),
        label       = "glow"
    )

    Box(
        modifier = Modifier
            .width(width)
            .height(height)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication        = null
            ) { onCheckedChange(!checked) }
            // Outer neon glow + drop shadow (uses hardware layer for blur)
            .drawWithCache {
                onDrawBehind {
                    if (cfg.glowColor != Color.Transparent) {
                        drawNeonGlow(cfg.glowColor.copy(glowAlpha * 0.55f), cfg.glowRadius.toPx() * 1.6f, size)
                        drawNeonGlow(cfg.glowColor.copy(glowAlpha * 0.38f), cfg.glowRadius.toPx() * 0.7f, size)
                    }
                    // device-quality drop shadow
                    drawNeonGlow(Color.Black.copy(0.48f), 14f, size, yOff = 7f)
                }
            }
    ) {
        // ── Track ─────────────────────────────────────
        Box(
            modifier = Modifier
                .matchParentSize()
                .clip(RoundedCornerShape(50))
                .background(cfg.trackBrush)
        ) {
            // Dot pattern
            if (cfg.showDotPattern) {
                androidx.compose.foundation.Canvas(Modifier.matchParentSize()) {
                    val step = 6.dp.toPx()
                    var x = step / 2f
                    while (x < size.width) {
                        var y = step / 2f
                        while (y < size.height) {
                            drawCircle(Color(0x66505078), 1.2.dp.toPx(), Offset(x, y))
                            y += step
                        }
                        x += step
                    }
                }
            }

            // Indicator dots
            if (cfg.showDots) {
                Row(
                    Modifier.fillMaxSize().padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    GlowDot(Color(0xFF00E5FF), 9.dp)
                    GlowDot(Color(0xFFFF44FF), 9.dp)
                }
            }

            // Minimal dot
            if (cfg.showMinimalDot) {
                Box(Modifier.fillMaxSize().padding(start = 14.dp), Alignment.CenterStart) {
                    Box(Modifier.size(7.dp).clip(CircleShape).background(Color(0xFF444444)))
                }
            }

            // ── Thumb ──────────────────────────────────
            if (cfg.thumbSize > 0.dp) {
                val thumbPad  = (height - cfg.thumbSize) / 2
                val travelDp  = width - cfg.thumbSize - thumbPad * 2
                val thumbLeft = thumbPad + travelDp * thumbProgress

                Box(
                    modifier = Modifier
                        .offset(x = thumbLeft, y = thumbPad)
                        .size(cfg.thumbSize)
                        .clip(CircleShape)
                        // thumb glow via shadow layer
                        .drawWithCache {
                            onDrawBehind {
                                if (cfg.thumbGlowColor != Color.Transparent) {
                                    drawNeonGlow(cfg.thumbGlowColor.copy(0.75f), size.minDimension * 0.55f, size)
                                    drawNeonGlow(cfg.thumbGlowColor.copy(0.45f), size.minDimension * 0.9f, size)
                                }
                            }
                        }
                        .background(cfg.thumbBrush)
                        // inset 3-D arcs
                        .drawWithCache {
                            onDrawBehind {
                                // top-left highlight arc
                                drawArc(
                                    color      = Color.White.copy(0.30f),
                                    startAngle = 200f, sweepAngle = 140f,
                                    useCenter  = false,
                                    topLeft    = Offset(size.width * 0.08f, size.height * 0.06f),
                                    size       = Size(size.width * 0.84f, size.height * 0.84f),
                                    style      = Stroke(size.width * 0.13f)
                                )
                                // bottom-right shadow arc
                                drawArc(
                                    color      = Color.Black.copy(0.28f),
                                    startAngle = 20f, sweepAngle = 140f,
                                    useCenter  = false,
                                    topLeft    = Offset(size.width * 0.08f, size.height * 0.06f),
                                    size       = Size(size.width * 0.84f, size.height * 0.84f),
                                    style      = Stroke(size.width * 0.10f)
                                )
                                // specular gloss
                                drawCircle(
                                    brush  = Brush.radialGradient(
                                        listOf(Color.White.copy(0.55f), Color.Transparent),
                                        center = Offset(size.width * 0.35f, size.height * 0.25f),
                                        radius = size.minDimension * 0.42f
                                    ),
                                    radius = size.minDimension * 0.42f,
                                    center = Offset(size.width * 0.35f, size.height * 0.25f)
                                )
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (cfg.innerDotColor != Color.Transparent && cfg.innerDotSize > 0.dp) {
                        Box(
                            Modifier
                                .size(cfg.innerDotSize)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        listOf(cfg.innerDotColor, cfg.innerDotColor.copy(0.7f))
                                    )
                                )
                                .drawBehind {
                                    drawCircle(cfg.innerDotColor.copy(0.9f), size.minDimension * 0.9f)
                                }
                        )
                    }
                }
            }

            // Track top gloss strip
            Box(
                Modifier.matchParentSize().drawBehind {
                    drawOval(
                        brush   = Brush.verticalGradient(
                            listOf(Color.White.copy(0.13f), Color.Transparent),
                            startY = 0f, endY = size.height * 0.55f
                        ),
                        topLeft = Offset(size.width * 0.1f, 0f),
                        size    = Size(size.width * 0.8f, size.height * 0.5f)
                    )
                }
            )
        }

        // ── Gradient border ────────────────────────────
        if (cfg.borderBrush != null) {
            Box(
                Modifier
                    .matchParentSize()
                    .clip(RoundedCornerShape(50))
                    .border(cfg.borderWidth, cfg.borderBrush, RoundedCornerShape(50))
            )
        }
    }
}

private fun DrawScope.drawNeonGlow(
    color:      Color,
    blurRadius: Float,
    canvasSize: Size,
    yOff:       Float = 0f,
) {
    val paint = Paint().apply {
        asFrameworkPaint().apply {
            isAntiAlias = true
            this.color  = android.graphics.Color.TRANSPARENT
            setShadowLayer(blurRadius, 0f, yOff, color.toArgb())
        }
    }
    drawIntoCanvas { canvas ->
        canvas.drawRoundRect(
            left    = 0f,
            top     = 0f,
            right   = canvasSize.width,
            bottom  = canvasSize.height,
            radiusX = canvasSize.height / 2f,
            radiusY = canvasSize.height / 2f,
            paint   = paint
        )
    }
}

private fun buildConfig(style: ToggleStyle): NeonToggleConfig = when (style) {

    ToggleStyle.CYAN_ORANGE_DARK -> NeonToggleConfig(
        trackBrush = Brush.radialGradient(
            listOf(Color(0xFF0D0D20), Color(0xFF050510)),
            center = Offset(80f, 60f), radius = 160f
        ),
        borderBrush = Brush.linearGradient(
            listOf(
                Color(0xFF00EEFF),
                Color(0xFF004466),
                Color(0xFF00AACC),
                Color(0xFF003355)
            )
        ),
        borderWidth = 2.5.dp,
        glowColor = Color(0xFF00E5FF),
        glowRadius = 18.dp,
        thumbBrush = Brush.radialGradient(
            listOf(Color(0xFFFFA030), Color(0xFFFF6600), Color(0xFFCC4400)),
            center = Offset(17f, 14f), radius = 44f
        ),
        thumbSize = 44.dp,
        thumbGlowColor = Color(0xFFFF7000),
        innerDotColor = Color(0xFFFFD700),
        innerDotSize = 11.dp,
    )

    ToggleStyle.WHITE_CYAN_PURPLE -> NeonToggleConfig(
        trackBrush = Brush.radialGradient(
            listOf(Color(0xFFFAFAFF), Color(0xFFE8E0FF)),
            center = Offset(200f, 40f), radius = 200f
        ),
        borderBrush = Brush.linearGradient(
            listOf(
                Color(0xFFDD66FF),
                Color(0xFFAA22EE),
                Color(0xFF8800DD),
                Color(0xFF9933EE)
            )
        ),
        borderWidth = 3.dp,
        glowColor = Color(0xFFBB44FF),
        glowRadius = 22.dp,
        thumbBrush = Brush.radialGradient(
            listOf(Color(0xFF66FFFF), Color(0xFF00CCFF), Color(0xFF0099DD)),
            center = Offset(16f, 14f), radius = 46f
        ),
        thumbSize = 46.dp,
        thumbGlowColor = Color(0xFF00E5FF),
    )

    ToggleStyle.BLACK_ORANGE_LARGE -> NeonToggleConfig(
        trackBrush = Brush.radialGradient(
            listOf(Color(0xFF1A1A1A), Color(0xFF080808)),
            center = Offset(40f, 60f), radius = 130f
        ),
        thumbBrush = Brush.radialGradient(
            listOf(Color(0xFFFFB040), Color(0xFFFF8800), Color(0xFFCC5500)),
            center = Offset(18f, 14f), radius = 50f
        ),
        thumbSize = 50.dp,
        thumbGlowColor = Color(0xFFFF8C00),
    )

    ToggleStyle.BLACK_CYAN_LARGE -> NeonToggleConfig(
        trackBrush = Brush.radialGradient(
            listOf(Color(0xFF1A1A1A), Color(0xFF080808)),
            center = Offset(40f, 60f), radius = 130f
        ),
        thumbBrush = Brush.radialGradient(
            listOf(Color(0xFF66FFFF), Color(0xFF00D4FF), Color(0xFF0099BB)),
            center = Offset(18f, 14f), radius = 50f
        ),
        thumbSize = 50.dp,
        thumbGlowColor = Color(0xFF00E5FF),
    )

    ToggleStyle.DARK_METALLIC_PINK -> NeonToggleConfig(
        trackBrush = Brush.radialGradient(
            listOf(Color(0xFF1E1E38), Color(0xFF0E0E1E)),
            center = Offset(100f, 30f), radius = 160f
        ),
        borderBrush = Brush.linearGradient(
            listOf(
                Color(0xFFFF55FF),
                Color(0xFFAA00CC),
                Color(0xFFFF33FF),
                Color(0xFF880099)
            )
        ),
        borderWidth = 2.dp,
        glowColor = Color(0xFFFF00FF),
        glowRadius = 24.dp,
        thumbBrush = Brush.sweepGradient(
            listOf(
                Color(0xFFFFFFFF), Color(0xFFDDDDDD), Color(0xFF888888),
                Color(0xFF555555), Color(0xFF888888), Color(0xFFDDDDDD), Color(0xFFFFFFFF)
            )
        ),
        thumbSize = 44.dp,
        thumbGlowColor = Color(0xFFFF00FF),
    )

    ToggleStyle.WHITE_ORANGE_TEAL -> NeonToggleConfig(
        trackBrush = Brush.horizontalGradient(listOf(Color(0xFF00D4EE), Color(0xFF1A1A2E))),
        borderBrush = Brush.linearGradient(
            listOf(
                Color(0xFFFF55FF),
                Color(0xFF00AACC),
                Color(0xFFFF33CC),
                Color(0xFF008899)
            )
        ),
        borderWidth = 2.dp,
        thumbBrush = Brush.radialGradient(
            listOf(Color(0xFFFFAA30), Color(0xFFFF8800), Color(0xFFDD5500)),
            center = Offset(16f, 12f), radius = 44f
        ),
        thumbSize = 44.dp,
        thumbGlowColor = Color(0xFFFF8C00),
    )

    ToggleStyle.TEXTURED_CYAN_PURPLE -> NeonToggleConfig(
        trackBrush = Brush.horizontalGradient(
            listOf(
                Color(0xFF003344),
                Color(0xFF0A0A1E),
                Color(0xFF220044)
            )
        ),
        borderBrush = Brush.linearGradient(
            listOf(
                Color(0xFF00EEFF),
                Color(0xFF4400BB),
                Color(0xFF00BBDD),
                Color(0xFF6600DD)
            )
        ),
        borderWidth = 3.dp,
        glowColor = Color(0xFF6600EE),
        glowRadius = 20.dp,
        showDotPattern = true,
        thumbBrush = Brush.radialGradient(
            listOf(Color(0xFF44445A), Color(0xFF2A2A3A), Color(0xFF18181E)),
            center = Offset(15f, 13f), radius = 40f
        ),
        thumbSize = 40.dp,
        thumbGlowColor = Color(0xFF4400AA),
    )

    ToggleStyle.DARK_RED_ORANGE -> NeonToggleConfig(
        trackBrush = Brush.radialGradient(
            listOf(Color(0xFF1E1010), Color(0xFF080808)),
            center = Offset(40f, 60f), radius = 120f
        ),
        thumbBrush = Brush.radialGradient(
            listOf(Color(0xFFFF4422), Color(0xFFEE2200), Color(0xFFCC3300), Color(0xFFFF6622)),
            center = Offset(18f, 14f), radius = 50f
        ),
        thumbSize = 50.dp,
        thumbGlowColor = Color(0xFFFF3300),
    )

    ToggleStyle.NAVY_SMALL_CYAN -> NeonToggleConfig(
        trackBrush = Brush.linearGradient(listOf(Color(0xFF1A1A40), Color(0xFF2A1A40))),
        borderBrush = Brush.linearGradient(
            listOf(
                Color(0xFF334488),
                Color(0xFF442266),
                Color(0xFF445599),
                Color(0xFF553377)
            )
        ),
        borderWidth = 2.dp,
        showDots = true,
        thumbBrush = SolidColor(Color.Transparent),
        thumbSize = 0.dp,
    )

    ToggleStyle.BLACK_ORANGE_MINIMAL -> NeonToggleConfig(
        trackBrush = Brush.radialGradient(
            listOf(Color(0xFF1A1A1A), Color(0xFF080808)),
            center = Offset(30f, 60f), radius = 120f
        ),
        showMinimalDot = true,
        thumbBrush = Brush.radialGradient(
            listOf(Color(0xFFFFAA30), Color(0xFFFF8800), Color(0xFFDD5500)),
            center = Offset(16f, 13f), radius = 46f
        ),
        thumbSize = 46.dp,
        thumbGlowColor = Color(0xFFFF8C00),
    )

    ToggleStyle.AMBER_GLOW_DARK -> NeonToggleConfig(
        trackBrush = Brush.radialGradient(
            listOf(Color(0xFF1A0800), Color(0xFF0A0200)),
            center = Offset(100f, 60f), radius = 160f
        ),
        borderBrush = Brush.linearGradient(
            listOf(
                Color(0xFFFF9900),
                Color(0xFFFFCC00),
                Color(0xFFFF6600),
                Color(0xFFFFAA00)
            )
        ),
        borderWidth = 3.dp,
        glowColor = Color(0xFFFF8800),
        glowRadius = 26.dp,
        thumbBrush = Brush.radialGradient(listOf(Color(0x55FF9600), Color(0x33CC6000))),
        thumbSize = 16.dp,
        thumbGlowColor = Color(0xFFFF8800),
        innerDotColor = Color(0xFFFFCC00),
        innerDotSize = 8.dp,
    )

    ToggleStyle.BLACK_AMBER_BOLD -> NeonToggleConfig(
        trackBrush = Brush.radialGradient(
            listOf(Color(0xFF1A1500), Color(0xFF080808)),
            center = Offset(40f, 60f), radius = 130f
        ),
        thumbBrush = Brush.radialGradient(
            listOf(Color(0xFFFFCC44), Color(0xFFFFAA00), Color(0xFFCC7700)),
            center = Offset(18f, 14f), radius = 50f
        ),
        thumbSize = 50.dp,
        thumbGlowColor = Color(0xFFFFAA00),
    )
}