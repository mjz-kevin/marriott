package com.marriott.mrt.v10.features.loyalty.sub_features.settings.room_preferences.view

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Checkbox
import com.marriott.mrt.bonvoy_components.composables.CollapsibleHeaderLayout
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.ListLink
import com.marriott.mrt.bonvoy_components.composables.ListSwitch
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.SkeletonLength
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoaderText
import com.marriott.mrt.bonvoy_components.composables.SkeletonSize
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.v10.features.booking.common.RoomPreferenceCategory.ACCESSIBILITY
import com.marriott.mrt.v10.features.booking.common.RoomPreferences
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.room_preferences.view_model.SettingsRoomPreferencesSection
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.room_preferences.view_model.SettingsRoomPreferencesState
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.room_preferences.view_model.SettingsRoomPreferencesTileItem
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.room_preferences.view_model.SettingsRoomPreferencesViewModel

@Composable
fun SettingsRoomPreferencesView(
        viewModel: SettingsRoomPreferencesViewModel
) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())

    SettingsRoomPreferencesViewContent(
            state = state,
            onItemClicked = { viewModel.onTileClicked(it) },
            onSaveClicked = { viewModel.savePreferences() },
            onUpClicked = { viewModel.onBackClicked() }
    )
}

@Composable
private fun SettingsRoomPreferencesViewContent(
        state: SettingsRoomPreferencesState,
        onItemClicked: (SettingsRoomPreferencesTileItem) -> Unit,
        onSaveClicked: () -> Unit,
        onUpClicked: () -> Unit
) {
    CollapsibleHeaderLayout(
            stringResource(R.string.EDIT_ROOM_PREFERENCES_TITLE),
            onLeftIconClicked = onUpClicked
    ) {
        Column(Modifier.background(BonvoyTheme.colors.contentBackground)) {
            Column(
                    Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
                            .testTag("roomPageScroll")
            ) {
                Text(
                        stringResource(R.string.EDIT_ROOM_PREFERENCES_HEADER_INFO_LABEL),
                        Text.Type.BODY,
                        Text.Size.X_SMALL,
                        modifier = Modifier.testTag("preferenceDescription")
                )
                Divider(Modifier.padding(vertical = BonvoyTheme.generalDimens.space_large))
                if (state.sectionList.isEmpty()) {
                    SkeletonLoadingView()
                }
                state.sectionList.forEachIndexed { index, item ->
                    SettingsRoomPreferencesSectionView(item, onItemClicked)
                    if (index != state.sectionList.lastIndex) {
                        Box(Modifier.height(BonvoyTheme.generalDimens.space_xlarge))
                    }
                }
            }
            Divider()
            PrimaryButton(
                    label = stringResource(R.string.GENERAL_SAVE_BUTTON),
                    isLoading = state.isPreferenceSaving,
                    loadingText = stringResource(R.string.GENERAL_SAVING_BUTTON),
                    enabled = state.shouldEnableButton,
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
private fun SettingsRoomPreferencesSectionView(
        section: SettingsRoomPreferencesSection,
        onItemClicked: (SettingsRoomPreferencesTileItem) -> Unit
) {
    Text(
            stringResource(section.headerResId),
            Text.Type.OVERLINE,
            Text.Size.MEDIUM,
            Modifier.padding(top = BonvoyTheme.generalDimens.space_medium)
    )
    section.items.forEachIndexed { index, item ->
        when (item) {
            is SettingsRoomPreferencesTileItem.BooleanTileItem -> {
                if (item.useToggle) {
                    ListSwitch(
                            item.checked,
                            title = stringResource(item.labelResId),
                            iconRes = item.iconResId,
                            modifier = Modifier.padding(
                                    vertical = BonvoyTheme.generalDimens.space_demi_xlarge
                            ).testTag("featherFreeSwitch")
                    ) {
                        onItemClicked(item)
                    }
                } else {
                    Row(
                            Modifier
                                    .clickable {
                                        onItemClicked(item)
                                    }
                                    .padding(
                                            vertical = BonvoyTheme.generalDimens.space_demi_xlarge
                                    ),
                            verticalAlignment = Alignment.CenterVertically) {
                        CompositionLocalProvider(LocalContentColor provides BonvoyTheme.colors.iconDefault) {
                            Icon(painterResource(item.iconResId), null)
                            Text(
                                    stringResource(item.labelResId), Text.Type.SUB_TITLE,
                                    Text.Size.LARGE,
                                    Modifier
                                            .padding(
                                                    horizontal = BonvoyTheme.generalDimens.space_large
                                            )
                                            .weight(1f)
                            )
                            Checkbox(checked = item.checked,
                                     modifier = Modifier.testTag("checkBox")) { onItemClicked(item) }
                        }
                    }
                }
            }

            is SettingsRoomPreferencesTileItem.PickerTileItem -> {
                ListLink(
                        header1 = stringResource(item.labelResId), body = item.body,
                        innerPadding = PaddingValues(
                                vertical = BonvoyTheme.generalDimens.space_large
                        )
                ) {
                    onItemClicked(item)
                }
            }
        }
        if (index != section.items.lastIndex) {
            Divider()
        }
    }
}

@Composable
private fun SkeletonLoadingView() {
    Column() {
        SkeletonLoaderText(
                size = SkeletonSize.SMALL,
                length = SkeletonLength.HALF,
                modifier = Modifier.padding(
                        top = BonvoyTheme.generalDimens.space_medium,
                        bottom = 10.dp,
                )
        )
        SkeletonLoaderText(
                size = SkeletonSize.LARGE
        )
        Divider(Modifier.padding(top = BonvoyTheme.generalDimens.space_large))
        ListLink(header1 = stringResource(R.string.EDIT_ROOM_PREFERENCES_ACCESSIBILITY), onClick = {})
        SkeletonLoaderText(
                length = SkeletonLength.HALF,
                modifier = Modifier.padding(
                        top = BonvoyTheme.generalDimens.space_small
                )
        )
        Divider(Modifier.padding(top = BonvoyTheme.generalDimens.space_large))
        ListLink(header1 = stringResource(R.string.EDIT_ROOM_PREFERENCES_FLOOR_LOCATION), onClick = {})
        SkeletonLoaderText(
                length = SkeletonLength.HALF,
                modifier = Modifier.padding(
                        top = BonvoyTheme.generalDimens.space_small
                )
        )
        Divider(Modifier.padding(top = BonvoyTheme.generalDimens.space_large))
        ListLink(header1 = stringResource(R.string.EDIT_ROOM_PREFERENCES_ROOM_TYPE), onClick = {})
        SkeletonLoaderText(
                length = SkeletonLength.HALF,
                modifier = Modifier.padding(
                        top = BonvoyTheme.generalDimens.space_small
                )
        )
        Text(
                stringResource(R.string.EDIT_ROOM_PREFERENCES_OTHER_PREFERENCES_SECTION_TITLE),
                Text.Type.OVERLINE,
                Text.Size.MEDIUM,
                Modifier.padding(vertical = BonvoyTheme.generalDimens.space_large)
        )
        SkeletonLoaderText(
                size = SkeletonSize.LARGE,
                modifier = Modifier.padding(
                        top = BonvoyTheme.generalDimens.space_large,
                        bottom = BonvoyTheme.generalDimens.space_demi_xlarge
                )
        )
        SkeletonLoaderText(
                size = SkeletonSize.LARGE,
                modifier = Modifier.padding(bottom = BonvoyTheme.generalDimens.space_medium)
        )
        ListLink(header1 = stringResource(R.string.EDIT_ROOM_PREFERENCES_PILLOW_TYPE), onClick = {})
        SkeletonLoaderText(
                length = SkeletonLength.HALF,
                modifier = Modifier.padding(
                        top = BonvoyTheme.generalDimens.space_small
                )
        )
    }
}

@Preview
@Composable
private fun SkeletonLoadingViewPreview() {
    BonvoyTheme {
        SkeletonLoadingView()
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SettingsRoomPreferencesViewPreviewDark() {
    SettingsRoomPreferencesViewPreview()
}

@Preview
@Composable
private fun SettingsRoomPreferencesViewPreview() {
    BonvoyTheme {
        SettingsRoomPreferencesViewContent(
                SettingsRoomPreferencesState(
                        listOf(
                                SettingsRoomPreferencesSection(
                                        R.string.EDIT_ROOM_PREFERENCES_ROOM_OPTIONS_SECTION_TITLE,
                                        listOf(
                                                SettingsRoomPreferencesTileItem.BooleanTileItem(
                                                        R.string.EDIT_ROOM_PREFERENCES_FEATHER_FREE_ROOM,
                                                        true,
                                                        R.drawable.ic_feather_free_10,
                                                        true
                                                ),
                                                SettingsRoomPreferencesTileItem.PickerTileItem(
                                                        ACCESSIBILITY.titleRes,
                                                        "No preference"
                                                )
                                        )
                                ),
                                SettingsRoomPreferencesSection(
                                        R.string.EDIT_ROOM_PREFERENCES_OTHER_PREFERENCES_SECTION_TITLE,
                                        listOf(
                                                SettingsRoomPreferencesTileItem.BooleanTileItem(
                                                        RoomPreferences.EXTRA_TOWELS.textResId,
                                                        true,
                                                        RoomPreferences.EXTRA_TOWELS.iconResId
                                                ),
                                                SettingsRoomPreferencesTileItem.BooleanTileItem(
                                                        RoomPreferences.REFRIGERATOR.textResId,
                                                        false,
                                                        RoomPreferences.REFRIGERATOR.iconResId
                                                )
                                        )
                                )
                        )
                ),
                {},
                {},
                {}
        )
    }
}