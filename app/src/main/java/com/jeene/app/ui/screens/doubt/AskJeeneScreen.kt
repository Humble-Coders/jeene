package com.jeene.app.ui.screens.doubt

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jeene.app.R
import com.jeene.app.ui.components.AtomGlyph
import com.jeene.app.ui.components.GradientBorder
import com.jeene.app.ui.theme.Amber300
import com.jeene.app.ui.theme.BorderSubtle
import com.jeene.app.ui.theme.JeeneGradients
import com.jeene.app.ui.theme.PureWhite
import com.jeene.app.ui.theme.SurfaceCard
import com.jeene.app.ui.theme.SurfaceChip
import com.jeene.app.ui.theme.SurfaceInput
import com.jeene.app.ui.theme.TextMuted
import com.jeene.app.ui.theme.TextPrimary
import com.jeene.app.ui.theme.TextSecondary
import com.jeene.app.ui.theme.Violet200
import com.jeene.app.ui.theme.Violet300
import com.jeene.app.ui.theme.Violet400
import com.jeene.app.ui.theme.Violet500
import com.jeene.app.ui.theme.Violet600
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

// Dark ink used for text on the light plan card, matching the "Stuck" banner.
private val InkDark = Color(0xFF241A45)
private val InkSoft = Color(0xFF4A3D6E)

