package com.marriott.mrt.v10.core.repositories.trips.builders_legacy

import com.apollographql.apollo3.api.Optional
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.OrderServiceRequestDetailInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.Service
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.ServiceCategoryType
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.v10.core.networking.HttpResponseStatus.isHttpStatusCodeSuccess
import com.marriott.mrt.v10.core.networking.graphql_services.services_legacy.TripsLegacyService
import com.marriott.mrt.v10.core.persistence.models.trips.ServiceRequestCategoryType
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.trips.sub_features.service_options.view_model.ServiceOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

@Deprecated("Use the CreateServiceRequestBuilder outside of the builders_legacy package")
class LegacyCreateServiceRequestBuilder @Inject constructor(
        private val tripsLegacyService: TripsLegacyService,
        private val mrtDateResolver: MRTDateResolver
) {
    suspend fun submitServiceRequest(
            orderId: String,
            lineItemId: String,
            serviceOptionList: List<ServiceOptions>
    ): Either<Unit, ApiError> = withContext(Dispatchers.IO) {
        val orderServiceRequestDetailInputList = serviceOptionList.map {
            OrderServiceRequestDetailInput(
                    service = Service(
                            itemId = getServiceCategoryType(it.categoryType).toOptional()
                    ).toOptional(),
                    quantity = Optional.presentIfNotNull(it.quantity),
                    comment = Optional.presentIfNotNull(it.comment),
                    dueDate = Optional.presentIfNotNull(
                            it.dueDate?.let { dueDate ->
                                mrtDateResolver.dateToString(
                                        date = dueDate,
                                        formatResolver = R.string.DATE_TIME_WITH_TIME_ZONE
                                )
                            }
                    ),
                    lineItemId = lineItemId
            )
        }
        return@withContext when (
            val data = tripsLegacyService.createOrderServiceRequests(
                    orderId = orderId,
                    orderServiceRequestDetailInputList = orderServiceRequestDetailInputList
            )
        ) {
            is Either.Success -> {
                val requestedItems =
                        data.value.response?.createOrderServiceRequests?.requestedItems.orEmpty()

                // Each requested item contains list of response statuses
                // We need to check for any failed statuses
                val firstError = requestedItems
                        .asSequence()
                        // flat map list of statuses from each item
                        .flatMap { it?.status?.asSequence().orEmpty() }
                        // remove nulls
                        .filterNotNull()
                        // find the first failed status
                        .firstOrNull {
                            !it.responseStatus.httpStatus.isHttpStatusCodeSuccess()
                        }

                if (firstError != null) {
                    // If any of the service requested failed we will show error message to user
                    val message = firstError.responseStatus.messages?.firstOrNull()
                    Either.Failure(
                            ApiError(message?.user?.responseMessage?.message)
                    )
                } else {
                    Either.Success(Unit)
                }
            }

            is Either.Failure -> {
                Either.Failure(data.reason.toApiError())
            }
        }
    }

    @Suppress("LongMethod")
    private fun getServiceCategoryType(categoryType: ServiceRequestCategoryType?) =
            when (categoryType) {
                //Request Additional Towels
                ServiceRequestCategoryType.TOWELS_CATEGORY -> ServiceCategoryType.TOWELS
                ServiceRequestCategoryType.BATH_TOWEL_SUB_CATEGORY -> ServiceCategoryType.BATH_TOWEL
                ServiceRequestCategoryType.HAND_TOWEL_SUB_CATEGORY -> ServiceCategoryType.HAND_TOWEL
                ServiceRequestCategoryType.WASH_CLOTH_TOWEL_SUB_CATEGORY -> ServiceCategoryType.WASHCLOTH
                ServiceRequestCategoryType.BATH_MAT_TOWEL_SUB_CATEGORY -> ServiceCategoryType.BATH_MAT
                ServiceRequestCategoryType.ROBE_TOWEL_SUB_CATEGORY -> ServiceCategoryType.ROBE

                // Bedding and Pillow
                ServiceRequestCategoryType.BEDDING_AND_PILLOW_CATEGORY -> ServiceCategoryType.BEDDING_AND_PILLOWS
                ServiceRequestCategoryType.FEATHER_PILLOW_BEDDING_AND_PILLOW_SUB_CATEGORY -> ServiceCategoryType.FEATHER_PILLOW
                ServiceRequestCategoryType.FOAM_PILLOW_BEDDING_AND_PILLOW_SUB_CATEGORY -> ServiceCategoryType.FOAM_PILLOW
                ServiceRequestCategoryType.BLANKET_BEDDING_AND_PILLOW_SUB_CATEGORY -> ServiceCategoryType.BLANKET
                ServiceRequestCategoryType.SHEET_SET_BEDDING_AND_PILLOW_SUB_CATEGORY -> ServiceCategoryType.SHEET_SET

                //Bath Amenities
                ServiceRequestCategoryType.BATH_AMENITIES_CATEGORY -> ServiceCategoryType.BATH_AMENITIES
                ServiceRequestCategoryType.BATH_SALT_BATH_AMENITIES_SUB_CATEGORY -> ServiceCategoryType.BATH_SALT
                ServiceRequestCategoryType.BODY_LOTION_BATH_AMENITIES_SUB_CATEGORY -> ServiceCategoryType.BODY_LOTION
                ServiceRequestCategoryType.BODY_WASH_BATH_AMENITIES_SUB_CATEGORY -> ServiceCategoryType.BODY_WASH
                ServiceRequestCategoryType.COMB_BATH_AMENITIES_SUB_CATEGORY -> ServiceCategoryType.COMB
                ServiceRequestCategoryType.CONDITIONER_BATH_AMENITIES_SUB_CATEGORY -> ServiceCategoryType.CONDITIONER
                ServiceRequestCategoryType.COTTON_ROUNDS_BATH_AMENITIES_SUB_CATEGORY -> ServiceCategoryType.COTTON_ROUNDS
                ServiceRequestCategoryType.COTTON_SWABS_BATH_AMENITIES_SUB_CATEGORY -> ServiceCategoryType.COTTON_SWABS
                ServiceRequestCategoryType.DENTAL_KIT_BATH_AMENITIES_SUB_CATEGORY -> ServiceCategoryType.DENTAL_KIT
                ServiceRequestCategoryType.EMERY_BOARD_BATH_AMENITIES_SUB_CATEGORY -> ServiceCategoryType.EMERY_BOARD
                ServiceRequestCategoryType.FACE_WASH_BATH_AMENITIES_SUB_CATEGORY -> ServiceCategoryType.FACIAL_CLEANSER
                ServiceRequestCategoryType.HAIR_GEL_BATH_AMENITIES_SUB_CATEGORY -> ServiceCategoryType.HAIR_GEL
                ServiceRequestCategoryType.HAIRBRUSH_BATH_AMENITIES_SUB_CATEGORY -> ServiceCategoryType.HAIRBRUSH
                ServiceRequestCategoryType.LOOFAH_BATH_AMENITIES_SUB_CATEGORY -> ServiceCategoryType.LOOFAH
                ServiceRequestCategoryType.MAKEUP_REMOVER_BATH_AMENITIES_SUB_CATEGORY -> ServiceCategoryType.MAKEUP_REMOVER_WIPE
                ServiceRequestCategoryType.MOUTHWASH_BATH_AMENITIES_SUB_CATEGORY -> ServiceCategoryType.MOUTHWASH
                ServiceRequestCategoryType.NAIL_POLISH_REMOVER_BATH_AMENITIES_SUB_CATEGORY -> ServiceCategoryType.NAIL_POLISH_REMOVER
                ServiceRequestCategoryType.RAZOR_BATH_AMENITIES_SUB_CATEGORY -> ServiceCategoryType.RAZOR
                ServiceRequestCategoryType.SEWING_KIT_BATH_AMENITIES_SUB_CATEGORY -> ServiceCategoryType.SEWING_KIT
                ServiceRequestCategoryType.SHAMPOO_BATH_AMENITIES_SUB_CATEGORY -> ServiceCategoryType.SHAMPOO
                ServiceRequestCategoryType.SHAVING_CREAM_BATH_AMENITIES_SUB_CATEGORY -> ServiceCategoryType.SHAVE_CREAM
                ServiceRequestCategoryType.SHAVING_KIT_BATH_AMENITIES_SUB_CATEGORY -> ServiceCategoryType.SHAVING_KIT
                ServiceRequestCategoryType.SHOE_SHINE_BATH_AMENITIES_SUB_CATEGORY -> ServiceCategoryType.SHOE_POLISHER
                ServiceRequestCategoryType.SHOWER_CAP_BATH_AMENITIES_SUB_CATEGORY -> ServiceCategoryType.SHOWER_CAP
                ServiceRequestCategoryType.SOAP_BATH_AMENITIES_SUB_CATEGORY -> ServiceCategoryType.SOAP
                ServiceRequestCategoryType.STAIN_REMOVER_BATH_AMENITIES_SUB_CATEGORY -> ServiceCategoryType.STAIN_REMOVER
                ServiceRequestCategoryType.TOOTHBRUSH_BATH_AMENITIES_SUB_CATEGORY -> ServiceCategoryType.TOOTHBRUSH
                ServiceRequestCategoryType.TOOTHPASTE_BATH_AMENITIES_SUB_CATEGORY -> ServiceCategoryType.TOOTHPASTE
                ServiceRequestCategoryType.VANITY_BATH_AMENITIES_SUB_CATEGORY -> ServiceCategoryType.VANITY_KIT

                // Room Amenities
                ServiceRequestCategoryType.ROOM_AMENITIES_CATEGORY -> ServiceCategoryType.ROOM_AMENITIES
                ServiceRequestCategoryType.POWER_ADAPTER_SET_ROOM_AMENITIES_SUB_CATEGORY -> ServiceCategoryType.POWER_ADAPTER
                ServiceRequestCategoryType.MINIBAR_REFILL_ROOM_AMENITIES_SUB_CATEGORY -> ServiceCategoryType.MINIBAR_REFILL
                ServiceRequestCategoryType.TEA_COFFEE_REPLENISHMENT_ROOM_AMENITIES_SUB_CATEGORY -> ServiceCategoryType.TEA_COFFEE_REPLENISHMENT
                ServiceRequestCategoryType.HANGERS_ROOM_AMENITIES_SUB_CATEGORY -> ServiceCategoryType.EXTRA_HANGERS
                ServiceRequestCategoryType.SLIPPERS_ROOM_AMENITIES_SUB_CATEGORY -> ServiceCategoryType.SLIPPERS
                ServiceRequestCategoryType.BATHROBE_ROOM_AMENITIES_SUB_CATEGORY -> ServiceCategoryType.BATHROBE
                ServiceRequestCategoryType.HYPERICE_KIT_ROOM_AMENITIES_SUB_CATEGORY -> ServiceCategoryType.HYPERICE_KIT
                ServiceRequestCategoryType.BALA_KIT_ROOM_AMENITIES_SUB_CATEGORY -> ServiceCategoryType.BALA_KIT

                //Request Services
                ServiceRequestCategoryType.HOUSEKEEPING_CATEGORY -> ServiceCategoryType.EXTRA_HOUSEKEEPING
                ServiceRequestCategoryType.VALET_CATEGORY -> ServiceCategoryType.VALET
                ServiceRequestCategoryType.LUGGAGE_CATEGORY -> ServiceCategoryType.LUGGAGE_ASSISTANCE

                //Wake-Up Call
                ServiceRequestCategoryType.WAKEUP_CALL_CATEGORY,
                ServiceRequestCategoryType.SET_TIME_SUB_CATEGORY -> ServiceCategoryType.SET_TIME

                //Laundry/ Dry Cleaning
                ServiceRequestCategoryType.LAUNDRY_DRY_CLEANING_CATEGORY,
                ServiceRequestCategoryType.LAUNDRY_DRY_CLEANING_SUB_CATEGORY -> ServiceCategoryType.LAUNDRY_DRY_CLEANING

                //Crib Delivery
                ServiceRequestCategoryType.CRIB_DELIVERY_CATEGORY,
                ServiceRequestCategoryType.CRIB_DELIVERY_SUB_CATEGORY -> ServiceCategoryType.CRIB_DELIVERY

                //Show Shine
                ServiceRequestCategoryType.SHOE_SHINE_CATEGORY,
                ServiceRequestCategoryType.SHOE_SHINE_SUB_CATEGORY -> ServiceCategoryType.SHOE_SHINE

                //Default to unknown for the types not recognized. Should never happen.
                else -> ServiceCategoryType.UNKNOWN__
            }
}
