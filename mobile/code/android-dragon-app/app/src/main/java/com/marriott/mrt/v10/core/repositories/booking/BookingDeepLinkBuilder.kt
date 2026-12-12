package com.marriott.mrt.v10.core.repositories.booking

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.GroupsReslinkType
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.extensions.orNull
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants.Param
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants.Param.MARSHA_CODE
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants.Screen
import com.marriott.mrt.v10.core.location.LocationManager
import com.marriott.mrt.v10.core.location.LocationSuccess
import com.marriott.mrt.v10.core.persistence.models.booking.BookingAnalyticsModel
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.booking.RateTypeModel
import com.marriott.mrt.v10.core.persistence.models.booking.ReservationConfirmationModel
import com.marriott.mrt.v10.core.persistence.models.booking.ReservationModel
import com.marriott.mrt.v10.core.persistence.models.booking.RoomReservationMetadata
import com.marriott.mrt.v10.core.persistence.models.booking.SelectedPropertyModel
import com.marriott.mrt.v10.core.persistence.models.booking.TEMP_PROP_NAME
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.filter.Amenity
import com.marriott.mrt.v10.core.persistence.models.filter.FilterBrand
import com.marriott.mrt.v10.core.persistence.models.filter.FilterSortOrder
import com.marriott.mrt.v10.core.persistence.models.filter.UserFiltersModel
import com.marriott.mrt.v10.core.persistence.models.group_reservations.GroupReservationHotel
import com.marriott.mrt.v10.core.persistence.models.payment.PaymentMethodsModel
import com.marriott.mrt.v10.core.persistence.models.populateDefaultModelData
import com.marriott.mrt.v10.core.persistence.models.reservation.NonRoomProduct
import com.marriott.mrt.v10.core.persistence.models.reservation.NonRoomProductTypeEnum
import com.marriott.mrt.v10.core.persistence.models.reservation.RoomAddOn
import com.marriott.mrt.v10.core.persistence.models.reservation.hasPetAddOn
import com.marriott.mrt.v10.core.persistence.models.search.AreaModel
import com.marriott.mrt.v10.core.persistence.models.search.CategoryModel
import com.marriott.mrt.v10.core.persistence.models.search.LocationModel
import com.marriott.mrt.v10.core.persistence.models.search.SearchModel
import com.marriott.mrt.v10.core.persistence.models.search.TravelerDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.Trip
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.persistence.models.trips.TripsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripsPrimaryGuestInfo
import com.marriott.mrt.v10.core.persistence.models.trips.getTripById
import com.marriott.mrt.v10.core.repositories.booking.BookingDeepLinkBuilder.Companion.BOOKING_ROOM_ADD_ON_CATEGORY
import com.marriott.mrt.v10.core.repositories.booking.BookingDeepLinkBuilder.Companion.BOOKING_ROOM_FEATHER_ON_CATEGORY
import com.marriott.mrt.v10.core.repositories.booking.BookingDeepLinkBuilder.Companion.TRIPS_ROOM_ADD_ON_CATEGORY
import com.marriott.mrt.v10.core.repositories.booking.BookingDeepLinkBuilder.Companion.TRIPS_ROOM_FEATHER_ADD_ON_CATEGORY
import com.marriott.mrt.v10.core.repositories.cachePolicyNoExpire
import com.marriott.mrt.v10.core.repositories.cachePolicyOneWeek
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.filter.FilterRepository
import com.marriott.mrt.v10.core.repositories.group_reservations.GroupReservationsRepository
import com.marriott.mrt.v10.core.repositories.guest.TemporaryGuestInfo
import com.marriott.mrt.v10.core.repositories.lookups.LookupsRepository
import com.marriott.mrt.v10.core.repositories.paymentmethods.PaymentMethodsRepository
import com.marriott.mrt.v10.core.repositories.paymentmethods.observePaymentMethods
import com.marriott.mrt.v10.core.repositories.properties.PreLoadPropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.repositories.ratetype.RateTypeRepository
import com.marriott.mrt.v10.core.repositories.search.SearchLocationBuilder
import com.marriott.mrt.v10.core.repositories.search.SearchRepository
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.trips.observeTripDetails
import com.marriott.mrt.v10.core.repositories.trips.observeTrips
import com.marriott.mrt.v10.core.util.DateUtils
import com.marriott.mrt.v10.core.util.DateUtils.toCalendar
import com.marriott.mrt.v10.core.util.ValidationUtils
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.booking.common.MGPSearchUtils.maximumSelectableRateCodes
import com.marriott.mrt.v10.features.booking.common.RateTypeCode
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_POINTS
import com.marriott.mrt.v10.features.booking.sub_features.category_search.CategorySearchUtils
import com.marriott.mrt.v10.features.booking.sub_features.category_search.CategorySearchUtils.Companion.applyAmenities
import com.marriott.mrt.v10.features.booking.sub_features.category_search.CategorySearchUtils.Companion.applyPropertyTypes
import com.marriott.mrt.v10.features.common.location.LocationService
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.ui.common.brands.BrandInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.Locale
import javax.inject.Inject
import kotlin.math.max
import kotlin.text.orEmpty

