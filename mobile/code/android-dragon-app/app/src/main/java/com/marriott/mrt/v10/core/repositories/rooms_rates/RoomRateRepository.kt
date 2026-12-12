package com.marriott.mrt.v10.core.repositories.rooms_rates

import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.network.interceptors.InterceptorUtils
import com.marriott.mrt.core.network.services.products.response.AddOns
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.RoomListScreen.PRODUCTS_LOAD_TIME
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.RoomListScreen.TRANSACTION_LOADING
import com.marriott.mrt.v10.core.crash_reporting.addTransactionTimerProperty
import com.marriott.mrt.v10.core.persistence.daos.rooms_rates.AvailableRoomsDao
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.reservation.RoomAddOn
import com.marriott.mrt.v10.core.persistence.models.room_product.RoomAttribute
import com.marriott.mrt.v10.core.persistence.models.room_product.RoomProductModel
import com.marriott.mrt.v10.core.persistence.models.room_product.isACRS
import com.marriott.mrt.v10.core.persistence.models.room_product.isERS
import com.marriott.mrt.v10.core.persistence.models.rooms_rates.AvailableRoomsModel
import com.marriott.mrt.v10.core.persistence.models.rooms_rates.RoomTypeLowestRate
import com.marriott.mrt.v10.core.repositories.CachePolicy
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.MRTModelStateManager
import com.marriott.mrt.v10.core.repositories.cachePolicyFifteenMinutes
import com.marriott.mrt.v10.core.repositories.cachePolicyNoCache
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.booking.common.DTTBookingUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject
import javax.inject.Singleton

fun MRTModelState<AvailableRoomsModel>.observeRoomRates(
        forceRefresh: Boolean = false
): Flow<LoadingState<AvailableRoomsModel>> {
    val shouldRefresh = cachePolicyFifteenMinutes
    val hasExpired: CachePolicy =
            if (forceRefresh) cachePolicyNoCache else cachePolicyFifteenMinutes
    return observe(hasExpired, shouldRefresh)
}

/**
 * Used to manage all [RoomProductModel] data displayed on the RLM (Room List & Rate List) screens.
 */
