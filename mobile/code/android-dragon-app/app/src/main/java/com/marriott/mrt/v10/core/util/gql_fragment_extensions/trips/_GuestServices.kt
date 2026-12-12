package com.marriott.mrt.v10.core.util.gql_fragment_extensions.trips

import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidGuestServices
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.GuestServiceLineItem
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsStayServiceCategoryType
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.v10.core.persistence.models.trips.GuestServiceModel
import com.marriott.mrt.v10.core.persistence.models.trips.ServiceRequestCategoryType

/**
 * Maps a [GuestServiceLineItem] GraphQL fragment to a [GuestServiceModel].
 *
 * Fields not present in the API response fall back to values from [existingModel],
 * enabling incremental updates without losing previously cached data.
 *
 * @param existingModel the previously cached model whose values serve as defaults when API fields are absent
 * @return a fully populated [GuestServiceModel]
 */
fun GuestServiceLineItem.toGuestService(
    existingModel: GuestServiceModel?
) = GuestServiceModel(
    id = this.id.getOrDefault(existingModel?.id),
    description = this.description.getOrDefault(existingModel?.description),
    guestVisible = this.guestVisible.getOrDefault(existingModel?.guestVisible),
    categoryCode = this.category?.codeDescriptionFields?.code.getOrDefault(
        existingModel?.categoryCode
    ),
    categoryDescription = this.category?.codeDescriptionFields?.description.getOrDefault(
        existingModel?.categoryDescription
    ),
    dueDateAllowed = this.dueDateAllowed.getOrDefault(existingModel?.dueDateAllowed),
    commentRequired = this.commentRequired.getOrDefault(existingModel?.commentRequired),
    minCount = this.minCount.getOrDefault(existingModel?.minCount),
    maxCount = this.maxCount.getOrDefault(existingModel?.maxCount)
)

/**
 * Maps the [AndroidGuestServices] GraphQL connection into a list of [GuestServiceModel].
 *
 * Each edge node's service code is validated against [HotelOpsStayServiceCategoryType];
 * services whose code has no corresponding [ServiceRequestCategoryType] mapping are
 * logged and omitted from the result.
 *
 * @return a list of recognized [GuestServiceModel] instances; empty if receiver is `null`
 * @see toServiceRequestCategoryType
 */
fun AndroidGuestServices?.toGuestServices(): List<GuestServiceModel> = this?.edges
    ?.mapNotNull { edge ->
        edge?.node?.takeIf { node ->
            val serviceCode = HotelOpsStayServiceCategoryType.safeValueOf(
                rawValue = node.code.orEmpty()
            )
            val isRecognized = serviceCode.toServiceRequestCategoryType() != null
            if (!isRecognized) {
                TLogger.d(
                    "OrderInfo.GuestServices",
                    "Guest service not supported: code=${node.code}, description=${node.description}"
                )
            }
            isRecognized
        }?.let { node ->
            val serviceCode = HotelOpsStayServiceCategoryType.safeValueOf(
                rawValue = node.code.orEmpty()
            )
            val categoryCode = HotelOpsStayServiceCategoryType.safeValueOf(
                rawValue = node.category?.code.orEmpty()
            )
            GuestServiceModel(
                id = serviceCode.toServiceRequestCategoryType()?.code.orEmpty(),
                description = node.description.getOrDefault(),
                guestVisible = node.isGuestVisible.getOrDefault(),
                categoryCode = categoryCode.toServiceRequestCategoryType()?.code.orEmpty(),
                categoryDescription = node.category?.description.getOrDefault(),
                dueDateAllowed = node.isDueDateAllowed.getOrDefault(),
                commentRequired = node.isRequestNoteRequired.getOrDefault(),
                minCount = node.minCount.getOrDefault(),
                maxCount = node.maxCount.getOrDefault()
            )
        }
    }.orEmpty()
