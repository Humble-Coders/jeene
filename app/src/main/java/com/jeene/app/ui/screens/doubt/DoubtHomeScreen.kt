package com.jeene.app.ui.screens.doubt

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.FilterAlt
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jeene.app.R
import com.jeene.app.ui.components.AtomGlyph
import com.jeene.app.ui.components.GradientBorder
import com.jeene.app.ui.theme.BorderSubtle
import com.jeene.app.ui.theme.JeeneGradients
import com.jeene.app.ui.theme.PureWhite
import com.jeene.app.ui.theme.SurfaceChip
import com.jeene.app.ui.theme.SurfaceInput
import com.jeene.app.ui.theme.TextMuted
import com.jeene.app.ui.theme.TextPrimary
import com.jeene.app.ui.theme.TextSecondary
import com.jeene.app.ui.theme.Violet200
import com.jeene.app.ui.theme.Violet300
import com.jeene.app.ui.theme.Violet400
import com.jeene.app.ui.theme.Violet500
import kotlin.random.Random

/** Screen 1 of the Doubt flow: hero banner, search, ongoing doubts, explore row. */
@Composable
internal fun DoubtHomeScreen(
    onAskJeene: () -> Unit,
    onOpenDoubt: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    var query by rememberSaveable { mutableStateOf("") }
    val navBarInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(modifier = modifier.fillMaxSize()) {
        DoubtBackdrop(modifier = Modifier.matchParentSize())

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            contentPadding = PaddingValues(bottom = navBarInset + 110.dp),
        ) {
        item {
            DoubtHeader(
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp)
                    .padding(top = 16.dp),
            )
        }

        item {
            AskJeeneBanner(
                onClick = onAskJeene,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }

        item {
            DoubtSearchBar(
                query = query,
                onQueryChange = { query = it },
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }

        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                DoubtSectionHeader(title = "Ongoing Doubts", actionLabel = "See all")
                Spacer(modifier = Modifier.height(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ongoingDoubts.forEachIndexed { index, doubt ->
                        OngoingDoubtCard(doubt = doubt, onClick = { onOpenDoubt(index) })
                    }
                }
            }
        }

        item {
            StuckBanner(
                onAskJeene = onAskJeene,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }

            item {
                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                    DoubtSectionHeader(title = "Explore by Subject", actionLabel = null)
                    Spacer(modifier = Modifier.height(12.dp))
                    ExploreBySubjectRow()
                }
            }
        }
    }
}

/**
 * Ambient backdrop for the doubt tab: violet washes, a starfield, and faint
 * question-theme doodles (chat bubbles, question marks, an atom).
 */
@Composable
private fun DoubtBackdrop(modifier: Modifier = Modifier) {
    val stars = remember {
        val random = Random(31)
        List(26) { Triple(random.nextFloat(), random.nextFloat(), random.nextFloat()) }
    }

    Box(modifier = modifier) {
        Canvas(modifier = Modifier.matchParentSize()) {
            // Colour washes.
            listOf(
                Triple(Offset(size.width * 0.92f, size.height * 0.02f), size.width * 0.75f, Violet500.copy(alpha = 0.18f)),
                Triple(Offset(size.width * 0.02f, size.height * 0.42f), size.width * 0.55f, Color(0xFFA21CAF).copy(alpha = 0.08f)),
                Triple(Offset(size.width * 0.88f, size.height * 0.88f), size.width * 0.55f, Violet500.copy(alpha = 0.12f)),
            ).forEach { (center, radius, color) ->
                drawCircle(
                    brush = Brush.radialGradient(listOf(color, Color.Transparent), center = center, radius = radius),
                    center = center,
                    radius = radius,
                )
            }

            // Starfield.
            stars.forEach { (fx, fy, fs) ->
                drawCircle(
                    color = PureWhite.copy(alpha = 0.14f + fs * 0.25f),
                    radius = 1f + fs * 2.2f,
                    center = Offset(fx * size.width, fy * size.height),
                )
            }

            // Chat-bubble outlines.
            listOf(
                Triple(Offset(size.width * 0.86f, size.height * 0.475f), 46.dp.toPx(), false),
                Triple(Offset(size.width * 0.06f, size.height * 0.640f), 34.dp.toPx(), true),
            ).forEach { (topLeft, width, flipped) ->
                val height = width * 0.62f
                val ink = Violet300.copy(alpha = 0.14f)
                drawRoundRect(
                    color = ink,
                    topLeft = topLeft,
                    size = Size(width, height),
                    cornerRadius = CornerRadius(height * 0.38f),
                    style = Stroke(width = 2.dp.toPx()),
                )
                val tailX = if (flipped) topLeft.x + width * 0.75f else topLeft.x + width * 0.25f
                drawLine(
                    color = ink,
                    start = Offset(tailX, topLeft.y + height),
                    end = Offset(tailX + (if (flipped) 8f else -8f), topLeft.y + height + 12f),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }

            // Sparkle diamonds.
            listOf(
                Offset(0.30f, 0.36f) to 8f,
                Offset(0.95f, 0.30f) to 6f,
                Offset(0.08f, 0.86f) to 7f,
            ).forEach { (fraction, s) ->
                val c = Offset(fraction.x * size.width, fraction.y * size.height)
                val path = Path().apply {
                    moveTo(c.x, c.y - s)
                    quadraticBezierTo(c.x + s * 0.22f, c.y - s * 0.22f, c.x + s, c.y)
                    quadraticBezierTo(c.x + s * 0.22f, c.y + s * 0.22f, c.x, c.y + s)
                    quadraticBezierTo(c.x - s * 0.22f, c.y + s * 0.22f, c.x - s, c.y)
                    quadraticBezierTo(c.x - s * 0.22f, c.y - s * 0.22f, c.x, c.y - s)
                    close()
                }
                drawPath(path, color = Violet200.copy(alpha = 0.45f))
            }
        }

        // Oversized faint question marks drifting behind the cards.
        Text(
            text = "?",
            fontSize = 74.sp,
            fontWeight = FontWeight.Bold,
            color = Violet400.copy(alpha = 0.08f),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 210.dp, end = 6.dp)
                .rotate(14f),
        )
        Text(
            text = "?",
            fontSize = 48.sp,
            fontWeight = FontWeight.Bold,
            color = Violet400.copy(alpha = 0.09f),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(bottom = 210.dp, start = 4.dp)
                .rotate(-16f),
        )

        AtomGlyph(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 320.dp, end = 8.dp)
                .size(38.dp),
            color = Violet300.copy(alpha = 0.20f),
            strokeWidth = 2f,
        )
    }
}

