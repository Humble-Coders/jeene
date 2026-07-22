package com.jeene.app.ui.screens.subject

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Route
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jeene.app.R
import com.jeene.app.ui.components.ProgressRing
import com.jeene.app.ui.theme.BorderSubtle
import com.jeene.app.ui.theme.BorderViolet
import com.jeene.app.ui.theme.JeeneGradients
import com.jeene.app.ui.theme.PureWhite
import com.jeene.app.ui.theme.SurfaceCard
import com.jeene.app.ui.theme.SurfaceChip
import com.jeene.app.ui.theme.TextMuted
import com.jeene.app.ui.theme.TextPrimary
import com.jeene.app.ui.theme.TextSecondary
import com.jeene.app.ui.theme.Violet200
import com.jeene.app.ui.theme.Violet300
import com.jeene.app.ui.theme.Violet400
import com.jeene.app.ui.theme.Violet500

private val InkDark = Color(0xFF1A1428)
private val InkSoft = Color(0xFF6A6580)

private data class ChapterTopic(
    val title: String,
    val emoji: String,
    val minutes: Int,
    val subtopics: Int,
    val percent: Int,
    val badge: Color,
)

private val defaultTopics = listOf(
    ChapterTopic("Physical World and Measurements", "📋", 25, 5, 60, Color(0xFF7C3AED)),
    ChapterTopic("Kinematics", "🏃", 30, 4, 20, Color(0xFF8B5CF6)),
    ChapterTopic("Laws of Motion", "🎱", 30, 4, 0, Color(0xFFEC4899)),
    ChapterTopic("Work, Energy and Power", "⚡", 28, 5, 0, Color(0xFF3B82F6)),
    ChapterTopic("Motion of System of Particles", "⚛️", 32, 4, 0, Color(0xFFF59E0B)),
    ChapterTopic("Gravitation", "🪐", 28, 4, 0, Color(0xFF14B8A6)),
    ChapterTopic("Mechanical Properties of Solids", "🧱", 26, 4, 0, Color(0xFF8B5CF6)),
    ChapterTopic("Thermodynamics", "🔥", 30, 5, 0, Color(0xFFEC4899)),
    ChapterTopic("Oscillations and Waves", "🌊", 30, 4, 0, Color(0xFF3B82F6)),
)

// Authentic NCERT subtopics for Biology chapter 02, Biological Classification.
private val biologicalClassificationTopics = listOf(
    ChapterTopic("Basis of Classification", "📋", 20, 4, 60, Color(0xFF7C3AED)),
    ChapterTopic("Five Kingdom Classification", "🗂️", 25, 5, 20, Color(0xFF8B5CF6)),
    ChapterTopic("Kingdom Monera", "🦠", 30, 5, 0, Color(0xFFEC4899)),
    ChapterTopic("Kingdom Protista", "🧫", 25, 4, 0, Color(0xFF3B82F6)),
    ChapterTopic("Kingdom Fungi", "🍄", 28, 5, 0, Color(0xFFF59E0B)),
    ChapterTopic("Kingdom Plantae", "🌿", 22, 4, 0, Color(0xFF14B8A6)),
    ChapterTopic("Kingdom Animalia", "🐾", 24, 4, 0, Color(0xFF8B5CF6)),
    ChapterTopic("Viruses and Viroids", "🧬", 26, 4, 0, Color(0xFFEC4899)),
    ChapterTopic("Lichens", "🍀", 18, 3, 0, Color(0xFF3B82F6)),
)

/** Authentic per-chapter topics where we have them; a sensible default otherwise. */
private fun topicsFor(journey: SubjectJourney, chapterIndex: Int): List<ChapterTopic> =
    when {
        journey.name == "Biology" && chapterIndex == 1 -> biologicalClassificationTopics
        else -> defaultTopics
    }

private data class TopicResourceTile(val emoji: String, val name: String, val detail: String)

private val resourceTiles = listOf(
    TopicResourceTile("📘", "Notes", "Detailed study notes"),
    TopicResourceTile("📗", "Short Notes", "Quick revision notes"),
    TopicResourceTile("🎬", "Video Lectures", "Concepts explained step-by-step"),
    TopicResourceTile("📕", "PYQs", "Previous year questions"),
    TopicResourceTile("📋", "Question Bank", "Practice questions to test your skills"),
    TopicResourceTile("🏆", "Quiz", "Take a quiz and challenge yourself"),
)

/**
 * Topics inside one chapter: a timeline of expandable topic cards. All cards start
 * collapsed; tapping one opens its white "Explore this topic" panel.
 */
