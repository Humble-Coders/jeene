package com.jeene.app.ui.screens.report

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.DonutSmall
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material.icons.outlined.WaterDrop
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jeene.app.ui.components.AtomGlyph
import kotlin.random.Random

// Shared accent hues, identical in both themes.
private val AccViolet = Color(0xFF7C3AED)
private val AccVioletSoft = Color(0xFF8B5CF6)
private val AccVioletGlow = Color(0xFFA78BFA)
private val AccBlue = Color(0xFF3B82F6)
private val AccGreen = Color(0xFF22C55E)
private val AccOrange = Color(0xFFF59E0B)
private val AccPink = Color(0xFFEC4899)
private val AccGrey = Color(0xFF6F6B80)

private data class Palette(
    val isDark: Boolean,
    val page: Color,
    val card: Color,
    val border: Color,
    val tile: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val track: Color,
    val green: Color,
)

private val DarkPalette = Palette(
    isDark = true,
    page = Color(0xFF0A0713),
    card = Color(0xFF16101F),
    border = Color(0x17FFFFFF),
    tile = Color(0xFF1F1830),
    textPrimary = Color(0xFFF6F4FF),
    textSecondary = Color(0xFFB4ACD0),
    textMuted = Color(0xFF7B7398),
    track = Color(0x24FFFFFF),
    green = Color(0xFF4ADE80),
)

private val LightPalette = Palette(
    isDark = false,
    page = Color(0xFFEFEDF5),
    card = Color(0xFFFFFFFF),
    border = Color(0x10000000),
    tile = Color(0xFFF4F2FA),
    textPrimary = Color(0xFF17121F),
    textSecondary = Color(0xFF5A5470),
    textMuted = Color(0xFF8D89A0),
    track = Color(0x14000000),
    green = Color(0xFF16A34A),
)

/** The Report tab: the analytics dashboard, with its own dark/light theme toggle. */
@Composable
fun AnalyticsScreen(
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
) {
    var darkTheme by rememberSaveable { mutableStateOf(true) }
    val palette = if (darkTheme) DarkPalette else LightPalette
    val navBarInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.page),
    ) {
        AnalyticsBackdrop(palette = palette, modifier = Modifier.matchParentSize())

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = navBarInset + 110.dp),
        ) {
            AnalyticsHeader(
                palette = palette,
                darkTheme = darkTheme,
                onToggleTheme = { darkTheme = !darkTheme },
                onBack = onBack,
            )
            PeriodTabs(palette = palette, modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp))

            OverallProgressCard(palette, Modifier.padding(horizontal = 20.dp, vertical = 6.dp))
            StudyTimeCard(palette, Modifier.padding(horizontal = 20.dp, vertical = 6.dp))

            // height(IntrinsicSize.Max) + fillMaxHeight stretches the shorter card of each
            // pair to its neighbour's height so adjacent cards always match.
            Row(
                modifier = Modifier
                    .padding(horizontal = 20.dp, vertical = 6.dp)
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SubjectProgressCard(palette, Modifier.weight(1f).fillMaxHeight())
                PyqsSolvedCard(palette, Modifier.weight(1f).fillMaxHeight())
            }

            Row(
                modifier = Modifier
                    .padding(horizontal = 20.dp, vertical = 6.dp)
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                QuestionsSolvedCard(palette, Modifier.weight(1f).fillMaxHeight())
                DailyStreakCard(palette, Modifier.weight(1f).fillMaxHeight())
            }

            Row(
                modifier = Modifier
                    .padding(horizontal = 20.dp, vertical = 6.dp)
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                AccuracyCard(palette, Modifier.weight(1f).fillMaxHeight())
                TimeDistributionCard(palette, Modifier.weight(1f).fillMaxHeight())
            }

            TopPerformingTimeCard(palette, Modifier.padding(horizontal = 20.dp, vertical = 6.dp))
        }
    }
}

/**
 * Ambient backdrop for the analytics tab: subject-coloured washes plus faint
 * data doodles — bars, a rising trend arrow, and a donut ring. Softer in light theme.
 */