@Composable
private fun DoubtHeader(modifier: Modifier = Modifier) {
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Doubt ✨",
                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 26.sp, fontWeight = FontWeight.Bold),
                color = TextPrimary,
            )
            Text(
                text = "Get clarity. Build confidence.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
        NotificationBellButton()
    }
}

@Composable
private fun NotificationBellButton() {
    Box {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(SurfaceChip)
                .border(1.dp, BorderSubtle, RoundedCornerShape(16.dp))
                .clickable { /* notifications */ },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.Notifications,
                contentDescription = "Notifications",
                tint = TextPrimary,
                modifier = Modifier.size(24.dp),
            )
        }
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(6.dp)
                .size(9.dp)
                .clip(CircleShape)
                .background(Violet400)
                .border(2.dp, Color(0xFF0C0819), CircleShape),
        )
    }
}

/** Hero card: "Ask your doubt to Jeene" with the mentor over glowing rings. Tappable. */
@Composable
private fun AskJeeneBanner(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(232.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(
                Brush.linearGradient(listOf(Color(0xFF2C1760), Color(0xFF160B33))),
            )
            .clickable(onClick = onClick),
    ) {
        // Rings + glow + stars behind the avatar, right side of the card.
        Canvas(modifier = Modifier.fillMaxSize()) {
            val ringCenter = Offset(size.width * 0.70f, size.height * 0.52f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Violet500.copy(alpha = 0.35f), Color.Transparent),
                    center = ringCenter,
                    radius = size.width * 0.36f,
                ),
                center = ringCenter,
                radius = size.width * 0.36f,
            )
            drawCircle(
                color = Violet300.copy(alpha = 0.45f),
                center = ringCenter,
                radius = size.width * 0.245f,
                style = Stroke(width = 2.5f),
            )
            drawCircle(
                color = Violet300.copy(alpha = 0.22f),
                center = ringCenter,
                radius = size.width * 0.30f,
                style = Stroke(width = 1.5f),
            )
            // A few fixed stars around the rings.
            listOf(
                Offset(0.52f, 0.16f) to 2.4f,
                Offset(0.93f, 0.20f) to 1.8f,
                Offset(0.60f, 0.80f) to 1.6f,
                Offset(0.96f, 0.62f) to 2.0f,
                Offset(0.45f, 0.55f) to 1.4f,
            ).forEach { (fraction, radius) ->
                drawCircle(
                    color = PureWhite.copy(alpha = 0.6f),
                    radius = radius,
                    center = Offset(fraction.x * size.width, fraction.y * size.height),
                )
            }
            // Four-point sparkle near the top of the rings.
            val sparkle = Offset(size.width * 0.585f, size.height * 0.30f)
            val s = 7f
            val path = Path().apply {
                moveTo(sparkle.x, sparkle.y - s)
                quadraticBezierTo(sparkle.x + 1.5f, sparkle.y - 1.5f, sparkle.x + s, sparkle.y)
                quadraticBezierTo(sparkle.x + 1.5f, sparkle.y + 1.5f, sparkle.x, sparkle.y + s)
                quadraticBezierTo(sparkle.x - 1.5f, sparkle.y + 1.5f, sparkle.x - s, sparkle.y)
                quadraticBezierTo(sparkle.x - 1.5f, sparkle.y - 1.5f, sparkle.x, sparkle.y - s)
                close()
            }
            drawPath(path, color = Violet200.copy(alpha = 0.9f))
        }

        // Faint atom in the bottom-right corner, as in the mock.
        AtomGlyph(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 14.dp, bottom = 10.dp)
                .size(40.dp),
            color = Violet300.copy(alpha = 0.5f),
            strokeWidth = 2f,
        )

        Image(
            painter = painterResource(id = R.drawable.avatar_mentor),
            contentDescription = "Jeene, your AI mentor",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 6.dp)
                .width(172.dp),
        )

        Column(
            modifier = Modifier
                .fillMaxWidth(0.56f)
                .padding(start = 20.dp, top = 22.dp),
        ) {
            Text(
                text = "Ask your doubt to",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = TextPrimary,
            )
            Text(
                text = "Jeene ✨",
                style = MaterialTheme.typography.headlineLarge.copy(fontSize = 34.sp),
                color = Violet200,
            )
            Text(
                text = "Your AI mentor is here to help you understand any topic, anytime!",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                modifier = Modifier.padding(top = 10.dp),
            )
            Spacer(modifier = Modifier.height(14.dp))
            ChatBubbleGlyph()
        }

        GradientBorder(modifier = Modifier.matchParentSize(), cornerRadius = 26.dp)
    }
}

