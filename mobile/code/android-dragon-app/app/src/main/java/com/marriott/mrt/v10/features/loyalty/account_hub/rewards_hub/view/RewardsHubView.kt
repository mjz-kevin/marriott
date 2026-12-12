package com.marriott.mrt.v10.features.loyalty.account_hub.rewards_hub.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Card
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.SingleTitleCollapsibleHeaderLayout
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoader
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.extension.applyIf
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors
import com.marriott.mrt.v10.core.util.RewardLevelTypes.findRewardLevelComposeColorByCode
import com.marriott.mrt.v10.core.util.RewardLevelTypes.getAccountMemberGradient
import com.marriott.mrt.v10.features.loyalty.account_hub.rewards_hub.viewModel.RewardDetailTileItem
import com.marriott.mrt.v10.features.loyalty.account_hub.rewards_hub.viewModel.RewardsHubState
import com.marriott.mrt.v10.features.loyalty.account_hub.rewards_hub.viewModel.RewardsHubViewModel
import com.marriott.mrt.v10.features.loyalty.account_hub.rewards_hub.viewModel.adapter_model.RewardTypeToExplore

@Composable
fun RewardsHubView(viewModel: RewardsHubViewModel) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())
    RewardsHubViewContent(
            state,
            viewModel::refreshUserRewards,
            viewModel::onNoRewardsCTAClicked,
            viewModel::onRewardDetailTileItemClicked,
            viewModel::onRewardsTileItemClicked,
            viewModel::onBackClicked
    )
}