/**
 * Screen 2 of the Doubt flow. Starts as the full-screen Jeene intro; once the student
 * sends their first doubt, it becomes the chat conversation with the learning-path plan.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun AskJeeneScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenTopic: (Int) -> Unit = {},
) {
    var input by rememberSaveable { mutableStateOf("") }
    var chatStarted by rememberSaveable { mutableStateOf(false) }
    var firstTopic by rememberSaveable { mutableStateOf("") }
    var sentAt by rememberSaveable { mutableStateOf("") }
    val extraMessages = rememberSaveable(
        saver = listSaver(save = { it.toList() }, restore = { it.toMutableStateList() }),
    ) { mutableStateListOf<String>() }

    val timeFormat = remember { SimpleDateFormat("h:mm a", Locale.ENGLISH) }
    val chatScroll = rememberScrollState()
    val introScroll = rememberScrollState()

    fun send() {
        val text = input.trim()
        if (text.isEmpty()) return
        if (!chatStarted) {
            firstTopic = text
            sentAt = timeFormat.format(Date())
            chatStarted = true
        } else {
            extraMessages += text
        }
        input = ""
    }

    // Keep the newest message in view.
    LaunchedEffect(chatStarted, extraMessages.size) {
        if (chatStarted) chatScroll.animateScrollTo(chatScroll.maxValue)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding(),
    ) {
        // Top bar.
        Row(
            modifier = Modifier
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SquareIconButton(
                icon = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                onClick = onBack,
            )
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "Ask your doubt to Jeene ✨",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                )
                Text(
                    text = "Your AI mentor is here to help!",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = TextSecondary,
                )
            }
            SquareIconButton(
                icon = if (chatStarted) Icons.Outlined.History else Icons.Filled.AutoAwesome,
                contentDescription = if (chatStarted) "History" else "Magic",
                onClick = { /* history */ },
            )
        }

        if (chatStarted) {
            ChatConversation(
                topicText = firstTopic,
                sentAt = sentAt,
                extraMessages = extraMessages,
                onOpenTopic = onOpenTopic,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(chatScroll),
            )
        } else {
            IntroContent(
                onSuggestion = { input = it },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(introScroll),
            )
        }

        // Chat input bar.
        Row(
            modifier = Modifier
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 12.dp, top = 4.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(30.dp))
                .background(SurfaceInput)
                .border(1.dp, BorderSubtle, RoundedCornerShape(30.dp))
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Violet500.copy(alpha = 0.30f))
                    .border(1.dp, Violet400.copy(alpha = 0.5f), CircleShape)
                    .clickable { /* attach */ },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "Attach",
                    tint = Violet200,
                    modifier = Modifier.size(20.dp),
                )
            }
            Box(
                modifier = Modifier.weight(1f).padding(horizontal = 12.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (input.isEmpty()) {
                    Text(
                        text = "Type your doubt here...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted,
                        maxLines = 1,
                    )
                }
                BasicTextField(
                    value = input,
                    onValueChange = { input = it },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.merge(TextStyle(color = TextPrimary)),
                    cursorBrush = SolidColor(Violet300),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { send() }),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .shadow(8.dp, CircleShape, ambientColor = Violet500, spotColor = Violet500)
                    .clip(CircleShape)
                    .background(JeeneGradients.primaryButton)
                    .clickable { send() },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Send",
                    tint = PureWhite,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Intro state (before the first message).
// ---------------------------------------------------------------------------

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun IntroContent(
    onSuggestion: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        JeeneHero(
            modifier = Modifier
                .fillMaxWidth()
                .height(390.dp),
        )

        Text(
            text = buildAnnotatedString {
                append("Hi there! I'm ")
                withStyle(SpanStyle(color = Violet300)) { append("Jeene") }
                append(" ✨")
            },
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = TextPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 18.dp),
        )
        Text(
            text = "I'm your AI study buddy. Ask me anything,\nany topic, anytime. Let's solve it together! 🚀",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 10.dp, start = 24.dp, end = 24.dp),
        )

        // Suggestion chips.
        Column(
            modifier = Modifier
                .padding(top = 22.dp, start = 20.dp, end = 20.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(SurfaceCard.copy(alpha = 0.7f))
                .border(1.dp, BorderSubtle, RoundedCornerShape(18.dp))
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "Try asking something like:",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = Violet300,
            )
            FlowRow(
                modifier = Modifier.padding(top = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf("Explain Newton's laws", "How to solve this?", "What is momentum?").forEach { suggestion ->
                    Text(
                        text = suggestion,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = TextSecondary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(SurfaceChip)
                            .border(1.dp, BorderSubtle, RoundedCornerShape(10.dp))
                            .clickable { onSuggestion(suggestion) }
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

// ---------------------------------------------------------------------------
// Chat state (after the first message).
// ---------------------------------------------------------------------------

@Composable
private fun ChatConversation(
    topicText: String,
    sentAt: String,
    extraMessages: List<String>,
    onOpenTopic: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    // The plan adapts to whichever known topic the student mentioned; Kinematics is the
    // reference default.
    val doubtIndex = ongoingDoubts.indexOfFirst { candidate ->
        topicText.contains(candidate.title, ignoreCase = true) ||
            topicText.contains(candidate.subject, ignoreCase = true)
    }.takeIf { it >= 0 } ?: 0
    val doubt = ongoingDoubts[doubtIndex]

    Column(modifier = modifier.padding(horizontal = 16.dp)) {
        JeeneIntroBanner(modifier = Modifier.padding(top = 4.dp))

        DateChip(
            text = "Today, $sentAt",
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(top = 16.dp),
        )

        UserBubble(
            text = topicText,
            time = sentAt,
            modifier = Modifier
                .align(Alignment.End)
                .padding(top = 14.dp),
        )

        JeeneBubble(
            text = "No worries! Let's break it down step by step. 🚀",
            time = sentAt,
            modifier = Modifier.padding(top = 14.dp),
        )

        LearningPlanCard(
            doubt = doubt,
            onClick = { onOpenTopic(doubtIndex) },
            modifier = Modifier.padding(top = 22.dp),
        )

        JeeneBubble(
            text = "Shall we start with Step 1? ✨",
            time = sentAt,
            modifier = Modifier.padding(top = 18.dp),
        )

        extraMessages.forEach { message ->
            UserBubble(
                text = message,
                time = sentAt,
                modifier = Modifier
                    .align(Alignment.End)
                    .padding(top = 14.dp),
            )
            JeeneBubble(
                text = "Got it! We'll cover that too — let's begin with Step 1. ✨",
                time = sentAt,
                modifier = Modifier.padding(top = 14.dp),
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

/** Banner at the top of the chat: Jeene over a neon ring, greeting the student. */
@Composable
private fun JeeneIntroBanner(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF2C1760), Color(0xFF180C36)))),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Avatar in front of a glowing ring.
            Box(
                modifier = Modifier.size(width = 118.dp, height = 128.dp),
                contentAlignment = Alignment.BottomCenter,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val ringCenter = Offset(size.width * 0.52f, size.height * 0.42f)
                    val ringRadius = size.width * 0.36f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Violet500.copy(alpha = 0.45f), Color.Transparent),
                            center = ringCenter,
                            radius = ringRadius * 1.6f,
                        ),
                        center = ringCenter,
                        radius = ringRadius * 1.6f,
                    )
                    drawCircle(
                        color = Violet400.copy(alpha = 0.85f),
                        center = ringCenter,
                        radius = ringRadius,
                        style = Stroke(width = 5f),
                    )
                    drawCircle(
                        color = Violet300.copy(alpha = 0.35f),
                        center = ringCenter,
                        radius = ringRadius * 1.22f,
                        style = Stroke(width = 2f),
                    )
                }
                Image(
                    painter = painterResource(id = R.drawable.avatar_mentor),
                    contentDescription = "Jeene",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.width(104.dp),
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 16.dp, horizontal = 4.dp),
            ) {
                Text(
                    text = "Hey Ansh! 👋",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                )
                Text(
                    text = "I'm Jeene, your AI study buddy.\nAsk me anything, anytime!",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }

            AtomGlyph(
                modifier = Modifier
                    .padding(end = 14.dp)
                    .size(46.dp),
                color = Violet300.copy(alpha = 0.6f),
                strokeWidth = 2.5f,
            )
        }

        GradientBorder(modifier = Modifier.matchParentSize(), cornerRadius = 22.dp)
    }
}

@Composable
private fun DateChip(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = TextSecondary,
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(SurfaceChip)
            .border(1.dp, BorderSubtle, RoundedCornerShape(10.dp))
            .padding(horizontal = 14.dp, vertical = 6.dp),
    )
}

