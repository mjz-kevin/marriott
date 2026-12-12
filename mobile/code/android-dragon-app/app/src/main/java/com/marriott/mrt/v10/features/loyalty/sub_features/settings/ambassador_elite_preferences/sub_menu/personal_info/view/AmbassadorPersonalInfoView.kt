package com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.sub_menu.personal_info.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import com.marriott.mrt.bonvoy_components.composables.ListLink
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.composables.TextField
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.sub_menu.personal_info.view_model.AmbassadorPersonalInfoViewModel
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.sub_menu.personal_info.view_model.AmbassadorPersonalInfoViewModel.Companion.INITIAL_OCCUPATION_SELECTION_INDEX
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.sub_menu.personal_info.view_model.PersonalInformationState
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.view.DropdownPreferenceSkeletonLoaderView
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.view.TextPreferenceSkeletonLoaderView

@Composable
fun AmbassadorPersonalInfoView(
        viewModel: AmbassadorPersonalInfoViewModel
) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())
    AmbassadorPersonalInfoViewContent(
            state = state, onPreferredNameChanged = viewModel::onFirstNameChanged,
            onOccupationSelected = viewModel::onOccupationSelected,
            onPartnerNameChanged = viewModel::onPartnerNameChanged,
            onChildrenClicked = viewModel::onChildrenClicked,
            onPetsClicked = viewModel::onPetsClicked,
            onSaveClicked = viewModel::onSaveClicked,
            onUpClicked = viewModel::onBackClicked
    )
}

