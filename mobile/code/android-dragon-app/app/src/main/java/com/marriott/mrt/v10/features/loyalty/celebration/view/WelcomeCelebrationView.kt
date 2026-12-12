package com.marriott.mrt.v10.features.loyalty.celebration.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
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
import com.marriott.mrt.v10.features.loyalty.celebration.adapter_model.WelcomeCelebrationEliteLevelItem
import com.marriott.mrt.v10.features.loyalty.celebration.adapter_model.WelcomeCelebrationHeaderItem
import com.marriott.mrt.v10.features.loyalty.celebration.adapter_model.WelcomeCelebrationMarriottBonvoyItem
import com.marriott.mrt.v10.features.loyalty.celebration.view_model.WelcomeCelebrationViewModel
import com.marriott.mrt.v10.features.loyalty.celebration.view_model.WelcomeCelebrationViewState

@Composable
fun WelcomeCelebrationView(viewModel: WelcomeCelebrationViewModel) {
    val state by viewModel.viewState.observeAsState(initial = viewModel.buildInitialState())

    WelcomeCelebrationViewContent(
            state = state,
            onClose = viewModel::onClickClose,
            onShare = viewModel::onClickShare,
            onExploreHotels = viewModel::onClickExploreHotels
    )
}

@Composable
fun WelcomeCelebrationViewContent(
        state: WelcomeCelebrationViewState, onClose: () -> Unit, onShare: () -> Unit,
        onExploreHotels: () -> Unit
) {
    Column(
            Modifier
                    .statusBarsPadding()
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState(), enabled = false),
            horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
                Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .background(colors.contentBackground)
        ) {
            Column(
                    Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
            ) {
                state.celebrationList.forEach { item ->
                    when (item) {
                        is WelcomeCelebrationHeaderItem -> WelcomeCelebrationHeaderItemView(item)
                        is WelcomeCelebrationEliteLevelItem -> WelcomeCelebrationEliteItemView(item)
                        is WelcomeCelebrationMarriottBonvoyItem -> WelcomeCelebrationMarriottBonvoyItemView(
                                item
                        )
                    }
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
                Box(Modifier.fillMaxSize().align(Alignment.Center)) {
                    LottieAnimation(
                            composition = composition,
                            progress = { animationState },
                            contentScale = ContentScale.FillBounds,
                            modifier = Modifier
                                    .padding(horizontal = generalDimens.space_xlarge)
                                    .padding(top = generalDimens.space_xlarge)
                                    .fillMaxSize()
                    )
                }
            }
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
                onClose()
            }
            PrimaryButton(
                    type = PrimaryButton.Type.SQUARE_INVERSE, icon = R.drawable.ic_share_10,
                    modifier = Modifier
                            .padding(
                                    top = generalDimens.space_demi_xlarge,
                                    end = generalDimens.space_xlarge
                            )
                            .size(48.dp)
                            .align(Alignment.TopEnd),
                    iconContentDescription = stringResource(id = R.string.ACTIONABLE_SHARE_ADA)
            ) {
                onShare()
            }
        }
        Divider(Modifier.padding(bottom = 20.dp))
        state.buttonText?.let {
            PrimaryButton(
                    label = state.buttonText, modifier = Modifier
                    .padding(horizontal = generalDimens.space_demi_xlarge)
                    .padding(bottom = generalDimens.space_demi_xlarge)
            ) {
                onExploreHotels()
            }
        }
    }
}

@Composable
fun WelcomeCelebrationHeaderItemView(item: WelcomeCelebrationHeaderItem) {
    Column(
            Modifier
                    .fillMaxSize()
    ) {
        Box(Modifier.fillMaxWidth()) {
            Box(
                    Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .background(StaticBonvoyColors.base_10)
            )
            Box(
                    Modifier
                            .fillMaxWidth()
                            .padding(top = 100.dp)
                            .padding(horizontal = generalDimens.space_xlarge)
            ) {
                Image(
                        painter = painterResource(id = item.backgroundDrawable),
                        contentDescription = stringResource(
                                id = R.string.MEMBER_CARD_IMAGE_DESCRIPTION
                        ),
                        contentScale = ContentScale.FillWidth,
                        modifier = Modifier
                                .fillMaxWidth(),
                        alignment = Alignment.TopCenter
                )
                Column(
                        Modifier
                                .fillMaxWidth(),
                        horizontalAlignment = Alignment.End
                ) {
                    item.memberNameOnCard?.let {
                        Text(
                                text = item.memberNameOnCard,
                                type = Text.Type.SUB_TITLE,
                                textSize = Text.Size.SMALL,
                                colorType = Text.ColorType.CUSTOM(StaticBonvoyColors.default_text_dark),
                                textAlign = TextAlign.End,
                                modifier = Modifier
                                        .padding(
                                                top = generalDimens.space_demi_xlarge,
                                                end = generalDimens.space_demi_xlarge
                                        )
                        )
                    }
                    item.rewardsNumber?.let {
                        Text(
                                text = item.rewardsNumber,
                                type = Text.Type.SUB_TITLE,
                                textSize = Text.Size.X_LARGE,
                                colorType = Text.ColorType.CUSTOM(StaticBonvoyColors.default_text_dark),
                                textAlign = TextAlign.End,
                                modifier = Modifier
                                        .padding(
                                                top = generalDimens.space_small,
                                                end = generalDimens.space_demi_xlarge
                                        )
                                        .semantics {
                                            contentDescription =
                                                    item.rewardsNumberADA ?: item.rewardsNumber
                                        }
                        )
                    }
                    item.memberLevel?.let {
                        Text(
                                text = item.memberLevel,
                                type = Text.Type.SUB_TITLE,
                                textSize = Text.Size.SMALL,
                                colorType = Text.ColorType.CUSTOM(StaticBonvoyColors.default_text_dark),
                                textAlign = TextAlign.End,
                                modifier = Modifier
                                        .padding(
                                                top = generalDimens.space_small,
                                                end = generalDimens.space_demi_xlarge
                                        )
                        )
                    }
                }
            }
        }
        item.memberName?.let {
            Text(
                    text = item.memberName,
                    type = Text.Type.OVERLINE,
                    textSize = Text.Size.SMALL,
                    textAlign = TextAlign.Start,
                    modifier = Modifier
                            .padding(
                                    top = generalDimens.space_xlarge,
                                    start = generalDimens.space_xlarge,
                                    end = generalDimens.space_demi_xlarge
                            )
            )
        }
        item.headerText?.let {
            Text(
                    text = item.headerText,
                    type = Text.Type.TITLE,
                    textSize = Text.Size.SMALL,
                    textAlign = TextAlign.Start,
                    modifier = Modifier
                            .padding(
                                    top = generalDimens.space_medium,
                                    start = generalDimens.space_xlarge
                            )
            )
        }
    }
}

