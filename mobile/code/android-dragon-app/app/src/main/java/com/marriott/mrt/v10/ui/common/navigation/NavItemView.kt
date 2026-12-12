package com.marriott.mrt.v10.ui.common.navigation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.MrtPreview

private const val SIZE = 48
private const val ICON_SIZE = 24
private const val BADGE_SIZE = 12
private const val BADGE_OFFSET_X = -7
private const val BADGE_OFFSET_Y = 4

@Composable
internal fun NavItemView(item: NavItem) {
    val iconSize = if (item.largeIcon) SIZE.dp else ICON_SIZE.dp
    val color = colorResource(if (item.selected) R.color.icon_default else R.color.icon_alt_inverse)

    val previousShowUpIcon = remember { mutableStateOf(item.showUpIcon) }
    val currentImageResId = when {
        item.selected && !item.largeIcon && item.showUpIcon -> R.drawable.ic_nav_up
        item.selected || item.iconResIdOff == null -> item.iconResIdOn
        else -> item.iconResIdOff
    }

    LaunchedEffect(item.showUpIcon) {
        previousShowUpIcon.value = item.showUpIcon
    }

    Box {
        Column(
            modifier = Modifier.size(SIZE.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            if (item.largeIcon) {
                Box(modifier = Modifier.size(iconSize)) {
                    SwapAnimatedContent(currentImageResId) { targetImageResId ->
                        Image(
                            painter = painterResource(targetImageResId),
                            contentDescription = null,
                            contentScale = ContentScale.Inside,
                            modifier = Modifier.align(Alignment.BottomCenter),
                        )
                    }
                }
            } else {
                SwapAnimatedContent(currentImageResId) { targetImageResId ->
                    Image(
                        painter = painterResource(targetImageResId),
                        contentDescription = null,
                        contentScale = ContentScale.Inside,
                        colorFilter = ColorFilter.tint(color),
                        modifier = Modifier.size(iconSize),
                    )
                }
                Text(
                    text = item.label,
                    type = Text.Type.BUTTON_NAV_BAR,
                    textSize = Text.Size.MEDIUM,
                    colorType = Text.ColorType.CUSTOM(color),
                    maxLines = 1,
                    textAlign = TextAlign.Center,
                )
            }
        }
        if (item.showBadge) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(BADGE_OFFSET_X.dp, BADGE_OFFSET_Y.dp)
                    .size(BADGE_SIZE.dp)
                    .clip(CircleShape)
                    .background(colorResource(R.color.badge_indicator)),
            )
        }
    }
}

@Composable
private fun SwapAnimatedContent(
    currentImageResId: Int,
    content: @Composable AnimatedContentScope.(targetState: Int) -> Unit
) {
    AnimatedContent(
        targetState = currentImageResId,
        transitionSpec = {
            when {
                targetState == R.drawable.ic_nav_up && initialState != R.drawable.ic_nav_up -> {
                    val newSlideDown = slideInVertically { -it } + fadeIn() +
                        scaleIn(initialScale = 1.1f, animationSpec = tween(delayMillis = 300))
                    val oldSlideDown = slideOutVertically { it } + fadeOut(animationSpec = tween(delayMillis = 300))
                    newSlideDown togetherWith oldSlideDown
                }

                initialState == R.drawable.ic_nav_up && targetState != R.drawable.ic_nav_up -> {
                    val newSlideUp = slideInVertically { it } + fadeIn() +
                        scaleIn(initialScale = 1.1f, animationSpec = tween(delayMillis = 300))
                    val oldSlideUp = slideOutVertically { -it } + fadeOut(animationSpec = tween(delayMillis = 300))
                    newSlideUp togetherWith oldSlideUp
                }

                else -> {
                    EnterTransition.None togetherWith ExitTransition.None
                }
            }
        },
        content = content
    )
}

@Suppress("MagicNumber")
@MrtPreview
@Composable
private fun Preview() {
    BonvoyTheme {
        Row(modifier = Modifier.height(52.dp)) {
            NavItemView(NAV_ITEMS[0].copy(selected = true))
            NavItemView(NAV_ITEMS[1].copy(showUpIcon = true, showBadge = true, largeIcon = false))
            NavItemView(NAV_ITEMS[2].copy(showBadge = true))
            NavItemView(NAV_ITEMS[3])
        }
    }
}
