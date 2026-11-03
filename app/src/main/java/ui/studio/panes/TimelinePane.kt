package com.example.surroundsound.ui.studio.panes

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.surroundsound.model.PatternState
import com.example.surroundsound.model.TrackId
import com.example.surroundsound.ui.studio.StudioFormats
import com.example.surroundsound.ui.studio.components.LevelBars
import com.example.surroundsound.ui.studio.components.PanelLabel
import com.example.surroundsound.ui.studio.components.StudioButton
import com.example.surroundsound.ui.studio.components.StudioChip
import com.example.surroundsound.ui.studio.components.StudioNumber
import com.example.surroundsound.ui.studio.components.StudioPanel
import com.example.surroundsound.ui.studio.components.StudioText
import com.example.surroundsound.ui.studio.components.TrackDot
import com.example.surroundsound.ui.studio.components.drawPlayhead
import com.example.surroundsound.ui.studio.components.studioSize
import com.example.surroundsound.ui.theme.LocalStudioTokens
import com.example.surroundsound.ui.theme.Motif
import com.example.surroundsound.ui.theme.mix

private const val STEPS = 16

private fun PatternState.isOn(track: TrackId, step: Int): Boolean = when (track) {
    TrackId.KICK -> kick[step]
    TrackId.SNARE -> snare[step]
    TrackId.HIHAT -> hihat[step]
    TrackId.PERC -> perc[step]
    TrackId.MELODY -> melody.getOrNull(step)?.active == true
    TrackId.BASS -> bass.getOrNull(step)?.active == true
}

@Composable
fun TimelinePane(
    pattern: PatternState,
    currentStep: Int,
    isPlaying: Boolean,
    bpm: Int,
    scaleIntervals: List<Int>,
    mutedTracks: Set<TrackId>,
    soloTracks: Set<TrackId>,
    selectedTrack: TrackId,
    selectedStep: Int,
    onToggleStep: (TrackId, Int) -> Unit,
    onSelectStep: (TrackId, Int) -> Unit,
    onSetPitch: (TrackId, Int, Int) -> Unit,
    onClear: () -> Unit,
    onRandomize: () -> Unit,
    onAuditionTrack: (TrackId) -> Unit,
    onToggleMute: (TrackId) -> Unit,
    onToggleSolo: (TrackId) -> Unit,
    modifier: Modifier = Modifier
) {
    val t = LocalStudioTokens.current
    val trackColors = t.tracks
    val stepProgress = rememberStepProgress(currentStep = currentStep, isPlaying = isPlaying, bpm = bpm)

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        TimelineGrid(
            pattern = pattern,
            currentStep = currentStep,
            stepProgress = stepProgress,
            trackColors = trackColors,
            selectedTrack = selectedTrack,
            selectedStep = selectedStep,
            onToggleStep = onToggleStep,
            onSelectStep = onSelectStep
        )

        PitchPanel(
            track = selectedTrack,
            step = selectedStep,
            pattern = pattern,
            scaleIntervals = scaleIntervals,
            onSetPitch = { pitch -> onSetPitch(selectedTrack, selectedStep, pitch) }
        )

        MixerPanel(
            pattern = pattern,
            colors = trackColors,
            mutedTracks = mutedTracks,
            soloTracks = soloTracks,
            isPlaying = isPlaying,
            onAuditionTrack = onAuditionTrack,
            onToggleMute = onToggleMute,
            onToggleSolo = onToggleSolo
        )

        PatternToolsPanel(
            onClear = onClear,
            onRandomize = onRandomize
        )
    }
}

@Composable
private fun rememberStepProgress(currentStep: Int, isPlaying: Boolean, bpm: Int): State<Float> {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(isPlaying, currentStep, bpm) {
        if (!isPlaying || currentStep < 0) {
            progress.snapTo(0f)
        } else {
            val stepMs = (60_000f / bpm / 4f).toInt()
            progress.snapTo(currentStep / 16f)
            progress.animateTo(
                targetValue = (currentStep + 1) / 16f,
                animationSpec = tween(stepMs, easing = LinearEasing)
            )
        }
    }
    return progress.asState()
}

@Composable
private fun TimelineGrid(
    pattern: PatternState,
    currentStep: Int,
    stepProgress: State<Float>,
    trackColors: List<Color>,
    selectedTrack: TrackId,
    selectedStep: Int,
    onToggleStep: (TrackId, Int) -> Unit,
    onSelectStep: (TrackId, Int) -> Unit
) {
    StudioPanel(padding = androidx.compose.foundation.layout.PaddingValues(12.dp)) {
        PanelLabel("16-step sequencer")
        Spacer(Modifier.height(10.dp))

        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val cellW = (maxWidth - (15 * 3).dp) / 16
            val cellH = 28.dp

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                TrackId.ROWS.forEachIndexed { rowIndex, track ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (step in 0 until STEPS) {
                            val active = pattern.isOn(track, step)
                            val isCurrent = step == currentStep
                            val isSelected = track == selectedTrack && step == selectedStep
                            StepCell(
                                active = active,
                                isCurrent = isCurrent,
                                isSelected = isSelected,
                                color = trackColors[rowIndex],
                                isDownbeat = step % 4 == 0,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(cellH),
                                onClick = {
                                    onSelectStep(track, step)
                                    onToggleStep(track, step)
                                }
                            )
                        }
                    }
                }
            }

            PlayheadOverlay(
                currentStep = currentStep,
                progress = stepProgress.value,
                cellW = cellW,
                cellH = cellH,
                gap = 3.dp
            )
        }
    }
}

