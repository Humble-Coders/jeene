package com.jeene.app.splash

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jeene.app.splash.avatar.AndroidAudioPlayer
import com.jeene.app.splash.avatar.AvatarController
import com.jeene.app.splash.avatar.AvatarState
import com.jeene.app.splash.avatar.DialogueRepository
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * The launch splash for jeene, lifted from the JeeneEducare onboarding: a grand cosmic wordmark
 * reveal, then Jeene speaks her welcome (the pre-baked WebP clip + audio). When the welcome finishes
 * — or the student taps to skip it — [onFinished] fires and the host swaps in the real app with an
 * animated hand-off. This screen owns its own [AvatarController]; nothing here touches the app's
 * home/doubt/report/profile screens.
 */
private enum class SplashPhase { INTRO, GREETING }

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val context = LocalContext.current
    val controller = remember { AvatarController(AndroidAudioPlayer(context)) }
    val avatarState by controller.state.collectAsState()
    DisposableEffect(controller) {
        onDispose { controller.dispose() }
    }

    var phase by remember { mutableStateOf(SplashPhase.INTRO) }
    // The student's onboarding choices — asked for on Jeene's welcome screen, exactly like the
    // JeeneEducare app. Hoisted here so a tap survives the avatar screen's recompositions.
    var selectedClass by remember { mutableStateOf<ClassLevel?>(null) }
    var selectedExam by remember { mutableStateOf<Exam?>(null) }

    // onFinished must fire exactly once — the student taps "Get Started" to enter the app.
    val finished = remember { mutableStateOf(false) }
    fun finish() {
        if (finished.value) return
        finished.value = true
        onFinished()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        CosmicBackground(Modifier.fillMaxSize())

        Crossfade(targetState = phase, animationSpec = tween(500), label = "splashPhase") { p ->
            when (p) {
                SplashPhase.INTRO -> IntroReveal(onFinished = { phase = SplashPhase.GREETING })
                SplashPhase.GREETING -> {
                    // Kick off Jeene's spoken welcome the moment the avatar beat appears. Unlike the
                    // intro, this beat does NOT auto-advance — the student stays here to pick their
                    // class + exam and taps "Get Started" to enter the app (mirrors JeeneEducare).
                    LaunchedEffect(Unit) {
                        controller.startSpeaking(DialogueRepository.greeting)
                    }
                    AvatarWelcome(
                        state = avatarState,
                        selectedClass = selectedClass,
                        selectedExam = selectedExam,
                        onClassSelected = { selectedClass = it },
                        onExamSelected = { selectedExam = it },
                        // Tapping Jeene just skips her spoken line; it does not leave the screen.
                        onSkipVoice = { controller.stopSpeaking() },
                        onContinue = { finish() },
                    )
                }
            }
        }
    }
}

/* ----------------------------------------------------------------------------------------------- */
/* Background                                                                                       */
/* ----------------------------------------------------------------------------------------------- */

private const val COSMIC_CYCLE_MS = 14_000

@Composable
private fun CosmicBackground(modifier: Modifier = Modifier) {
    // Deterministic starfield — generated once, not per recomposition.
    val stars = remember {
        val r = Random(7)
        List(64) { Triple(r.nextFloat(), r.nextFloat(), r.nextFloat()) }
    }

    // One shared, ever-reversing driver (never snaps back to 0, so there's no periodic glitch) for
    // the whole starfield + nebula, rather than a separate animation per star — cheap: a handful of
    // sines per frame, no bitmaps, no per-star Animatables.
    val infinite = rememberInfiniteTransition(label = "cosmic")
    val t by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = COSMIC_CYCLE_MS, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "time",
    )

    Canvas(modifier) {
        // Purple up top, settling to a single solid base across the lower half — so the avatar and
        // the content below it share one continuous background with no color step to read as a line.
        drawRect(
            Brush.verticalGradient(
                0f to SplashColors.backgroundTop,
                0.5f to SplashColors.backgroundBottom,
                1f to SplashColors.backgroundBottom,
            ),
        )

        // Elliptical drift on both nebulae — a slow, clearly visible float rather than a jump.
        val drift = 2f * Math.PI.toFloat() * t
        val vCenter = Offset(
            size.width * 0.82f + cos(drift) * size.width * 0.07f,
            size.height * 0.26f + sin(drift) * size.height * 0.07f,
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(SplashColors.nebulaViolet.copy(alpha = 0.55f), Color.Transparent),
                center = vCenter,
                radius = size.maxDimension * 0.62f,
            ),
            radius = size.maxDimension * 0.62f,
            center = vCenter,
        )
        val pCenter = Offset(
            size.width * 0.08f - cos(drift) * size.width * 0.06f,
            size.height * 0.82f - sin(drift) * size.height * 0.06f,
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(SplashColors.nebulaPink.copy(alpha = 0.40f), Color.Transparent),
                center = pCenter,
                radius = size.maxDimension * 0.55f,
            ),
            radius = size.maxDimension * 0.55f,
            center = pCenter,
        )

        // Twinkle: each star pulses brightness AND size at its own period/phase, so they never fall
        // into visible lock-step. Wide enough swings (alpha 0.35-1.0, size 0.75-1.0) to actually read
        // as sparkle rather than a barely-perceptible shimmer.
        stars.forEach { (x, y, i) ->
            val period = 0.3f + 0.7f * i
            val pulse = 0.5f + 0.5f * sin(2f * Math.PI.toFloat() * (t / period + x))
            val twinkleAlpha = 0.35f + 0.65f * pulse
            val sizeScale = 0.75f + 0.35f * pulse
            drawCircle(
                color = Color.White.copy(alpha = (0.12f + 0.55f * i) * twinkleAlpha),
                radius = (0.6f + 1.7f * i).dp.toPx() * sizeScale,
                center = Offset(x * size.width, y * size.height),
            )
        }
    }
}

