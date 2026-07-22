package com.jeene.app.ui.components

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

/**
 * A rounded card with a concave semicircle "ticket" notch cut into the left and right
 * edges at vertical centre, matching the interlocking subject cards in the reference.
 */
class TicketCardShape(
    private val corner: Dp = 20.dp,
    private val notchRadius: Dp = 11.dp,
    private val notchLeft: Boolean = false,
    private val notchRight: Boolean = true,
) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val cornerPx = with(density) { corner.toPx() }
        val notchPx = with(density) { notchRadius.toPx() }

        val base = Path().apply {
            addRoundRect(
                androidx.compose.ui.geometry.RoundRect(
                    rect = Rect(0f, 0f, size.width, size.height),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(cornerPx, cornerPx),
                ),
            )
        }
        val notches = Path().apply {
            if (notchLeft) {
                addOval(Rect(-notchPx, size.height / 2 - notchPx, notchPx, size.height / 2 + notchPx))
            }
            if (notchRight) {
                addOval(Rect(size.width - notchPx, size.height / 2 - notchPx, size.width + notchPx, size.height / 2 + notchPx))
            }
        }
        val result = Path().apply {
            op(base, notches, PathOperation.Difference)
        }
        return Outline.Generic(result)
    }
}

/** Convenience for a plain rounded card, so call sites read uniformly. */
fun roundedCard(corner: Dp = 20.dp): Shape = RoundedCornerShape(corner)
