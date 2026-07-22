package com.jeene.app.ui.screens.home.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jeene.app.ui.components.AtomGlyph
import com.jeene.app.ui.components.GradientBorder
import com.jeene.app.ui.screens.home.model.DailyInsight
import com.jeene.app.ui.theme.BorderSubtle
import com.jeene.app.ui.theme.BorderViolet
import com.jeene.app.ui.theme.SurfaceCard
import com.jeene.app.ui.theme.SurfaceChip
import com.jeene.app.ui.theme.TextPrimary
import com.jeene.app.ui.theme.TextSecondary
import com.jeene.app.ui.theme.Violet300
import com.jeene.app.ui.theme.Violet500

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun InsightOfTheDayCard(
    insights: List<DailyInsight>,
    modifier: Modifier = Modifier,
) {
    val pagerState = rememberPagerState(pageCount = { insights.size })

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(SurfaceCard),
    ) {
        // Soft violet shade in the top-left corner, matching the reference lighting.
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(Violet500.copy(alpha = 0.28f), Color.Transparent),
                        center = Offset.Zero,
                        radius = 620f,
                    ),
                ),
        )

        Column(modifier = Modifier.padding(18.dp)) {
            // Fixed page height so every card in the pager is the same size regardless of
            // whether it is a formula (with legend) or a shorter quote. Sized to hold the
            // tallest formula page (header + pill + expression + 4-row legend) at 1x font.
            HorizontalPager(
                state = pagerState,
                pageSpacing = 20.dp,
                modifier = Modifier.height(256.dp),
            ) { page ->
                when (val insight = insights[page]) {
                    is DailyInsight.Formula -> FormulaPage(insight)
                    is DailyInsight.Quote -> QuotePage(insight)
                }
            }

            PagerDots(
                count = insights.size,
                selected = pagerState.currentPage,
                modifier = Modifier.padding(top = 14.dp),
            )
        }

        GradientBorder(modifier = Modifier.matchParentSize(), cornerRadius = 24.dp)
    }
}

@Composable
private fun InsightHeader(kindLabel: String, date: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Violet500.copy(alpha = 0.22f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.Functions,
                contentDescription = null,
                tint = Violet300,
                modifier = Modifier.size(18.dp),
            )
        }
        Text(
            text = kindLabel,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = TextPrimary,
            modifier = Modifier.padding(start = 10.dp),
        )
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = date,
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary,
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(SurfaceChip)
                .border(1.dp, BorderSubtle, RoundedCornerShape(10.dp))
                .padding(horizontal = 12.dp, vertical = 7.dp),
        )
    }
}

@Composable
private fun SubjectPill(subject: String, modifier: Modifier = Modifier) {
    Text(
        text = subject,
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
        color = Violet300,
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(Violet500.copy(alpha = 0.16f))
            .border(1.dp, BorderViolet, RoundedCornerShape(50))
            .padding(horizontal = 16.dp, vertical = 7.dp),
    )
}

@Composable
private fun FormulaPage(insight: DailyInsight.Formula) {
    Column(modifier = Modifier.fillMaxWidth()) {
        InsightHeader(kindLabel = "Formula of the Day", date = insight.date)

        Box(modifier = Modifier.fillMaxWidth().padding(top = 10.dp), contentAlignment = Alignment.Center) {
            SubjectPill(subject = insight.subject)
        }

        Text(
            text = insight.expression,
            style = MaterialTheme.typography.headlineLarge.copy(
                fontFamily = FontFamily.Serif,
                fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.Medium,
                fontSize = 34.sp,
            ),
            color = TextPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
        )

        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(BorderSubtle))

        Box(modifier = Modifier.fillMaxWidth().padding(top = 12.dp)) {
            Row {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Where,",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                    insight.legend.forEach { (symbol, meaning) ->
                        Row(modifier = Modifier.padding(top = 4.dp)) {
                            Text(
                                text = "$symbol = ",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = FontFamily.Serif,
                                    fontStyle = FontStyle.Italic,
                                ),
                                color = Violet300,
                            )
                            Text(
                                text = meaning,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary.copy(alpha = 0.88f),
                            )
                        }
                    }
                }

                Box(modifier = Modifier.width(1.dp).height(84.dp).background(BorderSubtle))

                Column(modifier = Modifier.weight(1f).padding(start = 18.dp)) {
                    Text(
                        text = "Topic",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                    )
                    Text(
                        text = insight.topicTitle,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                    Text(
                        text = insight.topicSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary.copy(alpha = 0.9f),
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
            }

            AtomGlyph(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(bottom = 4.dp)
                    .size(52.dp),
                color = Violet300.copy(alpha = 0.4f),
                strokeWidth = 2.5f,
            )
        }
    }
}

@Composable
private fun QuotePage(insight: DailyInsight.Quote) {
    Column(modifier = Modifier.fillMaxWidth()) {
        InsightHeader(kindLabel = "Quote of the Day", date = insight.date)

        Box(modifier = Modifier.fillMaxWidth().padding(top = 18.dp), contentAlignment = Alignment.Center) {
            SubjectPill(subject = insight.subject)
        }

        Row(modifier = Modifier.padding(top = 18.dp)) {
            Icon(
                imageVector = Icons.Filled.FormatQuote,
                contentDescription = null,
                tint = Violet300.copy(alpha = 0.5f),
                modifier = Modifier.size(28.dp),
            )
            Text(
                text = insight.text,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontStyle = FontStyle.Italic,
                    fontWeight = FontWeight.Medium,
                ),
                color = TextPrimary,
                modifier = Modifier.padding(start = 8.dp),
            )
        }
        Text(
            text = "— ${insight.author}",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            modifier = Modifier.padding(top = 14.dp),
        )
        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun PagerDots(count: Int, selected: Int, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
    ) {
        repeat(count) { index ->
            val isSelected = index == selected
            val width by animateDpAsState(if (isSelected) 22.dp else 7.dp, label = "dotWidth")
            val dotColor by animateColorAsState(
                if (isSelected) Violet500 else Color.White.copy(alpha = 0.18f),
                label = "dotColor",
            )
            Box(
                modifier = Modifier
                    .height(7.dp)
                    .width(width)
                    .clip(CircleShape)
                    .background(dotColor),
            )
        }
    }
}
