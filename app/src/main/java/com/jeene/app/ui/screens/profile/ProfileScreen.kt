package com.jeene.app.ui.screens.profile

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate as drawRotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jeene.app.R
import com.jeene.app.ui.components.GradientBorder
import com.jeene.app.ui.theme.Amber400
import com.jeene.app.ui.theme.BorderSubtle
import com.jeene.app.ui.theme.BorderViolet
import com.jeene.app.ui.theme.JeeneGradients
import com.jeene.app.ui.theme.Magenta500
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
import com.jeene.app.ui.theme.Violet600
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

// Ink tones for the white Personal Information card.
private val InkDark = Color(0xFF1A1428)
private val InkSoft = Color(0xFF8D89A0)

/** The Profile tab: account overview, personal info, referral, pro plans, logout. */
@Composable
fun ProfileScreen(modifier: Modifier = Modifier) {
    val navBarInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(modifier = modifier.fillMaxSize()) {
        ProfileBackdrop(modifier = Modifier.matchParentSize())

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = navBarInset + 110.dp),
        ) {
        ProfileHeader(
            modifier = Modifier
                .statusBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(top = 12.dp),
        )

        ProfileHeroCard(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp))

        SectionLabel("Personal Information")
        PersonalInfoCard(modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp))

        SectionLabel("Refer & Earn")
        ReferEarnCard(modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(top = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Upgrade to Pro",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = "View All Plans",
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
        PlansCarousel(modifier = Modifier.padding(top = 10.dp))

            LogoutRow(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp))
        }
    }
}

/**
 * Ambient backdrop for the profile tab: violet washes, a starfield, sparkles, an
 * orbit ring and little achievement stars.
 */
@Composable
private fun ProfileBackdrop(modifier: Modifier = Modifier) {
    val stars = remember {
        val random = Random(53)
        List(28) { Triple(random.nextFloat(), random.nextFloat(), random.nextFloat()) }
    }

    Canvas(modifier = modifier) {
        // Colour washes.
        listOf(
            Triple(Offset(size.width * 0.88f, size.height * 0.02f), size.width * 0.72f, Violet500.copy(alpha = 0.20f)),
            Triple(Offset(size.width * 0.04f, size.height * 0.48f), size.width * 0.50f, Magenta500.copy(alpha = 0.09f)),
            Triple(Offset(size.width * 0.55f, size.height * 0.98f), size.width * 0.60f, Violet600.copy(alpha = 0.14f)),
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
                color = PureWhite.copy(alpha = 0.12f + fs * 0.24f),
                radius = 1f + fs * 2.2f,
                center = Offset(fx * size.width, fy * size.height),
            )
        }

        // Tilted orbit ring drifting between the sections.
        drawRotate(degrees = -18f, pivot = Offset(size.width * 0.82f, size.height * 0.40f)) {
            drawOval(
                color = Violet300.copy(alpha = 0.10f),
                topLeft = Offset(size.width * 0.60f, size.height * 0.375f),
                size = Size(size.width * 0.44f, size.height * 0.05f),
                style = Stroke(width = 2.dp.toPx()),
            )
        }

        // Five-point achievement stars.
        listOf(
            Triple(0.08f, 0.30f, 9f),
            Triple(0.92f, 0.60f, 7f),
            Triple(0.12f, 0.78f, 6f),
        ).forEach { (fx, fy, r) ->
            val center = Offset(fx * size.width, fy * size.height)
            val path = Path()
            for (i in 0 until 10) {
                val radius = if (i % 2 == 0) r.dp.toPx() else r.dp.toPx() * 0.45f
                val angle = Math.toRadians(-90.0 + i * 36.0)
                val point = Offset(
                    center.x + (radius * cos(angle)).toFloat(),
                    center.y + (radius * sin(angle)).toFloat(),
                )
                if (i == 0) path.moveTo(point.x, point.y) else path.lineTo(point.x, point.y)
            }
            path.close()
            drawPath(path, color = Amber400.copy(alpha = 0.14f), style = Stroke(width = 1.8.dp.toPx()))
        }

        // Sparkle diamonds.
        listOf(
            Offset(0.34f, 0.24f) to 8f,
            Offset(0.94f, 0.83f) to 6f,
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
            drawPath(path, color = Violet200.copy(alpha = 0.5f))
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = TextPrimary,
        modifier = Modifier
            .padding(horizontal = 20.dp)
            .padding(top = 12.dp),
    )
}

