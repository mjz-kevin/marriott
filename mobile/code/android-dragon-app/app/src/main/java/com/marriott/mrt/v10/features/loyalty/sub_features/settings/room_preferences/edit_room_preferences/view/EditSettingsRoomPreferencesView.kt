package com.marriott.mrt.v10.features.loyalty.sub_features.settings.room_preferences.edit_room_preferences.view

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Checkbox
import com.marriott.mrt.bonvoy_components.composables.CollapsibleHeaderLayout
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.RadioButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.room_preferences.edit_room_preferences.view_model.EditSettingsRoomPreferencesViewModel

@Composable
fun EditSettingsRoomPreferencesView(
        viewModel: EditSettingsRoomPreferencesViewModel
) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())

    EditSettingsRoomPreferencesViewContent(
            state.titleRes, state.list, state.selectedItem,
            { viewModel.onItemSelected(it) }, { viewModel.onBackClicked() })
}

@Composable
private fun EditSettingsRoomPreferencesViewContent(
        @StringRes title: Int,
        options: List<String>,
        selectedItem: String?,
        onItemSelected: (String?) -> Unit,
        onUpClicked: () -> Unit
) {
    CollapsibleHeaderLayout(stringResource(title), onUpClicked) {
        Column(
                Modifier
                        .fillMaxSize()
                        .background(BonvoyTheme.colors.contentBackground)) {
            if (options.size == 1) {
                val itemToSelect = if (selectedItem == null) options.first() else null

                Row(
                        Modifier
                                .clickable {
                                    onItemSelected(itemToSelect)
                                }
                                .padding(
                                        vertical = BonvoyTheme.generalDimens.space_demi_xlarge,
                                        horizontal = BonvoyTheme.generalDimens.space_xlarge
                                ),
                        verticalAlignment = Alignment.CenterVertically) {
                    Text(
                            options.first(), Text.Type.SUB_TITLE,
                            Text.Size.LARGE,
                            Modifier
                                    .padding(end = BonvoyTheme.generalDimens.space_large)
                                    .weight(1f)
                    )
                    Checkbox(checked = options.first() == selectedItem) {
                        onItemSelected(itemToSelect)
                    }
                }
            } else {
                LazyColumn(
                        Modifier
                                .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
                                .padding(top = BonvoyTheme.generalDimens.space_large)
                ) {
                    itemsIndexed(options) { index, item ->
                        RadioButton(
                                checked = selectedItem == item,
                                label = item,
                                textStyle = BonvoyTheme.textStyles.textButtonLarge,
                                modifier = Modifier.padding(vertical = BonvoyTheme.generalDimens.space_large)
                        ) {
                            onItemSelected(item)
                        }
                        if (index != options.lastIndex) {
                            Divider()
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun EditSettingsRoomPreferencesViewPreview() {
    EditSettingsRoomPreferencesViewContent(
            R.string.EDIT_ROOM_PREFERENCES_HOUSEKEEPING,
            listOf("Option 1", "Option 2", "Option 3"),
            null, {}, {}
    )
}