@Composable
private fun ChatBubbleGlyph() {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Violet500.copy(alpha = 0.30f))
            .border(1.dp, Violet300.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(3) {
            Box(
                modifier = Modifier
                    .size(4.dp)
                    .clip(CircleShape)
                    .background(Violet200),
            )
        }
    }
}

@Composable
private fun DoubtSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .background(SurfaceInput, RoundedCornerShape(28.dp))
                .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = null,
                tint = TextSecondary,
                modifier = Modifier.size(22.dp),
            )
            Box(
                modifier = Modifier.weight(1f).padding(start = 12.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = "Search your doubt topic...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.merge(TextStyle(color = TextPrimary)),
                    cursorBrush = SolidColor(Violet300),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Icon(
                imageVector = Icons.Outlined.FilterAlt,
                contentDescription = "Filters",
                tint = Violet300,
                modifier = Modifier.size(22.dp),
            )
        }
        GradientBorder(modifier = Modifier.matchParentSize(), cornerRadius = 28.dp)
    }
}

@Composable
private fun DoubtSectionHeader(title: String, actionLabel: String?, onAction: () -> Unit = {}) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = TextPrimary,
        )
        Spacer(modifier = Modifier.weight(1f))
        if (actionLabel != null) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onAction),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = Violet300,
                )
                Icon(
                    imageVector = Icons.Filled.ChevronRight,
                    contentDescription = null,
                    tint = Violet300,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
private fun OngoingDoubtCard(doubt: OngoingDoubt, onClick: () -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.horizontalGradient(
                    listOf(doubt.accentDark.copy(alpha = 0.36f), Color(0xFF120B26)),
                ),
            )
            .border(1.dp, doubt.accentLight.copy(alpha = 0.30f), shape)
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Steps badge.
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Brush.verticalGradient(listOf(doubt.accentLight, doubt.accentDark))),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${doubt.steps}",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = PureWhite,
                )
                Text(
                    text = "Steps",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, lineHeight = 10.sp),
                    color = PureWhite.copy(alpha = 0.9f),
                )
            }
        }

        Box(
            modifier = Modifier
                .padding(horizontal = 10.dp)
                .width(1.dp)
                .height(46.dp)
                .background(PureWhite.copy(alpha = 0.14f)),
        )

        // Subject icon circle.
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(doubt.accentLight.copy(alpha = 0.16f))
                .border(1.dp, doubt.accentLight.copy(alpha = 0.45f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            DoubtGlyphIcon(glyph = doubt.glyph, tint = glyphTint(doubt.accentLight), size = 24.dp)
        }

        Column(modifier = Modifier.weight(1f).padding(start = 12.dp, end = 4.dp)) {
            Text(
                text = doubt.title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${doubt.subject}  •  ${doubt.detail}",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 2.dp),
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 8.dp),
            ) {
                SegmentedProgressBar(
                    progress = doubt.progress,
                    color = doubt.accentLight,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "${doubt.percent}%",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = TextSecondary,
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
        }

        Icon(
            imageVector = Icons.Filled.ChevronRight,
            contentDescription = null,
            tint = TextSecondary,
            modifier = Modifier.size(20.dp),
        )
    }
}

