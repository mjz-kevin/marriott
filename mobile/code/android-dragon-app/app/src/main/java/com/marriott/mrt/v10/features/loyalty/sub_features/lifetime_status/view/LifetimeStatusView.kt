package com.marriott.mrt.v10.features.loyalty.sub_features.lifetime_status.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.CollapsibleHeaderLayout
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.ListLink
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.bonvoy_components.theme.RawLoyaltyColors
import com.marriott.mrt.v10.core.util.RewardLevelTypes.LevelType
import com.marriott.mrt.v10.features.loyalty.sub_features.lifetime_status.view_model.LifetimeStatusViewModel
import com.marriott.mrt.v10.features.loyalty.sub_features.lifetime_status.view_model.LifetimeStatusViewState
import kotlin.math.max

@Composable
fun LifetimeStatusView(viewModel: LifetimeStatusViewModel) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())
    LifetimeStatusViewContent(
            state, viewModel::onGotItThanksClicked, viewModel::onShareClicked,
            viewModel::onBackClicked
    )
}

@Composable
private fun LifetimeStatusViewContent(
        state: LifetimeStatusViewState, onGotItClicked: () -> Unit, onShareClicked: () -> Unit,
        onUpClicked: () -> Unit
) {
    CollapsibleHeaderLayout(state.screenTitle, onLeftIconClicked = onUpClicked, rightActions = {
        Icon(
            painter = painterResource(R.drawable.ic_share_10),
            contentDescription = null,
            tint = BonvoyTheme.colors.iconAction,
            modifier = Modifier
                .clickable { onShareClicked() }
                .testTag("shareButton")
        )
    }) {
        Column(Modifier.background(BonvoyTheme.colors.contentBackground)) {
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).testTag("pageScroll")) {
                Column(
                        Modifier
                                .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
                                .padding(bottom = BonvoyTheme.generalDimens.space_demi_xlarge)
                ) {
                    if (state.isNextTierTextVisible) {
                        Text(
                                state.nextTierText,
                                Text.Type.BODY,
                                Text.Size.MEDIUM,
                                Modifier.padding(top = BonvoyTheme.generalDimens.space_xlarge)
                                        .testTag("nextTierStatus")
                        )
                    }
                    ProgressBar(
                            title = stringResource(R.string.NIGHTS_DETAIL_NIGHTS_STAYED),
                            progress = state.nightsStayed,
                            max = state.totalNights,
                            eliteLifetimeCode = state.eliteLifetimeCode,
                            modifier = Modifier.padding(
                                    top = BonvoyTheme.generalDimens.space_xlarge
                            )
                                    .testTag("progressBarCell1"),
                            showMax = state.isNightsLimitTextViewVisible
                    )
                    ProgressBar(
                            title = state.yearsProgressText?.let { stringResource(it) },
                            progress = state.currentLifeTimeYears,
                            max = state.totalYears,
                            eliteLifetimeCode = state.eliteLifetimeCode,
                            modifier = Modifier.padding(top = 26.dp)
                                    .testTag("progressBarCell2"),
                            showMax = state.isNightsLimitTextViewVisible
                    )
                }
                Column(
                        Modifier
                                .background(BonvoyTheme.colors.baseBackground)
                                .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
                                .padding(
                                        top = BonvoyTheme.generalDimens.space_demi_xlarge,
                                        bottom = BonvoyTheme.generalDimens.space_xlarge
                                )
                ) {
                    Text(
                            stringResource(R.string.ABOUT_LIFETIME_AWARDS_TITLE),
                            Text.Type.SUB_TITLE,
                            Text.Size.X_LARGE,
                            modifier = Modifier.padding(
                                    top = BonvoyTheme.generalDimens.space_medium
                            )
                    )
                    Text(
                            stringResource(R.string.ABOUT_LIFETIME_STATUS_TEXT),
                            Text.Type.BODY,
                            Text.Size.SMALL,
                            modifier = Modifier.padding(
                                    top = BonvoyTheme.generalDimens.space_medium
                            ).testTag("aboutLifetimeAwardsDescription")
                    )
                    Text(
                            stringResource(R.string.LIFETIME_MODAL_ACHIEVING_LIFETIME_STATUS),
                            Text.Type.SUB_TITLE,
                            Text.Size.LARGE,
                            modifier = Modifier.padding(
                                    top = BonvoyTheme.generalDimens.space_demi_xlarge
                            )
                    )
                    ListLink(
                            header1 = stringResource(R.string.LIFETIME_SILVER_ELITE),
                            body = stringResource(R.string.LIFETIME_SILVER_ELITE_CRITERIA),
                            startImage = {
                                Image(
                                        painterResource(R.drawable.ic_lifetime_silver_10), null,
                                        Modifier.size(20.dp)
                                )
                            },
                            horizontalDivider = true
                    )
                    ListLink(
                            header1 = stringResource(R.string.LIFETIME_GOLD_ELITE),
                            body = stringResource(R.string.LIFETIME_GOLD_ELITE_CRITERIA),
                            startImage = {
                                Image(
                                        painterResource(R.drawable.ic_lifetime_gold_10), null,
                                        Modifier.size(20.dp)
                                )
                            },
                            horizontalDivider = true
                    )
                    ListLink(
                            header1 = stringResource(R.string.LIFETIME_PLATINUM_ELITE),
                            body = stringResource(R.string.LIFETIME_PLATINUM_ELITE_CRITERIA),
                            startImage = {
                                Image(
                                        painterResource(R.drawable.ic_lifetime_platinum_10), null,
                                        Modifier.size(20.dp)
                                )
                            },
                            horizontalDivider = true
                    )

                    Text(
                            stringResource(R.string.YOUR_LIFETIME_STATISTICS),
                            Text.Type.SUB_TITLE,
                            Text.Size.LARGE,
                            modifier = Modifier.padding(
                                    top = BonvoyTheme.generalDimens.space_xlarge
                            )
                    )
                    Row(
                            Modifier
                                    .padding(top = BonvoyTheme.generalDimens.space_large)
                                    .fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                                stringResource(R.string.LIFETIME_MODAL_YEARS_SILVER_GOLD_PLATINUM),
                                Text.Type.BODY, Text.Size.SMALL
                        )
                        Text(
                                state.silverGoldPlatinumYears,
                                Text.Type.BODY, Text.Size.SMALL,
                                modifier = Modifier.testTag("silverGoldPlatinumYear")

                        )
                    }
                    Row(
                            Modifier
                                    .padding(top = BonvoyTheme.generalDimens.space_large)
                                    .fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                                stringResource(R.string.LIFETIME_MODAL_YEARS_GOLD_PLATINUM),
                                Text.Type.BODY, Text.Size.SMALL
                        )
                        Text(
                                state.goldPlatinumYears,
                                Text.Type.BODY, Text.Size.SMALL,
                                modifier = Modifier.testTag("goldPlatinumYear")
                        )
                    }
                    Row(
                            Modifier
                                    .padding(top = BonvoyTheme.generalDimens.space_large)
                                    .fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                                stringResource(R.string.LIFETIME_MODAL_YEARS_PLATINUM),
                                Text.Type.BODY, Text.Size.SMALL
                        )
                        Text(
                                state.platinumYears,
                                Text.Type.BODY, Text.Size.SMALL,
                                modifier = Modifier.testTag("platinumYear")

                        )
                    }
                }
            }
            Divider()
            PrimaryButton(
                    Modifier.padding(
                            horizontal = BonvoyTheme.generalDimens.space_xlarge,
                            vertical = BonvoyTheme.generalDimens.space_large
                    ).testTag("gotItButton"),
                    label = stringResource(R.string.GOT_IT_THANKS_EXCLAMATION)
            ) {
                onGotItClicked()
            }
        }
    }
}

