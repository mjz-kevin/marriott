package com.marriott.mrt.v10.core.util.gql_fragment_extensions.trips

import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.StayFields
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.v10.core.persistence.models.mobile_key.DeviceRegistrationStatus
import com.marriott.mrt.v10.core.persistence.models.shared_key.SharedKeyStatus
import com.marriott.mrt.v10.core.persistence.models.trips.HousekeepingSelection
import com.marriott.mrt.v10.core.persistence.models.trips.SharedKeyInfoModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripsHousekeepingDetails
import com.marriott.mrt.v10.core.persistence.models.trips.TripsParkingModel
import com.marriott.mrt.v10.model.property.PropertyHousekeepingModel

/**
 * Get the device registration status.
 *
 * @return the [DeviceRegistrationStatus]
 */
fun StayFields.deviceRegistrationStatus() = DeviceRegistrationStatus.from(
        digitalKeyRegistrationStatus?.codeDescriptionFields?.code
)

/**
 * Maps the stay's housekeeping data to a [TripsHousekeepingDetails] model.
 *
 * Fields not present in the API response fall back to values from [existingModel].
 * Note: `propertyPlan`, `isModifiable`, and `isHousekeepingOffered` are not provided by
 * the legacy trip details call and always return `null`.
 *
 * @param existingModel the previously cached housekeeping details used as defaults
 * @return a [TripsHousekeepingDetails] with merged API and cached values
 */
fun StayFields.Housekeeping?.toHousekeepingDetails(
        existingModel: TripsHousekeepingDetails?
) = TripsHousekeepingDetails(
        serviceLevelCode = this?.serviceLevel?.codeDescriptionFields?.code.getOrDefault(
                existingModel?.serviceLevelCode
        ),
        serviceSource = this?.source.getOrDefault(existingModel?.serviceSource),
        optionSelected = getHousekeepingSelection(
                optionSelection = this?.optionSelected,
                existingModelSelection = existingModel?.optionSelected
        ),
        frequencyCode = this?.frequency?.codeDescriptionFields?.code.getOrDefault(
                existingModel?.frequencyCode,
        ),
        // this field is not provided by legacy trip details call
        propertyPlan = null,
        // this field is not provided by legacy trip details call
        isModifiable = null,
        // this field is not provided by legacy trip details call
        isHousekeepingOffered = null
)

/**
 * Resolves the [HousekeepingSelection] from the raw option string, falling back to the
 * existing model's selection or [HousekeepingSelection.NONE].
 *
 * @param optionSelection the raw housekeeping option ID from the API (e.g. plan B opt-in, plan A opt-out)
 * @param existingModelSelection the previously cached selection to use as a fallback
 * @return the resolved [HousekeepingSelection]
 */
private fun getHousekeepingSelection(
        optionSelection: String?,
        existingModelSelection: HousekeepingSelection?
): HousekeepingSelection = optionSelection?.let {
    when (it) {
        PropertyHousekeepingModel.PLAN_B_OPT_IN_ID -> HousekeepingSelection.ACCEPTED
        PropertyHousekeepingModel.PLAN_A_OPT_OUT_ID -> HousekeepingSelection.DECLINED
        else -> HousekeepingSelection.NONE
    }
} ?: existingModelSelection ?: HousekeepingSelection.NONE

/**
 * Maps shared key information from [StayFields] to a list of [SharedKeyInfoModel].
 *
 * Null entries in the list are filtered out. Safe to call on a `null` receiver.
 *
 * @return a list of [SharedKeyInfoModel]; empty if the receiver is `null` or contains only `null` entries
 */
fun List<StayFields.SharedKeyInformation?>?.toSharedKeysList(): List<SharedKeyInfoModel> =
        this?.filterNotNull()?.map {
            SharedKeyInfoModel(
                    recipientNickName = it.recipientNickName.orEmpty(),
                    recipientGivenName = it.recipientGivenName.orEmpty(),
                    recipientSurname = it.recipientSurname.orEmpty(),
                    sharedKeyToken = it.sharedKeyToken.orEmpty(),
                    sharedKeyStatus = SharedKeyStatus.from(it.sharedKeyStatus.orEmpty()),
                    sharedKeyDownloaded = it.sharedKeyDownloaded.getOrFalse()
            )
        }.orEmpty()

/**
 * Maps parking options from [StayFields] to a list of [TripsParkingModel].
 *
 * Each option is matched by code to its corresponding entry in [existingModelList]
 * to provide fallback defaults for missing fields. Location values are trimmed.
 *
 * @param existingModelList the previously cached parking options used for fallback values
 * @return a list of [TripsParkingModel]; empty if the receiver is `null`
 */
fun List<StayFields.ParkingOption>?.toParkingOptions(
        existingModelList: List<TripsParkingModel>?
): List<TripsParkingModel> = this?.map { parkingOption ->
    // find the existing parking option with matching code
    val existingParkingModel = existingModelList?.firstOrNull { it.code == parkingOption.code }
    TripsParkingModel(
            code = parkingOption.code.getOrDefault(existingParkingModel?.code),
            description = parkingOption.description.getOrDefault(existingParkingModel?.description),
            location = parkingOption.location.getOrDefault(existingParkingModel?.location).trim(),
            price = parkingOption.price.getOrDefault(existingParkingModel?.price),
            selected = parkingOption.selected.getOrDefault(existingParkingModel?.selected)
    )
}.orEmpty()
