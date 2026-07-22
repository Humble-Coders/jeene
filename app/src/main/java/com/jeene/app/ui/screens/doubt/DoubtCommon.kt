package com.jeene.app.ui.screens.doubt

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.jeene.app.ui.components.AtomGlyph
import com.jeene.app.ui.theme.BorderSubtle
import com.jeene.app.ui.theme.PureWhite
import com.jeene.app.ui.theme.SurfaceChip
import com.jeene.app.ui.theme.TextPrimary

/** One in-progress doubt topic; drives both the list card and the detail screen. */
internal data class OngoingDoubt(
    val title: String,
    val subject: String,
    val detail: String,
    val steps: Int,
    val percent: Int,
    val accentLight: Color,
    val accentDark: Color,
    val glyph: DoubtGlyph,
) {
    val progress: Float get() = percent / 100f
}

/** Which subject glyph the card's icon circle shows. */
internal enum class DoubtGlyph { Atom, Flask, Leaf }

internal val ongoingDoubts = listOf(
    OngoingDoubt(
        title = "Kinematics",
        subject = "Physics",
        detail = "Motion in a Straight Line",
        steps = 3,
        percent = 33,
        accentLight = Color(0xFF8B5CF6),
        accentDark = Color(0xFF6D28D9),
        glyph = DoubtGlyph.Atom,
    ),
    OngoingDoubt(
        title = "Chemical Bonding",
        subject = "Chemistry",
        detail = "Class 11",
        steps = 4,
        percent = 50,
        accentLight = Color(0xFFEC4899),
        accentDark = Color(0xFFBE185D),
        glyph = DoubtGlyph.Flask,
    ),
    OngoingDoubt(
        title = "Cell: The Unit of Life",
        subject = "Biology",
        detail = "Cell Structure",
        steps = 2,
        percent = 20,
        accentLight = Color(0xFF34D399),
        accentDark = Color(0xFF0F9B7A),
        glyph = DoubtGlyph.Leaf,
    ),
)

@Composable
internal fun DoubtGlyphIcon(glyph: DoubtGlyph, tint: Color, size: Dp) {
    when (glyph) {
        DoubtGlyph.Atom -> AtomGlyph(modifier = Modifier.size(size), color = tint, strokeWidth = 2.5f)
        DoubtGlyph.Flask -> Icon(Icons.Outlined.Science, contentDescription = null, tint = tint, modifier = Modifier.size(size))
        DoubtGlyph.Leaf -> Icon(Icons.Outlined.Eco, contentDescription = null, tint = tint, modifier = Modifier.size(size))
    }
}

/** Icon tint that reads as a lighter shade of the card accent, like the mock. */
internal fun glyphTint(accentLight: Color): Color = lerp(accentLight, PureWhite, 0.4f)

/**
 * The mock's segmented progress track: N pill segments with small gaps, filled
 * left-to-right in proportion to [progress].
 */
@Composable
internal fun SegmentedProgressBar(
    progress: Float,
    color: Color,
    modifier: Modifier = Modifier,
    height: Dp = 6.dp,
    segments: Int = 5,
    trackColor: Color = PureWhite.copy(alpha = 0.10f),
) {
    Row(modifier = modifier.height(height), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        repeat(segments) { index ->
            val fill = ((progress * segments) - index).coerceIn(0f, 1f)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(trackColor),
            ) {
                if (fill > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fill)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(color),
                    )
                }
            }
        }
    }
}

/** 44dp rounded-square icon button used on the full-screen doubt pages. */
@Composable
internal fun SquareIconButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(44.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(SurfaceChip)
            .border(1.dp, BorderSubtle, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = TextPrimary,
            modifier = Modifier.size(22.dp),
        )
    }
}
