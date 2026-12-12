package com.marriott.mrt.v10.core.util.gql_fragment_extensions.trips

import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidServiceRequests
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.ServiceRequestLineItem
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.persistence.models.trips.ServiceRequestModel
import com.marriott.mrt.v10.core.persistence.models.trips.ServiceRequestStatus

/**
 * Maps a [ServiceRequestLineItem] GraphQL fragment to a [ServiceRequestModel].
 *
 * Fields not present in the API response fall back to values from [existingModel],
 * enabling incremental updates without losing previously cached data. The status is
 * resolved via [ServiceRequestStatus.from] and defaults to [ServiceRequestStatus.UNKNOWN].
 *
 * @param existingModel the previously cached model whose values serve as defaults when API fields are absent
 * @return a fully populated [ServiceRequestModel]
 */
fun ServiceRequestLineItem.toServiceRequest(
    existingModel: ServiceRequestModel?
): ServiceRequestModel {
    val status = ServiceRequestStatus.from(
        apiValue = this.status?.code.getOrDefault(existingModel?.status?.value)
    )
    val issueDate = this.issueDate as? String
    val dueDate = this.dueDate as? String

    return ServiceRequestModel(
        id = this.id.getOrDefault(existingModel?.id),
        issueDate = issueDate.getOrDefault(existingModel?.issueDate),
        dueDate = dueDate.getOrDefault(existingModel?.dueDate),
        quantity = this.quantity.getOrDefault(existingModel?.quantity),
        serviceId = this.service?.id.getOrDefault(existingModel?.serviceId),
        serviceDescription = this.service?.description.getOrDefault(
            existingModel?.serviceDescription
        ),
        categoryCode = this.service?.category?.code.getOrDefault(existingModel?.categoryCode),
        categoryDescription = this.service?.category?.description.getOrDefault(
            existingModel?.categoryDescription
        ),
        status = status ?: ServiceRequestStatus.UNKNOWN,
        statusDescription = this.status?.description.getOrDefault(
            existingModel?.statusDescription
        )
    )
}

/**
 * Maps the [AndroidServiceRequests] GraphQL connection into a list of [ServiceRequestModel].
 *
 * Each edge node's service code is mapped to a [ServiceRequestCategoryType] via
 * [toServiceRequestCategoryType]. The status defaults to [ServiceRequestStatus.UNKNOWN]
 * if it cannot be resolved.
 *
 * @return a list of [ServiceRequestModel] instances; empty if receiver is `null`
 */
fun AndroidServiceRequests?.toServiceRequests(): List<ServiceRequestModel> =
    this?.edges?.mapNotNull { edge ->
        val status = ServiceRequestStatus.from(
            apiValue = edge?.node?.status?.code
        )
        val issueDate = edge?.node?.issueDate as? String
        val dueDate = edge?.node?.dueDate as? String
        val service = edge?.node?.service
        ServiceRequestModel(
            id = edge?.node?.id.getOrDefault(),
            issueDate = issueDate.getOrDefault(),
            dueDate = dueDate.getOrDefault(),
            quantity = edge?.node?.quantity.getOrDefault(),
            serviceId = service?.code?.toServiceRequestCategoryType()?.code.orEmpty(),
            serviceDescription = service?.description.getOrDefault(),
            categoryCode = service?.category?.code?.toServiceRequestCategoryType()?.code.orEmpty(),
            categoryDescription = service?.category?.description.getOrDefault(),
            status = status ?: ServiceRequestStatus.UNKNOWN,
            statusDescription = edge?.node?.status?.description.getOrDefault()
        )
    }.orEmpty()
