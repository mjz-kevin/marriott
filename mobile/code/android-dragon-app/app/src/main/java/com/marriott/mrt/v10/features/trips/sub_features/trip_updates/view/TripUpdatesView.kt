package com.marriott.mrt.v10.features.trips.sub_features.trip_updates.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Card
import com.marriott.mrt.bonvoy_components.composables.CollapsibleHeaderLayout
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.composables.TextButton
import com.marriott.mrt.bonvoy_components.extension.applyIf
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.brand.brandColor
import com.marriott.mrt.v10.core.persistence.models.trips.TripUpdateType
import com.marriott.mrt.v10.core.util.RewardLevelTypes.getHomeHeaderBackgroundComposeBrush
import com.marriott.mrt.v10.features.trips.sub_features.trip_updates.view_model.TripUpdateItem
import com.marriott.mrt.v10.features.trips.sub_features.trip_updates.view_model.TripUpdatesState
import com.marriott.mrt.v10.features.trips.sub_features.trip_updates.view_model.TripUpdatesViewModel

@Composable
fun TripUpdatesView(viewModel: TripUpdatesViewModel) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())
    TripUpdatesViewContent(
            state,
            viewModel::navigateBack,
            viewModel::onHotelMessagesClicked,
            viewModel::onTripUpdateClicked,
            { viewModel.refreshUpdates(true) })
}

@OptIn(ExperimentalMaterialApi::class)
@Composable
private fun TripUpdatesViewContent(
        state: TripUpdatesState,
        onUpClicked: () -> Unit,
        onHotelMessageClicked: () -> Unit,
        onTripUpdateClicked: (TripUpdateItem) -> Unit,
        onRefresh: () -> Unit
) {
    CollapsibleHeaderLayout(
            stringResource(R.string.TRIP_ALERTS_TITLE), onLeftIconClicked = onUpClicked
    ) {
        Column(
                Modifier
                        .fillMaxSize()
                        .background(BonvoyTheme.colors.contentBackground)
        ) {
            Row(
                    Modifier
                            .padding(
                                    top = BonvoyTheme.generalDimens.space_large,
                                    bottom = BonvoyTheme.generalDimens.space_demi_xlarge
                            )
                            .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge),
                    verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                        painterResource(R.drawable.ic_location_10), null,
                        colorFilter = state.brandCode?.let {
                            ColorFilter.tint(BonvoyTheme.brandColor(it).icon)
                        }, modifier = Modifier
                        .padding(
                                start = 3.dp, end = BonvoyTheme.generalDimens.space_medium
                        )
                        .size(15.dp)
                )
                Text(state.propertyName ?: "", Text.Type.BODY, Text.Size.MEDIUM)
            }
            if (state.isHotelMessagesVisible) {
                state.hotelMessages?.let {
                    androidx.compose.material3.Card(
                            modifier = Modifier
                                    .padding(
                                            horizontal = BonvoyTheme.generalDimens.space_xlarge
                                    )
                                    .padding(bottom = BonvoyTheme.generalDimens.space_large)
                                    .fillMaxWidth()
                                    .clickable {
                                        onHotelMessageClicked()
                                    },
                            colors = CardDefaults.cardColors(
                                    containerColor = BonvoyTheme.colors.tooltipContainer
                            )
                    ) {
                        Row(
                                modifier = Modifier
                                        .padding(
                                                horizontal = BonvoyTheme.generalDimens.space_large,
                                                vertical = BonvoyTheme.generalDimens.space_demi_large
                                        )
                                        .fillMaxWidth(),
                                verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                    painter = painterResource(R.drawable.ic_info_10),
                                    contentDescription = null,
                                    tint = BonvoyTheme.colors.iconAction,
                                    modifier = Modifier.requiredSize(
                                            BonvoyTheme.generalDimens.space_large
                                    )
                            )
                            Column(
                                    modifier = Modifier.padding(
                                            horizontal = BonvoyTheme.generalDimens.space_medium
                                    ),
                                    horizontalAlignment = Alignment.Start,
                                    verticalArrangement = Arrangement.Top
                            ) {
                                Text(
                                        text = stringResource(R.string.HOTEL_MESSAGES),
                                        type = Text.Type.LABEL,
                                        textSize = Text.Size.X_SMALL,
                                        colorType = Text.ColorType.ALTERNATE,
                                        textAlign = TextAlign.Start
                                )
                                Text(
                                        text = state.hotelMessages,
                                        type = Text.Type.BODY,
                                        textSize = Text.Size.X_SMALL,
                                        colorType = Text.ColorType.ALTERNATE,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Start,
                                        modifier = Modifier
                                                .padding(
                                                        top = BonvoyTheme.generalDimens.space_small
                                                )
                                )
                            }
                            Icon(
                                    painter = painterResource(
                                            R.drawable.ic_arrow_right_10
                                    ),
                                    contentDescription = null,
                                    modifier = Modifier.requiredSize(
                                            BonvoyTheme.generalDimens.space_large
                                    )
                            )
                        }
                    }
                }
            }
            val refreshState = rememberPullRefreshState(state.loading, onRefresh)
            Box(
                    Modifier
                            .pullRefresh(refreshState)
                            .weight(1f)
                            .background(
                                    if (state.listItems.isEmpty()) {
                                        BonvoyTheme.colors.baseBackground
                                    } else {
                                        BonvoyTheme.colors.contentBackground
                                    }
                            )
            ) {
                LazyColumn {
                    itemsIndexed(state.listItems) { index, item ->
                        TripUpdateItemView(item, onTripUpdateClicked)
                        if (index != state.listItems.lastIndex) {
                            Divider(
                                    Modifier.padding(
                                            horizontal = BonvoyTheme.generalDimens.space_xlarge
                                    )
                            )
                        }
                    }
                    if (state.listItems.isEmpty()) {
                        item {
                            Column(
                                    Modifier
                                            .fillMaxWidth()
                                            .padding(
                                                    horizontal = BonvoyTheme.generalDimens.space_xlarge
                                            ),
                                    horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Image(
                                        painterResource(R.drawable.ic_bell_10), null,
                                        Modifier.padding(
                                                top = BonvoyTheme.generalDimens.space_xxlarge
                                        ),
                                        colorFilter = ColorFilter.tint(
                                                BonvoyTheme.colors.iconDefault
                                        )
                                )
                                Text(
                                        R.string.TRIP_ALERTS_EMPTY_STATE_NO_UPDATES_TITLE,
                                        Text.Type.SUB_TITLE, Text.Size.MEDIUM,
                                        Modifier.padding(
                                                top = BonvoyTheme.generalDimens.space_large,
                                                bottom = BonvoyTheme.generalDimens.space_medium
                                        )
                                )
                                Text(
                                        R.string.TRIP_ALERTS_EMPTY_STATE_NO_UPDATES_SUBTITLE,
                                        Text.Type.BODY, Text.Size.X_SMALL
                                )
                            }
                        }
                    }
                }
                PullRefreshIndicator(
                        state.loading, refreshState, Modifier.align(Alignment.TopCenter)
                )
            }
        }
    }
}

