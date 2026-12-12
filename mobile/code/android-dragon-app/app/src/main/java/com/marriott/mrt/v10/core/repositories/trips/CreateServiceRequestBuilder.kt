package com.marriott.mrt.v10.core.repositories.trips

import androidx.annotation.VisibleForTesting
import com.apollographql.apollo3.api.Optional
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCreateStayServiceRequestMutation.Item
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsActiveStayReservationInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsCreateServiceRequestInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsCreateStayServiceInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsCreateStayServiceRequestInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsServiceRequestStatusSummary.SUCCESS
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsSourceChannel
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsStayServiceCategoryType
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.v10.core.networking.graphql_services.services.TripsService
import com.marriott.mrt.v10.core.persistence.models.trips.ServiceRequestCategoryType
import com.marriott.mrt.v10.core.util.NetworkExtensions.toApiError
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.trips.sub_features.service_options.view_model.ServiceOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Builder to perform the create service request flow using new DTT service
 */
class CreateServiceRequestBuilder @Inject constructor(
        private val tripsService: TripsService,
        private val mrtDateResolver: MRTDateResolver
) {
    /**
     * Creates a batch of service requests and sends them off to the new DTT system.
     * @param params required data needed to create a batch of service requests.
     */
    suspend fun createServiceRequest(
            params: DTTCreateServiceRequestParams
    ): Either<Unit, ApiError> = withContext(Dispatchers.IO) {
        val list = params.serviceOptionsList.map {
            HotelOpsCreateServiceRequestInput(
                    service = HotelOpsCreateStayServiceInput(
                            serviceCode = it.categoryType
                                    .toHotelOpsStayServiceCategoryType().toOptional()
                    ).toOptional(),
                    quantity = Optional.presentIfNotNull(it.quantity),
                    requestNote = Optional.presentIfNotNull(it.comment),
                    dueDate = Optional.presentIfNotNull(
                            it.dueDate?.let { dueDate ->
                                mrtDateResolver.dateToString(
                                        dueDate,
                                        formatResolver = R.string.DATE_TIME_WITH_TIME_ZONE
                                )
                            }
                    ),
            )
        }

        when (
            val data = tripsService.createServiceRequests(
                    params = HotelOpsCreateStayServiceRequestInput(
                            orderId = params.orderId.toOptional(),
                            reservation = HotelOpsActiveStayReservationInput(
                                    confirmationNumber = params.confirmationNumber,
                                    arrivalDate = params.arrivalDate,
                                    departureDate = params.departureTime.toOptional(),
                                    propertyCode = params.propertyCode,
                            ),
                            source = HotelOpsSourceChannel.MOBILE,
                            serviceRequests = list
                    )
            )
        ) {
            is Either.Success -> {
                // Unwrap the query result
                val hotelOpsResult = data.value.response?.hotelOperations?.guestServices
                        ?.createStayServiceRequest?.onHotelOpsCreateStayServiceRequest

                // Get the batch result status which can be Partial, Failed or Success.
                // Partial status means the batch contains both successful and failed SRs.
                val batchStatus = hotelOpsResult?.status

                // Search for an item-level error indicating an individual service request failed
                val hasItemError = hotelOpsResult?.items?.any { item ->
                    item.hasError()
                }.getOrFalse()

                if (data.value.hasError || batchStatus != SUCCESS || hasItemError) {
                    Either.Failure(data.value.toApiError())
                } else {
                    Either.Success(Unit)
                }
            }

            is Either.Failure -> {
                Either.Failure(data.reason.toApiError())
            }
        }
    }

    /**
     * Checks if [this] service request item contains an error.
     * The API will return an error in [Item.status] when the service request failed to be created.
     * @return true if an error exists, otherwise false.
     */
    private fun Item?.hasError(): Boolean {
        return this?.status?.isNotEmpty().getOrFalse()
    }
}

data class DTTCreateServiceRequestParams(
        val orderId: String,
        val confirmationNumber: String,
        val propertyCode: String,
        val arrivalDate: String,
        val departureTime: String,
        val serviceOptionsList: List<ServiceOptions>
)

