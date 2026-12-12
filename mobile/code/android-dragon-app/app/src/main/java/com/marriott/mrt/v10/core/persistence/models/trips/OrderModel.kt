package com.marriott.mrt.v10.core.persistence.models.trips

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey
import androidx.room.Relation
import com.marriott.lockframework.v2.model.MobileKeyVendor
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.core.persistence.models.mobile_key.DeviceRegistrationStatus
import com.marriott.mrt.v10.core.persistence.models.mobile_key.MobileKeyStatus
import com.marriott.mrt.v10.core.persistence.models.reservation.NonRoomProduct
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePointsPrice
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.core.persistence.models.reservation.RoomAddOn

/**
 * A DTT optimized representation of an Order that will replace
 * [TripDetailsModel].
 *
 * Note: While in concept, Order ID should be unique and the primary key.
 * This cannot be fully relied upon due to migrated orders/reservations. In this case,
 * the Order ID coming back from OrderByStatus will be the ACRS Order ID while the
 * OrderByConfirmation call will return the primary trip id resulting in a mismatch.
 * Order ID can become a primary key once all properties have been migrated to ACRS.
 */

/**
 * The [OrderModel] is the root data class that holds information
 * on the order as well as all reservation(s) information.
 */
data class OrderModel(
    @Embedded val details: OrderDetails,
    @Relation(
        parentColumn = "primaryTripId",
        entityColumn = "primaryTripId"
    ) val basicInfo: OrderBasicInfo,
    @Relation(
        entity = ReservationBasicInfo::class,
        parentColumn = "orderId",
        entityColumn = "parentOrderId"
    )
    val reservations: List<ReservationDetails>,
)

/**
 * Order level details that is retrieved as part of the
 * OrderByConfirmation call.
 */
@Entity
data class OrderDetails(
    val orderId: String,
    @PrimaryKey val primaryTripId: String,
    val customerId: String?,
    val numberOfRooms: Int?,
    val fees: List<RatePrice>?,
    val pointsGrandTotal: RatePointsPrice?,
    val grandTotal: RatePrice?,
    val totalTaxes: RatePrice?,
    val uxlMigrationStatus: String? = null
) : BaseModel(currentModelVersion = 1)

/**
 * Basic order information retrieved as part of the
 * customer's active trips call, OrderByStatus.
 */
@Entity
data class OrderBasicInfo(
    val orderId: String,
    @PrimaryKey val primaryTripId: String,
    val itemId: String,
    val propertyCode: String,
    val startDate: String,
    val endDate: String,
    val primaryCancellationNumber: String? = null
) : BaseModel(currentModelVersion = 1)

/**
 * The [ReservationDetails] is the root data class for a
 * specific reservation in an order.
 */
data class ReservationDetails(
    @Embedded val basicInfo: ReservationBasicInfo,
    @Relation(
        parentColumn = "tripId",
        entityColumn = "tripId"
    ) val stayInfo: ReservationStayInfo?,
    @Relation(
        parentColumn = "tripId",
        entityColumn = "tripId"
    ) val mobileKeyInfo: ReservationMobileKeyInfo?
) {
    @Ignore
    val tripStatus = Status.getTripStatus(
        basicInfo = basicInfo,
        guestStayStatus = stayInfo?.guestStayStatus,
        reservationStatus = stayInfo?.reservationStatus
    )
}

/**
 * A reservation's basic information.
 */
@Entity
data class ReservationBasicInfo(
    @PrimaryKey
    val tripId: String,
    val parentOrderId: String,
    val migratedTripId: String,
    val propertyCode: String,
    val cancellationNumber: String? = null,
    val startDate: String,
    val endDate: String,
    val lengthOfStay: Int,
    val isRedemption: Boolean,
    val isCancellable: Boolean,
    val isModifiable: Boolean,
    val isVistana: Boolean,
    val isOTA: Boolean,
    val isFliggyReservation: Boolean,
    val agentId: String,
    val creatorId: String,
    val creatorChannelId: String,
    val accertifyTransactionId: String?,
    val primaryGuestInfo: TripsPrimaryGuestInfo,
    val roomAddOns: List<RoomAddOn>,
    @Embedded val product: ReservationProduct,
    val paymentMethods: List<TripsPaymentMethodModel>,
    val requestedBy: String?,
    val updates: Map<TripUpdateType, TripUpdateModel> = emptyMap(),
    val sourceOfRate: ProductRateSource? = null,
    val reservationRevisionNumber: Int? = null
) : BaseModel(currentModelVersion = 1)