@Composable
private fun ProgressBar(
        title: String?,
        progress: Int,
        max: Int,
        eliteLifetimeCode: String?,
        modifier: Modifier = Modifier,
        showMax: Boolean = true,
) {
    val gradient = when (eliteLifetimeCode) {
        LevelType.GOLD_LIFETIME_MEMBER -> Brush.horizontalGradient(
                listOf(
                        RawLoyaltyColors.gold_light, RawLoyaltyColors.gold_middle,
                        RawLoyaltyColors.gold_dark
                )
        )

        LevelType.PLATINUM_LIFETIME_MEMBER -> Brush.horizontalGradient(
                listOf(
                        RawLoyaltyColors.platinum_light, RawLoyaltyColors.platinum_middle,
                        RawLoyaltyColors.platinum_dark
                )
        )

        LevelType.TITANIUM_LIFETIME_ELITE_MEMBER -> Brush.horizontalGradient(
                listOf(
                        RawLoyaltyColors.titanium_light, RawLoyaltyColors.titanium_middle,
                        RawLoyaltyColors.titanium_dark
                )
        )

        else -> Brush.horizontalGradient(
                listOf(
                        RawLoyaltyColors.silver_light, RawLoyaltyColors.silver_middle,
                        RawLoyaltyColors.silver_dark
                )
        )
    }
    Column(modifier) {
        title?.let {
            Text(
                    title,
                    Text.Type.OVERLINE,
                    Text.Size.MEDIUM
            )
        }
        Box(
                Modifier
                        .padding(vertical = 5.dp)
                        .fillMaxWidth()
                        .height(8.dp)
        ) {
            Box(
                    Modifier
                            .fillMaxSize()
                            .background(
                                    BonvoyTheme.colors.progressBarGradient, RoundedCornerShape(4.dp)
                            ).testTag("progressBar")
            ) {
                Box(
                        Modifier
                                .fillMaxWidth(progress.toFloat() / max(max, 1))
                                .fillMaxHeight()
                                .background(gradient, RoundedCornerShape(4.dp))
                )
            }
        }
        Row(
                Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(progress.toString(), Text.Type.SUB_TITLE, Text.Size.X_LARGE,
                 modifier = Modifier.testTag("totalNights"))
            if (showMax) {
                Text(max.toString(), Text.Type.SUB_TITLE, Text.Size.SMALL,
                     modifier = Modifier.testTag("maxNights"))
            }
        }

    }
}

@Preview
@Composable
private fun ProgressBarPreview() {
    BonvoyTheme {
        ProgressBar(
                title = "Nights Stayed", progress = 33, max = 100,
                eliteLifetimeCode = LevelType.GOLD_LIFETIME_MEMBER
        )
    }
}

@MrtPreview
@Composable
private fun LifetimeStatusViewContentPreview() {
    BonvoyTheme {
        LifetimeStatusViewContent(LifetimeStatusViewState(
                "Lifetime Status",
                "Lifetime Silver Elite",
                isNextTierTextVisible = true,
                yearsProgressText = R.string.YEARS_AS_SILVER_ELITE_TITLE,
                eliteLifetimeCode = LevelType.SILVER_LIFETIME_MEMBER,
                nightsStayed = 133,
                totalNights = 250,
                currentLifeTimeYears = 1,
                totalYears = 5
        ), {}, {}, {})
    }
}