@Composable
private fun StepCell(
    active: Boolean,
    isCurrent: Boolean,
    isSelected: Boolean,
    color: Color,
    isDownbeat: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val t = LocalStudioTokens.current
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val shape = RoundedCornerShape(if (t.motif == Motif.PIXEL) 0.dp else 4.dp)

    val bg = when {
        active -> color
        isDownbeat -> mix(t.panel2, t.ink, 0.08f)
        else -> t.panel2
    }

    val border = when {
        isSelected -> t.accent
        isCurrent -> t.ink.copy(alpha = 0.5f)
        active -> Color.Transparent
        else -> t.line2
    }

    Box(
        modifier = modifier
            .scale(if (pressed) 0.94f else 1f)
            .clip(shape)
            .background(bg)
            .border(if (isSelected) 2.dp else t.bw, border, shape)
            .clickable(
                interactionSource = source,
                indication = null,
                onClick = onClick
            )
    )
}

@Composable
private fun PlayheadOverlay(
    currentStep: Int,
    progress: Float,
    cellW: Dp,
    cellH: Dp,
    gap: Dp
) {
    val t = LocalStudioTokens.current
    Canvas(Modifier.fillMaxSize()) {
        val index = currentStep
        val pos = progress
        val cw = cellW.toPx()
        val g = gap.toPx()
        val span = cw * STEPS + g * (STEPS - 1)

        // beat dividers
        for (group in 1 until 4) {
            val x = group * 4 * (cw + g) - g / 2f
            drawLine(
                color = t.line2.copy(alpha = 0.55f),
                start = Offset(x, 0f),
                end = Offset(x, size.height),
                strokeWidth = 1f
            )
        }

        if (index >= 0) {
            drawPlayhead(
                tokens = t,
                columnLeft = index * (cw + g),
                columnWidth = cw,
                headX = (span + g) * pos,
                topPadding = cellH.toPx() * 0f
            )
        }
    }
}

@Composable
private fun MixerPanel(
    pattern: PatternState,
    colors: List<Color>,
    mutedTracks: Set<TrackId>,
    soloTracks: Set<TrackId>,
    isPlaying: Boolean,
    onAuditionTrack: (TrackId) -> Unit,
    onToggleMute: (TrackId) -> Unit,
    onToggleSolo: (TrackId) -> Unit
) {
    val t = LocalStudioTokens.current
    StudioPanel {
        PanelLabel("Track mixer")
        Spacer(Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            TrackId.ROWS.forEachIndexed { index, track ->
                val muted = mutedTracks.contains(track)
                val soloed = soloTracks.contains(track)
                val color = colors[index]

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(38.dp)
                        .clip(RoundedCornerShape(t.rInner))
                        .background(if (soloed) color.copy(alpha = 0.12f) else t.panel2)
                        .border(
                            t.bw,
                            if (soloed) color else t.line2,
                            RoundedCornerShape(t.rInner)
                        )
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TrackDot(color = color)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = track.shortName,
                        color = if (muted) t.faint else t.ink,
                        fontSize = studioSize(12.sp, 10.sp),
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = t.fontUi,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onAuditionTrack(track) }
                    )
                    Spacer(Modifier.width(6.dp))
                    LevelBars(
                        color = color,
                        isLive = isPlaying && !muted,
                        modifier = Modifier.width(32.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    StudioChip(
                        text = "M",
                        selected = muted,
                        selectedColor = t.bad,
                        onClick = { onToggleMute(track) },
                        minHeight = 28.dp,
                        minWidth = 32.dp
                    )
                    Spacer(Modifier.width(4.dp))
                    StudioChip(
                        text = "S",
                        selected = soloed,
                        selectedColor = color,
                        onClick = { onToggleSolo(track) },
                        minHeight = 28.dp,
                        minWidth = 32.dp
                    )
                }
            }
        }
    }
}

@Composable
private fun PitchPanel(
    track: TrackId,
    step: Int,
    pattern: PatternState,
    scaleIntervals: List<Int>,
    onSetPitch: (Int) -> Unit
) {
    if (track != TrackId.MELODY && track != TrackId.BASS) return
    val t = LocalStudioTokens.current
    val currentPitch = if (track == TrackId.BASS) {
        pattern.bass.getOrNull(step)?.pitch ?: -12
    } else {
        pattern.melody.getOrNull(step)?.pitch ?: 0
    }

    StudioPanel {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            PanelLabel("${track.shortName} · step ${step + 1}")
            StudioNumber(
                text = "${StudioFormats.midiLabel(60, currentPitch)} st",
                color = t.accentText,
                size = 12.sp
            )
        }
        Spacer(Modifier.height(10.dp))
        BoxWithConstraints {
            // Seven chips plus their labels stop fitting once the font grows; let the
            // strip scroll rather than ellipsizing every note into "+…".
            val tight = LocalDensity.current.fontScale > 1.15f || maxWidth < 360.dp
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (tight) Modifier.horizontalScroll(rememberScrollState()) else Modifier
                    ),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                scaleIntervals.forEach { semitone ->
                    val selected = semitone == currentPitch
                    StudioChip(
                        text = "${if (semitone > 0) "+" else ""}$semitone",
                        selected = selected,
                        onClick = { onSetPitch(semitone) },
                        modifier = if (tight) Modifier.widthIn(min = 48.dp) else Modifier.weight(1f),
                        minHeight = 34.dp
                    )
                }
            }
        }
    }
}

@Composable
private fun PatternToolsPanel(
    onClear: () -> Unit,
    onRandomize: () -> Unit
) {
    StudioPanel {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StudioButton(
                text = "Randomize",
                onClick = onRandomize,
                modifier = Modifier.weight(1f)
            )
            StudioButton(
                text = "Clear pattern",
                onClick = onClear,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
