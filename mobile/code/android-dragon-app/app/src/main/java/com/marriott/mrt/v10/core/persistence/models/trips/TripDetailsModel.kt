package com.marriott.mrt.v10.core.persistence.models.trips

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.lockframework.v2.model.MobileKeyVendor
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.mobile_key.DeviceRegistrationStatus
import com.marriott.mrt.v10.core.persistence.models.mobile_key.MobileKeyStatus
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.NUATripStatus
import com.marriott.mrt.v10.core.persistence.models.reservation.NonRoomProduct
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePointsPrice
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.core.persistence.models.reservation.RateSegment
import com.marriott.mrt.v10.core.persistence.models.reservation.RoomAddOn
import com.marriott.mrt.v10.core.persistence.models.room_product.ProductTermsModel
import com.marriott.mrt.v10.core.persistence.models.shared_key.SharedKeyStatus
import com.marriott.mrt.v10.core.repositories.chat.builders_legacy.LegacyChatBuilder.Companion.DEFAULT_GUEST_SERVICE_ID
import com.marriott.mrt.v10.model.property.HousekeepingType
import java.util.Calendar

/**
 * Data model to hold the trip's details.
 *
 * @property confirmationNumber the trip's MARSHA confirmation number, eg.98423035.
 * @property migratedTripIdByTripId - a list of pairs of confirmation numbers. Key: Confirmation Number Value: Migrated Confirmation Number
 * @property customerId the customer id this trip belongs to or empty for guests.
 * @property status the status of the trip.
 * @property lengthOfStay the number of nights for this trip.
 * @property numberOfRooms the number of rooms booked for this trip
 * @property orderRevisionNumber number of times the order has been updated, starts with 1, this has to be provided in update order request
 * @property reservationRevisionNumber - number of times the times the line item has been updated Start value for it is 1.
 * @property sourceOfRate -Indicates whether the rate is a MARSHA, DSP or ACRS rate
 * @property productId a unique identifier for the product.
 * @property roomDetails the trip's room details.
 * @property productDetails the trip's rate details.
 * @property primaryGuestInfo contains all the primary's guest info such as child ages and number of guests
 * @property cancellationNumber MARSHA Cancellation number, eg. 61576965
 * @property creatorId Id of who created this Reservation, eg. Marriott
 * @property creatorChannelId - booking source - ID of the party that created booking - SMB (Spotnana)
 * @property isRedemption Redemption Flag
 * @property isCancellable Reservation can be cancelled
 * @property isModifiable Reservation can be modifiable
 * @property isVistana Special SVO Reservation
 * @property isOTA did the user book through secondary means - Travel Agents.
 * @property isFliggyReservation If this is a fliggy reservation.
 * @property isMobileDiningEnabled Whether mobile dining is enabled.
 * @property hasUserSetCheckOutTime Whether the guest has set a late checkout time.
 * @property isLateCheckoutConfirmed Whether the late checkout time has been confirmed.
 * @property estimatedTimeOfArrival The guest's estimated time of arrival.
 * @property estimatedTimeOfDeparture The guest's estimated time of departure.
 * @property paymentMethods the payment methods used for this trip.
 * @property serviceRequests the trip's service requests
 * @property guestServices the trip's guest services
 * @property parkingOptions A list of Parking Options
 * @property currency the trip's currency information
 * @property isTripMPGLinked determines if trip has been bound with MPG for MK eligibility
 * @property mobileKeySupported whether mobile key is supported at the property
 * @property isInStayMobileKeyEligible whether mobile key is eligible during in-stay
 * @property pointsGrandTotal total cost of stay in points
 * @property grandTotal total cost of stay in cash including taxes and fees
 * @property isNewServiceRequestAvailable whether there is any new Service Request
 * @property isKeyShareEligible whether key sharing is allowed for this trip. For MARSHA properties,
 *      this field will be false when property does not support shared key or when the max key share limit
 *      has been reached. For ACRS properties, this is property-level flag indicating whether property supports shared key.
 * @property maxKeyShareLimit the max number of shared keys allowed.
 * @property sharedKeyTokenExpirationPeriod the shared key token expiration period.
 * @property sharedKeys the list of shared keys.
 * @property isPropertyMigrated determines if a property has been migrated
 * @property requestedBy an encrypted token used to authorize user when we make calls to OSD.
 * @property nonRoomProductsSelected the NRPs selected from booking flow
 * @property nonRoomProductsAvailable the NRPs available for room
 * @property miniHotelCode unique code for when a hotel room is reserved for a group reservation/event (will be removed after DTT is 100%)
 * @property reservationType determines type of resevation whether group or individual
 * @property uxlMigrationStatus a encoded string on whether this reservation is migration to DTT and/or ACRS
 */
