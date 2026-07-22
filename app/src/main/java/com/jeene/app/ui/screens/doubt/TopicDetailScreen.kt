package com.jeene.app.ui.screens.doubt

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jeene.app.R
import com.jeene.app.ui.components.GradientBorder
import com.jeene.app.ui.components.HeaderGlow
import com.jeene.app.ui.theme.Amber400
import com.jeene.app.ui.theme.BorderSubtle
import com.jeene.app.ui.theme.BorderViolet
import com.jeene.app.ui.theme.PureWhite
import com.jeene.app.ui.theme.SurfaceCard
import com.jeene.app.ui.theme.TextMuted
import com.jeene.app.ui.theme.TextPrimary
import com.jeene.app.ui.theme.TextSecondary
import com.jeene.app.ui.theme.Violet200
import com.jeene.app.ui.theme.Violet300
import com.jeene.app.ui.theme.Violet400
import com.jeene.app.ui.theme.Violet500
import com.jeene.app.ui.theme.Violet600

private val stepLabels = listOf(
    "Understand the basics",
    "Learn formulas",
    "Solve problems",
    "Practice questions",
    "Ask Jeene",
)

private val stepBubbles = listOf(
    "Let's learn the basics!",
    "Time for formulas!",
    "Let's solve together!",
    "Practice makes perfect!",
    "Ask me anything!",
)

private val stepTips = listOf(
    "Start with the basics. A strong foundation makes everything easier!",
    "Write each formula three times and say it aloud — it sticks!",
    "Don't peek at solutions too early. A little struggle is real learning!",
    "Practice like it's the real exam — set a timer and go!",
    "Stuck anywhere? I'm one tap away. Ask me anything, anytime!",
)

/** Screen 3 of the Doubt flow: the step-by-step journey for one topic. */
@Composable
internal fun TopicDetailScreen(
    doubt: OngoingDoubt,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val navBarInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    var selectedStep by rememberSaveable { mutableIntStateOf(0) }

    Box(modifier = modifier.fillMaxSize()) {
        // Planet glow + starfield backdrop behind the header area.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
                .clipToBounds(),
        ) {
            HeaderGlow(modifier = Modifier.fillMaxSize())
        }

        Image(
            painter = painterResource(id = R.drawable.avatar_mentor),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = 34.dp, end = 6.dp)
                .width(148.dp),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = navBarInset + 24.dp),
        ) {
            // Top bar: plain back + more.
            Row(
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp)
                    .padding(top = 10.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = TextPrimary,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onBack)
                        .padding(4.dp)
                        .size(24.dp),
                )
                Spacer(modifier = Modifier.weight(1f))
                Icon(
                    imageVector = Icons.Filled.MoreVert,
                    contentDescription = "More",
                    tint = TextPrimary,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { /* more */ }
                        .padding(4.dp)
                        .size(24.dp),
                )
            }

            // Title block, constrained so it never runs under the avatar.
            Column(
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .padding(top = 14.dp)
                    .fillMaxWidth(0.64f),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = doubt.title,
                        style = MaterialTheme.typography.headlineMedium.copy(fontSize = 26.sp, fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    Text(
                        text = doubt.subject,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = Violet300,
                        modifier = Modifier
                            .padding(start = 10.dp)
                            .clip(RoundedCornerShape(percent = 50))
                            .background(Violet500.copy(alpha = 0.16f))
                            .border(1.dp, BorderViolet, RoundedCornerShape(percent = 50))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
                Text(
                    text = doubt.detail,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }

            // Overall progress.
            Text(
                text = "Overall Progress",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .padding(top = 26.dp),
            )
            Row(
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SegmentedProgressBar(
                    progress = doubt.progress,
                    color = Violet400,
                    height = 8.dp,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "${doubt.percent}%",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                    modifier = Modifier.padding(start = 10.dp),
                )
            }

            StepsJourneyCard(
                selectedStep = selectedStep,
                onSelectStep = { selectedStep = it },
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .padding(top = 22.dp),
            )

            ResourcesCard(
                topicTitle = doubt.title,
                step = selectedStep,
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .padding(top = 18.dp),
            )

            TipCard(
                text = stepTips[selectedStep],
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .padding(top = 18.dp),
            )
        }
    }
}

