package com.jeene.app.ui.screens.subject

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jeene.app.R
import com.jeene.app.ui.components.AtomGlyph
import com.jeene.app.ui.theme.BorderSubtle
import com.jeene.app.ui.theme.Canvas as CanvasColor
import com.jeene.app.ui.theme.PureWhite
import com.jeene.app.ui.theme.SurfaceChip
import com.jeene.app.ui.theme.TextPrimary
import com.jeene.app.ui.theme.TextSecondary
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.launch

internal data class Chapter(
    val title: String,
    val emoji: String,
    val minutes: Int,
)

internal data class SubjectJourney(
    val name: String,
    val tagline: String,
    val accent: Color,
    val deep: Color,
    val backdropTop: Color,
    val bubbleText: String,
    val chapters: List<Chapter>,
)

internal val subjectJourneys = listOf(
    SubjectJourney(
        name = "Biology",
        tagline = "Explore the living world",
        accent = Color(0xFF8CD867),
        deep = Color(0xFF3E9B4F),
        backdropTop = Color(0xFF0D2415),
        bubbleText = "Curious minds grow here! Pick any chapter to begin.",
        chapters = listOf(
            Chapter("The Living World", "🍃", 25),
            Chapter("Biological Classification", "🧫", 30),
            Chapter("Plant Kingdom", "🪴", 28),
            Chapter("Animal Kingdom", "🦌", 32),
            Chapter("Morphology of Flowering Plants", "🌸", 27),
            Chapter("Anatomy of Flowering Plants", "🌿", 30),
            Chapter("Structural Organisation in Animals", "🐸", 26),
            Chapter("Cell: The Unit of Life", "🦠", 30),
            Chapter("Biomolecules", "🧬", 33),
            Chapter("Cell Cycle and Cell Division", "🔬", 29),
            Chapter("Transport in Plants", "💧", 24),
            Chapter("Mineral Nutrition", "🌱", 22),
            Chapter("Photosynthesis in Higher Plants", "☀️", 35),
            Chapter("Human Physiology", "🫀", 40),
        ),
    ),
    SubjectJourney(
        name = "Physics",
        tagline = "Understand the laws that shape our universe",
        accent = Color(0xFFA78BFA),
        deep = Color(0xFF7C3AED),
        backdropTop = Color(0xFF1C0E3D),
        bubbleText = "Physics is everywhere! Explore what interests you.",
        chapters = listOf(
            Chapter("Physical World", "📏", 22),
            Chapter("Units and Measurements", "📐", 25),
            Chapter("Motion in a Straight Line", "🌀", 30),
            Chapter("Motion in a Plane", "🎯", 28),
            Chapter("Laws of Motion", "🎱", 30),
            Chapter("Work, Energy and Power", "⚡", 28),
            Chapter("System of Particles and Rotational Motion", "🔄", 32),
            Chapter("Gravitation", "🪐", 28),
            Chapter("Mechanical Properties of Solids", "🧱", 26),
            Chapter("Mechanical Properties of Fluids", "💧", 27),
            Chapter("Thermal Properties of Matter", "🌡️", 25),
            Chapter("Thermodynamics", "🔥", 30),
            Chapter("Oscillations", "⏱️", 30),
            Chapter("Waves", "🌊", 35),
        ),
    ),
    SubjectJourney(
        name = "Chemistry",
        tagline = "Matter, reactions and transformations",
        accent = Color(0xFF62A8FF),
        deep = Color(0xFF2D6BFF),
        backdropTop = Color(0xFF0B1A36),
        bubbleText = "Reactions happen all around us! Dive into any topic you like.",
        chapters = listOf(
            Chapter("Some Basic Concepts of Chemistry", "⚗️", 20),
            Chapter("Structure of Atom", "⚛️", 25),
            Chapter("Classification of Elements and Periodicity", "📊", 30),
            Chapter("Chemical Bonding and Molecular Structure", "🔗", 28),
            Chapter("States of Matter: Gases and Liquids", "🧊", 25),
            Chapter("Thermodynamics", "🌡️", 30),
            Chapter("Equilibrium", "⚖️", 28),
            Chapter("Redox Reactions", "🧪", 30),
            Chapter("Hydrogen", "💧", 22),
            Chapter("The s-Block Elements", "🧂", 26),
            Chapter("The p-Block Elements", "🧱", 27),
            Chapter("Organic Chemistry: Basic Principles", "🧬", 32),
            Chapter("Hydrocarbons", "⛽", 30),
            Chapter("Environmental Chemistry", "🌍", 24),
        ),
    ),
)