@Entity
data class TripDetailsModel(
    @PrimaryKey val confirmationNumber: String,
    val migratedTripIdByTripId: Map<String, String> = emptyMap(),
    val customerId: String,
    val status: Status,
    val stayStatus: StayStatus,
    val lengthOfStay: Int,
    val numberOfRooms: Int,
    val orderRevisionNumber: Int? = null,
    val reservationRevisionNumber: Int? = null,
    val sourceOfRate: ProductRateSource? = null,
    val productId: String,
    val roomDetails: TripsRoomDetailsModel,
    val productDetails: List<TripsProductDetailsModel>,
    val primaryGuestInfo: TripsPrimaryGuestInfo,
    val cancellationNumber: String? = null,
    val creatorId: String,
    val creatorChannelId: String,
    val isRedemption: Boolean,
    val isCancellable: Boolean,
    val isModifiable: Boolean,
    val isVistana: Boolean,
    val isOTA: Boolean,
    val agentId: String,
    val isFliggyReservation: Boolean,
    val isMobileDiningEnabled: Boolean,
    val hasUserSetCheckOutTime: Boolean,
    val isLateCheckoutConfirmed: Boolean,
    val estimatedTimeOfArrival: String,
    val estimatedTimeOfDeparture: String,
    val accertifyTransactionId: String?,
    val paymentMethods: List<TripsPaymentMethodModel>,
    val serviceRequests: List<ServiceRequestModel>,
    val guestServices: List<GuestServiceModel>,
    val parkingOptions: List<TripsParkingModel>,
    val currency: TripsCurrencyModel,
    val isTripMPGLinked: Boolean,
    val housekeeping: TripsHousekeepingDetails,
    val mobileKeySupported: Boolean,
    val mobileKeyRegistrationStatus: DeviceRegistrationStatus?,
    val isInStayMobileKeyEligible: Boolean,
    val fees: List<RatePrice>?,
    val updates: Map<TripUpdateType, TripUpdateModel> = emptyMap(),
    val pointsGrandTotal: RatePointsPrice?,
    val grandTotal: RatePrice?,
    val totalTaxes: RatePrice?,
    val isNewServiceRequestAvailable: Boolean,
    val nonRoomAccessInformation: List<String>,
    val isKeyShareEligible: Boolean,
    val maxKeyShareLimit: Int,
    val sharedKeyTokenExpirationPeriod: String,
    val sharedKeys: List<SharedKeyInfoModel>,
    val isPropertyMigrated: Boolean?,
    val requestedBy: String?,
    val nonRoomProductsSelected: List<NonRoomProduct>,
    val nonRoomProductsAvailable: List<NonRoomProduct>,
    @Deprecated("No longer needed for DTT for determining Group Res, use reservationType")
    val miniHotelCode: String? = null,
    val reservationType: ReservationType?,
    val uxlMigrationStatus: String? = null
) : BaseModel(currentModelVersion = 1)

/**
 * Data model that holds the parking options for a trip.
 *
 * @param code code associated with parking option.
 * @param description Description of how the parking will be handled
 * @param location Where the vehicle will be stored
 * @param price The price to receive parking
 * @param selected is this selected
 */
