package com.marriott.mrt.v10.features.booking.sub_features.room_details.view

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.rememberNestedScrollInteropConnection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.core.BaseComposeUI
import com.marriott.mrt.bonvoy_components.extension.linkifyPhoneNumbers
import com.marriott.mrt.bonvoy_components.extension.noRippleClickable
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.booking.sub_features.room_details.view_model.RoomDetailsIntent
import com.marriott.mrt.v10.features.booking.sub_features.room_details.view_model.RoomDetailsState
import com.marriott.mrt.v10.features.booking.sub_features.room_details.view_model.RoomDetailsUiItem

object RoomDetailsUI : BaseComposeUI<RoomDetailsState, RoomDetailsIntent>() {
    @Composable
    override fun BuildUI(
        state: RoomDetailsState,
        processIntent: (RoomDetailsIntent) -> Unit
    ) {
        Column(
            modifier = Modifier
                .nestedScroll(rememberNestedScrollInteropConnection())
                .fillMaxSize()
                .clip(
                    shape = RoundedCornerShape(
                        topStart = generalDimens.border_radius_demi_xlarge,
                        topEnd = generalDimens.border_radius_demi_xlarge
                    )
                )
                .background(colors.contentBackground)
        ) {
            RoomDetailsHeader(
                onCloseClicked = { processIntent(RoomDetailsIntent.NavigateBack) },
            )
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = generalDimens.space_xlarge)
            ) {
                itemsIndexed(
                    items = state.roomDetailsItems,
                    key = { index, item -> (item as? RoomDetailsUiItem.Feature)?.id ?: index },
                    contentType = { _, item -> item.contentType },
                ) { index, item ->
                    RoomDetailsItem(
                        item = item,
                        processIntent = processIntent,
                    )
                    if (index != state.roomDetailsItems.lastIndex) {
                        HorizontalDivider(
                            thickness = generalDimens.divider_height,
                            color = colors.divider,
                        )
                    }
                }
            }
        }
    }
}

private val RoomDetailsUiItem.contentType: String
    get() = when (this) {
        is RoomDetailsUiItem.Header -> "header"
        is RoomDetailsUiItem.Feature -> "feature"
        RoomDetailsUiItem.Skeleton -> "skeleton"
    }

@Composable
private fun RoomDetailsHeader(onCloseClicked: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
        ) {
            Box(
                Modifier
                    .padding(top = generalDimens.space_medium)
                    .size(47.dp, 4.dp)
                    .align(Alignment.TopCenter)
                    .background(colors.iconAlt, RoundedCornerShape(2.dp))
            )
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .align(Alignment.CenterStart)
                    .clickable(onClick = onCloseClicked)
                    .padding(horizontal = generalDimens.space_xlarge),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_close_10),
                    contentDescription = stringResource(R.string.CLOSE_ADA),
                    tint = colors.iconDefault,
                )
            }
        }
        Text(
            text = stringResource(R.string.ROOM_DETAILS_HEADER),
            type = Text.Type.TITLE,
            textSize = Text.Size.SMALL,
            maxLines = 2,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = generalDimens.space_xlarge),
        )
    }
}

@Composable
private fun RoomDetailsItem(
    item: RoomDetailsUiItem,
    processIntent: (RoomDetailsIntent) -> Unit,
) {
    when (item) {
        is RoomDetailsUiItem.Header -> RoomDetailsHeaderItem(item)
        is RoomDetailsUiItem.Feature -> RoomDetailsExpandableItem(
            item = item,
            onClick = { processIntent(RoomDetailsIntent.ToggleFeatureExpanded(item.id)) },
        )

        RoomDetailsUiItem.Skeleton -> RoomDetailsSkeletonView()
    }
}

@Composable
private fun RoomDetailsHeaderItem(item: RoomDetailsUiItem.Header) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = generalDimens.space_demi_xlarge)
    ) {
        Text(
            text = item.hotelName,
            type = Text.Type.OVERLINE,
            textSize = Text.Size.MEDIUM,
            modifier = Modifier.padding(top = generalDimens.space_large),
        )
        item.hotelInfoTextTitle?.let {
            Text(
                text = it,
                type = Text.Type.SUB_TITLE,
                textSize = Text.Size.LARGE,
                modifier = Modifier.padding(top = generalDimens.space_large),
            )
        }
        item.hotelInfoTextDescription?.let {
            Text(
                text = it,
                type = Text.Type.BODY,
                textSize = Text.Size.SMALL,
                modifier = Modifier.padding(top = generalDimens.space_medium),
            )
        }
    }
}

@Composable
private fun RoomDetailsExpandableItem(
    item: RoomDetailsUiItem.Feature,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = generalDimens.space_demi_xlarge)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .noRippleClickable(onClick = onClick),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = item.title,
                type = Text.Type.SUB_TITLE,
                textSize = Text.Size.LARGE,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = generalDimens.space_demi_xlarge),
            )
            Icon(
                painter = painterResource(
                    if (item.isExpanded) R.drawable.ic_button_minus_10 else R.drawable.ic_button_plus_10
                ),
                contentDescription = null,
                tint = colors.iconDefault,
            )
        }

        AnimatedVisibility(
            visible = item.isExpanded,
        ) {
            Column(modifier = Modifier.padding(top = generalDimens.space_medium)) {
                item.details.forEach { detail ->
                    RoomDetailsBulletItem(detail)
                }
            }
        }
        Spacer(modifier = Modifier.height(generalDimens.space_demi_xlarge))
    }
}

@Composable
private fun RoomDetailsBulletItem(text: String) {
    val context = LocalContext.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = generalDimens.space_medium)
    ) {
        Text(
            text = R.string.GENERAL_SYMBOL_BULLET,
            type = Text.Type.BODY,
            textSize = Text.Size.SMALL,
            modifier = Modifier.padding(start = generalDimens.space_medium),
        )
        Text(
            text = text.linkifyPhoneNumbers(context),
            type = Text.Type.BODY,
            textSize = Text.Size.SMALL,
            modifier = Modifier
                .weight(1f)
                .padding(start = generalDimens.space_large),
        )
    }
}

@MrtPreview
@Composable
private fun RoomDetailsPreview() {
    BonvoyTheme {
        RoomDetailsUI.BuildUI(
            state = RoomDetailsState(
                roomDetailsItems = listOf(
                    RoomDetailsUiItem.Header(
                        hotelName = "The London EDITION",
                        hotelInfoTextTitle = "Deluxe Guest Room",
                    ),
                    RoomDetailsUiItem.Feature(
                        id = "room-overview",
                        title = "Room Overview",
                        details = listOf(
                            "Phones: 2",
                            "Maximum occupancy: 2",
                        ),
                    ),
                )
            ),
            processIntent = {},
        )
    }
}
