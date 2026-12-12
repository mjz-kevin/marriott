package com.marriott.mrt.v10.core.repositories.properties

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidPropertyRestaurantsQuery
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.getOrEmpty
import com.marriott.mrt.core.extensions.zeroOrNegativeToNull
import com.marriott.mrt.v10.core.networking.graphql_services.services.PropertyGQLService
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.util.DiningUtils
import com.marriott.mrt.v10.core.util.gql_fragment_extensions.trips.toOperationHoursList
import com.marriott.mrt.v10.features.trips.common.util.TripUtils
import com.marriott.mrt.v10.model.property.OperationSchedule
import com.marriott.mrt.v10.model.property.PropertyDining
import com.marriott.mrt.v10.model.property.PropertyDiningModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class GQLPropertyRestaurantsBuilder @Inject constructor(
        private val propertyAPIService: PropertyGQLService,
        private val featureFlagRepository: FeatureFlagRepository
) {

    /**
     * Method to fetch the Restaurants for a single property code
     */
    @SuppressWarnings("LongMethod")
    suspend fun build(
            propertyCode: String
    ): Either<PropertyDiningModel, ApiError> = withContext(Dispatchers.IO) {
        val propertyRestaurantsResponse =
                propertyAPIService.fetchPropertyRestaurants(propertyCode)
        val imageSortOption = if (featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_DAC_ANCILLARY_IMAGE_SORT
            )
        ) {
            ImageSortOption.ANCILLARY
        } else {
            ImageSortOption.PRIMARY
        }

        return@withContext if (propertyRestaurantsResponse is Either.Success &&
            propertyRestaurantsResponse.value.response?.property?.restaurants != null
        ) {
            val restaurants = propertyRestaurantsResponse.value.response?.property?.restaurants
            val diningList = restaurants?.edges?.mapNotNull { edge ->
                edge?.node?.let {
                    PropertyDining(
                            diningId = it.id,
                            name = it.basicInformation?.name,
                            description = it.basicInformation?.description,
                            onProperty = it.properties?.edges?.firstOrNull()?.node?.onProperty.getOrDefault(),
                            sittingServed = it.operationalDetails?.sittingServed,
                            distance = it.distance,
                            distanceDisplay = it.properties?.edges?.firstOrNull()?.node?.distance?.getOrDefault(),
                            breakfast = it.diningExperience?.mealsOffered?.isOpenForBreakfast.getOrDefault(),
                            lunch = it.diningExperience?.mealsOffered?.isOpenForLunch.getOrDefault(),
                            dinner = it.diningExperience?.mealsOffered?.isOpenForDinner.getOrDefault(),
                            attire = it.basicInformation?.attire,
                            cuisine = it.diningExperience?.cuisines?.firstOrNull(),
                            url = it.basicInformation?.url,
                            reservationRequired = it.operationalDetails?.requiresReservation.getOrDefault(),
                            reservationURL = TripUtils.getUpdatedDiningReservationUrl(
                                    it.basicInformation?.reservationUrl
                            ),
                            phones = listOf(
                                    it.contactInfo?.contactNumbers?.firstOrNull()?.phoneNumber?.number.getOrDefault()
                            ),
                            emails = it.contactInfo?.emails.getOrEmpty(),
                            addressLine1 = it.contactInfo?.address?.line1,
                            addressCity = it.contactInfo?.address?.city,
                            addressStateProvince = it.contactInfo?.address?.stateProvince,
                            addressPostalCode = it.contactInfo?.address?.postalCode,
                            addressCountryDescription = it.contactInfo?.address?.country?.description,
                            operationSchedules = getOperationSchedules(it),
                            images = it.media?.dacMedia?.imageConnection?.productImage.let { productImage ->
                                productImage?.toImageModels(imageSortOption)?.imageModel
                            }.orEmpty(),
                            defaultImage = DiningUtils.getDefaultImage(it.id).zeroOrNegativeToNull()
                    )
                }
            }

            Either.Success(
                    PropertyDiningModel(propertyCode, diningList.orEmpty(), diningList?.size ?: 0)
            )
        } else {
            val reason = (propertyRestaurantsResponse as? Either.Failure)?.reason ?: ""
            Either.Failure(ApiError("Failed to fetch dining information for $propertyCode.$reason"))
        }
    }

    private fun getOperationSchedules(
        node: AndroidPropertyRestaurantsQuery.Node
    ): List<OperationSchedule> {
        val dailyOperationSchedule = node.operationalDetails?.schedule?.dailyOperationSchedule
        return listOf(
            OperationSchedule(
                dailyOperationSchedule?.type.orEmpty(),
                dailyOperationSchedule.toOperationHoursList()
            )
        )
    }
}
