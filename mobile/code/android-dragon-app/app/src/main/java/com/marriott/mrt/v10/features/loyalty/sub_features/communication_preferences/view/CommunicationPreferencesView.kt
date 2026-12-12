package com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.CollapsibleHeaderLayout
import com.marriott.mrt.bonvoy_components.composables.Dialog
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.ListLink
import com.marriott.mrt.bonvoy_components.composables.ListSwitch
import com.marriott.mrt.bonvoy_components.composables.SingleChoiceDialog
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoaderText
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.extension.applyIf
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.core.extensions.DialogSelection
import com.marriott.mrt.core.extensions.openApplicationNotificationSettings
import com.marriott.mrt.v10.core.persistence.models.user.UserCommunicationPreferencesLanguageModel
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.viewmodel.CommunicationPreferencesSwitchItem
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.viewmodel.CommunicationPreferencesViewModel
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.viewmodel.CommunicationPreferencesViewState

@Composable
fun CommunicationPreferencesView(
        viewModel: CommunicationPreferencesViewModel
) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())
    CommunicationPreferencesViewContent(
            state,
            onCommunicationPreferenceChanged = { checked, item ->
                viewModel.onCommunicationPreferencesSwitchChange(checked, item)
            },
            onDisableTripNotifications = viewModel::disableTripNotifications,
            onResetTripNotifications = viewModel::resetTripsNotificationToggle,
            onDismissNavigateToAppSettingsDialog = viewModel::dismissNavigateToAppSettingsDialog,
            onLanguageSelected = viewModel::onUserSelectedNewPreferredLanguage,
            onUpClicked = viewModel::onBackButtonClicked
    )
}

@Composable
private fun CommunicationPreferencesViewContent(
        state: CommunicationPreferencesViewState,
        onCommunicationPreferenceChanged: (checked: Boolean, item: CommunicationPreferencesSwitchItem) -> Unit,
        onDisableTripNotifications: () -> Unit,
        onResetTripNotifications: () -> Unit,
        onDismissNavigateToAppSettingsDialog: () -> Unit,
        onLanguageSelected: (UserCommunicationPreferencesLanguageModel) -> Unit,
        onUpClicked: () -> Unit
) {
    var showLanguageDialog by remember { mutableStateOf(false) }

    Box(Modifier.fillMaxSize()) {
        CollapsibleHeaderLayout(
                stringResource(R.string.COMMUNICATION_PREFERENCES_TITLE), onLeftIconClicked = onUpClicked
        ) {
            Column(
                    Modifier
                            .background(BonvoyTheme.colors.contentBackground)
                            .verticalScroll(rememberScrollState())
                            .testTag("pageScroll")
            ) {
                if (state.communicationPreferencesSectionList.isEmpty()) {
                    CommunicationPreferencesSkeletonLoader()
                }
                state.communicationPreferencesSectionList.forEach { section ->
                    val isEmptyHeaderSection = section.title == null && section.description == null

                    Column(
                            Modifier
                                    .applyIf(isEmptyHeaderSection) {
                                        background(BonvoyTheme.colors.baseBackground)
                                                .padding(
                                                        top = BonvoyTheme.generalDimens.space_large
                                                )
                                    }
                                    .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
                    ) {
                        section.title?.let {
                            Text(
                                    stringResource(section.title).uppercase(), Text.Type.OVERLINE,
                                    Text.Size.MEDIUM,
                                    Modifier.padding(
                                            top = BonvoyTheme.generalDimens.space_large,
                                            bottom = BonvoyTheme.generalDimens.space_medium
                                    )
                            )
                        }
                        section.description?.let {
                            Text(
                                    stringResource(section.description), Text.Type.BODY,
                                    Text.Size.SMALL,
                                    Modifier.padding(
                                            bottom = BonvoyTheme.generalDimens.space_small
                                    ).testTag("sectionDescription")
                            )
                        }
                        section.list.forEachIndexed { index, item ->
                            ListSwitch(
                                    item.selected,
                                    Modifier.padding(
                                            vertical = BonvoyTheme.generalDimens.space_large
                                    ),
                                    title = item.title?.ifEmpty { null },
                                    body = item.description?.ifEmpty { null }
                            ) {
                                onCommunicationPreferenceChanged(it, item)
                            }
                            if (index < section.list.lastIndex) {
                                Divider(
                                        Modifier.padding(
                                                bottom = BonvoyTheme.generalDimens.space_large
                                        )
                                )
                            }
                        }
                    }
                }
                Column(
                        Modifier
                                .background(BonvoyTheme.colors.baseBackground)
                                .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
                                .padding(
                                        top = BonvoyTheme.generalDimens.space_large,
                                        bottom = BonvoyTheme.generalDimens.space_xlarge
                                )
                ) {
                    Text(
                            stringResource(R.string.COMMUNICATION_PREFERENCES_SECTION_LANGUAGE),
                            Text.Type.OVERLINE,
                            Text.Size.MEDIUM
                    )
                    ListLink(
                            header1 = state.selectedLanguage ?: state.preferredLanguage?.name,
                            onClick = { showLanguageDialog = true },
                            modifier = Modifier.testTag("languageSelection")
                    )
                    Text(
                            stringResource(R.string.COMMUNICATION_PREFERENCES_LANGUAGEINFO_LABEL),
                            Text.Type.BODY,
                            Text.Size.X_SMALL,
                            colorType = Text.ColorType.ALTERNATE,
                            modifier = Modifier.padding(top = BonvoyTheme.generalDimens.space_large).testTag("languagePreferenceDescription")
                    )
                }
            }
        }
        if (showLanguageDialog) {
            val highlightedLanguageIndex = (state.selectedLanguage
                    ?: state.preferredLanguage?.name)?.let {
                        selectedLanguage -> state.availableLanguages.indexOfFirst {
                            it.name == selectedLanguage
                        }
                    }
                    ?: 0
            SingleChoiceDialog(
                    title = R.string.LANGUAGE_SELECTION_DIALOG_TITLE,
                    singleChoiceList = state.availableLanguages.map { it.name },
                    defaultChoice = highlightedLanguageIndex,
                    positiveAction = stringResource(R.string.LANGUAGE_SELECTION_DIALOG_SAVE_BUTTON),
                    negativeAction = stringResource(
                            R.string.LANGUAGE_SELECTION_DIALOG_CANCEL_BUTTON
                    )
            ) {
                showLanguageDialog = false
                it?.let {
                    onLanguageSelected(state.availableLanguages[it])
                }
            }
        }
        if (state.showTripNotificationDialog) {
            Dialog(
                title = stringResource(R.string.COMMUNICATION_PREFERENCES_NOTIFICATION_TOGGLE_DIALOG_TITLE),
                message = stringResource(R.string.COMMUNICATION_PREFERENCES_NOTIFICATION_TOGGLE_DIALOG_DESCRIPTION),
                positiveAction = stringResource(R.string.COMMUNICATION_PREFERENCES_NOTIFICATION_TOGGLE_DIALOG_CONTINUE),
                negativeAction = stringResource(
                        R.string.COMMUNICATION_PREFERENCES_NOTIFICATION_TOGGLE_DIALOG_CANCEL
                )
            ) {
                (it as? DialogSelection.Positive)?.let { onDisableTripNotifications() }
                (it as? DialogSelection.Negative)?.let { onResetTripNotifications() }
            }
        }
        if (state.showNavigateToAppSettingsDialog) {
            val context = LocalContext.current
            Dialog(
                    message = stringResource(R.string.COMMUNICATION_PREFERENCES_NOTIFICATION_REQUEST_ACCESS_BODY),
                    positiveAction = stringResource(R.string.GENERAL_OK_BUTTON),
                    negativeAction = stringResource(R.string.GENERAL_DISMISS_BUTTON)
            ) {
                onDismissNavigateToAppSettingsDialog()
                if (it == DialogSelection.Positive) {
                    // navigate the user to their app settings to grant permission there.
                    context.openApplicationNotificationSettings()
                }
            }
        }
    }
}

