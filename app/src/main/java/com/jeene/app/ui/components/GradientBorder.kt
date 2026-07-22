package com.jeene.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.jeene.app.ui.theme.Magenta500
import com.jeene.app.ui.theme.Violet300
import com.jeene.app.ui.theme.Violet500

/**
 * A subtle low-opacity gradient outline, overlaid on an element via matchParentSize.
 * Purely decorative, so it never intercepts touches.
 */
@Composable
fun GradientBorder(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 16.dp,
    strokeWidth: Dp = 1.dp,
    colors: List<Color> = listOf(
        Violet400_soft,
        Magenta500.copy(alpha = 0.22f),
        Violet300.copy(alpha = 0.28f),
        Violet400_soft,
    ),
) {
    Canvas(modifier = modifier) {
        val r = cornerRadius.toPx()
        val stroke = strokeWidth.toPx()
        val inset = stroke / 2f
        drawRoundRect(
            brush = Brush.sweepGradient(colors = colors, center = Offset(size.width / 2f, size.height / 2f)),
            topLeft = Offset(inset, inset),
            size = Size(size.width - stroke, size.height - stroke),
            cornerRadius = CornerRadius(r, r),
            style = Stroke(width = stroke),
        )
    }
}

private val Violet400_soft = Violet500.copy(alpha = 0.28f)
