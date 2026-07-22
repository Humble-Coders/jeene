package com.jeene.app.ui.screens.home

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.jeene.app.ui.screens.subject.ChapterTopicsScreen
import com.jeene.app.ui.screens.subject.SubjectChaptersScreen
import com.jeene.app.ui.screens.subject.SubjectJourney
import com.jeene.app.ui.screens.subject.subjectJourneys

private data class HomeRoute(val journey: SubjectJourney?, val chapterIndex: Int) {
    val level: Int
        get() = when {
            journey == null -> 0
            chapterIndex < 0 -> 1
            else -> 2
        }
}

/**
 * The Home tab plus its full-screen pages: the subject-chapters journey and, one level
 * deeper, the topics of a chosen chapter. [onFullScreenChanged] hides the floating
 * bottom bar while any full-screen page is open.
 */
@Composable
fun HomeTab(
    modifier: Modifier = Modifier,
    onFullScreenChanged: (Boolean) -> Unit = {},
) {
    var openSubject by rememberSaveable { mutableStateOf("") }
    var openChapter by rememberSaveable { mutableIntStateOf(-1) }
    val journey = subjectJourneys.firstOrNull { it.name.equals(openSubject, ignoreCase = true) }
    val route = HomeRoute(journey, if (journey != null) openChapter else -1)

    LaunchedEffect(route.level) { onFullScreenChanged(route.level > 0) }
    BackHandler(enabled = route.level > 0) {
        if (openChapter >= 0) {
            openChapter = -1
        } else {
            openSubject = ""
        }
    }

    val saveableStateHolder = rememberSaveableStateHolder()

    AnimatedContent(
        targetState = route,
        transitionSpec = {
            if (targetState.level < initialState.level) {
                (slideInHorizontally { -it / 4 } + fadeIn()) togetherWith
                    (slideOutHorizontally { it } + fadeOut())
            } else {
                (slideInHorizontally { it } + fadeIn()) togetherWith
                    (slideOutHorizontally { -it / 4 } + fadeOut())
            }
        },
        label = "homeNav",
        modifier = modifier,
    ) { target ->
        val key = "home:${target.journey?.name ?: "root"}:${target.chapterIndex}"
        saveableStateHolder.SaveableStateProvider(key) {
            when {
                target.journey == null -> HomeScreen(
                    onSubjectClick = { openSubject = it },
                )
                target.chapterIndex < 0 -> SubjectChaptersScreen(
                    journey = target.journey,
                    onBack = { openSubject = "" },
                    onOpenChapter = { index -> openChapter = index },
                )
                else -> ChapterTopicsScreen(
                    journey = target.journey,
                    chapterIndex = target.chapterIndex,
                    onBack = { openChapter = -1 },
                )
            }
        }
    }
}