@Composable
private fun ProfileHeader(modifier: Modifier = Modifier) {
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Profile",
                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 26.sp, fontWeight = FontWeight.Bold),
                color = TextPrimary,
            )
            Text(
                text = "Manage your account and preferences",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
        HeaderButton(icon = Icons.Outlined.Settings, contentDescription = "Settings", dot = false)
        Spacer(modifier = Modifier.width(10.dp))
        HeaderButton(icon = Icons.Outlined.Notifications, contentDescription = "Notifications", dot = true)
    }
}

@Composable
private fun HeaderButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    dot: Boolean,
) {
    Box {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(15.dp))
                .background(SurfaceChip)
                .border(1.dp, BorderSubtle, RoundedCornerShape(15.dp))
                .clickable { /* open */ },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = TextPrimary,
                modifier = Modifier.size(22.dp),
            )
        }
        if (dot) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(5.dp)
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(Violet400)
                    .border(2.dp, Color(0xFF0C0819), CircleShape),
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Hero card.
// ---------------------------------------------------------------------------

@Composable
private fun ProfileHeroCard(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF221244), Color(0xFF120A26)))),
    ) {
        // Decorative planet arc, stars and rocket.
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(
                color = Violet500.copy(alpha = 0.16f),
                radius = size.width * 0.30f,
                center = Offset(size.width * 1.02f, size.height * 0.16f),
            )
            drawCircle(
                color = Violet300.copy(alpha = 0.25f),
                radius = size.width * 0.30f,
                center = Offset(size.width * 1.02f, size.height * 0.16f),
                style = Stroke(width = 2f),
            )
            listOf(
                Offset(0.06f, 0.08f), Offset(0.46f, 0.05f), Offset(0.70f, 0.10f),
                Offset(0.92f, 0.45f), Offset(0.52f, 0.30f),
            ).forEach { fraction ->
                val c = Offset(fraction.x * size.width, fraction.y * size.height)
                val s = 5f
                val path = Path().apply {
                    moveTo(c.x, c.y - s)
                    quadraticBezierTo(c.x + s * 0.25f, c.y - s * 0.25f, c.x + s, c.y)
                    quadraticBezierTo(c.x + s * 0.25f, c.y + s * 0.25f, c.x, c.y + s)
                    quadraticBezierTo(c.x - s * 0.25f, c.y + s * 0.25f, c.x - s, c.y)
                    quadraticBezierTo(c.x - s * 0.25f, c.y - s * 0.25f, c.x, c.y - s)
                    close()
                }
                drawPath(path, color = Violet200.copy(alpha = 0.8f))
            }
        }
        Text(
            text = "🚀",
            fontSize = 26.sp,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 26.dp, end = 34.dp)
                .rotate(-12f),
        )

        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AvatarWithRing()
                Column(modifier = Modifier.weight(1f).padding(start = 16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Ansh",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        Icon(
                            imageVector = Icons.Filled.Verified,
                            contentDescription = "Verified",
                            tint = Violet400,
                            modifier = Modifier.padding(start = 6.dp).size(18.dp),
                        )
                    }
                    Text(
                        text = "ansh.bajaj@gmail.com",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .padding(top = 8.dp)
                            .clip(RoundedCornerShape(percent = 50))
                            .background(Violet500.copy(alpha = 0.20f))
                            .border(1.dp, BorderViolet, RoundedCornerShape(percent = 50))
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(Violet500),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = PureWhite,
                                modifier = Modifier.size(9.dp),
                            )
                        }
                        Text(
                            text = "Pro Member",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.SemiBold),
                            color = TextPrimary,
                            modifier = Modifier.padding(start = 5.dp),
                        )
                    }
                }
            }

            // Stats row.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
                    .height(IntrinsicSize.Min),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                HeroStat("🔥", "12", "Day Streak", Modifier.weight(1f))
                StatDivider()
                HeroStat("🪙", "1,248", "Points", Modifier.weight(1f))
                StatDivider()
                HeroStat("🏅", "Lv. 8", "Learner", Modifier.weight(1f))
            }

            // Quote box.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 14.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF191130).copy(alpha = 0.85f))
                    .border(1.dp, BorderSubtle, RoundedCornerShape(14.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Filled.FormatQuote,
                    contentDescription = null,
                    tint = Violet400,
                    modifier = Modifier.size(24.dp).rotate(180f),
                )
                Column(modifier = Modifier.padding(start = 10.dp)) {
                    Text(
                        text = "Consistency today, success tomorrow.",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = TextPrimary,
                    )
                    Text(
                        text = "Keep learning, keep growing! 🚀",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = TextSecondary,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
            }
        }

        GradientBorder(modifier = Modifier.matchParentSize(), cornerRadius = 24.dp)
    }
}