@Composable
private fun CommunicationPreferencesSkeletonLoader() {
    Column(Modifier.padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)) {
        Text(
                stringResource(
                        R.string.COMMUNICATION_PREFERENCES_SECTION_GROUP_MARKETING
                ).uppercase(),
                Text.Type.OVERLINE,
                Text.Size.MEDIUM,
                Modifier.padding(
                        top = BonvoyTheme.generalDimens.space_large,
                        bottom = BonvoyTheme.generalDimens.space_medium
                )
        )
        Text(
                stringResource(R.string.COMMUNICATION_PREFERENCES_STAY_NOTIFICATIONS_SECTION_TITLE),
                Text.Type.BODY,
                Text.Size.SMALL,
                Modifier.padding(
                        bottom = BonvoyTheme.generalDimens.space_small
                )
        )
        (0..1).forEachIndexed { index, item ->
            ListSwitchSkeletonLoader(index < 1)
        }
        Text(
                stringResource(
                        R.string.COMMUNICATION_PREFERENCES_GROUP_OFFERS_AND_MARKETING_TITLE
                ).uppercase(),
                Text.Type.OVERLINE,
                Text.Size.MEDIUM,
                Modifier.padding(
                        top = BonvoyTheme.generalDimens.space_large,
                        bottom = BonvoyTheme.generalDimens.space_medium
                )
        )
        Text(
                stringResource(R.string.COMMUNICATION_PREFERENCES_MARKETING_SECTION_TITLE),
                Text.Type.BODY,
                Text.Size.SMALL,
                Modifier.padding(
                        bottom = BonvoyTheme.generalDimens.space_small
                )
        )
        (0..6).forEachIndexed { index, item ->
            ListSwitchSkeletonLoader(index < 6)
        }
    }
}


@Composable
private fun ListSwitchSkeletonLoader(
        showDivider: Boolean = true
) {
    SkeletonLoaderText(
            Modifier
                    .padding(vertical = BonvoyTheme.generalDimens.space_demi_xlarge)
                    .fillMaxWidth()
                    .height(BonvoyTheme.generalDimens.space_demi_xlarge)
    )
    if (showDivider) {
        Divider()
    }
}

@Preview
@Composable
private fun CommunicationPreferencesSkeletonLoaderPreview() {
    BonvoyTheme {
        CommunicationPreferencesSkeletonLoader()
    }
}

@Preview
@Composable
private fun CommunicationPreferencesViewPreview() {
    CommunicationPreferencesViewContent(
            CommunicationPreferencesViewState(),
            { _, _ -> }, {}, {}, {}, {}, {}
    )
}