@Suppress("LongMethod")
@VisibleForTesting(otherwise = VisibleForTesting.PRIVATE)
fun ServiceRequestCategoryType?.toHotelOpsStayServiceCategoryType(): HotelOpsStayServiceCategoryType =
        when (this) {
            //Request Additional Towels
            ServiceRequestCategoryType.TOWELS_CATEGORY -> HotelOpsStayServiceCategoryType.TOWELS
            ServiceRequestCategoryType.BATH_TOWEL_SUB_CATEGORY -> HotelOpsStayServiceCategoryType.BATH_TOWEL
            ServiceRequestCategoryType.HAND_TOWEL_SUB_CATEGORY -> HotelOpsStayServiceCategoryType.HAND_TOWEL
            ServiceRequestCategoryType.WASH_CLOTH_TOWEL_SUB_CATEGORY -> HotelOpsStayServiceCategoryType.WASHCLOTH
            ServiceRequestCategoryType.BATH_MAT_TOWEL_SUB_CATEGORY -> HotelOpsStayServiceCategoryType.BATH_MAT
            ServiceRequestCategoryType.ROBE_TOWEL_SUB_CATEGORY -> HotelOpsStayServiceCategoryType.ROBE

            // Bedding and Pillow
            ServiceRequestCategoryType.BEDDING_AND_PILLOW_CATEGORY -> HotelOpsStayServiceCategoryType.BEDDING_AND_PILLOWS
            ServiceRequestCategoryType.FEATHER_PILLOW_BEDDING_AND_PILLOW_SUB_CATEGORY -> HotelOpsStayServiceCategoryType.FEATHER_PILLOW
            ServiceRequestCategoryType.FOAM_PILLOW_BEDDING_AND_PILLOW_SUB_CATEGORY -> HotelOpsStayServiceCategoryType.FOAM_PILLOW
            ServiceRequestCategoryType.BLANKET_BEDDING_AND_PILLOW_SUB_CATEGORY -> HotelOpsStayServiceCategoryType.BLANKET
            ServiceRequestCategoryType.SHEET_SET_BEDDING_AND_PILLOW_SUB_CATEGORY -> HotelOpsStayServiceCategoryType.SHEET_SET

            //Bath Amenities
            ServiceRequestCategoryType.BATH_AMENITIES_CATEGORY -> HotelOpsStayServiceCategoryType.BATH_AMENITIES
            ServiceRequestCategoryType.BATH_SALT_BATH_AMENITIES_SUB_CATEGORY -> HotelOpsStayServiceCategoryType.BATH_SALT
            ServiceRequestCategoryType.BODY_LOTION_BATH_AMENITIES_SUB_CATEGORY -> HotelOpsStayServiceCategoryType.BODY_LOTION
            ServiceRequestCategoryType.BODY_WASH_BATH_AMENITIES_SUB_CATEGORY -> HotelOpsStayServiceCategoryType.BODY_WASH
            ServiceRequestCategoryType.COMB_BATH_AMENITIES_SUB_CATEGORY -> HotelOpsStayServiceCategoryType.COMB
            ServiceRequestCategoryType.CONDITIONER_BATH_AMENITIES_SUB_CATEGORY -> HotelOpsStayServiceCategoryType.CONDITIONER
            ServiceRequestCategoryType.COTTON_ROUNDS_BATH_AMENITIES_SUB_CATEGORY -> HotelOpsStayServiceCategoryType.COTTON_ROUNDS
            ServiceRequestCategoryType.COTTON_SWABS_BATH_AMENITIES_SUB_CATEGORY -> HotelOpsStayServiceCategoryType.COTTON_SWABS
            ServiceRequestCategoryType.DENTAL_KIT_BATH_AMENITIES_SUB_CATEGORY -> HotelOpsStayServiceCategoryType.DENTAL_KIT
            ServiceRequestCategoryType.EMERY_BOARD_BATH_AMENITIES_SUB_CATEGORY -> HotelOpsStayServiceCategoryType.EMERY_BOARD
            ServiceRequestCategoryType.FACE_WASH_BATH_AMENITIES_SUB_CATEGORY -> HotelOpsStayServiceCategoryType.FACIAL_CLEANSER
            ServiceRequestCategoryType.HAIR_GEL_BATH_AMENITIES_SUB_CATEGORY -> HotelOpsStayServiceCategoryType.HAIR_GEL
            ServiceRequestCategoryType.HAIRBRUSH_BATH_AMENITIES_SUB_CATEGORY -> HotelOpsStayServiceCategoryType.HAIRBRUSH
            ServiceRequestCategoryType.LOOFAH_BATH_AMENITIES_SUB_CATEGORY -> HotelOpsStayServiceCategoryType.LOOFAH
            ServiceRequestCategoryType.MAKEUP_REMOVER_BATH_AMENITIES_SUB_CATEGORY -> HotelOpsStayServiceCategoryType.MAKEUP_REMOVER_WIPE
            ServiceRequestCategoryType.MOUTHWASH_BATH_AMENITIES_SUB_CATEGORY -> HotelOpsStayServiceCategoryType.MOUTHWASH
            ServiceRequestCategoryType.NAIL_POLISH_REMOVER_BATH_AMENITIES_SUB_CATEGORY -> HotelOpsStayServiceCategoryType.NAIL_POLISH_REMOVER
            ServiceRequestCategoryType.RAZOR_BATH_AMENITIES_SUB_CATEGORY -> HotelOpsStayServiceCategoryType.RAZOR
            ServiceRequestCategoryType.SEWING_KIT_BATH_AMENITIES_SUB_CATEGORY -> HotelOpsStayServiceCategoryType.SEWING_KIT
            ServiceRequestCategoryType.SHAMPOO_BATH_AMENITIES_SUB_CATEGORY -> HotelOpsStayServiceCategoryType.SHAMPOO
            ServiceRequestCategoryType.SHAVING_CREAM_BATH_AMENITIES_SUB_CATEGORY -> HotelOpsStayServiceCategoryType.SHAVE_CREAM
            ServiceRequestCategoryType.SHAVING_KIT_BATH_AMENITIES_SUB_CATEGORY -> HotelOpsStayServiceCategoryType.SHAVING_KIT
            ServiceRequestCategoryType.SHOE_SHINE_BATH_AMENITIES_SUB_CATEGORY -> HotelOpsStayServiceCategoryType.SHOE_POLISHER
            ServiceRequestCategoryType.SHOWER_CAP_BATH_AMENITIES_SUB_CATEGORY -> HotelOpsStayServiceCategoryType.SHOWER_CAP
            ServiceRequestCategoryType.SOAP_BATH_AMENITIES_SUB_CATEGORY -> HotelOpsStayServiceCategoryType.SOAP
            ServiceRequestCategoryType.STAIN_REMOVER_BATH_AMENITIES_SUB_CATEGORY -> HotelOpsStayServiceCategoryType.STAIN_REMOVER
            ServiceRequestCategoryType.TOOTHBRUSH_BATH_AMENITIES_SUB_CATEGORY -> HotelOpsStayServiceCategoryType.TOOTHBRUSH
            ServiceRequestCategoryType.TOOTHPASTE_BATH_AMENITIES_SUB_CATEGORY -> HotelOpsStayServiceCategoryType.TOOTHPASTE
            ServiceRequestCategoryType.VANITY_BATH_AMENITIES_SUB_CATEGORY -> HotelOpsStayServiceCategoryType.VANITY_KIT

            // Room Amenities
            ServiceRequestCategoryType.ROOM_AMENITIES_CATEGORY -> HotelOpsStayServiceCategoryType.ROOM_AMENITIES
            ServiceRequestCategoryType.POWER_ADAPTER_SET_ROOM_AMENITIES_SUB_CATEGORY -> HotelOpsStayServiceCategoryType.POWER_ADAPTER
            ServiceRequestCategoryType.MINIBAR_REFILL_ROOM_AMENITIES_SUB_CATEGORY -> HotelOpsStayServiceCategoryType.MINIBAR_REFILL
            ServiceRequestCategoryType.TEA_COFFEE_REPLENISHMENT_ROOM_AMENITIES_SUB_CATEGORY -> HotelOpsStayServiceCategoryType.TEA_COFFEE_REPLENISHMENT
            ServiceRequestCategoryType.HANGERS_ROOM_AMENITIES_SUB_CATEGORY -> HotelOpsStayServiceCategoryType.EXTRA_HANGERS
            ServiceRequestCategoryType.SLIPPERS_ROOM_AMENITIES_SUB_CATEGORY -> HotelOpsStayServiceCategoryType.SLIPPERS
            ServiceRequestCategoryType.BATHROBE_ROOM_AMENITIES_SUB_CATEGORY -> HotelOpsStayServiceCategoryType.BATHROBE
            ServiceRequestCategoryType.HYPERICE_KIT_ROOM_AMENITIES_SUB_CATEGORY -> HotelOpsStayServiceCategoryType.HYPERICE_KIT
            ServiceRequestCategoryType.BALA_KIT_ROOM_AMENITIES_SUB_CATEGORY -> HotelOpsStayServiceCategoryType.BALA_KIT

            //Request Services
            ServiceRequestCategoryType.HOUSEKEEPING_CATEGORY -> HotelOpsStayServiceCategoryType.EXTRA_HOUSEKEEPING
            ServiceRequestCategoryType.VALET_CATEGORY -> HotelOpsStayServiceCategoryType.VALET
            ServiceRequestCategoryType.LUGGAGE_CATEGORY -> HotelOpsStayServiceCategoryType.LUGGAGE_ASSISTANCE

            //Wake-Up Call
            ServiceRequestCategoryType.WAKEUP_CALL_CATEGORY,
            ServiceRequestCategoryType.SET_TIME_SUB_CATEGORY -> HotelOpsStayServiceCategoryType.SET_TIME

            //Laundry/ Dry Cleaning
            ServiceRequestCategoryType.LAUNDRY_DRY_CLEANING_CATEGORY,
            ServiceRequestCategoryType.LAUNDRY_DRY_CLEANING_SUB_CATEGORY -> HotelOpsStayServiceCategoryType.LAUNDRY_DRY_CLEANING

            //Crib Delivery
            ServiceRequestCategoryType.CRIB_DELIVERY_CATEGORY,
            ServiceRequestCategoryType.CRIB_DELIVERY_SUB_CATEGORY -> HotelOpsStayServiceCategoryType.CRIB_DELIVERY

            //Show Shine
            ServiceRequestCategoryType.SHOE_SHINE_CATEGORY,
            ServiceRequestCategoryType.SHOE_SHINE_SUB_CATEGORY -> HotelOpsStayServiceCategoryType.SHOE_SHINE

            //Default to unknown for the types not recognized. Should never happen.
            else -> HotelOpsStayServiceCategoryType.UNKNOWN__
        }
