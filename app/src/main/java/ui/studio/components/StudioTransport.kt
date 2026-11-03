package com.example.surroundsound.ui.studio.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.example.surroundsound.ui.theme.LocalStudioTokens
import com.example.surroundsound.ui.theme.Motif

@Composable
fun StudioTopBar(
    styleName: String,
    onStyleClick: () -> Unit,
    onThemeClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    // At a large system font the wordmark and the style pill cannot share one line, and
    // ellipsizing the brand is the wrong thing to lose. Give the pill its own row instead.
    val stacked = trailing == null && LocalDensity.current.fontScale > 1.15f

    if (stacked) {
        Column(modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BrandBlock(Modifier.weight(1f))
                Spacer(Modifier.width(8.dp))
                ThemeButton(onThemeClick)
            }
            Spacer(Modifier.height(8.dp))
            PresetPill(styleName = styleName, onClick = onStyleClick)
        }
        return
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BrandBlock(Modifier.weight(1f))
        if (trailing != null) {
            trailing()
        } else {
            Spacer(Modifier.width(10.dp))
            PresetPill(styleName = styleName, onClick = onStyleClick)
            Spacer(Modifier.width(8.dp))
            ThemeButton(onThemeClick)
        }
    }
}

@Composable
private fun BrandBlock(modifier: Modifier = Modifier) {
    val t = LocalStudioTokens.current
    Column(modifier) {
        Text(
            text = "SurroundSound",
            color = t.ink,
            fontSize = studioSize(18.sp, 13.sp),
            fontWeight = FontWeight.Bold,
            fontFamily = t.fontDisplay,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text = "cozy beat studio",
            color = t.sub,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = t.fontUi,
            letterSpacing = 0.18.em,
            maxLines = 1
        )
    }
}

@Composable
private fun ThemeButton(onClick: () -> Unit) {
    StudioIconButton(onClick = onClick) {
        Icon(Icons.Filled.Tune, contentDescription = "Theme", modifier = Modifier.size(20.dp))
    }
}

