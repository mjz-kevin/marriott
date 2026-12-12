package com.marriott.mrt.v10.features.loyalty.account_hub.support.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.CollapsibleHeaderLayout
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.v10.features.loyalty.account_hub.adapter_model.AmbassadorConciergeAgentSupportHubItem
import com.marriott.mrt.v10.features.loyalty.account_hub.support.view_model.AccountHubSupportState
import com.marriott.mrt.v10.features.loyalty.account_hub.support.view_model.AccountHubSupportTileItem
import com.marriott.mrt.v10.features.loyalty.account_hub.support.view_model.AccountHubSupportTileItemTypes
import com.marriott.mrt.v10.features.loyalty.account_hub.support.view_model.AccountHubSupportViewModel
import com.marriott.mrt.v10.features.loyalty.account_hub.view.AmbassadorSupportView
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.AmbassadorSupportInfo

@Composable
fun AccountHubSupportView(viewModel: AccountHubSupportViewModel) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())

    AccountHubSupportViewContent(
            state, viewModel::onBackButtonClicked, viewModel::onSupportTileItemClicked,
            viewModel::makeConciergeAgentSupportRequest
    )
}

@Composable
fun AccountHubSupportViewContent(
        state: AccountHubSupportState, onUpClicked: () -> Unit,
        onSupportTileItemClicked: (AccountHubSupportTileItem) -> Unit,
        onConciergeAgentSupportRequest: (String) -> Unit
) {
    CollapsibleHeaderLayout(
            title = stringResource(id = R.string.REWARDS_MEMBER_SUPPORT),
            onLeftIconClicked = onUpClicked
    ) {
        Column(
                Modifier
                        .fillMaxSize()
                        .background(colors.contentBackground)
                        .padding(horizontal = generalDimens.space_xlarge)
        ) {
            LazyColumn(
                    modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                    contentPadding = PaddingValues(
                            top = generalDimens.space_large, bottom = generalDimens.space_medium
                    )
            ) {
                state.ambassadorSupportInfo?.let {
                    item {
                        Text(
                                R.string.AMBASSADOR_CONCIERGE_HEADER, Text.Type.OVERLINE,
                                Text.Size.MEDIUM,
                                Modifier.padding(bottom = generalDimens.space_large)
                                        .testTag("ambassadorServiceLabel")
                        )
                        AmbassadorSupportView(it) { _, emailOrNumber ->
                            onConciergeAgentSupportRequest(emailOrNumber)
                        }
                        Spacer(Modifier.height(generalDimens.space_large))
                    }
                }
                itemsIndexed(state.supportItems) { index, item ->
                    AccountHubSupportTileItemView(item, onSupportTileItemClicked)
                    if (index != state.supportItems.lastIndex) {
                        Divider()
                    }
                }
            }
        }
    }
}

@Preview
@Composable
fun AccountHubSupportViewPreview() {
    BonvoyTheme {
        AccountHubSupportViewContent(
                AccountHubSupportState(
                        AmbassadorSupportInfo(
                                AmbassadorConciergeAgentSupportHubItem(
                                        "Anytime Ambassador Team",
                                        "Available 24/7",
                                        null,
                                        "Call Toll-Free",
                                        "Email Us",
                                        "",
                                        "",
                                        true
                                ),
                                AmbassadorConciergeAgentSupportHubItem(
                                        "Tom Lewiston",
                                        "Personal Ambassador",
                                        "available 6AM - 10PM",
                                        "Call Toll-Free",
                                        "Email Us",
                                        "",
                                        "",
                                        true
                                )
                        ),
                        listOf(
                                AccountHubSupportTileItem(
                                        AccountHubSupportTileItemTypes.VISIT_HELP_CENTER,
                                        R.string.VISIT_HELP_CENTER_TEXT
                                ),
                                AccountHubSupportTileItem(
                                        AccountHubSupportTileItemTypes.FEEDBACK,
                                        R.string.SETTINGS_PAGE_GIVE_US_FEEDBACK
                                ),
                                AccountHubSupportTileItem(
                                        AccountHubSupportTileItemTypes.TITANIUM_SUPPORT,
                                        R.string.TITANIUM_SERVICE,
                                        "+1 999 236 2427",
                                        R.drawable.ic_call_10
                                )
                        ),
                ), {}, {}, {}
        )
    }
}