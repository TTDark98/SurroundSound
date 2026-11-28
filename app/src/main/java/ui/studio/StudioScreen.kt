package com.example.surroundsound.ui.studio

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.net.Uri
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.surroundsound.model.BeatStyle
import com.example.surroundsound.model.Presets
import com.example.surroundsound.model.Scales
import com.example.surroundsound.model.TrackId
import com.example.surroundsound.ui.studio.components.StudioBackdrop
import com.example.surroundsound.ui.studio.components.StudioTabs
import com.example.surroundsound.ui.studio.components.StudioToast
import com.example.surroundsound.ui.studio.components.StudioTopBar
import com.example.surroundsound.ui.studio.components.TempoPanel
import com.example.surroundsound.ui.studio.components.TransportPanel
import com.example.surroundsound.ui.studio.dialogs.ExportSheet
import com.example.surroundsound.ui.studio.dialogs.PreviewBanner
import com.example.surroundsound.ui.studio.dialogs.ThemePickerScreen
import com.example.surroundsound.ui.studio.panes.FxPane
import com.example.surroundsound.ui.studio.panes.PadsPane
import com.example.surroundsound.ui.studio.panes.SamplePane
import com.example.surroundsound.ui.studio.panes.TimelinePane
import com.example.surroundsound.ui.theme.LocalStudioTokens
import com.example.surroundsound.ui.theme.StudioTheme

private val TAB_LABELS = listOf("Timeline", "Sample", "FX", "Pads")