/* ----------------------------------------------------------------------------------------------- */
/* Wordmark                                                                                         */
/* ----------------------------------------------------------------------------------------------- */

@Composable
private fun Wordmark(mainSize: TextUnit, modifier: Modifier = Modifier) {
    Row(modifier = modifier, verticalAlignment = Alignment.Top) {
        Text(
            text = SplashBrand.appName,
            color = SplashColors.textPrimary,
            fontWeight = FontWeight.Black,
            fontSize = mainSize,
            letterSpacing = (-1).sp,
        )
        Spacer(Modifier.width(3.dp))
        Text(
            text = "✦",
            color = SplashColors.accentGold,
            fontSize = (mainSize.value * 0.42f).sp,
        )
    }
}

/* ----------------------------------------------------------------------------------------------- */
/* Phase 1 — grand reveal                                                                           */
/* ----------------------------------------------------------------------------------------------- */

@Composable
private fun IntroReveal(onFinished: () -> Unit) {
    var shown by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(if (shown) 1f else 0.86f, tween(800, easing = FastOutSlowInEasing), label = "scale")
    val alpha by animateFloatAsState(if (shown) 1f else 0f, tween(700), label = "alpha")
    val underline by animateFloatAsState(if (shown) 1f else 0f, tween(900, delayMillis = 220), label = "underline")

    LaunchedEffect(Unit) {
        shown = true
        delay(2100)
        onFinished()
    }

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.graphicsLayer {
                this.alpha = alpha
                scaleX = scale
                scaleY = scale
            },
        ) {
            Wordmark(mainSize = 54.sp)
            Spacer(Modifier.height(12.dp))
            Box(
                Modifier
                    .height(3.dp)
                    .width((128 * underline).dp)
                    .clip(RoundedCornerShape(50))
                    .background(Brush.horizontalGradient(listOf(SplashColors.primary, SplashColors.accentPink))),
            )
            Spacer(Modifier.height(18.dp))
            Text(SplashBrand.tagline, color = SplashColors.textSecondary, fontSize = 15.sp)
        }
    }
}

/* ----------------------------------------------------------------------------------------------- */
/* Phase 2 — avatar welcome                                                                         */
/* ----------------------------------------------------------------------------------------------- */

