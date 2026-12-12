package com.marriott.mrt.v10.features.booking.sub_features.eligible_awards.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.CollapsibleHeaderLayout
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.composables.TextButton
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.v10.features.booking.sub_features.eligible_awards.view.adapter_model.EligibleAwardTileItem
import com.marriott.mrt.v10.features.booking.sub_features.eligible_awards.view_model.EligibleAwardsState
import com.marriott.mrt.v10.features.booking.sub_features.eligible_awards.view_model.EligibleAwardsViewModel

@Composable
fun EligibleAwardsView(viewModel: EligibleAwardsViewModel) {
    val state by viewModel.viewState.observeAsState(initial = viewModel.buildInitialState())

    EligibleAwardsViewContent(
            state = state,
            onCloseClicked = viewModel::onDoneClicked,
            onAllAwardsClicked = viewModel::onAllAwardsClicked,
            onAwardClicked = viewModel::onAwardClicked,
            onDoneClicked = viewModel::onDoneClicked
    )
}

@Composable
fun EligibleAwardsViewContent(
        state: EligibleAwardsState,
        onCloseClicked: () -> Unit,
        onAllAwardsClicked: () -> Unit,
        onAwardClicked: (Int) -> Unit,
        onDoneClicked: () -> Unit
) {
    CollapsibleHeaderLayout(
            title = stringResource(R.string.REWARDS_FREE_NIGHT_AWARDS_ELIGIBLE_TITLE),
            onLeftIconClicked = onCloseClicked
    ) {
        Column(
                Modifier
                        .fillMaxSize()
        ) {
            LazyColumn(
                    modifier = Modifier
                            .weight(1f)
                            .background(colors.contentBackground)
                            .padding(horizontal = generalDimens.space_xlarge)
            ) {
                itemsIndexed(state.awardItems) { index, item ->
                    EligibleAwardTileItemView(
                            item = item, onAwardClicked = { onAwardClicked(index) })
                    if (index != state.awardItems.lastIndex) {
                        Divider()
                    }
                }
            }
            Divider(Modifier.padding(horizontal = generalDimens.space_xlarge))
            Text(
                    text = stringResource(R.string.REWARDS_FREE_NIGHT_AWARDS_INFO_FOOTER),
                    type = Text.Type.BODY,
                    textSize = Text.Size.X_SMALL,
                    colorType = Text.ColorType.ALTERNATE,
                    modifier = Modifier
                            .padding(
                                    top = generalDimens.space_large,
                                    bottom = generalDimens.space_demi_xlarge
                            )
                            .padding(horizontal = generalDimens.space_xlarge),
                    inlineEndIcon = {
                        Icon(
                                painter = painterResource(id = R.drawable.ic_info_10),
                                contentDescription = null,
                                tint = colors.actionDisabledAlternate,
                                modifier = Modifier.clickable {
                                    onAllAwardsClicked()
                                }
                        )
                    })
            Divider(Modifier.padding(bottom = generalDimens.space_large))
            PrimaryButton(
                    label = stringResource(id = R.string.DONE_BUTTON_TITLE),
                    loadingText = stringResource(id = R.string.GENERAL_SAVING_BUTTON),
                    isLoading = state.isSaveButtonLoading,
                    modifier = Modifier
                            .padding(bottom = generalDimens.space_demi_xlarge)
                            .padding(horizontal = generalDimens.space_xlarge)
            ) {
                onDoneClicked()
            }
        }
    }
}

@Composable
fun EligibleAwardTileItemView(item: EligibleAwardTileItem, onAwardClicked: () -> Unit) {
    Row(
            Modifier
                    .fillMaxWidth()
                    .padding(top = 22.dp),
            verticalAlignment = Alignment.Top
    ) {
        Icon(
                painter = painterResource(id = R.drawable.ic_free_night_certificates_10),
                item.tileDescription, tint = colors.iconDecorative
        )
        Column(
                Modifier
                        .fillMaxWidth()
                        .padding(start = generalDimens.space_large, top = 2.dp)
        ) {
            Text(
                    text = item.awardTitle,
                    type = Text.Type.SUB_TITLE,
                    textSize = Text.Size.MEDIUM
            )
            Text(
                    text = item.expiry,
                    type = Text.Type.BODY,
                    textSize = Text.Size.X_SMALL,
                    colorType = Text.ColorType.ALTERNATE,
                    modifier = Modifier.padding(top = generalDimens.space_large, end = 50.dp)
            )
            item.topOffPointsMessage?.let {
                Text(
                        text = it,
                        type = Text.Type.BODY,
                        textSize = Text.Size.X_SMALL,
                        colorType = Text.ColorType.ALTERNATE,
                        modifier = Modifier.padding(top = 6.dp, end = 50.dp)
                )
            }
            if (item.awardApplied) {
                Row(
                        modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = generalDimens.space_demi_large, bottom = 40.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.End

                ) {
                    Icon(
                            painter = painterResource(
                                    id = R.drawable.ic_check_small_10
                            ),
                            contentDescription = null,
                            tint = colors.iconActionSuccess
                    )
                    Text(
                            text = stringResource(
                                    id = R.string.REWARDS_FREE_NIGHT_AWARD_APPLIED_TEXT
                            ),
                            type = Text.Type.LABEL,
                            textSize = Text.Size.SMALL,
                            colorType = Text.ColorType.ALTERNATE,
                            maxLines = 2,
                            modifier = Modifier.padding(start = generalDimens.space_medium)
                    )
                    Spacer(Modifier.weight(1f))
                    TextButton(
                            label = stringResource(id = R.string.REWARDS_FREE_NIGHT_UNLINK_TEXT),
                            textDecoration = TextDecoration.Underline
                    ) {
                        onAwardClicked()
                    }
                }
            } else {
                PrimaryButton(
                        label = stringResource(id = R.string.REWARDS_FREE_NIGHT_AWARD_REDEEM),
                        type = PrimaryButton.Type.SMALL,
                        modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                        top = generalDimens.space_demi_large, bottom = 20.dp,
                                        end = 50.dp
                                )
                ) {
                    onAwardClicked()
                }
            }
        }
    }
}

@Preview
@Composable
fun EligibleAwardsViewPreview() {
    BonvoyTheme {
        Column(Modifier.fillMaxWidth()) {
            EligibleAwardsViewContent(state = EligibleAwardsState(
                    listOf(
                            EligibleAwardTileItem(
                                    "BAN Free Night Award 25k Pts", "Expires Oct 31, 2025", "1231",
                                    1231, "You need 500 points more", true
                            ),
                            EligibleAwardTileItem(
                                    "BAN Free Night Award 25k Pts", "Expires Oct 31, 2025", "1231",
                                    1231, "You need 500 points more", false
                            )

                    )
            ), {}, {}, {}, {})
        }
    }
}