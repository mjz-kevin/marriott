package com.marriott.mrt.v10.features.booking.sub_features.room_preferences.view

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.CollapsibleHeaderLayout
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.booking.sub_features.room_preferences.view_model.RoomPreferencesIntent
import com.marriott.mrt.v10.features.booking.sub_features.room_preferences.view_model.RoomPreferencesState
import com.marriott.mrt.bonvoy_components.R as BonvoyR

/**
 * Tile migration mapping for [room_preferences_recycler_view] (5 types).
 *
 * | Old TileItem | New UiItem | Compose UI |
 * |--------------|------------|------------|
 * | RoomPreferencesToggleTileItem | ToggleItem | RoomPreferencesToggleRow |
 * | RoomPreferencesCheckboxTileItem | CheckboxItem | RoomPreferencesCheckboxRow |
 * | RoomPreferencesPickerTileItem | PickerItem | RoomPreferencesPickerRow |
 * | RoomPreferencesRadioTileItem | RadioItem | RoomPreferencesRadioRow |
 * | RoomPreferencesHousekeepingShortStayTileItem | ShortStayMessageItem | RoomPreferencesShortStayMessageRow |
 *
 * [RoomPreferencesItemView] routes each [RoomPreferencesUiItem] to its corresponding Row.
 */
@Composable
internal fun RoomPreferencesContent(
    state: RoomPreferencesState,
    processIntent: (RoomPreferencesIntent) -> Unit,
) {
    val title = stringResource(R.string.EDIT_ROOM_PREFERENCES_TITLE)
    val description = stringResource(R.string.EDIT_ROOM_PREFERENCES_HEADER_INFO_LABEL)

    CollapsibleHeaderLayout(
        expandedContent = { RoomPreferencesExpandedHeader(title, description) },
        collapsedContent = {
            Text(
                text = title,
                type = Text.Type.SUB_TITLE,
                textSize = Text.Size.MEDIUM,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(vertical = BonvoyTheme.generalDimens.space_demi_xlarge),
            )
        },
        leftAction = {
            Icon(
                painter = painterResource(BonvoyR.drawable.ic_arrow_back),
                contentDescription = stringResource(BonvoyR.string.BACK_ADA),
                tint = BonvoyTheme.colors.iconAction,
                modifier = Modifier
                    .clickable { processIntent(RoomPreferencesIntent.OnBackClicked) }
                    .testTag("backButton"),
            )
        },
    ) {
        RoomPreferencesBody(state, processIntent)
    }
}

@Composable
private fun RoomPreferencesExpandedHeader(title: String, description: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            type = Text.Type.TITLE,
            textSize = Text.Size.SMALL,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
                .testTag("pageTitle"),
        )
        Text(
            text = description,
            type = Text.Type.BODY,
            textSize = Text.Size.X_SMALL,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
                .padding(
                    top = BonvoyTheme.generalDimens.space_large,
                    bottom = BonvoyTheme.generalDimens.space_medium,
                )
                .testTag("roomPreferencesDescription"),
        )
    }
}

@Composable
private fun RoomPreferencesBody(
    state: RoomPreferencesState,
    processIntent: (RoomPreferencesIntent) -> Unit,
) {
    Column(
        Modifier
            .fillMaxSize()
            .background(BonvoyTheme.colors.contentBackground),
    ) {
        if (state.roomItems.isNotEmpty()) {
            RoomItemsRow(
                roomItems = state.roomItems,
                modifier = Modifier.padding(horizontal = BonvoyTheme.generalDimens.space_xlarge),
            )
        }
        Divider()
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .testTag("roomPreferencesScroll"),
            contentPadding = PaddingValues(
                start = BonvoyTheme.generalDimens.space_xlarge,
                end = BonvoyTheme.generalDimens.space_xlarge,
                top = if (state.sections.isNotEmpty()) {
                    BonvoyTheme.generalDimens.space_medium
                } else {
                    BonvoyTheme.generalDimens.space_none
                },
                bottom = BonvoyTheme.generalDimens.space_none,
            ),
        ) {
            state.sections.forEachIndexed { sectionIndex, section ->
                item(key = "section_header_${section.headerResId}_$sectionIndex") {
                    Text(
                        text = stringResource(section.headerResId),
                        type = Text.Type.OVERLINE,
                        textSize = Text.Size.MEDIUM,
                        modifier = Modifier.padding(
                            top = BonvoyTheme.generalDimens.space_demi_xlarge,
                            bottom = BonvoyTheme.generalDimens.space_medium,
                        ),
                    )
                }

                itemsIndexed(
                    items = section.items,
                    key = { _, item -> item.id },
                ) { _, item ->
                    RoomPreferencesItemView(
                        item = item,
                        processIntent = processIntent,
                    )
                }
            }
        }

        Divider()
        PrimaryButton(
            label = stringResource(R.string.GENERAL_SAVE_BUTTON),
            isLoading = state.isSaveButtonLoading,
            loadingText = stringResource(R.string.GENERAL_SAVING_BUTTON),
            modifier = Modifier
                .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
                .padding(
                    top = BonvoyTheme.generalDimens.space_large,
                    bottom = BonvoyTheme.generalDimens.space_demi_xlarge,
                )
                .testTag("roomPreferencesSaveButton"),
        ) {
            processIntent(RoomPreferencesIntent.OnSaveClicked)
        }
    }
}

@Preview(showBackground = true, heightDp = 2000, widthDp = 411, locale = "zh")
@MrtPreview
@Composable
private fun RoomPreferencesContentFullPreview() {
    BonvoyTheme {
        RoomPreferencesContent(
            state = RoomPreferencesPreviewData.fullPreviewState,
            processIntent = {},
        )
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES, locale = "zh")
@Composable
private fun RoomPreferencesContentFullPreviewDark() {
    RoomPreferencesContentFullPreview()
}

@Preview(showBackground = true, heightDp = 900, widthDp = 411)
@MrtPreview
@Composable
private fun RoomPreferencesContentPreview() {
    BonvoyTheme {
        Box(
            Modifier
                .fillMaxWidth()
                .height(900.dp),
        ) {
            RoomPreferencesContent(
                state = RoomPreferencesPreviewData.previewState,
                processIntent = {},
            )
        }
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun RoomPreferencesContentPreviewDark() {
    RoomPreferencesContentPreview()
}

@MrtPreview
@Composable
private fun RoomPreferencesContentShortStayPreview() {
    BonvoyTheme {
        RoomPreferencesContent(
            state = RoomPreferencesPreviewData.shortStayPreviewState,
            processIntent = {},
        )
    }
}

@MrtPreview
@Composable
private fun RoomPreferencesContentRoom1SelectedPreview() {
    BonvoyTheme {
        RoomPreferencesContent(
            state = RoomPreferencesPreviewData.room1SelectedState,
            processIntent = {},
        )
    }
}