@Composable
private fun AnalyticsBackdrop(palette: Palette, modifier: Modifier = Modifier) {
    val dots = remember {
        val random = Random(41)
        List(20) { Triple(random.nextFloat(), random.nextFloat(), random.nextFloat()) }
    }

    Canvas(modifier = modifier) {
        val washAlpha = if (palette.isDark) 0.15f else 0.09f
        listOf(
            Triple(Offset(size.width * 0.06f, size.height * 0.02f), size.width * 0.65f, AccViolet.copy(alpha = washAlpha)),
            Triple(Offset(size.width * 0.96f, size.height * 0.36f), size.width * 0.50f, AccGreen.copy(alpha = washAlpha * 0.55f)),
            Triple(Offset(size.width * 0.82f, size.height * 0.94f), size.width * 0.60f, AccVioletSoft.copy(alpha = washAlpha * 0.8f)),
        ).forEach { (center, radius, color) ->
            drawCircle(
                brush = Brush.radialGradient(listOf(color, Color.Transparent), center = center, radius = radius),
                center = center,
                radius = radius,
            )
        }

        // Speckles.
        dots.forEach { (fx, fy, fs) ->
            drawCircle(
                color = if (palette.isDark) Color.White.copy(alpha = 0.10f + fs * 0.16f)
                else AccViolet.copy(alpha = 0.07f + fs * 0.07f),
                radius = 1f + fs * 2f,
                center = Offset(fx * size.width, fy * size.height),
            )
        }

        val ink = AccVioletSoft.copy(alpha = if (palette.isDark) 0.12f else 0.10f)
        val stroke = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)

        // Mini ascending bars.
        run {
            val base = Offset(size.width * 0.055f, size.height * 0.33f)
            listOf(12f, 20f, 28f).forEachIndexed { index, h ->
                val barHeight = h.dp.toPx()
                drawRoundRect(
                    color = ink,
                    topLeft = Offset(base.x + index * 11.dp.toPx(), base.y - barHeight),
                    size = Size(6.dp.toPx(), barHeight),
                    cornerRadius = CornerRadius(3.dp.toPx()),
                )
            }
        }

        // Rising trend line with an arrowhead.
        run {
            val originX = size.width * 0.80f
            val originY = size.height * 0.155f
            val step = 14.dp.toPx()
            val path = Path().apply {
                moveTo(originX, originY)
                lineTo(originX + step, originY - step * 0.55f)
                lineTo(originX + step * 1.7f, originY - step * 0.25f)
                lineTo(originX + step * 2.8f, originY - step * 1.1f)
            }
            drawPath(path, color = ink, style = stroke)
            drawLine(ink, Offset(originX + step * 2.8f, originY - step * 1.1f), Offset(originX + step * 2.25f, originY - step * 1.12f), stroke.width, StrokeCap.Round)
            drawLine(ink, Offset(originX + step * 2.8f, originY - step * 1.1f), Offset(originX + step * 2.75f, originY - step * 0.55f), stroke.width, StrokeCap.Round)
        }

        // Donut ring.
        drawCircle(
            color = ink,
            radius = 20.dp.toPx(),
            center = Offset(size.width * 0.10f, size.height * 0.74f),
            style = Stroke(width = 7.dp.toPx()),
        )
    }
}

// ---------------------------------------------------------------------------
// Scaffolding pieces.
// ---------------------------------------------------------------------------

@Composable
private fun CardBox(
    palette: Palette,
    modifier: Modifier = Modifier,
    corner: Dp = 22.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(corner)
    Column(
        modifier = modifier
            .then(if (palette.isDark) Modifier else Modifier.shadow(6.dp, shape, spotColor = Color(0x22000000)))
            .clip(shape)
            .background(palette.card)
            .border(1.dp, palette.border, shape)
            .padding(14.dp),
    ) {
        content()
    }
}

