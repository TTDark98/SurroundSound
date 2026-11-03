package com.example.surroundsound.ui.studio.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.surroundsound.ui.theme.LocalStudioTokens
import com.example.surroundsound.ui.theme.Motif
import com.example.surroundsound.ui.theme.wash

/** A themed horizontal control: 6dp track, 22dp dial (Pixel: square, Sunday: fader bar). */
@Composable
fun StudioSlider(
    fraction: Float,
    onFractionChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val t = LocalStudioTokens.current
    // The parent rebuilds this lambda on every value change, but the gesture coroutine
    // outlives it. Reading it through a state keeps a drag from writing stale values back
    // over the other parameters.
    val onChange = rememberUpdatedState(onFractionChange)
    var widthPx by remember { mutableFloatStateOf(1f) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(26.dp)
            .onSizeChanged { widthPx = it.width.toFloat().coerceAtLeast(1f) }
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    // Claim the gesture so the page scroll cannot steal the drag.
                    down.consume()
                    onChange.value((down.position.x / widthPx).coerceIn(0f, 1f))
                    drag(down.id) { pointer ->
                        onChange.value((pointer.position.x / widthPx).coerceIn(0f, 1f))
                        pointer.consume()
                    }
                }
            }
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val f = fraction.coerceIn(0f, 1f)
            val cy = size.height / 2f
            when (t.motif) {
                Motif.PIXEL -> {
                    val trackH = 14f
                    drawRect(
                        color = t.surface,
                        topLeft = Offset(0f, cy - trackH / 2f),
                        size = Size(size.width, trackH)
                    )
                    drawRect(
                        color = t.line,
                        topLeft = Offset(0f, cy - trackH / 2f),
                        size = Size(size.width, trackH),
                        style = Stroke(width = 3f)
                    )
                    drawRect(
                        color = t.accent,
                        topLeft = Offset(0f, cy - trackH / 2f),
                        size = Size(size.width * f, trackH)
                    )
                    val thumbW = 16f
                    val thumbH = 24f
                    val thumbX = (size.width * f - thumbW / 2f).coerceIn(0f, size.width - thumbW)
                    drawRect(
                        color = t.accent,
                        topLeft = Offset(thumbX, cy - thumbH / 2f),
                        size = Size(thumbW, thumbH)
                    )
                    drawRect(
                        color = t.accentD,
                        topLeft = Offset(thumbX, cy - thumbH / 2f),
                        size = Size(thumbW, thumbH),
                        style = Stroke(width = 3f)
                    )
                }
                Motif.ANALOG -> {
                    drawRect(
                        color = t.line2,
                        topLeft = Offset(0f, cy - 1.2f),
                        size = Size(size.width, 2.4f)
                    )
                    val thumbW = 13f
                    val thumbH = 26f
                    val thumbX = (size.width * f - thumbW / 2f).coerceIn(0f, size.width - thumbW)
                    drawRect(
                        color = t.accent,
                        topLeft = Offset(thumbX, cy - thumbH / 2f),
                        size = Size(thumbW, thumbH)
                    )
                    drawRect(
                        color = t.accentD,
                        topLeft = Offset(thumbX, cy - thumbH / 2f),
                        size = Size(thumbW, thumbH),
                        style = Stroke(width = 1.5f)
                    )
                }
                Motif.BOTANICAL -> {
                    val trackH = 6f
                    val r = trackH / 2f
                    drawRoundRect(
                        color = t.surface,
                        topLeft = Offset(0f, cy - trackH / 2f),
                        size = Size(size.width, trackH),
                        cornerRadius = CornerRadius(r)
                    )
                    drawRoundRect(
                        color = t.accentD,
                        topLeft = Offset(0f, cy - trackH / 2f),
                        size = Size(size.width, trackH),
                        cornerRadius = CornerRadius(r),
                        style = Stroke(width = t.bw.toPx())
                    )
                    if (f > 0f) {
                        drawRoundRect(
                            color = t.accent,
                            topLeft = Offset(0f, cy - trackH / 2f),
                            size = Size(size.width * f, trackH),
                            cornerRadius = CornerRadius(r)
                        )
                    }
                    val thumbRadius = 11f
                    val thumbX = (size.width * f).coerceIn(thumbRadius, size.width - thumbRadius)
                    drawCircle(t.accent, radius = thumbRadius, center = Offset(thumbX, cy))
                    drawCircle(t.accentD, radius = thumbRadius, center = Offset(thumbX, cy), style = Stroke(2f))
                }
            }
        }
    }
}