private val ChapterCardWidth = 252.dp

/**
 * Full-screen chapter journey for one subject: a zigzag trail of chapter cards joined
 * by a dashed path, themed in the subject's colour, with the mentor cheering at the end.
 */
@Composable
internal fun SubjectChaptersScreen(
    journey: SubjectJourney,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenChapter: (Int) -> Unit = {},
) {
    val navBarInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val scroll = rememberScrollState()
    val scope = rememberCoroutineScope()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(journey.backdropTop, CanvasColor, CanvasColor)),
            ),
    ) {
        BackdropDoodles(journey = journey, modifier = Modifier.fillMaxSize())

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scroll)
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
                TopBarButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = TextPrimary,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                TopBarButton(onClick = { /* bookmark */ }) {
                    Icon(
                        imageVector = Icons.Outlined.BookmarkBorder,
                        contentDescription = "Bookmark",
                        tint = TextPrimary,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }

            // Header.
            Row(
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .padding(top = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(62.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(journey.accent.copy(alpha = 0.14f))
                        .border(1.dp, journey.accent.copy(alpha = 0.35f), RoundedCornerShape(18.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    SubjectGlyph(name = journey.name, tint = journey.accent)
                }
                Column(modifier = Modifier.padding(start = 14.dp)) {
                    Text(
                        text = journey.name,
                        style = MaterialTheme.typography.headlineMedium.copy(fontSize = 30.sp, fontWeight = FontWeight.Bold),
                        color = journey.accent,
                    )
                    Text(
                        text = journey.tagline,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.MenuBook,
                            contentDescription = null,
                            tint = journey.accent,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "${journey.chapters.size} Chapters",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = journey.accent,
                            modifier = Modifier.padding(start = 6.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Zigzag chapter trail.
            journey.chapters.forEachIndexed { index, chapter ->
                val onLeft = index % 2 == 0
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                ) {
                    ChapterCard(
                        index = index,
                        chapter = chapter,
                        journey = journey,
                        onClick = { onOpenChapter(index) },
                        modifier = Modifier
                            .align(if (onLeft) Alignment.CenterStart else Alignment.CenterEnd)
                            .width(ChapterCardWidth),
                    )
                }
                if (index < journey.chapters.lastIndex) {
                    ChapterConnector(
                        startLeft = onLeft,
                        color = journey.accent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .padding(horizontal = 20.dp),
                    )
                }
            }

            // Mentor sign-off.
            Row(
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .padding(top = 18.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                Image(
                    painter = painterResource(id = R.drawable.avatar_mentor),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.width(126.dp),
                )
                Text(
                    text = journey.bubbleText,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextPrimary,
                    modifier = Modifier
                        .padding(start = 10.dp, bottom = 26.dp)
                        .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 16.dp))
                        .background(SurfaceChip)
                        .border(
                            1.dp,
                            BorderSubtle,
                            RoundedCornerShape(topStart = 4.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 16.dp),
                        )
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                )
            }
        }

        // Compass: floats bottom-right, scrolls the trail back to the top.
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = 20.dp, bottom = 20.dp)
                .size(56.dp)
                .shadow(12.dp, CircleShape, ambientColor = journey.deep, spotColor = journey.deep)
                .clip(CircleShape)
                .background(Color(0xFF0E0A1E))
                .border(2.dp, journey.accent.copy(alpha = 0.8f), CircleShape)
                .clickable { scope.launch { scroll.animateScrollTo(0) } },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.Explore,
                contentDescription = "Back to top",
                tint = journey.accent,
                modifier = Modifier.size(26.dp),
            )
        }
    }
}

