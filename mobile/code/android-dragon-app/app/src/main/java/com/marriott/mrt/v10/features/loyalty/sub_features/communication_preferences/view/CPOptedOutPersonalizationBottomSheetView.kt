package com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.view

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.BottomSheet
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.ListSwitch
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.viewmodel.CPOptedOutPersonalizationState
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.viewmodel.CPOptedOutPersonalizationViewModel

@Composable
fun CPOptedOutPersonalizationBottomSheetView(
        viewModel: CPOptedOutPersonalizationViewModel
) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())

    CPOptedOutPersonalizationBottomSheetViewContent(
            state,
            onOptOut = viewModel::onOptedOutPersonalizationSwitchChange,
            save = viewModel::saveOptedOutPersonalizationConsentToggle,
            onClose = viewModel::onCloseClicked
    )
}

@Composable
fun CPOptedOutPersonalizationBottomSheetViewContent(
        state: CPOptedOutPersonalizationState,
        onOptOut: (checked: Boolean) -> Unit,
        save: () -> Unit,
        onClose: () -> Unit
) {
    BackHandler {
        onClose()
    }
    BottomSheet(
            onDismiss = onClose
    ) {
        Column(
                Modifier
                        .fillMaxWidth()
                        .background(BonvoyTheme.colors.contentBackground)
                        .padding(
                                top = BonvoyTheme.generalDimens.space_demi_xlarge,
                                bottom = BonvoyTheme.generalDimens.space_large
                        )

        ) {
            Column(Modifier.padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)) {
                Text(
                        stringResource(
                                R.string.COMMUNICATION_PREFERENCES_SHARE_YOUR_PREFERENCE_TITLE
                        ),
                        Text.Type.TITLE,
                        Text.Size.SMALL
                )
                Text(
                        stringResource(
                                R.string.COMMUNICATION_PREFERENCES_SHARE_YOUR_PREFERENCE_DESCRIPTION
                        ),
                        Text.Type.BODY,
                        Text.Size.MEDIUM,
                        modifier = Modifier.padding(
                                top = BonvoyTheme.generalDimens.space_large,
                                bottom = BonvoyTheme.generalDimens.space_xlarge
                        ).testTag("preferenceDescription")
                )
                ListSwitch(
                        state.isOptedOut,
                        title = stringResource(
                                R.string.COMMUNICATION_PREFERENCES_TOGGLE_OPTED_OUT_PERSONALISATION_TITLE
                        ),
                        body = stringResource(
                                R.string.COMMUNICATION_PREFERENCES_SHARE_YOUR_PREFERENCE_TOGGLE_DESCRIPTION
                        ),
                        onCheckedChange = onOptOut,
                        modifier = Modifier.padding(bottom = BonvoyTheme.generalDimens.space_xlarge)
                                .testTag("stayExperienceSwitch")
                )
            }
            Divider()
            PrimaryButton(
                    label = stringResource(R.string.GENERAL_SAVE_BUTTON),
                    loadingText = stringResource(R.string.GENERAL_SAVING_BUTTON),
                    isLoading = state.isLoading,
                    modifier = Modifier
                            .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
                            .padding(top = BonvoyTheme.generalDimens.space_large)
                            .testTag("saveButton"),
                    onClick = save
            )
        }
    }
}

@Preview
@Composable
private fun CPOptedOutPersonalizationBottomSheetViewPreview() {
    BonvoyTheme {
        CPOptedOutPersonalizationBottomSheetViewContent(
                CPOptedOutPersonalizationState(
                        false, ""
                ),
                {}, {}, {}
        )
    }
}