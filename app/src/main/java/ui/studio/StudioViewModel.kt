package com.example.surroundsound.ui.studio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.surroundsound.audio.AudioEngine
import com.example.surroundsound.model.BeatStyle
import com.example.surroundsound.model.FxConfig
import com.example.surroundsound.model.MelodicStep
import com.example.surroundsound.model.MicPhase
import com.example.surroundsound.model.MusicalScale
import com.example.surroundsound.model.PatternState
import com.example.surroundsound.model.Presets
import com.example.surroundsound.model.Scales
import com.example.surroundsound.model.StatusTone
import com.example.surroundsound.model.TrackId
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

const val TAB_TIMELINE = 0
const val TAB_SAMPLE = 1
const val TAB_FX = 2
const val TAB_PADS = 3

class StudioViewModel(
    val audioEngine: AudioEngine = AudioEngine()
) : ViewModel() {

    private val _state = MutableStateFlow(
        StudioUiState(
            sampleMetadata = audioEngine.sampleMetadata,
            trimStart = audioEngine.trimStart,
            trimEnd = audioEngine.trimEnd
        )
    )
    val state: StateFlow<StudioUiState> = _state.asStateFlow()

    private val presetsByStyle = BeatStyle.values().associateWith { Presets.getPreset(it) }

    private var toastJob: Job? = null
    private var recordTimerJob: Job? = null
    private var auditionJob: Job? = null
    private var scaleAuditionJob: Job? = null

    init {
        audioEngine.onStepChange = { step ->
            _state.update { it.copy(currentStep = step) }
        }
        audioEngine.onSampleLoaded = { meta ->
            _state.update {
                it.copy(
                    sampleMetadata = meta,
                    trimStart = audioEngine.trimStart,
                    trimEnd = audioEngine.trimEnd
                )
            }
        }
        startAuditionWatcher()
    }

    override fun onCleared() {
        super.onCleared()
        scaleAuditionJob?.cancel()
        audioEngine.stopSequencer()
        audioEngine.stopAudioEngine()
    }

    fun selectTab(tab: Int) {
        _state.update { it.copy(tab = tab) }
        startAuditionWatcher()
    }

    fun selectStyle(style: BeatStyle) {
        val preset = presetsByStyle[style] ?: Presets.LOFI
        val newPattern = preset.pattern.copyDeep()
        val newFx = preset.fxDefaults.copy(scaleId = preset.defaultScale, swing = preset.swing)

        audioEngine.updateFx(newFx)
        audioEngine.updatePattern(newPattern)
        audioEngine.updateBpm(preset.bpm)

        _state.update {
            it.copy(
                currentStyle = style,
                bpm = preset.bpm,
                pattern = newPattern,
                fx = newFx,
                selectedTrack = TrackId.MELODY,
                selectedStep = 0
            )
        }
        showToast("${style.displayName} · ${preset.bpm} BPM")
    }

    fun updateBpm(value: Int) {
        val current = _state.value
        val division = StudioFormats.delayDivision(current.fx.delayTime, current.bpm)
        val newDelay = StudioFormats.delaySeconds(division, value)
        val newFx = current.fx.copy(delayTime = newDelay)
        _state.update { it.copy(bpm = value, fx = newFx) }
        audioEngine.updateBpm(value)
        audioEngine.updateFx(newFx)
    }

    fun selectScale(scaleId: String) {
        val scale = Scales.getScale(scaleId)
        val current = _state.value
        val newFx = FxConfig(
            reverbMix = scale.reverbMix,
            delayMix = scale.delayMix,
            delayTime = StudioFormats.delaySeconds(scale.delayDivision, current.bpm),
            delayFeedback = scale.delayFeedback,
            filterCutoff = scale.filterCutoff,
            distortion = scale.distortion,
            scaleId = scale.id,
            rootNote = current.fx.rootNote,
            swing = scale.swing
        )
        val nextPattern = if (current.fx.scaleId != scale.id) {
            val oldScale = Scales.getScale(current.fx.scaleId).intervals
            val newScale = scale.intervals
            current.pattern.remapScaleDegrees(oldScale, newScale)
        } else {
            current.pattern
        }

        _state.update { it.copy(fx = newFx, pattern = nextPattern) }
        audioEngine.updateFx(newFx)
        if (nextPattern !== current.pattern) {
            audioEngine.updatePattern(nextPattern)
        }

        if (!current.isPlaying) {
            auditionScale(scale)
        }
        showToast(scale.name)
    }

    private fun auditionScale(scale: MusicalScale) {
        scaleAuditionJob?.cancel()
        scaleAuditionJob = viewModelScope.launch {
            val root = (scale.intervals.firstOrNull() ?: 0) + _state.value.fx.rootNote
            audioEngine.triggerVoice(TrackId.BASS, root - 12, velocity = 0.9f)
            delay(110)
            audioEngine.triggerVoice(TrackId.MELODY, root, velocity = 0.85f)
            if (scale.intervals.size > 2) {
                delay(110)
                audioEngine.triggerVoice(TrackId.MELODY, scale.intervals[2], velocity = 0.8f)
            }
            if (scale.intervals.size > 3) {
                delay(110)
                audioEngine.triggerVoice(TrackId.MELODY, scale.intervals[3], velocity = 0.85f)
            }
        }
    }

    fun updateFx(fx: FxConfig) {
        val current = _state.value
        if (current.fx.scaleId != fx.scaleId) {
            selectScale(fx.scaleId)
            return
        }
        _state.update { it.copy(fx = fx) }
        audioEngine.updateFx(fx)
    }

    /** Keep each note's scale degree while moving the current pattern into the chosen scale. */
    private fun PatternState.remapScaleDegrees(oldScale: List<Int>, newScale: List<Int>): PatternState {
        fun remap(pitch: Int): Int {
            var bestDistance = Int.MAX_VALUE
            var bestPitch = pitch
            oldScale.forEachIndexed { degree, interval ->
                for (octave in -4..4) {
                    val candidate = interval + octave * 12
                    val distance = kotlin.math.abs(candidate - pitch)
                    if (distance < bestDistance) {
                        bestDistance = distance
                        bestPitch = newScale[degree.coerceAtMost(newScale.lastIndex)] + octave * 12
                    }
                }
            }
            return bestPitch
        }

        return copy(
            melody = melody.map { it.copy(pitch = remap(it.pitch)) },
            bass = bass.map { it.copy(pitch = remap(it.pitch)) }
        )
    }

    fun togglePlay() {
        val s = _state.value
        if (s.isPlaying) {
            stopTransport()
        } else {
            scaleAuditionJob?.cancel()
            scaleAuditionJob = null
            audioEngine.startSequencer(presetsByStyle[s.currentStyle], s.fx, s.pattern)
            _state.update { it.copy(isPlaying = true) }
        }
    }

    fun stopTransport() {
        scaleAuditionJob?.cancel()
        scaleAuditionJob = null
        audioEngine.stopSequencer()
        _state.update { it.copy(isPlaying = false, currentStep = -1) }
    }

    fun toggleStep(track: TrackId, step: Int) {
        val currentPattern = _state.value.pattern
        val newPattern = currentPattern.copyDeep()
        when (track) {
            TrackId.KICK -> newPattern.kick[step] = !newPattern.kick[step]
            TrackId.SNARE -> newPattern.snare[step] = !newPattern.snare[step]
            TrackId.HIHAT -> newPattern.hihat[step] = !newPattern.hihat[step]
            TrackId.PERC -> newPattern.perc[step] = !newPattern.perc[step]
            TrackId.MELODY -> {
                val current = newPattern.melody[step]
                val updated = newPattern.melody.toMutableList()
                updated[step] = current.copy(active = !current.active)
                val finalPattern = newPattern.copy(melody = updated)
                _state.update { it.copy(pattern = finalPattern) }
                audioEngine.updatePattern(finalPattern)
                if (!_state.value.isPlaying && updated[step].active) {
                    audioEngine.triggerVoice(TrackId.MELODY, updated[step].pitch)
                }
                return
            }
            TrackId.BASS -> {
                val current = newPattern.bass[step]
                val updated = newPattern.bass.toMutableList()
                updated[step] = current.copy(active = !current.active)
                val finalPattern = newPattern.copy(bass = updated)
                _state.update { it.copy(pattern = finalPattern) }
                audioEngine.updatePattern(finalPattern)
                if (!_state.value.isPlaying && updated[step].active) {
                    audioEngine.triggerVoice(TrackId.BASS, updated[step].pitch)
                }
                return
            }
        }
        _state.update { it.copy(pattern = newPattern) }
        audioEngine.updatePattern(newPattern)
        if (!_state.value.isPlaying) audioEngine.triggerVoice(track)
    }

    fun setPitch(track: TrackId, step: Int, pitch: Int) {
        val newPattern = _state.value.pattern.copyDeep()
        val finalPattern = if (track == TrackId.BASS) {
            val updated = newPattern.bass.toMutableList()
            updated[step] = MelodicStep(active = true, pitch = pitch)
            newPattern.copy(bass = updated)
        } else {
            val updated = newPattern.melody.toMutableList()
            updated[step] = MelodicStep(active = true, pitch = pitch)
            newPattern.copy(melody = updated)
        }
        _state.update { it.copy(pattern = finalPattern) }
        audioEngine.updatePattern(finalPattern)
        if (!_state.value.isPlaying) audioEngine.triggerVoice(track, pitch)
    }

    fun selectStep(track: TrackId, step: Int) {
        _state.update { it.copy(selectedTrack = track, selectedStep = step) }
    }

    fun clearPattern() {
        val empty = PatternState(
            kick = BooleanArray(16),
            snare = BooleanArray(16),
            hihat = BooleanArray(16),
            perc = BooleanArray(16),
            melody = List(16) { MelodicStep(false, 0) },
            bass = List(16) { MelodicStep(false, -12) }
        )
        _state.update { it.copy(pattern = empty) }
        audioEngine.updatePattern(empty)
        showToast("Pattern cleared")
    }

    fun randomizePattern() {
        val scaleIntervals = Scales.getScale(_state.value.fx.scaleId).intervals
        val bassIntervals = scaleIntervals.map { it - 12 }
        val newPattern = PatternState(
            kick = BooleanArray(16) { i ->
                i == 0 || (i == 6 && Random.nextFloat() > 0.4f) ||
                    (i == 10 && Random.nextFloat() > 0.3f) || Random.nextFloat() > 0.85f
            },
            snare = BooleanArray(16) { i -> i == 4 || i == 12 || (i == 15 && Random.nextFloat() > 0.7f) },
            hihat = BooleanArray(16) { i -> i % 2 == 0 || Random.nextFloat() > 0.4f },
            perc = BooleanArray(16) { Random.nextFloat() > 0.75f },
            melody = List(16) {
                MelodicStep(
                    active = Random.nextFloat() > 0.6f,
                    pitch = scaleIntervals[Random.nextInt(scaleIntervals.size)]
                )
            },
            bass = List(16) { i ->
                MelodicStep(
                    active = (i == 0 || i == 6 || i == 10) && Random.nextFloat() > 0.3f,
                    pitch = bassIntervals[Random.nextInt(bassIntervals.size.coerceAtMost(4))]
                )
            }
        )
        _state.update { it.copy(pattern = newPattern) }
        audioEngine.updatePattern(newPattern)
        showToast("New pattern")
    }

    fun toggleMute(track: TrackId) {
        audioEngine.toggleMute(track)
        val muted = audioEngine.mutedTracks.toSet()
        _state.update { it.copy(mutedTracks = muted) }
        showToast("${track.shortName} " + if (muted.contains(track)) "muted" else "live")
    }

    fun toggleSolo(track: TrackId) {
        audioEngine.toggleSolo(track)
        _state.update { it.copy(soloTracks = audioEngine.soloTracks.toSet()) }
    }

    fun triggerVoice(track: TrackId) {
        val scale = Scales.getScale(_state.value.fx.scaleId)
        val root = (scale.intervals.firstOrNull() ?: 0) + _state.value.fx.rootNote
        when (track) {
            TrackId.MELODY -> audioEngine.triggerVoice(TrackId.MELODY, root)
            TrackId.BASS -> audioEngine.triggerVoice(TrackId.BASS, root - 12)
            else -> audioEngine.triggerVoice(track)
        }
    }

    fun loadSource(id: String) {
        when (id) {
            "kitchen" -> audioEngine.generateSyntheticMetalHit()
            "field" -> audioEngine.generateSyntheticKnuckleTap()
            "paper" -> audioEngine.generateSyntheticGlassPing()
            else -> audioEngine.generateSyntheticTableBang()
        }
        val meta = audioEngine.sampleMetadata
        _state.update {
            it.copy(
                sourceId = id,
                sampleMetadata = meta,
                trimStart = audioEngine.trimStart,
                trimEnd = audioEngine.trimEnd,
                micPhase = MicPhase.READY,
                statusTone = StatusTone.GOOD,
                statusTitle = "Sample ready",
                statusDetail = "Loaded ${meta?.sourceName ?: id}."
            )
        }
        showToast("Loaded ${meta?.sourceName ?: id}")
    }

    fun onPermissionDenied() {
        _state.update {
            it.copy(
                micPhase = MicPhase.DENIED,
                statusTone = StatusTone.BAD,
                statusTitle = "Microphone permission denied",
                statusDetail = "Enable the mic to use Record."
            )
        }
    }

    fun startRecord(): Boolean {
        if (audioEngine.startMicrophoneRecording()) {
            _state.update {
                it.copy(
                    isRecording = true,
                    recordingSeconds = 0f,
                    micPhase = MicPhase.RECORDING,
                    statusTone = StatusTone.NEUTRAL,
                    statusTitle = "Listening",
                    statusDetail = "Hit the desk once, then tap the mic to stop."
                )
            }
            startRecordTimer()
            return true
        } else {
            _state.update {
                it.copy(
                    micPhase = MicPhase.UNAVAILABLE,
                    statusTone = StatusTone.BAD,
                    statusTitle = "No microphone available",
                    statusDetail = "The four built-in sources still work."
                )
            }
            return false
        }
    }

    private fun startRecordTimer() {
        recordTimerJob?.cancel()
        recordTimerJob = viewModelScope.launch {
            val startedAt = System.currentTimeMillis()
            while (_state.value.isRecording) {
                val elapsed = (System.currentTimeMillis() - startedAt) / 1000f
                _state.update { it.copy(recordingSeconds = elapsed) }

                if (audioEngine.recordingLimitReached) {
                    finishRecording(limitReached = true)
                    break
                }
                delay(66)
            }
        }
    }

    fun finishRecording(limitReached: Boolean = false) {
        if (!_state.value.isRecording) return
        recordTimerJob?.cancel()
        _state.update {
            it.copy(
                isRecording = false,
                recordingSeconds = 0f,
                micPhase = MicPhase.PROCESSING,
                statusTone = StatusTone.NEUTRAL,
                statusTitle = "Processing",
                statusDetail = "Finding the first impact."
            )
        }

        val accepted = audioEngine.stopMicrophoneRecording()
        val issue = audioEngine.lastRecordingIssue
        val meta = audioEngine.sampleMetadata

        viewModelScope.launch {
            delay(420)
            if (accepted) {
                val length = meta?.duration ?: 0f
                _state.update {
                    it.copy(
                        sampleMetadata = meta,
                        trimStart = audioEngine.trimStart,
                        trimEnd = audioEngine.trimEnd,
                        micPhase = MicPhase.READY,
                        statusTone = StatusTone.GOOD,
                        statusTitle = if (limitReached) "Take saved at the 12 s cap" else "Sample ready",
                        statusDetail = "Trimmed selection is %.2f s.".format(length)
                    )
                }
                showToast("Take processed")
            } else {
                _state.update {
                    it.copy(
                        micPhase = MicPhase.ERROR,
                        statusTone = StatusTone.BAD,
                        statusTitle = "Take discarded",
                        statusDetail = issue ?: "Recording was too short or empty."
                    )
                }
            }
        }
    }

    fun setTrim(start: Float, end: Float) {
        _state.update { it.copy(trimStart = start, trimEnd = end) }
        audioEngine.setTrim(start, end)
    }

    fun autoDetectTransient() {
        audioEngine.autoDetectTransient()
        _state.update {
            it.copy(
                trimStart = audioEngine.trimStart,
                trimEnd = audioEngine.trimEnd,
                sampleMetadata = audioEngine.sampleMetadata
            )
        }
        showToast("Trim tightened to the first hit")
    }

    fun togglePlayRaw() {
        if (audioEngine.isPlayingRaw) {
            audioEngine.stopRawAudio()
        } else {
            audioEngine.playRawAudio()
        }
    }

    fun togglePlayTrimmed() {
        if (audioEngine.isPlayingTrimmed) {
            audioEngine.stopTrimmedSample()
        } else {
            audioEngine.playTrimmedSample()
        }
    }

    fun setExportOpen(open: Boolean) {
        _state.update { it.copy(isExportOpen = open) }
    }

    fun setThemePickerOpen(open: Boolean) {
        _state.update { it.copy(isThemePickerOpen = open) }
    }

    fun setStyleMenuOpen(open: Boolean) {
        _state.update { it.copy(isStyleMenuOpen = open) }
    }

    fun showToast(message: String) {
        _state.update { it.copy(toast = message) }
        toastJob?.cancel()
        toastJob = viewModelScope.launch {
            delay(2400)
            _state.update { it.copy(toast = null) }
        }
    }

    fun renderWav(): ByteArray {
        val s = _state.value
        val preset = presetsByStyle[s.currentStyle] ?: Presets.LOFI
        return audioEngine.renderWav(preset, s.fx, s.pattern, s.bpm)
    }

    private fun startAuditionWatcher() {
        auditionJob?.cancel()
        if (_state.value.tab == TAB_SAMPLE) {
            auditionJob = viewModelScope.launch {
                while (true) {
                    val raw = audioEngine.isPlayingRaw
                    val trimmed = audioEngine.isPlayingTrimmed
                    _state.update {
                        it.copy(isAuditioningRaw = raw, isAuditioningTrimmed = trimmed)
                    }
                    delay(90)
                }
            }
        }
    }
}