@Composable
private fun SquareButton(palette: Palette, onClick: () -> Unit, content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(palette.card)
            .border(1.dp, palette.border, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

@Composable
private fun AnalyticsHeader(
    palette: Palette,
    darkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onBack: () -> Unit,
) {
    Row(
        modifier = Modifier
            .statusBarsPadding()
            .padding(horizontal = 20.dp)
            .padding(top = 10.dp, bottom = 6.dp)
            .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SquareButton(palette, onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = palette.textPrimary,
                modifier = Modifier.size(22.dp),
            )
        }
        Column(modifier = Modifier.weight(1f).padding(start = 14.dp)) {
            Text(
                text = "Analytics",
                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 24.sp, fontWeight = FontWeight.Bold),
                color = palette.textPrimary,
            )
            Text(
                text = "Track your learning. Improve every day.",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                color = palette.textSecondary,
            )
        }
        SquareButton(palette, onClick = onToggleTheme) {
            Icon(
                imageVector = if (darkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                contentDescription = "Toggle theme",
                tint = AccVioletGlow,
                modifier = Modifier.size(21.dp),
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        SquareButton(palette, onClick = { /* calendar */ }) {
            Icon(
                imageVector = Icons.Outlined.CalendarMonth,
                contentDescription = "Calendar",
                tint = AccVioletGlow,
                modifier = Modifier.size(21.dp),
            )
        }
    }
}

@Composable
private fun PeriodTabs(palette: Palette, modifier: Modifier = Modifier) {
    val tabs = listOf("Today", "This Week", "This Month", "All Time")
    var selected by rememberSaveable { mutableStateOf(1) }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(percent = 50))
            .background(palette.card)
            .border(1.dp, palette.border, RoundedCornerShape(percent = 50))
            .padding(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        tabs.forEachIndexed { index, tab ->
            val active = index == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(percent = 50))
                    .background(if (active) AccViolet else Color.Transparent)
                    .clickable { selected = index }
                    .padding(vertical = 9.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = tab,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.5.sp,
                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                    ),
                    color = if (active) Color.White else palette.textSecondary,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun SectionTitle(palette: Palette, text: String, icon: (@Composable () -> Unit)? = null) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        icon?.invoke()
        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = palette.textPrimary,
            modifier = Modifier.padding(start = if (icon != null) 7.dp else 0.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun GreenDeltaChip(palette: Palette, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(percent = 50))
            .background(palette.green.copy(alpha = 0.14f))
            .padding(horizontal = 8.dp, vertical = 3.dp),
    ) {
        Icon(
            imageVector = Icons.Filled.ArrowUpward,
            contentDescription = null,
            tint = palette.green,
            modifier = Modifier.size(10.dp),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.SemiBold),
            color = palette.green,
            modifier = Modifier.padding(start = 3.dp),
            maxLines = 1,
        )
    }
}

@Composable
private fun DropdownChip(palette: Palette, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(palette.tile)
            .border(1.dp, palette.border, RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 5.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = palette.textSecondary,
        )
        Icon(
            imageVector = Icons.Filled.KeyboardArrowDown,
            contentDescription = null,
            tint = palette.textSecondary,
            modifier = Modifier.size(14.dp),
        )
    }
}

@Composable
private fun ViewLink(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold),
            color = AccVioletGlow,
        )
        Icon(
            imageVector = Icons.Filled.ChevronRight,
            contentDescription = null,
            tint = AccVioletGlow,
            modifier = Modifier.size(14.dp),
        )
    }
}

// ---------------------------------------------------------------------------
// Overall progress.
// ---------------------------------------------------------------------------

