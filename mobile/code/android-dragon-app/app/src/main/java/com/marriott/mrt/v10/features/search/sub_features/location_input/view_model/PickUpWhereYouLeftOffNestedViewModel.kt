package com.marriott.mrt.v10.features.search.sub_features.location_input.view_model

import androidx.lifecycle.asFlow
import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottNestedViewModel
import com.marriott.mrt.core.vm.NestedVMProvider
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.search.PickUpWhereYouLeftOffModel
import com.marriott.mrt.v10.core.persistence.models.search.isRoomProductMatch
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.ratetype.RateTypeRepository
import com.marriott.mrt.v10.core.repositories.rooms_rates.RoomRateRepository
import com.marriott.mrt.v10.core.repositories.rooms_rates.observeRoomRates
import com.marriott.mrt.v10.core.repositories.search.PickUpWhereYouLeftOffRepository
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.booking.common.DTTBookingUtils
import com.marriott.mrt.v10.features.trips.common.util.TripsContentProvider
import com.marriott.mrt.v10.ui.common.views.MListSecondaryLinkImageTileItem
import com.marriott.mrt.v10.ui.common.views.MListSecondaryLinkImageTileItemActions
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Encapsulates the Pick Up Where You Left Off(PUWYLO) functionality. If the user has
 * a product record that matches an incomplete booking, the user will see the PUWYLO card on the
 * location input screen.
*/
class PickUpWhereYouLeftOffNestedViewModel(
    private val contentResolver: MRTContentResolver,
    private val propertyRepository: PropertyRepository,
    private val pickUpWhereYouLeftOffRepository: PickUpWhereYouLeftOffRepository,
    private val roomRateRepository: RoomRateRepository,
    private val rateTypeRepository: RateTypeRepository,
    private val bookingRepository: BookingRepository,
    private val dttBookingUtils: DTTBookingUtils,
    private val tripsContentProvider: TripsContentProvider,
    private val dateResolver: MRTDateResolver,
    private val actions: NestedVMProvider<LocationInputEvents>
) : MarriottNestedViewModel<PickUpWhereYouLeftOffState>(actions), MListSecondaryLinkImageTileItemActions {

    val puwyloViewStateFlow = viewState.asFlow().distinctUntilChanged()
    private var pickUpWhereYouLeftOffModel: PickUpWhereYouLeftOffModel? = null
    private var propertyName: String? = null

    init {
        buildPUWYLOTile()
    }

    override fun buildInitialState() = PickUpWhereYouLeftOffState()

    /**
     * Adds the on click navigation from the Pick Up Where You Left Off(PUWYLO) tile.
     */
    override fun onMListSecondaryLinkImageTileItemClicked() {
        scope.launch {
            val bookingModel =
                    pickUpWhereYouLeftOffModel?.let { getMatchingRoomProduct(it, propertyName) }

            if (bookingModel != null) {
                val updatedAreaModel =
                        bookingModel.search.area.copy(isPickUpWhereYouLeftOffFlow = true)
                bookingRepository.updateBooking {
                    bookingModel.copy(
                            search = bookingModel.search.copy(area = updatedAreaModel)
                    )
                }

                if (bookingModel.roomRate.selectedRate != null) {
                    actions.sendEvent(LocationInputEvents.NavigateToReviewReservation)
                } else {
                    actions.sendEvent(LocationInputEvents.NavigateToRoomList)
                }
            }
        }
    }

    /**
     * Clears the Pick up where you left off record and clears the Pick Up Where You Left off
     * tile item from the view.
     */
    override fun onClearButtonClicked() {
        scope.launch {
            pickUpWhereYouLeftOffRepository.deletePickUpWhereYouLeftOffRecord()
            updateState {
                copy(
                        puwyloTileItems = emptyList()
                )
            }
        }
    }

    /**
     * Adds the Pick Up Where You Left Off(PUWYLO) tiles to the Location Input screen based on user's
     * past search history.
     */
    private fun buildPUWYLOTile() = scope.launch {
        pickUpWhereYouLeftOffRepository.getPickUpWhereYouLeftOffFlow().filterNotNull()
                .collect { puwyloModel ->
                    pickUpWhereYouLeftOffModel = puwyloModel
                    val propertyInfo =
                            propertyRepository.getPropertyInformationFromDB(
                                    puwyloModel.propertyCode
                            )
                    val formattedBodyText =
                            getFormattedBodyText(puwyloModel)
                    if (propertyInfo != null) {
                        val puwyloTile = MListSecondaryLinkImageTileItem(
                                title = propertyInfo.propertyName,
                                bodyText = formattedBodyText,
                                buttonText = contentResolver.getString(
                                        R.string.CONTINUE_YOUR_BOOKING_BUTTON_TITLE
                                ),
                                imageUrl = propertyInfo.fallbackPrimaryImageUrl,
                                actions = this@PickUpWhereYouLeftOffNestedViewModel
                        )
                        propertyName = propertyInfo.propertyName
                        updateState {
                            copy(
                                    puwyloTileItems = listOf(puwyloTile)
                            )
                        }
                    }
                }
    }

    /**
     * Uses the products endpoints to get the rate for the puwylo tile item.
     *
     * @param puwyloModel contains the data for the users previously selected property
     * @param propertyName the name of the property selected
     */
    private suspend fun getMatchingRoomProduct(
            puwyloModel: PickUpWhereYouLeftOffModel,
            propertyName: String?
    ): BookingModel {
        val rateTypeModel = rateTypeRepository.generateDefaultRateTypes()
                .firstOrNull { it.code.equals(puwyloModel.rateCategoryCode, ignoreCase = true) }

        val rateNameCodes = rateTypeModel?.toNameCodePair()

        //convert puwylo model to booking model
        val bookingModel = puwyloModel.toBookingModel(
                defaultBookingModel = bookingRepository.getFreshBooking(),
                rateCodePair = rateNameCodes,
                propertyName = propertyName
        )

        //get the available rooms matching users previous search criteria
        val availableRooms = roomRateRepository.getAvailableRooms(
                bookingModel = bookingModel,
                isDTTEnabled = dttBookingUtils.isDTTEnabled(bookingModel)
        ).observeRoomRates(true).filterTerminalValues().first()
        val rooms = availableRooms.value()

        /*check if there is a product that matches the previously selected room based on:
        Room pool code, Rate category’s type code, Group description name, Market code, Members only */
        val matchingRoomProduct = rooms?.let { puwyloModel.isRoomProductMatch(it) }

        val restoredBookingModel = bookingModel.copy(
            roomRate = bookingModel.roomRate.copy(selectedRate = matchingRoomProduct)
        )
        return restoredBookingModel
    }

    /**
     * Formats the text string for the users search criteria.
     *
     * @param puwyloModel - used for for accessing the stay information to create the label.
     */
    private fun getFormattedBodyText(puwyloModel: PickUpWhereYouLeftOffModel): String {
        val roomsGuestPetslabel = tripsContentProvider.getRoomsGuestsAndPetsShortLabel(
                puwyloModel.numberOfRooms,
                puwyloModel.numberOfGuests,
                puwyloModel.isSearchingWithPets
        )

        val stayDate = dateResolver.stayDateFormatter(puwyloModel.startDate, puwyloModel.endDate)
        val formattedLabel = "$stayDate • $roomsGuestPetslabel"

        return formattedLabel
    }

}

interface PickUpWhereYouLeftOffActions : NestedVMProvider<LocationInputEvents>