data class TripsParkingModel(
        val code: String,
        val description: String,
        val location: String,
        val price: String,
        val selected: Boolean
) {
    override fun equals(other: Any?) = other is TripsParkingModel && other.code == this.code
    override fun hashCode() = code.hashCode()
}

/**
 * Data model that holds trip payment method info.
 *
 * @param id a unique ID for this payment method.
 * @param creditCards the credit cards belonging to this payment method.
 */
data class TripsPaymentMethodModel(
        val id: String,
        val creditCards: List<TripsCreditCardModel>
)

/**
 * Data model that holds trip payment method credit card info.
 *
 * @param cardHolderName the card holder name of this credit card.
 * @param number the card number for this credit card.
 * @param lastFourDigits the last four digits of this credit card.
 * @param creditCardTypeCode the type code of this credit card, e.g. "V".
 * @param creditCardTypeDescription the type description of this credit card, e.g. "Visa".
 * @param expirationMonth - the month the credit card expires
 * @param expirationYear - the year the credit card expires
 */
data class TripsCreditCardModel(
        val cardHolderName: String,
        val number: String,
        val lastFourDigits: String,
        val creditCardTypeCode: String,
        val creditCardTypeDescription: String,
        val expirationMonth: Int?,
        val expirationYear: Int?
) {
    companion object {
        private const val CENTURY = 100
    }

    /**
     * DTT will be passing back 2 digit year for expiration date while modify requires the 4 digit
     * year this function converts the 2 digit year to 4 digits by using the current year to get the
     * century then adding the 2 digit year.
     * Example `expirationYear == 29` and `currentYear == 2025`
     * new expirationYear = `2025 / 100 * 100` = `2000 + 29` = `2029`
     */
    fun getConvertedExpirationYear(): Int? = expirationYear?.let { year ->
        if (year < CENTURY) {
            //Get the current year then
            val currentYear = Calendar.getInstance().get(Calendar.YEAR)
            //Math here clears the last 2 digits ex. 2025 becomes 2000
            val currentCentury = currentYear / CENTURY * CENTURY
            //Add the 2 digit year to the century ex. 2000 + 25 = 2025
            currentCentury + year
        } else {
            year
        }
    }
}

/**
 * Data model that holds trip's product details info.
 *
 * @param rateName the name for rate, i.e. member exclusive offer.
 * @param rateDescription a short description for this rate.
 * @param productTerms the terms & conditions for the product. NULL in error scenarios
 */
data class TripsProductDetailsModel(
        val rateName: String,
        val rateDescription: String,
        val productTerms: ProductTermsModel?,
        val rateSegment: RateSegment
)

/**
 * Data model that holds trip's room details info.
 *
 * @param roomName the hotel room name.
 * @param roomDescription the hotel room description.
 * @param roomNumber showing room number for current reservation
 * @param roomDirections the directions to the room.
 * @param roomType the product room type.
 * @param lockVendor mobile key vendor
 * @param keyTimeIssued key issued time stamp
 * @param roomAddOns the hotel room add ons available for a specific room/rate. Feather pillows, pull away, etc
 */
data class TripsRoomDetailsModel(
        val roomName: String,
        val roomDescription: String,
        val roomNumber: String,
        val roomDirections: String,
        val roomType: String,
        val lockVendor: MobileKeyVendor?,
        val keyTimeIssued: String?,
        val roomAddOns: List<RoomAddOn>,
        val mobileKeyStatus: MobileKeyStatus?,
        val isRoomNumberHidden: Boolean = true
) {
    fun getRoomNameAndDescription() = listOfNotNull(roomName, roomDescription)
            .filter { str -> str.isNotBlank() }.joinToString()
}

/**
 *
 * Data Model that holds the trip's currency info
 *
 * @property isCurrencyChangeAllowed true if property allows the user to modify their currency for their trip
 * This property should only be used when [FeatureFlagEntry.MRT_DTT_TRIPS_DOMAIN_ENABLED] is Recipe B/C.
 * As such, a null value should be treated as unknown.
 * @property currencyCode the selected currency code
 * @property altCurrencyCode alternative currency code
 */
