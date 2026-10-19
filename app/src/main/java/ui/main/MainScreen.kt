package com.example.surroundsound.ui.main

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.surroundsound.ui.studio.StudioScreen
import com.example.surroundsound.ui.theme.StudioTheme
import com.example.surroundsound.ui.theme.SurroundSoundTheme
import com.example.surroundsound.ui.theme.ThemePreference

/**
 * Main application entry screen.
 *
 * Hosts the studio theme provider and delegates to [StudioScreen].
 */
@Composable
fun MainScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var activeTheme by remember { mutableStateOf(ThemePreference.load(context)) }
    var previewTheme by remember { mutableStateOf<StudioTheme?>(null) }
    val effectiveTheme = previewTheme ?: activeTheme

    SurroundSoundTheme(theme = effectiveTheme) {
        StudioScreen(
            activeTheme = activeTheme,
            previewTheme = previewTheme,
            onApplyTheme = { picked ->
                activeTheme = picked
                ThemePreference.save(context, picked)
                previewTheme = null
            },
            onPreviewTheme = { previewTheme = it },
            onCancelPreview = { previewTheme = null },
            modifier = modifier
        )
    }
}
