package com.jeene.app.ui.screens.home.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.jeene.app.R
import com.jeene.app.ui.components.GradientBorder
import com.jeene.app.ui.components.HeaderGlow
import com.jeene.app.ui.theme.BorderSubtle
import com.jeene.app.ui.theme.SurfaceChip
import com.jeene.app.ui.theme.TextPrimary
import com.jeene.app.ui.theme.TextSecondary
import com.jeene.app.ui.theme.Violet300
import com.jeene.app.ui.theme.Violet400

// Avatar's natural render size; it is clipped by the header so its lower body is cut off
// around the search bar, leaving just head + shoulders + crossed arms visible.
private val AvatarWidth = 186.dp
private val AvatarRenderHeight = 290.dp

@Composable
fun HomeHeader(
    studentName: String,
    examTrack: String,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    // The header Box wraps its Column, so the glow and the avatar clip fill exactly the
    // greeting + search area with no empty space below the search bar.
    Box(modifier = modifier.fillMaxWidth().clipToBounds()) {
        HeaderGlow(modifier = Modifier.matchParentSize())

        // matchParentSize clip layer: the avatar overflows it and gets cropped at the
        // header's bottom (the search bar) without expanding the header's height.
        Box(modifier = Modifier.matchParentSize().clipToBounds()) {
            Image(
                painter = painterResource(id = R.drawable.avatar_mentor),
                contentDescription = "Your mentor",
                contentScale = ContentScale.Fit,
                alignment = Alignment.TopCenter,
                // wrapContentHeight(unbounded) lets the image keep its full render height
                // when the header is shorter; anchored Top so the excess is cropped at the
                // bottom instead of the head drifting up into the status bar.
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(top = 10.dp)
                    .width(AvatarWidth)
                    .wrapContentHeight(align = Alignment.Top, unbounded = true)
                    .requiredHeight(AvatarRenderHeight),
            )
        }

        Column(
            modifier = Modifier
                .statusBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(top = 28.dp, bottom = 8.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ExamTrackBadge(text = examTrack)
                Spacer(modifier = Modifier.weight(1f))
                NotificationBell()
            }

            Column(modifier = Modifier.padding(top = 24.dp).fillMaxWidth(0.62f)) {
                Text(
                    text = "Welcome back,",
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextPrimary,
                )
                Text(
                    text = "$studentName! 👋",
                    style = MaterialTheme.typography.headlineLarge,
                    color = TextPrimary,
                )
                Text(
                    text = "Let's make today count. ✨",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }

            HomeSearchBar(
                query = searchQuery,
                onQueryChange = onSearchQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 20.dp),
            )
        }
    }
}

@Composable
private fun ExamTrackBadge(text: String) {
    Box {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(percent = 50))
                .background(SurfaceChip)
                .clickable { /* switch track */ }
                .padding(start = 16.dp, end = 10.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = TextPrimary,
            )
            Icon(
                imageVector = Icons.Filled.KeyboardArrowDown,
                contentDescription = "Change track",
                tint = Violet300,
                modifier = Modifier.padding(start = 2.dp).size(20.dp),
            )
        }
        GradientBorder(modifier = Modifier.matchParentSize(), cornerRadius = 21.dp)
    }
}

@Composable
private fun NotificationBell() {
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
