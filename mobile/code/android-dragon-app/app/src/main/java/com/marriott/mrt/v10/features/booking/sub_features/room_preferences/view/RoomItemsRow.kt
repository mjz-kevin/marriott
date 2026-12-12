package com.marriott.mrt.v10.features.booking.sub_features.room_preferences.view

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.bonvoy_components.theme.StaticButtonDimens
import com.marriott.mrt.v10.features.booking.sub_features.room_preferences.view_model.adapter_model.RoomPreferencesAllRoomsTileItem
import com.marriott.mrt.v10.features.booking.sub_features.room_preferences.view_model.adapter_model.RoomPreferencesRoomTileActions
import com.marriott.mrt.v10.features.booking.sub_features.room_preferences.view_model.adapter_model.RoomPreferencesRoomTileItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun RoomItemsRow(
    roomItems: List<GenericItem>,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = BonvoyTheme.generalDimens.space_small)
            .horizontalScroll(scrollState),
        horizontalArrangement = Arrangement.spacedBy(BonvoyTheme.generalDimens.space_large),
        verticalAlignment = Alignment.Top,
    ) {
        roomItems.forEach { item ->
            when (item) {
                is RoomPreferencesAllRoomsTileItem -> AllRoomsTileItem(
                    item = item,
                )

                is RoomPreferencesRoomTileItem -> RoomTileItem(item)
            }
        }
    }
}

@Composable
private fun AllRoomsTileItem(
    item: RoomPreferencesAllRoomsTileItem,
) {
    val isDisabled by item.isDisabled.observeAsState(initial = item.isDisabled.value ?: true)
    val buttonColorRes by item.buttonColorRes.observeAsState(
        initial = item.buttonColorRes.value ?: R.color.action_disabled,
    )
    val contentColor = BonvoyTheme.textStyles.textButtonSmallInverse.color
    val dimens = BonvoyTheme.generalDimens

    Button(
        onClick = item::onButtonClicked,
        shape = RoundedCornerShape(percent = 50),
        colors = ButtonDefaults.buttonColors(
            containerColor = colorResource(buttonColorRes),
            contentColor = contentColor,
        ),
        contentPadding = PaddingValues(
            horizontal = StaticButtonDimens.padding_button_small_start,
            vertical = StaticButtonDimens.padding_button_small_top,
        ),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(dimens.space_small),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (!isDisabled) {
                Icon(
                    painter = painterResource(R.drawable.ic_check_small_10),
                    contentDescription = null,
                    modifier = Modifier.size(dimens.chip_default_icon_size),
                    tint = contentColor,
                )
            }
            Text(
                text = R.string.PREFERENCES_ALL_ROOMS_TITLE,
                type = Text.Type.BUTTON,
                textSize = Text.Size.SMALL,
                colorType = Text.ColorType.INVERSE,
            )
        }
    }
}

@Composable
private fun RoomTileItem(item: RoomPreferencesRoomTileItem) {
    val isClickable by item.isClickable.observeAsState(initial = item.isClickable.value ?: false)
    val textColorRes by item.textColorRes.observeAsState(
        initial = item.textColorRes.value ?: R.color.action_disabled,
    )
    val indicatorColorRes by item.indicatorColorRes.observeAsState(
        initial = item.indicatorColorRes.value ?: R.color.content_background,
    )
    val textColor = colorResource(textColorRes)
    val indicatorColor = colorResource(indicatorColorRes)
    val actions = item.getItemActionCallback() as RoomPreferencesRoomTileActions

    Box(
        modifier = Modifier
            .width(IntrinsicSize.Max)
            .clickable(enabled = isClickable) {
                actions.onRoomTileClicked(item.roomNumber)
            }
            .padding(horizontal = BonvoyTheme.generalDimens.space_medium),
    ) {
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(
                    top = BonvoyTheme.generalDimens.space_large,
                    bottom = BonvoyTheme.generalDimens.space_demi_large +
                        BonvoyTheme.generalDimens.indicator_thickness,
                ),
        ) {
            Text(
                text = "${stringResource(R.string.MOBILE_KEY_ROOM)} ${item.roomNumber}",
                type = Text.Type.BUTTON,
                textSize = Text.Size.SMALL,
                colorType = Text.ColorType.CUSTOM(textColor),
            )
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(BonvoyTheme.generalDimens.indicator_thickness)
                .background(
                    color = indicatorColor,
                    shape = RoundedCornerShape(
                        topStart = BonvoyTheme.generalDimens.border_radius_xs,
                        topEnd = BonvoyTheme.generalDimens.border_radius_xs,
                        bottomStart = BonvoyTheme.generalDimens.border_radius_card_sharp,
                        bottomEnd = BonvoyTheme.generalDimens.border_radius_card_sharp,
                    ),
                ),
        )
    }
}

@MrtPreview
@Composable
private fun RoomItemsRowPreview() {
    BonvoyTheme {
        Column(Modifier.background(BonvoyTheme.colors.contentBackground)) {
            RoomItemsRow(
                roomItems = RoomPreferencesPreviewData.roomItemsAllRooms,
                modifier = Modifier.padding(horizontal = BonvoyTheme.generalDimens.space_xlarge),
            )
            RoomItemsRow(
                roomItems = RoomPreferencesPreviewData.roomItemsPerRoom,
                modifier = Modifier.padding(horizontal = BonvoyTheme.generalDimens.space_xlarge),
            )
        }
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun RoomItemsRowPreviewDark() {
    RoomItemsRowPreview()
}
