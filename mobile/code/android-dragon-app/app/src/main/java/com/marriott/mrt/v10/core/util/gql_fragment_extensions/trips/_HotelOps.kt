package com.marriott.mrt.v10.core.util.gql_fragment_extensions.trips

import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidHotelOpsStay
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsDigitalKeyInfoStatus
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsHouseKeepingOption
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsStayReservationStatus
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsStayServiceCategoryType
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.v10.core.persistence.models.mobile_key.DeviceRegistrationStatus
import com.marriott.mrt.v10.core.persistence.models.trips.HousekeepingSelection
import com.marriott.mrt.v10.core.persistence.models.trips.ServiceRequestCategoryType
import com.marriott.mrt.v10.core.persistence.models.trips.TripsHousekeepingDetails
import com.marriott.mrt.v10.core.persistence.models.trips.TripsParkingModel
import com.marriott.mrt.v10.model.property.HousekeepingType
import com.marriott.mrt.v10.model.property.PropertyHousekeepingModel

private const val HOUSEKEEPING_PLAN_A = "PLAN_A"
private const val HOUSEKEEPING_PLAN_B = "PLAN_B"
private const val HOUSEKEEPING_DAILY = "Daily"
private const val HOUSEKEEPING_EVERY_OTHER_DAY = "Every Other Day"

/**
 * Determines if the stay is eligible for an in-stay mobile key request (a key request made after check-in).
 *
 * Eligibility requires all three conditions:
 * - The property supports digital key ([EligibilityInfo.canRequestDigitalKey])
 * - The reservation is currently checked in ([HotelOpsStayReservationStatus.CHECKED_IN_HOUSE])
 * - The digital key status is [HotelOpsDigitalKeyInfoStatus.ELIGIBLE] (e.g. MK not already requested)
 *
 * @return `true` if all eligibility criteria are met
 */
fun AndroidHotelOpsStay.getInStayMobileKeyEligible(): Boolean =
        eligibilityInfo?.canRequestDigitalKey == true &&
                HotelOpsStayReservationStatus.CHECKED_IN_HOUSE == stayStatus?.reservationStayStatus?.reservationStatus &&
                HotelOpsDigitalKeyInfoStatus.ELIGIBLE == digitalKeyInfo?.keyStatus

/**
 * Maps a DTT [HotelOpsHouseKeepingOption] to a [HousekeepingSelection] enum.
 *
 * - Plan B opt-in maps to [HousekeepingSelection.ACCEPTED]
 * - Plan A opt-out maps to [HousekeepingSelection.DECLINED]
 * - Any other value (including `null`) maps to [HousekeepingSelection.NONE]
 *
 * @return the corresponding [HousekeepingSelection]
 */
fun HotelOpsHouseKeepingOption?.toHousekeepingSelection(): HousekeepingSelection =
        this?.rawValue.orEmpty().let {
            when (it) {
                PropertyHousekeepingModel.DTT_PLAN_B_OPT_IN_ID -> HousekeepingSelection.ACCEPTED
                PropertyHousekeepingModel.DTT_PLAN_A_OPT_OUT_ID -> HousekeepingSelection.DECLINED
                else -> HousekeepingSelection.NONE
            }
        }

/**
 * Maps parking option data from the [AndroidHotelOpsStay] GraphQL fragment to a list of [TripsParkingModel].
 *
 * Null entries in the list are filtered out. Each parking option's selected state, price,
 * and location (trimmed of whitespace) are preserved.
 *
 * @return a list of [TripsParkingModel]; empty if no valid parking options exist
 */
fun List<AndroidHotelOpsStay.ParkingOption?>.toParkingOptions(): List<TripsParkingModel> =
        this.mapNotNull { parkingOption ->
            parkingOption?.androidParkingOption?.let { option ->
                TripsParkingModel(
                        code = option.code.orEmpty(),
                        description = option.description.orEmpty(),
                        location = option.location.orEmpty().trim(),
                        price = option.price.orEmpty(),
                        selected = option.isSelected.getOrFalse()
                )
            }
        }

/**
 * Get the device registration status.
 *
 * @return the [DeviceRegistrationStatus]
 */
fun AndroidHotelOpsStay.EligibilityInfo.deviceRegistrationStatus() =
        if (isDeviceRegistered.getOrFalse()) {
            DeviceRegistrationStatus.REGISTERED
        } else {
            DeviceRegistrationStatus.NOT_REGISTERED
        }