/** Sunday Analog's rotary dial. Drag up/down like the hardware. */
@Composable
fun StudioKnob(
    fraction: Float,
    onFractionChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val t = LocalStudioTokens.current
    val current = rememberUpdatedState(fraction)
    val onChange = rememberUpdatedState(onFractionChange)
    var dragging by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .size(54.dp)
            // Vertical drags on a dial used to fight the page scroll, and the callback
            // captured at first composition wrote stale fx values back on every move.
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    down.consume()
                    dragging = true
                    var dragValue = current.value
                    drag(down.id) { pointer ->
                        // Apply each movement to the latest drag value. Anchoring the whole
                        // gesture to its starting value makes the dial feel stuck after it
                        // reaches either end and the user reverses direction.
                        val movement = pointer.positionChange()
                        // Right and upward movement turn the indicator clockwise/increase it.
                        // Normalize the diagonal so a diagonal drag is not twice as fast.
                        val clockwiseDelta = (movement.x - movement.y) * 0.7071f / 180f
                        dragValue = (dragValue + clockwiseDelta).coerceIn(0f, 1f)
                        pointer.consume()
                        onChange.value(dragValue)
                    }
                    dragging = false
                }
            }
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val radius = size.minDimension / 2f
            val center = Offset(size.width / 2f, size.height / 2f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(t.panel, t.surface),
                    center = Offset(size.width * 0.34f, size.height * 0.28f),
                    radius = radius * 1.3f
                ),
                radius = radius,
                center = center
            )
            drawCircle(
                color = if (dragging) t.accent else t.line2,
                radius = radius,
                center = center,
                style = Stroke(if (dragging) 2.dp.toPx() else t.bw.toPx())
            )
            // engraved tick ring
            val ticks = 28
            for (i in 0 until ticks) {
                val angle = -130f + 260f * (i / (ticks - 1f))
                rotate(angle, center) {
                    drawLine(
                        color = t.line2.wash(0.75f),
                        start = Offset(center.x, center.y - radius - 5.dp.toPx()),
                        end = Offset(center.x, center.y - radius - 2.dp.toPx()),
                        strokeWidth = 1.5f
                    )
                }
            }
            rotate(-130f + 260f * fraction.coerceIn(0f, 1f), center) {
                drawLine(
                    color = t.ink,
                    start = Offset(center.x, center.y - radius * 0.28f),
                    end = Offset(center.x, center.y - radius * 0.72f),
                    strokeWidth = 2.5f,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

/** Name (and optional dotted leader) · control · value — one FX parameter row. */
@Composable
fun ParamRow(
    name: String,
    valueText: String,
    fraction: Float,
    onFractionChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val t = LocalStudioTokens.current
    if (t.knobFx) {
        Row(
            modifier = modifier.fillMaxWidth().padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StudioText(name, size = 12.5.sp)
                Spacer(Modifier.width(12.dp))
                DottedLeader(Modifier.weight(1f))
            }
            Spacer(Modifier.width(18.dp))
            StudioKnob(fraction, onFractionChange)
            Spacer(Modifier.width(18.dp))
            StudioNumber(
                valueText,
                modifier = Modifier.width(66.dp),
                color = t.sub,
                size = 12.5.sp
            )
        }
    } else {
        Column(modifier.fillMaxWidth().padding(vertical = 6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StudioText(name, size = studioSize(12.5.sp, 11.sp))
                StudioNumber(valueText, color = t.accentText, size = studioSize(12.5.sp, 11.sp))
            }
            Spacer(Modifier.height(4.dp))
            StudioSlider(fraction = fraction, onFractionChange = onFractionChange)
        }
    }
}

@Composable
private fun DottedLeader(modifier: Modifier = Modifier) {
    val t = LocalStudioTokens.current
    Canvas(modifier.height(1.dp)) {
        var x = 0f
        while (x < size.width) {
            drawLine(
                color = t.line2,
                start = Offset(x, 0f),
                end = Offset((x + 2.dp.toPx()).coerceAtMost(size.width), 0f),
                strokeWidth = 1f
            )
            x += 6.dp.toPx()
        }
    }
}
