package com.braziliannative.app

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode

val BgDark = Color(0xFF0A0A14)
val CardDark = Color(0xFF14142A)
val TextDim = Color(0xFF9AA0C0)
val RgbColors = listOf(
    Color(0xFFFF0040), Color(0xFFFF9100), Color(0xFFFFEA00), Color(0xFF00E676),
    Color(0xFF00E5FF), Color(0xFF2979FF), Color(0xFFD500F9), Color(0xFFFF0040)
)

@Composable
fun rememberRgbShift(durationMs: Int = 4000): State<Float> =
    rememberInfiniteTransition(label = "rgb").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(durationMs, easing = LinearEasing), RepeatMode.Restart),
        label = "shift"
    )

fun rgbBrush(shift: Float, span: Float = 1200f): Brush {
    val x = shift * span
    return Brush.linearGradient(
        colors = RgbColors,
        start = Offset(x, 0f),
        end = Offset(x + span, span),
        tileMode = TileMode.Repeated
    )
}
