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
import androidx.compose.ui.graphics.ColorFilter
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
import com.marriott.mrt.v10.core.util.RewardLevelTypes.findRewardLevelComposeColorByCode
import com.marriott.mrt.v10.features.loyalty.account_hub.rewards_hub.viewModel.RewardsInfoDialogState
import com.marriott.mrt.v10.features.loyalty.account_hub.rewards_hub.viewModel.RewardsInfoDialogViewModel

@Composable
fun RewardsInfoDialogView(viewModel: RewardsInfoDialogViewModel) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())
    RewardsInfoDialogViewContent(
        state,
        viewModel::onBookFreeNightsPressed,
        viewModel::onBackPressed
    )
}

@Composable
fun RewardsInfoDialogViewContent(
    state: RewardsInfoDialogState,
    onBookFreeNightsPressed: () -> Unit,
    onUpClicked: () -> Unit
) {
    BottomSheet(onDismiss = onUpClicked) {
        Column(
            Modifier
                .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
                .padding(bottom = BonvoyTheme.generalDimens.space_xlarge),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            state.icon?.let {
                Image(
                    painter = painterResource(it),
                    contentDescription = null,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("rewardsDialogImage"),
                    colorFilter = ColorFilter.tint(state.rewardLevelCode.findRewardLevelComposeColorByCode())
                )
            }
            Text(
                text = state.title ?: "",
                type = Text.Type.TITLE,
                textSize = Text.Size.SMALL,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .padding(
                        top = BonvoyTheme.generalDimens.space_medium,
                        bottom = BonvoyTheme.generalDimens.space_large
                    )
                    .testTag("rewardsDialogTitle")
            )
            Text(
                text = state.subtitle ?: "",
                type = Text.Type.BODY,
                textSize = Text.Size.MEDIUM,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("rewardsDialogSubTitle")
            )
            Divider(
                Modifier.padding(
                    top = BonvoyTheme.generalDimens.space_xlarge,
                    bottom = BonvoyTheme.generalDimens.space_large
                )
            )
            Text(
                text = state.howToRedeemTitle.toStringOrEmpty(),
                type = Text.Type.SUB_TITLE,
                textSize = Text.Size.SMALL,
                modifier = Modifier
                    .align(Alignment.Start)
                    .testTag("howToRedeemTitle")
            )
            Text(
                text = state.howToRedeemBody.toStringOrEmpty(),
                type = Text.Type.BODY,
                textSize = Text.Size.SMALL,
                modifier = Modifier
                    .padding(
                        top = BonvoyTheme.generalDimens.space_medium,
                        bottom = BonvoyTheme.generalDimens.space_xlarge
                    )
                    .testTag("howToRedeemDescription")
            )
            Text(
                text = state.noteText.orEmpty(),
                type = Text.Type.BODY,
                textSize = Text.Size.X_SMALL,
                colorType = Text.ColorType.ALTERNATE,
                modifier = Modifier.testTag("noteText")
            )
            state.buttonText?.let {
                PrimaryButton(
                    label = stringResource(it),
                    modifier = Modifier
                        .padding(
                            top = BonvoyTheme.generalDimens.space_demi_xlarge
                        )
                        .testTag("primaryCTA")
                ) {
                    onBookFreeNightsPressed()
                }
            }
        }
    }
}

@Composable
private fun Int?.toStringOrEmpty(): String = this?.let {
    stringResource(it)
} ?: ""

@Preview
@Composable
private fun RewardsInfoDialogViewPreview() {
    BonvoyTheme {
        RewardsInfoDialogViewContent(
            RewardsInfoDialogState(
                R.drawable.ic_suite_night_awards_10,
                "MRD",
                "Test Title",
                "Test Subtitle",
                R.string.REWARDS_HOW_TO_REDEEM,
                R.string.REWARDS_FNA_HOW_TO_REDEEM_BODY,
                stringResource(R.string.REWARDS_FNA_NOTE, "25,000"),
                R.string.REWARDS_FNA_BOOK_REDEEM_NOW,
                true
            ),
            {},
            {}
        )
    }
}