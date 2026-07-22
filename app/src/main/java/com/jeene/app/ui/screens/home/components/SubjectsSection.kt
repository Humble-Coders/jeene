package com.jeene.app.ui.screens.home.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Science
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jeene.app.ui.components.AtomGlyph
import com.jeene.app.ui.components.ProgressRing
import com.jeene.app.ui.components.TicketCardShape
import com.jeene.app.ui.theme.JeeneGradients
import com.jeene.app.ui.theme.PureWhite
import com.jeene.app.ui.theme.TextPrimary

private data class Subject(
    val name: String,
    val chapters: Int,
    val progress: Float,
    val gradient: Brush,
    // The glowing dot seated in the right-edge notch, tinted per subject.
    val notchDot: Color,
    val icon: @Composable (Color) -> Unit,
)

private val subjects: List<Subject> = listOf(
    Subject("Chemistry", 12, 0.65f, JeeneGradients.chemistryCard, Color(0xFF6E8BFF)) { tint ->
        Icon(Icons.Outlined.Science, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
    },
    Subject("Physics", 15, 0.70f, JeeneGradients.physicsCard, Color(0xFFA78BFA)) { tint ->
        AtomGlyph(modifier = Modifier.size(24.dp), color = tint, strokeWidth = 3f)
    },
    Subject("Biology", 14, 0.60f, JeeneGradients.biologyCard, Color(0xFF4FD1C5)) { tint ->
        Icon(Icons.Outlined.Eco, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
    },
)

@Composable
fun SubjectsSection(
    modifier: Modifier = Modifier,
    onSubjectClick: (String) -> Unit = {},
) {
    Column(modifier = modifier.fillMaxWidth()) {
        SectionHeader(title = "Subjects", modifier = Modifier.padding(horizontal = 20.dp))

        // Slightly tighter margins than the other sections: the reference subject cards
        // run nearly edge-to-edge, which also buys each card more width.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 14.dp)
                .padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            subjects.forEach { subject ->
                SubjectCard(
                    subject = subject,
                    modifier = Modifier.weight(1f),
                    onClick = { onSubjectClick(subject.name) },
                )
            }
        }
    }
}

@Composable
private fun SubjectCard(
    subject: Subject,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        label = "subjectCardScale",
    )

    Box(
        modifier = modifier
            .height(150.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick),
    ) {
        val cardShape = TicketCardShape(
            corner = 24.dp,
            notchRadius = 14.dp,
            notchLeft = false,
            notchRight = true,
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clip(cardShape)
                .background(subject.gradient)
                // Faint light rim tracing the card edge and the notch cavity.
                .border(1.dp, PureWhite.copy(alpha = 0.14f), cardShape)
                .padding(10.dp),
        ) {
            // Arrow lives across from the badge so the subject name below keeps the
            // full card width — the inline arrow left names one letter wide on 360dp.
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(PureWhite.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center,
                ) {
                    subject.icon(PureWhite)
                }
                Spacer(modifier = Modifier.weight(1f))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = PureWhite.copy(alpha = 0.8f),
                    modifier = Modifier.padding(top = 2.dp).size(14.dp),
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = subject.name,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = PureWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${subject.chapters} Chapters",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 9.5.sp),
                    color = PureWhite.copy(alpha = 0.8f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(end = 4.dp),
                )
                ProgressRing(
                    progress = subject.progress,
                    diameter = 32.dp,
                    stroke = 3.5.dp,
                    progressColor = PureWhite,
                    trackColor = PureWhite.copy(alpha = 0.25f),
                    labelStyle = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
            }
        }

        // Glowing accent dot seated in the right-edge ticket notch.
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .offset(x = 4.dp)
                .size(8.dp)
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(subject.notchDot.copy(alpha = 0.65f), subject.notchDot.copy(alpha = 0f)),
                            center = center,
                            radius = size.minDimension * 2f,
                        ),
                        radius = size.minDimension * 2f,
                    )
                }
                .background(subject.notchDot, CircleShape),
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String = "See all",
    onSeeAll: () -> Unit = {},
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = TextPrimary,
        )
        Spacer(modifier = Modifier.weight(1f))
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onSeeAll),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 2.dp).size(18.dp),
            )
        }
    }
}
