package com.marriott.mrt.v10.features.common.splash_screen

import android.content.res.Configuration
import androidx.compose.animation.graphics.res.animatedVectorResource
import androidx.compose.animation.graphics.res.rememberAnimatedVectorPainter
import androidx.compose.animation.graphics.vector.AnimatedImageVector
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import kotlinx.coroutines.delay

/**
 * Compose Version
 * This view can display a full screen Marriott logo with either a progress indicator or a reveal
 * animation. By default this view is hidden until
 */
@Composable
fun MLogoRevealView(viewModel: SplashScreenViewModel) {
    val state by viewModel.viewState.observeAsState(initial = viewModel.buildInitialState())
    MLogoRevealViewContent(state.logoRevealState)
}

@Composable
fun MLogoRevealViewContent(state: LogoRevealState = LogoRevealState.LOADING) {
    var atEnd by remember { mutableStateOf(false) }
    var isImageVisible by remember { mutableStateOf(true) }

    val animatedVector = AnimatedImageVector.animatedVectorResource(
        R.drawable.ic_marriott_full_logo_reveal_10
    )
    val vectorPainter = rememberAnimatedVectorPainter(animatedVector, atEnd = atEnd)

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        if (isImageVisible) {
            Image(
                painter = vectorPainter,
                contentDescription = "splash logo animation",
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(if (isImageVisible) 1f else 0f),
                contentScale = ContentScale.Crop
            )
        }
        if (state == LogoRevealState.LOADING) {
            CircularProgressIndicator(
                modifier = Modifier
                    .padding(top = 180.dp)
                    .size(36.dp),
                strokeWidth = 2.dp,
                color = colors.separatorInverse
            )
        }
    }
    LaunchedEffect(state) {
        when (state) {
            LogoRevealState.OPENING -> {
                atEnd = true
                val duration = animatedVector.totalDuration
                delay(duration.toLong())
                isImageVisible = false
            }

            LogoRevealState.LOADING -> {
                isImageVisible = true
            }
        }
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
fun MLogoRevealViewPreview() {
    MLogoRevealViewContent(LogoRevealState.LOADING)
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun MLogoRevealViewOpeningPreview() {
    MLogoRevealViewContent(LogoRevealState.OPENING)
}