/** Five numbered steps joined by dashed connectors; tapping a step selects it. */
@Composable
private fun StepsJourneyCard(
    selectedStep: Int,
    onSelectStep: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(22.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(SurfaceCard.copy(alpha = 0.6f))
            .border(1.dp, BorderSubtle, shape)
            .padding(horizontal = 10.dp, vertical = 18.dp),
        verticalAlignment = Alignment.Top,
    ) {
        stepLabels.forEachIndexed { index, label ->
            if (index > 0) {
                Canvas(
                    modifier = Modifier
                        .padding(top = 21.dp)
                        .width(14.dp)
                        .height(2.dp),
                ) {
                    drawLine(
                        color = PureWhite.copy(alpha = 0.25f),
                        start = Offset(0f, size.height / 2f),
                        end = Offset(size.width, size.height / 2f),
                        strokeWidth = 2.5f,
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 7f)),
                    )
                }
            }
            StepColumn(
                number = index + 1,
                label = label,
                active = index == selectedStep,
                onClick = { onSelectStep(index) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun StepColumn(
    number: Int,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .drawBehind {
                    if (active) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Violet500.copy(alpha = 0.5f), Color.Transparent),
                                radius = size.minDimension * 0.95f,
                            ),
                            radius = size.minDimension * 0.95f,
                        )
                    }
                }
                .clip(CircleShape)
                .background(if (active) Violet500.copy(alpha = 0.24f) else PureWhite.copy(alpha = 0.05f))
                .border(
                    width = if (active) 2.dp else 1.5.dp,
                    color = if (active) Violet400 else PureWhite.copy(alpha = 0.20f),
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "$number",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = if (active) PureWhite else TextSecondary,
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, lineHeight = 12.sp),
            color = if (active) TextPrimary else TextMuted,
            textAlign = TextAlign.Center,
            maxLines = 2,
            modifier = Modifier.padding(top = 8.dp),
        )
        if (active) {
            Box(
                modifier = Modifier
                    .padding(top = 6.dp)
                    .size(width = 26.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(Violet400),
            )
        }
    }
}

private data class TopicResource(
    val label: String,
    val title: String,
    val meta: String,
    val kind: ResourceKind,
)

private enum class ResourceKind { Pdf, Video, MindMap, Formula, Quiz }

private fun resourcesForStep(step: Int, topicTitle: String): List<TopicResource> = when (step) {
    0 -> listOf(
        TopicResource("Concept Note", "$topicTitle – Basics", "6 pages  •  Easy to understand", ResourceKind.Pdf),
        TopicResource("Video Lesson", "Introduction to $topicTitle", "by Jeene  •  12:45 min", ResourceKind.Video),
        TopicResource("Mind Map", "$topicTitle Overview", "Visual summary of all concepts", ResourceKind.MindMap),
        TopicResource("Formula Sheet", "Important Equations", "All key formulas in one place", ResourceKind.Formula),
        TopicResource("Quick Quiz", "Test your understanding", "5 Questions", ResourceKind.Quiz),
    )
    1 -> listOf(
        TopicResource("Formula Sheet", "Key Equations of $topicTitle", "All formulas with conditions", ResourceKind.Formula),
        TopicResource("Concept Note", "Derivations Made Easy", "4 pages  •  Step-by-step derivations", ResourceKind.Pdf),
        TopicResource("Video Lesson", "Applying the Formulas", "by Jeene  •  09:30 min", ResourceKind.Video),
        TopicResource("Memory Map", "Formula Connections", "How the equations relate", ResourceKind.MindMap),
        TopicResource("Quick Quiz", "Formula recall check", "5 Questions", ResourceKind.Quiz),
    )
    2 -> listOf(
        TopicResource("Video Lesson", "Problem-Solving Strategies", "by Jeene  •  14:20 min", ResourceKind.Video),
        TopicResource("Solved Examples", "10 Worked Problems", "Graded from easy to tricky", ResourceKind.Pdf),
        TopicResource("Approach Map", "Which method, when?", "Visual problem-solving guide", ResourceKind.MindMap),
        TopicResource("Quick Quiz", "Solve on your own", "5 Questions", ResourceKind.Quiz),
    )
    3 -> listOf(
        TopicResource("Practice Set", "$topicTitle Question Bank", "20 questions  •  Mixed difficulty", ResourceKind.Pdf),
        TopicResource("PYQs", "Previous Year Questions", "NEET 2015–2024  •  Topic-wise", ResourceKind.Pdf),
        TopicResource("Video Lesson", "Common Mistakes to Avoid", "by Jeene  •  07:45 min", ResourceKind.Video),
        TopicResource("Timed Quiz", "Exam-mode challenge", "10 Questions", ResourceKind.Quiz),
    )
    else -> listOf(
        TopicResource("Ask Jeene", "Start a doubt chat", "Instant step-by-step help, 24×7", ResourceKind.Video),
        TopicResource("Doubt History", "Your solved doubts", "Revisit earlier explanations", ResourceKind.MindMap),
        TopicResource("Summary Notes", "$topicTitle Recap", "2 pages  •  Quick revision", ResourceKind.Pdf),
    )
}

