package com.jeene.app.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.jeene.app.ui.screens.home.components.ContinueLearningCarousel
import com.jeene.app.ui.screens.home.components.HomeHeader
import com.jeene.app.ui.screens.home.components.InsightOfTheDayCard
import com.jeene.app.ui.screens.home.components.SubjectsSection
import com.jeene.app.ui.screens.home.components.TodaysPyqCard
import com.jeene.app.ui.screens.home.model.dailyInsights

/**
 * The whole screen scrolls as one list. Sections that bleed edge-to-edge (header,
 * subject row, carousel) manage their own horizontal padding; the boxed cards get 20dp.
 */
@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    onSubjectClick: (String) -> Unit = {},
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }

    // The floating bar occupies the nav-bar inset + 16dp margin + 70dp of bar; reserve
    // that plus breathing room so the last card can always scroll clear of it.
    val navBarInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        contentPadding = PaddingValues(bottom = navBarInset + 110.dp),
    ) {
        item {
            HomeHeader(
                studentName = "Ansh",
                examTrack = "NEET | 11th",
                searchQuery = searchQuery,
                onSearchQueryChange = { searchQuery = it },
            )
        }

        item {
            InsightOfTheDayCard(
                insights = dailyInsights,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }

        item {
            SubjectsSection(onSubjectClick = onSubjectClick)
        }

        item {
            TodaysPyqCard(
                subject = "Physics",
                topic = "Laws of Motion",
                difficulty = 3,
                xp = 10,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }

        item {
            ContinueLearningCarousel()
        }
    }
}
