package com.marriott.mrt.v10.features.booking.sub_features.rooms_and_guests.view.adapter_model

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.BottomSheet
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.InlineMessage
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Stepper
import com.marriott.mrt.bonvoy_components.composables.Switch
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.composables.TextButton
import com.marriott.mrt.bonvoy_components.composables.TextField
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.v10.features.booking.sub_features.rooms_and_guests.view_model.RoomsAndGuestsState
import com.marriott.mrt.v10.features.booking.sub_features.rooms_and_guests.view_model.RoomsAndGuestsViewModel

@Composable
fun RoomsAndGuestsDialogView(viewModel: RoomsAndGuestsViewModel) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())

    RoomsAndGuestsDialogViewContent(
            state = state,
            onCancelClick = viewModel::onCancelClicked,
            roomCountIncreased = viewModel::roomCountIncreased,
            adultCountIncreased = viewModel::adultCountIncreased,
            childCountIncreased = viewModel::childCountIncreased,
            childAgeSelected = viewModel::childAgeSelected,
            travelingWithPetsCheckChanged = viewModel::onTravelingWithPetsCheckChanged,
            petInfoClicked = viewModel::onTravelingWithPetsInfoClicked,
            bookAnotherRoomClicked = viewModel::onBookAnotherRoomClicked,
            onApplyClicked = viewModel::onApplyClicked
    )
}

