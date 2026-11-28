package com.example.surroundsound.ui.main

import android.content.res.Configuration
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import com.example.surroundsound.auth.AuthApi
import com.example.surroundsound.auth.AuthUser
import com.example.surroundsound.ui.auth.LoginScreen
import com.example.surroundsound.ui.studio.StudioScreen
import com.example.surroundsound.ui.theme.StudioTheme
import com.example.surroundsound.ui.theme.SurroundSoundTheme
import com.example.surroundsound.ui.theme.ThemePreference
import com.example.surroundsound.ui.welcome.WelcomeScreen
import kotlinx.coroutines.launch

/**
 * Main application entry screen.
 *
 * Hosts the studio theme and moves between the welcome, account, and studio screens.
 */
@Composable
fun MainScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    var activeTheme by remember { mutableStateOf(ThemePreference.load(context)) }
    var previewTheme by remember { mutableStateOf<StudioTheme?>(null) }
    var showIntro by remember { mutableStateOf(true) }
    var showLogin by remember { mutableStateOf(false) }
    var signedIn by remember { mutableStateOf(false) }
    var userNavigated by remember { mutableStateOf(false) }
    val effectiveTheme = previewTheme ?: activeTheme

    LaunchedEffect(Unit) {
        val token = AuthApi.savedToken(context) ?: return@LaunchedEffect
        try {
            AuthApi.currentUser(token)
            if (!userNavigated) {
                signedIn = true
                showIntro = false
            }
        } catch (_: Exception) {
            AuthApi.clearToken(context)
        }
    }

    SurroundSoundTheme(theme = effectiveTheme) {
        Crossfade(
            targetState = when {
                signedIn -> "studio"
                showLogin -> "login"
                showIntro -> "welcome"
                else -> "studio"
            },
            animationSpec = tween(durationMillis = 420),
            label = "app-entry",
            modifier = modifier
        ) { destination ->
            when (destination) {
                "welcome" -> WelcomeScreen(
                    onStart = {
                        userNavigated = true
                        showIntro = false
                        showLogin = true
                    },
                    isLandscape = isLandscape
                )
                "login" -> LoginScreen(onAuthenticated = { _: AuthUser ->
                    signedIn = true
                    showLogin = false
                })
                else -> {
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
                        onReplayIntro = { showIntro = true; signedIn = false },
                        onSignOut = {
                            scope.launch {
                                AuthApi.logout(context)
                                signedIn = false
                                showIntro = false
                                showLogin = true
                            }
                        }
                    )
                }
            }
        }
    }
}