/**
 * Builder for creating a [BookingModel] populated with deep link data.
 */
class BookingDeepLinkBuilder @Inject constructor(
        private val searchRepository: SearchRepository,
        private val lookupsRepository: LookupsRepository,
        private val rateTypeRepository: RateTypeRepository,
        private val filterRepository: FilterRepository,
        private val propertyRepository: PropertyRepository,
        private val paymentMethodsRepository: PaymentMethodsRepository,
        private val groupReservationsRepository: GroupReservationsRepository,
        private val tripsRepository: TripsRepository,
        private val contentResolver: MRTContentResolver,
        private val dateResolver: MRTDateResolver,
        private val locationManager: LocationManager,
        private val brandInfo: BrandInfo,
        private val featureFlagRepository: FeatureFlagRepository,
        private val configRepository: ConfigRepository,
        private val bookingSharedPrefsRepository: BookingSharedPrefsRepository,
        private val preLoadPropertyRepository: PreLoadPropertyRepository,
        private val categorySearchUtils: CategorySearchUtils,
        private val locationService: LocationService
) {

    companion object {
        const val BOOKING_DEEP_LINK_TRIP_ID = "BOOKING_DEEP_LINK_TRIP_ID"
        const val TRIPS_ROOM_ADD_ON_CATEGORY = "location"
        const val TRIPS_ROOM_FEATHER_ADD_ON_CATEGORY = "amenity"
        const val BOOKING_ROOM_ADD_ON_CATEGORY = "floor"
        const val BOOKING_ROOM_FEATHER_ON_CATEGORY = "feather"
    }

    private val TAG by lazy { BookingDeepLinkBuilder::class.simpleName }

    suspend fun buildAnalyticsFromTrip(): BookingAnalyticsModel {
        val paymentMethodStatus =
                paymentMethodsRepository.customerPaymentMethods.observePaymentMethods()
                        .filterTerminalValues().first()
        val tripsStatus: LoadingState<TripsModel> = tripsRepository.getTrips(
                status = TripStatus.ACTIVE
        )
                .observeTrips().filterTerminalValues().first()
        val isFlagEnabled = featureFlagRepository.isFlagEnabled(
                FeatureFlagEntry.CERT_PINNING_DISABLED
        )

        val analytics = BookingAnalyticsModel()

        // sets whether user has an active trip, upcoming trip, or no trips
        tripsStatus.value()?.let {
            analytics.stayType = getStayType(tripsStatus)
        }

        // sets specific card type and status for the CoBrand cards
        paymentMethodStatus.value()?.paymentMethods?.firstOrNull()?.let { model ->
            val coBrandIssuerCode = model.coBrandIssuerCode.orEmpty()
            analytics.creditCardStatus = if (model.isCoBrand) {
                listOf(coBrandIssuerCode, model.coBrandProductCode.orEmpty()).toString()
            } else {
                "None"
            }
        }

        // sets the loggingUrlStatus based on the LOGGING URL CERT flag value
        analytics.loggingUrlStatus = if (isFlagEnabled) {
            "enabled"
        } else {
            "disabled"
        }

        return analytics
    }

    suspend fun buildFromTrip(
            existingBooking: BookingModel,
            confirmationNumber: String
    ): Either<BookingModel, ApiError> = withContext(Dispatchers.IO) {
        val tripsModel = tripsRepository.getTrips(status = TripStatus.ACTIVE)
                .observeTrips().filterTerminalValues().first()

        tripsModel.takeIf { it.isSuccess }?.value()?.getTripById(confirmationNumber)?.let { trip ->
            populateBookingModelFromTrip(
                    existingBooking,
                    trip,
                    confirmationNumber
            )?.let { booking ->
                return@withContext Either.Success(booking)
            }
        }
        return@withContext Either.Failure(
                tripsModel.getApiError() ?: ApiError("Failed to populate BookingModel")
        )
    }

    suspend fun buildFromTripDetails(
            existingBooking: BookingModel,
            confirmationNumber: String
    ): Either<BookingModel, ApiError> = withContext(Dispatchers.IO) {
        val tripDetails = tripsRepository.getTripDetails(confirmationNumber)
                .observeTripDetails().filterTerminalValues().first()

        tripDetails.takeIf { it.isSuccess }?.value()?.let {
            populateBookingModelFromTripDetails(existingBooking, it)?.let { booking ->
                return@withContext Either.Success(booking)
            }
        }
        return@withContext Either.Failure(
                tripDetails.getApiError() ?: ApiError("Failed to populate BookingModel")
        )
    }

    suspend fun buildWithPointsRates(
            booking: BookingModel
    ): BookingModel {
        if (!booking.search.isSearchingWithPoints()) {
            val bookingRateCodes = booking.search.rateNameCodes.toMutableList()
            if (booking.search.areMaxRateCodesSelected(
                        maximumSelectableRateCodes(configRepository)
                ) &&
                !booking.search.isSearchingWithPoints()
            ) {
                // remove a special rate code before adding the new points rate to avoid hitting max
                bookingRateCodes.removeAt(
                        bookingRateCodes.indexOfLast {
                            booking.search.getSpecialRates(
                                    includePoints = false,
                                    isRateName = true
                            ).contains(it.first)
                        }
                )
            }
            bookingRateCodes.add(
                    Pair(
                            contentResolver.getString(R.string.SEARCH_RATE_POINTS),
                            CODE_POINTS
                    )
            )

            val search = booking.search.copy(rateNameCodes = bookingRateCodes)
            booking.copy(search = search, staging = search).let {
                populateDefaultModelData(it)
                return it
            }
        }
        return booking
    }

    suspend fun buildWithProperty(
            propertyCode: String,
            bookingModel: BookingModel
    ): Either<BookingModel, ApiError> = withContext(Dispatchers.IO) {
        val propertyInfoStatus = propertyRepository.getPropertyInformation(propertyCode)
                .observeProperty().filterTerminalValues().first()

        propertyInfoStatus.value()?.let {
            val search = bookingModel.search.copy(
                    area = bookingModel.search.area.copy(
                            property = SelectedPropertyModel(
                                    propertyCode = it.propertyCode,
                                    propertyName = it.propertyName,
                                    brandCode = it.brandCode
                            )
                    )
            )
            return@withContext Either.Success(bookingModel.copy(search = search, staging = search))
        }

        TLogger.e(
                TAG,
                "Failed to populate BookingModel with deep link data ${propertyInfoStatus.getApiError()}"
        )
        return@withContext Either.Failure(ApiError("Failed to populate BookingModel"))
    }

    /**
     * Updates the [BookingModel] with information from a group reservation.
     *
     * @param eventId - the id of the group event
     * @param propertyCode - the code of the property selected on the groups landing page
     * @param bookingModel - the booking model to update
     */
    suspend fun buildWithGroupReservation(
            eventId: String,
            eventType: GroupsReslinkType,
            propertyCode: String,
            bookingModel: BookingModel
    ): Either<BookingModel, ApiError> = withContext(Dispatchers.IO) {
        val groupReservationModel = groupReservationsRepository.getEventDetails(eventId, eventType)
                .observeProperty().filterTerminalValues().first().value()
        val propertyInfoModel = propertyRepository.getPropertyInformation(propertyCode)
                .observeProperty().filterTerminalValues().first().value()

        if (
            groupReservationModel != null &&
            propertyInfoModel != null
        ) {
            val groupReservationHotel: GroupReservationHotel? =
                    groupReservationModel.hotels.firstOrNull { hotel ->
                        hotel.propertyId == propertyCode
                    }

            if (groupReservationHotel != null) {
                // Handle case: available start date < current date
                val availableStartDate = max(
                    DateUtils.getTodayCalendar().timeInMillis,
                    groupReservationHotel.availableStartDate
                )
                // Handle case: available end date < current date, normally it will not happen
                // A better way is probably: not allow to click on the hotel card to get here if available end date <
                // current date.
                val availableEndDate = max(availableStartDate, groupReservationHotel.availableEndDate)
                val endDate = if (availableEndDate == availableStartDate) {
                    DateUtils.getNextCalendarDay(availableEndDate.toCalendar()).timeInMillis
                } else {
                    availableEndDate
                }
                val rateNameCodes = groupReservationHotel.groupCodes.map { code ->
                    Pair(RateTypeCode.CODE_GROUP, code)
                }
                val groupRate = groupReservationHotel.miniHotelDetails.first().rates.first()

                val search = bookingModel.search.copy(
                        area = bookingModel.search.area.copy(
                                property = SelectedPropertyModel(
                                        propertyCode = propertyCode,
                                        propertyName = propertyInfoModel.propertyName,
                                        brandCode = propertyInfoModel.brandCode,
                                        displayRate = groupRate.amounts.first().amount.toInt(),
                                        displayCurrency = groupRate.amounts.first().currency
                                )
                        ),
                        availableStartDate = availableStartDate,
                        availableEndDate = availableEndDate,
                        startDate = availableStartDate,
                        endDate = endDate,
                        rateNameCodes = rateNameCodes,
                        isGroupEventSearch = true
                )
                return@withContext Either.Success(
                        bookingModel.copy(search = search, staging = search)
                )
            }
        }

        TLogger.e(
                TAG,
                "Failed to populate BookingModel with group event data " +
                        "groupReservationsRepository.getEventDetails($eventId,$eventType)"
        )

        return@withContext Either.Failure(ApiError("Failed to populate BookingModel"))
    }

    suspend fun build(
            deepLinkParams: Map<String, String?>,
            existingBooking: BookingModel
    ): Either<BookingModel, ApiError> = withContext(Dispatchers.IO) {
        try {
            val property = getPropertyModel(deepLinkParams)
            val location = if (property == null) {
                getLocationModel(deepLinkParams)
            } else {
                null
            }

            val dates = getStartAndEndDates(deepLinkParams)
            val filters = getUserFiltersModel(
                    deepLinkParams,
                    location?.isCountrySearch.getOrFalse()
            )
            val category = getCategoryModel(deepLinkParams, existingBooking)
            val areaModel = AreaModel(
                location = location,
                property = property,
                category = category
            )

            val travelerDetails = TravelerDetailsModel(
                    numberOfRooms = deepLinkParams[Param.ROOMS]?.toIntOrNull().getOrDefault(1),
                    numberOfGuests = deepLinkParams[Param.GUESTS]?.toIntOrNull().getOrDefault(1),
                    isSearchingWithPets = filters.isPetFilterOn(),
            )
            val newSearch = SearchModel(
                    travelerDetails = travelerDetails,
                    startDate = dates.first,
                    endDate = dates.second,
                    rateNameCodes = getRateTypeModel(deepLinkParams),
                    filters = filters,
                    includeTaxesAndFees = bookingSharedPrefsRepository.getTaxesAndFeesSetting(),
                    flexibleDate = deepLinkParams[Param.FLEX_DATES].toBoolean(),
                    area = areaModel,
                    currencyCode = bookingSharedPrefsRepository.getUserPreferredCurrency()
            )

            return@withContext BookingModel(search = newSearch).let { booking ->
                if (category != null) {
                    categorySearchUtils.setDefaultBookingModel(booking)
                }
                Either.Success(booking)
            }
        } catch (e: Exception) {
            TLogger.e(TAG, "Failed to populate BookingModel with deep link data", e)
            return@withContext Either.Failure(ApiError("Failed to populate BookingModel"))
        }
    }

    private fun isBopDeeplink(deepLinkParams: Map<String, String?>): Boolean =
        Screen.SEARCH_OPTIONS == deepLinkParams[Param.FUNCTION_ID]

    private suspend fun getPropertyModel(
        deepLinkParams: Map<String, String?>
    ): SelectedPropertyModel? {
        val marsha = deepLinkParams[MARSHA_CODE] ?: return null
        val propertyModel = if (isBopDeeplink(deepLinkParams)) {
            propertyRepository.getPropertyInformation(marsha)
                .observeProperty()
                .filterTerminalValues()
                .first()
                .takeIf { it.isSuccess }
                ?.value()
                ?.let {
                    SelectedPropertyModel(
                        propertyCode = it.propertyCode,
                        propertyName = it.propertyName,
                        brandCode = it.brandCode
                    )
                }
        } else {
            null
        }
        return propertyModel ?: SelectedPropertyModel(marsha, TEMP_PROP_NAME)
    }

    /**
     * Gets a list of property codes that support a list of categories, which is specified by the
     * [Param.CATEGORY_SEARCH] query parameter.
     */
    private suspend fun getCategorySearchProperties(categories: List<Amenity>) =
            preLoadPropertyRepository.getPropertyIdsByCategories(categories)

    /**
     * Gets a list of property codes specified by the [brands]
     */
    private suspend fun getCategorySearchPropertiesByBrand(brands: List<String>) =
            preLoadPropertyRepository.getPropertyIdsByBrands(brands)

    private fun getStayType(tripsStatus: LoadingState<TripsModel>): String {
        var totalTripsCount = 0
        var activeTripsCount = 0
        if (tripsStatus.isSuccess) {
            val trips = tripsStatus.value()?.trips.orEmpty()
            totalTripsCount = trips.count()
            activeTripsCount = trips.filter { trip ->
                DateUtils.isActiveTrip(
                        dateResolver.genericDateParse(trip.startDate),
                        dateResolver.genericDateParse(trip.endDate)
                )
            }.count()
        }
        return when {
            activeTripsCount > 0 -> "Active"
            totalTripsCount > 0 -> "Upcoming"
            else -> "None"
        }
    }

    private fun getStartAndEndDates(deepLinkParams: Map<String, String?>): Pair<Long?, Long?> {
        var startDate = deepLinkParams[Param.CHECK_IN_DATE]?.let {
            dateResolver.genericDeepLinkDateParse(it)?.time
        }

        var endDate = deepLinkParams[Param.CHECK_OUT_DATE]?.let {
            dateResolver.genericDeepLinkDateParse(it)?.time
        }

        if (deepLinkParams[Param.FUNCTION_ID] == Screen.SEARCH_RESULT ||
            deepLinkParams[Param.FUNCTION_ID] == Screen.ROOM_LIST ||
            isBopDeeplink(deepLinkParams)
        ) {
            // screens require start and end dates - set defaults when not provided by deep link
            if (startDate == null) {
                startDate = Calendar.getInstance().apply {
                    clear(Calendar.HOUR_OF_DAY)
                    clear(Calendar.MINUTE)
                    clear(Calendar.SECOND)
                    clear(Calendar.MILLISECOND)
                    // Category Search default start date is 14 days from today
                    if (deepLinkParams[Param.CATEGORY_SEARCH] != null) {
                        add(
                                Calendar.DAY_OF_YEAR,
                                CategorySearchUtils.DEFAULT_CATEGORY_SEARCH_START_DATE
                        )
                    }
                }.timeInMillis
            }

            if (endDate == null) {
                endDate = Calendar.getInstance().apply {
                    timeInMillis = startDate
                    clear(Calendar.HOUR_OF_DAY)
                    clear(Calendar.MINUTE)
                    clear(Calendar.SECOND)
                    clear(Calendar.MILLISECOND)
                    add(Calendar.DAY_OF_YEAR, 1)
                }.timeInMillis
            }
        }

        return Pair(startDate, endDate)
    }

    private suspend fun getFilterBrandList(brandParams: String?): List<FilterBrand> =
            brandParams?.split(",")?.mapNotNull {
                FilterBrand.getValue(it, configRepository)
            }.orEmpty()

    private suspend fun getCategoryModel(
            deepLinkParams: Map<String, String?>,
            existingBooking: BookingModel
    ): CategoryModel? {
        if (featureFlagRepository.isFlagEnabled(FeatureFlagEntry.CATEGORY_SEARCH_FEATURE).not() || isBopDeeplink(deepLinkParams)) {
            return null
        }
        val hasMarshaCodes = featureFlagRepository.isFlagEnabled(FeatureFlagEntry.CATEGORY_SEARCH_MARSHA_CODES_FEATURE) && deepLinkParams.containsKey(Param.MARSHA_CODE)
        return generateCategoryModel(hasMarshaCodes, deepLinkParams, existingBooking)
    }

    private suspend fun generateCategoryModel(
        hasMarshaCodes: Boolean,
        deepLinkParams: Map<String, String?>,
        existingBooking: BookingModel
    ): CategoryModel? {
        val hasCategoryParams = deepLinkParams.containsKey(Param.CATEGORY_SEARCH)
        if (!hasCategoryParams && !hasMarshaCodes) {
            return null
        }

        var categories = emptyList<Amenity>()

        deepLinkParams[Param.CATEGORY_SEARCH]?.let {
            categories = categorySearchUtils.getCategoryList(it)
        }

        val hasBrandCodes = featureFlagRepository.isFlagEnabled(FeatureFlagEntry.CATEGORY_SEARCH_BRAND_CODES_FEATURE) && deepLinkParams.containsKey(Param.BRAND)

        // Get properties by MASHA codes first, then by brands and finally by amenities (categories)
        val properties = when {
            hasMarshaCodes -> {
                deepLinkParams[Param.MARSHA_CODE]?.split(",").orEmpty()
            }

            hasBrandCodes -> {
                getCategorySearchPropertiesByBrand(
                    deepLinkParams[Param.BRAND]?.split(",").orEmpty()
                )
            }

            else -> {
                getCategorySearchProperties(categories)
            }
        }
        return CategoryModel(
            categoryAmenities = categories,
            brands = getFilterBrandList(deepLinkParams[Param.BRAND]),
            categoryText = existingBooking.search.area.category?.categoryText,
            propertyIds = properties,
            isMarshaCodeSearch = hasMarshaCodes
        )
    }

    private suspend fun getRateTypeModel(
            deepLinkParams: Map<String, String?>
    ): List<Pair<String, String>> {
        val rateCode = deepLinkParams[Param.SPECIAL_RATE]

        if (rateCode?.isNotEmpty() == true) {
            var rateTypeModel: RateTypeModel? = rateTypeRepository.generateDefaultRateTypes()
                    .firstOrNull { it.code.equals(rateCode, ignoreCase = true) }

            if (rateTypeModel == null) {
                // rate code details not found in the default rates - try to fetch them
                val rateTypeModelStatus = rateTypeRepository
                        .getRateCodeType(rateCode.uppercase(Locale.ROOT))
                        .observe(cachePolicyOneWeek, cachePolicyNoExpire)
                        .filterTerminalValues()
                        .first()

                if (rateTypeModelStatus.isSuccess) {
                    rateTypeModel = rateTypeModelStatus.value()
                }
            }

            if (rateTypeModel != null) {
                // found details for the requested rate code - return them
                return listOf(rateTypeModel.toNameCodePair())
            }
        }

        // no rate code requested or details not found - return the default rate code(s)
        return rateTypeRepository.getDefaultRates().map { Pair(it.displayName, it.code) }
    }

    private suspend fun getLocationModel(
            deepLinkParams: Map<String, String?>
    ): LocationModel? = withContext(Dispatchers.IO) {
        val airportCode = deepLinkParams[Param.AIRPORT_CODE]
        val city = deepLinkParams[Param.CITY]
        val stateCode = deepLinkParams[Param.STATE_CODE]
        val country = deepLinkParams[Param.COUNTRY_CODE]?.let { countryCode ->
            if (countryCode.length > 2) {
                // full country name already provided
                countryCode
            } else {
                // country code provided - look up name
                val countryLookup = lookupsRepository.sortedCountryList
                        .observe(cachePolicyOneWeek, cachePolicyNoExpire)
                        .filterTerminalValues()
                        .first()

                if (countryLookup.isError) {
                    throw NoSuchElementException("Failed to fetch country for $countryCode")
                }

                countryLookup.value()!!.dataItemList
                        .first { it.code.equals(countryCode, true) }
                        .description
            }
        }

        return@withContext obtainLocation(
                airportCode,
                city,
                stateCode,
                country,
                deepLinkParams,
        )
    }

    private suspend fun obtainLocation(
            airportCode: String?,
            city: String?,
            stateCode: String?,
            country: String?,
            deepLinkParams: Map<String, String?>
    ) =
            if (!ValidationUtils.allAreNull(airportCode, city, stateCode, country)) {
                // deep link contains booking search inputs - resolve them to a location
                // new search - ensure fresh session id is used
                searchRepository.refreshSearchLocationSessionID()
                val locationSuggestion = searchRepository.getSearchLocations(
                        listOfNotNull(airportCode, city, stateCode, country).joinToString(" ")
                )
                        .observe(cachePolicyOneWeek, cachePolicyNoExpire)
                        .filterTerminalValues()
                        .first()

                if (locationSuggestion.isError ||
                    locationSuggestion.value()?.suggestions?.isEmpty() == true
                ) {
                    throw NoSuchElementException("Failed to fetch search results for deep link")
                }

                val locationModel = locationSuggestion.value()?.suggestions!![0].let {
                    searchRepository.getLocation(it.id, it.locationName)
                            .observe(cachePolicyOneWeek, cachePolicyNoExpire)
                            .filterTerminalValues()
                            .first()
                }

                if (locationModel.isError) {
                    throw NoSuchElementException("Failed to fetch search results for deep link")
                }

                // item "selected" - reset session id so it isn't used again
                searchRepository.refreshSearchLocationSessionID()

                locationModel.value()
            } else {
                // Current location is not supported for category searches or mbops
                if (deepLinkParams[Param.CATEGORY_SEARCH] == null && deepLinkParams[Param.MBOP_OFFER_ID] == null) {
                    getCurrentLocation()
                } else {
                    null
                }
            }

    private suspend fun getUserFiltersModel(
            deepLinkParams: Map<String, String?>,
            isCountrySearch: Boolean
    ): UserFiltersModel {
        val userFiltersModel = filterRepository.getUserFiltersFlow().first()
        val isCategorySearch = featureFlagRepository.isFlagEnabled(
                FeatureFlagEntry.CATEGORY_SEARCH_FEATURE
        ) &&
                deepLinkParams.containsKey(Param.CATEGORY_SEARCH)
        val isLocationSearch = deepLinkParams.containsKey(Param.CITY) ||
                deepLinkParams.containsKey(Param.STATE) ||
                deepLinkParams.containsKey(Param.COUNTRY)
        val sortOrder = when {
            isCountrySearch -> FilterSortOrder.CITY
            isCategorySearch && !isLocationSearch -> FilterSortOrder.GUEST_RATINGS
            else -> FilterSortOrder.DISTANCE
        }
        val categories = deepLinkParams[Param.CATEGORY_SEARCH]?.let {
            categorySearchUtils.getCategoryList(it)
        }
        val brands = getFilterBrandList(deepLinkParams[Param.BRAND])
        return userFiltersModel.copy(
                sortOrder = sortOrder,
                brands = brands,
                amenities = userFiltersModel.applyAmenities(categories),
                propertyTypes = userFiltersModel.applyPropertyTypes(categories)
        )
    }

    private suspend fun populateBookingModelFromTrip(
            booking: BookingModel,
            trip: Trip,
            confirmationNumber: String
    ): BookingModel? {
        val tripDetailsStatus = tripsRepository.getTripDetails(confirmationNumber)
                .observeTripDetails().filterTerminalValues().first()
        val propertyInfoStatus = propertyRepository.getPropertyInformation(trip.propertyCode)
                .observeProperty().filterTerminalValues().first()
        val paymentMethodsStatus = paymentMethodsRepository.customerPaymentMethods
                .observePaymentMethods().filterTerminalValues().first()
        if (tripDetailsStatus.isError || propertyInfoStatus.isError || paymentMethodsStatus.isError ||
            paymentMethodsStatus.value() == null
        ) {
            return null
        }

        return paymentMethodsStatus.value()?.let { customerPaymentMethods ->
            tripDetailsStatus.value()?.let { tripDetails ->
                propertyInfoStatus.value()?.let { propertyInfo ->
                    val paymentId = getPaymentMethodIdFromTrip(
                            tripDetails = tripDetails,
                            customerPaymentMethods = customerPaymentMethods,
                            propertyCode = trip.propertyCode
                    )

                    val tripStartDate = dateResolver.genericDateParse(trip.startDate)?.time
                    val tripEndDate = dateResolver.genericDateParse(trip.endDate)?.time

                    val newSearch = tripDetails.generateSearchModel(
                            booking.search,
                            propertyInfo,
                            tripStartDate,
                            tripEndDate
                    )
                    val newRoomRate = booking.roomRate.copy(
                            productId = tripDetails.productId,
                            uxlMigrationStatusHeader = tripDetails.uxlMigrationStatus
                    )
                    val confirmation = tripDetails.toReservationConfirmationModel(
                            booking.search,
                            trip.itemId,
                            tripStartDate,
                            tripEndDate,
                            trip.orderId
                    )
                    val newReservation = tripDetails.generateReservationModel(
                            booking.reservation,
                            paymentId,
                            confirmation
                    )

                    booking.copy(
                            search = newSearch,
                            staging = newSearch,
                            reservation = newReservation,
                            roomRate = newRoomRate
                    )
                }
            }
        }
    }

    private suspend fun populateBookingModelFromTripDetails(
            booking: BookingModel,
            tripDetails: TripDetailsModel
    ): BookingModel? {
        val itemId =
                booking.reservation.confirmation?.roomReservationMetadata?.firstOrNull()?.itemId

        val propertyInfoStatus = booking.search.propertyCode?.let {
            propertyRepository.getPropertyInformation(it)
                    .observeProperty().filterTerminalValues().first()
        }
        val paymentMethodsStatus = paymentMethodsRepository.customerPaymentMethods
                .observePaymentMethods().filterTerminalValues().first()
        if (itemId == null ||
            propertyInfoStatus?.isError == true ||
            paymentMethodsStatus.isError ||
            paymentMethodsStatus.value() == null
        ) {
            return null
        }

        return paymentMethodsStatus.value()?.let { customerPaymentMethods ->
            propertyInfoStatus?.value()?.let { propertyInfo ->
                // couldn't populate payment information
                getPaymentMethodIdFromTrip(
                        tripDetails = tripDetails,
                        customerPaymentMethods = customerPaymentMethods,
                        propertyCode = booking.search.propertyCode.orEmpty()
                )?.let { paymentId ->
                    val newSearch = tripDetails.generateSearchModel(booking.search, propertyInfo)
                    val newRoomRate = booking.roomRate.copy(
                            productId = tripDetails.productId,
                            uxlMigrationStatusHeader = tripDetails.uxlMigrationStatus
                    )
                    val confirmation = tripDetails.toReservationConfirmationModel(
                            booking.search,
                            itemId
                    )
                    val newReservation = tripDetails.generateReservationModel(
                            booking.reservation,
                            paymentId,
                            confirmation
                    )

                    booking.copy(
                            search = newSearch,
                            staging = newSearch,
                            reservation = newReservation,
                            roomRate = newRoomRate
                    )
                }
            }
        }
    }

    private fun TripDetailsModel.generateSearchModel(
            search: SearchModel,
            propertyInfo: PropertyInfoModel,
            tripStartDate: Long? = null,
            tripEndDate: Long? = null
    ) = search.copy(
            startDate = tripStartDate ?: search.startDate,
            endDate = tripEndDate ?: search.endDate,
            travelerDetails = search.travelerDetails.copy(
                    numberOfRooms = numberOfRooms,
                    numberOfGuests = primaryGuestInfo.numberInParty.getOrDefault(1),
                    childAges = primaryGuestInfo.childAges,
                    isSearchingWithPets = roomDetails.roomAddOns.hasPetAddOn() // restore pet search if user booked with pets
            ),
            area = search.area.copy(
                    location = null,
                    property = SelectedPropertyModel(
                            propertyCode = propertyInfo.propertyCode,
                            propertyName = propertyInfo.propertyName,
                            brandCode = propertyInfo.brandCode
                    )
            )
    )

    private fun TripDetailsModel.generateReservationModel(
            reservation: ReservationModel,
            paymentId: String?,
            confirmation: ReservationConfirmationModel
    ) = reservation.copy(
            accertifyTransactionId = accertifyTransactionId,
            roomAddOns = roomDetails.roomAddOns.toBookingRoomAddOns(),
            nonRoomProducts = nonRoomProductsSelected,
            temporaryGuestInfo = primaryGuestInfo.toTemporaryGuestInfo(),
            paymentMethodId = paymentId,
            confirmation = confirmation
    )

    /**
     * Gets the payment method id from a trip.
     * For ACRS hotels, check if the customerPaymentMethod freedomPayToken matches
     * the credit card number from tripDetails and return the id.
     * Otherwise, get the payment method from the tripPaymentMethod id and check if
     * a temporary card was used to return the corresponding paymentId.
     */
    private suspend fun getPaymentMethodIdFromTrip(
            tripDetails: TripDetailsModel,
            customerPaymentMethods: PaymentMethodsModel,
            propertyCode: String
    ): String? = tripDetails.paymentMethods.firstOrNull()?.let { tripPaymentMethod ->
        paymentMethodsRepository.getPaymentMethodIdFromTrip(
                tripsPaymentMethod = tripPaymentMethod,
                customerPaymentMethods = customerPaymentMethods,
                propertyCode = propertyCode,
                uxlMigrationStatus = tripDetails.uxlMigrationStatus
        )
    }

    private suspend fun getCurrentLocation(): LocationModel? {
        val location = locationManager.requestCurrentLocation()
        return when {
            location is LocationSuccess -> LocationModel.buildNearby(location, contentResolver)
            else ->
                LocationModel.getDefaultCityLocation(locationService.getChinaCityList(), contentResolver)?.copy(
                        shouldSaveToRecentSearches = false,
                        distance = SearchLocationBuilder.SMART_DESTINATION_ACTUAL_RADIUS
                )
        }
    }
}