data class TripsCurrencyModel(
        val isCurrencyChangeAllowed: Boolean?,
        val currencyCode: String,
        val altCurrencyCode: String?,
)

/**
 * Data model that holds trip's primary guest info
 *
 * @property emailAddress guest email address
 * @property firstName guest first name
 * @property lastName guest last name
 * @property phoneNumber guest phone number
 * @property numberInParty the number of guests staying during this trip (including children)
 * @property countryCode guest country code
 * @property country guest country description
 * @property addressLine1 guest address
 * @property addressLine2 guest address additional info
 * @property city guest city
 * @property stateProvince guest city or province info
 * @property postalCode guest postal code
 * @property addressTypeCode type of address such as home, office
 * @property childAges Ages of children in party
 */
data class TripsPrimaryGuestInfo(
    val emailAddress: String,
    val firstName: String,
    val lastName: String,
    val phoneNumber: String,
    val numberInParty: Int,
    val countryCode: String,
    @Deprecated(
        "No longer available as part of DTT. If country name is needed, derive from countryCode"
    )
    val country: String? = null,
    val addressLine1: String,
    val addressLine2: String,
    val city: String,
    val stateProvince: String,
    val postalCode: String,
    val addressTypeCode: String,
    val childAges: List<Int> = emptyList()
)

/**
 * Data model that provides housekeeping details of the trip.
 *
 * @property serviceLevelCode Unique identifier for selections.
 * @property serviceSource Source of selections (booking | Check in | etc)
 * @property optionSelected Opt In or Out selection
 * @property frequencyCode housekeeping (daily | every other day | none) selection
 * @property isModifiable Whether the guest's housekeeping selection can be modified during the check-in flow.
 *  This property should only be used when [FeatureFlagEntry.MRT_DTT_TRIPS_DOMAIN_ENABLED] is Recipe B/C.
 *  As such, a null value should be treated as unknown.
 * @property propertyPlan The property's housekeeping plan, e.g. Plan A.
 *  This property should only be used when [FeatureFlagEntry.MRT_DTT_TRIPS_DOMAIN_ENABLED] is Recipe B/C.
 *  As such, a null value should be treated as unknown.
 *  @property isHousekeepingOffered Indicator of whether the property offers housekeeping services for guests during their stay.
 *  This property should only be used when [FeatureFlagEntry.MRT_DTT_TRIPS_DOMAIN_ENABLED] is Recipe B/C.
 *  As such, a null value should be treated as unknown.
 */
data class TripsHousekeepingDetails(
        val serviceLevelCode: String,
        val serviceSource: String,
        val optionSelected: HousekeepingSelection,
        val frequencyCode: String,
        val isModifiable: Boolean?,
        val propertyPlan: HousekeepingType?,
        val isHousekeepingOffered: Boolean?
)

/**
 * Data model that holds information pertaining to an individual shared mobile key.
 *
 * @property recipientNickName the recipient's nickname.
 * @property recipientGivenName the recipient's first name.
 * @property recipientSurname the recipient's last name.
 * @property sharedKeyToken the recipient's last name.
 * @property sharedKeyStatus the status of shared key.
 * @property sharedKeyDownloaded whether the shared key has been downloaded.
 */
data class SharedKeyInfoModel(
        val recipientNickName: String,
        val recipientGivenName: String,
        val recipientSurname: String,
        val sharedKeyToken: String,
        val sharedKeyStatus: SharedKeyStatus,
        val sharedKeyDownloaded: Boolean
) {

    /**
     * Returns the recipient's first and last name when it is available otherwise fallback to nickname.
     * TODO: Add Refresh logic as part of MVP+ to update SharedKeyInfoModel or TripDetailsModel on Notifications received
     */
    val recipientName: String
        get() = if (
            recipientGivenName.isBlank() ||
            recipientSurname.isBlank()
        ) {
            recipientNickName
        } else {
            "$recipientGivenName $recipientSurname"
        }
}

