package com.jeene.app.ui.components

import androidx.compose.animation.core.EaseInOut
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import com.jeene.app.ui.theme.Violet300
import com.jeene.app.ui.theme.Violet500
import com.jeene.app.ui.theme.Violet600
import com.jeene.app.ui.theme.Violet700
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

private const val TwoPi = (2 * PI).toFloat()

private data class Star(
    val xFraction: Float,
    val yFraction: Float,
    val radius: Float,
    val alpha: Float,
    val twinkleSeed: Float,
)

/**
 * Header backdrop matching the reference: a large violet "planet" disc sitting behind the
 * mentor avatar (top-right), a scatter of stars, and a shooting star streaking past the
 * disc's upper-left edge.
 */
@Composable
fun HeaderGlow(modifier: Modifier = Modifier) {
    val stars = remember {
        val random = Random(7)
        List(46) {
            Star(
                xFraction = random.nextFloat(),
                yFraction = random.nextFloat(),
                radius = random.nextFloat() * 1.5f + 0.5f,
                alpha = random.nextFloat() * 0.5f + 0.2f,
                twinkleSeed = random.nextFloat() * TwoPi,
            )
        }
    }

    val transition = rememberInfiniteTransition(label = "headerGlow")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "shootingStarProgress",
    )
    val twinklePhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = TwoPi,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "twinklePhase",
    )
    val haloAlpha by transition.animateFloat(
        initialValue = 0.26f,
        targetValue = 0.34f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3800, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "haloPulse",
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val discCenter = Offset(size.width * 0.80f, size.height * 0.36f)
        val discRadius = size.width * 0.335f

        // Wide soft glow around the disc, breathing slowly.
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Violet500.copy(alpha = haloAlpha), Color.Transparent),
                center = discCenter,
                radius = discRadius * 1.8f,
            ),
            radius = discRadius * 1.8f,
            center = discCenter,
        )

        // The planet disc itself, lit from its upper-left.
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Violet600.copy(alpha = 0.55f),
                    Violet700.copy(alpha = 0.32f),
                    Violet700.copy(alpha = 0.12f),
                ),
                center = Offset(discCenter.x - discRadius * 0.35f, discCenter.y - discRadius * 0.35f),
                radius = discRadius * 1.7f,
            ),
            radius = discRadius,
            center = discCenter,
        )

        // Faint rim so the disc reads as a defined circle.
        drawCircle(
            color = Violet300.copy(alpha = 0.18f),
            radius = discRadius,
            center = discCenter,
            style = Stroke(width = 2f),
        )

        // Starfield, each star twinkling out of phase.
        stars.forEach { star ->
            val twinkle = 0.55f + 0.45f * sin(twinklePhase + star.twinkleSeed)
            drawCircle(
                color = Color.White.copy(alpha = star.alpha * twinkle),
                radius = star.radius * density,
                center = Offset(star.xFraction * size.width, star.yFraction * size.height),
            )
        }

        // Shooting star skimming the disc's upper-left, repeating.
        if (progress < 0.45f) {
            val t = progress / 0.45f
            val start = Offset(size.width * 0.36f, size.height * 0.30f)
            val end = Offset(size.width * 0.58f, size.height * 0.08f)
            val head = Offset(
                start.x + (end.x - start.x) * t,
                start.y + (end.y - start.y) * t,
            )
            val tail = Offset(head.x - size.width * 0.075f, head.y + size.height * 0.075f)
            val fade = (1f - t) * 0.9f
            drawLine(
                brush = Brush.linearGradient(
                    colors = listOf(Color.White.copy(alpha = 0f), Color.White.copy(alpha = fade)),
                    start = tail,
                    end = head,
                ),
                start = tail,
                end = head,
                strokeWidth = 3f,
                cap = StrokeCap.Round,
            )
        }
    }
}