@Composable
fun PresetPill(styleName: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val t = LocalStudioTokens.current
    val shape = if (t.motif == Motif.PIXEL) RoundedCornerShape(t.rInner) else RoundedCornerShape(999.dp)
    Row(
        modifier = modifier
            .heightIn(min = 40.dp)
            .clip(shape)
            .background(t.panel)
            .border(t.bw, t.panelBorder, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(start = 14.dp, end = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "style",
            color = t.sub.copy(alpha = 0.65f),
            fontSize = studioSize(11.5.sp, 9.sp),
            fontFamily = t.fontUi,
            letterSpacing = 0.06.em,
            maxLines = 1
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = styleName,
            color = t.ink,
            fontSize = studioSize(11.5.sp, 9.sp),
            fontWeight = FontWeight.SemiBold,
            fontFamily = t.fontUi,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false)
        )
        Icon(
            Icons.Filled.KeyboardArrowDown,
            contentDescription = null,
            tint = t.sub,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
fun StudioTabs(
    labels: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val t = LocalStudioTokens.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(t.rPanel))
            .background(t.surface)
            .border(t.bw, t.line, RoundedCornerShape(t.rPanel))
            .padding(5.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        labels.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 44.dp)
                    .clip(RoundedCornerShape(t.rInner))
                    .background(if (selected) t.accentFill else Color.Transparent)
                    .clickable(role = Role.Tab) { onSelect(index) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    color = if (selected) t.onAccent else t.sub,
                    fontSize = studioSize(13.sp, 10.sp),
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = t.fontUi,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun TempoPanel(bpm: Int, onBpmChange: (Int) -> Unit, modifier: Modifier = Modifier) {
    val t = LocalStudioTokens.current
    StudioPanel(modifier = modifier) {
        BoxWithConstraints {
            // In the landscape split the tempo card is only half width, and at a larger font
            // scale the unit label and full-size steppers no longer fit. Step them down
            // instead of letting the row spill out of the panel.
            val tight = maxWidth < 210.dp
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    PanelLabel("Tempo")
                    Spacer(Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        StudioNumber(
                            "$bpm",
                            size = if (tight) t.tempoSize * 0.82f else t.tempoSize,
                            letterSpacing = (-0.02).em
                        )
                        if (!tight) {
                            Spacer(Modifier.width(7.dp))
                            StudioNumber(
                                "BPM",
                                color = t.sub,
                                size = studioSize(10.5.sp, 9.sp),
                                weight = FontWeight.SemiBold,
                                letterSpacing = 0.16.em
                            )
                        }
                    }
                }
                Spacer(Modifier.weight(1f))
                Row(horizontalArrangement = Arrangement.spacedBy(if (tight) 6.dp else 8.dp)) {
                    TempoStepper(
                        negative = true,
                        size = if (tight) 40.dp else 46.dp,
                        onClick = { onBpmChange((bpm - 1).coerceAtLeast(40)) }
                    )
                    TempoStepper(
                        negative = false,
                        size = if (tight) 40.dp else 46.dp,
                        onClick = { onBpmChange((bpm + 1).coerceAtMost(220)) }
                    )
                }
            }
        }
    }
}

@Composable
private fun TempoStepper(negative: Boolean, size: Dp = 46.dp, onClick: () -> Unit) {
    val t = LocalStudioTokens.current
    val shape = if (t.motif == Motif.PIXEL) RoundedCornerShape(t.rInner) else RoundedCornerShape(999.dp)
    Box(
        modifier = Modifier
            .size(size)
            .clip(shape)
            .background(if (t.motif == Motif.BOTANICAL) t.surface else t.panel2)
            .border(t.bw, t.line2, shape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = if (negative) Icons.Filled.Remove else Icons.Filled.Add,
            contentDescription = if (negative) "Slower" else "Faster",
            tint = t.ink,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
fun TransportPanel(
    isPlaying: Boolean,
    isRecording: Boolean,
    recordCaption: String,
    onPlayToggle: () -> Unit,
    onStop: () -> Unit,
    onRecordToggle: () -> Unit,
    onExport: () -> Unit,
    modifier: Modifier = Modifier,
    recordEnabled: Boolean = true
) {
    val t = LocalStudioTokens.current
    StudioPanel(modifier = modifier, padding = PaddingValues(horizontal = 14.dp, vertical = 16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                RoundTransportButton(
                    size = 62.dp,
                    background = t.accent,
                    borderColor = t.accentD,
                    contentColor = t.onAccent,
                    onClick = onPlayToggle
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        modifier = Modifier.size(30.dp)
                    )
                }
                Spacer(Modifier.height(10.dp))
                TransportCaption(if (isPlaying) "Pause" else "Play")
            }
            Spacer(Modifier.width(10.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                RoundTransportButton(
                    size = 46.dp,
                    background = t.surface,
                    borderColor = t.line2,
                    contentColor = t.ink,
                    onClick = onStop
                ) {
                    Icon(Icons.Filled.Stop, contentDescription = "Stop", modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.height(10.dp))
                TransportCaption("Stop")
            }
            Spacer(Modifier.width(10.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                RoundTransportButton(
                    size = 46.dp,
                    background = if (isRecording) t.rec else t.surface,
                    borderColor = if (isRecording) t.rec else t.line2,
                    contentColor = if (isRecording) Color.White else t.rec,
                    onClick = onRecordToggle,
                    enabled = recordEnabled,
                    pulse = isRecording
                ) {
                    Icon(
                        imageVector = Icons.Filled.FiberManualRecord,
                        contentDescription = "Record",
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(Modifier.height(10.dp))
                TransportCaption(if (isRecording) recordCaption else "Rec")
            }
            Spacer(Modifier.weight(1f))
            StudioButton(
                text = "Export",
                onClick = onExport,
                role = StudioButtonRole.PANEL,
                leading = {
                    Icon(Icons.Filled.FileUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            )
        }
    }
}

@Composable
private fun TransportCaption(text: String) {
    val t = LocalStudioTokens.current
    Text(
        text = text.uppercase(),
        color = t.sub,
        fontSize = studioSize(9.sp, 8.sp),
        fontWeight = FontWeight.SemiBold,
        fontFamily = t.fontUi,
        letterSpacing = 0.14.em,
        maxLines = 1
    )
}

@Composable
private fun RoundTransportButton(
    size: Dp,
    background: Color,
    borderColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    pulse: Boolean = false,
    reserveRing: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val t = LocalStudioTokens.current
    val shape = if (t.motif == Motif.PIXEL) RoundedCornerShape(t.rInner) else RoundedCornerShape(999.dp)
    val source = remember { MutableInteractionSource() }
    val ringPhase = if (pulse) rememberLoopPhase() else 0f
    val outer = if (pulse || reserveRing) size + 16.dp else size
    Box(contentAlignment = Alignment.Center, modifier = modifier.size(outer)) {
        if (pulse) {
            Canvas(Modifier.fillMaxSize()) {
                val growth = 0.5f + ringPhase * 0.5f
                drawCircle(
                    color = t.rec.copy(alpha = (1f - growth) * 0.9f),
                    radius = (size.toPx() / 2f) + 8.dp.toPx() * growth,
                    style = Stroke(width = 2.dp.toPx())
                )
            }
        }
        CompositionLocalProvider(
            LocalContentColor provides contentColor
        ) {
            Box(
                modifier = Modifier
                    .size(size)
                    .clip(shape)
                    .background(background)
                    .border(t.bw, borderColor, shape)
                    .clickable(
                        enabled = enabled,
                        role = Role.Button,
                        interactionSource = source,
                        indication = null,
                        onClick = onClick
                    )
                    .alphaIfDisabled(enabled),
                contentAlignment = Alignment.Center,
                content = content
            )
        }
    }
}
