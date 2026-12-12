package com.marriott.mrt.v10.core.repositories.lowest_available_rate

import com.bazaarvoice.bvandroidsdk.BVConversationsClient
import com.bazaarvoice.bvandroidsdk.BulkRatingOptions
import com.bazaarvoice.bvandroidsdk.BulkRatingsRequest
import com.bazaarvoice.bvandroidsdk.ConversationsException
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidProductsByPropertyQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.LARSearchConnection
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.LowestAvailableRate
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.LowestAvailableRateAmount
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.LowestAvailableRateSearchOptionsInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.LowestAvailableRatesFacetInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.LowestAvailableRatesFacetTermInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.LowestAvailableRatesFacetType
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.LowestAvailableRatesGeolocationSearchInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.LowestAvailableRatesLocationSearchInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.LowestAvailableRatesPropertyIdsSearchInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.LowestAvailableRatesSearchSort
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.LowestAvailableRatesSearchSortField
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.LowestAvailableRatesSearchSortOrder
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.ProductByPropertySearchInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.ProductSearchOptionsInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.RateRequestOption
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.RateRequestType
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.RateRequestTypeOption
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.SortDirection
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.contains
import com.marriott.mrt.core.extensions.containsEither
import com.marriott.mrt.core.extensions.emptyToNull
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.getOrTrue
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.model_requests.search_result_model.RateType
import com.marriott.mrt.core.network.services.common.models.Amount
import com.marriott.mrt.core.network.services.common.models.RateAmount
import com.marriott.mrt.core.network.services.rate_types.request.RateTypeRequest.CLUSTER_RATE_TYPE
import com.marriott.mrt.core.network.services.search_results.lowest_available_rates.request.LowestAvailableRatesBodyParams
import com.marriott.mrt.core.network.services.search_results.lowest_available_rates.request.LowestAvailableRatesRequest
import com.marriott.mrt.core.network.services.search_results.lowest_available_rates.response.LowestAvailableRates
import com.marriott.mrt.core.network.services.search_results.lowest_available_rates.response.LowestAvailableRatesResponse
import com.marriott.mrt.core.network.services.search_results.lowest_available_rates.response.Rates
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.util.Convert
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.models.persistence.property.PreLoadPropertyInfoDao
import com.marriott.mrt.v10.core.models.persistence.property.PropertyInfoDao
import com.marriott.mrt.v10.core.models.persistence.property.dbRunOrNull
import com.marriott.mrt.v10.core.networking.fetchRequest
import com.marriott.mrt.v10.core.networking.graphql_services.services.SearchGQLService
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.filter.FilterSortOrder
import com.marriott.mrt.v10.core.persistence.models.lowest_available_rate.HotelRatingModel
import com.marriott.mrt.v10.core.persistence.models.lowest_available_rate.LARItem
import com.marriott.mrt.v10.core.persistence.models.lowest_available_rate.LARPropertyModel
import com.marriott.mrt.v10.core.persistence.models.lowest_available_rate.LARRateModel
import com.marriott.mrt.v10.core.persistence.models.lowest_available_rate.applyAllInclusiveAmenitiesFlag
import com.marriott.mrt.v10.core.persistence.models.lowest_available_rate.toLARPropertyModel
import com.marriott.mrt.v10.core.persistence.models.offer.OfferModel
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePointsPrice
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.core.persistence.models.search.SearchModel
import com.marriott.mrt.v10.core.repositories.CACHE_EXP_ONE_WEEK
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.lowest_available_rate.LARBuilder.Companion.CODE_RATE_STATUS_AVAILABLE
import com.marriott.mrt.v10.core.repositories.lowest_available_rate.LARBuilder.Companion.MAXIMUM_FALLBACK_DISTANCE_IN_METERS
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperties
import com.marriott.mrt.v10.core.repositories.search.SearchLocationBuilder
import com.marriott.mrt.v10.core.util.DateUtils
import com.marriott.mrt.v10.core.util.NetworkExtensions.asApiError
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.booking.common.RateTypeCode
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_POINTS
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_POINTS_SAVERS
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_SENIOR
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_STANDARD
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.isSpecialCategory
import com.marriott.mrt.v10.features.booking.sub_features.mandatory_fees.MandatoryFeesUtils
import com.marriott.mrt.v10.model.property.PreLoadPropertyModel
import com.marriott.mrt.v10.model.property.PreLoadPropertyModelWithDistance
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.Date
import javax.inject.Inject
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

