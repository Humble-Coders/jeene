package com.jeene.app.ui.screens.home.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.PlayArrow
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.jeene.app.ui.components.AtomGlyph
import com.jeene.app.ui.theme.PureWhite
import com.jeene.app.ui.theme.Violet200
import com.jeene.app.ui.theme.Violet300
import com.jeene.app.ui.theme.Violet500
import com.jeene.app.ui.theme.JeeneGradients
import kotlin.math.abs
import kotlin.math.asin
import kotlin.math.sqrt

private val CardShape = RoundedCornerShape(22.dp)
private const val CENTER_ITEM_INDEX = 2

private data class LearningItem(
    val id: String,
    val subject: String,
    val title: String,
    val percent: Int,
    val topicsDone: Int,
    val topicsTotal: Int,
    val gradient: Brush,
    val accent: Color,
    val icon: @Composable (Color) -> Unit,
) {
    val progress: Float get() = percent / 100f
}

private val learningItems: List<LearningItem> = listOf(
    LearningItem("0", "Chemistry", "Atomic Structure", 75, 9, 12, JeeneGradients.chemistryCard, Color(0xFF6E8BFF)) { tint ->
        MoleculeGlyph(modifier = Modifier.size(30.dp), color = tint)
    },
    LearningItem("1", "Chemistry", "Chemical Bonding", 50, 8, 15, JeeneGradients.chemistryCard, Color(0xFF6E8BFF)) { tint ->
        MoleculeGlyph(modifier = Modifier.size(30.dp), color = tint)
    },
    LearningItem("2", "Physics", "Laws of Motion", 65, 12, 18, JeeneGradients.physicsCard, Violet300) { tint ->
        AtomGlyph(modifier = Modifier.size(34.dp), color = tint, strokeWidth = 3f)
    },
    LearningItem("3", "Biology", "Cell: The Unit of Life", 40, 6, 15, JeeneGradients.biologyCard, Color(0xFF4FD1C5)) { tint ->
        Icon(Icons.Filled.Eco, contentDescription = null, tint = tint, modifier = Modifier.size(30.dp))
    },
    LearningItem("4", "Physics", "Work, Energy & Power", 20, 3, 15, JeeneGradients.physicsCard, Violet300) { tint ->
        AtomGlyph(modifier = Modifier.size(34.dp), color = tint, strokeWidth = 3f)
    },
)

