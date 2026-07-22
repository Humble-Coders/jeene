package com.jeene.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.jeene.app.ui.navigation.JeeneDestination
import com.jeene.app.ui.theme.BorderSubtle
import com.jeene.app.ui.theme.BorderViolet
import com.jeene.app.ui.theme.JeeneGradients
import com.jeene.app.ui.theme.PureWhite
import com.jeene.app.ui.theme.SurfaceInput
import com.jeene.app.ui.theme.TextMuted
import com.jeene.app.ui.theme.Violet500

/**
 * Floating pill nav bar. All four tabs show icon over label; the selected tab sits in a
 * glowing violet pill that fades and scales in, matching the reference.
 */
@Composable
fun FloatingBottomBar(
    selected: JeeneDestination,
    onSelect: (JeeneDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    val barShape = RoundedCornerShape(percent = 50)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 70.dp, max = 70.dp)
            .shadow(elevation = 24.dp, shape = barShape, clip = false)
            .clip(barShape)
            // Translucent enough that the frosted strip's blur shows through the bar.
            .background(SurfaceInput.copy(alpha = 0.72f))
            .border(1.dp, BorderSubtle, barShape)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        JeeneDestination.entries.forEach { destination ->
            BottomBarItem(
                destination = destination,
                isSelected = destination == selected,
                onClick = { onSelect(destination) },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(horizontal = 2.dp),
            )
        }
    }
}

@Composable
private fun BottomBarItem(
    destination: JeeneDestination,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val selectedProgress by animateFloatAsState(
        targetValue = if (isSelected) 1f else 0f,
        animationSpec = tween(durationMillis = 250),
        label = "selectedProgress",
    )
    val tint by animateColorAsState(
        targetValue = if (isSelected) PureWhite else TextMuted,
        animationSpec = tween(durationMillis = 250),
        label = "tint",
    )
    val pillShape = RoundedCornerShape(percent = 50)
    Column(
        modifier = modifier
            .scale(0.92f + 0.08f * selectedProgress)
            .shadow(
                elevation = 16.dp * selectedProgress,
                shape = pillShape,
                clip = false,
                ambientColor = Violet500,
                spotColor = Violet500,
            )
            // Colored shadows are API 28+; this radial glow keeps the violet halo
            // visible on API 24-27 too.
            .drawBehind {
                if (selectedProgress > 0f) {
                    val expand = 10.dp.toPx()
                    drawRoundRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Violet500.copy(alpha = 0.40f * selectedProgress),
                                Color.Transparent,
                            ),
                            center = center,
                            radius = size.maxDimension * 0.75f,
                        ),
                        topLeft = Offset(-expand, -expand),
                        size = Size(size.width + expand * 2, size.height + expand * 2),
                        cornerRadius = CornerRadius((size.height + expand * 2) / 2f),
                    )
                }
            }
            .clip(pillShape)
            .background(brush = JeeneGradients.primaryButton, alpha = selectedProgress)
            .border(1.dp, BorderViolet.copy(alpha = BorderViolet.alpha * selectedProgress), pillShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = destination.icon,
            contentDescription = destination.label,
            tint = tint,
            modifier = Modifier.size(24.dp),
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = destination.label,
            style = MaterialTheme.typography.labelSmall,
            color = tint,
            maxLines = 1,
        )
    }
}
