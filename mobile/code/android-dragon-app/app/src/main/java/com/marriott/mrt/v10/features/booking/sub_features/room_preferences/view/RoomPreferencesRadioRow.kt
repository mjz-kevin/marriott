package com.marriott.mrt.v10.features.booking.sub_features.room_preferences.view

import android.content.res.Configuration
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import androidx.compose.material3.RadioButton as MaterialRadioButton

@Composable
internal fun RoomPreferencesRadioRow(
    @StringRes labelResId: Int,
    @StringRes descriptionResId: Int,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isDividerVisible: Boolean,
    @StringRes secondaryDescriptionResId: Int? = null,
) {
    val colors = BonvoyTheme.colors
    val dimens = BonvoyTheme.generalDimens
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = dimens.space_medium),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
        ) {
            MaterialRadioButton(
                selected = isSelected,
                onClick = null,
                colors = RadioButtonDefaults.colors(
                    selectedColor = colors.actionBackground,
                    unselectedColor = colors.iconAlt,
                ),
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = dimens.space_medium),
            ) {
                Text(
                    text = stringResource(labelResId),
                    type = Text.Type.SUB_TITLE,
                    textSize = Text.Size.MEDIUM,
                )
                Text(
                    text = stringResource(descriptionResId),
                    type = Text.Type.BODY,
                    textSize = Text.Size.SMALL,
                    modifier = Modifier.padding(top = dimens.space_small),
                )
                secondaryDescriptionResId?.let { resId ->
                    Text(
                        text = stringResource(resId),
                        type = Text.Type.BODY,
                        textSize = Text.Size.X_SMALL,
                        modifier = Modifier.padding(top = dimens.space_small),
                    )
                }
            }
        }
        if (isDividerVisible) {
            Divider(Modifier.padding(top = dimens.space_large))
        }
    }
}

@MrtPreview
@Composable
private fun RoomPreferencesRadioRowPreview() {
    BonvoyTheme {
        Column(Modifier.background(BonvoyTheme.colors.contentBackground)) {
            RoomPreferencesRadioRow(
                labelResId = RoomPreferencesPreviewData.radioItem.labelResId,
                descriptionResId = RoomPreferencesPreviewData.radioItem.descriptionResId,
                isSelected = true,
                isDividerVisible = false,
                onClick = {},
            )
            RoomPreferencesRadioRow(
                labelResId = RoomPreferencesPreviewData.radioDeclineItem.labelResId,
                descriptionResId = RoomPreferencesPreviewData.radioDeclineItem.descriptionResId,
                secondaryDescriptionResId = RoomPreferencesPreviewData.radioDeclineItem.secondaryDescriptionResId,
                isSelected = false,
                isDividerVisible = true,
                onClick = {},
            )
        }
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun RoomPreferencesRadioRowPreviewDark() {
    RoomPreferencesRadioRowPreview()
}
