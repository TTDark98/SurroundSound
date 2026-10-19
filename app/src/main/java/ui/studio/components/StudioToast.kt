package com.example.surroundsound.ui.studio.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.surroundsound.ui.theme.LocalStudioTokens

@Composable
fun StudioToast(text: String?, modifier: Modifier = Modifier) {
    val t = LocalStudioTokens.current
    AnimatedVisibility(
        visible = text != null,
        modifier = modifier,
        enter = fadeIn() + slideInVertically { it / 4 },
        exit = fadeOut() + slideOutVertically { it / 4 }
    ) {
        Box(
            Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(t.ink)
                .padding(horizontal = 18.dp, vertical = 11.dp)
        ) {
            Text(
                text = text ?: "",
                color = t.bg,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = t.fontUi,
                maxLines = 2
            )
        }
    }
}
