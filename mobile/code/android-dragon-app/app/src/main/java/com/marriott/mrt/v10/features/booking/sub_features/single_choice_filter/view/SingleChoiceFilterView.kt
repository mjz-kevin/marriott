package com.marriott.mrt.v10.features.booking.sub_features.single_choice_filter.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.BottomSheet
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.RadioButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.textStyles
import com.marriott.mrt.v10.features.booking.sub_features.single_choice_filter.view.adapter_model.SingleChoiceFilterRadioTileItem
import com.marriott.mrt.v10.features.booking.sub_features.single_choice_filter.view_model.SingleChoiceFilterState
import com.marriott.mrt.v10.features.booking.sub_features.single_choice_filter.view_model.SingleChoiceFilterViewModel

@Composable
fun SingleChoiceFilterView(viewModel: SingleChoiceFilterViewModel) {
    val state by viewModel.viewState.observeAsState(initial = viewModel.buildInitialState())

    SingleChoiceFilterViewContent(
            state = state,
            onBackClicked = viewModel::onBackClicked,
            onApplyClicked = viewModel::onApplyClicked
    )
}

@Composable
fun SingleChoiceFilterViewContent(
        state: SingleChoiceFilterState, onBackClicked: () -> Unit, onApplyClicked: () -> Unit
) {
    BottomSheet(modifier = Modifier, onDismiss = { onBackClicked() }) {
        Text(
                text = stringResource(id = R.string.PROPERTY_SEARCH_SORT_RESULTS_TITLE),
                type = Text.Type.TITLE,
                textSize = Text.Size.SMALL,
                modifier = Modifier
                        .padding(horizontal = generalDimens.space_xlarge)
                        .padding(top = 12.dp, bottom = 20.dp)
                        .align(Alignment.Start)
        )
        LazyColumn(
                modifier = Modifier
                        .fillMaxWidth()
                        .background(BonvoyTheme.colors.contentBackground),
                contentPadding = PaddingValues(
                        top = generalDimens.space_demi_xlarge,
                        bottom = generalDimens.space_xlarge,
                        start = generalDimens.space_xlarge,
                        end = generalDimens.space_xlarge
                ),
                verticalArrangement = Arrangement.spacedBy(42.dp),
                horizontalAlignment = Alignment.Start
        ) {
            items(state.choiceItems) { choiceItem ->
                RadioButton(
                        checked = choiceItem.buttonSelected,
                        label = choiceItem.label,
                        textStyle = textStyles.textSubTitleLarge
                ) {
                    choiceItem.onRadioSelected()
                }
            }
        }
        Divider(Modifier.padding(top = generalDimens.space_demi_xlarge, bottom = generalDimens.space_large))
        PrimaryButton(
                modifier = Modifier
                        .padding(horizontal = generalDimens.space_xlarge)
                        .padding(bottom = generalDimens.space_demi_xlarge),
                enabled = !state.isButtonLoading,
                label = stringResource(id = R.string.APPLY_3_0),
                loadingText = stringResource(id = R.string.GENERAL_LOADING_BUTTON),
                isLoading = state.isButtonLoading
        ) {
            onApplyClicked()
        }
    }
}

@Preview
@Composable
fun SingleChoiceFilterViewPreview() {
    BonvoyTheme {
        Column {
            SingleChoiceFilterViewContent(state = SingleChoiceFilterState(
                    choiceItems = listOf(
                            SingleChoiceFilterRadioTileItem(
                                    0, "Lowest Price", "Lowest Price".hashCode(), false, false, {})
                    )
            ), {}, {})
        }
    }
}