@Composable
private fun TripUpdateItemView(item: TripUpdateItem, onTripUpdateClicked: (TripUpdateItem) -> Unit) {
    Row(
            Modifier
                    .clickable {
                        onTripUpdateClicked(item)
                    }
                    .padding(vertical = BonvoyTheme.generalDimens.space_large)
                    .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
    ) {
        Card(
                Card.Type.TYPE_10, Modifier.size(48.dp),
                onClick = { onTripUpdateClicked(item) },
                customShape = RoundedCornerShape(BonvoyTheme.generalDimens.border_radius_m)
        ) {
            Box(
                    Modifier
                            .applyIf(item.memberLevelType != null, {
                                background(BonvoyTheme.colors.cardBackground)
                            }) {
                                background(
                                        getHomeHeaderBackgroundComposeBrush(item.memberLevelType)
                                )
                            }
                            .padding(12.dp)
            ) {
                Image(
                        painterResource(item.iconRes), null, Modifier.align(Alignment.Center),
                        colorFilter = if (item.memberLevelType != null) {
                            ColorFilter.tint(BonvoyTheme.colors.iconDefaultInverse)
                        } else {
                            item.brandCode?.let {
                                ColorFilter.tint(BonvoyTheme.brandColor(it).icon)
                            } ?: ColorFilter.tint(BonvoyTheme.colors.iconDefault)
                        }
                )
            }
        }
        Column(
                Modifier
                        .weight(1f)
                        .padding(start = BonvoyTheme.generalDimens.space_large)
        ) {
            Row(
                    Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(item.title, Text.Type.SUB_TITLE, Text.Size.SMALL, maxLines = 1)
                if (!item.isRead) {
                    Box(
                            Modifier
                                    .size(10.dp)
                                    .background(
                                            BonvoyTheme.colors.messageBorderError,
                                            RoundedCornerShape(50)
                                    )
                    )
                }
            }
            Text(
                    item.description, Text.Type.BODY, Text.Size.X_SMALL,
                    colorType = Text.ColorType.ALTERNATE,
                    modifier = Modifier.padding(
                            top = BonvoyTheme.generalDimens.space_small,
                            bottom = BonvoyTheme.generalDimens.space_medium,
                            end = BonvoyTheme.generalDimens.space_large
                    )
            )
            item.buttonTitleRes?.let {
                TextButton(
                        stringResource(it), rightIcon = R.drawable.ic_forward_arrow_10,
                        padding = PaddingValues(
                                start = 0.dp, top = 0.dp, end = 4.dp, bottom = 4.dp
                        )
                ) {
                    onTripUpdateClicked(item)
                }
            }

        }
    }
}

@Preview
@Composable
private fun TripUpdatesViewContentPreview() {
    BonvoyTheme {
        TripUpdatesViewContent(
                TripUpdatesState(
                        "New York Marriott Marquis Hotel",
                        brandCode = "JW",
                        listItems = listOf(
                                TripUpdateItem(
                                        "A mobke Key Hotel",
                                        "Use your phone to access your room and other areas of the hotel during your stay.",
                                        R.drawable.ic_mobile_key_10,
                                        TripUpdateType.MOBILE_KEY,
                                        false,
                                        R.string.LEARN_MORE,
                                        brandCode = "JW",
                                        memberLevelType = ""
                                ),
                                TripUpdateItem(
                                        "A mobke Key Hotel",
                                        "Use your phone to access your room and other areas of the hotel during your stay.",
                                        R.drawable.ic_mobile_key_10,
                                        TripUpdateType.MOBILE_KEY,
                                        false,
                                        R.string.LEARN_MORE,
                                        brandCode = "JW",
                                        memberLevelType = ""
                                )
                        ),
                        isHotelMessagesVisible = true,
                        hotelMessages = "The hotel whirlpool in the Male locker room is currently out of order."
                ), {}, {}, {}, {})
    }
}