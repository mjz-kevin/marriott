package com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.sub_menu.pets.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.CollapsibleHeaderLayout
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.composables.TextField
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.sub_menu.pets.viewmodel.AmbassadorElitePetsState
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.sub_menu.pets.viewmodel.AmbassadorElitePetsViewModel
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.sub_menu.pets.viewmodel.adapter_model.AmbassadorElitePetsItem
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.view.DropdownPreferenceSkeletonLoaderView
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.view.TextPreferenceSkeletonLoaderView

@Composable
fun AmbassadorElitePetsView(
        viewModel: AmbassadorElitePetsViewModel
) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())

    AmbassadorElitePetsViewContent(
            state,
            viewModel::onPetNameChanged,
            viewModel::onPetTypeChanged,
            viewModel::onPetTravelOptionChanged,
            viewModel::onSaveClicked,
            viewModel::onBackClicked
    )
}

@Composable
fun AmbassadorElitePetsViewContent(
        state: AmbassadorElitePetsState,
        onPetNameChanged: (name: String, item: AmbassadorElitePetsItem) -> Unit,
        onPetTypeChanged: (index: Int, item: AmbassadorElitePetsItem) -> Unit,
        onPetTravelOptionChanged: (index: Int, item: AmbassadorElitePetsItem) -> Unit,
        onSaveClicked: () -> Unit,
        onUpClicked: () -> Unit
) {
    val context = LocalContext.current
    val maxNameLength = remember { context.resources.getInteger(R.integer.last_name_max_length) }

    CollapsibleHeaderLayout(
            stringResource(R.string.AMBASSADOR_ELITE_PREFERENCES_PETS_HEADER), onUpClicked
    ) {
        Column(
                Modifier
                        .fillMaxSize()
                        .background(BonvoyTheme.colors.contentBackground)
        ) {
            LazyColumn(
                    Modifier.weight(1f), contentPadding = PaddingValues(
                    horizontal = BonvoyTheme.generalDimens.space_xlarge,
                    vertical = BonvoyTheme.generalDimens.space_large
            ),
                    verticalArrangement = Arrangement.spacedBy(
                            BonvoyTheme.generalDimens.space_large
                    )
            ) {
                item {
                    Text(
                            stringResource(R.string.AMBASSADOR_ELITE_PREFERENCES_PETS_DESCRIPTION),
                            Text.Type.BODY,
                            Text.Size.MEDIUM,
                            modifier = Modifier.testTag("pageDescription")
                    )
                }
                if (state.isLoading) {
                    item {
                        AmbassadorElitePetsSkeletonLoaderView()
                    }
                } else {
                    items(state.pets) { item ->
                        Column(
                                modifier = Modifier.padding(
                                        bottom = BonvoyTheme.generalDimens.space_large
                                ),
                                verticalArrangement = Arrangement.spacedBy(
                                        BonvoyTheme.generalDimens.space_demi_xlarge
                                )
                        ) {
                            TextField(
                                    text = item.petName,
                                    onValueChange = {
                                        onPetNameChanged(
                                                it.take(maxNameLength), item
                                        )
                                    },
                                    error = item.errorMessage?.let { stringResource(it) },
                                    hint = item.petNameHint,
                                    modifier = Modifier.testTag("petNameField")
                            )
                            TextField(
                                    text = item.petTypes?.get(item.petTypeListSelection) ?: "",
                                    onValueChange = { },
                                    dropdownItems = item.petTypes,
                                    onDropdownItemSelected = { index, _ ->
                                        onPetTypeChanged(index, item)
                                    },
                                    type = TextField.Type.DROPDOWN,
                                    hint = item.petTypeHint,
                                    modifier = Modifier.testTag("petTypeField")
                            )
                            TextField(
                                    text = item.petOptions?.get(item.petTravelsWithYouListSelection)
                                            ?: "",
                                    onValueChange = {},
                                    dropdownItems = item.petOptions,
                                    onDropdownItemSelected = { index, _ ->
                                        onPetTravelOptionChanged(index, item)
                                    },
                                    type = TextField.Type.DROPDOWN,
                                    hint = stringResource(
                                            R.string.AMBASSADOR_ELITE_PREFERENCES_PET_TRAVELS_HINT
                                    ),
                                    modifier = Modifier.testTag("petTravelInfoField")
                            )
                        }
                    }
                }
            }
            Divider()
            PrimaryButton(
                    label = stringResource(R.string.AMBASSADOR_ELITE_PREFERENCES_PET_SAVE),
                    enabled = state.areAllInputsValid,
                    isLoading = state.isLoading,
                    loadingText = stringResource(
                            R.string.AMBASSADOR_ELITE_PREFERENCES_CHILD_ADD_SAVE
                    ),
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
}

@Composable
private fun AmbassadorElitePetsSkeletonLoaderView() {
    TextPreferenceSkeletonLoaderView(
            stringResource(R.string.AMBASSADOR_ELITE_PREFERENCES_PET_NAME_HINT, 1)
    )
    DropdownPreferenceSkeletonLoaderView(stringResource(R.string.AMBASSADOR_ELITE_PREFERENCES_PET_TYPE_HINT, 1))
    DropdownPreferenceSkeletonLoaderView(R.string.AMBASSADOR_ELITE_PREFERENCES_PET_TRAVELS_HINT)
    TextPreferenceSkeletonLoaderView(
            stringResource(R.string.AMBASSADOR_ELITE_PREFERENCES_PET_NAME_HINT, 2),
            modifier = Modifier.padding(top = BonvoyTheme.generalDimens.space_large)
    )
    DropdownPreferenceSkeletonLoaderView(stringResource(R.string.AMBASSADOR_ELITE_PREFERENCES_PET_TYPE_HINT, 2))
    DropdownPreferenceSkeletonLoaderView(R.string.AMBASSADOR_ELITE_PREFERENCES_PET_TRAVELS_HINT)
}

@Preview
@Composable
private fun AmbassadorElitePetsViewPreview() {
    BonvoyTheme {
        AmbassadorElitePetsViewContent(
                state = AmbassadorElitePetsState(), { _, _ -> }, { _, _ -> }, { _, _ -> }, {}, {})
    }
}

@Preview
@Composable
private fun AmbassadorElitePetsSkeletonLoaderViewPreview() {
    BonvoyTheme {
        AmbassadorElitePetsSkeletonLoaderView()
    }
}