private fun TripsPrimaryGuestInfo.toTemporaryGuestInfo() = TemporaryGuestInfo(
        emailAddress = emailAddress,
        firstName = firstName,
        lastName = lastName,
        phoneNumber = phoneNumber,
        countryCode = countryCode,
        country = country,
        addressLine1 = addressLine1,
        addressLine2 = addressLine2,
        addressTypeCode = addressTypeCode,
        city = city,
        postalCode = postalCode,
        stateProvince = stateProvince,
)

fun TripDetailsModel.toReservationConfirmationModel(
        search: SearchModel,
        itemId: String,
        tripStartDate: Long? = null,
        tripEndDate: Long? = null,
        orderId: String? = null // Order Id is currently only used in cancel flow
) = ReservationConfirmationModel(
        oldStartDate = tripStartDate ?: search.startDate,
        oldEndDate = tripEndDate ?: search.endDate,
        oldNumberOfRooms = numberOfRooms,
        oldNumberOfGuests = primaryGuestInfo.numberInParty.getOrDefault(1),
        oldIsTravelingWithPets = search.isSearchingWithPets || wasBookedWithPets(nonRoomProductsSelected),
        oldRoomDescription = roomDetails.getRoomNameAndDescription(),
        oldRateDescription = productDetails.firstOrNull()?.rateName,
        oldRoomAddOns = roomDetails.roomAddOns.toBookingRoomAddOns(),
        oldNonRoomProducts = nonRoomProductsSelected,
        oldTotalPoints = pointsGrandTotal,
        oldTotalPrice = grandTotal,
        orderRevisionNumber = orderRevisionNumber,
        orderId = orderId,
        _roomReservationMetadata = listOf(
            RoomReservationMetadata(
                confirmationNumber = confirmationNumber,
                //Only used for reservations migrated from MARSHA to ACRS
                migratedConfirmationNumber = migratedTripIdByTripId[confirmationNumber]?.orNull(),
                itemId = itemId,
                reservationRevisionNumber = reservationRevisionNumber.getOrDefault(1),
                requestedBy = requestedBy
            )
        )

)

