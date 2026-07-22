package com.jeene.app.ui.screens.doubt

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

private enum class DoubtRoute { Home, AskJeene, Topic }

/**
 * The Doubt tab with its own navigation: the tab root, plus the full-screen Ask-Jeene
 * and topic-detail pages. The topic page can be reached from the root's doubt cards or
 * from the chat's learning-plan card, and back returns to wherever it was opened from.
 * [onFullScreenChanged] tells the host to hide the floating bottom bar while a
 * full-screen page is open, matching the reference.
 */
@Composable
fun DoubtScreen(
    modifier: Modifier = Modifier,
    onFullScreenChanged: (Boolean) -> Unit = {},
) {
    var routeName by rememberSaveable { mutableStateOf(DoubtRoute.Home.name) }
    var topicIndex by rememberSaveable { mutableIntStateOf(0) }
    // Where the topic page was opened from, so back pops to the right place.
    var topicOrigin by rememberSaveable { mutableStateOf(DoubtRoute.Home.name) }
    val route = DoubtRoute.valueOf(routeName)

    // Keeps each route's state alive while AnimatedContent swaps them out — except the
    // chat, whose state is dropped on exit so Ask Jeene always reopens on the intro.
    val saveableStateHolder = rememberSaveableStateHolder()

    fun openTopic(index: Int, from: DoubtRoute) {
        topicIndex = index
        topicOrigin = from.name
        routeName = DoubtRoute.Topic.name
    }

    fun closeAskJeene() {
        saveableStateHolder.removeState(DoubtRoute.AskJeene.name)
        routeName = DoubtRoute.Home.name
    }

    fun pop() {
        when (route) {
            DoubtRoute.Topic -> routeName = topicOrigin
            DoubtRoute.AskJeene -> closeAskJeene()
            else -> routeName = DoubtRoute.Home.name
        }
    }

    LaunchedEffect(route) { onFullScreenChanged(route != DoubtRoute.Home) }
    BackHandler(enabled = route != DoubtRoute.Home) { pop() }

    AnimatedContent(
        targetState = route,
        transitionSpec = {
            if (targetState.ordinal < initialState.ordinal) {
                // Popping back: the lower page slides in from the left, the page exits right.
                (slideInHorizontally { -it / 4 } + fadeIn()) togetherWith
                    (slideOutHorizontally { it } + fadeOut())
            } else {
                (slideInHorizontally { it } + fadeIn()) togetherWith
                    (slideOutHorizontally { -it / 4 } + fadeOut())
            }
        },
        label = "doubtNav",
        modifier = modifier,
    ) { target ->
        saveableStateHolder.SaveableStateProvider(target.name) {
            when (target) {
                DoubtRoute.Home -> DoubtHomeScreen(
                    onAskJeene = { routeName = DoubtRoute.AskJeene.name },
                    onOpenDoubt = { index -> openTopic(index, from = DoubtRoute.Home) },
                )
                DoubtRoute.AskJeene -> AskJeeneScreen(
                    onBack = ::closeAskJeene,
                    onOpenTopic = { index -> openTopic(index, from = DoubtRoute.AskJeene) },
                )
                DoubtRoute.Topic -> TopicDetailScreen(
                    doubt = ongoingDoubts[topicIndex.coerceIn(ongoingDoubts.indices)],
                    onBack = ::pop,
                )
            }
        }
    }
}
