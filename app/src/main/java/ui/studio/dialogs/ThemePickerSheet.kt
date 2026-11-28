package com.example.surroundsound.ui.studio.dialogs

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.example.surroundsound.ui.studio.components.NoteLine
import com.example.surroundsound.ui.studio.components.PanelLabel
import com.example.surroundsound.ui.studio.components.StudioButton
import com.example.surroundsound.ui.studio.components.StudioButtonRole
import com.example.surroundsound.ui.studio.components.StudioChip
import com.example.surroundsound.ui.studio.components.StudioIconButton
import com.example.surroundsound.ui.studio.components.StudioNumber
import com.example.surroundsound.ui.studio.components.StudioPanel
import com.example.surroundsound.ui.studio.components.ThemeMiniPreview
import com.example.surroundsound.ui.studio.components.studioSize
import com.example.surroundsound.ui.theme.LocalStudioTokens
import com.example.surroundsound.ui.theme.StudioTheme

@Composable
fun ThemePickerScreen(
    visible: Boolean,
    activeTheme: StudioTheme,
    selectedTheme: StudioTheme,
    onSelect: (StudioTheme) -> Unit,
    onPreview: (StudioTheme) -> Unit,
    onApply: () -> Unit,
    onReplayIntro: () -> Unit,
    onSignOut: () -> Unit,
    onClose: () -> Unit
) {
    val t = LocalStudioTokens.current
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(160)) + slideInVertically(tween(220)) { -it / 6 },
        exit = fadeOut(tween(140))
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .background(t.bg)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(Modifier.fillMaxWidth().widthIn(max = 640.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        StudioIconButton(onClick = onClose) {
                            Icon(
                                Icons.Filled.Tune,
                                contentDescription = "Close theme picker",
                                tint = t.accent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text(
                                text = "Theme",
                                color = t.ink,
                                fontSize = studioSize(26.sp, 18.sp),
                                fontWeight = FontWeight.Bold,
                                fontFamily = t.fontDisplay
                            )
                            Text(
                                text = "pick a mood for your studio",
                                color = t.sub,
                                fontSize = studioSize(9.5.sp, 8.sp),
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = t.fontUi,
                                letterSpacing = 0.18.em
                            )
                        }
                    }

                    Spacer(Modifier.height(18.dp))

                    StudioTheme.values().forEach { theme ->
                        ThemeCard(
                            theme = theme,
                            isActive = theme == activeTheme,
                            isSelected = theme == selectedTheme,
                            onSelect = { onSelect(theme) },
                            onPreview = { onPreview(theme) }
                        )
                        Spacer(Modifier.height(12.dp))
                    }

                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PanelLabel("Active theme")
                        Spacer(Modifier.weight(1f))
                        Box(
                            Modifier
                                .size(12.dp)
                                .clip(RoundedCornerShape(t.swatchRadius))
                                .background(activeTheme.swatches.firstOrNull()?.let { Color(it) } ?: t.accent)
                                .border(1.dp, t.line2, RoundedCornerShape(t.swatchRadius))
                        )
                        Spacer(Modifier.width(8.dp))
                        StudioNumber(activeTheme.displayName, size = 12.5.sp)
                    }
                    Spacer(Modifier.height(10.dp))
                    StudioButton(
                        text = "Apply theme",
                        onClick = onApply,
                        role = StudioButtonRole.PRIMARY,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    NoteLine("Preview the studio, then Apply to keep it.")
                    Spacer(Modifier.height(12.dp))
                    StudioButton(
                        text = "Replay welcome",
                        onClick = onReplayIntro,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    StudioButton(
                        text = "Sign out",
                        onClick = onSignOut,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
private fun ThemeCard(
    theme: StudioTheme,
    isActive: Boolean,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onPreview: () -> Unit
) {
    val t = LocalStudioTokens.current
    val swatches = remember(theme) { theme.swatches.map { Color(it) } }
    StudioPanel {
        ThemeMiniPreview(theme, Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = theme.displayName,
                    color = t.ink,
                    fontSize = studioSize(17.sp, 12.sp),
                    fontWeight = FontWeight.Bold,
                    fontFamily = t.fontDisplay
                )
                Spacer(Modifier.height(3.dp))
                NoteLine(theme.blurb)
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            swatches.forEach { swatch ->
                Box(
                    Modifier
                        .size(20.dp)
                        .clip(RoundedCornerShape(t.swatchRadius))
                        .background(swatch)
                        .border(1.dp, t.line2, RoundedCornerShape(t.swatchRadius))
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = theme.tag.uppercase(),
                color = t.faint,
                fontSize = studioSize(9.sp, 8.sp),
                fontWeight = FontWeight.SemiBold,
                fontFamily = t.fontUi,
                letterSpacing = 0.14.em
            )
            Spacer(Modifier.weight(1f))
            StudioChip(
                text = "Preview",
                selected = false,
                onClick = onPreview,
                minHeight = 36.dp
            )
            Spacer(Modifier.width(6.dp))
            StudioChip(
                text = if (isActive) "Active" else "Select",
                selected = isActive || isSelected,
                selectedColor = if (isActive) t.good else t.accentFill,
                onClick = onSelect,
                minHeight = 36.dp
            )
        }
    }
}

/** The strip that replaces the top bar while a mood is being previewed. */
@Composable
fun PreviewBanner(
    theme: StudioTheme,
    onCancel: () -> Unit,
    onApply: () -> Unit,
    modifier: Modifier = Modifier
) {
    val t = LocalStudioTokens.current
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = "Previewing",
                color = t.accent,
                fontSize = studioSize(9.5.sp, 8.sp),
                fontWeight = FontWeight.SemiBold,
                fontFamily = t.fontUi,
                letterSpacing = 0.18.em
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = theme.displayName,
                color = t.ink,
                fontSize = studioSize(20.sp, 14.sp),
                fontWeight = FontWeight.Bold,
                fontFamily = t.fontDisplay,
                maxLines = 1
            )
        }
        StudioChip(text = "Cancel", selected = false, onClick = onCancel, minHeight = 40.dp)
        Spacer(Modifier.width(8.dp))
        StudioChip(
            text = "Apply",
            selected = true,
            onClick = onApply,
            minHeight = 40.dp
        )
    }
}
