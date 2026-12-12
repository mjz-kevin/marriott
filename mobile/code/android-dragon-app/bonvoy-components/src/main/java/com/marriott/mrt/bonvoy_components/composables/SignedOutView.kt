package com.marriott.mrt.bonvoy_components.composables

import androidx.annotation.RawRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.marriott.mrt.bonvoy_components.R
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun SignedOutView(
        @RawRes animationRes: Int,
        @StringRes titleRes: Int,
        @StringRes subtitleRes: Int,
        @StringRes primaryCtaRes: Int,
        onPrimaryCtaClicked: () -> Unit,
        @StringRes secondaryCtaRes: Int,
        onSecondaryCtaClicked: () -> Unit
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val lifecycleState by lifecycleOwner.lifecycle.currentStateFlow.collectAsState()
    var isPlaying by remember { mutableStateOf(false) }

    LaunchedEffect(lifecycleState) {
        if (lifecycleState == Lifecycle.State.RESUMED) {
            isPlaying = true
        } else if (lifecycleState == Lifecycle.State.STARTED) {
            isPlaying = false
        }
    }

    Column(
            Modifier
                    .fillMaxHeight()
                    .background(BonvoyTheme.colors.baseBackground)
                    .padding(horizontal = 32.dp)
                    .semantics { testTagsAsResourceId = true },
            horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val composition by rememberLottieComposition(
                LottieCompositionSpec.RawRes(animationRes)
        )
        val animationState by animateLottieCompositionAsState(
                composition = composition,
                isPlaying = isPlaying,
                restartOnPlay = true
        )

        LottieAnimation(
                composition = composition,
                contentScale = ContentScale.Crop,
                progress = {
                    animationState
                },
                modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.6f)
                        .testTag("animationWindow")
        )

        Text(
                stringResource(titleRes),
                Text.Type.SUB_TITLE,
                Text.Size.X_LARGE,
                modifier = Modifier.testTag("title")
        )
        Spacer(modifier = Modifier.height(generalDimens.space_medium))
        Text(
                stringResource(subtitleRes),
                Text.Type.BODY,
                Text.Size.MEDIUM,
                Modifier.padding(horizontal = 4.dp)
                        .testTag("subTitle"),
                textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(generalDimens.space_demi_xlarge))
        PrimaryButton(
                Modifier
                        .width(173.dp)
                        .testTag("primaryButton"),
                stringResource(primaryCtaRes),
                type = PrimaryButton.Type.MEDIUM
        ) {
            onPrimaryCtaClicked()
        }
        Spacer(modifier = Modifier.height(generalDimens.space_large))
        TextButton(
                stringResource(secondaryCtaRes),
                rightIcon = R.drawable.ic_forward_arrow_10,
                modifier = Modifier.testTag("textButton")
        ) {
            onSecondaryCtaClicked()
        }
    }
}