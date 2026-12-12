package com.marriott.mrt.v10.features.loyalty.sub_features.settings.earn_preferences.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.CollapsibleHeaderLayout
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.DropdownDialog
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.RadioButton
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoader
import com.marriott.mrt.bonvoy_components.composables.TextField
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.earn_preferences.view_model.EarnPreferencesState
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.earn_preferences.view_model.EarnPreferencesViewModel

@Composable
fun EarnPreferencesView(
        viewModel: EarnPreferencesViewModel
) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())
    EarnPreferencesViewContent(
            state = state, onUpClicked = viewModel::onBackClicked,
            onClickPointsRadioButton = viewModel::onClickPointsRadioButton,
            onClickMilesRadioButton = viewModel::onClickMilesRadioButton,
            onAirLineSelected = { viewModel.selectedAirline(it) },
            onFrequentFlyerNumberUpdated = viewModel::onFreqFlyNumberUpdated,
            onSaveClicked = viewModel::onSavePrefClicked
    )
}

@Composable
private fun EarnPreferencesViewContent(
        state: EarnPreferencesState,
        onUpClicked: () -> Unit,
        onClickPointsRadioButton: () -> Unit,
        onClickMilesRadioButton: () -> Unit,
        onAirLineSelected: (Int?) -> Unit,
        onFrequentFlyerNumberUpdated: (String) -> Unit,
        onSaveClicked: () -> Unit
) {
    val focusRequester = remember { FocusRequester() }
    var showAirlinePicker by remember { mutableStateOf(false) }

    Box(Modifier.fillMaxSize()) {
        CollapsibleHeaderLayout(
                stringResource(R.string.PROFILE_HEADER_EARN_PREFERENCES), onLeftIconClicked = onUpClicked
        ) {
            Column(Modifier.background(BonvoyTheme.colors.contentBackground)) {
                Column(
                        Modifier
                                .weight(1f)
                                .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
                ) {
                    if (state.displaySkeletonLoader) {
                        (0..1).forEachIndexed { index, item ->
                            SkeletonLoader(
                                    Modifier
                                            .padding(top = BonvoyTheme.generalDimens.space_large)
                                            .fillMaxWidth(0.69f)
                                            .height(BonvoyTheme.generalDimens.space_demi_xlarge)
                                            .clip(RoundedCornerShape(100))
                            )
                            if (index < 1) {
                                SkeletonLoader(
                                        Modifier
                                                .padding(
                                                        top = BonvoyTheme.generalDimens.space_large
                                                )
                                                .fillMaxWidth()
                                                .height(BonvoyTheme.generalDimens.border_width_thin)
                                )
                            }
                        }
                    } else {
                        if (state.hpCurrencyLabel != null) {
                            RadioButton(
                                    checked = state.isPointsCurrencySelected,
                                    label = state.hpCurrencyLabel,
                                    textStyle = BonvoyTheme.textStyles.textButtonLarge,
                                    modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = BonvoyTheme.generalDimens.space_large)
                                            .defaultMinSize(
                                                    minHeight = BonvoyTheme.generalDimens.space_demi_xlarge
                                            ).testTag("pointsRadioButton")
                            ) {
                                onClickPointsRadioButton()
                            }
                            Divider()
                            RadioButton(
                                    checked = state.isMilesCurrencySelected,
                                    label = state.miCurrencyLabel,
                                    textStyle = BonvoyTheme.textStyles.textButtonLarge,
                                    modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = BonvoyTheme.generalDimens.space_large)
                                            .defaultMinSize(
                                                    minHeight = BonvoyTheme.generalDimens.space_demi_xlarge
                                            ).testTag("milesRadioButton")
                            ) {
                                onClickMilesRadioButton()
                            }
                        }
                        if (state.displayMilesEntryFields) {
                            TextField(
                                    text = state.selectedAirline ?: "",
                                    onValueChange = {},
                                    hint = stringResource(R.string.EDIT_PARTNER_PROGRAM_NAME),
                                    type = TextField.Type.DROPDOWN,
                                    modifier = Modifier.clickable { showAirlinePicker = true }.testTag("airlineDropDown"),
                                    onDropdownIconSelected = { showAirlinePicker = true },
                                    error = state.milesAirlinesEmptyErrorMsg
                            )
                            TextField(
                                    text = state.freqFlyNumber ?: "",
                                    onValueChange = { onFrequentFlyerNumberUpdated(it) },
                                    modifier = Modifier
                                            .focusRequester(focusRequester)
                                            .padding(
                                                    top = BonvoyTheme.generalDimens.space_demi_xlarge
                                            ).testTag("frequentFlyerDropDown"),
                                    hint = stringResource(R.string.EDIT_PARTNER_PROGRAM_NUMBER),
                                    error = state.milesFeqFlyEmptyErrorMsg
                            )
                        }
                    }
                }
                Divider()
                PrimaryButton(
                        label = stringResource(R.string.GENERAL_SAVE_BUTTON),
                        isLoading = state.isSaveButtonLoading,
                        enabled = !state.displaySkeletonLoader,
                        loadingText = stringResource(R.string.GENERAL_SAVING_BUTTON),
                        modifier = Modifier
                                .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
                                .padding(
                                        top = BonvoyTheme.generalDimens.space_large,
                                        bottom = BonvoyTheme.generalDimens.space_demi_xlarge
                                ).testTag("saveButton")
                ) {
                    onSaveClicked()
                }
            }
        }
        if (showAirlinePicker) {
            DropdownDialog(
                    title = R.string.EDIT_PARTNER_PROGRAM_NAME,
                    dropDownList = state.airLineNameList ?: emptyList()
            ) {
                showAirlinePicker = false
                onAirLineSelected(it)
                if (it != null) {
                    focusRequester.requestFocus()
                }
            }
        }
    }
}

@Preview
@Composable
private fun EarnPreferencesViewPreview() {
    EarnPreferencesViewContent(
            EarnPreferencesState(),
            {},
            {},
            {},
            {},
            {},
            {}
    )
}