@Composable
private fun OverallProgressCard(palette: Palette, modifier: Modifier = Modifier) {
    CardBox(palette, modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            SectionTitle(palette, "Overall Progress")
            Spacer(modifier = Modifier.weight(1f))
            ViewLink("View Details")
        }
        Spacer(modifier = Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Big completion ring.
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.size(132.dp)) {
                        val strokePx = 13.dp.toPx()
                        val inset = strokePx / 2f
                        val arcSize = Size(size.width - strokePx, size.height - strokePx)
                        drawArc(
                            color = palette.track,
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = Stroke(strokePx, cap = StrokeCap.Round),
                        )
                        drawArc(
                            brush = Brush.sweepGradient(
                                colors = listOf(AccViolet, AccVioletSoft, AccVioletGlow, AccViolet),
                            ),
                            startAngle = -90f,
                            sweepAngle = 270f,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = Stroke(strokePx, cap = StrokeCap.Round),
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "75%",
                            style = MaterialTheme.typography.headlineMedium.copy(fontSize = 28.sp, fontWeight = FontWeight.Bold),
                            color = palette.textPrimary,
                        )
                        Text(
                            text = "Completed",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = palette.textSecondary,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                GreenDeltaChip(palette, "12% vs last week")
            }

            Spacer(modifier = Modifier.width(12.dp))

            // 2x2 grid of stat tiles.
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatTile(palette, Modifier.weight(1f), AccVioletSoft, "24", "Subjects", "2") {
                        Icon(Icons.AutoMirrored.Outlined.MenuBook, null, tint = AccVioletSoft, modifier = Modifier.size(19.dp))
                    }
                    StatTile(palette, Modifier.weight(1f), AccGreen, "312", "Lessons", "28") {
                        Icon(Icons.Outlined.FactCheck, null, tint = AccGreen, modifier = Modifier.size(19.dp))
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatTile(palette, Modifier.weight(1f), AccOrange, "1,248", "Questions", "156") {
                        Icon(Icons.Outlined.TrackChanges, null, tint = AccOrange, modifier = Modifier.size(19.dp))
                    }
                    StatTile(palette, Modifier.weight(1f), AccVioletGlow, "48h 32m", "Time Spent", "6h 15m") {
                        Icon(Icons.Outlined.Schedule, null, tint = AccVioletGlow, modifier = Modifier.size(19.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun StatTile(
    palette: Palette,
    modifier: Modifier,
    tint: Color,
    value: String,
    label: String,
    delta: String,
    icon: @Composable () -> Unit,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(palette.tile)
            .border(1.dp, palette.border, RoundedCornerShape(14.dp))
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(tint.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center,
        ) {
            icon()
        }
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold),
            color = palette.textPrimary,
            modifier = Modifier.padding(top = 5.dp),
            maxLines = 1,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
            color = palette.textSecondary,
            maxLines = 1,
        )
        Spacer(modifier = Modifier.height(4.dp))
        GreenDeltaChip(palette, delta)
    }
}

// ---------------------------------------------------------------------------
// Study time bar chart.
// ---------------------------------------------------------------------------

private data class DayBar(val day: String, val hours: Float, val label: String, val dimmed: Boolean = false)

@Composable
private fun StudyTimeCard(palette: Palette, modifier: Modifier = Modifier) {
    val bars = listOf(
        DayBar("Mon", 1.5f, "1h 30m"),
        DayBar("Tue", 2.75f, "2h 45m"),
        DayBar("Wed", 4.17f, "4h 10m"),
        DayBar("Thu", 5.33f, "5h 20m"),
        DayBar("Fri", 3.25f, "3h 15m"),
        DayBar("Sat", 4.08f, "4h 05m"),
        DayBar("Sun", 2.0f, "2h 00m", dimmed = true),
    )
    val maxHours = 6f
    val avgHours = 3.5f

    CardBox(palette, modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            SectionTitle(palette, "Study Time") {
                Icon(Icons.Outlined.Schedule, null, tint = AccVioletGlow, modifier = Modifier.size(17.dp))
            }
            Spacer(modifier = Modifier.weight(1f))
            DropdownChip(palette, "Daily")
        }
        Text(
            text = "8h 45m",
            style = MaterialTheme.typography.headlineMedium.copy(fontSize = 24.sp, fontWeight = FontWeight.Bold),
            color = palette.textPrimary,
            modifier = Modifier.padding(top = 8.dp),
        )
        Text(
            text = "Total this week",
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = palette.textSecondary,
        )
        Spacer(modifier = Modifier.height(5.dp))
        Row {
            GreenDeltaChip(palette, "2h 15m vs last week")
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "Avg 3h 30m",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.SemiBold),
                color = Color.White,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(AccVioletSoft)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }
        Spacer(modifier = Modifier.height(10.dp))

        Row {
            // Y axis.
            Column(
                modifier = Modifier.height(148.dp).padding(end = 6.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.End,
            ) {
                listOf("6h", "4h", "2h", "0").forEach {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                        color = palette.textMuted,
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Box(modifier = Modifier.fillMaxWidth().height(148.dp)) {
                    // Dashed average line.
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val y = size.height * (1f - avgHours / maxHours)
                        drawLine(
                            color = AccVioletGlow.copy(alpha = 0.55f),
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 1.5.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f)),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        bars.forEach { bar ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = bar.label,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 7.5.sp),
                                    color = palette.textSecondary,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Box(
                                    modifier = Modifier
                                        .width(15.dp)
                                        .height((120f * bar.hours / maxHours).dp)
                                        .clip(RoundedCornerShape(topStart = 7.dp, topEnd = 7.dp))
                                        .background(
                                            if (bar.dimmed) {
                                                Brush.verticalGradient(listOf(AccGrey.copy(alpha = 0.7f), AccGrey.copy(alpha = 0.4f)))
                                            } else {
                                                Brush.verticalGradient(listOf(AccVioletGlow, AccViolet))
                                            },
                                        ),
                                )
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    bars.forEach { bar ->
                        Text(
                            text = bar.day,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = palette.textMuted,
                        )
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Subject progress + PYQs solved.
// ---------------------------------------------------------------------------

@Composable
private fun SubjectProgressCard(palette: Palette, modifier: Modifier = Modifier) {
    CardBox(palette, modifier) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            SectionTitle(palette, "Subject Progress") {
                Icon(Icons.Outlined.DonutSmall, null, tint = AccVioletGlow, modifier = Modifier.size(17.dp))
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        ViewLink("View All")
        Spacer(modifier = Modifier.height(10.dp))

        SubjectRow(palette, "Physics", 0.82f, AccVioletSoft) {
            AtomGlyph(modifier = Modifier.size(16.dp), color = AccVioletSoft, strokeWidth = 2f)
        }
        SubjectRow(palette, "Mathematics", 0.74f, AccBlue) {
            Text("Σ", color = AccBlue, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
        }
        SubjectRow(palette, "Chemistry", 0.68f, AccGreen) {
            Icon(Icons.Outlined.Science, null, tint = AccGreen, modifier = Modifier.size(16.dp))
        }
        SubjectRow(palette, "Biology", 0.60f, AccPink) {
            Icon(Icons.Outlined.Eco, null, tint = AccPink, modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
private fun SubjectRow(
    palette: Palette,
    name: String,
    progress: Float,
    tint: Color,
    icon: @Composable () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(tint.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center,
        ) {
            icon()
        }
        Column(modifier = Modifier.weight(1f).padding(start = 8.dp, end = 6.dp)) {
            Text(
                text = name,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold),
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Box(
                modifier = Modifier
                    .padding(top = 4.dp)
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(palette.track),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress)
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(tint),
                )
            }
        }
        Text(
            text = "${(progress * 100).toInt()}%",
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.SemiBold),
            color = palette.textSecondary,
        )
    }
}

@Composable
private fun DonutChart(
    values: List<Pair<Float, Color>>,
    strokeWidth: Dp,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val total = values.sumOf { it.first.toDouble() }.toFloat()
        val strokePx = strokeWidth.toPx()
        val inset = strokePx / 2f
        val arcSize = Size(size.width - strokePx, size.height - strokePx)
        val gap = 3f
        var start = -90f
        values.forEach { (value, color) ->
            val sweep = value / total * 360f
            drawArc(
                color = color,
                startAngle = start + gap / 2f,
                sweepAngle = (sweep - gap).coerceAtLeast(1f),
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(strokePx),
            )
            start += sweep
        }
    }
}

@Composable
private fun LegendRow(palette: Palette, color: Color, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 3.dp)) {
        Box(modifier = Modifier.size(8.dp).clip(RoundedCornerShape(2.dp)).background(color))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = palette.textSecondary,
            modifier = Modifier.weight(1f).padding(start = 6.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
            color = palette.textPrimary,
        )
    }
}

@Composable
private fun PyqsSolvedCard(palette: Palette, modifier: Modifier = Modifier) {
    CardBox(palette, modifier) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            SectionTitle(palette, "PYQs Solved") {
                Icon(Icons.Outlined.Description, null, tint = AccVioletGlow, modifier = Modifier.size(17.dp))
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        ViewLink("View All")
        Spacer(modifier = Modifier.height(10.dp))

        Box(modifier = Modifier.align(Alignment.CenterHorizontally), contentAlignment = Alignment.Center) {
            DonutChart(
                values = listOf(124f to AccGreen, 86f to AccOrange, 42f to AccVioletSoft, 68f to AccGrey.copy(alpha = 0.5f)),
                strokeWidth = 13.dp,
                modifier = Modifier.size(104.dp),
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "68%",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = palette.textPrimary,
                )
                Text(
                    text = "Solved",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = palette.textSecondary,
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        LegendRow(palette, AccGreen, "Easy", "124")
        LegendRow(palette, AccOrange, "Medium", "86")
        LegendRow(palette, AccVioletSoft, "Hard", "42")
        LegendRow(palette, AccGrey.copy(alpha = 0.7f), "Not Attempted", "68")
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "252 / 320",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = palette.textPrimary,
        )
        Text(
            text = "PYQs Solved",
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
            color = palette.textSecondary,
        )
        Spacer(modifier = Modifier.height(6.dp))
        GreenDeltaChip(palette, "18% vs last week")
    }
}

// ---------------------------------------------------------------------------
// Questions solved + daily streak.
// ---------------------------------------------------------------------------

@Composable
private fun LineAreaChart(
    values: List<Float>,
    color: Color,
    palette: Palette,
    modifier: Modifier = Modifier,
    tooltip: Pair<Int, String>? = null,
) {
    BoxWithConstraints(modifier = modifier) {
        val maxValue = (values.max() * 1.15f)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stepX = size.width / (values.size - 1)
            val points = values.mapIndexed { index, value ->
                Offset(index * stepX, size.height * (1f - value / maxValue))
            }
            val line = Path().apply {
                moveTo(points.first().x, points.first().y)
                points.drop(1).forEach { lineTo(it.x, it.y) }
            }
            val area = Path().apply {
                addPath(line)
                lineTo(points.last().x, size.height)
                lineTo(points.first().x, size.height)
                close()
            }
            drawPath(
                path = area,
                brush = Brush.verticalGradient(listOf(color.copy(alpha = 0.28f), Color.Transparent)),
            )
            drawPath(path = line, color = color, style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round))
            points.forEach { point ->
                drawCircle(color = palette.card, radius = 4.5.dp.toPx(), center = point)
                drawCircle(color = color, radius = 3.dp.toPx(), center = point)
            }
        }
        if (tooltip != null) {
            val fraction = tooltip.first / (values.size - 1f)
            Text(
                text = tooltip.second,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                color = if (palette.isDark) Color(0xFF17121F) else Color.White,
                modifier = Modifier
                    .offset(x = maxWidth * fraction - 26.dp, y = (-2).dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (palette.isDark) Color.White else Color(0xFF17121F))
                    .padding(horizontal = 6.dp, vertical = 2.dp),
            )
        }
    }
}

@Composable
private fun QuestionsSolvedCard(palette: Palette, modifier: Modifier = Modifier) {
    CardBox(palette, modifier) {
        SectionTitle(palette, "Questions Solved") {
            Icon(Icons.Outlined.ThumbUp, null, tint = AccVioletGlow, modifier = Modifier.size(16.dp))
        }
        Spacer(modifier = Modifier.height(4.dp))
        DropdownChip(palette, "This Week")
        Text(
            text = "1,248",
            style = MaterialTheme.typography.headlineMedium.copy(fontSize = 22.sp, fontWeight = FontWeight.Bold),
            color = palette.textPrimary,
            modifier = Modifier.padding(top = 8.dp),
        )
        Text(
            text = "Total Solved",
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
            color = palette.textSecondary,
        )
        Spacer(modifier = Modifier.height(5.dp))
        GreenDeltaChip(palette, "156 vs last week")
        Spacer(modifier = Modifier.height(14.dp))
        LineAreaChart(
            values = listOf(110f, 290f, 430f, 470f, 310f, 280f, 490f),
            color = AccVioletSoft,
            palette = palette,
            tooltip = 3 to "312",
            modifier = Modifier.fillMaxWidth().height(96.dp),
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun").forEach {
                Text(
                    text = it,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 7.5.sp),
                    color = palette.textMuted,
                )
            }
        }
    }
}

@Composable
private fun DailyStreakCard(palette: Palette, modifier: Modifier = Modifier) {
    CardBox(palette, modifier) {
        Row(verticalAlignment = Alignment.Top) {
            Column(modifier = Modifier.weight(1f)) {
                SectionTitle(palette, "Daily Streak") {
                    Text(text = "🔥", fontSize = 13.sp)
                }
                Text(
                    text = "12",
                    style = MaterialTheme.typography.headlineMedium.copy(fontSize = 24.sp, fontWeight = FontWeight.Bold),
                    color = palette.textPrimary,
                    modifier = Modifier.padding(top = 6.dp),
                )
                Text(
                    text = "Days in a row! 🔥",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                    color = palette.textSecondary,
                )
                Text(
                    text = "Keep it up! You're on fire! 🚀",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = palette.textMuted,
                )
            }
            Text(text = "🔥", fontSize = 34.sp)
        }
        Spacer(modifier = Modifier.height(10.dp))
        if (palette.isDark) {
            StreakCalendar(palette)
        } else {
            FlameWeek(palette)
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.tile)
                    .padding(horizontal = 10.dp, vertical = 9.dp),
            ) {
                Text(text = "🏆", fontSize = 14.sp)
                Column(modifier = Modifier.weight(1f).padding(start = 8.dp)) {
                    Text(
                        text = "Longest Streak",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.SemiBold),
                        color = palette.textPrimary,
                    )
                    Text(
                        text = "18 days",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = palette.textSecondary,
                    )
                }
                Icon(
                    imageVector = Icons.Filled.ChevronRight,
                    contentDescription = null,
                    tint = palette.textMuted,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
private fun FlameWeek(palette: Palette) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        listOf("M", "T", "W", "T", "F", "S", "S").forEachIndexed { index, day ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(if (index < 6) AccOrange.copy(alpha = 0.15f) else palette.tile),
                    contentAlignment = Alignment.Center,
                ) {
                    if (index < 6) {
                        Text(text = "🔥", fontSize = 10.sp)
                    } else {
                        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(palette.textMuted.copy(alpha = 0.5f)))
                    }
                }
                Text(
                    text = day,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                    color = palette.textMuted,
                    modifier = Modifier.padding(top = 3.dp),
                )
            }
        }
    }
}