/** Light lavender call-out card with the Ask Jeene action. */
@Composable
private fun StuckBanner(onAskJeene: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Brush.linearGradient(listOf(Color(0xFFF0EAFF), Color(0xFFDDD0F6)))),
    ) {
        // Hand-drawn curved arrow + sparkle pointing toward the button.
        Canvas(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 12.dp, end = 78.dp)
                .size(width = 40.dp, height = 18.dp),
        ) {
            val path = Path().apply {
                moveTo(0f, size.height * 0.9f)
                quadraticBezierTo(size.width * 0.55f, -size.height * 0.4f, size.width, size.height * 0.55f)
            }
            drawPath(path, color = Color(0xFF6D28D9).copy(alpha = 0.55f), style = Stroke(width = 3f, cap = StrokeCap.Round))
            drawLine(
                color = Color(0xFF6D28D9).copy(alpha = 0.55f),
                start = Offset(size.width, size.height * 0.55f),
                end = Offset(size.width - 8f, size.height * 0.30f),
                strokeWidth = 3f,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = Color(0xFF6D28D9).copy(alpha = 0.55f),
                start = Offset(size.width, size.height * 0.55f),
                end = Offset(size.width - 10f, size.height * 0.85f),
                strokeWidth = 3f,
                cap = StrokeCap.Round,
            )
        }

        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(PureWhite),
                contentAlignment = Alignment.Center,
            ) {
                Text(text = "💡", fontSize = 22.sp)
            }
            Column(modifier = Modifier.weight(1f).padding(start = 12.dp, end = 8.dp)) {
                Text(
                    text = "Stuck on something?",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color(0xFF241A45),
                )
                Text(
                    text = "Ask Jeene and get step-by-step guidance with easy explanations.",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = Color(0xFF4A3D6E),
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(percent = 50))
                    .background(JeeneGradients.primaryButton)
                    .clickable(onClick = onAskJeene)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
            ) {
                Text(
                    text = "Ask Jeene",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    color = PureWhite,
                    maxLines = 1,
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = PureWhite,
                    modifier = Modifier.padding(start = 4.dp).size(14.dp),
                )
            }
        }
    }
}

private data class ExploreSubject(
    val name: String,
    val topics: String,
    val gradient: List<Color>,
    val glyph: DoubtGlyph,
    val accent: Color,
)

private val exploreSubjects = listOf(
    ExploreSubject("Physics", "25+ Topics", listOf(Color(0xFF6D3BEB), Color(0xFF3B1D74)), DoubtGlyph.Atom, Color(0xFFA78BFA)),
    ExploreSubject("Chemistry", "30+ Topics", listOf(Color(0xFFB02A5E), Color(0xFF641436)), DoubtGlyph.Flask, Color(0xFFF9A8D4)),
    ExploreSubject("Biology", "20+ Topics", listOf(Color(0xFF19985F), Color(0xFF0B4A32)), DoubtGlyph.Leaf, Color(0xFF6EE7B7)),
)

@Composable
private fun ExploreBySubjectRow() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        exploreSubjects.forEach { subject ->
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.linearGradient(subject.gradient))
                    .border(1.dp, PureWhite.copy(alpha = 0.12f), RoundedCornerShape(18.dp))
                    .clickable { /* explore subject */ }
                    .padding(horizontal = 8.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(PureWhite.copy(alpha = 0.14f))
                        .border(1.dp, PureWhite.copy(alpha = 0.28f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    DoubtGlyphIcon(glyph = subject.glyph, tint = PureWhite, size = 16.dp)
                }
                Column(modifier = Modifier.weight(1f).padding(start = 6.dp)) {
                    Text(
                        text = subject.name,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.SemiBold),
                        color = PureWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = subject.topics,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp, lineHeight = 11.sp),
                        color = PureWhite.copy(alpha = 0.75f),
                        maxLines = 1,
                    )
                }
                Icon(
                    imageVector = Icons.Filled.ChevronRight,
                    contentDescription = null,
                    tint = PureWhite.copy(alpha = 0.8f),
                    modifier = Modifier.size(12.dp),
                )
            }
        }
    }
}
