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
    val PlateRadius: Dp = 13.dp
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
            listOf(Color(0xFF6A6F76), Color(0xFF3D4248), Color(0xFF24282D))
        )
    } else {
        Brush.verticalGradient(listOf(Color(0x1AFFFFFF), Color(0x10FFFFFF)))
    }
    val borderBrush = if (framed) {
        Brush.verticalGradient(listOf(Color(0x88FFFFFF), Color(0x28FFFFFF), Color(0x44000000)))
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
                    // Soft top highlight
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0x55FFFFFF), Color(0x00FFFFFF)),
                            startY = 0f,
                            endY = this.size.height * 0.42f
                        )
                    )
                    // Subtle inner gloss band
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0x14FFFFFF), Color(0x00FFFFFF)),
                            startY = 0f,
                            endY = this.size.height * 0.18f
                        )
                    )
                    // Bottom shadow
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0x00000000), Color(0x44000000)),
                            startY = this.size.height * 0.62f,
                            endY = this.size.height
                        )
                    )
                }
            }
            .border(1.dp, borderBrush, shape),
        contentAlignment = Alignment.Center,
        content = content
    )
}