@Composable
private fun AmbassadorPersonalInfoViewContent(
        state: PersonalInformationState,
        onPreferredNameChanged: (String) -> Unit,
        onOccupationSelected: (Int) -> Unit,
        onPartnerNameChanged: (String) -> Unit,
        onChildrenClicked: () -> Unit,
        onPetsClicked: () -> Unit,
        onSaveClicked: () -> Unit,
        onUpClicked: () -> Unit
) {
    val context = LocalContext.current
    val maxNameLength = remember { context.resources.getInteger(R.integer.last_name_max_length) }
    CollapsibleHeaderLayout(
            stringResource(R.string.AMBASSADOR_ELITE_PREFERENCES_PERSONAL_INFO_HEADER),
            onUpClicked
    ) {
        Column(
                Modifier
                        .fillMaxSize()
                        .background(BonvoyTheme.colors.contentBackground)
                        .verticalScroll(rememberScrollState())
        ) {
            Column(
                    Modifier
                            .weight(1f)
                            .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)) {
                Text(
                        stringResource(
                                R.string.AMBASSADOR_ELITE_PREFERENCES_PERSONAL_INFO_SUB_TITLE
                        ),
                        Text.Type.LABEL,
                        Text.Size.SMALL,
                        modifier = Modifier.testTag("subtitle")
                )
                if (state.isLoading) {
                    LoadingSkeleton()
                } else {
                    TextField(
                            state.preferredName ?: "",
                            onValueChange = { onPreferredNameChanged(it.take(maxNameLength)) },
                            hint = stringResource(
                                    R.string.AMBASSADOR_ELITE_PREFERENCES_PERSONAL_INFO_PREFERRED_NAME
                            ),
                            error = state.firstNameErrorMsg?.let { stringResource(it) },
                            inputType = TextField.InputType.TEXT_CAP_WORDS,
                            modifier = Modifier.testTag("nameField")
                    )
                    TextField(
                            text = state.occupationList.getOrNull(state.selectedOccupation ?: INITIAL_OCCUPATION_SELECTION_INDEX) ?: "",
                            onValueChange = {},
                            hint = stringResource(
                                    R.string.AMBASSADOR_ELITE_PREFERENCES_PERSONAL_INFO_INDUSTRY_AND_OCCUPATION
                            ),
                            type = TextField.Type.DROPDOWN,
                            dropdownItems = state.occupationList,
                            onDropdownItemSelected = { index, value ->
                                onOccupationSelected(index)
                            },
                            modifier = Modifier.padding(top = BonvoyTheme.generalDimens.space_large)
                                    .testTag("occupationField")
                    )
                    TextField(
                            text = state.partnerName ?: "",
                            onValueChange = { onPartnerNameChanged(it.take(maxNameLength)) },
                            hint = stringResource(
                                    R.string.AMBASSADOR_ELITE_PREFERENCES_PERSONAL_INFO_SPOUSE_AND_PARTNER_NAME
                            ),
                            error = state.partnerNameErrorMsg?.let { stringResource(it) },
                            inputType = TextField.InputType.TEXT_CAP_WORDS,
                            modifier = Modifier.padding(top = BonvoyTheme.generalDimens.space_large)
                                    .testTag("spouseField")
                    )
                    Text(
                            stringResource(R.string.ADDITIONAL_INFO_TITLE),
                            Text.Type.OVERLINE,
                            Text.Size.MEDIUM,
                            modifier = Modifier.padding(
                                    top = BonvoyTheme.generalDimens.space_demi_xlarge
                            ).testTag("additionalInfoLabel")
                    )
                    ListLink(
                            header1 = stringResource(
                                    R.string.AMBASSADOR_ELITE_PREFERENCES_PERSONAL_INFO_CHILDREN_TITLE
                            ),
                            body = state.additionalInfoChildrenSubText,
                            innerPadding = PaddingValues(vertical = BonvoyTheme.generalDimens.space_large),
                            onClick = onChildrenClicked,
                            modifier = Modifier.testTag("childrenLink")
                    )
                    Divider()
                    ListLink(
                            header1 = stringResource(
                                    R.string.AMBASSADOR_ELITE_PREFERENCES_PERSONAL_INFO_PETS
                            ),
                            body = state.additionalInfoPetsSubText,
                            innerPadding = PaddingValues(vertical = BonvoyTheme.generalDimens.space_large),
                            onClick = onPetsClicked,
                            modifier = Modifier.testTag("petsLink")
                    )
                }
            }
            Divider()
            PrimaryButton(
                    label = stringResource(R.string.GENERAL_SAVE_BUTTON),
                    isLoading = state.isSaveButtonLoading,
                    enabled = state.isPreferredNameInputValid,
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
}

@Composable
private fun LoadingSkeleton() {
    TextPreferenceSkeletonLoaderView(
            R.string.AMBASSADOR_ELITE_PREFERENCES_PERSONAL_INFO_PREFERRED_NAME)
    DropdownPreferenceSkeletonLoaderView(
            R.string.AMBASSADOR_ELITE_PREFERENCES_PERSONAL_INFO_INDUSTRY_AND_OCCUPATION)
    TextPreferenceSkeletonLoaderView(
            R.string.AMBASSADOR_ELITE_PREFERENCES_PERSONAL_INFO_SPOUSE_AND_PARTNER_NAME)
    Text(
            stringResource(
                    R.string.ADDITIONAL_INFO_TITLE
            ),
            Text.Type.OVERLINE,
            Text.Size.MEDIUM
    )
    ListLink(
            header1 = stringResource(
                    R.string.AMBASSADOR_ELITE_PREFERENCES_PERSONAL_INFO_CHILDREN_TITLE
            ),
            showBodySkeletonLoader = true,
            onClick = {},
            modifier = Modifier.padding(vertical = BonvoyTheme.generalDimens.space_large)
    )
    Divider()
    ListLink(
            header1 = stringResource(
                    R.string.AMBASSADOR_ELITE_PREFERENCES_PERSONAL_INFO_CHILDREN_TITLE
            ),
            showBodySkeletonLoader = true,
            onClick = {},
            modifier = Modifier.padding(top = BonvoyTheme.generalDimens.space_large)
    )
}

@Preview
@Composable
private fun AmbassadorPersonalInfoViewPreview() {
    BonvoyTheme {
        AmbassadorPersonalInfoViewContent(state = PersonalInformationState(), {}, {}, {}, {}, {}, {}, {})
    }
}