package com.marriott.mrt.v10.features.booking.sub_features.room_sub_preferences.view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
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
import com.marriott.mrt.bonvoy_components.composables.RadioButton
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.textStyles
import com.marriott.mrt.v10.features.booking.sub_features.room_sub_preferences.view_model.RoomSubPreferencesState
import com.marriott.mrt.v10.features.booking.sub_features.room_sub_preferences.view_model.RoomSubPreferencesViewModel

@Composable
fun RoomSubPreferencesView(viewModel: RoomSubPreferencesViewModel) {
    val state by viewModel.viewState.observeAsState(initial = viewModel.buildInitialState())

    RoomSubPreferencesViewContent(state = state, onBackClicked = viewModel::onBackClicked)
}

@Composable
fun RoomSubPreferencesViewContent(state: RoomSubPreferencesState, onBackClicked: () -> Unit) {
    CollapsibleHeaderLayout(
            title = stringResource(id = state.titleRes ?: R.string.EDIT_ROOM_PREFERENCES_TITLE),
            onLeftIconClicked = { onBackClicked() }) {
        LazyColumn(
                Modifier
                        .fillMaxSize()
                        .padding(horizontal = generalDimens.space_xlarge)
                        .padding(top = generalDimens.space_large)
        ) {
            itemsIndexed(state.subPreferencesList) { index, item ->
                RadioButton(
                        checked = item.selected,
                        label = item.label,
                        enabled = item.isEnabled,
                        textStyle = textStyles.textButtonLarge,
                        modifier = Modifier
                                .padding(generalDimens.space_large)
                                .defaultMinSize(minHeight = generalDimens.space_demi_xlarge)
                                .testTag("radioButton")
                ) {
                    item.onTileSelected()
                }
                if (index != state.subPreferencesList.lastIndex) {
                    Divider()
                }
            }
        }
    }
}

@Preview
@Composable
fun RoomSubPreferencesViewPreview() {
    BonvoyTheme {
        Column(Modifier.fillMaxSize()) {
            RoomSubPreferencesViewContent(state = RoomSubPreferencesState(), {})
        }
    }
}