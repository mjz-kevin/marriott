package com.marriott.mrt.v10.core.repositories.lowest_available_rate

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidDttMonetaryAmount
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.SearchLowestAvailableRate
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.SearchLowestAvailableRateConnection
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.SearchLowestAvailableRatesRateAmountCash
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.SearchLowestAvailableRatesByGeolocationInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.SearchLowestAvailableRatesByLocationInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.SearchLowestAvailableRatesByPropertyIdsInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.SearchLowestAvailableRatesFacetInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.SearchLowestAvailableRatesFacetTermInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.SearchLowestAvailableRatesFacetType
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.SearchLowestAvailableRatesOptionsInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.SearchLowestAvailableRatesRateRequestOption
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.SearchLowestAvailableRatesRateRequestType
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.SearchLowestAvailableRatesSooOptionsCustomerRewardsLevel
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.SearchLowestAvailableRatesSooOptionsDestinationType
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.SearchLowestAvailableRatesSooOptionsDeviceType
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.SearchLowestAvailableRatesSooOptionsInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.SearchLowestAvailableRatesSooOptionsSooModelType
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.SearchLowestAvailableRatesSooOptionsWeekType
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.SearchLowestAvailableRatesSort
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.SearchLowestAvailableRatesSortField
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.SearchLowestAvailableRatesSortOrder
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.contains
import com.marriott.mrt.core.extensions.containsEither
import com.marriott.mrt.core.extensions.emptyToNull
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.extensions.getOrTrue
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.util.Convert
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.models.persistence.property.PreLoadPropertyInfoDao
import com.marriott.mrt.v10.core.models.persistence.property.PropertyInfoDao
import com.marriott.mrt.v10.core.models.persistence.property.dbRunOrNull
import com.marriott.mrt.v10.core.networking.HttpResponseStatus
import com.marriott.mrt.v10.core.networking.graphql_services.services.SearchGQLService
import com.marriott.mrt.v10.core.networking.ratings_and_reviews.BazaarVoiceService
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.lowest_available_rate.HotelRatingModel
import com.marriott.mrt.v10.core.persistence.models.lowest_available_rate.LARItem
import com.marriott.mrt.v10.core.persistence.models.lowest_available_rate.LARPropertyModel
import com.marriott.mrt.v10.core.persistence.models.lowest_available_rate.LARRateModel
import com.marriott.mrt.v10.core.persistence.models.lowest_available_rate.applyAllInclusiveAmenitiesFlag
import com.marriott.mrt.v10.core.persistence.models.lowest_available_rate.toLARPropertyModel
import com.marriott.mrt.v10.core.persistence.models.offer.OfferModel
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.core.persistence.models.search.SearchModel
import com.marriott.mrt.v10.core.persistence.models.user.getMemberLevelDescription
import com.marriott.mrt.v10.core.repositories.CACHE_EXP_ONE_WEEK
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.exchange_rate.ExchangeRateRepository
import com.marriott.mrt.v10.core.repositories.exchange_rate.convertPrice
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.lowest_available_rate.DTTLARBuilder.Companion.MAXIMUM_FALLBACK_DISTANCE_IN_METERS
import com.marriott.mrt.v10.core.repositories.mandatory_fees.MandatoryFeesRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperties
import com.marriott.mrt.v10.core.repositories.search.SearchLocationBuilder
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.DateUtils
import com.marriott.mrt.v10.core.util.DateUtils.toCalendar
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.booking.common.MGPSearchUtils
import com.marriott.mrt.v10.features.booking.common.RateTypeCode
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.ALL_REDEMPTION_RATES
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_POINTS
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_POINTS_SAVERS
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_SPECIAL
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_SPECIAL_DTT
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_STANDARD
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_STANDARD_DTT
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
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.SortDirection as SortDirectionDTT

