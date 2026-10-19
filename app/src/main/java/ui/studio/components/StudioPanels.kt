package com.example.surroundsound.ui.studio.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.example.surroundsound.ui.theme.LocalStudioTokens
import com.example.surroundsound.ui.theme.Motif
import com.example.surroundsound.ui.theme.wash

/** Silkscreen is far wider than the sans stack, so Pixel Hearth steps its type down. */
@Composable
fun studioSize(normal: TextUnit, pixel: TextUnit): TextUnit =
    if (LocalStudioTokens.current.motif == Motif.PIXEL) pixel else normal

@Composable
fun PanelLabel(text: String, modifier: Modifier = Modifier) {
    val t = LocalStudioTokens.current
    Text(
        text = text.uppercase(),
        modifier = modifier,
        color = t.labelColor,
        fontSize = if (t.motif == Motif.PIXEL) 10.sp else 10.5.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = if (t.motif == Motif.PIXEL) 0.10.em else 0.14.em,
        maxLines = 1
    )
}

@Composable
fun NoteLine(
    text: String,
    modifier: Modifier = Modifier,
    color: Color? = null,
    size: TextUnit = 12.5.sp
) {
    val t = LocalStudioTokens.current
    Text(
        text = text,
        modifier = modifier,
        color = color ?: t.faint,
        fontSize = size,
        fontFamily = t.fontRead,
        lineHeight = (size.value * 1.45f).sp
    )
}

@Composable
fun StudioText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color? = null,
    size: TextUnit = 13.sp,
    weight: FontWeight = FontWeight.SemiBold,
    family: FontFamily? = null,
    letterSpacing: TextUnit = 0.sp,
    maxLines: Int = 1,
    overflow: TextOverflow = TextOverflow.Ellipsis
) {
    val t = LocalStudioTokens.current
    Text(
        text = text,
        modifier = modifier,
        color = color ?: t.ink,
        fontSize = size,
        fontWeight = weight,
        fontFamily = family ?: t.fontUi,
        letterSpacing = letterSpacing,
        maxLines = maxLines,
        overflow = overflow
    )
}

/** A numeral read-out: monospace (or Silkscreen at regular weight on Pixel Hearth). */
@Composable
fun StudioNumber(
    text: String,
    modifier: Modifier = Modifier,
    color: Color? = null,
    size: TextUnit = 13.sp,
    weight: FontWeight? = null,
    letterSpacing: TextUnit = 0.sp
) {
    val t = LocalStudioTokens.current
    Text(
        text = text,
        modifier = modifier,
        color = color ?: t.ink,
        fontSize = size,
        fontWeight = weight ?: t.numWeight,
        fontFamily = t.fontNum,
        letterSpacing = letterSpacing,
        maxLines = 1
    )
}

@Composable
fun StudioPanel(
    modifier: Modifier = Modifier,
    padding: PaddingValues = PaddingValues(14.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val t = LocalStudioTokens.current
    val shape = RoundedCornerShape(t.rPanel)
    Box(modifier.fillMaxWidth()) {
        if (t.hardShadow) {
            Box(
                Modifier
                    .matchParentSize()
                    .offset(4.dp, 4.dp)
                    .clip(shape)
                    .background(t.ink.wash(0.18f))
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (t.hardShadow) Modifier
                    else Modifier.shadow(
                        elevation = if (t.dark) 14.dp else 8.dp,
                        shape = shape,
                        clip = false
                    )
                )
                .clip(shape)
                .background(t.panel)
                .then(
                    if (t.motif == Motif.BOTANICAL) {
                        Modifier.background(
                            Brush.verticalGradient(
                                0f to Color.White.wash(0.04f),
                                0.45f to Color.Transparent
                            )
                        )
                    } else Modifier
                )
                .border(t.bw, t.panelBorder, shape)
                .padding(padding),
            content = content
        )
        if (t.innerFrame > 0.dp) {
            Canvas(Modifier.matchParentSize()) {
                val inset = t.innerFrame.toPx()
                val stroke = if (t.motif == Motif.PIXEL) 2f else 1f
                drawRoundRect(
                    color = if (t.motif == Motif.PIXEL) t.panel2 else t.line2.wash(0.55f),
                    topLeft = Offset(inset, inset),
                    size = Size(size.width - inset * 2, size.height - inset * 2),
                    cornerRadius = CornerRadius(t.rInner.toPx()),
                    style = Stroke(width = stroke)
                )
                if (t.motif == Motif.ANALOG) {
                    val dot = Offset(9.dp.toPx(), 9.dp.toPx())
                    val spots = listOf(
                        dot,
                        Offset(size.width - dot.x, dot.y),
                        Offset(dot.x, size.height - dot.y),
                        Offset(size.width - dot.x, size.height - dot.y)
                    )
                    spots.forEach {
                        drawCircle(t.line2.wash(0.7f), radius = 1.6.dp.toPx(), center = it)
                    }
                }
            }
        }
    }
}