@Composable
fun WelcomeCelebrationEliteItemView(item: WelcomeCelebrationEliteLevelItem) {
    Column(
            Modifier
                    .padding(top = generalDimens.space_large)
                    .padding(horizontal = generalDimens.space_xlarge)
                    .fillMaxSize()
    ) {
        item.benefitText1?.let {
            Row(
                    Modifier
                            .padding(top = generalDimens.space_large)
                            .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                        painter = painterResource(id = item.benefitIconResourceId1),
                        contentDescription = null
                )
                Text(
                        text = item.benefitText1,
                        type = Text.Type.SUB_TITLE,
                        textSize = Text.Size.SMALL,
                        modifier = Modifier.padding(start = generalDimens.space_large)
                )
            }
        }
        item.benefitText2?.let {
            Row(
                    Modifier
                            .padding(top = generalDimens.space_large)
                            .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                        painter = painterResource(id = item.benefitIconResourceId2),
                        contentDescription = null
                )
                Text(
                        text = item.benefitText2,
                        type = Text.Type.SUB_TITLE,
                        textSize = Text.Size.SMALL,
                        modifier = Modifier.padding(start = generalDimens.space_large)
                )
            }
        }
        item.benefitText3?.let {
            Row(
                    Modifier
                            .padding(top = generalDimens.space_large)
                            .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                        painter = painterResource(id = item.benefitIconResourceId3),
                        contentDescription = null
                )
                Text(
                        text = item.benefitText3,
                        type = Text.Type.SUB_TITLE,
                        textSize = Text.Size.SMALL,
                        modifier = Modifier.padding(start = generalDimens.space_large)
                )
            }
        }

    }
}

@Composable
fun WelcomeCelebrationMarriottBonvoyItemView(item: WelcomeCelebrationMarriottBonvoyItem) {
    Column(
            Modifier
                    .padding(horizontal = generalDimens.space_xlarge)
                    .fillMaxWidth()
    ) {
        item.bodyPartOneText?.let {
            Text(
                    text = item.bodyPartOneText,
                    type = Text.Type.BODY,
                    textSize = Text.Size.MEDIUM,
                    modifier = Modifier.padding(top = generalDimens.space_large).fillMaxWidth()
            )
        }
        item.bodyPartTwoText?.let {
            Text(
                    text = item.bodyPartTwoText,
                    type = Text.Type.BODY,
                    textSize = Text.Size.MEDIUM,
                    modifier = Modifier.padding(top = generalDimens.space_large).fillMaxWidth()
            )
        }
    }
}

@Preview
@Composable
fun WelcomeCelebrationViewPreview() {
    BonvoyTheme {
        Column {
            WelcomeCelebrationViewContent(
                    state = WelcomeCelebrationViewState(
                            "Explore Your Benefits", listOf(
                            WelcomeCelebrationHeaderItem(
                                    "523301614",
                                    "523301614",
                                    "Lilliana",
                                    "Lilliana,",
                                    "Welcome to Platinum Elite!",
                                    "Platinum Elite",
                                    R.drawable.ic_member_card_platinum_10
                            ),
                            WelcomeCelebrationEliteLevelItem(
                                    R.drawable.ic_confetti_platinum_room_upgrade_10,
                                    stringResource(
                                            R.string.YOU_ARE_ELIGIBLE_FOR_ENHANCED_ROOM_UPGRADE_INC_SUITES
                                    ),
                                    R.drawable.ic_confetti_platinum_points_10,
                                    stringResource(R.string.EARN_50PC_MORE_POINTS_ON_STAY),
                                    R.drawable.ic_confetti_platinum_gift_10,
                                    stringResource(R.string.CHOOSE_YOUR_WELCOME_GIFT_AT_CHECKIN)
                            )
                    )
                    ),
                    onClose = {},
                    onShare = {},
                    onExploreHotels = {})
        }
    }
}