@Composable
fun RoomsAndGuestsDialogViewContent(
        state: RoomsAndGuestsState,
        onCancelClick: () -> Unit,
        roomCountIncreased: (Boolean) -> Unit,
        adultCountIncreased: (Boolean) -> Unit,
        childCountIncreased: (Boolean) -> Unit,
        childAgeSelected: (Int, Int) -> Unit,
        travelingWithPetsCheckChanged: () -> Unit,
        petInfoClicked: () -> Unit,
        bookAnotherRoomClicked: () -> Unit,
        onApplyClicked: () -> Unit
) {
    BottomSheet(
            title = stringResource(R.string.ROOMS_GUESTS_AND_PETS),
            onDismiss = onCancelClick
    ) {
        Column(Modifier.fillMaxSize()) {
            Column(
                    Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(
                                    top = generalDimens.space_large,
                                    bottom = generalDimens.space_xlarge
                            )
                            .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(generalDimens.space_xlarge)
            ) {
                if (state.isRoomsVisible) {
                    Row(
                            Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = generalDimens.space_xlarge),
                            verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                                text = stringResource(
                                        R.string.RESERVATION_REVIEW_NUMBER_OF_ROOMS_TITLE
                                ),
                                type = Text.Type.SUB_TITLE,
                                textSize = Text.Size.SMALL,
                                textAlign = TextAlign.Start,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                        .padding(end = generalDimens.space_demi_xlarge)
                                        .weight(1f)
                        )
                        Stepper(
                                itemCount = state.numOfRooms,
                                minusEnabled = state.isRoomsStepperMinusEnabled,
                                plusEnabled = state.isRoomsStepperPlusEnabled,
                                onMinusClick = { roomCountIncreased(false) },
                                onPlusClick = { roomCountIncreased(true) }
                        )
                    }
                }
                Row(
                        Modifier
                                .fillMaxWidth()
                                .padding(horizontal = generalDimens.space_xlarge),
                        verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                            text = stringResource(R.string.ADULTS_PER_ROOM_PLURAL),
                            type = Text.Type.SUB_TITLE,
                            textSize = Text.Size.SMALL,
                            textAlign = TextAlign.Start,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                    .padding(end = generalDimens.space_demi_xlarge)
                                    .weight(1f)
                    )
                    Stepper(
                            itemCount = state.numOfAdults,
                            minusEnabled = state.isAdultsStepperMinusEnabled,
                            plusEnabled = state.isAdultsStepperPlusEnabled,
                            onMinusClick = { adultCountIncreased(false) },
                            onPlusClick = { adultCountIncreased(true) }
                    )
                }
                if (state.isChildrenStepperVisible) {
                    Row(
                            Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = generalDimens.space_xlarge),
                            verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                                text = stringResource(R.string.CHILDREN_PER_ROOM_PLURAL),
                                type = Text.Type.SUB_TITLE,
                                textSize = Text.Size.SMALL,
                                textAlign = TextAlign.Start,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                        .padding(end = generalDimens.space_demi_xlarge)
                                        .weight(1f)
                        )
                        Stepper(
                                itemCount = state.numOfChildren,
                                minusEnabled = state.isChildrenStepperMinusEnabled,
                                plusEnabled = state.isChildrenStepperPlusEnabled,
                                onMinusClick = { childCountIncreased(false) },
                                onPlusClick = { childCountIncreased(true) }
                        )
                    }
                    if (state.numOfChildren > 0) {
                        Column(
                                Modifier
                                        .fillMaxWidth()
                                        .background(colors.baseBackground)
                                        .padding(
                                                horizontal = generalDimens.space_xlarge,
                                                vertical = generalDimens.space_demi_xlarge
                                        ),
                                verticalArrangement = Arrangement.spacedBy(
                                        generalDimens.space_medium
                                )
                        ) {
                            Text(
                                    text = stringResource(R.string.AGE_BASED_RATES_AVAILABLE),
                                    type = Text.Type.OVERLINE,
                                    textSize = Text.Size.SMALL,
                                    colorType = Text.ColorType.INVERSE
                            )
                            state.childAgeItemList.forEachIndexed { tileIndex, tile ->
                                TextField(
                                        text = tile.ageOptions.getOrNull(tile.selectedAge) ?: "",
                                        onValueChange = { },
                                        dropdownItems = tile.ageOptions,
                                        onDropdownItemSelected = { index, _ ->
                                            childAgeSelected(tileIndex, index)
                                        },
                                        type = TextField.Type.DROPDOWN,
                                        hint = tile.ageHeader
                                )
                            }
                        }
                    }
                }
                if (state.isPetsVisible) {
                    Row(
                            Modifier
                                    .padding(horizontal = generalDimens.space_xlarge)
                                    .fillMaxWidth()
                                    .clickable {
                                        travelingWithPetsCheckChanged()
                                    }, verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                    text = stringResource(R.string.TRAVELING_WITH_PET_HEADING),
                                    type = Text.Type.SUB_TITLE,
                                    textSize = Text.Size.SMALL,
                                    textAlign = TextAlign.Start,
                                    modifier = Modifier.padding(end = generalDimens.space_medium)
                            )
                            state.travelingWithPetsBodyText?.let {
                                Row(
                                        modifier = Modifier
                                                .padding(top = generalDimens.space_small)
                                                .clickable {
                                                    petInfoClicked()
                                                }, verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                            text = state.travelingWithPetsBodyText,
                                            type = Text.Type.BODY,
                                            textSize = Text.Size.X_SMALL,
                                            colorType = Text.ColorType.ALTERNATE,
                                            inlineEndIcon = {
                                                Icon(
                                                        painter = painterResource(
                                                                R.drawable.ic_info_10
                                                        ),
                                                        contentDescription = null,
                                                        tint = colors.actionDisabled
                                                )
                                            },
                                            modifier = Modifier
                                                    .padding(
                                                            top = generalDimens.space_small,
                                                            end = generalDimens.space_small
                                                    )
                                                    .clickable {
                                                        petInfoClicked()
                                                    }
                                    )
                                }
                            }
                        }
                        Switch(
                                checked = state.isPetsSelected,
                                onCheckedChange = { _ -> travelingWithPetsCheckChanged() }
                        )
                    }
                }
                if (!state.isChildrenStepperVisible) {
                    InlineMessage(
                            bodyText = stringResource(R.string.ADULTS_ONLY_HOTEL_MESSAGE),
                            icon = {
                                Icon(
                                        painter = painterResource(R.drawable.ic_info_10),
                                        contentDescription = null,
                                        tint = colors.iconAlt,
                                        modifier = Modifier.size(16.dp)
                                )
                            },
                            modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(
                                            horizontal = generalDimens.space_xlarge
                                    )
                    )
                }
                if (state.showPetsNotAllowedMessage) {
                    InlineMessage(
                            bodyText = stringResource(R.string.PETS_NOT_ALLOWED_HOTEL_MESSAGE),
                            icon = {
                                Icon(
                                        painter = painterResource(R.drawable.ic_info_10),
                                        contentDescription = null,
                                        tint = colors.iconAlt,
                                        modifier = Modifier.size(16.dp)
                                )
                            },
                            modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(
                                            horizontal = generalDimens.space_xlarge
                                    )
                    )
                }
                if (!state.isRoomsVisible) {
                    InlineMessage(
                            bodyText = stringResource(R.string.BOOK_ADDITIONAL_ROOMS_LABEL),
                            icon = {
                                Icon(
                                        painter = painterResource(R.drawable.ic_info_10),
                                        contentDescription = null,
                                        tint = colors.iconAlt,
                                        modifier = Modifier.size(16.dp)
                                )
                            },
                            button = {
                                TextButton(
                                        label = stringResource(
                                                R.string.RESERVATION_BOOK_ANOTHER_ROOM_TITLE
                                        ),
                                        rightIcon = R.drawable.ic_forward_arrow_10,
                                        padding = PaddingValues(0.dp)
                                ) {
                                    bookAnotherRoomClicked()
                                }
                            },
                            modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = generalDimens.space_xlarge)
                    )
                }
            }
            Divider(Modifier.padding(bottom = generalDimens.space_medium))
            PrimaryButton(
                    label = stringResource(R.string.CN_CONFIRM),
                    modifier = Modifier
                            .padding(horizontal = generalDimens.space_xlarge)
                            .padding(
                                    top = generalDimens.space_medium,
                                    bottom = generalDimens.space_demi_xlarge
                            )
            ) {
                onApplyClicked()
            }
        }
    }
}

@Preview(heightDp = 1200)
@Composable
fun RoomsAndGuestsDialogViewPreview() {
    BonvoyTheme {
        Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
            RoomsAndGuestsDialogViewContent(
                    RoomsAndGuestsState(
                            isRoomsVisible = true,
                            isChildrenStepperVisible = true,
                            isPetsVisible = true,
                            travelingWithPetsBodyText = "Fees may apply",
                            numOfRooms = 0
                    ), {}, {}, {}, {}, { _, _ -> }, {}, {}, {}, {})
            RoomsAndGuestsDialogViewContent(
                    RoomsAndGuestsState(
                            isRoomsVisible = false,
                            isChildrenStepperVisible = false,
                            isPetsVisible = false,
                            showPetsNotAllowedMessage = true,
                            travelingWithPetsBodyText = "Fees may apply",
                            numOfRooms = 0
                    ), {}, {}, {}, {}, { _, _ -> }, {}, {}, {}, {})
        }
    }
}