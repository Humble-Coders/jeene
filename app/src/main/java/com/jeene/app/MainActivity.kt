package com.jeene.app

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.jeene.app.ui.components.FloatingBottomBar
import com.jeene.app.ui.navigation.JeeneDestination
import com.jeene.app.ui.screens.doubt.DoubtScreen
import com.jeene.app.ui.screens.home.HomeTab
import com.jeene.app.ui.screens.profile.ProfileScreen
import com.jeene.app.ui.screens.report.AnalyticsScreen
import com.jeene.app.splash.SplashScreen
import com.jeene.app.ui.theme.Canvas
import com.jeene.app.ui.theme.JeeneGradients
import com.jeene.app.ui.theme.JeeneTheme
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.haze
import dev.chrisbanes.haze.hazeChild

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Dark, transparent system bars so light icons show over the near-black canvas.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
        )
        setContent {
            JeeneTheme {
                // The launch splash (cosmic reveal + Jeene's spoken welcome) shows once per launch,
                // then hands off to the real app. Saveable so a rotation mid-session doesn't replay it.
                var showSplash by rememberSaveable { mutableStateOf(true) }
                AnimatedContent(
                    targetState = showSplash,
                    // Splash zooms through and fades out while the app fades in scaling up — a soft,
                    // designed hand-off rather than a hard cut from splash to home.
                    transitionSpec = {
                        (fadeIn(tween(700, delayMillis = 100)) +
                            scaleIn(tween(700), initialScale = 0.92f)) togetherWith
                            (fadeOut(tween(400)) + scaleOut(tween(400), targetScale = 1.06f))
                    },
                    label = "splashToApp",
                ) { splash ->
                    if (splash) {
                        SplashScreen(onFinished = { showSplash = false })
                    } else {
                        JeeneApp()
                    }
                }
            }
        }
    }
}

@Composable
private fun JeeneApp() {
    var selectedDestination by remember { mutableStateOf(JeeneDestination.Home) }
    // True while a tab is showing one of its full-screen pages (Ask Jeene, topic detail,
    // subject chapters), which hide the floating bar exactly like the reference.
    var doubtFullScreen by rememberSaveable { mutableStateOf(false) }
    var homeFullScreen by rememberSaveable { mutableStateOf(false) }

    // Lets the bottom strip render a live blur of whatever content scrolls beneath it.
    val hazeState = remember { HazeState() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(JeeneGradients.canvas),
    ) {
        // SaveableStateProvider keeps each tab's state (search text, scroll position)
        // alive while Crossfade removes it from composition.
        val saveableStateHolder = rememberSaveableStateHolder()
        Box(modifier = Modifier.fillMaxSize().haze(state = hazeState)) {
            Crossfade(targetState = selectedDestination, label = "tabContent") { destination ->
                saveableStateHolder.SaveableStateProvider(destination.name) {
                    when (destination) {
                        JeeneDestination.Home -> HomeTab(
                            onFullScreenChanged = { homeFullScreen = it },
                        )
                        JeeneDestination.Doubt -> DoubtScreen(
                            onFullScreenChanged = { doubtFullScreen = it },
                        )
                        JeeneDestination.Report -> AnalyticsScreen(
                            onBack = { selectedDestination = JeeneDestination.Home },
                        )
                        JeeneDestination.Profile -> ProfileScreen()
                    }
                }
            }
        }

        val barVisible = when (selectedDestination) {
            JeeneDestination.Home -> !homeFullScreen
            JeeneDestination.Doubt -> !doubtFullScreen
            else -> true
        }
        AnimatedVisibility(
            visible = barVisible,
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 },
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            // Frosted strip: everything from just above the bar down to the screen edge
            // shows the content behind it blurred, like the reference.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .hazeChild(
                        state = hazeState,
                        style = HazeStyle(
                            tint = Canvas.copy(alpha = 0.55f),
                            blurRadius = 24.dp,
                        ),
                    ),
            ) {
                FloatingBottomBar(
                    selected = selectedDestination,
                    onSelect = { selectedDestination = it },
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                )
            }
        }
    }
}

@Composable
private fun PlaceholderScreen(message: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
    }
}
