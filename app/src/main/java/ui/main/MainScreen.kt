package com.example.surroundsound.ui.main

import android.content.res.Configuration
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import com.example.surroundsound.ui.studio.StudioScreen
import com.example.surroundsound.ui.theme.StudioTheme
import com.example.surroundsound.ui.theme.SurroundSoundTheme
import com.example.surroundsound.ui.theme.ThemePreference
import com.example.surroundsound.ui.welcome.WelcomeScreen

/**
 * Main application entry screen.
 *
 * Hosts the studio theme provider, shows the welcome poster on first launch, and
 * delegates to [StudioScreen] after that.
 */
@Composable
fun MainScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    var activeTheme by remember { mutableStateOf(ThemePreference.load(context)) }
    var previewTheme by remember { mutableStateOf<StudioTheme?>(null) }
    var showIntro by remember { mutableStateOf(!ThemePreference.hasSeenIntro(context)) }
    val effectiveTheme = previewTheme ?: activeTheme

    SurroundSoundTheme(theme = effectiveTheme) {
        Crossfade(
            targetState = showIntro,
            animationSpec = tween(durationMillis = 420),
            label = "app-entry",
            modifier = modifier
        ) { intro ->
            if (intro) {
                WelcomeScreen(
                    onStart = {
                        ThemePreference.markIntroSeen(context)
                        showIntro = false
                    },
                    isLandscape = isLandscape
                )
            } else {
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
                    onReplayIntro = { showIntro = true }
                )
            }
        }
    }
}