@Composable
private fun StreakCalendar(palette: Palette) {
    // June 2025, Monday-first; streak days highlighted.
    val streakDays = setOf(9, 10, 11, 12, 13, 16, 17, 18, 19, 20, 23, 24, 25, 26, 27)
    val weeks = listOf(
        listOf(-26, -27, -28, -29, -30, -31, 1),
        listOf(2, 3, 4, 5, 6, 7, 8),
        listOf(9, 10, 11, 12, 13, 14, 15),
        listOf(16, 17, 18, 19, 20, 21, 22),
        listOf(23, 24, 25, 26, 27, 28, 29),
        listOf(30, 0, 0, 0, 0, 0, 0),
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(palette.tile)
            .padding(8.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.ChevronRight, null, tint = palette.textMuted, modifier = Modifier.size(13.dp).offset(x = 2.dp))
            Text(
                text = "June 2025",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.SemiBold),
                color = palette.textPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f),
            )
            Icon(Icons.Filled.ChevronRight, null, tint = palette.textMuted, modifier = Modifier.size(13.dp))
        }
        Spacer(modifier = Modifier.height(5.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            listOf("M", "T", "W", "T", "F", "S", "S").forEach {
                Text(
                    text = it,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 7.5.sp),
                    color = palette.textMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.width(20.dp),
                )
            }
        }
        weeks.forEach { week ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 3.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                week.forEach { day ->
                    val isPrevMonth = day < 0
                    val isEmpty = day == 0
                    val value = if (isPrevMonth) -day else day
                    val highlighted = !isPrevMonth && !isEmpty && streakDays.contains(day)
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(if (highlighted) AccVioletSoft else Color.Transparent),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (!isEmpty) {
                            Text(
                                text = "$value",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 7.5.sp),
                                color = when {
                                    highlighted -> Color.White
                                    isPrevMonth -> palette.textMuted.copy(alpha = 0.4f)
                                    else -> palette.textSecondary
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Accuracy, time distribution, top performing time.
// ---------------------------------------------------------------------------

@Composable
private fun AccuracyCard(palette: Palette, modifier: Modifier = Modifier) {
    CardBox(palette, modifier) {
        SectionTitle(palette, "Accuracy") {
            Icon(Icons.Outlined.WaterDrop, null, tint = palette.green, modifier = Modifier.size(15.dp))
        }
        Spacer(modifier = Modifier.height(4.dp))
        DropdownChip(palette, "This Week")
        Text(
            text = "87%",
            style = MaterialTheme.typography.headlineMedium.copy(fontSize = 24.sp, fontWeight = FontWeight.Bold),
            color = palette.textPrimary,
            modifier = Modifier.padding(top = 8.dp),
        )
        Text(
            text = "Average Accuracy",
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
            color = palette.textSecondary,
        )
        Spacer(modifier = Modifier.height(5.dp))
        GreenDeltaChip(palette, "5% vs last week")
        Spacer(modifier = Modifier.height(12.dp))
        LineAreaChart(
            values = listOf(78f, 80f, 79f, 83f, 82f, 86f, 87f),
            color = palette.green,
            palette = palette,
            modifier = Modifier.fillMaxWidth().height(64.dp),
        )
    }
}

@Composable
private fun TimeDistributionCard(palette: Palette, modifier: Modifier = Modifier) {
    CardBox(palette, modifier) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            SectionTitle(palette, "Time Distribution")
        }
        Spacer(modifier = Modifier.height(4.dp))
        DropdownChip(palette, "This Week")
        Spacer(modifier = Modifier.height(12.dp))
        Box(modifier = Modifier.align(Alignment.CenterHorizontally)) {
            DonutChart(
                values = listOf(45f to AccVioletSoft, 35f to AccBlue, 15f to AccGreen, 5f to AccOrange),
                strokeWidth = 15.dp,
                modifier = Modifier.size(96.dp),
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        LegendRow(palette, AccVioletSoft, "Learn", "45%")
        LegendRow(palette, AccBlue, "Practice", "35%")
        LegendRow(palette, AccGreen, "Review", "15%")
        LegendRow(palette, AccOrange, "Test", "5%")
    }
}

@Composable
private fun TopPerformingTimeCard(palette: Palette, modifier: Modifier = Modifier) {
    val heights = listOf(
        0.25f, 0.32f, 0.24f, 0.36f, 0.30f, 0.40f, 0.34f, 0.30f, 0.42f,
        0.38f, 0.46f, 0.52f, 0.64f, 0.85f, 0.98f, 0.78f, 0.52f, 0.40f,
    )
    CardBox(palette, modifier.fillMaxWidth()) {
        SectionTitle(palette, "Top Performing Time") {
            Icon(Icons.Outlined.Schedule, null, tint = AccVioletGlow, modifier = Modifier.size(17.dp))
        }
        Row(verticalAlignment = Alignment.Top) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "7:00 PM – 10:00 PM",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = palette.textPrimary,
                    modifier = Modifier.padding(top = 8.dp),
                )
                Text(
                    text = "You're most productive during this time.",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = palette.textSecondary,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
            Text(text = "🌙", fontSize = 22.sp, modifier = Modifier.padding(top = 8.dp))
        }
        Spacer(modifier = Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth().height(64.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            heights.forEachIndexed { index, height ->
                val active = index in 12..15
                Box(
                    modifier = Modifier
                        .width(9.dp)
                        .height((64 * height).dp)
                        .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                        .background(
                            if (active) {
                                Brush.verticalGradient(listOf(AccVioletGlow, AccViolet))
                            } else {
                                Brush.verticalGradient(listOf(palette.track, palette.track))
                            },
                        ),
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            listOf("6 AM", "12 PM", "6 PM", "12 AM").forEach {
                Text(
                    text = it,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                    color = palette.textMuted,
                )
            }
        }
    }
}