/**
 * Maps the stay's housekeeping data to a [TripsHousekeepingDetails] model.
 *
 * Combines service level, source, option selected, frequency, modifiability,
 * and the derived [HousekeepingType] plan. Safe to call on a `null` receiver.
 *
 * @return a fully populated [TripsHousekeepingDetails]
 */
fun AndroidHotelOpsStay?.toHousekeepingDetails() = TripsHousekeepingDetails(
        serviceLevelCode = this?.houseKeeping?.serviceLevel?.rawValue.orEmpty(),
        serviceSource = this?.houseKeeping?.source.orEmpty(),
        optionSelected = this?.houseKeeping?.optionSelected.toHousekeepingSelection(),
        frequencyCode = this?.houseKeeping?.frequency.orEmpty(),
        isModifiable = this?.houseKeeping?.isModifiable.getOrFalse(),
        propertyPlan = this?.houseKeeping.getHousekeepingPlanType(),
        isHousekeepingOffered = this?.eligibilityInfo?.isHouseKeepingServiceOffered.getOrFalse()
)

/**
 * Determines the [HousekeepingType] based on the plan identifier and frequency.
 *
 * - Plan A with "Every Other Day" frequency maps to [HousekeepingType.PLAN_A_EVERY_OTHER_DAY]
 * - Plan A with "Daily" frequency maps to [HousekeepingType.PLAN_A_DAILY]
 * - Plan B (any frequency) maps to [HousekeepingType.PLAN_B]
 * - Any other combination returns `null`
 *
 * @return the resolved [HousekeepingType], or `null` if unrecognized
 */
private fun AndroidHotelOpsStay.HouseKeeping?.getHousekeepingPlanType(): HousekeepingType? {
    val frequency = this?.frequency
    val plan = this?.plan

    return when {
        plan == HOUSEKEEPING_PLAN_A && frequency == HOUSEKEEPING_EVERY_OTHER_DAY -> HousekeepingType.PLAN_A_EVERY_OTHER_DAY
        plan == HOUSEKEEPING_PLAN_A && frequency == HOUSEKEEPING_DAILY -> HousekeepingType.PLAN_A_DAILY
        plan == HOUSEKEEPING_PLAN_B -> HousekeepingType.PLAN_B
        else -> null
    }
}

/**
 * Maps a UXL [HotelOpsStayServiceCategoryType] enum to the corresponding app-side [ServiceRequestCategoryType].
 *
 * Covers towels, bedding & pillows, bath amenities, room amenities, housekeeping,
 * valet, luggage, wake-up call, laundry/dry-cleaning, crib delivery, shoe shine,
 * and chat-with-us categories.
 *
 * @return the matching [ServiceRequestCategoryType], or `null` if the service type is unrecognized
 */
