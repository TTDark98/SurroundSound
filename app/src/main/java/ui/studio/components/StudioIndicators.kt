package com.example.surroundsound.ui.studio.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.example.surroundsound.model.TrackId
import com.example.surroundsound.ui.theme.LocalStudioTokens
import com.example.surroundsound.ui.theme.Motif
import com.example.surroundsound.ui.theme.StudioTheme
import com.example.surroundsound.ui.theme.StudioTokens
import com.example.surroundsound.ui.theme.mix
import com.example.surroundsound.ui.theme.studioTokens
import com.example.surroundsound.ui.theme.wash
import kotlin.math.abs
import kotlin.math.sin

/** Per-theme track bullet: a leaf, a hard pixel, or a stamped square. */
@Composable
fun TrackDot(color: Color, modifier: Modifier = Modifier) {
    val t = LocalStudioTokens.current
    val dotSize = if (t.motif == Motif.PIXEL) 12.dp else 11.dp
    Canvas(modifier.size(dotSize)) {
        when (t.motif) {
            Motif.PIXEL -> {
                drawRect(color)
                drawRect(t.ink, style = Stroke(2f))
            }
            Motif.ANALOG -> drawRoundRect(
                color = color,
                topLeft = Offset(0f, 0f),
                size = size,
                cornerRadius = CornerRadius(2.dp.toPx())
            )
            Motif.BOTANICAL -> {
                val path = Path().apply {
                    moveTo(size.width * 0.5f, 0f)
                    quadraticTo(size.width, size.height * 0.5f, size.width * 0.5f, size.height)
                    quadraticTo(0f, size.height * 0.5f, size.width * 0.5f, 0f)
                    close()
                }
                drawPath(path, color)
            }
        }
    }
}

/** The six little levelled bars that sit beside a channel name. */
@Composable
fun LevelBars(
    color: Color,
    isLive: Boolean,
    modifier: Modifier = Modifier
) {
    val phase = if (isLive) rememberLoopPhase() else 0f
    val shape = listOf(0.34f, 0.62f, 0.44f, 0.82f, 0.52f, 0.68f)
    Canvas(modifier.height(15.dp)) {
        val barW = 3.dp.toPx()
        val gap = 2.dp.toPx()
        shape.forEachIndexed { index, base ->
            val wobble = if (isLive) {
                val p = (phase + index * 0.17f) % 1f
                0.45f + 0.55f * abs(sin(p * Math.PI).toFloat())
            } else base
            val h = size.height * (base * 0.55f + wobble * 0.45f).coerceIn(0.15f, 1f)
            drawRoundRect(
                color = color.wash(0.6f),
                topLeft = Offset(index * (barW + gap), size.height - h),
                size = Size(barW, h),
                cornerRadius = CornerRadius(1.dp.toPx())
            )
        }
    }
}

@Composable
internal fun rememberLoopPhase(): Float {
    val transition = rememberInfiniteTransition(label = "levels")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(760),
            repeatMode = RepeatMode.Restart
        ),
        label = "levelPhase"
    )
    return phase
}

/** The abstract per-voice mark a pad wears, drawn in its track colour. */
@Composable
fun PadMark(track: TrackId, color: Color, modifier: Modifier = Modifier) {
    val t = LocalStudioTokens.current
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val radius = h * 0.5f
        val stroke = if (t.motif == Motif.PIXEL) 8f else 6f
        when (track) {
            TrackId.KICK -> {
                drawCircle(color, radius = radius * 0.92f, center = Offset(w / 2f, h / 2f))
                drawCircle(t.panel, radius = radius * 0.34f, center = Offset(w / 2f, h / 2f))
            }
            TrackId.SNARE -> {
                val barW = w * 0.16f
                drawRoundRect(
                    color,
                    topLeft = Offset(w / 2f - barW - 3f, 0f),
                    size = Size(barW, h),
                    cornerRadius = CornerRadius(barW / 2f)
                )
                drawRoundRect(
                    color,
                    topLeft = Offset(w / 2f + 3f, 0f),
                    size = Size(barW, h),
                    cornerRadius = CornerRadius(barW / 2f)
                )
            }
            TrackId.HIHAT -> {
                repeat(5) { i ->
                    val x = w * 0.28f + i * (w * 0.11f)
                    drawLine(
                        color = color,
                        start = Offset(x, h * 0.12f),
                        end = Offset(x, h * 0.88f),
                        strokeWidth = stroke,
                        cap = StrokeCap.Round
                    )
                }
            }
            TrackId.PERC -> {
                val r = h * 0.16f
                drawCircle(color, r, Offset(w * 0.34f, h * 0.66f))
                drawCircle(color.wash(0.75f), r, Offset(w * 0.54f, h * 0.46f))
                drawCircle(color, r, Offset(w * 0.72f, h * 0.28f))
            }
            TrackId.MELODY -> {
                val barW = w * 0.11f
                listOf(0.34f, 0.5f, 0.68f, 0.86f).forEachIndexed { i, level ->
                    val barH = h * level
                    drawRoundRect(
                        color = color.wash(0.7f + i * 0.1f),
                        topLeft = Offset(w * 0.3f + i * (barW + 6f), h - barH),
                        size = Size(barW, barH),
                        cornerRadius = CornerRadius(2f)
                    )
                }
            }
            TrackId.BASS -> {
                drawRoundRect(
                    color,
                    topLeft = Offset(w * 0.16f, h * 0.32f),
                    size = Size(w * 0.68f, h * 0.28f),
                    cornerRadius = CornerRadius(4f)
                )
                drawRoundRect(
                    color.wash(0.45f),
                    topLeft = Offset(w * 0.26f, h * 0.64f),
                    size = Size(w * 0.48f, h * 0.16f),
                    cornerRadius = CornerRadius(3f)
                )
            }
        }
    }
}