class LARBuilder @Inject constructor(
        private val authManager: AuthManager,
        private val preLoadPropertyInfoDao: PreLoadPropertyInfoDao,
        private val propertyInfoDao: PropertyInfoDao,
        private val searchGQLService: SearchGQLService,
        private val bvClient: BVConversationsClient,
        private val propertyRepository: PropertyRepository,
        private val featureFlagRepository: FeatureFlagRepository,
        private val mandatoryFeesUtils: MandatoryFeesUtils,
        private val dateResolver: MRTDateResolver,
        private val configRepository: ConfigRepository,
        private val bookingRepository: BookingRepository
) {
    private val TAG by lazy { LARBuilder::class.simpleName }

    private val standardRateRequestOption by lazy {
        RateRequestTypeOption(
                RateRequestType.STANDARD.toOptional(),
                CODE_STANDARD.toOptional()
        )
    }

    private var allInclusivePropertyList = emptyList<String>()

    companion object {
        private const val CODE_POINTS_PER_UNIT = "points-per-unit"
        private const val CODE_POINTS_PLUS_CASH_UPGRADE_PER_UNIT =
                "points-plus-cash-upgrade-per-unit"
        private const val CODE_LOWEST_AVERAGE_NIGHT_RATE = "lowest-average-nightly-rate"
        private const val BOOKABLE_FLAG_BIT_POSITION = 13
        private const val CODE_RATE_STATUS_AVAILABLE = "available"
        private const val CODE_RATE_CATEGORY_SPECIAL = "special"
        private const val CODE_RATE_STATUS_EXCEEDED = "closedMaxOccupancyExceeded"
        private const val MAXIMUM_FALLBACK_DISTANCE_IN_METERS = 80467.2
        private const val RADIUS_OF_EARTH_POLES_IN_KM = 6356.752
        private const val KM_TO_METERS_CONVERSION = 1000.0

        const val GQL_SORT_ORDER_PRICE = "PRICE"
        const val GQL_SORT_ORDER_DISTANCE = "DISTANCE"
        const val GQL_SORT_ORDER_CITY = "CITY"
        const val GQL_SORT_ORDER_GUEST_RATINGS = "GUEST_RATINGS"
        const val GQL_SORT_ORDER_POINTS = "POINTS"

    }

    /**
     * Take in the arguments from the SearchModel and find the Lowest Available Rates
     * Searches by geolocation AKA latitude / longitude (ex. city search)
     */
    suspend fun findLowestRatesByGeoLocation(
            searchModel: SearchModel
    ): Either<List<LARItem>, ApiError> = withContext(Dispatchers.IO) {
        if (featureFlagRepository.isFlagEnabled(FeatureFlagEntry.LAR_USE_EAPI)) {
            eAPIFindLowestRatesByGeoLocation(searchModel)
        } else {
            gqlFindLowestRatesByGeoLocation(searchModel)
        }
    }

    /**
     * Take in the arguments from the BookingModel and find the Lowest Available Rates.
     * Used for MBOP anywhere and location-less category searches.
     *
     * @param bookingModel current booking session
     * @param dateRange Uses the provided start/end dates if present otherwise use start end in booking model.
     * @param propertyIds Uses the list of property ids if present otherwise use propertyCode in booking model.
     */
    suspend fun findLowestRateForPropertyIds(
            searchModel: SearchModel,
            dateRange: Pair<Calendar, Calendar?>? = null,
            propertyIds: List<String>? = null
    ): Either<List<LARItem>, ApiError> = withContext(Dispatchers.IO) {
        val isForceFailureEnabled = featureFlagRepository.isFlagEnabled(
                FeatureFlagEntry.FORCE_SEARCH_RESULTS_FAILURE_FEATURE
        )
        val includeUnavailableProperties = searchModel.filters?.showAvailableOnly == false

        val searchCriteria = LowestAvailableRatesPropertyIdsSearchInput(
                ids = propertyIds ?: listOf(searchModel.area.property?.propertyCode.orEmpty()),
                options = lowestAvailableRateSearchOptionsInput(
                        searchModel,
                        includeUnavailableProperties,
                        dateRange
                )
        )

        val searchResponse = searchGQLService.searchLowestAvailableRateForPropertyIds(
                searchCriteria,
                lowestAvailableRatesSearchSort(searchModel)
        )

        if (!isForceFailureEnabled && searchResponse is Either.Success &&
            searchResponse.value.response?.searchLowestAvailableRatesByPropertyIds
                    ?.status?.firstOrNull()?.responseStatus?.httpStatus == 200
        ) {
            Either.Success(
                    buildLowestItems(
                            searchResponse = searchResponse.value.response?.searchLowestAvailableRatesByPropertyIds?.lARSearchConnection,
                            includeUnavailableProperties = includeUnavailableProperties,
                            roomQuantity = searchModel.numberOfRooms,
                            childAges = searchModel.childAges
                    )
            )
        } else {
            val isSearchFallbackEnabled = featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.SEARCH_RESULTS_FALLBACK_FEATURE
            )
            val reason = (searchResponse as? Either.Failure)?.reason ?: ""
            val apiError = ApiError(
                    "Failed to fetch LAR information for property ids $propertyIds: $reason"
            )
            if (isSearchFallbackEnabled) {
                updateBookingRepoWithLarFailure()
                Either.Success(
                        createFallbackListByLARQuery(searchModel, propertyIds, apiError)
                )
            } else {
                Either.Failure(apiError)
            }
        }
    }

    /**
     * Take in the arguments from the BookingModel and find the Lowest Available Rates
     *
     * @param bookingModel current booking session
     * @param dateRange Uses the provided start/end dates if present otherwise use start end in booking model.
     *
     * @return Triple<RatePointsPrice?, RatePrice?, RatePrice?>>
     *              1: RatePointsPrice? - points rate, if applicable when searching for points rates
     *              2: RatePrice? - cash rate without taxes & fees
     *              3: RatePrice? - full price cash rate WITH taxes and fees included
     */
    suspend fun findProductsForPropertyId(
            bookingModel: BookingModel,
            dateRange: Pair<Calendar, Calendar>? = null
    ): Either<Map<String, Triple<RatePointsPrice?, RatePrice?, RatePrice?>>, ApiError> =
            withContext(
                    Dispatchers.IO
            ) {
                val startDate = if (dateRange != null) {
                    dateRange.first.time
                } else {
                    Date(bookingModel.search.startDate.getOrDefault())
                }

                val endDate = if (dateRange != null) {
                    dateRange.second.time
                } else {
                    Date(bookingModel.search.endDate.getOrDefault())
                }

                val input = ProductByPropertySearchInput(
                        propertyId = bookingModel.search.area.property?.propertyCode.orEmpty(),
                        options = ProductSearchOptionsInput(
                                flexibleDates = true.toOptional(),
                                startDate = dateResolver.dateToString(startDate).orEmpty(),
                                endDate = dateResolver.dateToString(endDate).toOptional(),
                                quantity = bookingModel.search.numberOfRooms.toOptional(),
                                numberInParty = bookingModel.search.numberOfGuests.toOptional(),
                                customerId = authManager.customerId.toOptional(),
                                rateRequestTypes = buildRequestRateType(
                                        bookingModel.search.rateNameCodes,
                                        bookingModel.search.area.offer,
                                        bookingModel.search.isSearchingWithPoints(),
                                        bookingModel.search.getSpecialRates().isNotEmpty()
                                ).toOptional()
                        )
                )

                val searchResponse = searchGQLService.searchProductsByProperty(input)

                if (searchResponse is Either.Success) {
                    val rateMap = buildDateRateMap(
                            searchResponse.value.response?.searchProductsByProperty
                    )
                    when {
                        rateMap.isNotEmpty() -> Either.Success(rateMap)
                        else -> {
                            searchResponse.value.response?.searchProductsByProperty?.status?.firstOrNull()
                                    ?.let {
                                        Either.Failure(
                                                ApiError(
                                                        message = it.responseStatus?.messages?.firstOrNull()?.dev?.responseMessage?.message,
                                                        code = it.responseStatus?.code,
                                                        httpStatus = it.responseStatus?.httpStatus,
                                                )
                                        )
                                    } ?: Either.Failure(
                                    ApiError("Failed to fetch products by property")
                            )
                        }
                    }
                } else {
                    val reason = (searchResponse as? Either.Failure)?.reason ?: ""
                    Either.Failure(ApiError("Failed to fetch products by property: $reason"))
                }
            }

    /**
     * Take in the arguments from the SearchModel and find the Lowest Available Rates
     * Search by Location by passing in country / state code ex. country OR USA state
     */
    suspend fun findLowestRatesByLocation(
            searchModel: SearchModel,
    ): Either<List<LARItem>, ApiError> = withContext(Dispatchers.IO) {
        val isForceFailureEnabled = featureFlagRepository.isFlagEnabled(
                FeatureFlagEntry.FORCE_SEARCH_RESULTS_FAILURE_FEATURE
        )
        val includeUnavailableProperties = searchModel.filters?.showAvailableOnly == false
        val searchOptions =
                lowestAvailableRateSearchOptionsInput(searchModel, includeUnavailableProperties)

        val terms = lowestAvailableRatesFacetTermInput(searchModel)

        val searchCriteria = LowestAvailableRatesLocationSearchInput(
                facets = LowestAvailableRatesFacetInput(
                        terms = terms.toOptional()
                ).toOptional(),
                options = searchOptions
        )

        val sortArguments = lowestAvailableRatesSearchSort(searchModel)
        val searchResponse = searchGQLService.searchLowestAvailableRatesByLocation(
                searchCriteria,
                sortArguments
        )

        if (!isForceFailureEnabled && searchResponse is Either.Success &&
            searchResponse.value.response?.searchLowestAvailableRatesByLocation?.status?.firstOrNull()?.responseStatus?.httpStatus == 200
        ) {
            Either.Success(
                    buildLowestItems(
                            searchResponse = searchResponse.value.response?.searchLowestAvailableRatesByLocation?.lARSearchConnection,
                            includeUnavailableProperties = includeUnavailableProperties,
                            roomQuantity = searchModel.numberOfRooms,
                            childAges = searchModel.childAges
                    )
            )

        } else {
            val isSearchFallbackEnabled = featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.SEARCH_RESULTS_FALLBACK_FEATURE
            )
            val reason = (searchResponse as? Either.Failure)?.reason ?: ""
            val apiError = ApiError(
                    "Failed to fetch LAR information by location: $reason"
            )
            if (isSearchFallbackEnabled) {
                updateBookingRepoWithLarFailure()
                Either.Success(
                        createFallbackListByLARQuery(searchModel = searchModel, apiError = apiError)
                )
            } else {
                Either.Failure(apiError)
            }
        }
    }

    private suspend fun gqlFindLowestRatesByGeoLocation(
            searchModel: SearchModel
    ): Either<List<LARItem>, ApiError> {
        val includeUnavailableProperties = searchModel.filters?.showAvailableOnly == false
        val searchOptions =
                lowestAvailableRateSearchOptionsInput(searchModel, includeUnavailableProperties)
        val searchCriteria = LowestAvailableRatesGeolocationSearchInput(
                latitude = searchModel.area.location?.latitude.getOrDefault(),
                longitude = searchModel.area.location?.longitude.getOrDefault(),
                distance = searchModel.area.location?.distance.getOrDefault(
                        SearchLocationBuilder.SMART_DESTINATION_ACTUAL_RADIUS
                )
                        .toOptional(),
                options = searchOptions
        )
        val isForceFailureEnabled = featureFlagRepository.isFlagEnabled(
                FeatureFlagEntry.FORCE_SEARCH_RESULTS_FAILURE_FEATURE
        )
        val sortArguments = lowestAvailableRatesSearchSort(searchModel)
        val searchResponse =
                searchGQLService.searchLowestAvailableRatesByGeolocation(
                        searchCriteria,
                        sortArguments
                )

        return if (!isForceFailureEnabled && searchResponse is Either.Success &&
            searchResponse.value.response?.searchLowestAvailableRatesByGeolocation?.status?.firstOrNull()?.responseStatus?.httpStatus == 200
        ) {
            Either.Success(
                    buildLowestItems(
                            searchResponse = searchResponse.value.response?.searchLowestAvailableRatesByGeolocation?.lARSearchConnection,
                            includeUnavailableProperties = includeUnavailableProperties,
                            roomQuantity = searchModel.numberOfRooms,
                            childAges = searchModel.childAges
                    )
            )

        } else {
            val isSearchFallbackEnabled = featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.SEARCH_RESULTS_FALLBACK_FEATURE
            )
            val reason = (searchResponse as? Either.Failure)?.reason ?: ""
            val apiError = ApiError(
                    "Failed to fetch LAR information by geolocation (gql): $reason"
            )
            if (isSearchFallbackEnabled) {
                updateBookingRepoWithLarFailure()
                Either.Success(
                        createFallbackListByLARQuery(searchModel = searchModel, apiError = apiError)
                )
            } else {
                Either.Failure(apiError)
            }
        }
    }

    /**
     * Helper function for adding either country or state facet input.
     */
    private fun lowestAvailableRatesFacetTermInput(
            searchModel: SearchModel
    ): List<LowestAvailableRatesFacetTermInput> {
        val terms = mutableListOf<LowestAvailableRatesFacetTermInput>().apply {
            add(
                    LowestAvailableRatesFacetTermInput(
                            type = LowestAvailableRatesFacetType.COUNTRIES.toOptional(),
                            dimensions = listOf(searchModel.area.location?.countryCode).toOptional()
                    )
            )
            searchModel.filters?.brands?.emptyToNull()?.let {
                add(
                    LowestAvailableRatesFacetTermInput(
                        type = LowestAvailableRatesFacetType.BRANDS.toOptional(),
                        dimensions = searchModel.filters.brands.map { it.name }.toOptional()
                    )
                )
            }
            searchModel.area.location?.stateCode?.let {
                add(
                        LowestAvailableRatesFacetTermInput(
                                type = LowestAvailableRatesFacetType.STATES.toOptional(),
                                dimensions = listOf(
                                        searchModel.area.location.stateCode
                                ).toOptional()
                        )
                )
            }

        }

        return terms
    }

    private fun lowestAvailableRatesSearchSort(
            searchModel: SearchModel
    ): LowestAvailableRatesSearchSort {
        val userSortOrder = searchModel.filters?.sortOrder

        val sortOrder = userSortOrder?.gqlValue?.let {
            LowestAvailableRatesSearchSortField.safeValueOf(it)
        } ?: LowestAvailableRatesSearchSortField.DISTANCE

        val sortDirection = userSortOrder?.gqlSortDirection ?: SortDirection.ASC

        val sortItem = LowestAvailableRatesSearchSortOrder(
                direction = sortDirection.toOptional(),
                field = sortOrder.toOptional()
        )

        return LowestAvailableRatesSearchSort(
                fields = listOf(sortItem).toOptional()
        )
    }

    private suspend fun lowestAvailableRateSearchOptionsInput(
            searchModel: SearchModel,
            includeUnavailableProperties: Boolean,
            dateRange: Pair<Calendar, Calendar?>? = null
    ): LowestAvailableRateSearchOptionsInput {
        val startDate = if (dateRange != null) {
            dateRange.first.time
        } else {
            Date(searchModel.startDate ?: DateUtils.getTodayCalendar().timeInMillis)
        }

        val endDate = if (dateRange != null) {
            dateRange.second?.time
        } else {
            Date(searchModel.endDate ?: DateUtils.getTomorrowCalendar().timeInMillis)
        }

        val endDateString = endDate?.let {
            dateResolver.dateToString(endDate)
        }

        // If enabled, we will request P17 whenever we are searching for points rates
        val isPointSaversEnabled = featureFlagRepository.isFlagEnabled(
                FeatureFlagEntry.SEARCH_RESULTS_POINT_SAVERS_FEATURE
        )

        return LowestAvailableRateSearchOptionsInput(
                startDate = dateResolver.dateToString(startDate).orEmpty(),
                endDate = endDateString.toOptional(),
                quantity = searchModel.numberOfRooms.toOptional(),
                numberInParty = searchModel.numberOfGuests.toOptional(),
                includeTaxesAndFees = true.toOptional(),
                includeMandatoryFees = mandatoryFeesUtils.isMandatoryFeesEnabled().toOptional(),
                includeUnavailableProperties = includeUnavailableProperties.toOptional(),
                customerId = authManager.customerId.toOptional(),
                rateRequestTypes = buildRequestRates(
                        searchModel.rateNameCodes,
                        searchModel.area.offer,
                        isPointSaversEnabled
                ).toOptional()
        )
    }

    private fun buildRequestRates(
            rateNameCodes: List<(Pair<String, String>)>,
            offer: OfferModel?,
            isPointSaversEnabled: Boolean
    ): List<RateRequestOption> =
            mutableListOf<RateRequestOption>().apply {
                addAll(
                        rateNameCodes.map { pair ->
                            val rateType = RateRequestType.values().firstOrNull { rateType ->
                                pair.containsEither(rateType.rawValue, true)
                            }

                            if (rateType == null) {
                                RateRequestOption(
                                        RateRequestType.CLUSTER.toOptional(),
                                        pair.second.toOptional()
                                )
                            } else {
                                RateRequestOption(rateType.toOptional())
                            }
                        }
                )

                val shouldAddPointSavers = isPointSaversEnabled && rateNameCodes.any {
                    RateTypeCode.isInPointsOnlyRedemptionRates(it.second)
                }

                if (shouldAddPointSavers) {
                    add(
                            RateRequestOption(
                                    RateRequestType.CLUSTER.toOptional(),
                                    CODE_POINTS_SAVERS.toOptional()
                            )
                    )
                }
                offer?.let {
                    add(
                            RateRequestOption(
                                    RateRequestType.CLUSTER.toOptional(),
                                    offer.clusterCode.toOptional()
                            )
                    )
                }
            }

    private fun buildRequestRateTypes(
            rateNameCodes: List<Pair<String, String>>,
            offer: OfferModel?
    ): List<RateType> =
            mutableListOf<RateType>().apply {
                addAll(
                        rateNameCodes.map { pair ->
                            RateType(pair.first, pair.second)
                        }
                )
                offer?.let { add(RateType(CLUSTER_RATE_TYPE, it.clusterCode)) }
            }

    /**
     * The business logic used is as follows:
     *
     * MBOP offer trumps all -> always send offer code over everything since it is an offer search
     * Points and cash search -> send points (Redemption) rate
     * Cash with special rates search -> take the first in the list that matches a special rate
     * Cash and no special rates -> send Standard Rate
     *
     * @param rateNameCodes - list of all the selected rate codes
     * @param offer - offer object is avaiable
     * @param isSearchingWithPoints - user is doing a points search
     * @param hasSpecialRates - user has selected special rates
     * @return
     */
    private fun buildRequestRateType(
            rateNameCodes: List<Pair<String, String>>,
            offer: OfferModel?,
            isSearchingWithPoints: Boolean,
            hasSpecialRates: Boolean
    ): List<RateRequestTypeOption> =
            mutableListOf<RateRequestTypeOption>().apply {
                when {
                    offer != null -> {
                        add(
                                RateRequestTypeOption(
                                        RateRequestType.CLUSTER.toOptional(),
                                        offer.clusterCode.toOptional()
                                )
                        )
                    }

                    isSearchingWithPoints -> {
                        val rateType = rateNameCodes.firstOrNull {
                            RateTypeCode.isInAllRedemptionRates(it.second)
                        }

                        // default to points rate if no redemption rate exists shouldn't happen
                        rateType?.let {
                            add(
                                    RateRequestTypeOption(
                                            RateRequestType.REDEMPTION.toOptional(),
                                            it.second.toOptional()
                                    )
                            )
                        } ?: add(
                                RateRequestTypeOption(
                                        RateRequestType.REDEMPTION.toOptional(),
                                        CODE_POINTS.toOptional()
                                )
                        )
                    }

                    hasSpecialRates -> {
                        val specialRateCode = rateNameCodes.find { isSpecialCategory(it.second) }

                        // default to standard rate if no special rate exists shouldn't happen
                        specialRateCode?.let {
                            addSpecialRate(it)
                        } ?: add(
                                standardRateRequestOption
                        )
                    }

                    else -> {
                        add(
                                standardRateRequestOption
                        )
                    }
                }
            }

    private fun MutableList<RateRequestTypeOption>.addSpecialRate(
            specialRateCode: Pair<String, String>
    ) {
        // checked specifically for senior because CODE_SENIOR value is not the same as RateRequestType senior values
        if (specialRateCode.second == CODE_SENIOR) {
            add(
                    RateRequestTypeOption(
                            RateRequestType.SENIOR_S9R.toOptional(),
                            specialRateCode.second.toOptional()
                    )
            )
        } else {
            val rateType = RateRequestType.entries.firstOrNull { rateType ->
                specialRateCode.containsEither(rateType.rawValue, true)
            }

            val rateRequestTypeOption = if (rateType == null) {
                RateRequestTypeOption(
                        RateRequestType.CLUSTER.toOptional(),
                        specialRateCode.second.toOptional()
                )
            } else {
                RateRequestTypeOption(
                        rateType.toOptional(),
                        specialRateCode.second.toOptional()
                )
            }

            add(rateRequestTypeOption)
        }
    }

    /**
     * Builds a list of LARItems from the Preload DB if the LAR API call fails.
     *
     * @param searchModel - search model containing information about the user's search
     * @param propertyIds - list of property Ids(if user was executing a byPropertyIds search)
     */
    private suspend fun createFallbackListByLARQuery(
            searchModel: SearchModel,
            propertyIds: List<String>? = null,
            apiError: ApiError
    ): List<LARItem> {
        val isPropertyIdsSearch = propertyIds != null
        val locationModel = searchModel.area.location
        val isLocationSearch =
                locationModel?.isCountrySearch == true || locationModel?.isStateSearch == true
        val isGeolocationSearch = searchModel.hasLatLng
        val endpoint = when {
            isPropertyIdsSearch -> "byPropertyIds"
            isLocationSearch -> "byLocation"
            isGeolocationSearch -> "byGeolocation"
            else -> ""
        }
        CrashReporter.logFailureBreadCrumb(
                currentClass = LARBuilder::class.java,
                methodName = "createFallbackListByLARQuery",
                errorMessage = "LAR Search $endpoint - using fallback",
                apiError = apiError
        )
        return when {
            isPropertyIdsSearch -> {
                val preloadByPropertyIds = dbRunOrNull {
                    preLoadPropertyInfoDao.getPreLoadPropertyInfo(propertyIds.orEmpty())
                }?.map { PreLoadPropertyModelWithDistance(it) }.orEmpty()
                buildFallbackLARList(preloadByPropertyIds, propertyIds)
            }

            isLocationSearch -> {
                //check if user searched with country or state code
                val preloadByLocation =
                        if (locationModel?.isCountrySearch == true && locationModel.countryCode?.isNotEmpty() == true) {
                            dbRunOrNull {
                                preLoadPropertyInfoDao.getPreLoadPropertyInfoCountryList(
                                        listOf(locationModel.countryCode)
                                )
                            }?.map { PreLoadPropertyModelWithDistance(it) }.orEmpty()
                        } else if (locationModel?.stateCode?.isNotEmpty() == true) {
                            dbRunOrNull {
                                preLoadPropertyInfoDao.getPreLoadPropertyInfoStateList(
                                        locationModel.stateCode
                                )
                            }?.map { PreLoadPropertyModelWithDistance(it) }.orEmpty()
                        } else {
                            emptyList()
                        }
                buildFallbackLARList(preloadByLocation)
            }

            isGeolocationSearch -> {
                val preloadByGeolocation =
                        if (locationModel?.longitude != null && locationModel.latitude != null) {
                            getPreloadPropertiesWithinMaxDistance(
                                    searchLatitude = locationModel.latitude,
                                    searchLongitude = locationModel.longitude
                            )
                        } else {
                            emptyList()
                        }
                buildFallbackLARList(preloadByGeolocation)
            }

            else -> emptyList()
        }
    }

    /**
     * Builds the lar list for the fallback search flow from the preload models.
     *
     * @param preloadPropertyWithDistanceList - list of pairs consisting of distance and preload property model
     * @param propertyIds - list of propertyIds(if user was doing byPropertyIds search)
     */
    private suspend fun buildFallbackLARList(
            preloadPropertyWithDistanceList: List<PreLoadPropertyModelWithDistance>,
            propertyIds: List<String>? = null
    ): List<LARItem> {
        val ignoreDBProperties = configRepository.config().first().ignorePreloadDBPropertiesLAR
        val expiredRatings = mutableListOf<PreLoadPropertyModel>()
        //get the property info models based on property ids returned
        val propertyModels = if (propertyIds == null) {
            //get the property info list using set of properties returned by the database
            val preloadPropertyIds =
                    preloadPropertyWithDistanceList.map { it.property.propertyCode }
            propertyInfoDao.getPropertyInfoList(preloadPropertyIds)
        } else {
            //if user was executing a byPropertyIds search use original list from query
            propertyInfoDao.getPropertyInfoList(propertyIds)
        }
        val larList = preloadPropertyWithDistanceList.mapNotNull { propertyWithDistance ->
            mapPropertyInfoFromCache(
                    propertyId = propertyWithDistance.property.propertyCode,
                    propertyInfo = propertyModels.firstOrNull { prop ->
                        propertyWithDistance.property.propertyCode.equals(
                                prop.propertyCode,
                                ignoreCase = true
                        )
                    },
                    preloadModel = propertyWithDistance.property,
                    ignoreDBProperties = ignoreDBProperties,
                    expiredRatings = expiredRatings,
            )?.let {
                LARItem(
                        property = it,
                        rates = null,
                        distance = propertyWithDistance.distance
                )
            }

        }
        if (expiredRatings.isNotEmpty()) {
            updateExpiredRatings(expiredRatings, larList.toMutableList())
        }
        return larList
    }

    /**
     * Calculates the latitude and longitude ranges for a given point and degree range.
     * The ranges are calculated to be within +/- the specified range of the given latitude and longitude.
     *
     * Note: If the latitude or longitude is negative, the range will be flipped so that the larger
     * number is first in the pair.
     *
     * ±0.1° translates to approximately ±11.1 km or ±6.9 miles
     *
     * @param lat The latitude
     * @param lng The longitude
     * @param range The range to be added/subtracted from the latitude and longitude
     * @return A pair of range pairs
     */
    private fun getLatLngRange(
            lat: Double,
            lng: Double,
            range: Double = 1.0
    ): Pair<Pair<Double, Double>, Pair<Double, Double>> {
        val latRange = if (lat > 0) {
            Pair(lat - range, lat + range)
        } else {
            Pair(lat + range, lat - range)
        }
        val lngRange = if (lng > 0) {
            Pair(lng - range, lng + range)
        } else {
            Pair(lng + range, lng - range)
        }
        return Pair(latRange, lngRange)
    }

    /**
     * Get pre-load properties with locations within the [MAXIMUM_FALLBACK_DISTANCE_IN_METERS] using
     * the haversine formula to calculate the distance between two points on a sphere.
     *
     * @param searchLatitude
     * @param searchLongitude
     * @return [SearchGQLService.MAX_LAR_QUERY] properties within [MAXIMUM_FALLBACK_DISTANCE_IN_METERS]
     * of the passed coordinate
     */
    private suspend fun getPreloadPropertiesWithinMaxDistance(
            searchLatitude: Double,
            searchLongitude: Double
    ): List<PreLoadPropertyModelWithDistance> {
        val (latRange, lngRange) = getLatLngRange(
                lat = searchLatitude,
                lng = searchLongitude
        )
        val preloadDatabaseProperties = dbRunOrNull {
            preLoadPropertyInfoDao.getPreLoadPropertyInfoByRange(
                    latStart = latRange.first,
                    latEnd = latRange.second,
                    lngStart = lngRange.first,
                    lngEnd = lngRange.second
            )
        }.orEmpty()

        val filteredAndSortedProperties =
                preloadDatabaseProperties.asSequence().mapNotNull { property ->
                    val propertyLatitude: Double? = property.latitude?.toDouble()
                    val propertyLongitude: Double? = property.longitude?.toDouble()
                    if (propertyLatitude != null && propertyLongitude != null) {
                        val distance = calculateDistanceBetweenCoordinates(
                                lat1 = searchLatitude,
                                lon1 = searchLongitude,
                                lat2 = propertyLatitude,
                                lon2 = propertyLongitude
                        )
                        PreLoadPropertyModelWithDistance(
                                property = property,
                                distance = distance,
                        )
                    } else {
                        null
                    }
                }.filter { propertyWithDistance ->
                    propertyWithDistance.distance.getOrDefault() <= MAXIMUM_FALLBACK_DISTANCE_IN_METERS
                }.sortedBy { propertyWithDistance ->
                    propertyWithDistance.distance
                }.take(SearchGQLService.MAX_LAR_QUERY).toList()

        return filteredAndSortedProperties
    }

    /**
     * Calculate distance in meters between two points in sphere using the haversine formula
     *
     * @param lat1
     * @param lon1
     * @param lat2
     * @param lon2
     * @return distance in meters between the passed in coordinates
     */
    private fun calculateDistanceBetweenCoordinates(
            lat1: Double,
            lon1: Double,
            lat2: Double,
            lon2: Double
    ): Double {
        val latitudeInRadians = Math.toRadians(lat2 - lat1)
        val longitudeInRadians = Math.toRadians(lon2 - lon1)
        val a = (sin(latitudeInRadians / 2) * sin(latitudeInRadians / 2)) +
                (
                        cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                                sin(longitudeInRadians / 2) * sin(longitudeInRadians / 2)
                        )
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return c * RADIUS_OF_EARTH_POLES_IN_KM * KM_TO_METERS_CONVERSION
    }

    private suspend fun buildLowestItems(
            searchResponse: LARSearchConnection?,
            includeUnavailableProperties: Boolean,
            roomQuantity: Int,
            childAges: List<Int>
    ): List<LARItem> {
        val larList = mutableListOf<LARItem>()
        val expiredRatings = mutableListOf<PreLoadPropertyModel>()
        val missingItems = mutableListOf<String>()
        val isMandatoryFeesEnabled = mandatoryFeesUtils.isMandatoryFeesEnabled()
        val config = configRepository.config().first()
        val ignoreDBProperties = config.ignorePreloadDBPropertiesLAR
        allInclusivePropertyList = config.allInclusiveProperties

        searchResponse?.let { resp ->

            // result property Ids
            val propIds = resp.edges.mapNotNull { it?.node?.property?.id }

            // load first from updated property DB
            val propertyModels = propertyInfoDao.getPropertyInfoList(propIds)

            // get fallback preload data
            val preloadModels = dbRunOrNull {
                preLoadPropertyInfoDao.getPreLoadPropertyInfo(
                        propIds
                )
            }.orEmpty()

            //pull in adult only properties
            val adultOnlyProperties = configRepository.config().firstOrNull()?.adultOnlyProperties
            resp.edges.forEach { edge ->
                edge?.node?.let { node ->
                    //if there is no rate and we are not including unavailable props, we should skip this
                    if (node.rates.isNullOrEmpty() && !includeUnavailableProperties) {
                        return@forEach
                    }

                    val propId = node.property?.id.orEmpty()
                    //if searching with kids and property is on the adults only list skip
                    if (childAges.isNotEmpty() &&
                        adultOnlyProperties?.contains(
                                s = propId, ignoreCase = true
                        ) == true
                    ) {
                        return@forEach
                    }

                    val item = buildSingleLarItem(
                            node = node,
                            propertyInfo = propertyModels.firstOrNull {
                                it.propertyCode.equals(
                                        propId,
                                        ignoreCase = true
                                )
                            },
                            preloadModel = preloadModels.firstOrNull {
                                it.propertyCode.equals(
                                        propId,
                                        ignoreCase = true
                                )
                            },
                            expiredRatings = expiredRatings,
                            roomQuantity = roomQuantity,
                            isMandatoryFeesEnabled = isMandatoryFeesEnabled,
                            ignoreDBProperties = ignoreDBProperties
                    )

                    when (item) {
                        is Either.Success -> larList.add(item.value)
                        is Either.Failure -> missingItems.add(item.reason)
                    }
                }
            }
        }

        // fetch any missing property data
        getPropertyInfo(missingItems).let { list ->
            larList.addAll(
                    list.mapNotNull { propertyInfo ->
                        searchResponse?.edges?.firstOrNull {
                            it?.node?.property?.id.equals(propertyInfo.propertyCode, true)
                        }?.node?.let { node ->

                            val item = buildSingleLarItem(
                                    node = node,
                                    propertyInfo = propertyInfo,
                                    preloadModel = null, //null here because we wouldn't be here if it wasn't already missing
                                    expiredRatings = expiredRatings,
                                    roomQuantity = roomQuantity,
                                    isMandatoryFeesEnabled = isMandatoryFeesEnabled,
                                    ignoreDBProperties = ignoreDBProperties
                            )
                            (item as? Either.Success)?.value
                        }
                    }
            )
        }

        // Check if we need to reach out for some ratings
        if (expiredRatings.isNotEmpty()) {
            updateExpiredRatings(expiredRatings, larList)
        }

        return larList
    }

    /**
     * Builds the [LARItem] from the data available, if possible.
     * If not returns an [Either.Failure] with the property ID.
     *
     * Also updates [expiredRatings] with the list of properties that need
     * to have their hotel ratings updated before displaying on UI
     */
    private fun buildSingleLarItem(
            node: LARSearchConnection.Node,
            propertyInfo: PropertyInfoModel?,
            preloadModel: PreLoadPropertyModel?,
            expiredRatings: MutableList<PreLoadPropertyModel>,
            roomQuantity: Int,
            isMandatoryFeesEnabled: Boolean,
            ignoreDBProperties: List<String>
    ): Either<LARItem, String> {
        val propertyId: String? = node.property?.id
        return propertyId?.let {
            val larProperty: LARPropertyModel? = mapPropertyInfoFromCache(
                    propertyId = it,
                    propertyInfo = propertyInfo,
                    preloadModel = preloadModel,
                    ignoreDBProperties = ignoreDBProperties,
                    expiredRatings = expiredRatings,
            )
            val larRates: LARRateModel = mapRatesInfo(
                    node = node, roomQuantity = roomQuantity,
                    isMandatoryFeesEnabled = isMandatoryFeesEnabled
            )
            mapPropInfoToLARItem(
                    propertyId = it,
                    larProperty = larProperty,
                    larRates = larRates,
                    distance = node.distance,
            )
        } ?: run {
            // this should never happen - log error to Embrace
            CrashReporter.logFailureBreadCrumb(
                    currentClass = LARBuilder::class.java,
                    methodName = "buildSingleLarItem",
                    errorMessage = "Missing property ID when building LAR Items"
            )
            Either.Failure("")
        }
    }

    /**
     * Returns map of dates and the corresponding lowest rates for that day.
     *
     * Triple<RatePointsPrice?, RatePrice?, RatePrice?>>
     *              1: RatePointsPrice? - points rate, if applicable when searching for points rates
     *              2: RatePrice? - cash rate without taxes & fees OR cash + mandatory Fee rate
     *              3: RatePrice? - full price cash rate WITH taxes and fees included
     *
     * LEGAL REQUIREMENT:
     * Mandatory Fees must be displayed on Flex calender rates when
     * (1) English locale
     * (2) include Taxes & Fees toggle is OFF (otherwise it's already included in the grand total)
     * (3) Mandatory Fees FF is ON
     * https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/329550573/Mandatory+Fees+Overview
     */
    private suspend fun buildDateRateMap(
            searchResponse: AndroidProductsByPropertyQuery.SearchProductsByProperty?
    ): Map<String, Triple<RatePointsPrice?, RatePrice?, RatePrice?>> {
        val rateMap = mutableMapOf<String, Triple<RatePointsPrice?, RatePrice?, RatePrice?>>()
        val isMandatoryFeesEnabled = mandatoryFeesUtils.isMandatoryFeesEnabled()

        searchResponse?.edges?.forEach { edge ->

            edge?.node?.onHotelRoom?.let { hotelRoom ->
                hotelRoom.rateDetails?.firstOrNull().let { details ->
                    val points =
                            details?.rateAmounts?.firstOrNull()?.lowestAvailableRateAmount?.let { rate ->
                                RatePointsPrice(freeNights = rate.freeNights, points = rate.points)
                            }
                    val totalRate = if (isMandatoryFeesEnabled) {
                        hotelRoom.totalPricing?.rateAmounts?.firstOrNull()
                                ?.lowestAvailableRateAmount
                    } else {
                        hotelRoom.rateDetails?.firstOrNull()?.rateAmounts?.firstOrNull()
                                ?.lowestAvailableRateAmount
                    }?.toRatePrice(
                            // need to pass false here so that it will use amount instead of amountPlusMandatoryFees
                            // this is ONLY needed for the LAR call for FlexDates
                            fullPrice = false,
                            showMandatoryFees = false
                    )

                    // need to pass false here so that it will use amount instead of totalAmount
                    // this is ONLY needed for the LAR call for FlexDates
                    val totalRateFullPrice = hotelRoom.totalPricing?.rateAmountsByMode?.grandTotal
                            ?.lowestAvailableRateAmount?.toRatePrice(
                                    fullPrice = false,
                                    showMandatoryFees = false
                            )
                    rateMap[details?.startDate.toString()] = Triple(
                            points, totalRate, totalRateFullPrice
                    )
                }
            }
        }

        return rateMap
    }

    private suspend fun getPropertyInfo(propertyIds: List<String>): List<PropertyInfoModel> =
            if (propertyIds.isEmpty()) {
                emptyList()
            } else {
                // add logs to analyze APP-57873
                CrashReporter.leaveBreadcrumbMessageForPropertyList(
                    this.javaClass.simpleName,
                    "getPropertyInfo>propertyIds",
                    propertyIds
                )
                propertyRepository.getPropertyInformation(propertyIds).observeProperties(
                        propertyIds.size
                )
                        .filterTerminalValues().first().value().orEmpty().let { list ->

                            if (propertyIds.size != list.size) {
                                val missingIds = mutableListOf<String>()

                                // determine which property IDs are missing from the result set
                                propertyIds.forEach { id ->
                                    if (list.find { property ->
                                            property.propertyCode.equals(
                                                    id, true
                                            )
                                        } == null
                                    ) {
                                        missingIds.add(id)
                                    }
                                }

                                TLogger.e(TAG, "Failed to retrieve property info for $missingIds")
                            }
                            list
                        }
            }

    /**
     * Generates a [LARRateModel] from the LAR response.
     * TODO: APP-25481 - investigate the performance with this function's runtime
     */
    private fun mapRatesInfo(
            node: LARSearchConnection.Node,
            roomQuantity: Int,
            isMandatoryFeesEnabled: Boolean
    ): LARRateModel {
        val lowestRates: List<LowestAvailableRate>? =
                node.rates?.mapNotNull { rate -> rate?.lowestAvailableRate }
        val points =
                lowestRates?.findLowestPointRate()?.let { foundRate -> foundRate * roomQuantity }
        return LARRateModel(
                allAvailableFullPriceRates = lowestRates?.toRatePrices(
                        fullPrice = true,
                        showMandatoryFees = isMandatoryFeesEnabled
                ),
                lowestRate = lowestRates?.findLowestRate(
                        fullPrice = false,
                        showMandatoryFees = isMandatoryFeesEnabled
                ),
                lowestRateFullPrice = lowestRates?.findLowestRate(
                        fullPrice = true,
                        showMandatoryFees = isMandatoryFeesEnabled
                ),
                points = points,
                lowestPointsRateCode = lowestRates?.findLowestPointRateCode(points),
                mandatoryFee = lowestRates?.findMandatoryRate(isMandatoryFeesEnabled),
                maxOccupancyMessage = lowestRates?.maxOccupancyMessage(),
                isRatesUnavailable = lowestRates?.isRatesUnavailable(),
                isSpecialRate = lowestRates?.isSpecialRate(),
                hasNoRates = lowestRates?.noRates().getOrTrue(),
        )
    }

    /**
     * Generates a [LARRateModel] from the LAR response.
     * TODO: APP-25481 - investigate the performance with this function's runtime
     */
    private fun mapeAPIRatesInfo(
            resultItem: LowestAvailableRates,
            roomQuantity: Int,
            isMandatoryFeesEnabled: Boolean
    ): LARRateModel {
        val lowestRates = resultItem.toRatePriceList(
                includeTaxesAndFees = false,
                isMandatoryFeesEnabled = isMandatoryFeesEnabled
        )
        val lowestRatesFullPrice = resultItem.toRatePriceList(
                includeTaxesAndFees = true,
                isMandatoryFeesEnabled = isMandatoryFeesEnabled
        )
        val points = resultItem.rates?.firstNotNullOfOrNull { rate ->
            // grabs the first non-null result of this transformation
            rate.pointsPerUnit?.points
        }?.let { foundRate -> foundRate * roomQuantity }
        return LARRateModel(
                allAvailableFullPriceRates = lowestRatesFullPrice,
                lowestRate = lowestRates.getLowestRate(),
                lowestRateFullPrice = lowestRatesFullPrice.getLowestRate(),
                points = points,
                lowestPointsRateCode = null, // we don't specify which points rate code was responsible for the lowest points rate found
                mandatoryFee = resultItem.getMandatoryRate(isMandatoryFeesEnabled),
                isRatesUnavailable = resultItem.rates?.isEAPIRateUnavailable(),
                isSpecialRate = resultItem.rates?.isSpecialEAPIRate(),
                maxOccupancyMessage = resultItem.rates?.maxOccupancyExceededMessage(),
                hasNoRates = resultItem.rates?.hasNoRates().getOrTrue(),
        )
    }

    /**
     * Maps the property data from whichever source to a [LARPropertyModel], if available.
     * Returns null if no property data is already available in existing cache / Preload DB OR
     * if this hotel is specified in the [ignoreDBProperties] list.
     */
    private fun mapPropertyInfoFromCache(
            propertyId: String,
            propertyInfo: PropertyInfoModel?,
            preloadModel: PreLoadPropertyModel?,
            ignoreDBProperties: List<String>,
            expiredRatings: MutableList<PreLoadPropertyModel>,
    ): LARPropertyModel? {
        // If an existing PropertyInfoModel object is retrieved from PropertyRepo cache, we will use it.
        // Otherwise we will try to use the data from the Preload Property DB (from mrt_preload.json).
        val propInfo = propertyInfo ?: preloadModel.takeIf {
            // APP-21071: do NOT use PreLoad DB data for the properties specified in config JSON
            // to be skipped -- force a propertyBasicInfo call unless we already have in cache
            !ignoreDBProperties.contains(propertyId)
        }

        // depending on where we got the property data, we need to load differently
        return when (propInfo) {
            is PreLoadPropertyModel -> {
                // when loading from PreLoad DB, check if the property's rating data is expired
                // and if so, remember that for later so we can refresh it
                if (propInfo.isRatingExpired()) {
                    expiredRatings.add(propInfo)
                }
                propInfo.toLARPropertyModel()
                        .applyAllInclusiveAmenitiesFlag(
                                allInclusivePropertyList.contains(propertyId)
                        )
            }

            is PropertyInfoModel -> propInfo.toLARPropertyModel()
                    .applyAllInclusiveAmenitiesFlag(allInclusivePropertyList.contains(propertyId))

            else -> null
        }
    }

    private fun mapPropInfoToLARItem(
            propertyId: String,
            larProperty: LARPropertyModel?,
            larRates: LARRateModel,
            distance: Double?,
    ): Either<LARItem, String> = larProperty?.let { property ->
        // Build and add result to the list.
        Either.Success(
                LARItem(
                        property = property,
                        rates = larRates,
                        distance = distance,
                )
        )
    } ?: run {
        // If we have no rates or prop info from our cache, we will fetch it from APIs
        Either.Failure(propertyId)
    }

    /**
     * Updates the [expiredRatings] in the [larList].
     */
    private suspend fun updateExpiredRatings(
            expiredRatings: MutableList<PreLoadPropertyModel>,
            larList: MutableList<LARItem>
    ) {
        getRatings(expiredRatings)
        expiredRatings.forEach { propInfo ->
            // update the LAR List with the new ratings.
            val item = larList.firstOrNull { it.property.propertyCode == propInfo.propertyCode }
            item?.property?.hotelRating = HotelRatingModel(
                    averageRating = propInfo.averageRating,
                    reviewCount = propInfo.reviewCount
            )
        }
    }

    /**
     * function that loops through all the rates and the nested rate amounts to find the one that
     * is lowest that we will display to the user.
     *
     * LEGAL REQUIREMENT:
     * Mandatory Fees must be displayed on SearchResults + RLM for cash rates when
     * (1) English locale
     * (2) include Taxes & Fees toggle is OFF (otherwise it's already included in the grand total)
     * (3) Mandatory Fees FF is ON
     * https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/329550573/Mandatory+Fees+Overview
     */
    private fun List<LowestAvailableRate>.findLowestRate(
            fullPrice: Boolean,
            showMandatoryFees: Boolean
    ): RatePrice? {
        //find the rate block with the lowest Rates
        val lowestRate = filterNot {
            RateTypeCode.isInAllRedemptionRates(it.rateCategory?.value)
        }.minByOrNull { rate ->
            rate.rateAmounts?.firstOrNull {
                it?.lowestAvailableRateAmount?.rateMode?.code == CODE_LOWEST_AVERAGE_NIGHT_RATE
            }?.lowestAvailableRateAmount?.run {
                when {
                    fullPrice -> totalAmount?.monetaryAmountValues
                    showMandatoryFees -> amountPlusMandatoryFees?.monetaryAmountValues
                    else -> amount?.monetaryAmountValues
                }
            }?.origin?.value ?: Integer.MAX_VALUE
        }

        // retrieve the correct rate Amount
        val lowestAmount = lowestRate?.rateAmounts?.firstOrNull {
            it?.lowestAvailableRateAmount?.rateMode?.code == CODE_LOWEST_AVERAGE_NIGHT_RATE
        }?.lowestAvailableRateAmount

        return if (lowestRate == null || lowestAmount == null) {
            null
        } else {
            lowestAmount.toRatePrice(
                    code = lowestRate.rateCategory?.value
                            ?: lowestRate.rateCategory?.type?.code.orEmpty(),
                    description = lowestRate.rateCategory?.type?.description,
                    fullPrice = fullPrice,
                    showMandatoryFees = showMandatoryFees
            )
        }
    }

    /**
     * function that finds the mandatory rate from the first rate in the list
     *
     * @param showMandatoryFees - if Mandatory Fees feature flag is enabled
     *
     * LEGAL REQUIREMENT:
     * https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/329550573/Mandatory+Fees+Overview
     */
    private fun List<LowestAvailableRate>.findMandatoryRate(
            showMandatoryFees: Boolean
    ): RatePrice? {
        if (showMandatoryFees) {
            val rate = firstOrNull()
            return rate?.rateAmounts?.firstOrNull()?.lowestAvailableRateAmount?.mandatoryFees
                    ?.toRatePrice(
                            code = rate.rateCategory?.value
                                    ?: rate.rateCategory?.type?.code.orEmpty(),
                            description = rate.rateCategory?.type?.description,
                    )
        }

        return null
    }

    /**
     * Checks if we have any rateAmounts available or not
     */
    private fun List<LowestAvailableRate>.noRates(): Boolean =
            !any { !it.rateAmounts.isNullOrEmpty() }

    private fun List<LowestAvailableRate>.toRatePrices(
            fullPrice: Boolean,
            showMandatoryFees: Boolean
    ): List<RatePrice> = mapNotNull { rate ->
        val lowestAmount = rate.rateAmounts?.firstOrNull {
            it?.lowestAvailableRateAmount?.rateMode?.code == CODE_LOWEST_AVERAGE_NIGHT_RATE
        }?.lowestAvailableRateAmount

        lowestAmount?.toRatePrice(
                code = rate.rateCategory?.value
                        ?: rate.rateCategory?.type?.code.orEmpty(),
                description = rate.rateCategory?.type?.description,
                fullPrice = fullPrice,
                showMandatoryFees = showMandatoryFees
        )
    }

    /**
     * Function that loops through all the rates and their nested rate amounts to find the lowest
     * points rate. This could be null - will always be null if user didn't request to book with points.
     */
    private fun List<LowestAvailableRate>.findLowestPointRate(): Int? =
            find { rateCatCheck ->
                RateTypeCode.isInAllRedemptionRates(rateCatCheck.rateCategory?.value)
            }?.let { lowestAvailableRate ->
                val rateAmounts =
                        lowestAvailableRate.rateAmounts?.mapNotNull { it?.lowestAvailableRateAmount }
                rateAmounts?.firstOrNull { unitRateCheck ->
                    unitRateCheck.rateMode?.code == CODE_POINTS_PER_UNIT ||
                            unitRateCheck.rateMode?.code == CODE_POINTS_PLUS_CASH_UPGRADE_PER_UNIT
                }?.points
            }

    /**
     * Function to find the rate category value (ie. P17, MW1, etc.) of the lowest point rate from a list of LowestAvailableRates.
     * @param lowestPointRate The lowest point rate to match against the points in the rateAmounts of the LowestAvailableRate objects.
     */
    private fun List<LowestAvailableRate>.findLowestPointRateCode(lowestPointRate: Int?): String? =
            this.find { lar ->
                lar.rateAmounts?.firstOrNull { it?.lowestAvailableRateAmount?.points == lowestPointRate } != null
            }?.rateCategory?.value

    /**
     * If the max occupancy has been exceeded for any of the rooms,
     * Then returns the max occupancy message from GQL response.
     * This assumes that if it's exceeded for one room it's exceeded for all rooms in the list.
     */
    private fun List<LowestAvailableRate>.maxOccupancyMessage(): String? = firstOrNull()?.let {
        if (it.status?.code == CODE_RATE_STATUS_EXCEEDED) {
            it.status?.description
        } else {
            null
        }
    }

    /**
     * Is rates unavailable iterates through the rates to try to find one rate that
     * has a status that is [CODE_RATE_STATUS_AVAILABLE]. If one is found, returns false
     * otherwise will return true.
     *
     * @return
     */
    private fun List<LowestAvailableRate>.isRatesUnavailable(): Boolean = !this.any { rate ->
        rate.status?.code == CODE_RATE_STATUS_AVAILABLE
    }

    private fun List<LowestAvailableRate>.isSpecialRate(): Boolean = this.any { rate ->
        rate.rateCategory?.type?.code == CODE_RATE_CATEGORY_SPECIAL
    }

    /**
     * LEGAL REQUIREMENT:
     * Mandatory Fees must be displayed on SearchResults + RLM for cash rates when
     * (1) English locale
     * (2) include Taxes & Fees toggle is OFF (otherwise it's already included in the grand total)
     * (3) Mandatory Fees FF is ON
     * https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/329550573/Mandatory+Fees+Overview
     */
    private fun LowestAvailableRateAmount.toRatePrice(
            code: String? = null,
            description: String? = null,
            fullPrice: Boolean,
            showMandatoryFees: Boolean = false
    ): RatePrice {
        val rateAmount = when {
            fullPrice -> totalAmount?.monetaryAmountValues
            showMandatoryFees -> amountPlusMandatoryFees?.monetaryAmountValues
            else -> amount?.monetaryAmountValues
        }

        val originValue = rateAmount?.origin?.value.getOrDefault().toDouble()
        val originDecimalPoint = rateAmount?.origin?.valueDecimalPoint.getOrDefault()

        val localeValue = rateAmount?.locale?.value.getOrDefault().toDouble()
        val localeDecimalPoint = rateAmount?.locale?.valueDecimalPoint.getOrDefault()

        return RatePrice(
                code = code.getOrDefault(rateMode?.code.orEmpty()),
                description = description,
                originValue = Convert.formatToDecimalPlaces(
                        originValue,
                        originDecimalPoint
                ),
                originCurrency = rateAmount?.origin?.currency.getOrDefault(),
                localValue = Convert.formatToDecimalPlaces(
                        localeValue,
                        localeDecimalPoint
                ),
                localCurrency = rateAmount?.locale?.currency.getOrDefault()
        )
    }

    /**
     * Refreshes the ratings for the list of [properties] since they are expired.
     */
    private suspend fun getRatings(properties: List<PreLoadPropertyModel>) {
        val propertyCodes = properties.map { it.propertyCode }
        val response = try {
            bvClient.prepareCall(
                    BulkRatingsRequest.Builder(
                            propertyCodes,
                            BulkRatingOptions.StatsType.Reviews
                    ).build()
            ).loadDisplaySync()
        } catch (e: ConversationsException) {
            null
        }

        val currentUpdateTime = System.currentTimeMillis()

        response?.results?.forEach { stats ->
            val propertyToUpdate = properties.firstOrNull {
                stats.productStatistics.productId == it.propertyCode
            }

            propertyToUpdate?.averageRating =
                    stats.productStatistics.reviewStatistics.averageOverallRating
            propertyToUpdate?.reviewCount =
                    stats.productStatistics.reviewStatistics.totalReviewCount
            propertyToUpdate?.averageRatingTime = currentUpdateTime
        }

        //as long as we updated something, lets push an update to the DAO.
        if (response?.results?.isNotEmpty() == true) {
            //Update the database so they are there in the future.
            preLoadPropertyInfoDao.insert(properties)
        }
    }

    private fun PreLoadPropertyModel.isRatingExpired(): Boolean =
            averageRating == null ||
                    averageRatingTime + (CACHE_EXP_ONE_WEEK * 1000) < System.currentTimeMillis()

    /*
     *********************************************************************************
    Functions from this section and below are present purely to support LAR for eAPI.
    Once eAPI has fully been migrated to GQL after the performance issues are fixed,
    everything below this section can be deleted.
     **********************************************************************************
     */

    /**
     * LEGAL REQUIREMENT:
     * Mandatory Fees must be displayed for:
     * (1) English locale (any)
     * (2) include Taxes & Fees toggle is OFF (otherwise it's already included in the grand total)
     * (3) Mandatory Fees FF is ON
     * OR
     * (1) US-English locale
     * (2) include Taxes & Fees toggle is OFF (otherwise it's already included in the grand total)
     * (3) Mandatory Fees US Only FF is ON
     * https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/329550573/Mandatory+Fees+Overview
     */
    private suspend fun eAPIFindLowestRatesByGeoLocation(
            searchModel: SearchModel
    ): Either<List<LARItem>, ApiError> {
        val isForceFailureEnabled = featureFlagRepository.isFlagEnabled(
                FeatureFlagEntry.FORCE_SEARCH_RESULTS_FAILURE_FEATURE
        )
        val includeUnavailableProperties = searchModel.filters?.showAvailableOnly == false
        val larRequestParams = LowestAvailableRatesBodyParams.Builder().apply {
            setLatitude(searchModel.area.location?.latitude.toString())
            setLongitude(searchModel.area.location?.longitude.toString())
            setDistance(
                    searchModel.area.location?.distance.getOrDefault(
                            SearchLocationBuilder.SMART_DESTINATION_ACTUAL_RADIUS
                    ).toString()
            )
            setStartDate(
                    dateResolver.dateToString(Date(searchModel.startDate.getOrDefault())).orEmpty()
            )
            setEndDate(
                    dateResolver.dateToString(Date(searchModel.endDate.getOrDefault())).orEmpty()
            )
            setQuantity(searchModel.numberOfRooms.toString())
            setNumberInParty(searchModel.numberOfGuests.toString())
            setIncludeTaxAndFees(true)
            if (mandatoryFeesUtils.isMandatoryFeesEnabled()) {
                setIncludeMandatoryFees(true)
            }
            setIncludeUnavailableProperties(includeUnavailableProperties)
            setRateTypes(buildRequestRateTypes(searchModel.rateNameCodes, searchModel.area.offer))
        }.build()
        val sortOrder: String = searchModel.filters?.sortOrder?.apiValue
                ?: FilterSortOrder.DISTANCE.apiValue
        val larRequest = createLowestAvailableRatesRequest(larRequestParams, sortOrder)
        val larResponse = fetchRequest<LowestAvailableRatesResponse>(larRequest)

        return if (!isForceFailureEnabled && larResponse.isHttpStatusCodeSuccess) {
            updateBookingRepoWithFusionSearchId(larResponse.fusionSearchId)
            Either.Success(
                    eAPIBuildLowestItems(
                            larResponse = larResponse.lowestAvailableRates,
                            includeUnavailableProperties = includeUnavailableProperties,
                            roomQuantity = searchModel.numberOfRooms,
                            childAges = searchModel.childAges
                    )
            )
        } else {
            val isSearchFallbackEnabled = featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.SEARCH_RESULTS_FALLBACK_FEATURE
            )
            val apiError =
                    larResponse.asApiError("Failed to fetch LAR information by geolocation (eAPI)")
            if (isSearchFallbackEnabled) {
                updateBookingRepoWithLarFailure()
                Either.Success(
                        createFallbackListByLARQuery(searchModel = searchModel, apiError = apiError)
                )
            } else {
                Either.Failure(apiError)
            }
        }
    }

    /**
     * Used for fallbacks which leverage the preload database to show properties when LAR calls fail
     *
     */
    private suspend fun updateBookingRepoWithLarFailure() {
        bookingRepository.updateSearch {
            copy(didLarFail = true)
        }
    }

    /**
     * Update booking repo with fusion search id
     *
     * @param fusionId to update with
     */
    private suspend fun updateBookingRepoWithFusionSearchId(fusionId: String?) {
        bookingRepository.updateSearch {
            copy(fusionSearchId = fusionId)
        }
    }

    /**
     * Create lowest available rates request using an offset of [SearchGQLService.LAR_OFFSET] and a
     * limit of [SearchGQLService.MAX_LAR_QUERY]
     *
     * @param larRequestParams
     * @param sortOrder
     * @return
     */
    private fun createLowestAvailableRatesRequest(
            larRequestParams: LowestAvailableRatesBodyParams,
            sortOrder: String
    ): LowestAvailableRatesRequest {
        return LowestAvailableRatesRequest.Builder(null)
                .addBodyParams(larRequestParams)
                .setSort(sortOrder)
                .setOffset(SearchGQLService.LAR_OFFSET)
                .setLimit(SearchGQLService.MAX_LAR_QUERY)
                .build()
    }

    private suspend fun eAPIBuildLowestItems(
            larResponse: List<LowestAvailableRates>?,
            includeUnavailableProperties: Boolean,
            roomQuantity: Int,
            childAges: List<Int>
    ): List<LARItem> {
        val larList = mutableListOf<LARItem>()
        val expiredRatings = mutableListOf<PreLoadPropertyModel>()
        val missingItems = mutableListOf<String>()
        val isMandatoryFeesEnabled = mandatoryFeesUtils.isMandatoryFeesEnabled()
        val config = configRepository.config().first()
        val ignoreDBProperties = config.ignorePreloadDBPropertiesLAR
        allInclusivePropertyList = config.allInclusiveProperties

        larResponse?.let { resultList ->

            // result property Ids
            val propIds = resultList.mapNotNull { it.marshaCode }

            // load first from updated property DB
            val propertyModels = propertyInfoDao.getPropertyInfoList(propIds)

            // get fallback preload data
            val preloadModels = dbRunOrNull {
                preLoadPropertyInfoDao.getPreLoadPropertyInfo(
                        propIds
                )
            }.orEmpty()

            //pull in adult only properties
            val adultOnlyProperties = configRepository.config().firstOrNull()?.adultOnlyProperties

            resultList.forEach { resultItem ->
                resultItem.let {
                    if (resultItem.rates.isNullOrEmpty() && !includeUnavailableProperties) {
                        return@forEach
                    }

                    val propId = resultItem.marshaCode

                    if (childAges.isNotEmpty() &&
                        adultOnlyProperties?.contains(s = propId, ignoreCase = true) == true
                    ) {
                        return@forEach
                    }

                    val item = buildSingleEAPILarItem(
                            resultItem = resultItem,
                            propertyInfo = propertyModels.firstOrNull {
                                it.propertyCode.equals(
                                        propId,
                                        ignoreCase = true
                                )
                            },
                            preloadModel = preloadModels.firstOrNull {
                                it.propertyCode.equals(
                                        propId,
                                        ignoreCase = true
                                )
                            },
                            expiredRatings = expiredRatings,
                            roomQuantity = roomQuantity,
                            isMandatoryFeesEnabled = isMandatoryFeesEnabled,
                            ignoreDBProperties = ignoreDBProperties
                    )

                    when (item) {
                        is Either.Success -> larList.add(item.value)
                        is Either.Failure -> missingItems.add(item.reason)
                    }
                }
            }
        }

        getPropertyInfo(missingItems).let { propList ->
            val missingLarItems = propList.mapNotNull { propertyInfo ->
                larResponse?.firstOrNull {
                    it.marshaCode.equals(propertyInfo.propertyCode, ignoreCase = true)
                }?.let { resultItem ->

                    val item = buildSingleEAPILarItem(
                            resultItem = resultItem,
                            propertyInfo = propertyInfo,
                            preloadModel = null, //null here because we wouldn't be here if it wasn't already missing
                            expiredRatings = expiredRatings,
                            roomQuantity = roomQuantity,
                            isMandatoryFeesEnabled = isMandatoryFeesEnabled,
                            ignoreDBProperties = ignoreDBProperties
                    )
                    (item as? Either.Success)?.value
                }
            }
            larList.addAll(missingLarItems)

        }

        //Check if we need to reach out for some ratings
        if (expiredRatings.isNotEmpty()) {
            updateExpiredRatings(expiredRatings, larList)
        }

        return larList
    }

    private fun buildSingleEAPILarItem(
            resultItem: LowestAvailableRates,
            propertyInfo: PropertyInfoModel?,
            preloadModel: PreLoadPropertyModel?,
            expiredRatings: MutableList<PreLoadPropertyModel>,
            roomQuantity: Int,
            isMandatoryFeesEnabled: Boolean,
            ignoreDBProperties: List<String>
    ): Either<LARItem, String> {
        val propertyId: String? = resultItem.marshaCode
        return propertyId?.let {
            val larProperty: LARPropertyModel? = mapPropertyInfoFromCache(
                    propertyId = propertyId,
                    propertyInfo = propertyInfo,
                    preloadModel = preloadModel,
                    ignoreDBProperties = ignoreDBProperties,
                    expiredRatings = expiredRatings,
            )
            val larRates: LARRateModel = mapeAPIRatesInfo(
                    resultItem = resultItem,
                    roomQuantity = roomQuantity,
                    isMandatoryFeesEnabled = isMandatoryFeesEnabled
            )

            mapPropInfoToLARItem(
                    propertyId = resultItem.marshaCode,
                    larProperty = larProperty,
                    larRates = larRates,
                    distance = resultItem.distance,
            )
        } ?: run {
            // this should never happen - log error to Embrace
            CrashReporter.logFailureBreadCrumb(
                    currentClass = LARBuilder::class.java,
                    methodName = "buildSingleEAPILarItem",
                    errorMessage = "Missing property ID when building LAR Items"
            )
            Either.Failure("")
        }
    }

    private fun List<RatePrice>?.getLowestRate(): RatePrice? = this?.filterNot {
        RateTypeCode.isInAllRedemptionRates(it.code)
    }?.minByOrNull { ratePrice -> ratePrice.originValue }

    /**
     * function that finds the mandatory rate from the first rate in the list
     *
     * LEGAL REQUIREMENT:
     * Mandatory Fees must be displayed on SearchResults + RLM for cash rates when
     * https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/329550573/Mandatory+Fees+Overview
     */
    private fun LowestAvailableRates.getMandatoryRate(isMandatoryFeesEnabled: Boolean): RatePrice? {
        if (isMandatoryFeesEnabled) {
            val rate = this.rates?.firstOrNull()
            return rate?.rateAmounts?.firstOrNull()?.mandatoryFees?.toRatePrice(
                    rateCode = rate.rateCategory?.type?.code,
                    rateDescription = rate.rateCategory?.value
                            ?: rate.rateCategory?.type?.description
            )
        }

        return null
    }

    private fun Amount?.toRatePrice(
            rateCode: String?,
            rateDescription: String?
    ): RatePrice? = this?.let {
        RatePrice(
                originCurrency = this.originCurrency.orEmpty(),
                localCurrency = this.localeCurrency.orEmpty(),
                originValue = Convert.formatToDecimalPlaces(
                        it.originValue,
                        it.originValueDecimalPoint
                ),
                localValue = Convert.formatToDecimalPlaces(
                        it.localeValue,
                        it.localeValueDecimalPoint
                ),
                code = rateCode,
                description = rateDescription
        )
    }

    /**
     * Is rates unavailable iterates through the rates to try to find one rate that
     * has a status that is [CODE_RATE_STATUS_AVAILABLE]. If one is found, returns false
     * otherwise will return true.
     *
     * @return
     */
    private fun List<Rates>.isEAPIRateUnavailable(): Boolean = !this.any { rate ->
        rate.status.code == CODE_RATE_STATUS_AVAILABLE
    }

    /**
     * Checks if we have any rateAmounts available or not
     */
    private fun List<Rates>.hasNoRates(): Boolean = !any { !it.rateAmounts.isNullOrEmpty() }

    private fun List<Rates>.isSpecialEAPIRate(): Boolean = this.any { rate ->
        rate.rateCategory?.type?.code == CODE_RATE_CATEGORY_SPECIAL
    }

    /**
     * If the max occupancy has been exceeded for any of the rooms,
     * Then returns the max occupancy message from eAPI response.
     * This assumes that if it's exceeded for one room it's exceeded for all rooms in the list.
     */
    private fun List<Rates>.maxOccupancyExceededMessage(): String? = firstOrNull()?.let {
        if (it.status?.code == CODE_RATE_STATUS_EXCEEDED) {
            it.status.description
        } else {
            null
        }
    }

    private fun LowestAvailableRates?.toRatePriceList(
            includeTaxesAndFees: Boolean,
            isMandatoryFeesEnabled: Boolean
    ): List<RatePrice>? = this?.rates?.mapNotNull { rate ->
        rate?.lowestAverageNightlyRateAmount?.toLarRateProductAmount(
                rateCode = rate.rateCategory?.value
                        ?: rate.rateCategory?.type?.code,
                rateDescription = rate.rateCategory?.type?.description,
                includeTaxesAndFees = includeTaxesAndFees,
                isMandatoryFeesEnabled = isMandatoryFeesEnabled
        )
    }

    /**
     * LEGAL REQUIREMENT:
     * Mandatory Fees must be displayed on SearchResults + RLM for cash rates when
     * (1) English locale
     * (2) include Taxes & Fees toggle is OFF (otherwise it's already included in the grand total)
     * (3) Mandatory Fees FF is ON
     * https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/329550573/Mandatory+Fees+Overview
     */
    private fun RateAmount.toLarRateProductAmount(
            rateCode: String?,
            rateDescription: String?,
            includeTaxesAndFees: Boolean,
            isMandatoryFeesEnabled: Boolean
    ): RatePrice? = (
            when {
                includeTaxesAndFees -> totalAmount
                isMandatoryFeesEnabled -> amountPlusMandatoryFees
                else -> amount
            }
            )?.let {
                RatePrice(
                        originCurrency = it.originCurrency.orEmpty(),
                        localCurrency = it.localeCurrency.orEmpty(),
                        originValue = Convert.formatToDecimalPlaces(
                                it.originValue,
                                it.originValueDecimalPoint
                        ),
                        localValue = Convert.formatToDecimalPlaces(
                                it.localeValue,
                                it.localeValueDecimalPoint
                        ),
                        code = rateCode,
                        description = rateDescription
                )
            }

    /**
     * LEGAL REQUIREMENT:
     * Mandatory Fees must be displayed on SearchResults + RLM for cash rates when
     * https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/329550573/Mandatory+Fees+Overview
     */
    private fun LowestAvailableRateAmount.MandatoryFees.toRatePrice(
            code: String?,
            description: String?
    ): RatePrice {
        val origin = this.monetaryAmountValues.origin
        val local = this.monetaryAmountValues.locale
        return RatePrice(
                code = code,
                description = description,
                originValue = Convert.formatToDecimalPlaces(
                        origin?.value?.toDouble(),
                        origin?.valueDecimalPoint
                ),
                originCurrency = origin?.currency.orEmpty(),
                localValue = Convert.formatToDecimalPlaces(
                        local?.value?.toDouble(),
                        local?.valueDecimalPoint
                ),
                localCurrency = local?.currency.orEmpty()
        )
    }
}