@Suppress("LongMethod")
fun HotelOpsStayServiceCategoryType.toServiceRequestCategoryType(): ServiceRequestCategoryType? =
        when (this) {
            //Request Additional Towels
            HotelOpsStayServiceCategoryType.TOWELS -> ServiceRequestCategoryType.TOWELS_CATEGORY
            HotelOpsStayServiceCategoryType.BATH_TOWEL -> ServiceRequestCategoryType.BATH_TOWEL_SUB_CATEGORY
            HotelOpsStayServiceCategoryType.HAND_TOWEL -> ServiceRequestCategoryType.HAND_TOWEL_SUB_CATEGORY
            HotelOpsStayServiceCategoryType.WASHCLOTH -> ServiceRequestCategoryType.WASH_CLOTH_TOWEL_SUB_CATEGORY
            HotelOpsStayServiceCategoryType.BATH_MAT -> ServiceRequestCategoryType.BATH_MAT_TOWEL_SUB_CATEGORY
            HotelOpsStayServiceCategoryType.ROBE -> ServiceRequestCategoryType.ROBE_TOWEL_SUB_CATEGORY

            // Bedding and Pillow
            HotelOpsStayServiceCategoryType.BEDDING_AND_PILLOWS -> ServiceRequestCategoryType.BEDDING_AND_PILLOW_CATEGORY
            HotelOpsStayServiceCategoryType.FEATHER_PILLOW -> ServiceRequestCategoryType.FEATHER_PILLOW_BEDDING_AND_PILLOW_SUB_CATEGORY
            HotelOpsStayServiceCategoryType.FOAM_PILLOW -> ServiceRequestCategoryType.FOAM_PILLOW_BEDDING_AND_PILLOW_SUB_CATEGORY
            HotelOpsStayServiceCategoryType.BLANKET -> ServiceRequestCategoryType.BLANKET_BEDDING_AND_PILLOW_SUB_CATEGORY
            HotelOpsStayServiceCategoryType.SHEET_SET -> ServiceRequestCategoryType.SHEET_SET_BEDDING_AND_PILLOW_SUB_CATEGORY

            //Bath Amenities
            HotelOpsStayServiceCategoryType.BATH_AMENITIES -> ServiceRequestCategoryType.BATH_AMENITIES_CATEGORY
            HotelOpsStayServiceCategoryType.BATH_SALT -> ServiceRequestCategoryType.BATH_SALT_BATH_AMENITIES_SUB_CATEGORY
            HotelOpsStayServiceCategoryType.BODY_LOTION -> ServiceRequestCategoryType.BODY_LOTION_BATH_AMENITIES_SUB_CATEGORY
            HotelOpsStayServiceCategoryType.BODY_WASH -> ServiceRequestCategoryType.BODY_WASH_BATH_AMENITIES_SUB_CATEGORY
            HotelOpsStayServiceCategoryType.COMB -> ServiceRequestCategoryType.COMB_BATH_AMENITIES_SUB_CATEGORY
            HotelOpsStayServiceCategoryType.CONDITIONER -> ServiceRequestCategoryType.CONDITIONER_BATH_AMENITIES_SUB_CATEGORY
            HotelOpsStayServiceCategoryType.COTTON_ROUNDS -> ServiceRequestCategoryType.COTTON_ROUNDS_BATH_AMENITIES_SUB_CATEGORY
            HotelOpsStayServiceCategoryType.COTTON_SWABS -> ServiceRequestCategoryType.COTTON_SWABS_BATH_AMENITIES_SUB_CATEGORY
            HotelOpsStayServiceCategoryType.DENTAL_KIT -> ServiceRequestCategoryType.DENTAL_KIT_BATH_AMENITIES_SUB_CATEGORY
            HotelOpsStayServiceCategoryType.EMERY_BOARD -> ServiceRequestCategoryType.EMERY_BOARD_BATH_AMENITIES_SUB_CATEGORY
            HotelOpsStayServiceCategoryType.FACIAL_CLEANSER -> ServiceRequestCategoryType.FACE_WASH_BATH_AMENITIES_SUB_CATEGORY
            HotelOpsStayServiceCategoryType.HAIR_GEL -> ServiceRequestCategoryType.HAIR_GEL_BATH_AMENITIES_SUB_CATEGORY
            HotelOpsStayServiceCategoryType.HAIRBRUSH -> ServiceRequestCategoryType.HAIRBRUSH_BATH_AMENITIES_SUB_CATEGORY
            HotelOpsStayServiceCategoryType.LOOFAH -> ServiceRequestCategoryType.LOOFAH_BATH_AMENITIES_SUB_CATEGORY
            HotelOpsStayServiceCategoryType.MAKEUP_REMOVER_WIPE -> ServiceRequestCategoryType.MAKEUP_REMOVER_BATH_AMENITIES_SUB_CATEGORY
            HotelOpsStayServiceCategoryType.MOUTHWASH -> ServiceRequestCategoryType.MOUTHWASH_BATH_AMENITIES_SUB_CATEGORY
            HotelOpsStayServiceCategoryType.NAIL_POLISH_REMOVER -> ServiceRequestCategoryType.NAIL_POLISH_REMOVER_BATH_AMENITIES_SUB_CATEGORY
            HotelOpsStayServiceCategoryType.RAZOR -> ServiceRequestCategoryType.RAZOR_BATH_AMENITIES_SUB_CATEGORY
            HotelOpsStayServiceCategoryType.SEWING_KIT -> ServiceRequestCategoryType.SEWING_KIT_BATH_AMENITIES_SUB_CATEGORY
            HotelOpsStayServiceCategoryType.SHAMPOO -> ServiceRequestCategoryType.SHAMPOO_BATH_AMENITIES_SUB_CATEGORY
            HotelOpsStayServiceCategoryType.SHAVE_CREAM -> ServiceRequestCategoryType.SHAVING_CREAM_BATH_AMENITIES_SUB_CATEGORY
            HotelOpsStayServiceCategoryType.SHAVING_KIT -> ServiceRequestCategoryType.SHAVING_KIT_BATH_AMENITIES_SUB_CATEGORY
            HotelOpsStayServiceCategoryType.SHOE_POLISHER -> ServiceRequestCategoryType.SHOE_SHINE_BATH_AMENITIES_SUB_CATEGORY
            HotelOpsStayServiceCategoryType.SHOWER_CAP -> ServiceRequestCategoryType.SHOWER_CAP_BATH_AMENITIES_SUB_CATEGORY
            HotelOpsStayServiceCategoryType.SOAP -> ServiceRequestCategoryType.SOAP_BATH_AMENITIES_SUB_CATEGORY
            HotelOpsStayServiceCategoryType.STAIN_REMOVER -> ServiceRequestCategoryType.STAIN_REMOVER_BATH_AMENITIES_SUB_CATEGORY
            HotelOpsStayServiceCategoryType.TOOTHBRUSH -> ServiceRequestCategoryType.TOOTHBRUSH_BATH_AMENITIES_SUB_CATEGORY
            HotelOpsStayServiceCategoryType.TOOTHPASTE -> ServiceRequestCategoryType.TOOTHPASTE_BATH_AMENITIES_SUB_CATEGORY
            HotelOpsStayServiceCategoryType.VANITY_KIT -> ServiceRequestCategoryType.VANITY_BATH_AMENITIES_SUB_CATEGORY

            // Room Amenities
            HotelOpsStayServiceCategoryType.ROOM_AMENITIES -> ServiceRequestCategoryType.ROOM_AMENITIES_CATEGORY
            HotelOpsStayServiceCategoryType.POWER_ADAPTER -> ServiceRequestCategoryType.POWER_ADAPTER_SET_ROOM_AMENITIES_SUB_CATEGORY
            HotelOpsStayServiceCategoryType.MINIBAR_REFILL -> ServiceRequestCategoryType.MINIBAR_REFILL_ROOM_AMENITIES_SUB_CATEGORY
            HotelOpsStayServiceCategoryType.TEA_COFFEE_REPLENISHMENT -> ServiceRequestCategoryType.TEA_COFFEE_REPLENISHMENT_ROOM_AMENITIES_SUB_CATEGORY
            HotelOpsStayServiceCategoryType.EXTRA_HANGERS -> ServiceRequestCategoryType.HANGERS_ROOM_AMENITIES_SUB_CATEGORY
            HotelOpsStayServiceCategoryType.SLIPPERS -> ServiceRequestCategoryType.SLIPPERS_ROOM_AMENITIES_SUB_CATEGORY
            HotelOpsStayServiceCategoryType.BATHROBE -> ServiceRequestCategoryType.BATHROBE_ROOM_AMENITIES_SUB_CATEGORY
            HotelOpsStayServiceCategoryType.HYPERICE_KIT -> ServiceRequestCategoryType.HYPERICE_KIT_ROOM_AMENITIES_SUB_CATEGORY
            HotelOpsStayServiceCategoryType.BALA_KIT -> ServiceRequestCategoryType.BALA_KIT_ROOM_AMENITIES_SUB_CATEGORY

            //Request Services
            HotelOpsStayServiceCategoryType.EXTRA_HOUSEKEEPING -> ServiceRequestCategoryType.HOUSEKEEPING_CATEGORY
            HotelOpsStayServiceCategoryType.VALET -> ServiceRequestCategoryType.VALET_CATEGORY
            HotelOpsStayServiceCategoryType.LUGGAGE_ASSISTANCE -> ServiceRequestCategoryType.LUGGAGE_CATEGORY

            //Wake-Up Call
            HotelOpsStayServiceCategoryType.WAKE_UP_CALL -> ServiceRequestCategoryType.WAKEUP_CALL_CATEGORY
            HotelOpsStayServiceCategoryType.SET_TIME -> ServiceRequestCategoryType.SET_TIME_SUB_CATEGORY

            //Laundry/ Dry Cleaning
            HotelOpsStayServiceCategoryType.LAUNDRY_DRY_CLEANING -> ServiceRequestCategoryType.LAUNDRY_DRY_CLEANING_CATEGORY

            //Crib Delivery
            HotelOpsStayServiceCategoryType.CRIB_DELIVERY -> ServiceRequestCategoryType.CRIB_DELIVERY_CATEGORY

            //Show Shine
            HotelOpsStayServiceCategoryType.SHOE_SHINE -> ServiceRequestCategoryType.SHOE_SHINE_CATEGORY

            //Chat With Us
            HotelOpsStayServiceCategoryType.CHAT_WITH_US -> ServiceRequestCategoryType.GUEST_CHAT_SERVICE_CATEGORY

            else -> null
        }