/** A miniature of the studio, in its own theme — the theme picker's card art. */
@Composable
fun ThemeMiniPreview(theme: StudioTheme, modifier: Modifier = Modifier) {
    val t = remember(theme) { studioTokens(theme) }
    val shape = RoundedCornerShape(t.rInner)
    Column(
        modifier = modifier
            .clip(shape)
            .background(t.surface)
            .border(1.dp, t.line, shape)
            .padding(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text("84", color = t.ink, fontSize = 13.sp, fontWeight = t.numWeight, fontFamily = t.fontNum)
                Spacer(Modifier.width(2.dp))
                Text("BPM", color = t.sub, fontSize = 5.sp, fontFamily = t.fontUi, letterSpacing = 0.08.em)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                Box(
                    Modifier.size(9.dp).clip(RoundedCornerShape(t.rInner)).background(t.panel2)
                        .border(1.dp, t.line2, RoundedCornerShape(t.rInner))
                )
                Box(
                    Modifier.size(9.dp).clip(RoundedCornerShape(t.rInner)).background(t.accentFill)
                )
            }
        }
        Spacer(Modifier.height(5.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(t.rInner))
                .background(t.panel)
                .padding(4.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            val rows = listOf(
                listOf(0, 4, 8, 12),
                listOf(2, 6, 10, 14),
                listOf(0, 2, 4, 6, 8, 10, 12, 14)
            )
            rows.forEachIndexed { rowIndex, on ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    repeat(16) { step ->
                        val lit = on.contains(step)
                        Box(
                            Modifier
                                .weight(1f)
                                .height(7.dp)
                                .clip(RoundedCornerShape(if (t.motif == Motif.PIXEL) 0.dp else 2.dp))
                                .background(
                                    if (lit) t.tracks[rowIndex] else mix(t.panel, t.ink, 0.10f)
                                )
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(5.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Box(
                Modifier.weight(1f).height(11.dp).clip(RoundedCornerShape(t.rInner)).background(t.panel2)
                    .border(1.dp, t.line2, RoundedCornerShape(t.rInner))
            )
            Box(
                Modifier.weight(1f).height(11.dp).clip(RoundedCornerShape(t.rInner)).background(t.tracks[1])
            )
        }
    }
}

/** Draws a soft ring around the current step's column, plus the sweeping head. */
fun DrawScope.drawPlayhead(
    tokens: StudioTokens,
    columnLeft: Float,
    columnWidth: Float,
    headX: Float,
    topPadding: Float
) {
    drawRect(
        color = tokens.accent.wash(0.10f),
        topLeft = Offset(columnLeft, topPadding),
        size = Size(columnWidth, size.height - topPadding)
    )
    val lineWidth = 2.dp.toPx()
    drawRect(
        color = tokens.accent,
        topLeft = Offset(headX - lineWidth / 2f, topPadding),
        size = Size(lineWidth, size.height - topPadding)
    )
    val tri = 5.dp.toPx()
    val path = Path().apply {
        moveTo(headX, topPadding + tri)
        lineTo(headX - tri, topPadding - tri * 0.6f)
        lineTo(headX + tri, topPadding - tri * 0.6f)
        close()
    }
    drawPath(path, tokens.accent)
}