@Composable
private fun AvatarWithRing() {
    Box(modifier = Modifier.size(118.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Soft halo, then the neon ring.
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Violet500.copy(alpha = 0.45f), Color.Transparent),
                ),
                radius = size.minDimension / 2f,
            )
            drawCircle(
                brush = Brush.sweepGradient(
                    colors = listOf(Violet400, Magenta500, Violet300, Violet400),
                ),
                radius = size.minDimension / 2f - 12.dp.toPx(),
                style = Stroke(width = 3.5.dp.toPx()),
            )
        }
        Image(
            painter = painterResource(id = R.drawable.profile_photo),
            contentDescription = "Profile photo",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(88.dp)
                .clip(CircleShape),
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 6.dp, end = 6.dp)
                .size(30.dp)
                .clip(CircleShape)
                .background(Violet500)
                .border(2.dp, Color(0xFF120A26), CircleShape)
                .clickable { /* edit */ },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.Edit,
                contentDescription = "Edit profile",
                tint = PureWhite,
                modifier = Modifier.size(14.dp),
            )
        }
    }
}

@Composable
private fun HeroStat(emoji: String, value: String, label: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = emoji, fontSize = 14.sp)
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary,
                modifier = Modifier.padding(start = 4.dp),
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = TextSecondary,
            modifier = Modifier.padding(top = 2.dp),
        )
    }
}

@Composable
private fun StatDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(34.dp)
            .background(PureWhite.copy(alpha = 0.12f)),
    )
}

// ---------------------------------------------------------------------------
// Personal information (white card, per request).
// ---------------------------------------------------------------------------

private data class InfoField(
    val label: String,
    val value: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
)

@Composable
private fun PersonalInfoCard(modifier: Modifier = Modifier) {
    val left = listOf(
        InfoField("Full Name", "Ansh", Icons.Outlined.Person),
        InfoField("Email", "ansh.bajaj@gmail.com", Icons.Outlined.Email),
        InfoField("Phone", "+91 98765 43210", Icons.Outlined.Call),
    )
    val right = listOf(
        InfoField("Date of Birth", "15 Aug 2007", Icons.Outlined.CalendarMonth),
        InfoField("Location", "New Delhi, India", Icons.Outlined.Place),
        InfoField("Member Since", "Jan 2024", Icons.Outlined.Schedule),
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(PureWhite)
            .padding(14.dp),
    ) {
        left.indices.forEach { rowIndex ->
            if (rowIndex > 0) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp)
                        .height(1.dp)
                        .background(InkDark.copy(alpha = 0.08f)),
                )
            }
            Row(modifier = Modifier.height(IntrinsicSize.Min)) {
                InfoCell(field = left[rowIndex], modifier = Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .padding(horizontal = 10.dp)
                        .width(1.dp)
                        .fillMaxHeight()
                        .background(InkDark.copy(alpha = 0.08f)),
                )
                InfoCell(field = right[rowIndex], modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun InfoCell(field: InfoField, modifier: Modifier = Modifier) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Violet500.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = field.icon,
                contentDescription = null,
                tint = Violet500,
                modifier = Modifier.size(17.dp),
            )
        }
        Column(modifier = Modifier.padding(start = 8.dp)) {
            Text(
                text = field.label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                color = InkSoft,
                maxLines = 1,
            )
            Text(
                text = field.value,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold),
                color = InkDark,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 1.dp),
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Refer & earn.
// ---------------------------------------------------------------------------