/**
 * Stores the value and read state of a [TripUpdate]
 */
data class TripUpdateModel(
        val tripUpdate: TripUpdate,
        val isRead: Boolean = false
)

enum class TripUpdate(val type: TripUpdateType) {
    THANKS_FOR_STAYING(TripUpdateType.INFO),
    THANKS_FOR_STAYING_OTA(TripUpdateType.INFO),
    LEARN_MORE(TripUpdateType.MOBILE_KEY),
    REQUESTED_MOBILE_KEY(TripUpdateType.MOBILE_KEY),
    FRONT_DESK(TripUpdateType.MOBILE_KEY),
    SHARE_MOBILE_KEY(TripUpdateType.MOBILE_KEY),
    ALL_SET(TripUpdateType.MOBILE_KEY),
    REQUESTED_CHECK_IN_MODIFIABLE(TripUpdateType.LATE_CHECK_OUT),
    GRANTED_CHECK_IN_MODIFIABLE(TripUpdateType.LATE_CHECK_OUT),
    GRANTED_CHECK_OUT_ELIGIBLE(TripUpdateType.LATE_CHECK_OUT),
    REQUESTED_CHECK_OUT_ELIGIBLE(TripUpdateType.LATE_CHECK_OUT),
    NOT_REQUESTED_CHECK_OUT_ELIGIBLE(TripUpdateType.LATE_CHECK_OUT),
    APPROVED(TripUpdateType.SUITE_NIGHT_AWARD),
    DENIED(TripUpdateType.SUITE_NIGHT_AWARD),
    PENDING(TripUpdateType.SUITE_NIGHT_AWARD),
    ELIGIBLE(TripUpdateType.SUITE_NIGHT_AWARD),
    NOT_ELIGIBLE(TripUpdateType.SUITE_NIGHT_AWARD);

    companion object {
        fun forNUATripStatus(nuaStatus: NUATripStatus?): TripUpdate? = when (nuaStatus) {
            NUATripStatus.APPROVED -> APPROVED
            NUATripStatus.DENIED -> DENIED
            NUATripStatus.PENDING -> PENDING
            NUATripStatus.ELIGIBLE -> ELIGIBLE
            NUATripStatus.NOT_ELIGIBLE -> NOT_ELIGIBLE
            else -> null
        }
    }
}

enum class TripUpdateType {
    INFO,
    MOBILE_KEY,
    LATE_CHECK_OUT,
    SUITE_NIGHT_AWARD
}

enum class HousekeepingSelection {
    NONE,
    ACCEPTED,
    DECLINED
}

/**
 * Determines what type of reservation was booked whether a
 * group reservation or by an individual
 */
enum class ReservationType(val type: String) {
    GROUP("GROUP"),
    INDIVIDUAL("INDIVIDUAL");

    companion object {
        fun getReservationType(reservationType: String?): ReservationType? =
            reservationType?.let { type ->
                entries.find { it.type.equals(type, true) }
        }
    }
}

/**
 * Determines if chat services are available at the trip's property.
 */
fun TripDetailsModel.isChatSupported(): Boolean = guestServices.any { guestServiceModel ->
    DEFAULT_GUEST_SERVICE_ID.equals(guestServiceModel.categoryCode, true)
}.getOrFalse()

/**
 * Whether the property supports key sharing.
 *
 * This function is needed to handle differences in how [TripDetailsModel.isKeyShareEligible]
 * is used between ACRS and MARSHA. @see [TripDetailsModel.isKeyShareEligible].
 */
fun TripDetailsModel.isKeyShareSupported(): Boolean =
        (isKeyShareEligible || sharedKeys.isNotEmpty())

/**
 * Determines if a trip has unread updates
 */
fun TripDetailsModel.hasUnreadUpdates(): Boolean = updates.values.any { !it.isRead }

/**
 * Determines if the reservation is a multi-room res
 */
fun TripDetailsModel.isMultiRoomReservation(): Boolean = numberOfRooms > 1
