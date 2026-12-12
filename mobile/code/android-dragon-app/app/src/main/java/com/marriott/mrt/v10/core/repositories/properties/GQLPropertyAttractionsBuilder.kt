package com.marriott.mrt.v10.core.repositories.properties

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidPropertyAttractionsQuery
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.networking.graphql_services.services.PropertyGQLService
import com.marriott.mrt.v10.model.property.PropertyAttraction
import com.marriott.mrt.v10.model.property.PropertyAttractionsModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class GQLPropertyAttractionsBuilder @Inject constructor(
        private val propertyAPIService: PropertyGQLService
) {
    suspend fun build(
            propertyCode: String,
            existingAttractionModel: PropertyAttractionsModel?
    ): Either<PropertyAttractionsModel, ApiError> = withContext(Dispatchers.IO) {
        val attractionsResponse =
                propertyAPIService.fetchPropertyAttractions(propertyCode)

        return@withContext if (attractionsResponse is Either.Success &&
            attractionsResponse.value.response?.property?.attractions?.edges != null
        ) {
            Either.Success(
                    attractionsResponse.value.response?.property?.attractions?.edges?.let {
                        processAttraction(
                                propertyCode = propertyCode,
                                existingAttractionModel = existingAttractionModel,
                                edges = it
                        )
                    } ?: PropertyAttractionsModel(propertyCode)
            )
        } else {
            val reason = (attractionsResponse as? Either.Failure)?.reason?.toString() ?: ""
            Either.Failure(
                    ApiError("Failed to fetch property attractions for $propertyCode.$reason")
            )
        }
    }

    private fun processAttraction(
            propertyCode: String,
            existingAttractionModel: PropertyAttractionsModel?,
            edges: List<AndroidPropertyAttractionsQuery.Edge?>
    ): PropertyAttractionsModel {
        val attractions = edges.mapNotNull { edge ->
            edge ?: return@mapNotNull null

            val existingAttraction = existingAttractionModel?.attractionsList?.find {
                it.id == edge.node?.id
            }

            PropertyAttraction(
                    id = edge.node?.id.getOrDefault(existingAttraction?.id),
                    name = edge.node?.name.getOrDefault(existingAttraction?.name),
                    description = edge.node?.category?.description.getOrDefault(existingAttraction?.description),
                    url = edge.node?.url.getOrDefault(existingAttraction?.url),
                    phones = edge.node?.contactInformation?.phones?.filterNotNull() ?: existingAttraction?.phones.orEmpty(),
                    emails = edge.node?.contactInformation?.emails?.filterNotNull() ?: existingAttraction?.emails.orEmpty(),
            )
        }
        return PropertyAttractionsModel(
                propertyCode = propertyCode,
                attractionsList = attractions,
                total = attractions.size
        )
    }
}