@Composable
private fun UserBubble(text: String, time: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.End) {
        Box(
            modifier = Modifier
                .padding(start = 48.dp)
                .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 5.dp))
                .background(Brush.linearGradient(listOf(Violet500, Violet600)))
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = PureWhite,
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(top = 5.dp, end = 2.dp),
        ) {
            Text(
                text = time,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = TextMuted,
            )
            Icon(
                imageVector = Icons.Filled.DoneAll,
                contentDescription = null,
                tint = Violet300,
                modifier = Modifier.padding(start = 4.dp).size(14.dp),
            )
        }
    }
}

@Composable
private fun JeeneBubble(text: String, time: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Row(verticalAlignment = Alignment.Top) {
            Image(
                painter = painterResource(id = R.drawable.avatar_mentor),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopCenter,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .border(1.dp, Violet400.copy(alpha = 0.6f), CircleShape),
            )
            Box(
                modifier = Modifier
                    .padding(start = 10.dp, end = 40.dp)
                    .clip(RoundedCornerShape(topStart = 5.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 18.dp))
                    .background(SurfaceChip)
                    .border(
                        1.dp,
                        BorderSubtle,
                        RoundedCornerShape(topStart = 5.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 18.dp),
                    )
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary,
                )
            }
        }
        Text(
            text = time,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = TextMuted,
            modifier = Modifier.padding(start = 46.dp, top = 5.dp),
        )
    }
}

// ---------------------------------------------------------------------------
// Learning-path plan card.
// ---------------------------------------------------------------------------

private data class PlanStep(
    val title: String,
    val detail: String,
    val accent: Color,
)