class DTTLARBuilder @Inject constructor(
    private val authManager: AuthManager,
    private val preLoadPropertyInfoDao: PreLoadPropertyInfoDao,
    private val propertyInfoDao: PropertyInfoDao,
    private val searchGQLService: SearchGQLService,
    private val bvService: BazaarVoiceService,
    private val propertyRepository: PropertyRepository,
    private val featureFlagRepository: FeatureFlagRepository,
    private val mandatoryFeesRepository: MandatoryFeesRepository,
    private val dateResolver: MRTDateResolver,
    private val configRepository: ConfigRepository,
    private val exchangeRateRepository: ExchangeRateRepository,
    private val bookingRepository: BookingRepository,
    private val contentResolver: MRTContentResolver,
    private val userRepository: UserRepository
) {
    private val TAG by lazy { DTTLARBuilder::class.simpleName }
    private var isMandatoryFeesEnabled =
        FeatureFlagEntry.MANDATORY_FEES_US_ONLY.defaultValueAsBoolean
    private var allInclusivePropertyList = emptyList<String>()

    companion object {
        private const val BY_LOCATION_FAILURE_MESSAGE =
            "Failed to fetch LAR information by location"
        private const val BY_PROPERTY_IDS_FAILURE_MESSAGE =
            "Failed to fetch LAR information for property ids"
        private const val CODE_RATE_STATUS_AVAILABLE = "AvailableForSale"
        private const val CODE_RATE_STATUS_EXCEEDED = "ClosedDueToMaxOcc"
        private const val GEOLOCATION_FAILURE_MESSAGE =
            "Failed to fetch LAR information by geolocation (gql)"
        private const val GEOLOCATION_SEARCH_TYPE = "byGeolocation"
        private const val KM_TO_METERS_CONVERSION = 1000.0
        private const val LOCATION_SEARCH_TYPE = "byLocation"
        private const val MAXIMUM_FALLBACK_DISTANCE_IN_METERS = 80467.2
        private const val PROPERTY_IDS_SEARCH_TYPE = "byPropertyIds"
        private const val RADIUS_OF_EARTH_POLES_IN_KM = 6356.752
        private const val SECONDS_MULTIPLIER = 1000
        private const val SERP_RATE_FAILURE_MESSAGE = "SERP Rate Failure"
        private const val SERP_RATE_FAILURE_1000 = "WARN-RATES-1000"
        private const val SERP_RATE_FAILURE_1001 = "WARN-RATES-1001"
        private const val SERP_RATE_FAILURE_1002 = "WARN-RATES-1002"
        private const val UNKNOWN_SEARCH_TYPE = "Unknown Search Type"
        const val GQL_SORT_ORDER_RECOMMENDED = "RECOMMENDED"
    }

    object MapWeekTypeToEnum {
        val displayToEnumMap = mapOf(
            "Weekdays Only" to SearchLowestAvailableRatesSooOptionsWeekType.WEEKDAYS_ONLY,
            "Weekend Only" to SearchLowestAvailableRatesSooOptionsWeekType.WEEKEND_ONLY,
            "Weekday and Weekend Stay" to SearchLowestAvailableRatesSooOptionsWeekType.WEEKDAY_AND_WEEKEND_STAY
        )
    }

    /**
     * Finds the lowest available rates by geolocation using the Digital Technology Transformation
     * (DTT) endpoint
     *
     * @param searchModel the model to use for the search request
     * @return the list of rates or an error
     */
    @SuppressWarnings("detekt:LongMethod")
    suspend fun findLowestRatesByGeolocation(
        searchModel: SearchModel
    ): Either<List<LARItem>, ApiError> {
        val includeUnavailableProperties = searchModel.filters?.showAvailableOnly == false
        val searchOptions =
            lowestAvailableRateSearchOptionsInput(searchModel, includeUnavailableProperties)
        val sooOptions = lowestAvailableRateSearchOrderOptimizationInput(searchModel)
        val searchCriteria = SearchLowestAvailableRatesByGeolocationInput(
            latitude = searchModel.area.location?.latitude.getOrDefault(),
            longitude = searchModel.area.location?.longitude.getOrDefault(),
            distance = searchModel.area.location?.distance.getOrDefault(
                SearchLocationBuilder.SMART_DESTINATION_ACTUAL_RADIUS
            )
                .toOptional(),
            options = searchOptions,
            sooOptions = sooOptions.toOptional()
        )
        val isForceFailureEnabled = featureFlagRepository.isFlagEnabled(
            FeatureFlagEntry.FORCE_SEARCH_RESULTS_FAILURE_FEATURE
        )
        val sortArguments = lowestAvailableRatesSearchSort(searchModel)
        val searchResponse =
            searchGQLService.searchLowestAvailableRatesByGeolocationDTT(
                searchCriteria,
                sortArguments
            )

        return if (!isForceFailureEnabled && searchResponse is Either.Success) {
            val status =
                searchResponse.value.response?.search?.lowestAvailableRates
                    ?.searchByGeolocation?.status?.firstOrNull()?.androidDttResponseStatus
            if (status?.httpStatus == HttpResponseStatus.SUCCESS_OK) {
                // SERP Failures indicate there are no rates despite the 200 code, so execute fallbacks
                if (status.warnings?.any { isWarningSerpRateFailure(it.code) }.getOrFalse()) {
                    val propertyIdsReturned =
                        searchResponse.value.response?.search?.lowestAvailableRates
                            ?.searchByGeolocation?.searchLowestAvailableRateConnection?.edges?.mapNotNull {
                                it?.node?.property?.id
                            }
                    handleLowestAvailableRateFailure(
                        searchModel = searchModel,
                        propertyIds = propertyIdsReturned,
                        fallbackFailureMessage = GEOLOCATION_FAILURE_MESSAGE,
                        failureReason = SERP_RATE_FAILURE_MESSAGE
                    )
                } else {
                    Either.Success(
                        buildLowestItems(
                            searchResponse = searchResponse.value.response?.search?.lowestAvailableRates?.searchByGeolocation?.searchLowestAvailableRateConnection,
                            includeUnavailableProperties = includeUnavailableProperties,
                            roomQuantity = searchModel.numberOfRooms,
                            childAges = searchModel.childAges
                        )
                    )
                }

            } else {
                handleLowestAvailableRateFailure(
                    searchModel = searchModel,
                    fallbackFailureMessage = GEOLOCATION_FAILURE_MESSAGE,
                    failureReason = "Either.Success without HttpResponseStatus.SUCCESS_OK"
                )
            }
        } else {
            handleLowestAvailableRateFailure(
                searchModel = searchModel,
                fallbackFailureMessage = GEOLOCATION_FAILURE_MESSAGE,
                failureReason = ((searchResponse as? Either.Failure)?.reason ?: "").toString()
            )
        }
    }

    /**
     * Finds the lowest available rates by location using the Digital Technology Transformation
     * (DTT) endpoint
     *
     * @param searchModel the model to use for the search request
     * @return the list of rates or an error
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

        val searchCriteria = SearchLowestAvailableRatesByLocationInput(
            facets = SearchLowestAvailableRatesFacetInput(
                terms = terms.toOptional()
            ),
            options = searchOptions
        )

        val sortArguments = lowestAvailableRatesSearchSort(searchModel)
        val searchResponse =
            searchGQLService.searchLowestAvailableRatesByLocationDTT(
                searchCriteria,
                sortArguments
            )
        if (!isForceFailureEnabled && searchResponse is Either.Success &&
            searchResponse.value.response?.search?.lowestAvailableRates?.searchByLocation?.status
                ?.firstOrNull()?.androidDttResponseStatus?.httpStatus == HttpResponseStatus.SUCCESS_OK
        ) {
            // SERP Failures indicate there are no rates despite the 200 code, so execute fallbacks
            if (searchResponse.value.response?.search?.lowestAvailableRates?.searchByLocation?.status
                    ?.firstOrNull()?.androidDttResponseStatus?.warnings?.any {
                        isWarningSerpRateFailure(it.code)
                    }.getOrFalse()
            ) {
                val propertyIdsReturned =
                    searchResponse.value.response?.search?.lowestAvailableRates
                        ?.searchByLocation?.searchLowestAvailableRateConnection?.edges?.mapNotNull {
                            it?.node?.property?.id
                        }
                handleLowestAvailableRateFailure(
                    searchModel = searchModel,
                    propertyIds = propertyIdsReturned,
                    fallbackFailureMessage = BY_LOCATION_FAILURE_MESSAGE,
                    failureReason = SERP_RATE_FAILURE_MESSAGE
                )
            } else {
                Either.Success(
                    buildLowestItems(
                        searchResponse = searchResponse.value.response?.search?.lowestAvailableRates
                            ?.searchByLocation?.searchLowestAvailableRateConnection,
                        includeUnavailableProperties = includeUnavailableProperties,
                        roomQuantity = searchModel.numberOfRooms,
                        childAges = searchModel.childAges
                    )
                )
            }
        } else {
            handleLowestAvailableRateFailure(
                searchModel = searchModel,
                fallbackFailureMessage = BY_LOCATION_FAILURE_MESSAGE,
                failureReason = ((searchResponse as? Either.Failure)?.reason ?: "").toString()
            )
        }
    }

    /**
     * Finds the lowest available rates by a list of property ids using the
     * Digital Technology Transformation (DTT) endpoint
     *
     * @param searchModel the model to use for the search request
     * @return the list of rates or an error
     */
    suspend fun findLowestRatesByPropertyIds(
        searchModel: SearchModel,
        dateRange: Pair<Calendar, Calendar?>? = null,
        propertyIds: List<String>? = null
    ): Either<List<LARItem>, ApiError> = withContext(Dispatchers.IO) {
        val includeUnavailableProperties = searchModel.filters?.showAvailableOnly == false
        val isForceFailureEnabled = featureFlagRepository.isFlagEnabled(
            FeatureFlagEntry.FORCE_SEARCH_RESULTS_FAILURE_FEATURE
        )

        val searchCriteria = SearchLowestAvailableRatesByPropertyIdsInput(
            ids = propertyIds ?: listOf(searchModel.area.property?.propertyCode.orEmpty()),
            options = lowestAvailableRateSearchOptionsInput(
                searchModel,
                includeUnavailableProperties,
                dateRange
            )
        )

        val searchResponse =
            searchGQLService.searchLowestAvailableRatesByPropertyIdsDTT(
                searchCriteria,
                lowestAvailableRatesSearchSort(searchModel)
            )
        if (!isForceFailureEnabled && searchResponse is Either.Success &&
            searchResponse.value.response?.search?.lowestAvailableRates?.searchByPropertyIds?.status
                ?.firstOrNull()?.androidDttResponseStatus?.httpStatus == HttpResponseStatus.SUCCESS_OK
        ) {
            // SERP Failures indicate there are no rates despite the 200 code, so execute fallbacks
            if (searchResponse.value.response?.search?.lowestAvailableRates?.searchByPropertyIds?.status
                    ?.firstOrNull()?.androidDttResponseStatus?.warnings?.any {
                        isWarningSerpRateFailure(it.code)
                    }.getOrFalse()
            ) {
                handleLowestAvailableRateFailure(
                    searchModel = searchModel,
                    fallbackFailureMessage = "$BY_PROPERTY_IDS_FAILURE_MESSAGE $propertyIds",
                    propertyIds = propertyIds,
                    failureReason = SERP_RATE_FAILURE_MESSAGE
                )
            } else {
                Either.Success(
                    buildLowestItems(
                        searchResponse = searchResponse.value.response?.search?.lowestAvailableRates?.searchByPropertyIds?.searchLowestAvailableRateConnection,
                        includeUnavailableProperties = includeUnavailableProperties,
                        roomQuantity = searchModel.numberOfRooms,
                        childAges = searchModel.childAges
                    )
                )
            }
        } else {
            handleLowestAvailableRateFailure(
                searchModel = searchModel,
                propertyIds = propertyIds,
                fallbackFailureMessage = "$BY_PROPERTY_IDS_FAILURE_MESSAGE $propertyIds",
                failureReason = ((searchResponse as? Either.Failure)?.reason ?: "").toString()
            )
        }
    }

    private fun lowestAvailableRatesSearchSort(
        searchModel: SearchModel
    ): SearchLowestAvailableRatesSort {
        val userSortOrder = searchModel.filters?.sortOrder

        val sortOrder = userSortOrder?.gqlValue?.let {
            SearchLowestAvailableRatesSortField.safeValueOf(it)
        } ?: SearchLowestAvailableRatesSortField.DISTANCE

        val sortDirection = userSortOrder?.gqlSortDirectionDTT ?: SortDirectionDTT.ASC

        val sortItem = SearchLowestAvailableRatesSortOrder(
            direction = sortDirection.toOptional(),
            field = sortOrder.toOptional()
        )

        return SearchLowestAvailableRatesSort(
            fields = listOf(sortItem).toOptional()
        )
    }

    private suspend fun lowestAvailableRateSearchOptionsInput(
        searchModel: SearchModel,
        includeUnavailableProperties: Boolean,
        dateRange: Pair<Calendar, Calendar?>? = null
    ): SearchLowestAvailableRatesOptionsInput {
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

        // Set isMandatoryFeesEnabled during the request so we don't need to pass it down to each function that needs it
        isMandatoryFeesEnabled = mandatoryFeesRepository.isMandatoryFeesEnabled()

        return SearchLowestAvailableRatesOptionsInput(
            startDate = dateResolver.dateToString(startDate).orEmpty(),
            endDate = endDateString.toOptional(),
            quantity = searchModel.numberOfRooms.toOptional(),
            numberInParty = searchModel.numberOfGuests.toOptional(),
            // always include taxes and fees to allow for client side filtering
            includeTaxesAndFees = true.toOptional(),
            includeMandatoryFees = isMandatoryFeesEnabled.toOptional(),
            includeUnavailableProperties = includeUnavailableProperties.toOptional(),
            customerId = authManager.customerId.toOptional(),
            rateRequestTypes = buildRequestRates(
                searchModel.rateNameCodes,
                searchModel.area.offer
            ).toOptional()
        )
    }

    /**
     * Gets the input fields required for search order optimization model configuration.
     *
     * @param searchModel - users current search model
     */
    private suspend fun lowestAvailableRateSearchOrderOptimizationInput(
        searchModel: SearchModel
    ): SearchLowestAvailableRatesSooOptionsInput {
        val startDate: Calendar = searchModel.startDate.getOrDefault().toCalendar()
        val endDate: Calendar = searchModel.endDate.getOrDefault().toCalendar()
        val locationModel = searchModel.area.location

        val recommendedSortGroup = MGPSearchUtils.getRecommendedSortGroup(featureFlagRepository)

        val recommendedSortType = recommendedSortGroup.name.let { name ->
            val enumValue = SearchLowestAvailableRatesSooOptionsSooModelType.safeValueOf(name)
            if (enumValue == SearchLowestAvailableRatesSooOptionsSooModelType.UNKNOWN__) {
                SearchLowestAvailableRatesSooOptionsSooModelType.CONTROL // Default fallback
            } else {
                enumValue
            }
        }

        val rewardsLevel =
            userRepository.rewards.observeUser().filterTerminalValues().first().value()
                ?.getMemberLevelDescription()

        //all values here provide fallback values when value is null or UNKNOWN to ensure the query is not broken
        val userMemberLevel = rewardsLevel?.uppercase()?.let { level ->
            val enumValue =
                SearchLowestAvailableRatesSooOptionsCustomerRewardsLevel.safeValueOf(level)
            if (enumValue == SearchLowestAvailableRatesSooOptionsCustomerRewardsLevel.UNKNOWN__) {
                SearchLowestAvailableRatesSooOptionsCustomerRewardsLevel.ANONYMOUS
            } else {
                enumValue
            }
        } ?: SearchLowestAvailableRatesSooOptionsCustomerRewardsLevel.ANONYMOUS

        val destinationType = locationModel?.destinationType?.let { type ->
            // Replace spaces with underscores and convert to uppercase to match enum values
            val convertedValue = type.replace(' ', '_').uppercase()
            val enumValue =
                SearchLowestAvailableRatesSooOptionsDestinationType.safeValueOf(convertedValue)
            if (enumValue == SearchLowestAvailableRatesSooOptionsDestinationType.UNKNOWN__) {
                SearchLowestAvailableRatesSooOptionsDestinationType.OTHERS
            } else {
                enumValue
            }
        } ?: SearchLowestAvailableRatesSooOptionsDestinationType.OTHERS

        val weekdayOrWeekendStay = DateUtils.getWeekdayOrWeekendStayText(startDate, endDate)
        val weekType = MapWeekTypeToEnum.displayToEnumMap[weekdayOrWeekendStay]
            ?: SearchLowestAvailableRatesSooOptionsWeekType.WEEKEND_ONLY

        return SearchLowestAvailableRatesSooOptionsInput(
            deviceType = SearchLowestAvailableRatesSooOptionsDeviceType.MOBILE_ANDROID.toOptional(),
            rewardsLevel = userMemberLevel.toOptional(),
            weekType = weekType.toOptional(),
            searchCity = locationModel?.city.getOrDefault().toOptional(),
            searchState = locationModel?.stateCode.getOrDefault().toOptional(),
            searchCountry = locationModel?.countryCode.getOrDefault().toOptional(),
            searchDestinationType = destinationType,
            sooModel = recommendedSortType
        )
    }

    private fun buildRequestRates(
        rateNameCodes: List<(Pair<String, String>)>,
        offer: OfferModel?
    ): List<SearchLowestAvailableRatesRateRequestOption> =
        mutableListOf<SearchLowestAvailableRatesRateRequestOption>().apply {
            addAll(
                rateNameCodes
                    // Map to SearchLowestAvailableRatesRateRequestOption
                    .map { pair ->
                        val rateType = SearchLowestAvailableRatesRateRequestType.entries
                            .firstOrNull { rateType ->
                                pair.containsEither(rateType.rawValue, true)
                            }
                        when (rateType) {
                            null -> {
                                SearchLowestAvailableRatesRateRequestOption(
                                    SearchLowestAvailableRatesRateRequestType.CLUSTER.toOptional(),
                                    pair.second.toOptional()
                                )
                            }

                            SearchLowestAvailableRatesRateRequestType.STANDARD -> {
                                // DTT expects an empty value string for Standard rates, for more info see:
                                // https://marriottcloud.atlassian.net/wiki/spaces/SAMS/pages/1291944392/Rate+Request+Types
                                SearchLowestAvailableRatesRateRequestOption(
                                    rateType.toOptional(),
                                    "".toOptional()
                                )
                            }

                            else -> {
                                SearchLowestAvailableRatesRateRequestOption(
                                    rateType.toOptional(),
                                    pair.second.toOptional()
                                )
                            }
                        }
                    }
            )

            // If Points is included, but Point Savers is not, add Point Savers
            val codes = rateNameCodes.map { it.second }
            val shouldAddPointSavers = CODE_POINTS in codes && CODE_POINTS_SAVERS !in codes
            if (shouldAddPointSavers) {
                add(
                    SearchLowestAvailableRatesRateRequestOption(
                        SearchLowestAvailableRatesRateRequestType.CLUSTER.toOptional(),
                        CODE_POINTS_SAVERS.toOptional()
                    )
                )
            }
            offer?.let {
                add(
                    SearchLowestAvailableRatesRateRequestOption(
                        SearchLowestAvailableRatesRateRequestType.CLUSTER.toOptional(),
                        offer.clusterCode.toOptional()
                    )
                )
            }
        }

    /**
     * Determines
     * (1) if there are multiple currencies found in the search response.
     * (2) the most frequently occurring currency found in the search response.
     *
     * @param searchResponse The search response
     * @return A SearchCurrencyDetails where the first value is a Boolean indicating if there are
     * multiple currencies, and the second value is the most common currency.
     */
    private fun getCurrencyDetails(
        searchResponse: SearchLowestAvailableRateConnection?
    ): SearchCurrencyDetails {
        val allCurrencies = searchResponse?.edges?.flatMap { edge ->
            edge?.node?.rates?.mapNotNull { rate ->
                rate?.searchLowestAvailableRate?.rateModes?.onSearchLowestAvailableRatesRateModesCash
                    ?.lowestAverageRate?.searchLowestAvailableRatesRateAmountCash?.amount?.androidDttMonetaryAmount?.currency
            }.orEmpty()
        }.orEmpty()
        val frequencyMap = mutableMapOf<String, Int>()
        for (currency in allCurrencies) {
            frequencyMap[currency] = frequencyMap.getOrDefault(currency, 0) + 1
        }
        val isMultiCurrency = frequencyMap.size > 1
        val primaryCurrency = frequencyMap.maxByOrNull { it.value }?.key.orEmpty()
        return SearchCurrencyDetails(isMultiCurrency, primaryCurrency)
    }

    private suspend fun buildLowestItems(
        searchResponse: SearchLowestAvailableRateConnection?,
        includeUnavailableProperties: Boolean,
        roomQuantity: Int,
        childAges: List<Int>
    ): List<LARItem> {
        val larList = mutableListOf<LARItem>()
        val expiredRatings = mutableListOf<PreLoadPropertyModel>()
        val missingItems = mutableListOf<String>()
        val currencyDetails = getCurrencyDetails(searchResponse)
        val config = configRepository.config().first()
        val ignoreDBProperties = config.ignorePreloadDBPropertiesLAR
        allInclusivePropertyList = config.allInclusiveProperties

        searchResponse?.processLarItems(
            includeUnavailableProperties = includeUnavailableProperties,
            childAges = childAges,
            expiredRatings = expiredRatings,
            roomQuantity = roomQuantity,
            ignoreDBProperties = ignoreDBProperties,
            currencyDetails = currencyDetails
        ) { item ->
            when (item) {
                is Either.Success -> larList.add(item.value)
                is Either.Failure -> missingItems.add(item.reason)
                else -> {}
            }
        }
        // Fetch any missing property data
        getPropertyInfo(missingItems).let { list ->
            val missing = list.mapNotNull { propertyInfo ->
                searchResponse?.edges?.firstOrNull {
                    it?.node?.property?.id.equals(propertyInfo.propertyCode, true)
                }?.node?.let { node ->
                    val item = buildSingleLarItem(
                        node = node,
                        propertyInfo = propertyInfo,
                        preloadModel = null, //null here because we wouldn't be here if it wasn't already missing
                        expiredRatings = expiredRatings,
                        roomQuantity = roomQuantity,
                        ignoreDBProperties = ignoreDBProperties,
                        currencyDetails = currencyDetails
                    )
                    (item as? Either.Success)?.value
                }
            }
            larList.addAll(missing)
        }
        // Check if we need to reach out for some ratings
        if (expiredRatings.isNotEmpty()) {
            updateExpiredRatings(expiredRatings, larList)
        }
        return larList
    }

    /**
     * Processes the LAR items in the [SearchLowestAvailableRateConnection].
     * For each node, attempt to build a single LAR item and process the result.
     * If successful, it will be added the final list of LAR items. If unsuccessful,
     * it will be added to a list of missing items which need more information.
     */
    private suspend fun SearchLowestAvailableRateConnection.processLarItems(
        includeUnavailableProperties: Boolean,
        childAges: List<Int>,
        expiredRatings: MutableList<PreLoadPropertyModel>,
        roomQuantity: Int,
        ignoreDBProperties: List<String>,
        currencyDetails: SearchCurrencyDetails,
        processItem: (Either<LARItem, String>) -> Unit
    ) {
        val adultOnlyProperties = configRepository.config().firstOrNull()?.adultOnlyProperties
        val propIds = edges.mapNotNull { it?.node?.property?.id }
        val propertyModels = propertyInfoDao.getPropertyInfoList(propIds)
        val preloadModels = dbRunOrNull {
            preLoadPropertyInfoDao.getPreLoadPropertyInfo(
                propIds
            )
        }.orEmpty()
        edges.forEach { edge ->
            edge?.node?.let { node ->
                //if there is no rate and we are not including unavailable props, we should skip this
                if (node.rates.isNullOrEmpty() && !includeUnavailableProperties) {
                    return@forEach
                }

                val propId = node.property?.id.orEmpty()
                //if searching with kids and property is on the adults only list skip
                if (childAges.isNotEmpty() && adultOnlyProperties?.contains(
                        propId, ignoreCase = true
                    ) == true
                ) {
                    return@forEach
                }

                val item = buildSingleLarItem(
                    node = node,
                    propertyInfo = propertyModels.firstOrNull {
                        it.propertyCode.equals(propId, ignoreCase = true)
                    },
                    preloadModel = preloadModels.firstOrNull {
                        it.propertyCode.equals(propId, ignoreCase = true)
                    },
                    expiredRatings = expiredRatings,
                    roomQuantity = roomQuantity,
                    ignoreDBProperties = ignoreDBProperties,
                    currencyDetails = currencyDetails
                )
                processItem(item)
            }
        }
    }

    /**
     * Builds the [LARItem] from the data available, if possible.
     * If not returns an [Either.Failure] with the property ID.
     *
     * Also updates [expiredRatings] with the list of properties that need
     * to have their hotel ratings updated before displaying on UI
     */
    private suspend fun buildSingleLarItem(
        node: SearchLowestAvailableRateConnection.Node,
        propertyInfo: PropertyInfoModel?,
        preloadModel: PreLoadPropertyModel?,
        expiredRatings: MutableList<PreLoadPropertyModel>,
        roomQuantity: Int,
        ignoreDBProperties: List<String>,
        currencyDetails: SearchCurrencyDetails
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
                currencyDetails = currencyDetails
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
                currentClass = DTTLARBuilder::class.java,
                methodName = "buildSingleLarItem",
                errorMessage = "Missing property ID when building LAR Items"
            )
            Either.Failure("")
        }
    }

    private suspend fun getPropertyInfo(propertyIds: List<String>): List<PropertyInfoModel> {
        if (propertyIds.isEmpty()) {
            return emptyList()
        }
        // add logs to analyze APP-57873
        CrashReporter.leaveBreadcrumbMessageForPropertyList(
            this.javaClass.simpleName,
            "getPropertyInfo>propertyIds",
            propertyIds
        )
        val propertyInfoList = propertyRepository.getPropertyInformation(propertyIds)
            .observeProperties(propertyIds.size)
            .filterTerminalValues()
            .first()
            .value()
            .orEmpty()

        if (propertyIds.size != propertyInfoList.size) {
            val missingIds = mutableListOf<String>()
            propertyIds.forEach { id ->
                if (propertyInfoList.find { property ->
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
        return propertyInfoList

    }

    /**
     * Generates a [LARRateModel] from the DTT LAR response.
     */
    private suspend fun mapRatesInfo(
        node: SearchLowestAvailableRateConnection.Node,
        roomQuantity: Int,
        currencyDetails: SearchCurrencyDetails,
    ): LARRateModel {
        val lowestRates: List<SearchLowestAvailableRate>? =
            node.rates?.mapNotNull { rate -> rate?.searchLowestAvailableRate }
        val points =
            lowestRates?.findLowestPointRate()?.let { foundRate -> foundRate * roomQuantity }
        val rateModes = lowestRates?.mapNotNull { it.rateModes }
        val lowestRate = lowestRates?.findLowestRate(
            fullPrice = false,
            currencyDetails = currencyDetails
        )
        return LARRateModel(
            allAvailableFullPriceRates = lowestRates?.toRatePrices(
                fullPrice = true,
                currencyDetails = currencyDetails
            ),
            mandatoryFee = lowestRates?.findMandatoryRate(
                lowestRateCode = lowestRate?.value
            ),
            lowestRate = lowestRate,
            lowestRateFullPrice = lowestRates?.findLowestRate(
                fullPrice = true,
                currencyDetails = currencyDetails
            ),
            lowestPointsRateCode = lowestRates?.findLowestPointRateCode(points),
            points = points,
            maxOccupancyMessage = lowestRates?.maxOccupancyMessage(),
            isRatesUnavailable = lowestRates?.isRatesUnavailable(),
            isSpecialRate = lowestRates?.isSpecialRate(),
            hasNoRates = rateModes?.isEmpty().getOrTrue()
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
                .applyAllInclusiveAmenitiesFlag(
                    allInclusivePropertyList.contains(propertyId)
                )

            else -> null
        }
    }

    private fun mapPropInfoToLARItem(
        propertyId: String,
        larProperty: LARPropertyModel?,
        larRates: LARRateModel,
        distance: Double?
    ): Either<LARItem, String> = larProperty?.let { property ->
        // Build and add result to the list.
        Either.Success(
            LARItem(
                property = property,
                rates = larRates,
                distance = distance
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
     * Gets the lowest monetary amount based on the specified parameters.
     * This is only used for cash rate types.
     *
     * @param fullPrice Whether to consider the full price.
     * @return The lowest monetary amount.
     */
    private fun SearchLowestAvailableRatesRateAmountCash.getLowestMonetaryAmount(
        fullPrice: Boolean
    ): AndroidDttMonetaryAmount? {
        return when {
            fullPrice -> totalAmount?.androidDttMonetaryAmount
            isMandatoryFeesEnabled -> amountPlusMandatoryFees?.androidDttMonetaryAmount
            else -> amount?.androidDttMonetaryAmount
        }
    }

    /**
     * Finds the lowest cash rate. For each rate
     *
     * @param fullPrice Whether to consider the full price.
     * @return The lowest monetary amount.
     */
    private suspend fun List<SearchLowestAvailableRate>.findLowestRate(
        fullPrice: Boolean,
        currencyDetails: SearchCurrencyDetails
    ): RatePrice? {
        val lowestCashRates = filterNot { RateTypeCode.isInAllRedemptionRates(it.rateCategory?.value) }
        val lowestCashRate = lowestCashRates.minByOrNull { rate ->
            rate.rateModes?.onSearchLowestAvailableRatesRateModesCash?.lowestAverageRate
                ?.searchLowestAvailableRatesRateAmountCash
                ?.getLowestMonetaryAmount(fullPrice)
                ?.amount?.toString()?.toInt() ?: Integer.MAX_VALUE
        }

        val lowestCashAmount = lowestCashRate?.rateModes?.onSearchLowestAvailableRatesRateModesCash
            ?.lowestAverageRate?.searchLowestAvailableRatesRateAmountCash

        return if (lowestCashRate == null || lowestCashAmount == null) {
            null
        } else {
            val rateCode = lowestCashRate.rateCategory?.value
                ?: lowestCashRate.rateCategory?.code.orEmpty()
            lowestCashAmount.toRatePrice(
                code = mapDTTRatesToLAR(rateCode = rateCode),
                description = lowestCashRate.rateCategory?.description,
                fullPrice = fullPrice,
                currencyDetails = currencyDetails,
                value = lowestCashRate.rateCategory?.value
            )
        }
    }

    private fun List<SearchLowestAvailableRate>.findMandatoryRate(
        lowestRateCode: String?
    ): RatePrice? {
        val pointsOnly = all { it.rateCategory?.value in ALL_REDEMPTION_RATES }
        val rate = if (pointsOnly) {
            firstOrNull { it.rateModes != null }
        } else {
            if (lowestRateCode?.equals(CODE_STANDARD_DTT, ignoreCase = true) == true) {
                find { it.rateCategory?.code.equals(lowestRateCode, ignoreCase = true) }
                    ?: find { it.rateCategory?.value.equals(lowestRateCode, ignoreCase = true) }
            } else {
                find { it.rateCategory?.value.equals(lowestRateCode, ignoreCase = true) }
            }
        }

        if (!isMandatoryFeesEnabled || rate == null) return null

        val code = rate.rateCategory?.value.orEmpty()
        val description = rate.rateCategory?.description

        val mandatoryFees = if (pointsOnly) {
            rate.rateModes?.onSearchLowestAvailableRatesRateModesPoints
                ?.lowestAverageRate
                ?.searchLowestAvailableRatesRateAmountCash
                ?.mandatoryFees
        } else {
            rate.rateModes?.onSearchLowestAvailableRatesRateModesCash
                ?.lowestAverageRate
                ?.searchLowestAvailableRatesRateAmountCash
                ?.mandatoryFees
        }

        return mandatoryFees?.toRatePrice(code = code, description = description)
    }

    private fun List<SearchLowestAvailableRate>.findLowestPointRateCode(
        lowestPointRate: Int?
    ): String? {
        val pointsCode = find { lowestAvailableRate ->
            ALL_REDEMPTION_RATES.contains(
                lowestAvailableRate.rateCategory?.value
            ) && lowestAvailableRate.rateModes?.onSearchLowestAvailableRatesRateModesPoints?.pointsPerUnit?.points == lowestPointRate
        }?.rateCategory?.value

        return pointsCode
    }

    private suspend fun List<SearchLowestAvailableRate>.toRatePrices(
        fullPrice: Boolean,
        currencyDetails: SearchCurrencyDetails
    ): List<RatePrice> = mapNotNull { rate ->
        val lowestAmount = rate.rateModes?.onSearchLowestAvailableRatesRateModesCash
            ?.lowestAverageRate?.searchLowestAvailableRatesRateAmountCash
        val rateCode = rate.rateCategory?.value
            ?: rate.rateCategory?.code.orEmpty()
        lowestAmount?.toRatePrice(
            code = mapDTTRatesToLAR(rateCode = rateCode),
            description = rate.rateCategory?.description,
            fullPrice = fullPrice,
            currencyDetails = currencyDetails
        )
    }

    private fun List<SearchLowestAvailableRate>.findLowestPointRate(): Int? =
        filter { rateCatCheck ->
            ALL_REDEMPTION_RATES.contains(rateCatCheck.rateCategory?.value) &&
                rateCatCheck.status?.code == CODE_RATE_STATUS_AVAILABLE
        }
            .mapNotNull { it.rateModes?.onSearchLowestAvailableRatesRateModesPoints?.pointsPerUnit?.points }
            .minOrNull()

    private fun List<SearchLowestAvailableRate>.maxOccupancyMessage(): String? =
        firstOrNull()?.let {
            if (it.status?.code == CODE_RATE_STATUS_EXCEEDED) {
                it.status?.description ?: contentResolver.getString(
                    R.string.MAXIMUM_OCCUPANCY_GENERIC_TEXT
                )
            } else {
                null
            }
        }

    private fun List<SearchLowestAvailableRate>.isRatesUnavailable(): Boolean =
        !this.any { rate ->
            rate.status?.code == CODE_RATE_STATUS_AVAILABLE
        }

    private fun List<SearchLowestAvailableRate>.isSpecialRate(): Boolean = this.any { rate ->
        rate.rateCategory?.code == CODE_SPECIAL_DTT
    }

    private suspend fun SearchLowestAvailableRatesRateAmountCash.toRatePrice(
        code: String? = null,
        description: String? = null,
        fullPrice: Boolean,
        currencyDetails: SearchCurrencyDetails,
        value: String? = null,
    ): RatePrice {
        val rateAmount = getLowestMonetaryAmount(fullPrice)
        val originAmount = rateAmount?.amount?.toString()?.toDouble()
        val originDecimalPoint = rateAmount?.decimalPoint.getOrDefault()
        val originValue = Convert.formatToDecimalPlaces(originAmount, originDecimalPoint)
        val originCurrency = rateAmount?.currency.getOrDefault()
        // If this is a multi-currency search, convert all prices to the most frequent currency
        val localValue = if (currencyDetails.isMultiCurrency) {
            exchangeRateRepository.convertPrice(
                price = originValue,
                fromCurrency = originCurrency,
                toCurrency = currencyDetails.primaryCurrency
            )
        } else {
            originValue
        }
        val localCurrency = if (currencyDetails.isMultiCurrency) {
            currencyDetails.primaryCurrency
        } else {
            originCurrency
        }

        return RatePrice(
            code = code.getOrDefault(),
            description = description,
            originValue = originValue,
            originCurrency = originCurrency,
            localValue = localValue,
            localCurrency = localCurrency,
            value = value.getOrDefault(CODE_STANDARD_DTT)
        )
    }

    /**
     * Refreshes the ratings for the list of [properties] since they are expired.
     */
    private suspend fun getRatings(properties: List<PreLoadPropertyModel>) =
        withContext(Dispatchers.IO) {
            val propertyCodes = properties.map { it.propertyCode }
            when (val response = bvService.fetchBazaarVoiceContent(propertyCodes)) {
                is Either.Success -> {
                    val currentUpdateTime = System.currentTimeMillis()
                    response.value.results.forEach { stats ->
                        val propertyToUpdate = properties.firstOrNull {
                            stats.productStatistics?.productId == it.propertyCode
                        }

                        propertyToUpdate?.averageRating =
                            stats.productStatistics?.reviewStatistics?.averageOverallRating
                        propertyToUpdate?.reviewCount =
                            stats.productStatistics?.reviewStatistics?.totalReviewCount
                        propertyToUpdate?.averageRatingTime = currentUpdateTime
                    }
                    //as long as we updated something, lets push an update to the DAO.
                    if (response.value.results.isNotEmpty()) {
                        //Update the database so they are there in the future.
                        preLoadPropertyInfoDao.insert(properties)
                    }

                }

                is Either.Failure -> {
                    TLogger.d(
                        TAG,
                        "Failed to fetch ratings for expired properties: ${response.reason}"
                    )
                }
            }
        }

    private fun PreLoadPropertyModel.isRatingExpired(): Boolean =
        averageRating == null ||
            averageRatingTime + (CACHE_EXP_ONE_WEEK * SECONDS_MULTIPLIER) < System.currentTimeMillis()

    /**
     * Helper function for adding either country or state facet input.
     */
    private fun lowestAvailableRatesFacetTermInput(
        searchModel: SearchModel
    ): List<SearchLowestAvailableRatesFacetTermInput> {
        val terms = mutableListOf<SearchLowestAvailableRatesFacetTermInput>().apply {
            add(
                SearchLowestAvailableRatesFacetTermInput(
                    type = SearchLowestAvailableRatesFacetType.COUNTRIES.toOptional(),
                    dimensions = listOf(searchModel.area.location?.countryCode).toOptional()
                )
            )
            searchModel.filters?.brands?.emptyToNull()?.let {
                add(
                    SearchLowestAvailableRatesFacetTermInput(
                        type = SearchLowestAvailableRatesFacetType.BRANDS.toOptional(),
                        dimensions = searchModel.filters.brands.map { it.name }.toOptional()
                    )
                )
            }
            searchModel.area.location?.stateCode?.let {
                add(
                    SearchLowestAvailableRatesFacetTermInput(
                        type = SearchLowestAvailableRatesFacetType.STATES.toOptional(),
                        dimensions = listOf(
                            searchModel.area.location.stateCode
                        ).toOptional()
                    )
                )
            }

        }

        return terms
    }

    /**
     * Does the warning indicate a serp rate failure
     *
     * @param code the warning code
     * @return if the warning code includes a SERP warning which indicates empty rates
     */
    private fun isWarningSerpRateFailure(code: String? = ""): Boolean {
        return code == SERP_RATE_FAILURE_1000 || code == SERP_RATE_FAILURE_1001 || code == SERP_RATE_FAILURE_1002
    }

    /**
     * Handles lowest available rate failures, if fallbacks are enabled then we kick of the fallback
     *
     * @param searchModel
     * @param fallbackFailureMessage main construct of the failure message
     * @param propertyIds used to populate fallbacks directly by propertyIds from the preload db
     * @param failureReason this is logged in a breadcrumb
     * @return either the failure or ideally a successful list of fallback properties
     */
    private suspend fun handleLowestAvailableRateFailure(
        searchModel: SearchModel,
        fallbackFailureMessage: String,
        propertyIds: List<String>? = null,
        failureReason: String
    ): Either<List<LARItem>, ApiError> {
        val isSearchFallbackEnabled = featureFlagRepository.isFlagEnabled(
            FeatureFlagEntry.SEARCH_RESULTS_FALLBACK_FEATURE
        )
        if (isSearchFallbackEnabled) {
            updateBookingRepoWithLarFailure()
            return Either.Success(
                createFallbackListByLARQuery(
                    searchModel = searchModel,
                    propertyIds = propertyIds,
                    apiError = ApiError("$fallbackFailureMessage: $failureReason")
                )
            )
        } else {
            return Either.Failure(ApiError("Failed to fetch LAR information: $failureReason"))
        }
    }

    /**
     * Builds a list of LARItems from the Preload DB if the LAR API call fails.
     *
     * @param searchModel - search model containing information about the user's search
     * @param propertyIds - list of property Ids(if user was executing a byPropertyIds search)
     * @param apiError - error used to log the failure breadcrumb
     */
    private suspend fun createFallbackListByLARQuery(
        searchModel: SearchModel,
        propertyIds: List<String>? = null,
        apiError: ApiError
    ): List<LARItem> {
        val isPropertyIdsSearch = !propertyIds.isNullOrEmpty()
        val locationModel = searchModel.area.location
        val isLocationSearch =
            locationModel?.isCountrySearch == true || locationModel?.isStateSearch == true
        val isGeolocationSearch = searchModel.hasLatLng
        val endpoint = when {
            isLocationSearch -> LOCATION_SEARCH_TYPE
            isGeolocationSearch -> GEOLOCATION_SEARCH_TYPE
            isPropertyIdsSearch -> PROPERTY_IDS_SEARCH_TYPE
            else -> UNKNOWN_SEARCH_TYPE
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
     * Calculate distance in meters between two points in a sphere using the Haversine formula which
     * accounts for the Earth's curvature
     *   1) Convert the latitude and longitude of both points from degrees to radians
     *   2) Calculate the differences between the latitudes and longitudes
     *   3) Apply the Haversine formula to get the chord length between the two points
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
        val halfChordLengthSquared = (sin(latitudeInRadians / 2) * sin(latitudeInRadians / 2)) +
            (
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                    sin(longitudeInRadians / 2) * sin(longitudeInRadians / 2)
                )
        val angularDistanceInRadians =
            2 * atan2(sqrt(halfChordLengthSquared), sqrt(1 - halfChordLengthSquared))
        return angularDistanceInRadians * RADIUS_OF_EARTH_POLES_IN_KM * KM_TO_METERS_CONVERSION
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

    private fun SearchLowestAvailableRatesRateAmountCash.MandatoryFees.toRatePrice(
        code: String?,
        description: String?
    ): RatePrice {
        return RatePrice(
            code = code,
            description = description,
            originValue = Convert.formatToDecimalPlaces(
                androidDttMonetaryAmount.amount.toString().toDouble(),
                androidDttMonetaryAmount.decimalPoint
            ),
            originCurrency = androidDttMonetaryAmount.currency,
            localValue = Convert.formatToDecimalPlaces(
                androidDttMonetaryAmount.amount.toString().toDouble(),
                androidDttMonetaryAmount.decimalPoint
            ),
            localCurrency = androidDttMonetaryAmount.currency
        )
    }

    /**
     * This function maps the rate codes returned by the DTT endpoints to what we currently
     * have in place for lar.
     *
     * Mapping logic:
     * If rate code is "StandardRates", return "standard"
     * If rate code is "Special", return "special"
     * If rate code is empty or rate code is not changed in DTT, return the rate code
     *
     * @param rateCode the rate code returned by the endpoint
     */
    private fun mapDTTRatesToLAR(rateCode: String): String {
        return when (rateCode) {
            CODE_STANDARD_DTT -> CODE_STANDARD
            CODE_SPECIAL_DTT -> CODE_SPECIAL
            else -> rateCode
        }
    }
}

/**
 * Represents currency related information regarding the results returned by the LAR endpoints.
 *
 * @param isMultiCurrency - If more than one currency was returned in the list of properties
 * @param primaryCurrency - The most common currency found in the list of properties
 */
data class SearchCurrencyDetails(val isMultiCurrency: Boolean, val primaryCurrency: String)
