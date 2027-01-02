package com.aisense.launcher.ui.icons

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Shared icon sizing for home/drawer parity. */
object SenseIconMetrics {
    val IconSize: Dp = 56.dp
    val TouchSize: Dp = 64.dp
    val GlyphSize: Dp = 44.dp
    val LabelGap: Dp = 5.dp
    val PlateRadius: Dp = 14.dp
}

/**
 * Shared Sense-style icon plate used by drawer and home icons.
 * Framed: smoked-glass plate with top highlight, bottom shadow, and light border.
 * Unframed: subtle translucent backing (keeps icon readable over wallpaper) with same size.
 */
@Composable
fun SenseIconPlate(
    framed: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = SenseIconMetrics.IconSize,
    shape: RoundedCornerShape = RoundedCornerShape(SenseIconMetrics.PlateRadius),
    content: @Composable BoxScope.() -> Unit
) {
    val bg = if (framed) {
        Brush.verticalGradient(
            0.0f to Color(0x78F4F6F8),
            0.45f to Color(0x2E3A3F47),
            1.0f to Color(0x6630343A)
        )
    } else {
        Brush.verticalGradient(listOf(Color(0x1AFFFFFF), Color(0x10FFFFFF)))
    }
    val borderBrush = if (framed) {
        Brush.verticalGradient(
            listOf(Color(0xCCFFFFFF), Color(0x55FFFFFF), Color(0x33000000))
        )
    } else {
        Brush.verticalGradient(listOf(Color(0x14FFFFFF), Color(0x0AFFFFFF)))
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(bg)
            .drawBehind {
                if (framed) {
                    // Top gloss overlay (top 42%)
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0x66FFFFFF), Color(0x00FFFFFF)),
                            startY = 0f,
                            endY = this.size.height * 0.42f
                        )
                    )
                    // Bottom inner shadow (65% -> 100%)
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0x00000000), Color(0x44000000)),
                            startY = this.size.height * 0.65f,
                            endY = this.size.height
                        )
                    )
                    // Subtle inner bottom edge rim for depth (1dp feel, no blur)
                    val rimHeight = 1.dp.toPx()
                    drawRect(
                        color = Color(0x22000000),
                        topLeft = Offset(0f, this.size.height - rimHeight),
                        size = Size(this.size.width, rimHeight)
                    )
                }
            }
            .border(1.dp, borderBrush, shape),
        contentAlignment = Alignment.Center,
        content = content
    )
}