@Composable
private fun TopBarButton(onClick: () -> Unit, content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(SurfaceChip.copy(alpha = 0.8f))
            .border(1.dp, BorderSubtle, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

@Composable
private fun SubjectGlyph(name: String, tint: Color) {
    when (name) {
        "Physics" -> AtomGlyph(modifier = Modifier.size(32.dp), color = tint, strokeWidth = 3f)
        "Chemistry" -> Icon(Icons.Outlined.Science, contentDescription = null, tint = tint, modifier = Modifier.size(30.dp))
        else -> Icon(Icons.Outlined.Eco, contentDescription = null, tint = tint, modifier = Modifier.size(30.dp))
    }
}

@Composable
private fun ChapterCard(
    index: Int,
    chapter: Chapter,
    journey: SubjectJourney,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
) {
    Row(
        modifier = modifier
            .heightIn(min = 96.dp)
            .shadow(8.dp, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .background(PureWhite)
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(journey.accent.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = chapter.emoji, fontSize = 24.sp)
        }
        Column(modifier = Modifier.weight(1f).padding(start = 10.dp, end = 4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(journey.deep),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "%02d".format(index + 1),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                        color = PureWhite,
                    )
                }
                Text(
                    text = chapter.title,
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.5.sp, fontWeight = FontWeight.Bold, lineHeight = 16.5.sp),
                    color = Color(0xFF1C1633),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(start = 32.dp, top = 6.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Schedule,
                    contentDescription = null,
                    tint = Color(0xFF8A86A0),
                    modifier = Modifier.size(13.dp),
                )
                Text(
                    text = "${chapter.minutes} min",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                    color = Color(0xFF8A86A0),
                    modifier = Modifier.padding(start = 4.dp),
                )
            }
        }
        Icon(
            imageVector = Icons.Filled.ChevronRight,
            contentDescription = null,
            tint = Color(0xFF8A86A0),
            modifier = Modifier.size(20.dp),
        )
    }
}

/** Dashed S-curve joining one card's centre column to the next, with node dots. */
@Composable
private fun ChapterConnector(
    startLeft: Boolean,
    color: Color,
    modifier: Modifier = Modifier,
    cardWidth: Dp = ChapterCardWidth,
) {
    Canvas(modifier = modifier) {
        val leftCenter = cardWidth.toPx() / 2f
        val rightCenter = size.width - cardWidth.toPx() / 2f
        val startX = if (startLeft) leftCenter else rightCenter
        val endX = if (startLeft) rightCenter else leftCenter
        val nodeRadius = 4.5.dp.toPx()

        val path = Path().apply {
            moveTo(startX, nodeRadius)
            cubicTo(
                startX, size.height * 0.72f,
                endX, size.height * 0.28f,
                endX, size.height - nodeRadius,
            )
        }
        drawPath(
            path = path,
            color = color.copy(alpha = 0.75f),
            style = Stroke(
                width = 2.5.dp.toPx(),
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 12f)),
            ),
        )
        drawCircle(color = color, radius = nodeRadius, center = Offset(startX, nodeRadius))
        drawCircle(color = color, radius = nodeRadius, center = Offset(endX, size.height - nodeRadius))
    }
}

private enum class Doodle { Planet, Atom, Molecule, Bolt, Dna, Leaf, Hexagon }

private data class DoodleSpec(
    val kind: Doodle,
    val fx: Float,
    val fy: Float,
    val sizeDp: Float,
    val rotation: Float,
)

