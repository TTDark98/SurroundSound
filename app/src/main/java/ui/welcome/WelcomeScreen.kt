package com.example.surroundsound.ui.welcome

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.example.surroundsound.R
import com.example.surroundsound.ui.studio.components.StudioBackdrop
import com.example.surroundsound.ui.studio.components.StudioButton
import com.example.surroundsound.ui.studio.components.StudioButtonRole
import com.example.surroundsound.ui.studio.components.studioSize
import com.example.surroundsound.ui.theme.LocalStudioTokens
import kotlinx.coroutines.launch

/**
 * The first thing anybody sees: two photographs from the world the studio borrows its
 * sounds from, a line about what the app does, and one way in.
 *
 * It is deliberately quiet — the studio itself is dense, so the welcome is a poster.
 * Swiping the photograph is the only interaction, and the copy changes with it.
 */
@Composable
fun WelcomeScreen(
    onStart: () -> Unit,
    modifier: Modifier = Modifier,
    isLandscape: Boolean = false
) {
    val t = LocalStudioTokens.current
    val pager = rememberPagerState(pageCount = { WelcomePage.ALL.size })

    Box(modifier.fillMaxSize()) {
        StudioBackdrop()

        if (isLandscape) {
            Column(
                Modifier
                    .fillMaxSize()
                    .systemBarsPadding()
                    .displayCutoutPadding()
                    .padding(horizontal = 22.dp, vertical = 14.dp)
            ) {
                BrandMark()
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth().weight(1f)) {
                    PhotoCard(pager, Modifier.weight(1.15f).fillMaxHeight())
                    Spacer(Modifier.width(20.dp))
                    Column(
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.Center
                    ) {
                        CopyBlock(pager.currentPage)
                        Spacer(Modifier.height(14.dp))
                        Dots(pager)
                        Spacer(Modifier.height(16.dp))
                        StudioButton(
                            text = stringResource(R.string.welcome_start),
                            role = StudioButtonRole.PRIMARY,
                            onClick = onStart,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(10.dp))
                        Footnote()
                    }
                }
            }
        } else {
            Box(
                Modifier
                    .fillMaxSize()
                    .systemBarsPadding()
                    .displayCutoutPadding(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    Modifier
                        .fillMaxHeight()
                        .widthIn(max = 520.dp)
                        .padding(horizontal = 22.dp, vertical = 16.dp)
                ) {
                    BrandMark()
                    Spacer(Modifier.weight(1f))
                    PhotoCard(pager, Modifier.fillMaxWidth().aspectRatio(4f / 3f))
                    Spacer(Modifier.height(16.dp))
                    Dots(pager)
                    Spacer(Modifier.height(16.dp))
                    CopyBlock(pager.currentPage)
                    Spacer(Modifier.weight(0.7f))
                    StudioButton(
                        text = stringResource(R.string.welcome_start),
                        role = StudioButtonRole.PRIMARY,
                        onClick = onStart,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    Footnote(Modifier.align(Alignment.CenterHorizontally))
                }
            }
        }
    }
}

private data class WelcomePage(
    val image: Int,
    val title: String,
    val body: String
) {
    companion object {
        val ALL = listOf(
            WelcomePage(
                image = R.drawable.welcome_desk,
                title = "Your desk is a drum kit.",
                body = "Knock a mug, tap a spoon, clink a bottle. Record one take and the " +
                    "studio turns it into a pad you can play."
            ),
            WelcomePage(
                image = R.drawable.welcome_kitchen,
                title = "Every room has a beat.",
                body = "Layer six found sounds into a loop, shape them with filters and delay, " +
                    "then take the whole thing home as a WAV."
            )
        )
    }
}

/** The welcome wordmark and short product descriptor. */
@Composable
private fun BrandMark(modifier: Modifier = Modifier) {
    val t = LocalStudioTokens.current
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(t.accent)
        )
        Spacer(Modifier.width(12.dp))
        Column {
            Text(
                text = "SuroundSound",
                color = t.ink,
                fontSize = studioSize(22.sp, 18.sp),
                fontWeight = FontWeight.SemiBold,
                fontFamily = t.fontDisplay,
                letterSpacing = (-0.02).em
            )
            Text(
                text = "COZY BEAT STUDIO",
                color = t.sub,
                fontSize = 9.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = t.fontUi,
                letterSpacing = 0.18.em
            )
        }
    }
}

/** The photograph, cropped into the studio's own panel shape with a very slow zoom. */
@Composable
private fun PhotoCard(pager: PagerState, modifier: Modifier = Modifier) {
    val t = LocalStudioTokens.current
    val shape = RoundedCornerShape(t.rPanel)

    // A barely-there drift keeps the still photograph from looking like a dead screenshot.
    val zoom by rememberInfiniteTransition(label = "welcome-photo").animateFloat(
        initialValue = 1f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 11000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "zoom"
    )

    Box(
        modifier
            .clip(shape)
            .background(t.panel)
            .border(t.bw, t.line2, shape)
    ) {
        HorizontalPager(
            state = pager,
            modifier = Modifier.fillMaxSize()
        ) { index ->
            Image(
                painter = painterResource(WelcomePage.ALL[index].image),
                contentDescription = WelcomePage.ALL[index].title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = zoom
                        scaleY = zoom
                    }
            )
        }
        // Sink the bottom edge into the card so the crop never ends on a hard line.
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Transparent,
                        0.72f to Color.Transparent,
                        1f to Color.Black.copy(alpha = 0.22f)
                    )
                )
        )
    }
}

@Composable
private fun Dots(pager: PagerState, modifier: Modifier = Modifier) {
    val t = LocalStudioTokens.current
    val scope = rememberCoroutineScope()
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        WelcomePage.ALL.indices.forEach { index ->
            val active = pager.currentPage == index
            val width by animateDpAsState(
                targetValue = if (active) 18.dp else 6.dp,
                animationSpec = tween(durationMillis = 220),
                label = "dot-width"
            )
            Box(
                Modifier
                    .height(6.dp)
                    .width(width)
                    .clip(CircleShape)
                    .background(if (active) t.accent else t.line2)
                    .clickable {
                        scope.launch { pager.animateScrollToPage(index) }
                    }
            )
        }
    }
}

@Composable
private fun CopyBlock(page: Int, modifier: Modifier = Modifier) {
    val t = LocalStudioTokens.current
    Crossfade(
        targetState = page,
        animationSpec = tween(durationMillis = 260),
        label = "welcome-copy",
        modifier = modifier
    ) { index ->
        val content = WelcomePage.ALL[index]
        Column(Modifier.widthIn(max = 560.dp)) {
            Text(
                text = content.title,
                color = t.ink,
                fontSize = studioSize(30.sp, 21.sp),
                fontWeight = FontWeight.Bold,
                fontFamily = t.fontDisplay,
                lineHeight = (studioSize(30.sp, 21.sp).value * 1.08f).sp
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = content.body,
                color = t.sub,
                fontSize = studioSize(14.5.sp, 11.sp),
                fontFamily = t.fontRead,
                lineHeight = (studioSize(14.5.sp, 11.sp).value * 1.5f).sp
            )
        }
    }
}

@Composable
private fun Footnote(modifier: Modifier = Modifier) {
    val t = LocalStudioTokens.current
    Text(
        text = "Takes stay on your device.",
        modifier = modifier,
        color = t.faint,
        fontSize = studioSize(11.sp, 9.sp),
        fontFamily = t.fontRead
    )
}
