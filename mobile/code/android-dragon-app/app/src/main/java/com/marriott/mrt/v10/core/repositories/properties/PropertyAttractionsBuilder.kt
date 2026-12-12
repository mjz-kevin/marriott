package com.marriott.mrt.v10.core.repositories.properties

import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.network.services.inputs.common.models.Attraction
import com.marriott.mrt.core.network.services.inputs.request.AttractionsRequest
import com.marriott.mrt.core.network.services.inputs.response.AttractionsResponse
import com.marriott.mrt.v10.core.networking.fetchRequest
import com.marriott.mrt.v10.core.util.NetworkExtensions.mapToEither
import com.marriott.mrt.v10.model.property.PropertyAttraction
import com.marriott.mrt.v10.model.property.PropertyAttractionsModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * This class fetches the property's attractions from remote and converts into domain objects.
 */
class PropertyAttractionsBuilder @Inject constructor() {

    /**
     * Method to fetch the attractions information for a single property code
     */
    suspend fun build(
            propertyCode: String
    ): Either<PropertyAttractionsModel, ApiError> = withContext(Dispatchers.IO) {
        val attractionResponse = fetchPropertyAttractions(propertyCode)
        attractionResponse.mapToEither(
                "Failed to fetch property attractions for $propertyCode. ${attractionResponse.userFailureMessage}"
        ) {
            PropertyAttractionsModel(
                    propertyCode,
                    processPropertyAttractions(attractionResponse.attractions),
                    attractionResponse.total
            )
        }
    }

    private suspend fun fetchPropertyAttractions(
            propertyCode: String
    ): AttractionsResponse = fetchRequest(
            AttractionsRequest.Builder(null)
                    .setProperty(propertyCode)
                    .build()
    )

    private fun processPropertyAttractions(
            attractions: List<Attraction?>
    ): List<PropertyAttraction> = attractions.map { attraction ->
        PropertyAttraction(
                id = attraction?.id,
                name = attraction?.name,
                code = attraction?.category?.code,
                preferred = attraction?.category?.preferred.getOrFalse(),
                description = attraction?.category?.description,
                lookup = attraction?.category?.lookup,
                country = attraction?.category?.country,
                distance = attraction?.distance,
                url = attraction?.url,
                phones = attraction?.contactInformation?.phones ?: emptyList(),
                emails = attraction?.contactInformation?.emails ?: emptyList()
        )
    }

}