private fun doodlesFor(name: String): List<DoodleSpec> = when (name) {
    "Physics" -> listOf(
        DoodleSpec(Doodle.Planet, 0.86f, 0.09f, 42f, -18f),
        DoodleSpec(Doodle.Bolt, 0.88f, 0.30f, 26f, 12f),
        DoodleSpec(Doodle.Molecule, 0.11f, 0.46f, 30f, 0f),
        DoodleSpec(Doodle.Atom, 0.90f, 0.58f, 32f, 20f),
        DoodleSpec(Doodle.Planet, 0.10f, 0.78f, 26f, 14f),
        DoodleSpec(Doodle.Bolt, 0.13f, 0.22f, 20f, -10f),
    )
    "Biology" -> listOf(
        DoodleSpec(Doodle.Dna, 0.88f, 0.13f, 46f, 16f),
        DoodleSpec(Doodle.Leaf, 0.11f, 0.36f, 28f, -22f),
        DoodleSpec(Doodle.Dna, 0.10f, 0.66f, 40f, -12f),
        DoodleSpec(Doodle.Molecule, 0.88f, 0.48f, 26f, 0f),
        DoodleSpec(Doodle.Leaf, 0.86f, 0.80f, 26f, 26f),
    )
    else -> listOf(
        DoodleSpec(Doodle.Molecule, 0.86f, 0.10f, 36f, 0f),
        DoodleSpec(Doodle.Hexagon, 0.12f, 0.34f, 30f, 10f),
        DoodleSpec(Doodle.Molecule, 0.10f, 0.68f, 30f, 30f),
        DoodleSpec(Doodle.Hexagon, 0.88f, 0.52f, 26f, 0f),
        DoodleSpec(Doodle.Molecule, 0.85f, 0.84f, 32f, -15f),
    )
}