@Singleton
class RoomRateRepository @Inject constructor(
        private val ratesBuilder: RoomRateBuilder,
        private val dttRoomRateBuilder: DTTRoomRateBuilder,
        private val availableRoomsDao: AvailableRoomsDao,
        private val mrtModelStateManager: MRTModelStateManager,
        private val dttBookingUtils: DTTBookingUtils
) {

    companion object {
        const val NO_RATES_FOR_SELECTED_DATES_ID = "DMR20001"
        const val INVALID_STAY_DATES =
                "381.checkInDate" // entire stay (both start and end dates) are invalid (ex. before today)
        const val INVALID_START_DATE = "15" // start date is invalid, end date is OK
        const val INVALID_START_DATE_FIELD = "startdate"
        const val INVALID_END_DATE = "DER30003" // start date is valid, end date is invalid
        const val INVALID_STAY_LENGTH = "362" // date Range Too Long

        val invalidDateErrorCodes = listOf(
                NO_RATES_FOR_SELECTED_DATES_ID,
                INVALID_STAY_DATES,
                INVALID_START_DATE,
                INVALID_START_DATE_FIELD,
                INVALID_END_DATE,
                INVALID_STAY_LENGTH
        )
    }

    /**
     * List of all room products available for the corresponding search.
     * Sorted in desired display order, with products that have the offer available first,
     * then rooms with the cheapest points values, then cheapest cash price.
     * Used to populate [roomResults].
     * TODO: Qs for Product
     *  - When user hits "Standard Rates" -- would you expect to see a loader
     *  while it is recalculating which rooms have a standard rate available?
     *  - Would it matter that the user may lose their position in the list?
     */
    private var cachedRoomProducts = listOf<RoomTypeLowestRate>()
        set(value) {
            allRoomAttributes = value.flatMap { it.roomAttributes }
            isErs = value.any { it.roomProducts.isERS() }
            isAcrs = value.any { it.roomProducts.isACRS() }
            field = value.sortedWith( // sort room types based on desired display order
                    compareByDescending<RoomTypeLowestRate> {
                        it.hasOffer
                    }.thenBy {
                        it.lowestPoints?.points.getOrDefault(Int.MAX_VALUE)
                    }.thenBy {
                        // null will be sorted above 0
                        // so that cash and points rates will show above cash only when sorting with points
                        it.baseCashPriceRate?.originValue
                    }
            )
        }

    private var searchSessionKey: String = ""
    private var uxlMigrationStatusHeader: String? = null

    /**
     * Whether or not a property is an Enhanced Reservation System (ERS) hotel.
     * ERS hotels do room filtering by room attributes.
     * This is only updated whenever [cachedRoomProducts] is updated.
     */
    var isErs: Boolean = false
        private set // should only be modified when cachedRoomProducts is

    /**
     * Whether or not a property is an ACRS hotel.
     * ACRS hotels do room filtering by room attributes.
     * This is only updated whenever [cachedRoomProducts] is updated.
     */
    var isAcrs: Boolean = false
        private set // should only be modified when cachedRoomProducts is

    /**
     * List of all unique room attributes available for the current [cachedRoomProducts].
     * Used for room filtering (ex. King Bed, Accessible Room, etc.)
     * Will be empty for non-ERS hotels since filtering by Room Attributes
     * is only available for ERS hotels.
     */
    var allRoomAttributes: List<RoomAttribute> = emptyList()
        private set(value) { // read-only
            val roomAttributes = value.distinctBy { it.id } // remove dupes
            hasAccessibleRoomAttributes = roomAttributes.any { it.isAccessible }
            field = roomAttributes
        }

    /**
     * When TRUE, then some of the Room Attributes in [cachedRoomProducts] are for accessibility.
     * Currently this is only relevant for ERS hotels, because we don't show the accessible rooms by default.
     */
    var hasAccessibleRoomAttributes: Boolean = false
        private set

    /**
     * An observable list of rooms to display, considering the user's applied filters, if any.
     * For ERS hotels, will also pre-filter out any accessible rooms in order to make the initial
     * result set of rooms easier to navigate.
     */
    private val _roomResults: MutableStateFlow<LoadingState<List<RoomTypeLowestRate>>> =
            MutableStateFlow(LoadingState.Loading())
    val roomResults: Flow<LoadingState<List<RoomTypeLowestRate>>> = _roomResults

    /**
     * Based on [booking] and [selectedFilters], will find the rooms available for the search
     * and update the [cachedRoomProducts] and [_roomResults] accordingly.
     */
    suspend fun findAvailableRooms(
            booking: BookingModel,
            selectedFilters: List<String>,
            forceRefresh: Boolean = false
    ) {
        // Loading has to happen first even if we will skip ahead to filtering
        // otherwise the roomResults stateflow will not emit identical error values
        _roomResults.value = LoadingState.Loading()
        if (!forceRefresh && searchSessionKey == booking.search.searchSessionKey() && cachedRoomProducts.isNotEmpty()) {
            // when conducting the exact same search, just skip ahead to filtering
            // instead of overwriting cachedRoomProducts
            uxlMigrationStatusHeader?.run {
                dttBookingUtils.storeUXLMigrationStatusHeader(this)
            }

            _roomResults.value = LoadingState.Success(
                    getRoomsToUse(selectedFilters, booking.roomRate.highlightStandardRates)
            )

            return
        }

        val availableRooms: LoadingState<AvailableRoomsModel> = getAvailableRooms(
                booking,
                dttBookingUtils.isDTTEnabled(booking)
        )
                .observeRoomRates(forceRefresh)
                .addTransactionTimerProperty(TRANSACTION_LOADING, PRODUCTS_LOAD_TIME)
                .filterTerminalValues().first()

        when (availableRooms) {
            is LoadingState.Error -> {
                // an error occurred, don't show any rooms
                cachedRoomProducts = emptyList()
                _roomResults.value = LoadingState.Error(error = availableRooms.error)
            }

            is LoadingState.Success -> {
                val offerCode = booking.search.area.offer?.clusterCode
                val availableRooms = availableRooms.value()
                val result: List<RoomTypeLowestRate> = availableRooms?.rooms
                        ?.groupBy { it.roomTypeId } // group by room type
                        ?.map { RoomTypeLowestRate(it.value, offerCode) } // calculate lowest
                        .orEmpty()
                cachedRoomProducts = result
                uxlMigrationStatusHeader = availableRooms?.uxlMigrationStatusHeader
                // filter and update the _roomResults StateFlow with only the necessary room types to be shown
                _roomResults.value = LoadingState.Success(
                        getRoomsToUse(selectedFilters, booking.roomRate.highlightStandardRates)
                )
            }

            else -> Unit // shouldn't be possible because of filterTerminalValues()
        }

        // update this at the very end once we know the operations are complete
        searchSessionKey = booking.search.searchSessionKey()
    }

    /**
     * Based on [selectedFilters], [requireStandardRates], and [cachedRoomProducts],
     * returns the room types that should be displayed to the user.
     *
     * Could return an empty list if the network call was successful, but no rooms matched
     * the criteria.
     *
     * @param selectedFilters list of room attribute IDs that all returned rooms must support
     * @param requireStandardRates when true, the rooms returned all must have standard rates available
     */
    private fun getRoomsToUse(
            selectedFilters: List<String>,
            requireStandardRates: Boolean,
    ): List<RoomTypeLowestRate> {
        val roomsToUse: List<RoomTypeLowestRate> = cachedRoomProducts.mapNotNull { roomType ->
            val matchesStandardRequirement = !requireStandardRates || roomType.hasStandardRates()
            if (!matchesStandardRequirement) {
                // if the room must have a standard rate, then require them in order to return the room
                return@mapNotNull null
            }
            val matchesFilters: Boolean = when {
                selectedFilters.isNotEmpty() && (isErs || isAcrs) -> {
                    // when user has chosen ANY filters then only apply the selected filters
                    roomType.isFullFilterMatch(selectedFilters)
                }

                isErs -> {
                    // when no filters are applied, for ERS hotels only show SOME of the rooms
                    // this way there aren't too many rooms to choose from being displayed
                    roomType.shownByDefaultForERSHotel()
                }

                else -> {
                    // filtering NOT supported for non-ERS properties yet (APP-90) so show all room types
                    true
                }
            }
            return@mapNotNull if (matchesFilters) roomType else null
        }
        return roomsToUse
    }

    suspend fun getAvailableRooms(
            bookingModel: BookingModel,
            isDTTEnabled: Boolean
    ): MRTModelState<AvailableRoomsModel> {
        /**
         * We need to store the correlation id so that it will be the same for all booking call
         * from RLM to order. This will be reset for each new RLM call.
         * TODO Reevaluate this with APP-38529 to see if still needed
         */
        dttBookingUtils.storeCorrelationId(InterceptorUtils.HeaderValues.getXRequestId())

        val search = bookingModel.search

        return mrtModelStateManager.mrtModelState(
                model = {
                    availableRoomsDao.getRoomsFlow(search.searchSessionKey()).onEach {
                        it?.uxlMigrationStatusHeader?.run {
                           dttBookingUtils.storeUXLMigrationStatusHeader(this)
                        }
                    }
                },
                modelBuilder = {
                    if (isDTTEnabled) {
                        dttRoomRateBuilder.buildAvailableRooms(search)
                    } else {
                        ratesBuilder.buildAvailableRooms(search = search)
                    }
                },
                persist = { availableRoomsDao.insert(it) },
                cacheKey = "${search.searchSessionKey()} AvailableRoomsModel"
        )
    }

    /**
     * Used to clear the on-device caches for [AvailableRoomsModel].
     */
    suspend fun clearCaches() {
        availableRoomsDao.clearRooms()
    }
}

/**
 * The IDs provided have a suffix on each one. We want to remove that suffix before it is used.
 */
fun String.getId(): String = substringBefore(".")

/**
 * Transform Add On from API to usable RoomAddOn
 */
fun AddOns.toRoomAddOn(): RoomAddOn? = id?.let {
    RoomAddOn(
            id = it,
            ordinal = ordinal,
            description = description,
            categoryCode = category?.code,
            statusCode = status.code,
            startDate = startDate,
            endDate = endDate
    )
}
