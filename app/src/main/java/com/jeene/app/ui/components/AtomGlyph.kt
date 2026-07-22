package com.jeene.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.cos
import kotlin.math.sin

/** A simple three-orbit atom, drawn with strokes. Used as a faint card decoration. */
@Composable
fun AtomGlyph(
    modifier: Modifier = Modifier,
    color: Color = Color.White,
    strokeWidth: Float = 3f,
    electrons: Boolean = true,
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val rx = size.width * 0.46f
        val ry = size.height * 0.18f
        // Each orbit carries one electron at a fixed parametric angle along its ellipse.
        listOf(0f to 35f, 60f to 160f, 120f to 290f).forEach { (angle, electronT) ->
            rotate(degrees = angle, pivot = androidx.compose.ui.geometry.Offset(cx, cy)) {
                drawOval(
                    color = color,
                    topLeft = androidx.compose.ui.geometry.Offset(cx - rx, cy - ry),
                    size = androidx.compose.ui.geometry.Size(rx * 2, ry * 2),
                    style = Stroke(width = strokeWidth),
                )
                if (electrons) {
                    val t = Math.toRadians(electronT.toDouble())
                    drawCircle(
                        color = color,
                        radius = size.width * 0.045f,
                        center = androidx.compose.ui.geometry.Offset(
                            cx + rx * cos(t).toFloat(),
                            cy + ry * sin(t).toFloat(),
                        ),
                    )
                }
            }
        }
        drawCircle(color = color, radius = size.width * 0.07f, center = androidx.compose.ui.geometry.Offset(cx, cy))
    }
}