@OptIn(ExperimentalMaterialApi::class)
@Composable
private fun RewardsHubViewContent(
        state: RewardsHubState, onRefresh: () -> Unit,
        onNoRewardsCtaClicked: () -> Unit,
        onRewardClicked: (RewardDetailTileItem) -> Unit,
        onExploreRewardClicked: (RewardTypeToExplore) -> Unit,
        onUpClicked: () -> Unit
) {
    val brush = state.rewardsLevelType?.getAccountMemberGradient()
            ?: SolidColor(StaticBonvoyColors.neutral_30)
    SingleTitleCollapsibleHeaderLayout(
            stringResource(R.string.DATE_FILTER_TYPE_REWARDS),
            onLeftIconClicked = onUpClicked,
            backgroundBrush = brush
    ) {
        val refreshState = rememberPullRefreshState(state.isScreenLoading, onRefresh)
        Box(
                Modifier
                        .background(brush)
                        .pullRefresh(refreshState)
        ) {
            LazyColumn(
                    Modifier
                            .fillMaxSize()
                            .background(
                                    BonvoyTheme.colors.contentBackground,
                                    RoundedCornerShape(
                                            topStart = BonvoyTheme.generalDimens.border_radius_demi_xlarge,
                                            topEnd = BonvoyTheme.generalDimens.border_radius_demi_xlarge
                                    )
                            ).testTag("pageScroll"),
                    contentPadding = PaddingValues(BonvoyTheme.generalDimens.space_xlarge)
            ) {
                if (state.rewardSections == null) {
                    item { SkeletonView() }
                    return@LazyColumn
                }
                if (state.rewardSections.all { it.items.isEmpty() }) {
                    item {
                        NoRewardsView(state.isCoBrandUser) { onNoRewardsCtaClicked() }
                    }
                } else {
                    itemsIndexed(state.rewardSections) { index, section ->
                        Row(
                                Modifier.padding(
                                        bottom = BonvoyTheme.generalDimens.space_large
                                ),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(
                                        BonvoyTheme.generalDimens.space_medium
                                )
                        ) {
                            Text(
                                    stringResource(section.titleRes), Text.Type.SUB_TITLE,
                                    Text.Size.LARGE, modifier = Modifier.testTag("sectionTitle")
                            )
                            section.awardsCount?.let { count ->
                                Box(
                                        Modifier
                                                .size(22.dp)
                                                .background(
                                                        BonvoyTheme.colors.actionBackground,
                                                        RoundedCornerShape(50)
                                                )
                                ) {
                                    Text(
                                            count.toString(), Text.Type.BODY,
                                            Text.Size.X_SMALL,
                                            colorType = Text.ColorType.INVERSE,
                                            modifier = Modifier.align(Alignment.Center)
                                                    .testTag("sectionTitleCount")
                                    )
                                }
                            }
                        }
                        section.items.forEachIndexed { itemIndex, item ->
                            RewardsItem(
                                    item, state.rewardsLevelType,
                                    Modifier.applyIf(itemIndex != section.items.lastIndex) {
                                        padding(
                                                bottom = BonvoyTheme.generalDimens.space_medium
                                        )
                                    }
                            ) { onRewardClicked(item) }
                        }

                        if (section.items.isEmpty()) {
                            NoRewardsView(state.isCoBrandUser) { onNoRewardsCtaClicked() }
                        }

                        if (index != state.rewardSections.lastIndex) {
                            Divider(
                                    Modifier.padding(
                                            vertical = BonvoyTheme.generalDimens.space_large
                                    )
                            )
                        }
                    }
                }
                item {
                    Box(
                            Modifier
                                    .padding(vertical = BonvoyTheme.generalDimens.space_xlarge)
                                    .requiredWidth(LocalConfiguration.current.screenWidthDp.dp)
                                    .height(BonvoyTheme.generalDimens.space_medium)
                                    .background(BonvoyTheme.colors.baseBackground)
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                                stringResource(R.string.ACCOUNT_TAB_MARRIOTT_BONVOY_REWARDS_TITLE),
                                Text.Type.SUB_TITLE, Text.Size.LARGE,
                                Modifier.padding(
                                        bottom = BonvoyTheme.generalDimens.space_demi_xlarge
                                )
                        )
                        Column(
                                verticalArrangement = Arrangement.spacedBy(
                                        BonvoyTheme.generalDimens.space_large
                                )
                        ) {
                            Row(
                                    Modifier.height(IntrinsicSize.Min),
                                    horizontalArrangement = Arrangement.spacedBy(
                                            BonvoyTheme.generalDimens.space_large
                                    )
                            ) {
                                ExploreRewardsTile(
                                        RewardTypeToExplore.FREE_NIGHT_AWARDS,
                                        onExploreRewardClicked
                                )
                                ExploreRewardsTile(
                                        RewardTypeToExplore.NIGHTLY_UPGRADE_AWARDS,
                                        onExploreRewardClicked
                                )
                            }
                            Row(
                                    Modifier.height(IntrinsicSize.Min),
                                    horizontalArrangement = Arrangement.spacedBy(
                                            BonvoyTheme.generalDimens.space_large
                                    )
                            ) {
                                ExploreRewardsTile(
                                        RewardTypeToExplore.ANNUAL_CHOICE_BENEFIT,
                                        onExploreRewardClicked
                                )
                                ExploreRewardsTile(
                                        RewardTypeToExplore.MARRIOTT_GIFT_CARDS,
                                        onExploreRewardClicked
                                )
                            }
                        }
                    }
                }
            }
            PullRefreshIndicator(
                    state.isScreenLoading, refreshState, Modifier.align(Alignment.TopCenter)
            )
        }
    }
}

