package com.example.surroundsound.ui.studio.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.surroundsound.ui.theme.LocalStudioTokens

enum class StudioButtonRole { PANEL, PRIMARY, GHOST }

@Composable
fun StudioButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    role: StudioButtonRole = StudioButtonRole.PANEL,
    enabled: Boolean = true,
    leading: (@Composable () -> Unit)? = null
) {
    val t = LocalStudioTokens.current
    val shape = RoundedCornerShape(t.rInner)
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val background = when (role) {
        StudioButtonRole.PANEL -> t.panel
        StudioButtonRole.PRIMARY -> if (pressed) t.accentHover else t.accentFill
        StudioButtonRole.GHOST -> Color.Transparent
    }
    val contentColor = when (role) {
        StudioButtonRole.PRIMARY -> t.onAccent
        else -> t.ink
    }
    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(background)
            .border(
                t.bw,
                when (role) {
                    StudioButtonRole.PRIMARY -> t.accentD
                    StudioButtonRole.PANEL -> t.line2
                    StudioButtonRole.GHOST -> Color.Transparent
                },
                shape
            )
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = source,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .alphaIfDisabled(enabled),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leading != null) {
            leading()
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = text,
            color = contentColor,
            fontSize = studioSize(15.sp, 12.sp),
            fontWeight = FontWeight.SemiBold,
            fontFamily = t.fontUi,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

internal fun Modifier.alphaIfDisabled(enabled: Boolean): Modifier =
    if (enabled) this else this.alpha(0.5f)

@Composable
fun StudioIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    tint: Color? = null,
    role: StudioButtonRole = StudioButtonRole.PANEL,
    content: @Composable () -> Unit
) {
    val t = LocalStudioTokens.current
    val shape = RoundedCornerShape(t.rInner)
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(
                when (role) {
                    StudioButtonRole.PRIMARY -> if (pressed) t.accentHover else t.accentFill
                    StudioButtonRole.PANEL -> t.panel
                    StudioButtonRole.GHOST -> Color.Transparent
                }
            )
            .border(t.bw, if (role == StudioButtonRole.PANEL) t.panelBorder else t.accentD, shape)
            .clickable(
                role = Role.Button,
                interactionSource = source,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        CompositionLocalProvider(
            LocalContentColor provides (tint ?: t.ink)
        ) { content() }
    }
}

@Composable
fun StudioChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selectedColor: Color? = null,
    minHeight: Dp = 38.dp,
    minWidth: Dp = 0.dp
) {
    val t = LocalStudioTokens.current
    val shape = RoundedCornerShape(t.rInner)
    val fill = selectedColor ?: t.accentFill
    val bg = if (selected) fill else t.panel2
    val fg = if (selected) t.onAccent else t.sub
    Box(
        modifier = modifier
            .heightIn(min = minHeight)
            .widthIn(min = minWidth)
            .clip(shape)
            .background(bg)
            .border(t.bw, if (selected) t.accentD else t.line2, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = fg,
            fontSize = studioSize(11.sp, 10.sp),
            fontWeight = FontWeight.SemiBold,
            fontFamily = t.fontUi,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
