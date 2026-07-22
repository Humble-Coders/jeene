package com.jeene.app.ui.screens.home.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jeene.app.ui.theme.Amber400
import com.jeene.app.ui.theme.BorderSubtle
import com.jeene.app.ui.theme.BorderViolet
import com.jeene.app.ui.theme.JeeneGradients
import com.jeene.app.ui.theme.PureWhite
import com.jeene.app.ui.theme.SurfaceCard
import com.jeene.app.ui.theme.SurfaceChip
import com.jeene.app.ui.theme.TextPrimary
import com.jeene.app.ui.theme.TextSecondary
import com.jeene.app.ui.theme.Violet300
import com.jeene.app.ui.theme.Violet400
import com.jeene.app.ui.theme.Violet500
import com.jeene.app.ui.theme.Violet600
import com.jeene.app.ui.theme.Violet700

@Composable
fun TodaysPyqCard(
    subject: String,
    topic: String,
    difficulty: Int,
    xp: Int,
    modifier: Modifier = Modifier,
    onAttempt: () -> Unit = {},
) {
    val cardShape = RoundedCornerShape(24.dp)
    // Two stacked rows instead of three columns: on narrow phones the badge + XP chip +
    // button would otherwise squeeze the weighted text column to nothing.
    Column(
        modifier = modifier
            .fillMaxWidth()
            // Violet-tinted lift so the card reads as floating above the canvas, matching
            // the glow already used on the Attempt Now button and the active nav pill.
            .shadow(
                elevation = 18.dp,
                shape = cardShape,
                clip = false,
                ambientColor = Violet500,
                spotColor = Violet500,
            )
            .clip(cardShape)
            .background(SurfaceCard)
            .border(1.dp, BorderViolet, cardShape)
            .padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.Top) {
            BookBadgeIcon()

            Column(modifier = Modifier.weight(1f).padding(start = 12.dp, end = 8.dp)) {
                Text(
                    text = "Today's PYQ",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "$subject • $topic",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }

            XpBadge(xp = xp)
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = "Difficulty:",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1,
                )
                DifficultyStars(filled = difficulty, modifier = Modifier.padding(start = 6.dp))
            }
            AttemptNowButton(onClick = onAttempt)
        }
    }
}

// Stacked-documents motif approximating the reference's 3D "PYQ papers" asset.
@Composable
private fun BookBadgeIcon() {
    Box(modifier = Modifier.size(56.dp)) {
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(width = 34.dp, height = 42.dp)
                .offset(x = (-6).dp, y = (-2).dp)
                .rotate(-9f)
                .clip(RoundedCornerShape(6.dp))
                .background(Violet700),
        )
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(width = 34.dp, height = 42.dp)
                .offset(x = (-2).dp, y = (-1).dp)
                .rotate(-4f)
                .clip(RoundedCornerShape(6.dp))
                .background(Violet600),
        )
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .size(width = 34.dp, height = 42.dp)
                .offset(x = 3.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(Brush.linearGradient(listOf(Violet400, Violet600)))
                .border(1.dp, Violet300.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
                .padding(horizontal = 6.dp, vertical = 7.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            repeat(3) { index ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth(if (index == 2) 0.6f else 1f)
                        .height(2.dp)
                        .clip(RoundedCornerShape(1.dp))
                        .background(PureWhite.copy(alpha = 0.3f)),
                )
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(x = 3.dp, y = (-4).dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Violet700)
                .padding(horizontal = 4.dp, vertical = 1.dp),
        ) {
            Text(
                text = "PYQ",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.sp,
                    lineHeight = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                ),
                color = PureWhite,
            )
        }
    }
}

@Composable
private fun DifficultyStars(filled: Int, modifier: Modifier = Modifier) {
    Row(modifier = modifier) {
        repeat(5) { index ->
            Icon(
                imageVector = if (index < filled) Icons.Filled.Star else Icons.Filled.StarBorder,
                contentDescription = null,
                tint = if (index < filled) Amber400 else TextSecondary.copy(alpha = 0.5f),
                modifier = Modifier.size(14.dp),
            )
        }
    }
}

@Composable
private fun XpBadge(xp: Int) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(SurfaceChip)
            .border(1.dp, BorderSubtle, RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 6.dp),
    ) {
        Text(
            text = "+$xp XP",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = Amber400,
        )
        Icon(
            imageVector = Icons.Filled.Bolt,
            contentDescription = null,
            tint = Amber400,
            modifier = Modifier.padding(start = 2.dp).size(14.dp),
        )
    }
}

@Composable
private fun AttemptNowButton(onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        label = "attemptPressScale",
    )
    val shape = RoundedCornerShape(percent = 50)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(10.dp, shape, ambientColor = Violet500, spotColor = Violet500)
            .clip(shape)
            .background(JeeneGradients.primaryButton)
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick,
            )
            .padding(horizontal = 14.dp, vertical = 11.dp),
    ) {
        Text(
            text = "Attempt Now",
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            color = PureWhite,
            maxLines = 1,
        )
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = null,
            tint = PureWhite,
            modifier = Modifier.padding(start = 6.dp).size(16.dp),
        )
    }
}
