package com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.account_activity_cancelled.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import com.marriott.mrt.bonvoy_components.composables.CollapsibleHeaderLayout
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.account_activity_cancelled.view_model.AccountActivityCancelledRewardsState
import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.account_activity_cancelled.view_model.AccountActivityCancelledRewardsViewModel

@Composable
fun AccountActivityCancelledRewardsView(
        viewModel: AccountActivityCancelledRewardsViewModel
) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())
    AccountActivityCancelledRewardsViewContent(state, viewModel::navigateBack)
}

@Composable
private fun AccountActivityCancelledRewardsViewContent(
        state: AccountActivityCancelledRewardsState,
        onUpClicked: () -> Unit
) {
    CollapsibleHeaderLayout(state.title, onLeftIconClicked = onUpClicked, overline = state.date, ) {
        Column(
                Modifier
                        .fillMaxSize()
                        .background(BonvoyTheme.colors.contentBackground)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)) {
            Row(
                    Modifier
                            .fillMaxWidth()
                            .padding(top = BonvoyTheme.generalDimens.space_xlarge),
                    horizontalArrangement = Arrangement.SpaceBetween
            ) {
                state.description?.let {
                    Text(it, Text.Type.SUB_TITLE, Text.Size.LARGE, modifier = Modifier.testTag("pointsDescription"))
                }
                state.pointsEarnedOrAwardCount?.let {
                    Text(it, Text.Type.SUB_TITLE, Text.Size.LARGE, modifier = Modifier.testTag("pointsEarnedOrAwardsCount"))
                }
            }
            state.cancelledDate?.let {
                Text(
                        it, Text.Type.LABEL, Text.Size.SMALL,
                        Modifier
                                .align(Alignment.End)
                                .padding(top = BonvoyTheme.generalDimens.space_medium)
                                .testTag("cancelledDate")
                )
            }
            state.orderedDate?.let {
                Text(
                        it, Text.Type.LABEL, Text.Size.SMALL,
                        Modifier
                                .align(Alignment.End)
                                .padding(
                                        top = BonvoyTheme.generalDimens.space_small,
                                        bottom = BonvoyTheme.generalDimens.space_large
                                )
                                .testTag("orderedDate")
                )
            }
            Divider(Modifier.padding(top = BonvoyTheme.generalDimens.space_large))
        }
    }
}

@Preview
@Composable
private fun AccountActivityCancelledRewardsViewPreview() {
    BonvoyTheme {
        AccountActivityCancelledRewardsViewContent(AccountActivityCancelledRewardsState(
                title = "Test Title",
                date = "January 03, 2024",
                description = "Points Deducted",
                pointsEarnedOrAwardCount = "263,000",
                orderedDate = "January 03, 2024",
                cancelledDate = "January 03, 2024"
        ), {})
    }
}