@Composable
private fun LearningPlanCard(
    doubt: OngoingDoubt,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val steps = listOf(
        PlanStep("Understand the Basics", "Get a clear understanding of velocity, speed, and acceleration.", Color(0xFF7C3AED)),
        PlanStep("Learn the Formulas", "Explore the key equations used in ${doubt.title.lowercase(Locale.ENGLISH)}.", Color(0xFFDB2777)),
        PlanStep("Solve Example Problems", "Solve typical problems to strengthen your concept.", Color(0xFF16A34A)),
    )

    // Wrapper stays unclipped so the clipboard and the seal badge can overlap the card.
    Box(modifier = modifier.fillMaxWidth().padding(top = 14.dp, end = 4.dp)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(14.dp, RoundedCornerShape(24.dp), ambientColor = Violet500, spotColor = Violet500)
                .clip(RoundedCornerShape(24.dp))
                .background(Brush.linearGradient(listOf(Color(0xFFF4EEFF), Color(0xFFE3D7F8))))
                .clickable(onClick = onClick)
                .padding(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Spacer(modifier = Modifier.width(48.dp))
                Text(
                    text = "Please follow this 👆 ✨",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = InkDark,
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(56.dp))
            }
            Text(
                text = "I've created a step-by-step plan to make this super easy for you. Let's crack it together! 😎",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                color = InkSoft,
                modifier = Modifier.padding(top = 8.dp, end = 40.dp),
            )

            // Topic summary.
            Column(
                modifier = Modifier
                    .padding(top = 14.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Violet500.copy(alpha = 0.10f))
                    .padding(10.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Brush.verticalGradient(listOf(Violet400, Violet600))),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${doubt.steps}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = PureWhite,
                            )
                            Text(
                                text = "Steps",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, lineHeight = 9.sp),
                                color = PureWhite.copy(alpha = 0.9f),
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .padding(start = 10.dp)
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(PureWhite)
                            .border(1.dp, Violet400.copy(alpha = 0.4f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        DoubtGlyphIcon(glyph = doubt.glyph, tint = Violet500, size = 22.dp)
                    }
                    Column(modifier = Modifier.weight(1f).padding(start = 10.dp, end = 6.dp)) {
                        Text(
                            text = doubt.title,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = InkDark,
                        )
                        Text(
                            text = "${doubt.subject}  •  ${doubt.detail}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = InkSoft,
                        )
                    }
                    Text(
                        text = "${doubt.percent}%",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = InkDark,
                    )
                }
                SegmentedProgressBar(
                    progress = doubt.progress,
                    color = Violet500,
                    trackColor = Violet500.copy(alpha = 0.18f),
                    height = 5.dp,
                    modifier = Modifier
                        .padding(top = 10.dp)
                        .fillMaxWidth(),
                )
            }

            // Steps.
            steps.forEachIndexed { index, step ->
                PlanStepRow(
                    number = index + 1,
                    step = step,
                    onClick = onClick,
                    modifier = Modifier.padding(top = 10.dp),
                )
            }
        }

        // Clipboard poking out of the top-left corner.
        Text(
            text = "📋",
            fontSize = 34.sp,
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = 10.dp, y = (-2).dp)
                .rotate(-10f),
        )

        // "Your Learning Path" seal, overlapping the top-right corner.
        LearningPathBadge(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 6.dp, y = (-16).dp),
        )

        // Little sparkles around the card, like the reference.
        Text(
            text = "✦",
            color = Violet300,
            fontSize = 12.sp,
            modifier = Modifier.align(Alignment.TopStart).offset(x = (-6).dp, y = 44.dp),
        )
        Text(
            text = "✦",
            color = Violet300.copy(alpha = 0.7f),
            fontSize = 9.sp,
            modifier = Modifier.align(Alignment.BottomEnd).offset(x = 2.dp, y = 6.dp),
        )
    }
}

@Composable
private fun PlanStepRow(
    number: Int,
    step: PlanStep,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(PureWhite)
            .border(1.dp, InkDark.copy(alpha = 0.08f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(step.accent),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "$number",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                color = PureWhite,
            )
        }
        Box(
            modifier = Modifier
                .padding(start = 10.dp)
                .size(40.dp)
                .clip(CircleShape)
                .background(step.accent.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            val icon = when (number) {
                1 -> Icons.Outlined.TrackChanges
                2 -> Icons.AutoMirrored.Outlined.MenuBook
                else -> Icons.Outlined.Extension
            }
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = step.accent,
                modifier = Modifier.size(20.dp),
            )
        }
        Column(modifier = Modifier.weight(1f).padding(start = 10.dp, end = 6.dp)) {
            Text(
                text = step.title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                color = step.accent,
            )
            Text(
                text = step.detail,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp, lineHeight = 13.sp),
                color = InkSoft,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
        Icon(
            imageVector = Icons.Filled.ChevronRight,
            contentDescription = null,
            tint = step.accent,
            modifier = Modifier.size(20.dp),
        )
    }
}

/** Scalloped violet seal with a star and "Your Learning Path". */
@Composable
private fun LearningPathBadge(modifier: Modifier = Modifier) {
    Box(modifier = modifier.size(78.dp).rotate(8f), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val c = center
            val radius = size.minDimension * 0.40f
            // Scalloped edge: a ring of petals behind the main disc.
            repeat(12) { i ->
                val angle = i * (2 * Math.PI / 12)
                drawCircle(
                    color = Violet500,
                    radius = radius * 0.30f,
                    center = Offset(
                        c.x + (radius * cos(angle)).toFloat(),
                        c.y + (radius * sin(angle)).toFloat(),
                    ),
                )
            }
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Violet400, Violet600),
                    center = Offset(c.x - radius * 0.3f, c.y - radius * 0.3f),
                    radius = radius * 1.6f,
                ),
                radius = radius * 1.05f,
                center = c,
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = null,
                tint = Amber300,
                modifier = Modifier.size(15.dp),
            )
            Text(
                text = "Your\nLearning\nPath",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 7.5.sp, lineHeight = 8.5.sp, fontWeight = FontWeight.SemiBold),
                color = PureWhite,
                textAlign = TextAlign.Center,
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Hero backdrop for the intro state.
// ---------------------------------------------------------------------------

