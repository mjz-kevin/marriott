package com.marriott.mrt.v10.core.repositories.search

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidSearchLocationAutoSuggestionsQuery
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.network.services.autosuggestions.AutoSuggestionsBodyParams
import com.marriott.mrt.core.network.services.autosuggestions.AutoSuggestionsResponse
import com.marriott.mrt.core.network.services.autosuggestions.AutoSuggestionsResult
import com.marriott.mrt.core.network.services.autosuggestions.SmartAutoSuggestionsRequest
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.StringConstants.US_STRING
import com.marriott.mrt.v10.core.networking.fetchRequest
import com.marriott.mrt.v10.core.networking.graphql_services.services.SearchGQLService
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.search.LocationModel
import com.marriott.mrt.v10.core.persistence.models.search.LocationSuggestionModel
import com.marriott.mrt.v10.core.persistence.models.search.SearchLocationsModel
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.util.NetworkExtensions.mapToEither
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class SearchLocationBuilder @Inject constructor(
        private val contentResolver: MRTContentResolver,
        private val featureFlagRepository: FeatureFlagRepository,
        private val searchGQLService: SearchGQLService
) {

    companion object {
        private val TAG = SearchLocationBuilder::class.java.simpleName
        const val SMART_DESTINATION_ACTUAL_RADIUS: Double = 160000.0

        private const val LOCATION_TYPE_LODGING = "lodging"

        // TODO: remove this workaround when polygon search is ready
        private const val XINJIANG_EXPANDED_SEARCH_RADIUS: Double = 510000.0
        private const val XINJIANG_PLACE_ID = "ChIJq017_YwABjgRoQdnNuwWQag"
        private val XINJIANG_LOCATION_NAMES = listOf("Xinjiang, 中国", "中国新疆", "Xinjiang, China", "China, 新疆")
    }

    /**
     * Builds the Search Location model based on the user query.
     * Feature flagged to select between the gql and eApi calls.
     * */
    suspend fun buildSearchLocations(
            searchQueryText: String,
            sessionId: String
    ): Either<SearchLocationsModel, ApiError> = withContext(Dispatchers.IO) {
        if (featureFlagRepository.isFlagEnabled(FeatureFlagEntry.SEARCH_LOCATION_USE_EAPI)) {
            eAPISearchLocations(searchQueryText, sessionId)
        } else {
            gqlSearchLocations(searchQueryText, sessionId)
        }
    }

    /**
     * Uses the [searchQueryText] to get a SearchLocationsModel
     * with a list of location suggestions associated to the gql query.
     */
    private suspend fun gqlSearchLocations(
            searchQueryText: String,
            sessionId: String
    ): Either<SearchLocationsModel, ApiError> = withContext(Dispatchers.IO) {
        val searchResponse = searchGQLService.searchLocationsAutoSuggestions(
                query = searchQueryText,
                sessionId = sessionId
        )
        when (searchResponse) {
            is Either.Success -> gqlBuildSearchLocations(
                    searchQueryText = searchQueryText,
                    response = searchResponse.value.response
            )

            else -> Either.Failure(ApiError("Failed to fetch location suggestions"))
        }
    }

    private suspend fun gqlBuildSearchLocations(
            searchQueryText: String,
            response: AndroidSearchLocationAutoSuggestionsQuery.Data?
    ): Either<SearchLocationsModel, ApiError> = withContext(Dispatchers.IO) {
        response?.suggestedPlaces?.edges?.let { edges ->
            Either.Success(
                    SearchLocationsModel(
                            queryText = searchQueryText,
                            suggestions = edges.map { edge ->
                                LocationSuggestionModel(
                                        id = edge?.node?.placeId.orEmpty(),
                                        locationName = edge?.node?.description.orEmpty()
                                )
                            }
                    )
            )
        } ?: Either.Failure(ApiError("Failed to fetch location suggestions"))
    }

    /**
     * Uses the [searchQueryText] and [sessionId] to get a SearchLocationsModel
     * with a list of location suggestions associated to the eAPI query.
     */
    private suspend fun eAPISearchLocations(
            searchQueryText: String,
            sessionId: String
    ): Either<SearchLocationsModel, ApiError> = withContext(Dispatchers.IO) {
        TLogger.d(TAG, "buildSearchLocations: $searchQueryText")

        val autoSuggestionsBodyParamBuilder = AutoSuggestionsBodyParams.Builder()
        autoSuggestionsBodyParamBuilder.setQuery(searchQueryText)
        autoSuggestionsBodyParamBuilder.setSessionId(sessionId)

        fetchRequest<AutoSuggestionsResponse>(
                SmartAutoSuggestionsRequest.Builder()
                        .addPropertyBody(autoSuggestionsBodyParamBuilder.build())
                        .build()
        ).mapToEither(fallback = "Failed to fetch search locations for query $searchQueryText") {
            mapResponseToLocationSuggestions(searchQueryText, it)
        }
    }

    /**
     * Uses the [placeId] and [sessionId] to get a LocationModel.
     *
     * Using the [locationName] from the previous API call as it provides
     * a more detailed location name than the one returned here.
     */
    suspend fun buildLocations(
            existingModel: LocationModel?,
            placeId: String,
            locationName: String,
            sessionId: String
    ): Either<LocationModel, ApiError> = withContext(Dispatchers.IO) {
        TLogger.d(TAG, "buildLocations: $placeId")

        val autoSuggestionsBodyParamBuilder = AutoSuggestionsBodyParams.Builder()
        autoSuggestionsBodyParamBuilder.setSessionId(sessionId)
        autoSuggestionsBodyParamBuilder.setPlaceId(placeId)

        val searchResponse = fetchRequest<AutoSuggestionsResponse>(
                SmartAutoSuggestionsRequest.Builder()
                        .addPropertyBody(autoSuggestionsBodyParamBuilder.build())
                        .build()
        )

        buildLocationModel(placeId, locationName, searchResponse)
    }

    private fun mapResponseToLocationSuggestions(query: String, response: AutoSuggestionsResponse) =
            SearchLocationsModel(
                    queryText = query,
                    suggestions = response.suggestions.map {
                        LocationSuggestionModel(
                                id = it.placeId,
                                locationName = it.description
                        )
                    }
            )

    private fun buildLocationModel(
            placeId: String,
            locationName: String,
            response: AutoSuggestionsResponse
    ): Either<LocationModel, ApiError> =
            if (response.isHttpStatusCodeSuccess) {
                when {
                    response.suggestions.isEmpty() -> {
                        TLogger.d(TAG, "Response is empty - $locationName $placeId")
                        Either.Failure(ApiError(null))
                    }

                    response.suggestions.first().isUSACountrySearch() -> {
                        TLogger.d(TAG, "USA country search not allowed - $locationName $placeId")
                        Either.Failure(
                                ApiError(
                                        contentResolver.getString(
                                                R.string.ERROR_SEARCH_BY_COUNTRY_USA
                                        )
                                )
                        )
                    }

                    else -> {
                        Either.Success(
                                mapResponseToLocation(
                                        placeId,
                                        locationName,
                                        response.suggestions.first()
                                )
                        )
                    }
                }
            } else {
                TLogger.e(TAG, "Failed to fetch Location - $locationName $placeId")
                Either.Failure(ApiError(null))
            }

    private fun mapResponseToLocation(
            placeId: String,
            locationName: String,
            result: AutoSuggestionsResult
    ): LocationModel {
        // Mobile Workaround ( FSD-67638 ) for API defect - (╯°Д°)╯ ┻━┻
        // When there is a lat + lon AND marsha code bring user to Search Results.
        // ONLY bring user to RLM if the POI contains "lodging".
        // Instead of handling this in the various VMs we are just determining
        // whether to keep the marsha code here in the builder.
        val propertyCode = if (result.autoSuggestionDetails.location.latitude != null &&
            result.autoSuggestionDetails.location.longitude != null &&
            result.autoSuggestionDetails.types?.any {
                it.equals(LOCATION_TYPE_LODGING, ignoreCase = true)
            } == true
        ) {
            result.autoSuggestionDetails.location.propertyCode
        } else {
            null
        }

        val baseLocation = LocationModel(
                locationPrimaryKey = placeId,
                locationName = locationName,
                latitude = result.autoSuggestionDetails.location.latitude,
                longitude = result.autoSuggestionDetails.location.longitude,
                distance = result.autoSuggestionDetails.distance,
                propertyCode = propertyCode,
                countryCode = result.autoSuggestionDetails.location.countryCode,
                stateCode = result.autoSuggestionDetails.location.stateCode,
                destinationType = result.autoSuggestionDetails.destinationType,
                city = result.autoSuggestionDetails.location.city,
                isCountrySearch = result.isCountrySearch(),
                isStateSearch = result.isStateSearch(),
                isAirportSearch = result.isAirportSearch(),
        )

        return applySpecialLocationRules(baseLocation)
    }

    private fun isSearchingXinjiang(placeId: String, locationName: String): Boolean {
        return placeId == XINJIANG_PLACE_ID || XINJIANG_LOCATION_NAMES.contains(locationName)
    }

    private fun applySpecialLocationRules(location: LocationModel): LocationModel {
        return when {
            location.countryCode == "HK" -> location.copy(
                isCountrySearch = false
            )
            isSearchingXinjiang(location.locationPrimaryKey, location.locationName) -> location.copy(
                distance = XINJIANG_EXPANDED_SEARCH_RADIUS
            )
            else -> location
        }
    }

    private fun AutoSuggestionsResult.isUSACountrySearch(): Boolean =
            autoSuggestionDetails.location.run {
                this.countryCode == US_STRING && this.city.isNullOrEmpty() && this.stateCode.isNullOrEmpty()
            }

    private fun AutoSuggestionsResult.isCountrySearch(): Boolean =
            autoSuggestionDetails.types.orEmpty().contains(
                    AutoSuggestionsBodyParams.SUGGESTION_TYPE_COUNTRY
            )

    private fun AutoSuggestionsResult.isStateSearch(): Boolean =
            autoSuggestionDetails.location.run {
                this.countryCode == US_STRING && this.city.isNullOrEmpty() && !this.stateCode.isNullOrEmpty() && !isAirportSearch()
            }

    private fun AutoSuggestionsResult.isAirportSearch(): Boolean =
            autoSuggestionDetails.types.orEmpty().contains(
                    AutoSuggestionsBodyParams.SUGGESTION_TYPE_AIRPORT
            )
}
