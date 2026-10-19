package com.example.surroundsound.ui.studio

import com.example.surroundsound.model.BUILT_IN_SOURCES
import com.example.surroundsound.model.BeatStyle
import com.example.surroundsound.model.FxConfig
import com.example.surroundsound.model.MicPhase
import com.example.surroundsound.model.PatternState
import com.example.surroundsound.model.Presets
import com.example.surroundsound.model.SampleMetadata
import com.example.surroundsound.model.StatusTone
import com.example.surroundsound.model.TrackId

/** Immutable snapshot of the entire studio session state. */
data class StudioUiState(
    val tab: Int = 0,
    val currentStyle: BeatStyle = BeatStyle.LOFI,
    val bpm: Int = Presets.LOFI.bpm,
    val fx: FxConfig = Presets.LOFI.fxDefaults,
    val pattern: PatternState = Presets.LOFI.pattern.copyDeep(),
    val sampleMetadata: SampleMetadata? = null,
    val trimStart: Float = 0f,
    val trimEnd: Float = 0.45f,
    val sourceId: String = BUILT_IN_SOURCES.first().id,
    val isPlaying: Boolean = false,
    val currentStep: Int = -1,
    val selectedTrack: TrackId = TrackId.MELODY,
    val selectedStep: Int = 0,
    val mutedTracks: Set<TrackId> = emptySet(),
    val soloTracks: Set<TrackId> = emptySet(),
    val isRecording: Boolean = false,
    val recordingSeconds: Float = 0f,
    val micPhase: MicPhase = MicPhase.READY,
    val statusTitle: String = "Ready",
    val statusDetail: String = "Tap record, or load a built-in source.",
    val statusTone: StatusTone = StatusTone.NEUTRAL,
    val isAuditioningRaw: Boolean = false,
    val isAuditioningTrimmed: Boolean = false,
    val isExportOpen: Boolean = false,
    val isThemePickerOpen: Boolean = false,
    val isStyleMenuOpen: Boolean = false,
    val toast: String? = null
)