@Composable
internal fun ChapterTopicsScreen(
    journey: SubjectJourney,
    chapterIndex: Int,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val chapter = journey.chapters[chapterIndex.coerceIn(journey.chapters.indices)]
    val topics = remember(journey.name, chapterIndex) { topicsFor(journey, chapterIndex) }
    val navBarInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    var expandedIndex by rememberSaveable { mutableIntStateOf(-1) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = navBarInset + 28.dp),
    ) {
        // Top bar.
        Row(
            modifier = Modifier
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TopBarSquare(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = TextPrimary, modifier = Modifier.size(22.dp))
            }
            Text(
                text = buildAnnotatedString {
                    append("Chapter %02d".format(chapterIndex + 1))
                    withStyle(SpanStyle(color = TextMuted)) { append("  •  ") }
                    withStyle(SpanStyle(color = Violet300)) { append(chapter.title) }
                },
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
            )
            TopBarSquare(onClick = { /* bookmark */ }) {
                Icon(Icons.Outlined.BookmarkBorder, "Bookmark", tint = TextPrimary, modifier = Modifier.size(22.dp))
            }
        }

        // Progress card + rocket.
        Row(
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .padding(top = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(SurfaceCard)
                    .border(1.dp, BorderSubtle, RoundedCornerShape(20.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(Violet500.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Outlined.Route, null, tint = Violet300, modifier = Modifier.size(22.dp))
                }
                Column(modifier = Modifier.weight(1f).padding(start = 10.dp, end = 8.dp)) {
                    Text(
                        text = "Your Progress",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                    )
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = Violet300, fontWeight = FontWeight.Bold)) { append("3") }
                            append(" / ")
                            withStyle(SpanStyle(color = Violet300, fontWeight = FontWeight.Bold)) { append("${topics.size}") }
                            append(" Topics Completed")
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                        color = TextSecondary,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
                ProgressRing(
                    progress = 0.33f,
                    diameter = 54.dp,
                    stroke = 5.dp,
                    progressColor = Violet400,
                    trackColor = PureWhite.copy(alpha = 0.12f),
                )
            }
            Box(modifier = Modifier.padding(start = 10.dp), contentAlignment = Alignment.Center) {
                Text(text = "🚀", fontSize = 36.sp, modifier = Modifier.rotate(-8f))
                Text(
                    text = "✦",
                    color = Violet200,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(bottom = 58.dp, end = 44.dp),
                )
            }
        }

        // Section header.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(top = 18.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Topics in this Chapter ✦",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary,
                modifier = Modifier.weight(1f),
            )
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "3 / ${topics.size} Completed",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = TextSecondary,
                )
                Box(
                    modifier = Modifier
                        .padding(top = 3.dp)
                        .size(width = 44.dp, height = 3.dp)
                        .clip(CircleShape)
                        .background(Violet400),
                )
            }
        }

        // Timeline of topics.
        topics.forEachIndexed { index, topic ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 20.dp)
                    .height(IntrinsicSize.Min),
            ) {
                TimelineRail(
                    active = index == 0,
                    modifier = Modifier
                        .width(30.dp)
                        .fillMaxHeight(),
                )
                Column(modifier = Modifier.weight(1f)) {
                    TopicCard(
                        index = index,
                        topic = topic,
                        expanded = expandedIndex == index,
                        onToggle = { expandedIndex = if (expandedIndex == index) -1 else index },
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun TopBarSquare(onClick: () -> Unit, content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(SurfaceChip)
            .border(1.dp, BorderSubtle, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

/** Dashed vertical rail with a node dot aligned to the card header. */
@Composable
private fun TimelineRail(active: Boolean, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val x = size.width * 0.55f
        drawLine(
            color = PureWhite.copy(alpha = 0.15f),
            start = Offset(x, 0f),
            end = Offset(x, size.height),
            strokeWidth = 1.5.dp.toPx(),
            cap = StrokeCap.Round,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 8f)),
        )
        val dotY = 40.dp.toPx()
        if (active) {
            drawCircle(color = Violet500, radius = 8.dp.toPx(), center = Offset(x, dotY))
            drawCircle(color = PureWhite, radius = 4.dp.toPx(), center = Offset(x, dotY))
        } else {
            drawCircle(color = Color(0xFF3C3654), radius = 5.dp.toPx(), center = Offset(x, dotY))
        }
    }
}

@Composable
private fun TopicCard(
    index: Int,
    topic: ChapterTopic,
    expanded: Boolean,
    onToggle: () -> Unit,
) {
    val shape = RoundedCornerShape(22.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Brush.linearGradient(listOf(Color(0xFF1B1230), Color(0xFF140D26))))
            .border(1.dp, if (expanded) BorderViolet else BorderSubtle, shape),
    ) {
        // Header (always visible, toggles the panel).
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggle)
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(topic.badge),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "%02d".format(index + 1),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                    color = PureWhite,
                )
            }
            Text(
                text = topic.emoji,
                fontSize = 26.sp,
                modifier = Modifier.padding(start = 8.dp),
            )
            Column(modifier = Modifier.weight(1f).padding(start = 10.dp, end = 8.dp)) {
                Text(
                    text = topic.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, lineHeight = 18.sp),
                    color = TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 4.dp),
                ) {
                    Icon(Icons.Outlined.Schedule, null, tint = TextMuted, modifier = Modifier.size(12.dp))
                    Text(
                        text = "${topic.minutes} min",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = TextSecondary,
                        modifier = Modifier.padding(start = 4.dp),
                    )
                    Text(
                        text = "  •  ${topic.subtopics} Subtopics",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = TextSecondary,
                    )
                }
                if (expanded && topic.percent in 1..99) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .padding(top = 8.dp)
                            .clip(RoundedCornerShape(percent = 50))
                            .background(Violet500.copy(alpha = 0.22f))
                            .border(1.dp, BorderViolet, RoundedCornerShape(percent = 50))
                            .padding(horizontal = 9.dp, vertical = 4.dp),
                    ) {
                        Box(
                            modifier = Modifier.size(12.dp).clip(CircleShape).background(Violet500),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Filled.PlayArrow, null, tint = PureWhite, modifier = Modifier.size(8.dp))
                        }
                        Text(
                            text = "In Progress",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.SemiBold),
                            color = Violet300,
                            modifier = Modifier.padding(start = 5.dp),
                        )
                    }
                }
            }
            ProgressRing(
                progress = topic.percent / 100f,
                diameter = 44.dp,
                stroke = 4.dp,
                progressColor = Violet400,
                trackColor = PureWhite.copy(alpha = 0.12f),
                labelStyle = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
            )
            Box(
                modifier = Modifier
                    .padding(start = 8.dp)
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(SurfaceChip)
                    .border(1.dp, BorderSubtle, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    tint = TextPrimary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }

        // White explore panel.
        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut(),
        ) {
            ExploreTopicPanel(
                modifier = Modifier.padding(start = 10.dp, end = 10.dp, bottom = 12.dp),
            )
        }
    }
}