/** Centre hero: mentor over a large glowing ring, stars, floating glyphs, ripple base. */
@Composable
private fun JeeneHero(modifier: Modifier = Modifier) {
    val stars = remember {
        val random = Random(11)
        List(26) {
            Offset(random.nextFloat(), random.nextFloat()) to (random.nextFloat() * 1.6f + 0.6f)
        }
    }

    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val ringCenter = Offset(size.width / 2f, size.height * 0.42f)
            val ringRadius = size.width * 0.295f

            // Halo + main ring behind the mentor.
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Violet500.copy(alpha = 0.30f), Color.Transparent),
                    center = ringCenter,
                    radius = ringRadius * 1.5f,
                ),
                center = ringCenter,
                radius = ringRadius * 1.5f,
            )
            drawCircle(
                color = Violet400.copy(alpha = 0.65f),
                center = ringCenter,
                radius = ringRadius,
                style = Stroke(width = 5f),
            )
            drawCircle(
                color = Violet300.copy(alpha = 0.5f),
                center = ringCenter,
                radius = ringRadius * 1.14f,
                style = Stroke(width = 2.5f),
            )

            // Starfield.
            stars.forEach { (fraction, radius) ->
                drawCircle(
                    color = PureWhite.copy(alpha = 0.55f),
                    radius = radius,
                    center = Offset(fraction.x * size.width, fraction.y * size.height),
                )
            }

            // Sparkle diamonds.
            listOf(
                Offset(0.20f, 0.20f) to 9f,
                Offset(0.86f, 0.38f) to 7f,
                Offset(0.12f, 0.62f) to 5f,
            ).forEach { (fraction, s) ->
                val c = Offset(fraction.x * size.width, fraction.y * size.height)
                val path = Path().apply {
                    moveTo(c.x, c.y - s)
                    quadraticBezierTo(c.x + s * 0.2f, c.y - s * 0.2f, c.x + s, c.y)
                    quadraticBezierTo(c.x + s * 0.2f, c.y + s * 0.2f, c.x, c.y + s)
                    quadraticBezierTo(c.x - s * 0.2f, c.y + s * 0.2f, c.x - s, c.y)
                    quadraticBezierTo(c.x - s * 0.2f, c.y - s * 0.2f, c.x, c.y - s)
                    close()
                }
                drawPath(path, color = Violet200.copy(alpha = 0.85f))
            }

            // Ripple platform beneath the mentor.
            val rippleCenter = Offset(size.width / 2f, size.height * 0.88f)
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF1B0F3D).copy(alpha = 0.9f), Color.Transparent),
                    center = rippleCenter,
                    radius = size.width * 0.30f,
                ),
                topLeft = Offset(rippleCenter.x - size.width * 0.30f, rippleCenter.y - size.height * 0.055f),
                size = Size(size.width * 0.60f, size.height * 0.11f),
            )
            listOf(0.26f to 0.55f, 0.34f to 0.30f).forEach { (rxFraction, alpha) ->
                val rx = size.width * rxFraction
                val ry = size.height * 0.035f * (rxFraction / 0.26f)
                drawOval(
                    color = Violet400.copy(alpha = alpha),
                    topLeft = Offset(rippleCenter.x - rx, rippleCenter.y - ry),
                    size = Size(rx * 2, ry * 2),
                    style = Stroke(width = 2.5f),
                )
            }
        }

        // Floating glyphs.
        AtomGlyph(
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = 34.dp, y = 130.dp)
                .size(44.dp),
            color = Violet300.copy(alpha = 0.75f),
            strokeWidth = 2.5f,
        )
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = (-40).dp, y = 96.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Violet500.copy(alpha = 0.22f))
                .border(1.dp, Violet300.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                .padding(horizontal = 11.dp, vertical = 11.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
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

        // The mentor, rising out of the ripple.
        Image(
            painter = painterResource(id = R.drawable.avatar_mentor),
            contentDescription = "Jeene",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 34.dp)
                .width(238.dp),
        )
    }
}
