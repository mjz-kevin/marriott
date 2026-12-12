package com.marriott.mrt.v10.core.persistence.models.search

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.booking.SelectedPropertyModel
import com.marriott.mrt.v10.core.persistence.models.filter.CurrencyType
import com.marriott.mrt.v10.core.persistence.models.reservation.NonRoomProduct
import com.marriott.mrt.v10.core.persistence.models.reservation.RoomAddOn
import com.marriott.mrt.v10.core.persistence.models.room_product.RoomProductModel
import com.marriott.mrt.v10.core.persistence.models.rooms_rates.AvailableRoomsModel

/**
 * Model used to save the record for the pick up where you left off feature.
 *
 * @param propertyCode - the property selected by the user
 * @param startDate - the start date from the users original search criteria
 * @param endDate - the end date from the users original search criteria
 * @param dateCreated - when the puwylo record was stored, used to determine when to delete the record
 * @param travelerDetails - stores information about number of guests, number of rooms, pets
 * @param marketCode - code for the room product from the products(RLM endpoint), used in determining puwylo match
 * @param rateCategoryCode - rate type code for the rate the user selected, ex."prepay"
 * @param roomRateDescription - full description of the type of rate the user selected, ex. "Member Rate Prepay Non-refundable Non-changeable..."
 * @param isCashRate - if user selected cash rate or not
 * @param isMembersRate - if the room selected by the user is a members only rate
 * @param customerId - users customerId
 * @param currencyCode - currency user was searching with
 * @param roomAddOns - any room add ons a user had added to their cart
 * @param nonRoomProducts - any non room products a user had added to their cart
 */
@Entity
data class PickUpWhereYouLeftOffModel(
        @PrimaryKey val id: String,
        val propertyCode: String,
        val startDate: Long,
        val endDate: Long,
        val dateCreated: Long,
        val travelerDetails: TravelerDetailsModel,
        val marketCode: String?,
        val rateCategoryCode: String?,
        val roomRateDescription: String,
        val roomPoolCode: String?,
        val isCashRate: Boolean,
        val isMembersRate: Boolean,
        val customerId: String?,
        val currencyCode: CurrencyType?,
        val roomAddOns: List<RoomAddOn> = emptyList(),
        val nonRoomProducts: List<NonRoomProduct> = emptyList()
) : BaseModel(currentModelVersion = 1) {

    val numberOfRooms get() = travelerDetails.numberOfRooms

    val numberOfGuests get() = travelerDetails.numberOfGuests

    val isSearchingWithPets get() = travelerDetails.isSearchingWithPets

    /**
     * Converts this [PickUpWhereYouLeftOffModel] into a [BookingModel].
     *
     * @param defaultBookingModel Get a fresh [BookingModel] and copy logic
     * needed from PUWYLO into booking model.
     */
    fun toBookingModel(
            defaultBookingModel: BookingModel,
            rateCodePair: Pair<String, String>?,
            propertyName: String?
    ): BookingModel {
        //update rate code list to rate code previously applied by user
        val rateNameCodes = if (rateCodePair != null) {
            defaultBookingModel.search.rateNameCodes + rateCodePair
        } else {
            defaultBookingModel.search.rateNameCodes
        }

        val searchModel = defaultBookingModel.search.copy(
                startDate = startDate,
                endDate = endDate,
                travelerDetails = travelerDetails,
                rateNameCodes = rateNameCodes,
                currencyCode = currencyCode,
                area = defaultBookingModel.search.area.copy(
                                property = defaultBookingModel.search.area.property?.copy(
                                        propertyCode = propertyCode
                                ) ?: propertyName?.let { SelectedPropertyModel(propertyCode, it) }
                        )
                )
        val restoredBooking = defaultBookingModel.copy(
                search = searchModel,
                staging = searchModel,
                //TODO will need to add handling around these when we navigate back to Review res to ensure that any applied add-ons are still valid
                reservation = defaultBookingModel.reservation.copy(
                        roomAddOns = roomAddOns,
                        nonRoomProducts = nonRoomProducts
                )
        )

        return restoredBooking
    }
}

    /**
     * Extension function to convert from [BookingModel] to [PickUpWhereYouLeftOffModel].
     *
     * Convert a booking model into a PUWYLO model. The property code and start/end dates are nullable fields in the search model
     * that cannot be null here, as we will need those values for the search products by property call.
     *
     * @param currentDate - the date the puwylo record is created, used to validate whether it should be expired
     * @param customerId - the users customer Id
     */
    fun BookingModel.toPUWYLOModel(
        currentDate: Long,
        customerId: String?
    ): PickUpWhereYouLeftOffModel? = search.area.property?.propertyCode?.let {
        if (search.startDate != null && search.endDate != null && roomRate.selectedRate != null) {
            PickUpWhereYouLeftOffModel(
                    id = bookingPrimaryKey,
                    propertyCode = it,
                    startDate = search.startDate,
                    endDate = search.endDate,
                    dateCreated = currentDate,
                    travelerDetails = search.travelerDetails,
                    roomPoolCode = roomRate.selectedRate.roomTypeId,
                    marketCode = roomRate.selectedRate.productRates.first().rateSegments.first().marketCode,
                    rateCategoryCode = roomRate.selectedRate.productRates.first().rateCategoryCode,
                    roomRateDescription = roomRate.selectedRate.productRates.first().rateDescription,
                    isCashRate = roomRate.selectedRate.productRates.first().cashRate?.avgNightlyRate != null,
                    isMembersRate = roomRate.selectedRate.productRates.first().isMembersOnly,
                    customerId = customerId,
                    currencyCode = search.currencyCode,
                    roomAddOns = reservation.roomAddOns,
                    nonRoomProducts = reservation.nonRoomProducts
            )
        } else {
            null
        }
    }

    /**
    Checks whether the products endpoint contains a room rate that matches the: Room pool code,
    Rate category type code, Group description name, Market code, and Members only rate stored
     in the pick up where you left off model.
     */
    fun PickUpWhereYouLeftOffModel.isRoomProductMatch(availableRoomsModel: AvailableRoomsModel): RoomProductModel? {
        return availableRoomsModel.rooms.firstOrNull {
            it.hasRateCategoryCode(rateCategoryCode) &&
                    it.productRates.any { productRates ->
                        productRates.rateSegments.any { rateSegment ->
                            rateSegment.marketCode == marketCode
                        }
                        isMembersRate == productRates.isMembersOnly &&
                                productRates.rateDescription == roomRateDescription
                    } &&
                    roomPoolCode == it.roomTypeId
        }
    }