@Composable
private fun AvatarWelcome(
    state: AvatarState,
    selectedClass: ClassLevel?,
    selectedExam: Exam?,
    onClassSelected: (ClassLevel) -> Unit,
    onExamSelected: (Exam) -> Unit,
    onSkipVoice: () -> Unit,
    onContinue: () -> Unit,
) {
    var avatarShown by remember { mutableStateOf(false) }
    val avatarAlpha by animateFloatAsState(if (avatarShown) 1f else 0f, tween(700), label = "avatarAlpha")
    val avatarScale by animateFloatAsState(if (avatarShown) 1f else 0.94f, tween(700, easing = FastOutSlowInEasing), label = "avatarScale")

    // Class/exam selection is available from the moment this screen appears — the student doesn't
    // have to wait for Jeene's spoken welcome to finish. A short stagger after the avatar's own
    // entrance keeps the reveal feeling designed rather than everything landing at once.
    var selectionShown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        avatarShown = true
        delay(200)
        selectionShown = true
    }

    // The source clip is fully opaque (no alpha matte) — its own backdrop is baked-in pixels, not
    // transparency. Painting a color on top of an opaque layer can only ever approximate a match,
    // which is what read as a hard line. The correct fix fades the avatar's OWN pixels to
    // transparent at the edges (a real alpha vignette via DstIn), so the cosmic background — an
    // actual sibling layer directly behind it — shows through with a guaranteed, exact match.
    val verticalVignette = remember {
        Brush.verticalGradient(
            0.00f to Color.Transparent,
            0.07f to Color.Black,
            0.60f to Color.Black,
            0.86f to Color.Transparent,
            1.00f to Color.Transparent,
        )
    }
    val horizontalVignette = remember {
        Brush.horizontalGradient(
            0.00f to Color.Transparent,
            0.10f to Color.Black,
            0.90f to Color.Black,
            1.00f to Color.Transparent,
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Full-width hero avatar: bleeds edge to edge, anchored to the top, vignette-masked so it
        // dissolves into the cosmic background on every side with no visible box. Inset below the
        // status bar / cutout so her head is never crammed against — or hidden behind — the notch.
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars.union(WindowInsets.displayCutout))
                .padding(top = 8.dp)
                .aspectRatio(540f / 713f),
        ) {
            com.jeene.app.splash.avatar.WelcomeAvatarView(
                state = state,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        this.alpha = avatarAlpha
                        scaleX = avatarScale
                        scaleY = avatarScale
                        compositingStrategy = CompositingStrategy.Offscreen
                    }
                    .drawWithContent {
                        drawContent()
                        drawRect(verticalVignette, blendMode = BlendMode.DstIn)
                        drawRect(horizontalVignette, blendMode = BlendMode.DstIn)
                    }
                    .clickable(enabled = state.isTalking) { onSkipVoice() },
            )
        }

        // Foreground: wordmark at the top, spoken caption anchored near the bottom.
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(horizontal = 24.dp, vertical = 16.dp),
        ) {
            // Wordmark only here — the tagline lives in the grand intro, so nothing sits on Jeene's face.
            Wordmark(mainSize = 26.sp)

            Spacer(Modifier.weight(1f))

            // Spoken caption while Jeene talks.
            AnimatedVisibility(visible = state.isTalking && state.dialogueText.isNotEmpty()) {
                Text(
                    text = state.dialogueText,
                    color = SplashColors.textPrimary,
                    fontSize = 15.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(SplashColors.surface.copy(alpha = 0.66f))
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                )
            }

            // Selection prompt: present from the start, alongside the greeting, not gated on it.
            AnimatedVisibility(
                visible = selectionShown,
                enter = fadeIn(tween(500)) + slideInVertically(tween(500, easing = FastOutSlowInEasing)) { it / 3 },
            ) {
                SelectionPanel(
                    selectedClass = selectedClass,
                    selectedExam = selectedExam,
                    onClassSelected = onClassSelected,
                    onExamSelected = onExamSelected,
                    onContinue = onContinue,
                )
            }
        }
    }
}

/* ----------------------------------------------------------------------------------------------- */
/* Class / exam selection                                                                          */
/* ----------------------------------------------------------------------------------------------- */

@Composable
private fun SelectionPanel(
    selectedClass: ClassLevel?,
    selectedExam: Exam?,
    onClassSelected: (ClassLevel) -> Unit,
    onExamSelected: (Exam) -> Unit,
    onContinue: () -> Unit,
) {
    val canContinue = selectedClass != null && selectedExam != null
    Column(modifier = Modifier.fillMaxWidth()) {
        Text("Let's personalise your prep", color = SplashColors.textPrimary, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(4.dp))
        Text("Tell Jeene about you", color = SplashColors.textSecondary, fontSize = 14.sp)

        Spacer(Modifier.height(20.dp))
        Text("I'M IN", color = SplashColors.textTertiary, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ClassLevel.entries.forEach { level ->
                SelectionCard(
                    label = level.label,
                    selected = selectedClass == level,
                    modifier = Modifier.weight(1f),
                    onClick = { onClassSelected(level) },
                )
            }
        }

        Spacer(Modifier.height(18.dp))
        Text("PREPARING FOR", color = SplashColors.textTertiary, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Exam.entries.forEach { exam ->
                SelectionCard(
                    label = exam.label,
                    selected = selectedExam == exam,
                    modifier = Modifier.weight(1f),
                    onClick = { onExamSelected(exam) },
                )
            }
        }

        Spacer(Modifier.height(24.dp))
        ContinueButton(enabled = canContinue, onClick = onContinue)
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun SelectionCard(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val borderBrush = if (selected) {
        Brush.horizontalGradient(listOf(SplashColors.primaryBright, SplashColors.accentPink))
    } else {
        Brush.horizontalGradient(listOf(SplashColors.outline, SplashColors.outline))
    }
    Box(
        modifier = modifier
            .height(60.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(if (selected) SplashColors.primary.copy(alpha = 0.18f) else SplashColors.surfaceElevated)
            .border(width = if (selected) 1.5.dp else 1.dp, brush = borderBrush, shape = RoundedCornerShape(18.dp))
            .clickable { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = if (selected) SplashColors.textPrimary else SplashColors.textSecondary,
            fontSize = 16.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
        )
        if (selected) {
            Text(
                text = "✓",
                color = SplashColors.accentGold,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.TopEnd).padding(8.dp),
            )
        }
    }
}

@Composable
private fun ContinueButton(enabled: Boolean, onClick: () -> Unit) {
    val alpha by animateFloatAsState(if (enabled) 1f else 0.4f, tween(300), label = "ctaAlpha")
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp)
            .graphicsLayer { this.alpha = alpha }
            .clip(RoundedCornerShape(50))
            .background(Brush.horizontalGradient(listOf(SplashColors.primary, SplashColors.primaryBright)))
            .clickable(enabled = enabled) { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Text("Get Started", color = SplashColors.onPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
    }
}