@Composable
private fun ReferEarnCard(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(SurfaceCard)
            .border(1.dp, BorderSubtle, RoundedCornerShape(22.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = "🎁", fontSize = 34.sp)
        Column(modifier = Modifier.weight(1f).padding(start = 10.dp, end = 10.dp)) {
            Text(
                text = "Invite your friends and earn rewards!",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary,
            )
            Text(
                text = "Your friend gets 7 days of Pro free and you earn 100 points.",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, lineHeight = 13.sp),
                color = TextSecondary,
                modifier = Modifier.padding(top = 3.dp),
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(SurfaceChip)
                    .border(1.dp, BorderSubtle, RoundedCornerShape(10.dp))
                    .clickable { /* copy */ }
                    .padding(horizontal = 9.dp, vertical = 7.dp),
            ) {
                Text(
                    text = "ANSH2025",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                )
                Icon(
                    imageVector = Icons.Outlined.ContentCopy,
                    contentDescription = "Copy code",
                    tint = TextSecondary,
                    modifier = Modifier.padding(start = 5.dp).size(12.dp),
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .padding(top = 8.dp)
                    .clip(RoundedCornerShape(percent = 50))
                    .background(JeeneGradients.primaryButton)
                    .clickable { /* share */ }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Share,
                    contentDescription = null,
                    tint = PureWhite,
                    modifier = Modifier.size(13.dp),
                )
                Text(
                    text = "Share Now",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp, fontWeight = FontWeight.Bold),
                    color = PureWhite,
                    modifier = Modifier.padding(start = 5.dp),
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Pro plans.
// ---------------------------------------------------------------------------

private data class ProPlan(
    val name: String,
    val price: String,
    val period: String,
    val badge: String?,
    val badgeColor: Color,
    val highlighted: Boolean,
)

private val proPlans = listOf(
    ProPlan("Monthly", "₹199", "/month", "Most Popular", Violet500, highlighted = true),
    ProPlan("Quarterly", "₹499", "/3 months", "Save 16%", Color(0xFF16A34A), highlighted = false),
    ProPlan("Yearly", "₹1499", "/year", "Best Value", Color(0xFFF59E0B), highlighted = false),
)

@Composable
private fun PlansCarousel(modifier: Modifier = Modifier) {
    val listState = rememberLazyListState()
    val activeIndex by remember {
        derivedStateOf { listState.firstVisibleItemIndex.coerceIn(0, proPlans.lastIndex) }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        LazyRow(
            state = listState,
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(proPlans.size) { index ->
                PlanCard(plan = proPlans[index])
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            horizontalArrangement = Arrangement.Center,
        ) {
            repeat(proPlans.size) { index ->
                Box(
                    modifier = Modifier
                        .padding(horizontal = 3.dp)
                        .size(width = if (index == activeIndex) 18.dp else 7.dp, height = 7.dp)
                        .clip(CircleShape)
                        .background(if (index == activeIndex) Violet500 else PureWhite.copy(alpha = 0.2f)),
                )
            }
        }
    }
}

@Composable
private fun PlanCard(plan: ProPlan) {
    Box(modifier = Modifier.padding(top = 12.dp)) {
        Column(
            modifier = Modifier
                .width(190.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(if (plan.highlighted) Color(0xFF1D1235) else SurfaceCard)
                .border(
                    width = if (plan.highlighted) 1.5.dp else 1.dp,
                    color = if (plan.highlighted) Violet500.copy(alpha = 0.7f) else BorderSubtle,
                    shape = RoundedCornerShape(20.dp),
                )
                .padding(14.dp)
                .padding(top = 8.dp),
        ) {
            Text(
                text = plan.name,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = TextPrimary,
            )
            Row(verticalAlignment = Alignment.Bottom, modifier = Modifier.padding(top = 6.dp)) {
                Text(
                    text = plan.price,
                    style = MaterialTheme.typography.headlineMedium.copy(fontSize = 24.sp, fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                )
                Text(
                    text = " ${plan.period}",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                    color = TextMuted,
                    modifier = Modifier.padding(bottom = 4.dp),
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            listOf("All Pro Features", "Unlimited PYQs", "Detailed Analytics").forEach { feature ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 3.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        tint = Color(0xFF4ADE80),
                        modifier = Modifier.size(13.dp),
                    )
                    Text(
                        text = feature,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                        color = TextSecondary,
                        modifier = Modifier.padding(start = 6.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (plan.highlighted) {
                            JeeneGradients.primaryButton
                        } else {
                            Brush.linearGradient(listOf(SurfaceChip, SurfaceChip))
                        },
                    )
                    .border(
                        1.dp,
                        if (plan.highlighted) Color.Transparent else BorderSubtle,
                        RoundedCornerShape(12.dp),
                    )
                    .clickable { /* upgrade */ }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Upgrade Now",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = PureWhite,
                )
            }
        }

        if (plan.badge != null) {
            Text(
                text = plan.badge,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Bold),
                color = PureWhite,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .clip(RoundedCornerShape(percent = 50))
                    .background(plan.badgeColor)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Logout.
// ---------------------------------------------------------------------------

@Composable
private fun LogoutRow(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(SurfaceCard)
            .border(1.dp, BorderSubtle, RoundedCornerShape(20.dp))
            .clickable { /* logout */ }
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(Color(0xFFF87171).copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.Logout,
                contentDescription = null,
                tint = Color(0xFFF87171),
                modifier = Modifier.size(20.dp),
            )
        }
        Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
            Text(
                text = "Logout",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = TextPrimary,
            )
            Text(
                text = "Sign out from your account",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                color = TextSecondary,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
        Icon(
            imageVector = Icons.Filled.ChevronRight,
            contentDescription = null,
            tint = TextSecondary,
            modifier = Modifier.size(20.dp),
        )
    }
}