/**
 * Snap-scrolling carousel: off-centre cards shrink, tilt, and sink along a circular arc,
 * the centred card lifts and shows a play button, and a violet "orbit" glow sits under
 * the row. Side padding is computed so every card — including the first and last — can
 * snap to the exact centre; the list starts centred on the reference's Physics card.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ContinueLearningCarousel(modifier: Modifier = Modifier) {
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = CENTER_ITEM_INDEX)
    val flingBehavior = rememberSnapFlingBehavior(lazyListState = listState)

    val centerIndex by remember {
        derivedStateOf {
            val info = listState.layoutInfo
            if (info.visibleItemsInfo.isEmpty()) CENTER_ITEM_INDEX
            else {
                val viewportCenter = (info.viewportStartOffset + info.viewportEndOffset) / 2f
                info.visibleItemsInfo.minByOrNull { abs((it.offset + it.size / 2f) - viewportCenter) }?.index
                    ?: CENTER_ITEM_INDEX
            }
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        SectionHeader(title = "Continue Learning", modifier = Modifier.padding(horizontal = 20.dp))

        BoxWithConstraints(
            modifier = Modifier
                .padding(top = 14.dp)
                .fillMaxWidth()
                .height(214.dp),
        ) {
            val sidePadding = ((maxWidth - 214.dp) / 2).coerceAtLeast(0.dp)

            // Orbit arc sits underneath; only the bottom curve is drawn so no line ever
            // shows behind the opaque cards.
            OrbitArc(modifier = Modifier.matchParentSize())

            LazyRow(
                state = listState,
                flingBehavior = flingBehavior,
                contentPadding = PaddingValues(horizontal = sidePadding),
                verticalAlignment = Alignment.Top,
                modifier = Modifier.fillMaxWidth(),
            ) {
                itemsIndexed(learningItems, key = { _, item -> item.id }) { index, item ->
                    Box(
                        modifier = Modifier
                            .width(214.dp)
                            .height(196.dp)
                            .padding(horizontal = 7.dp)
                            .graphicsLayer {
                                val normalized = normalizedCenterOffset(listState, index)
                                // Off-centre cards stay upright (as in the reference) but
                                // sink slightly along the orbit and shrink. Dimming is a
                                // scrim on the card itself so it stays opaque and the
                                // orbit line never shows through.
                                translationY = 22.dp.toPx() * (1f - sqrt(1f - normalized * normalized))
                                val scale = 1f - 0.12f * abs(normalized)
                                scaleX = scale
                                scaleY = scale
                            },
                    ) {
                        LearningCard(
                            item = item,
                            modifier = Modifier
                                .graphicsLayer {
                                    // Violet-tinted lift that fades in as the card reaches centre.
                                    val lift = 1f - abs(normalizedCenterOffset(listState, index))
                                    shadowElevation = 18.dp.toPx() * lift
                                    shape = CardShape
                                    clip = false
                                    ambientShadowColor = Violet500
                                    spotShadowColor = Violet500
                                }
                                .drawWithContent {
                                    drawContent()
                                    val dim = 0.42f * abs(normalizedCenterOffset(listState, index))
                                    if (dim > 0f) {
                                        drawRoundRect(
                                            color = Color(0xFF0B0616).copy(alpha = dim),
                                            cornerRadius = CornerRadius(22.dp.toPx()),
                                        )
                                    }
                                },
                        )

                        // Play button straddles the centre card's bottom-right edge, resting
                        // on the orbit line, exactly like the reference.
                        PlayBadge(
                            visible = index == centerIndex,
                            accent = item.accent,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = (-22).dp, y = 144.dp),
                        )
                    }
                }
            }
        }

        // Pulled up (and raised above the arc in z-order) so the dots sit right in the
        // ring's dip, overlapping the gap carved out of OrbitArc beneath them.
        PagerDotsRow(
            count = learningItems.size,
            selected = centerIndex,
            modifier = Modifier
                .zIndex(2f)
                .offset(y = (-18).dp)
                .padding(top = 16.dp),
        )
    }
}

@Composable
private fun PlayBadge(visible: Boolean, accent: Color, modifier: Modifier = Modifier) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + scaleIn(initialScale = 0.6f),
        exit = fadeOut() + scaleOut(targetScale = 0.6f),
        modifier = modifier,
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(PureWhite),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.PlayArrow,
                contentDescription = "Resume",
                tint = accent,
                modifier = Modifier.size(28.dp),
            )
        }
    }
}

/** Signed distance of an item's centre from the viewport centre, normalised to -1..1. */
private fun normalizedCenterOffset(listState: LazyListState, index: Int): Float {
    val info = listState.layoutInfo
    val item = info.visibleItemsInfo.firstOrNull { it.index == index } ?: return 1f
    val viewportCenter = (info.viewportStartOffset + info.viewportEndOffset) / 2f
    val itemCenter = item.offset + item.size / 2f
    val maxDistance = ((info.viewportEndOffset - info.viewportStartOffset) / 2f).coerceAtLeast(1f)
    return ((itemCenter - viewportCenter) / maxDistance).coerceIn(-1f, 1f)
}

@Composable
private fun LearningCard(item: LearningItem, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(168.dp)
            .clip(CardShape)
            .background(item.gradient)
            .border(1.dp, PureWhite.copy(alpha = 0.10f), CardShape)
            .padding(16.dp),
    ) {
        // Faint subject glyph beside the title, right edge.
        Box(modifier = Modifier.align(Alignment.CenterEnd).padding(top = 8.dp)) {
            item.icon(PureWhite.copy(alpha = 0.45f))
        }

        Column(modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = item.subject,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = PureWhite,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(PureWhite.copy(alpha = 0.18f))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "${item.percent}%",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = PureWhite,
                )
            }
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = PureWhite,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .padding(top = 12.dp)
                    .fillMaxWidth(0.68f),
            )
        }

        Column(modifier = Modifier.align(Alignment.BottomStart).fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(CircleShape)
                    .background(PureWhite.copy(alpha = 0.22f)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(item.progress)
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(PureWhite),
                )
            }
            Text(
                text = "${item.topicsDone} / ${item.topicsTotal} Topics",
                style = MaterialTheme.typography.bodySmall,
                color = PureWhite.copy(alpha = 0.70f),
                modifier = Modifier.padding(top = 6.dp),
            )
        }
    }
}

/**
 * Line-art molecule for Chemistry cards: a central stroked atom bonded to three
 * satellites, matching AtomGlyph's faint stroke look.
 */
