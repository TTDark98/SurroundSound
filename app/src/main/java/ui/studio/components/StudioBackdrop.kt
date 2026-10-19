package com.example.surroundsound.ui.studio.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.surroundsound.ui.theme.LocalStudioTokens
import com.example.surroundsound.ui.theme.Motif
import com.example.surroundsound.ui.theme.wash

/** The page itself: flat token colour plus a soft lamp glow for the warm moods. */
@Composable
fun StudioBackdrop(modifier: Modifier = Modifier) {
    val t = LocalStudioTokens.current
    Box(modifier.fillMaxSize().background(t.bg)) {
        if (t.motif != Motif.PIXEL) {
            Canvas(Modifier.fillMaxSize()) {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(t.lamp.wash(if (t.dark) 0.20f else 0.28f), Color.Transparent),
                        center = Offset(size.width * 0.74f, size.height * 0.04f),
                        radius = size.width * 0.95f
                    )
                )
                if (t.dark) {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.Transparent, t.deep.wash(0.35f)),
                            startY = size.height * 0.55f,
                            endY = size.height
                        )
                    )
                }
            }
        }
    }
}