@Composable
private fun ExploreTopicPanel(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.linearGradient(listOf(Color(0xFFFBFAFF), Color(0xFFF0EBFB))))
            .padding(10.dp),
    ) {
        Text(
            text = "Explore this topic ✦",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = InkDark,
            modifier = Modifier.padding(start = 4.dp, top = 2.dp),
        )

        resourceTiles.chunked(3).forEach { rowTiles ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                rowTiles.forEach { tile ->
                    ResourceTile(tile = tile, modifier = Modifier.weight(1f).fillMaxHeight())
                }
            }
        }

        // Tip banner with the mentor.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            Image(
                painter = painterResource(id = R.drawable.avatar_mentor),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopCenter,
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .border(1.5.dp, Violet400.copy(alpha = 0.6f), CircleShape),
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 8.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFEDE6FC))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
            ) {
                Text(text = "💡", fontSize = 12.sp)
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = Violet500, fontWeight = FontWeight.Bold)) { append("Tip: ") }
                        append("Start with Notes, then try the Quiz to test yourself!")
                    },
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, lineHeight = 12.sp),
                    color = InkDark,
                    modifier = Modifier.weight(1f).padding(start = 5.dp),
                )
                Box(
                    modifier = Modifier
                        .padding(start = 6.dp)
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(JeeneGradients.primaryButton)
                        .clickable { /* start */ },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Start",
                        tint = PureWhite,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun ResourceTile(tile: TopicResourceTile, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(PureWhite)
            .border(1.dp, InkDark.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
            .clickable { /* open resource */ }
            .padding(8.dp),
    ) {
        Text(text = tile.emoji, fontSize = 20.sp)
        Text(
            text = tile.name,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
            color = InkDark,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 5.dp),
        )
        Text(
            text = tile.detail,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, lineHeight = 10.sp),
            color = InkSoft,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 2.dp),
        )
        Spacer(modifier = Modifier.weight(1f))
        Box(
            modifier = Modifier
                .align(Alignment.End)
                .padding(top = 5.dp)
                .size(20.dp)
                .clip(CircleShape)
                .background(Violet500.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = Violet500,
                modifier = Modifier.size(12.dp),
            )
        }
    }
}
