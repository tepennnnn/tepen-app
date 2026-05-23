package com.example.voicelab.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AnimatedAuroraBackground(modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    val t = rememberInfiniteTransition(label = "aurora")

    val phase by t.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI.toFloat()),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "phase",
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Slow-moving blob centers.
        val p1 = Offset(
            x = w * (0.20f + 0.08f * cos(phase)),
            y = h * (0.25f + 0.10f * sin(phase * 0.9f)),
        )
        val p2 = Offset(
            x = w * (0.80f + 0.06f * cos(phase * 0.7f + 1.2f)),
            y = h * (0.30f + 0.12f * sin(phase * 0.8f + 0.6f)),
        )
        val p3 = Offset(
            x = w * (0.45f + 0.10f * cos(phase * 0.6f + 2.1f)),
            y = h * (0.85f + 0.06f * sin(phase * 0.7f + 0.2f)),
        )

        // Base wash (very subtle).
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    c.primary.copy(alpha = 0.10f),
                    c.secondary.copy(alpha = 0.05f),
                    c.background,
                ),
                center = Offset(w * 0.5f, h * 0.4f),
                radius = maxOf(w, h) * 0.9f,
            ),
            size = size,
        )

        fun blob(center: Offset, radius: Float, color: Color) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        color,
                        color.copy(alpha = 0f),
                    ),
                    center = center,
                    radius = radius,
                ),
                radius = radius,
                center = center,
            )
        }

        // Foreground blobs (kept subtle to preserve “minimal”).
        blob(p1, radius = minOf(w, h) * 0.55f, color = c.primary.copy(alpha = 0.14f))
        blob(p2, radius = minOf(w, h) * 0.50f, color = c.secondary.copy(alpha = 0.12f))
        blob(p3, radius = minOf(w, h) * 0.60f, color = c.primary.copy(alpha = 0.09f))
    }
}

