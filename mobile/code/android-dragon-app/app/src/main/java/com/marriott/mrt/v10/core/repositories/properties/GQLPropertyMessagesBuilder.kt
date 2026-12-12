package com.marriott.mrt.v10.core.repositories.properties

import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.networking.graphql_services.services.PropertyGQLService
import com.marriott.mrt.v10.model.property.PropertyMessage
import com.marriott.mrt.v10.model.property.PropertyMessageCategory
import com.marriott.mrt.v10.model.property.PropertyMessagesModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class GQLPropertyMessagesBuilder @Inject constructor(
        private val propertyAPIService: PropertyGQLService
) {

    /**
     * Method to fetch the property messages for a single property code
     */
    suspend fun build(
            propertyCode: String
    ): Either<PropertyMessagesModel, ApiError> = withContext(Dispatchers.IO) {
        val propertyMessageResponse =
                propertyAPIService.fetchPropertyMessages(propertyCode)

        return@withContext if (propertyMessageResponse is Either.Success &&
                propertyMessageResponse.value.response?.propertyMessages != null
        ) {
            val propertyMessages = propertyMessageResponse.value.response?.propertyMessages?.edges?.map { edge ->
                PropertyMessage(
                        edge?.node?.text.getOrDefault(),
                        edge?.node?.categoryTypes?.map { category ->
                            PropertyMessageCategory(
                                    category?.code.getOrDefault(),
                                    category?.description.getOrDefault(),
                                    edge.node?.url.getOrDefault()
                            )
                        } ?: emptyList()
                )
            }
            Either.Success(
                    PropertyMessagesModel(propertyCode, propertyMessages.orEmpty())
            )
        } else {
            val apiError = (propertyMessageResponse as? Either.Failure)?.reason?.toApiError()
                    ?: ApiError("Failed to fetch property messages for $propertyCode")
            Either.Failure(apiError)
        }
    }
}
