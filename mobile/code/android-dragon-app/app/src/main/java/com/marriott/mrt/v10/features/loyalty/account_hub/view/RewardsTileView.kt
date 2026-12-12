package com.marriott.mrt.v10.features.loyalty.account_hub.view

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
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
import com.marriott.mrt.bonvoy_components.composables.CarouselIndicator
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.InlineMessage
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.composables.TextButton
import com.marriott.mrt.bonvoy_components.extension.applyIf
import com.marriott.mrt.bonvoy_components.extension.isVisible
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.v10.core.util.RewardLevelTypes.findRewardLevelComposeColorByCode
import com.marriott.mrt.v10.features.loyalty.account_hub.rewards_hub.view.NoRewardsView
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.AccountHubAwardsItem
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.RewardsInfo
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.RewardsOnboardingMessage
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.RewardsType
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun RewardsTileView(
        rewardsInfo: RewardsInfo,
        isCoBrandCardAvailable: Boolean,
        currentLevel: String?,
        onGetStartedClicked: () -> Unit,
        onRewardsViewAllClicked: () -> Unit,
        onAwardItemClicked: (RewardsType) -> Unit,
        onRewardsAnimationPlayed: (type: RewardsType, count: Int) -> Unit
) {
    Box(
            Modifier
                    .fillMaxWidth()
                    .background(BonvoyTheme.colors.contentBackground)
    ) {
        if (rewardsInfo.onboardingMessages != null) {
            RewardsOnboardingView(rewardsInfo.onboardingMessages, onGetStartedClicked)
        } else {
            Column(
                    Modifier
                            .fillMaxWidth()
                            .background(BonvoyTheme.colors.contentBackground)
                            .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
                            .padding(top = BonvoyTheme.generalDimens.space_demi_xlarge)
            ) {
                Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                            R.string.DATE_FILTER_TYPE_REWARDS, Text.Type.SUB_TITLE, Text.Size.LARGE,
                            Modifier
                                    .weight(1f)
                                    .padding(end = BonvoyTheme.generalDimens.space_large)
                    )
                    TextButton(
                            stringResource(R.string.VIEW_MORE_TITLE),
                            rightIcon = R.drawable.ic_forward_arrow_10,
                            action = onRewardsViewAllClicked
                    )
                }
                if (!rewardsInfo.awardItems.isNullOrEmpty()) {
                    Spacer(Modifier.height(BonvoyTheme.generalDimens.space_medium))
                    rewardsInfo.awardItems.forEachIndexed { index, item ->
                        RewardsItem(item, currentLevel, { onAwardItemClicked(item.rewardsType) }, {
                            onRewardsAnimationPlayed(item.rewardsType, item.latestBadgeCount)
                        })
                        if (index != rewardsInfo.awardItems.lastIndex) {
                            Divider()
                        }
                    }
                    if (rewardsInfo.expiringRewardsCount > 0) {
                        Divider()
                        InlineMessage(
                                stringResource(
                                        R.string.REWARDS_EXPIRING_BODY,
                                        rewardsInfo.expiringRewardsCount
                                ),
                                contentColor = BonvoyTheme.colors.attentionText,
                                icon = {
                                    Image(
                                            painterResource(R.drawable.ic_alert_10), null,
                                            colorFilter = ColorFilter.tint(
                                                    BonvoyTheme.colors.attentionText
                                            )
                                    )
                                },
                                modifier = Modifier.padding(
                                        vertical = BonvoyTheme.generalDimens.space_large
                                )
                        )
                    }
                    Spacer(Modifier.height(BonvoyTheme.generalDimens.space_medium))
                } else {
                    Box(Modifier.padding(vertical = BonvoyTheme.generalDimens.space_demi_xlarge)) {
                        NoRewardsView(isCoBrandCardAvailable, null)
                    }
                }
            }
        }
    }
}

@Composable
private fun RewardsItem(
        item: AccountHubAwardsItem,
        currentLevel: String?,
        onClick: () -> Unit,
        onAnimationPlayed: () -> Unit
) {
    var playAnimation by remember { mutableStateOf(false) }
    val iconAnimationProgress by animateFloatAsState(
            if (playAnimation) 1f else 0f, label = "badgeBackground",
            animationSpec = tween(300, easing = LinearEasing)
    )
    val composition by rememberLottieComposition(
            LottieCompositionSpec.RawRes(R.raw.award_counter_badge_10)
    )
    val animationState by animateLottieCompositionAsState(
            composition = composition,
            isPlaying = playAnimation,
            restartOnPlay = true,
    )
    val badgeCountAnimation by animateIntAsState(
            if (animationState > 0.2f) item.latestBadgeCount else item.oldBadgeCount,
            label = "badgeCount"
    )
    val scope = rememberCoroutineScope()

    Row(
            Modifier
                    .padding(vertical = BonvoyTheme.generalDimens.space_large)
                    .clickable(onClick = onClick)
                    .isVisible {
                        if (it && item.shouldAnimate) {
                            scope.launch {
                                delay(500)
                                playAnimation = true
                                onAnimationPlayed()
                            }
                        }
                    },
            verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
                painterResource(item.drawableSrc), null,
                Modifier
                        .padding(end = BonvoyTheme.generalDimens.space_large)
                        .size(BonvoyTheme.generalDimens.space_demi_xlarge)
                        .scale(
                                if (iconAnimationProgress < 1f) {
                                    1f + iconAnimationProgress * 0.3f
                                } else 1f
                        ),
                colorFilter = ColorFilter.tint(currentLevel.findRewardLevelComposeColorByCode())
        )
        Text(
                item.title, Text.Type.SUB_TITLE, Text.Size.LARGE, maxLines = 2,
                modifier = Modifier.weight(1f)
        )
        Box(
                Modifier
                        .padding(start = BonvoyTheme.generalDimens.space_medium)
                        .size(BonvoyTheme.generalDimens.space_demi_xlarge)
        ) {

            LottieAnimation(
                    composition = composition,
                    progress = { animationState },
                    contentScale = ContentScale.Crop
            )
            Text(
                    badgeCountAnimation.toString(), Text.Type.BODY, Text.Size.X_SMALL,
                    colorType = Text.ColorType.INVERSE, modifier = Modifier.align(Alignment.Center)
            )
        }
    }
}