@Composable
fun NoRewardsView(isCoBrandUser: Boolean, onClick: (() -> Unit)?) {
    Card(Card.Type.TYPE_8) {
        Column(
                Modifier
                        .background(BonvoyTheme.colors.contentBackground)
                        .padding(BonvoyTheme.generalDimens.space_large),
                horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                    painterResource(R.drawable.ic_fna_10), null,
                    tint = BonvoyTheme.colors.iconDefault,
                    modifier = Modifier.padding(bottom = BonvoyTheme.generalDimens.space_large)
                            .testTag("noRewardsIcon")
            )
            Text(stringResource(R.string.NO_REWARDS_TITLE), Text.Type.SUB_TITLE, Text.Size.MEDIUM)
            Text(
                    stringResource(
                            if (isCoBrandUser) {
                                R.string.NO_REWARDS_HAS_CO_BRAND_CARD_BODY
                            } else {
                                R.string.NO_REWARDS_NO_CO_BRAND_CARD_BODY
                            }
                    ), Text.Type.BODY, Text.Size.SMALL, textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = BonvoyTheme.generalDimens.space_medium)
                            .testTag("noRewardsDescription")
            )
            onClick?.let {
                PrimaryButton(
                        label = stringResource(
                                if (isCoBrandUser) {
                                    R.string.NO_ACTIVE_REWARDS_HAS_CO_BRAND_CARD_CTA
                                } else {
                                    R.string.NO_ACTIVE_REWARDS_NO_CO_BRAND_CARD_CTA
                                }
                        ), modifier = Modifier
                        .padding(top = BonvoyTheme.generalDimens.space_large)
                        .testTag("learnMoreButton"),
                        type = PrimaryButton.Type.SMALL,
                        onClick = it
                )
            }
        }
    }
}

@Composable
private fun RewardsItem(
        item: RewardDetailTileItem, rewardsLevelType: String?, modifier: Modifier = Modifier,
        onClick: () -> Unit
) {
    Card(Card.Type.TYPE_1, modifier.height(80.dp), onClick = onClick) {
        Row(
                Modifier
                        .background(BonvoyTheme.colors.contentBackground)
                        .padding(BonvoyTheme.generalDimens.space_large)
                        .fillMaxSize(),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                    Modifier
                            .size(48.dp)
                            .background(
                                    BonvoyTheme.colors.baseBackground,
                                    RoundedCornerShape(BonvoyTheme.generalDimens.border_radius_m)
                            )
                            .padding(12.dp)
            ) {
                Image(
                        painterResource(item.rewardTypeIcon), null,
                        colorFilter = ColorFilter.tint(
                                rewardsLevelType.findRewardLevelComposeColorByCode()
                        ), modifier = Modifier.testTag("rewardTypeIcon")
                )
            }
            Column(
                    Modifier.padding(start = BonvoyTheme.generalDimens.space_large),
                    verticalArrangement = Arrangement.spacedBy(
                            BonvoyTheme.generalDimens.space_small
                    )
            ) {
                Text(item.rewardName, Text.Type.SUB_TITLE, Text.Size.SMALL, maxLines = 1, modifier = Modifier.testTag("rewardName"))
                Row {
                    if (item.isExpiring) {
                        Icon(
                                painterResource(R.drawable.ic_warning_10), null,
                                Modifier.padding(end = 2.dp).testTag("warningIcon")
                        )
                    }
                    val color =
                            if (item.isExpiring) BonvoyTheme.colors.attentionText else BonvoyTheme.colors.actionDisabledAlternate
                    Text(
                            item.expiryMessage, Text.Type.BODY, Text.Size.X_SMALL,
                            colorType = Text.ColorType.CUSTOM(color),
                            modifier = Modifier.testTag("rewardsExpiryDate")
                    )
                }
            }
        }
    }
}