/**
 * OSD Stay information for a reservation. This information
 * will only be available when the start date is within 14 days.
 */
@Entity
data class ReservationStayInfo(
    @PrimaryKey val tripId: String,
    val stayStatus: StayStatus,
    val guestStayStatus: GuestStayStatus,
    val reservationStatus: ReservationStatus,
    val isMobileDiningEnabled: Boolean,
    val isMobileKeySupported: Boolean,
    val isInStayMobileKeyEligible: Boolean,
    val isNewServiceRequestAvailable: Boolean,
    val isPropertyMigrated: Boolean?,
    val isLateCheckoutConfirmed: Boolean,
    val hasUserSetCheckOutTime: Boolean,
    val hasGuestSkippedTheDesk: Boolean,
    val mobileKeyRegistrationStatus: DeviceRegistrationStatus?,
    val estimatedTimeOfArrival: String,
    val estimatedTimeOfDeparture: String,
    @Embedded val roomDetails: ReservationRoomDetailsModel,
    val serviceRequests: List<ServiceRequestModel>,
    val guestServices: List<GuestServiceModel>,
    val parkingOptions: List<TripsParkingModel>,
    val currency: TripsCurrencyModel,
    val housekeeping: TripsHousekeepingDetails,
) : BaseModel(currentModelVersion = 1)

/**
 * OSD Mobile Key information for a specific reservation. This data
 * will not be available until it's 72 hours before the start of the
 * reservation.
 */
@Entity
data class ReservationMobileKeyInfo(
    @PrimaryKey val tripId: String,
    val keyTimeIssued: String?,
    val mobileKeyStatus: MobileKeyStatus?,
    val nonRoomAccessInformation: List<String>,
    val isKeyShareEligible: Boolean,
    val isKeyLinkedToMPG: Boolean,
    val maxKeyShareLimit: Int,
    val sharedKeyTokenExpirationPeriod: String,
    val sharedKeys: List<SharedKeyInfoModel>,
) : BaseModel(currentModelVersion = 1)

/**
 * Information about the product and NRPs associated with a reservation.
 */
data class ReservationProduct(
    val productId: String,
    val roomType: String,
    val roomName: String,
    val roomDescription: String,
    val productDetails: List<TripsProductDetailsModel>,
    val nonRoomProductsSelected: List<NonRoomProduct>,
    val nonRoomProductsAvailable: List<NonRoomProduct>,
    val reservationType: ReservationType?
) {
    fun getRoomNameAndDescription() = listOfNotNull(roomName, roomDescription)
        .filter { str -> str.isNotBlank() }.joinToString()
}

/**
 * Data model that holds a specific reservation's room details info.
 *
 * @param roomNumber showing room number for current reservation
 * @param roomDirections the directions to the room.
 * @param lockVendor mobile key vendor
 */
data class ReservationRoomDetailsModel(
    val roomNumber: String,
    val roomDirections: String,
    val lockVendor: MobileKeyVendor?,
    val isRoomNumberHidden: Boolean = true
)

enum class GuestStayStatus(val key: String) {
    CHECK_IN_ELIGIBLE("CHECK_IN_ELIGIBLE"),
    CHECK_IN_MODIFIABLE("CHECK_IN_MODIFIABLE"),
    CHECK_OUT_ELIGIBLE("CHECK_OUT_ELIGIBLE"),
    NONE("NONE");

    companion object {
        fun from(apiValue: String?): GuestStayStatus = entries.firstOrNull { status ->
            status.key.equals(apiValue, true)
        } ?: NONE
    }
}

enum class ReservationStatus(val key: String) {
    CHECKED_IN_HOUSE("CHECKED_IN_HOUSE"),
    CHECKED_OUT("CHECKED_OUT"),
    PRE_ARRIVAL("PRE_ARRIVAL"),
    UNKNOWN("UNKNOWN__");

    companion object {
        fun from(apiValue: String?): ReservationStatus = entries.firstOrNull { status ->
            status.key.equals(apiValue, true)
        } ?: UNKNOWN
    }
}