private fun List<RoomAddOn>.toBookingRoomAddOns(): List<RoomAddOn> =
    map { tripsRoomAddOn ->
        tripsRoomAddOn.copy(
            categoryCode = mapTripsCategoryCodeToPropertyCode(tripsRoomAddOn)
        )
    }

/**
 * Map trips category code to property code. Currently the room and feather Add On categories
 * coming from the Trips Order GQL query has different values for room and feather categories.
 * This cause a bug during the modify booking flow where the preferences
 * where not enable/shown on the room preferences screen.
 *
 * created a ticket for the GQL to investigate: https://jira.marriott.com/browse/PO-18179
 * TODO: remove once issue has been resolved
 *
 * @param tripsRoomAddOn
 */
private fun mapTripsCategoryCodeToPropertyCode(tripsRoomAddOn: RoomAddOn) =
        when (tripsRoomAddOn.categoryCode) {
            TRIPS_ROOM_ADD_ON_CATEGORY -> BOOKING_ROOM_ADD_ON_CATEGORY
            TRIPS_ROOM_FEATHER_ADD_ON_CATEGORY -> BOOKING_ROOM_FEATHER_ON_CATEGORY
            else -> tripsRoomAddOn.categoryCode
        }

/**
 * Helper function for Modify Flow to check if the user had previously booked
 * their room(s) with a Pet NRP. Will return true if any oldNRPs contained Pets
 * and false if not.
 */
private fun wasBookedWithPets(oldNonRoomProducts: List<NonRoomProduct>): Boolean {
    val petNRPs = NonRoomProductTypeEnum.getPetNRPs()
    return oldNonRoomProducts.any { oldNRP ->
        NonRoomProductTypeEnum.getByInventoryTypeCode(
                oldNRP.inventoryTypeCode
        ) in petNRPs
    }
}
