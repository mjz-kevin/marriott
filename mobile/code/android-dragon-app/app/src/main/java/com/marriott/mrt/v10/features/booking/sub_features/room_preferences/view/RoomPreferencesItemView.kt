package com.marriott.mrt.v10.features.booking.sub_features.room_preferences.view

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.booking.sub_features.room_preferences.view_model.RoomPreferencesIntent
import com.marriott.mrt.v10.features.booking.sub_features.room_preferences.view_model.RoomPreferencesUiItem

@Composable
internal fun RoomPreferencesItemView(
    item: RoomPreferencesUiItem,
    processIntent: (RoomPreferencesIntent) -> Unit,
) {
    when (item) {
        is RoomPreferencesUiItem.ToggleItem -> {
            RoomPreferencesToggleRow(
                title = stringResource(item.labelResId),
                checked = item.isChecked,
                iconResId = item.iconResId,
                onToggle = {
                    processIntent(
                        RoomPreferencesIntent.OnToggleChanged(
                            labelResId = item.labelResId,
                            isChecked = !item.isChecked,
                        ),
                    )
                },
            )
        }

        is RoomPreferencesUiItem.PickerItem -> {
            RoomPreferencesPickerRow(
                label = stringResource(item.labelResId),
                body = item.bodyText,
                onClick = {
                    processIntent(
                        RoomPreferencesIntent.OnPickerClicked(
                            labelResId = item.labelResId,
                            bodyText = item.bodyText,
                        ),
                    )
                },
                modifier = Modifier.testTag("roomPreferencesPicker_${item.id}"),
            )
        }

        is RoomPreferencesUiItem.CheckboxItem -> {
            RoomPreferencesCheckboxRow(
                label = stringResource(item.labelResId),
                checked = item.isChecked,
                enabled = item.isEnabled,
                iconResId = item.iconResId,
                onClick = {
                    processIntent(
                        RoomPreferencesIntent.OnCheckboxClicked(
                            labelResId = item.labelResId,
                            isChecked = !item.isChecked,
                        ),
                    )
                },
            )
        }

        is RoomPreferencesUiItem.RadioItem -> {
            RoomPreferencesRadioRow(
                labelResId = item.labelResId,
                descriptionResId = item.descriptionResId,
                secondaryDescriptionResId = item.secondaryDescriptionResId,
                isSelected = item.isSelected,
                isDividerVisible = item.isDividerVisible,
                onClick = {
                    processIntent(RoomPreferencesIntent.OnHousekeepingSelected(item.labelResId))
                },
            )
        }

        is RoomPreferencesUiItem.ShortStayMessageItem -> {
            RoomPreferencesShortStayMessageRow(messageResId = item.messageResId)
        }
    }
}

@MrtPreview
@Composable
private fun RoomPreferencesAllItemsPreview() {
    BonvoyTheme {
        Column(
            Modifier
                .background(BonvoyTheme.colors.contentBackground)
                .padding(BonvoyTheme.generalDimens.space_large),
        ) {
            RoomPreferencesItemView(item = RoomPreferencesPreviewData.shortStayMessageItem, processIntent = {})
            RoomPreferencesItemView(item = RoomPreferencesPreviewData.toggleItem, processIntent = {})
            RoomPreferencesItemView(item = RoomPreferencesPreviewData.pickerItem, processIntent = {})
            RoomPreferencesItemView(item = RoomPreferencesPreviewData.checkboxItem, processIntent = {})
            RoomPreferencesItemView(item = RoomPreferencesPreviewData.radioItem, processIntent = {})
        }
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun RoomPreferencesAllItemsPreviewDark() {
    RoomPreferencesAllItemsPreview()
}