@Composable
fun StudioScreen(
    activeTheme: StudioTheme,
    previewTheme: StudioTheme?,
    onApplyTheme: (StudioTheme) -> Unit,
    onPreviewTheme: (StudioTheme) -> Unit,
    onCancelPreview: () -> Unit,
    onReplayIntro: () -> Unit = {},
    onSignOut: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: StudioViewModel = viewModel()
) {
    val t = LocalStudioTokens.current
    val context = LocalContext.current
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val state by viewModel.state.collectAsState()

    var pickerSelection by remember { mutableStateOf(activeTheme) }

    // System bars and decor background sync with active mood
    val activity = context as? ComponentActivity
    SideEffect {
        val barStyle = if (t.dark) {
            SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        } else {
            SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
        }
        activity?.enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
        activity?.window?.decorView?.setBackgroundColor(t.bg.toArgb())
    }

    val recordPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.startRecord()
        } else {
            viewModel.onPermissionDenied()
        }
    }

    fun requestRecord() {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        if (granted) {
            viewModel.startRecord()
        } else {
            recordPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    fun handleRecordToggle() {
        when {
            state.isRecording -> viewModel.finishRecording()
            state.micPhase == com.example.surroundsound.model.MicPhase.PROCESSING -> Unit
            else -> {
                viewModel.selectTab(TAB_SAMPLE)
                requestRecord()
            }
        }
    }

    BackHandler(
        enabled = state.isThemePickerOpen || state.isExportOpen || previewTheme != null ||
            state.isRecording || state.isStyleMenuOpen || state.tab != TAB_TIMELINE
    ) {
        when {
            state.isThemePickerOpen -> viewModel.setThemePickerOpen(false)
            state.isExportOpen -> viewModel.setExportOpen(false)
            state.isStyleMenuOpen -> viewModel.setStyleMenuOpen(false)
            previewTheme != null -> onCancelPreview()
            state.isRecording -> viewModel.finishRecording()
            else -> viewModel.selectTab(TAB_TIMELINE)
        }
    }

    val scaleIntervals = Scales.getScale(state.fx.scaleId).intervals
    val stripIntervals = if (state.selectedTrack == TrackId.BASS) {
        scaleIntervals.map { it - 12 }
    } else {
        scaleIntervals
    }

    Box(modifier.fillMaxSize()) {
        StudioBackdrop()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .displayCutoutPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = if (isLandscape) 900.dp else 640.dp)
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp)
            ) {
                Spacer(Modifier.height(6.dp))

                // Identity, theme banner, and style menu
                Box(Modifier.fillMaxWidth()) {
                    if (previewTheme != null) {
                        PreviewBanner(
                            theme = previewTheme,
                            onCancel = onCancelPreview,
                            onApply = { onApplyTheme(previewTheme) }
                        )
                    } else {
                        StudioTopBar(
                            styleName = state.currentStyle.displayName,
                            onStyleClick = { viewModel.setStyleMenuOpen(true) },
                            onThemeClick = {
                                pickerSelection = activeTheme
                                viewModel.setThemePickerOpen(true)
                            }
                        )
                    }

                    DropdownMenu(
                        expanded = state.isStyleMenuOpen,
                        onDismissRequest = { viewModel.setStyleMenuOpen(false) }
                    ) {
                        BeatStyle.values().forEach { style ->
                            val preset = Presets.getPreset(style)
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(
                                            text = style.displayName,
                                            color = if (style == state.currentStyle) t.accentText else t.ink,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = "${preset.bpm} BPM · ${preset.tagline}",
                                            color = t.faint,
                                            fontSize = 10.5.sp
                                        )
                                    }
                                },
                                onClick = {
                                    viewModel.selectStyle(style)
                                    viewModel.setStyleMenuOpen(false)
                                }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                if (!isLandscape) {
                    TempoPanel(
                        bpm = state.bpm,
                        onBpmChange = { viewModel.updateBpm(it) }
                    )
                    Spacer(Modifier.height(10.dp))
                    TransportPanel(
                        isPlaying = state.isPlaying,
                        isRecording = state.isRecording,
                        recordCaption = StudioFormats.compactClock(state.recordingSeconds),
                        onPlayToggle = { viewModel.togglePlay() },
                        onStop = { viewModel.stopTransport() },
                        onRecordToggle = { handleRecordToggle() },
                        onExport = { viewModel.setExportOpen(true) }
                    )
                    Spacer(Modifier.height(10.dp))
                }

                StudioTabs(
                    labels = TAB_LABELS,
                    selectedIndex = state.tab,
                    onSelect = { viewModel.selectTab(it) }
                )

                Spacer(Modifier.height(10.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .navigationBarsPadding()
                ) {
                    if (isLandscape) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            TempoPanel(
                                bpm = state.bpm,
                                onBpmChange = { viewModel.updateBpm(it) },
                                modifier = Modifier.weight(0.9f)
                            )
                            TransportPanel(
                                isPlaying = state.isPlaying,
                                isRecording = state.isRecording,
                                recordCaption = StudioFormats.compactClock(state.recordingSeconds),
                                onPlayToggle = { viewModel.togglePlay() },
                                onStop = { viewModel.stopTransport() },
                                onRecordToggle = { handleRecordToggle() },
                                onExport = { viewModel.setExportOpen(true) },
                                modifier = Modifier.weight(2.2f)
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                    }

                    Crossfade(
                        targetState = state.tab,
                        animationSpec = tween(durationMillis = 180),
                        label = "studioPane"
                    ) { tabIndex ->
                        when (tabIndex) {
                            TAB_SAMPLE -> SamplePane(
                                sourceId = state.sourceId,
                                sampleMetadata = state.sampleMetadata,
                                rawBuffer = viewModel.audioEngine.rawBuffer,
                                trimStart = state.trimStart,
                                trimEnd = state.trimEnd,
                                isRecording = state.isRecording,
                                recordingSeconds = state.recordingSeconds,
                                micPhase = state.micPhase,
                                statusTitle = state.statusTitle,
                                statusDetail = state.statusDetail,
                                statusTone = state.statusTone,
                                isPlayingRaw = state.isAuditioningRaw,
                                isPlayingTrimmed = state.isAuditioningTrimmed,
                                onStartRecord = { requestRecord() },
                                onStopRecord = { viewModel.finishRecording() },
                                onOpenSettings = { openAppSettings(context) },
                                onSelectSource = { viewModel.loadSource(it) },
                                onTrimChange = { start, end -> viewModel.setTrim(start, end) },
                                onAutoDetect = { viewModel.autoDetectTransient() },
                                onPlayRaw = { viewModel.togglePlayRaw() },
                                onPlayTrimmed = { viewModel.togglePlayTrimmed() }
                            )

                            TAB_FX -> FxPane(
                                fx = state.fx,
                                bpm = state.bpm,
                                twoColumn = isLandscape,
                                onFxChange = { viewModel.updateFx(it) },
                                onScaleSelect = { viewModel.selectScale(it) }
                            )

                            TAB_PADS -> PadsPane(
                                onTrigger = { viewModel.triggerVoice(it) }
                            )

                            else -> TimelinePane(
                                pattern = state.pattern,
                                currentStep = state.currentStep,
                                isPlaying = state.isPlaying,
                                bpm = state.bpm,
                                scaleIntervals = stripIntervals,
                                mutedTracks = state.mutedTracks,
                                soloTracks = state.soloTracks,
                                selectedTrack = state.selectedTrack,
                                selectedStep = state.selectedStep,
                                onToggleStep = { track, step -> viewModel.toggleStep(track, step) },
                                onSelectStep = { track, step -> viewModel.selectStep(track, step) },
                                onSetPitch = { track, step, pitch -> viewModel.setPitch(track, step, pitch) },
                                onClear = { viewModel.clearPattern() },
                                onRandomize = { viewModel.randomizePattern() },
                                onAuditionTrack = { viewModel.triggerVoice(it) },
                                onToggleMute = { viewModel.toggleMute(it) },
                                onToggleSolo = { viewModel.toggleSolo(it) }
                            )
                        }
                    }

                    Spacer(Modifier.height(28.dp))
                }
            }
        }

        StudioToast(
            text = state.toast,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 30.dp)
        )

        ExportSheet(
            visible = state.isExportOpen,
            style = state.currentStyle,
            styleName = state.currentStyle.displayName,
            bpm = state.bpm,
            onRenderWav = { viewModel.renderWav() },
            onClose = { viewModel.setExportOpen(false) },
            onToast = { viewModel.showToast(it) }
        )

        ThemePickerScreen(
            visible = state.isThemePickerOpen,
            activeTheme = activeTheme,
            selectedTheme = pickerSelection,
            onSelect = { pickerSelection = it },
            onPreview = {
                pickerSelection = it
                viewModel.setThemePickerOpen(false)
                onPreviewTheme(it)
            },
            onApply = {
                viewModel.setThemePickerOpen(false)
                onApplyTheme(pickerSelection)
                viewModel.showToast("${pickerSelection.displayName} applied")
            },
            onReplayIntro = {
                viewModel.setThemePickerOpen(false)
                onReplayIntro()
            },
            onSignOut = {
                viewModel.setThemePickerOpen(false)
                onSignOut()
            },
            onClose = { viewModel.setThemePickerOpen(false) }
        )
    }
}

private fun openAppSettings(context: Context) {
    val intent = Intent(
        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        Uri.fromParts("package", context.packageName, null)
    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    context.startActivity(intent)
}