@Composable
private fun RewardsOnboardingView(
        onboardingsMessages: List<RewardsOnboardingMessage>, onGetStartedClicked: () -> Unit
) {
    val pagerState = rememberPagerState { onboardingsMessages.size }
    Column(
            Modifier
                    .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
                    .padding(
                            top = BonvoyTheme.generalDimens.space_demi_xlarge,
                            bottom = BonvoyTheme.generalDimens.space_xlarge
                    ), horizontalAlignment = Alignment.CenterHorizontally
    ) {
        HorizontalPager(pagerState, beyondViewportPageCount = 2) { page ->
            val item = onboardingsMessages[page]
            Column(

                    horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(painterResource(item.icon), null)
                Text(
                        item.title, Text.Type.SUB_TITLE, Text.Size.MEDIUM, Modifier.padding(
                        top = BonvoyTheme.generalDimens.space_large,
                        bottom = BonvoyTheme.generalDimens.space_medium
                ),
                        textAlign = TextAlign.Center
                )
                Text(
                        item.subtitle, Text.Type.BODY, Text.Size.X_SMALL,
                        colorType = Text.ColorType.ALTERNATE,
                        textAlign = TextAlign.Center
                )

            }
        }
        CarouselIndicator(
                onboardingsMessages.size, onboardingsMessages.size, pagerState = pagerState,
                modifier = Modifier.padding(
                        top = BonvoyTheme.generalDimens.space_medium,
                        bottom = BonvoyTheme.generalDimens.space_large
                ), indicatorIcon = { selected ->
            Box(
                    Modifier
                            .size(if (selected) 5.dp else 4.dp)
                            .applyIf(!selected, elseBlock = {
                                background(BonvoyTheme.colors.iconBasic, RoundedCornerShape(50))
                            }) {
                                graphicsLayer { alpha = 0.7f }.background(
                                        BonvoyTheme.colors.actionSecondary,
                                        RoundedCornerShape(50)
                                )
                            }
            )
        }
        )
        PrimaryButton(
                label = stringResource(R.string.GET_STARTED), type = PrimaryButton.Type.SMALL
        ) { onGetStartedClicked() }
    }

}

@Preview
@Composable
private fun RewardsTileViewPreview() {
    BonvoyTheme {
        RewardsTileView(
                RewardsInfo(
                        null,
                        listOf(
                                AccountHubAwardsItem(
                                        "Free Night Awards",
                                        1,
                                        3,
                                        RewardsType.FNA,
                                        R.drawable.ic_reward_free_night_certificate_10,
                                        true
                                ), AccountHubAwardsItem(
                                "Nightly Upgrade Awards",
                                2,
                                6,
                                RewardsType.NUA,
                                R.drawable.ic_reward_nightly_upgrade_award_10,
                                true
                        )
                        ),
                        expiringRewardsCount = 5
                ),
                true,
                "GLR",
                {}, {}, {}, { _, _ -> }
        )
    }
}

@Preview
@Composable
private fun NoRewardsViewPreview() {
    BonvoyTheme {
        Box(Modifier.background(colors.contentBackground)) {
            RewardsOnboardingView(
                    listOf(
                            RewardsOnboardingMessage(
                                    icon = R.drawable.rewards_nua_10,
                                    title = R.string.ACCOUNT_REWARDS_ONBOARDING_EXPERIENCE_TITLE,
                                    subtitle = R.string.ACCOUNT_REWARDS_ONBOARDING_EXPERIENCE_SUBTITLE
                            ),
                            RewardsOnboardingMessage(
                                    icon = R.drawable.rewards_acb_10,
                                    title = R.string.ACCOUNT_REWARDS_ONBOARDING_COLLECT_TITLE,
                                    subtitle = R.string.ACCOUNT_REWARDS_ONBOARDING_COLLECT_SUBTITLE,
                            ),
                            RewardsOnboardingMessage(
                                    icon = R.drawable.ic_star_card_10,
                                    title = R.string.ACCOUNT_REWARDS_ONBOARDING_MAXIMIZE_TITLE,
                                    subtitle = R.string.ACCOUNT_REWARDS_ONBOARDING_MAXIMIZE_SUBTITLE,
                            )
                    )
            ) {}
        }
    }
}