/** Faint subject-themed line art, sparkles and dots scattered over the backdrop. */
@Composable
private fun BackdropDoodles(journey: SubjectJourney, modifier: Modifier = Modifier) {
    val seeds = remember {
        val random = Random(23)
        List(16) {
            Triple(random.nextFloat(), random.nextFloat(), random.nextFloat())
        }
    }
    val doodles = remember(journey.name) { doodlesFor(journey.name) }
    val accent = journey.accent

    Canvas(modifier = modifier) {
        // Ambient subject-coloured washes over the base gradient.
        listOf(
            Triple(Offset(size.width * 0.92f, size.height * 0.04f), size.width * 0.75f, journey.deep.copy(alpha = 0.26f)),
            Triple(Offset(size.width * 0.02f, size.height * 0.42f), size.width * 0.60f, accent.copy(alpha = 0.10f)),
            Triple(Offset(size.width * 0.90f, size.height * 0.92f), size.width * 0.55f, journey.deep.copy(alpha = 0.16f)),
        ).forEach { (center, radius, color) ->
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(color, Color.Transparent),
                    center = center,
                    radius = radius,
                ),
                center = center,
                radius = radius,
            )
        }

        val ink = accent.copy(alpha = 0.13f)
        val stroke = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)

        doodles.forEach { spec ->
            val center = Offset(spec.fx * size.width, spec.fy * size.height)
            val s = spec.sizeDp.dp.toPx()
            rotate(degrees = spec.rotation, pivot = center) {
                when (spec.kind) {
                    Doodle.Planet -> {
                        drawCircle(color = ink, radius = s * 0.55f, center = center, style = stroke)
                        drawOval(
                            color = ink,
                            topLeft = Offset(center.x - s * 0.95f, center.y - s * 0.28f),
                            size = Size(s * 1.9f, s * 0.56f),
                            style = stroke,
                        )
                    }
                    Doodle.Atom -> {
                        listOf(0f, 60f, 120f).forEach { angle ->
                            rotate(degrees = angle, pivot = center) {
                                drawOval(
                                    color = ink,
                                    topLeft = Offset(center.x - s * 0.9f, center.y - s * 0.34f),
                                    size = Size(s * 1.8f, s * 0.68f),
                                    style = stroke,
                                )
                            }
                        }
                        drawCircle(color = ink, radius = s * 0.12f, center = center)
                    }
                    Doodle.Molecule -> {
                        val nodes = listOf(20f, 140f, 260f).map { angle ->
                            val rad = Math.toRadians(angle.toDouble())
                            Offset(
                                center.x + (s * 0.75f * cos(rad)).toFloat(),
                                center.y + (s * 0.75f * sin(rad)).toFloat(),
                            )
                        }
                        nodes.forEach { node ->
                            drawLine(color = ink, start = center, end = node, strokeWidth = stroke.width)
                            drawCircle(color = ink, radius = s * 0.14f, center = node, style = stroke)
                        }
                        drawCircle(color = ink, radius = s * 0.2f, center = center, style = stroke)
                    }
                    Doodle.Bolt -> {
                        val path = Path().apply {
                            moveTo(center.x + s * 0.22f, center.y - s)
                            lineTo(center.x - s * 0.16f, center.y + s * 0.05f)
                            lineTo(center.x + s * 0.10f, center.y + s * 0.05f)
                            lineTo(center.x - s * 0.22f, center.y + s)
                        }
                        drawPath(path, color = ink, style = stroke)
                    }
                    Doodle.Dna -> {
                        val half = s * 1.1f
                        val strands = listOf(0.0, Math.PI)
                        val points = strands.map { phase ->
                            (0..10).map { step ->
                                val t = step / 10f
                                Offset(
                                    center.x + (sin(t * 3 * Math.PI + phase) * s * 0.34f).toFloat(),
                                    center.y - half + t * half * 2,
                                )
                            }
                        }
                        points.forEach { strand ->
                            val path = Path().apply {
                                moveTo(strand.first().x, strand.first().y)
                                strand.drop(1).forEach { lineTo(it.x, it.y) }
                            }
                            drawPath(path, color = ink, style = stroke)
                        }
                        (1..4).forEach { rung ->
                            val idx = rung * 2
                            drawLine(
                                color = ink,
                                start = points[0][idx],
                                end = points[1][idx],
                                strokeWidth = stroke.width,
                            )
                        }
                    }
                    Doodle.Leaf -> {
                        val path = Path().apply {
                            moveTo(center.x, center.y - s)
                            quadraticBezierTo(center.x + s * 0.85f, center.y - s * 0.2f, center.x, center.y + s)
                            quadraticBezierTo(center.x - s * 0.85f, center.y - s * 0.2f, center.x, center.y - s)
                            close()
                        }
                        drawPath(path, color = ink, style = stroke)
                        drawLine(
                            color = ink,
                            start = Offset(center.x, center.y - s * 0.8f),
                            end = Offset(center.x, center.y + s * 0.8f),
                            strokeWidth = stroke.width,
                        )
                    }
                    Doodle.Hexagon -> {
                        val path = Path()
                        (0..5).forEach { i ->
                            val rad = Math.toRadians(60.0 * i - 30.0)
                            val point = Offset(
                                center.x + (s * 0.72f * cos(rad)).toFloat(),
                                center.y + (s * 0.72f * sin(rad)).toFloat(),
                            )
                            if (i == 0) path.moveTo(point.x, point.y) else path.lineTo(point.x, point.y)
                        }
                        path.close()
                        drawPath(path, color = ink, style = stroke)
                        drawCircle(color = ink, radius = s * 0.4f, center = center, style = stroke)
                    }
                }
            }
        }

        // Sparkles and dots.
        seeds.forEachIndexed { index, (fx, fy, fs) ->
            val center = Offset(fx * size.width, fy * size.height)
            if (index % 3 == 0) {
                val s = 8f + fs * 8f
                val path = Path().apply {
                    moveTo(center.x, center.y - s)
                    quadraticBezierTo(center.x + s * 0.22f, center.y - s * 0.22f, center.x + s, center.y)
                    quadraticBezierTo(center.x + s * 0.22f, center.y + s * 0.22f, center.x, center.y + s)
                    quadraticBezierTo(center.x - s * 0.22f, center.y + s * 0.22f, center.x - s, center.y)
                    quadraticBezierTo(center.x - s * 0.22f, center.y - s * 0.22f, center.x, center.y - s)
                    close()
                }
                drawPath(path, color = accent.copy(alpha = 0.12f))
            } else {
                drawCircle(
                    color = if (index % 3 == 1) accent.copy(alpha = 0.10f) else PureWhite.copy(alpha = 0.18f),
                    radius = 1.5f + fs * 2.5f,
                    center = center,
                )
            }
        }
    }
}