@Composable
private fun ResourcesCard(topicTitle: String, step: Int, modifier: Modifier = Modifier) {
    val resources = resourcesForStep(step, topicTitle)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(SurfaceCard),
    ) {
        // Soft violet shade from the top-right, echoing the mock's card lighting.
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(Violet500.copy(alpha = 0.24f), Color.Transparent),
                        center = Offset(900f, 0f),
                        radius = 900f,
                    ),
                ),
        )

        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Resources for this step ✨",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = stepBubbles[step],
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.SemiBold),
                    color = Color(0xFF241A45),
                    modifier = Modifier
                        .rotate(-4f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(PureWhite)
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                )
                Image(
                    painter = painterResource(id = R.drawable.avatar_mentor),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    alignment = Alignment.TopCenter,
                    modifier = Modifier
                        .padding(start = 6.dp)
                        .size(38.dp)
                        .clip(CircleShape)
                        .border(1.dp, Violet400.copy(alpha = 0.6f), CircleShape),
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                resources.forEach { resource ->
                    ResourceRow(resource)
                }
            }
        }

        GradientBorder(modifier = Modifier.matchParentSize(), cornerRadius = 24.dp)
    }
}

@Composable
private fun ResourceRow(resource: TopicResource) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color(0xFF1A1130))
            .border(1.dp, BorderSubtle, shape)
            .clickable { /* open resource */ }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ResourceTile(kind = resource.kind)

        Column(modifier = Modifier.weight(1f).padding(start = 12.dp, end = 8.dp)) {
            Text(
                text = resource.label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.SemiBold),
                color = Violet300,
            )
            Text(
                text = resource.title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 2.dp),
            )
            Text(
                text = resource.meta,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.5.sp),
                color = TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 2.dp),
            )
        }

        when (resource.kind) {
            ResourceKind.Pdf, ResourceKind.Formula -> {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "PDF",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.dp, BorderViolet, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                    Icon(
                        imageVector = Icons.Outlined.FileDownload,
                        contentDescription = "Download",
                        tint = Violet300,
                        modifier = Modifier.padding(top = 6.dp).size(18.dp),
                    )
                }
            }
            ResourceKind.Video -> {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Violet500.copy(alpha = 0.20f))
                        .border(1.dp, BorderViolet, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = "Play",
                        tint = Violet300,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
            ResourceKind.MindMap -> {
                Icon(
                    imageVector = Icons.Outlined.Visibility,
                    contentDescription = "View",
                    tint = Violet300,
                    modifier = Modifier.size(20.dp),
                )
            }
            ResourceKind.Quiz -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "5 Qs",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.dp, BorderViolet, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                    Icon(
                        imageVector = Icons.Filled.ChevronRight,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.padding(start = 4.dp).size(18.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun ResourceTile(kind: ResourceKind) {
    when (kind) {
        ResourceKind.Pdf -> SolidTile(shape = RoundedCornerShape(12.dp)) {
            Icon(Icons.Outlined.Description, contentDescription = null, tint = PureWhite, modifier = Modifier.size(22.dp))
        }
        ResourceKind.Video -> SolidTile(shape = CircleShape) {
            Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = PureWhite, modifier = Modifier.size(24.dp))
        }
        ResourceKind.MindMap -> Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Violet500.copy(alpha = 0.20f))
                .border(1.dp, BorderViolet, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Filled.Hub, contentDescription = null, tint = Violet200, modifier = Modifier.size(22.dp))
        }
        ResourceKind.Formula -> SolidTile(shape = RoundedCornerShape(12.dp)) {
            Text(
                text = "fx",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = FontFamily.Serif,
                    fontStyle = FontStyle.Italic,
                    fontWeight = FontWeight.Bold,
                ),
                color = PureWhite,
            )
        }
        ResourceKind.Quiz -> Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF2BB673), Color(0xFF15803D)))),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "?",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = PureWhite,
            )
        }
    }
}

@Composable
private fun SolidTile(shape: androidx.compose.ui.graphics.Shape, content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(shape)
            .background(Brush.linearGradient(listOf(Violet400, Violet600))),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

@Composable
private fun TipCard(text: String, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(20.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.linearGradient(listOf(Violet600.copy(alpha = 0.30f), Violet600.copy(alpha = 0.10f))),
            )
            .border(1.dp, BorderViolet, shape)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Amber400.copy(alpha = 0.18f))
                .border(1.dp, Amber400.copy(alpha = 0.4f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = "💡", fontSize = 18.sp)
        }
        Column(modifier = Modifier.weight(1f).padding(start = 12.dp, end = 8.dp)) {
            Text(
                text = "Tip from Jeene",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary,
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
        Image(
            painter = painterResource(id = R.drawable.avatar_mentor),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = Alignment.TopCenter,
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .border(1.dp, Violet400.copy(alpha = 0.5f), CircleShape),
        )
    }
}
