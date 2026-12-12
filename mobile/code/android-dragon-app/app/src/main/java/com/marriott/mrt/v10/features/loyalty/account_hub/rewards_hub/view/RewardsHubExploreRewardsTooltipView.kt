package com.marriott.mrt.v10.features.loyalty.account_hub.rewards_hub.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.BottomSheet
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.v10.features.loyalty.account_hub.rewards_hub.viewModel.RewardsHubExploreRewardsTooltipState
import com.marriott.mrt.v10.features.loyalty.account_hub.rewards_hub.viewModel.RewardsHubExploreRewardsTooltipViewModel

@Composable
fun RewardsHubExploreRewardsTooltipView(viewModel: RewardsHubExploreRewardsTooltipViewModel) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())
    RewardsHubExploreRewardsTooltipViewContent(
            state,
            viewModel::clickOnExploreRewardsButton,
            viewModel::dismissTooltip
    )
}

@Composable
fun RewardsHubExploreRewardsTooltipViewContent(
        state: RewardsHubExploreRewardsTooltipState,
        onExploreRewardsClicked: () -> Unit,
        onUpClicked: () -> Unit
) {
    BottomSheet(onDismiss = onUpClicked) {
        Column(
                Modifier
                        .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
                        .padding(bottom = BonvoyTheme.generalDimens.space_xlarge),
                horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                    painterResource(state.exploreRewardsIcon), null,
                    Modifier.size(100.dp).testTag("tooltipIcon")
            )
            Text(
                    stringResource(state.exploreRewardsTitleText), Text.Type.TITLE, Text.Size.SMALL,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(
                            top = BonvoyTheme.generalDimens.space_medium,
                            bottom = BonvoyTheme.generalDimens.space_large
                    ).testTag("toolTipAwardTitle")
            )
            Text(
                    stringResource(state.exploreRewardsSubTitleText), Text.Type.BODY,
                    Text.Size.MEDIUM, textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("toolTipAwardsDescription")
            )
            if (!state.isGiftCard) {
                Divider(
                        Modifier.padding(
                                top = BonvoyTheme.generalDimens.space_xlarge,
                                bottom = BonvoyTheme.generalDimens.space_large
                        )
                )
                Text(
                        stringResource(state.exploreRewardsHowToEarnHeaderText),
                        Text.Type.SUB_TITLE,
                        Text.Size.SMALL,
                        Modifier.align(Alignment.Start)
                                .testTag("howToSectionTitle")
                )
                Text(
                        stringResource(state.exploreRewardsHowToEarnText), Text.Type.BODY,
                        Text.Size.SMALL,
                        Modifier.padding(
                                top = BonvoyTheme.generalDimens.space_medium,
                                bottom = BonvoyTheme.generalDimens.space_xlarge
                        ).testTag("howToSectionDescription")
                )
            }
            PrimaryButton(
                    label = stringResource(state.exploreRewardsButtonText),
                    modifier = Modifier.padding(
                            top = BonvoyTheme.generalDimens.space_demi_xlarge
                    ).testTag("tooltipCTA")
            ) {
                onExploreRewardsClicked()
            }
        }
    }
}

@Preview
@Composable
private fun RewardsHubExploreRewardsTooltipViewPreview() {
    BonvoyTheme {
        RewardsHubExploreRewardsTooltipViewContent(
                RewardsHubExploreRewardsTooltipState(
                        R.drawable.rewards_fna_10,
                        R.string.ACCOUNT_TAB_REWARDS_FREE_NIGHT_AWARDS_TITLE,
                        R.string.ACCOUNT_TAB_REWARDS_FREE_NIGHT_AWARDS_SUB_TITLE,
                        R.string.ACCOUNT_TAB_REWARDS_FREE_NIGHT_AWARDS_HOW_TO_EARN_DESC,
                        R.string.ACCOUNT_TAB_REWARDS_HUB_TOOLTIP_HOW_TO_EARN_TITLE,
                        R.string.LEARN_MORE,
                        false
                ), {}, {}
        )
    }
}