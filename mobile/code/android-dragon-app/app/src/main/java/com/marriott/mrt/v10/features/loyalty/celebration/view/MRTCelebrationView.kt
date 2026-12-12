package com.marriott.mrt.v10.features.loyalty.celebration.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors
import com.marriott.mrt.v10.features.loyalty.celebration.view_model.MRTCelebrationViewModel
import com.marriott.mrt.v10.features.loyalty.celebration.view_model.MRTCelebrationViewState

@Composable
fun MRTCelebrationView(viewModel: MRTCelebrationViewModel) {
    val state by viewModel.viewState.observeAsState(initial = viewModel.buildInitialState())

    MRTCelebrationViewContent(
            state, onCloseClick = viewModel::onClickClose, onShareClick = viewModel::onClickShare,
            onCtaClick = viewModel::onClickButton
    )
}

@Composable
fun MRTCelebrationViewContent(
        state: MRTCelebrationViewState, onCloseClick: () -> Unit, onShareClick: () -> Unit,
        onCtaClick: () -> Unit
) {
    Column(
            Modifier
                    .statusBarsPadding()
                    .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
                Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .background(colors.contentBackground)
        ) {
            Box(
                    Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .background(StaticBonvoyColors.base_10)
                            .align(Alignment.TopCenter)
            )
            PrimaryButton(
                    type = PrimaryButton.Type.SQUARE_INVERSE,
                    icon = R.drawable.ic_close_10,
                    modifier = Modifier
                            .padding(
                                    top = generalDimens.space_demi_xlarge,
                                    start = generalDimens.space_xlarge
                            )
                            .size(48.dp)
                            .align(Alignment.TopStart),
                    iconContentDescription = stringResource(id = R.string.CLOSE_ADA)
            ) {
                onCloseClick()
            }
            PrimaryButton(
                    type = PrimaryButton.Type.SQUARE_INVERSE,
                    icon = R.drawable.ic_share_10,
                    modifier = Modifier
                            .padding(
                                    top = generalDimens.space_demi_xlarge,
                                    end = generalDimens.space_xlarge
                            )
                            .size(48.dp)
                            .align(Alignment.TopEnd),
                    iconContentDescription = stringResource(id = R.string.ACTIONABLE_SHARE_ADA)
            ) {
                onShareClick()
            }
            Box(Modifier.fillMaxWidth()) {
                Column(
                        Modifier
                                .padding(bottom = generalDimens.space_large)
                                .fillMaxWidth(),
                        verticalArrangement = Arrangement.Top
                ) {
                    state.celebrationImage?.let {
                        Image(
                                painter = painterResource(id = state.celebrationImage),
                                contentDescription = null,
                                modifier = Modifier
                                        .padding(top = 102.dp)
                                        .padding(horizontal = 80.dp)
                                        .fillMaxWidth()
                                        .height(212.dp)
                        )
                    }
                    Column(
                            Modifier
                                    .padding(horizontal = generalDimens.space_xlarge)
                                    .padding(top = generalDimens.space_demi_xlarge)
                                    .fillMaxWidth()
                    ) {
                        Text(
                                text = state.memberName,
                                type = Text.Type.OVERLINE,
                                textSize = Text.Size.SMALL,
                                textAlign = TextAlign.Start,
                        )
                        Text(
                                text = state.celebrationTitle,
                                type = Text.Type.TITLE,
                                textSize = Text.Size.SMALL,
                                textAlign = TextAlign.Start,
                                modifier = Modifier.padding(
                                        top = generalDimens.space_medium
                                )
                        )
                        Text(
                                text = state.celebrationDescription,
                                type = Text.Type.BODY,
                                textSize = Text.Size.MEDIUM,
                                textAlign = TextAlign.Start,
                                modifier = Modifier
                                        .padding(top = generalDimens.space_large)
                        )
                    }
                }
                state.animationRes?.let {
                    var isPlaying by remember { mutableStateOf(true) }
                    val composition by rememberLottieComposition(
                            LottieCompositionSpec.RawRes(state.animationRes)
                    )
                    val animationState by animateLottieCompositionAsState(
                            composition = composition,
                            isPlaying = isPlaying,
                            restartOnPlay = true,
                    )
                    LaunchedEffect(animationState) {
                        if (animationState == 1f) {
                            isPlaying = false
                        }
                    }
                    Box(
                            Modifier
                                    .fillMaxSize()
                                    .align(Alignment.Center)
                    ) {
                        LottieAnimation(
                                composition = composition,
                                progress = { animationState },
                                contentScale = ContentScale.FillBounds,
                                modifier = Modifier
                                        .padding(horizontal = generalDimens.space_xlarge)
                                        .padding(top = 80.dp)
                                        .fillMaxSize()
                        )
                    }
                }
            }
        }
        Divider(Modifier.padding(bottom = generalDimens.space_demi_xlarge))
        state.buttonText?.let {
            PrimaryButton(
                    label = stringResource(id = state.buttonText),
                    modifier = Modifier
                            .padding(horizontal = generalDimens.space_demi_xlarge)
                            .padding(bottom = generalDimens.space_demi_xlarge)
            ) {
                onCtaClick()
            }
        }
    }
}

@Preview
@Composable
fun MRTCelebrationViewPreview() {
    BonvoyTheme {
        Column {
            MRTCelebrationViewContent(
                    state = MRTCelebrationViewState(
                            "John", R.drawable.bg_birthday_celebration_silver_10, "Happy Birthday!",
                            "We see that it is your birthday this week! Wishing you the happiest of birthdays from Marriott Bonvoy.",
                            R.string.CELEBRATORY_MOMENT_BIRTHDAY_BUTTON_TITLE,
                            R.raw.birthday_celebration_confetti_animation_10
                    ), {}, {}, {})
        }
    }
}