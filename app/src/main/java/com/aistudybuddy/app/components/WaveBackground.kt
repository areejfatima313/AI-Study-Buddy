
package com.aistudybuddy.app.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path

@Composable
fun WaveBackground(
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF0E7FF))
    ) {
        val w = size.width
        val h = size.height

        // Top left wave
        val topWave = Path().apply {
            moveTo(0f, 0f)
            lineTo(w, 0f)
            lineTo(w, h * 0.055f)
            cubicTo(
                w * 0.75f, h * 0.055f,
                w * 0.43f, h * 0.16f,
                w * 0.20f, h * 0.12f
            )
            cubicTo(
                w * 0.10f, h * 0.11f,
                w * 0.06f, h * 0.16f,
                0f, h * 0.17f
            )
            close()
        }

        drawPath(topWave, Color(0xFFDCCBFF))

        // Bottom light wave
        val bottomLight = Path().apply {
            moveTo(0f, h * 0.83f)
            cubicTo(
                w * 0.18f, h * 0.87f,
                w * 0.30f, h * 0.96f,
                w * 0.52f, h * 0.94f
            )
            cubicTo(
                w * 0.76f, h * 0.92f,
                w * 0.87f, h * 0.84f,
                w, h * 0.85f
            )
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }

        drawPath(bottomLight, Color(0xFFE0D1FF))

        // Bottom left purple wave
        val bottomLeft = Path().apply {
            moveTo(0f, h * 0.89f)
            cubicTo(
                w * 0.12f, h * 0.91f,
                w * 0.25f, h * 0.98f,
                w * 0.43f, h
            )
            lineTo(0f, h)
            close()
        }

        drawPath(bottomLeft, Color(0xFFCBB4FF))

        // Bottom right purple wave
        val bottomRight = Path().apply {
            moveTo(w, h * 0.88f)
            cubicTo(
                w * 0.82f, h * 0.91f,
                w * 0.78f, h * 0.98f,
                w * 0.60f, h
            )
            lineTo(w, h)
            close()
        }

        drawPath(bottomRight, Color(0xFFB99AFF))
    }
}