@Composable
private fun RowScope.ExploreRewardsTile(
        type: RewardTypeToExplore, onClick: (RewardTypeToExplore) -> Unit
) {
    val (image, title) = when (type) {
        RewardTypeToExplore.FREE_NIGHT_AWARDS -> Pair(
                R.drawable.rewards_fna_10, R.string.ACCOUNT_TAB_REWARDS_FREE_NIGHT_AWARDS_TITLE
        )

        RewardTypeToExplore.NIGHTLY_UPGRADE_AWARDS -> Pair(
                R.drawable.rewards_nua_10, R.string.ACCOUNT_TAB_REWARDS_NIGHTLY_UPGRADE_AWARDS_TITLE
        )

        RewardTypeToExplore.ANNUAL_CHOICE_BENEFIT -> Pair(
                R.drawable.rewards_acb_10, R.string.ACCOUNT_TAB_REWARDS_ANNUAL_CHOICE_BENEFIT_TITLE
        )

        RewardTypeToExplore.MARRIOTT_GIFT_CARDS -> Pair(
                R.drawable.rewards_card_gift_10,
                R.string.ACCOUNT_TAB_REWARDS_MARRIOTT_GIFT_CARDS_TITLE
        )
    }

    Card(Card.Type.TYPE_10, Modifier.weight(1f), onClick = { onClick(type) }) {
        Column(
                Modifier
                        .fillMaxSize()
                        .background(BonvoyTheme.colors.cardBackground)
                        .padding(BonvoyTheme.generalDimens.space_medium),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Top
        ) {
            Image(
                    painterResource(image), null,
                    Modifier
                            .padding(BonvoyTheme.generalDimens.space_large)
                            .size(BonvoyTheme.generalDimens.space_xxlarge)
                            .testTag("marriottRewardsCardIcon")
            )
            Text(
                    stringResource(title), Text.Type.SUB_TITLE, Text.Size.SMALL, Modifier
                    .padding(
                            horizontal = 5.dp
                    )
                    .padding(
                            bottom = BonvoyTheme.generalDimens.space_large
                    ).testTag("marriottRewardsCardName")
                    , textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun SkeletonView() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        SkeletonLoader(
                Modifier
                        .padding(top = BonvoyTheme.generalDimens.space_xlarge)
                        .size(BonvoyTheme.generalDimens.space_demi_xlarge)
        )
        SkeletonLoader(
                Modifier
                        .padding(BonvoyTheme.generalDimens.space_medium)
                        .size(
                                BonvoyTheme.generalDimens.space_xxxlarge,
                                BonvoyTheme.generalDimens.space_demi_xlarge
                        )
        )
        SkeletonLoader(
                Modifier
                        .fillMaxWidth()
                        .height(BonvoyTheme.generalDimens.space_xxlarge)
        )
        SkeletonLoader(
                Modifier
                        .padding(vertical = BonvoyTheme.generalDimens.space_xlarge)
                        .width(BonvoyTheme.generalDimens.space_xxxlarge)
                        .height(BonvoyTheme.generalDimens.space_xlarge)
                        .clip(RoundedCornerShape(50))
        )
        Box(
                Modifier
                        .requiredWidth(LocalConfiguration.current.screenWidthDp.dp)
                        .height(BonvoyTheme.generalDimens.space_medium)
                        .background(BonvoyTheme.colors.baseBackground)
        )
        SkeletonLoader(
                Modifier
                        .padding(
                                vertical = BonvoyTheme.generalDimens.space_xlarge,
                                horizontal = BonvoyTheme.generalDimens.space_xlarge
                        )
                        .fillMaxWidth()
                        .height(BonvoyTheme.generalDimens.space_large)
        )
        Row(
                horizontalArrangement = Arrangement.spacedBy(BonvoyTheme.generalDimens.space_large)
        ) {
            SkeletonRectangle()
            SkeletonRectangle()
        }
        Row(
                Modifier
                        .padding(top = BonvoyTheme.generalDimens.space_demi_xlarge),
                horizontalArrangement = Arrangement.spacedBy(BonvoyTheme.generalDimens.space_large)
        ) {
            SkeletonRectangle()
            SkeletonRectangle()
        }
    }
}

@Composable
private fun RowScope.SkeletonRectangle() {
    SkeletonLoader(
            Modifier
                    .weight(1f)
                    .height(180.dp)
                    .clip(RoundedCornerShape(BonvoyTheme.generalDimens.border_radius_card_default))
    )
}

@Preview
@Composable
private fun RewardsHubViewContentPreview() {
    BonvoyTheme {
        RewardsHubViewContent(RewardsHubState(), {}, {}, {}, {}, {})
    }
}

@Preview
@Composable
private fun NoRewardsViewPreviewWithAction() {
    BonvoyTheme {
        NoRewardsView(true) { }
    }
}

@Preview
@Composable
private fun NoRewardsViewPreviewWithoutAction() {
    BonvoyTheme {
        NoRewardsView(true, null)
    }
}