@Composable
private fun MoleculeGlyph(
    modifier: Modifier = Modifier,
    color: Color,
    strokeWidth: Float = 2.5f,
) {
    Canvas(modifier = modifier) {
        val center = Offset(size.width * 0.42f, size.height * 0.55f)
        val centerRadius = size.minDimension * 0.17f
        val nodeRadius = size.minDimension * 0.11f
        val nodes = listOf(
            Offset(size.width * 0.82f, size.height * 0.22f),
            Offset(size.width * 0.86f, size.height * 0.80f),
            Offset(size.width * 0.14f, size.height * 0.16f),
        )
        nodes.forEach { node ->
            val dx = node.x - center.x
            val dy = node.y - center.y
            val length = sqrt(dx * dx + dy * dy).coerceAtLeast(1f)
            val dir = Offset(dx / length, dy / length)
            drawLine(
                color = color,
                start = center + Offset(dir.x * centerRadius, dir.y * centerRadius),
                end = node - Offset(dir.x * nodeRadius, dir.y * nodeRadius),
                strokeWidth = strokeWidth,
            )
        }
        drawCircle(color = color, radius = centerRadius, center = center, style = Stroke(strokeWidth))
        nodes.forEach { node ->
            drawCircle(color = color, radius = nodeRadius, center = node, style = Stroke(strokeWidth))
        }
    }
}

/**
 * The bottom sweep of a ring far larger than the viewport: its centre sits above the
 * canvas, so the visible arc enters high at both screen edges, passes behind the side
 * cards, and dips to its lowest point just above the page dots — cradling them like
 * the reference. A soft violet glow pools under the centre card.
 */
@Composable
private fun OrbitArc(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        // A bigger underlying ring reads as flatter — less curvature across the same
        // visible span. Anchor its lowest point where it always was so the dots/glow
        // beneath it don't need to move.
        val rx = size.width * 0.70f
        val ry = size.height * 1.55f
        val dipY = size.height * 1.05f
        val center = Offset(size.width / 2f, dipY - ry)
        val topLeft = Offset(center.x - rx, center.y - ry)
        val ovalSize = Size(rx * 2, ry * 2)

        // Soft glow pooled under the centre card, above the arc's lowest point.
        val glowCenter = Offset(size.width / 2f, size.height * 0.86f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Violet500.copy(alpha = 0.22f), Color.Transparent),
                center = glowCenter,
                radius = size.width * 0.38f,
            ),
            center = glowCenter,
            radius = size.width * 0.38f,
        )

        // The page dots overlap the ring at its lowest point (90 deg); carve out a gap
        // there, sized in real px so it always matches the dots' footprint, instead of
        // drawing one continuous arc through them.
        val startAngle = 25f
        val endAngle = 155f
        val gapHalfWidthPx = 66.dp.toPx()
        val gapHalfAngle = Math.toDegrees(
            asin((gapHalfWidthPx / rx).coerceIn(-1f, 1f).toDouble()),
        ).toFloat()
        val leftEnd = (90f - gapHalfAngle).coerceAtLeast(startAngle)
        val rightStart = (90f + gapHalfAngle).coerceAtMost(endAngle)

        val stroke = Stroke(width = 1.5.dp.toPx())
        drawArc(
            color = Violet500.copy(alpha = 0.6f),
            startAngle = startAngle,
            sweepAngle = leftEnd - startAngle,
            useCenter = false,
            topLeft = topLeft,
            size = ovalSize,
            style = stroke,
        )
        drawArc(
            color = Violet500.copy(alpha = 0.6f),
            startAngle = rightStart,
            sweepAngle = endAngle - rightStart,
            useCenter = false,
            topLeft = topLeft,
            size = ovalSize,
            style = stroke,
        )
    }
}

@Composable
private fun PagerDotsRow(count: Int, selected: Int, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(count) { index ->
            val isSelected = index == selected
            // Reference indicator: a large bright white dot at the centre with a soft
            // lavender halo, small dim grey dots either side.
            val dotSize by animateDpAsState(if (isSelected) 10.dp else 6.dp, label = "dotSize")
            val dotColor by animateColorAsState(
                if (isSelected) PureWhite else Color.White.copy(alpha = 0.25f),
                label = "dotColor",
            )
            val glowAlpha by animateFloatAsState(if (isSelected) 0.5f else 0f, label = "dotGlow")
            Box(
                modifier = Modifier.padding(horizontal = 4.dp).size(14.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(dotSize)
                        .drawBehind {
                            if (glowAlpha > 0f) {
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(Violet200.copy(alpha = glowAlpha), Color.Transparent),
                                        radius = size.minDimension,
                                    ),
                                    radius = size.minDimension,
                                )
                            }
                        }
                        .clip(CircleShape)
                        .background(dotColor),
                )
            }
        }
    }
}
