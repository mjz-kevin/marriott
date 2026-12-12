package com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view_model

import androidx.annotation.StringRes
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.hashString
import com.marriott.mrt.core.extensions.isGreaterThan
import com.marriott.mrt.core.extensions.zeroOrNegativeToNull
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottNestedViewModel
import com.marriott.mrt.core.vm.NestedVMProvider
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.lowest_available_rate.LARItem
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.core.persistence.models.search.SearchModel
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.exchange_rate.ExchangeRateRepository
import com.marriott.mrt.v10.core.repositories.exchange_rate.convertRatePrice
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.lowest_available_rate.LARRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.util.EmbraceActions
import com.marriott.mrt.v10.core.util.EmbraceUtils
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.booking.common.CurrencyUtils
import com.marriott.mrt.v10.features.booking.common.SearchResultsReason
import com.marriott.mrt.v10.features.booking.common.SearchResultsUtils
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view_model.HotelDetailsFooterState.Companion.buttonTextDefaultValue
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.DecimalFormat

/**
 * Class for the Hotel Details Footer
 * Containing LAR Cash or Point Rates and a button for Selecting Rooms or Checking Availability
 */
class HotelDetailsFooterNestedViewModel(
        val bookingRepository: BookingRepository,
        val contentResolver: MRTContentResolver,
        val featureFlagRepository: FeatureFlagRepository,
        val larRepository: LARRepository,
        val propertyRepository: PropertyRepository,
        val exchangeRateRepository: ExchangeRateRepository,
        val searchResultsUtils: SearchResultsUtils,
        val dateResolver: MRTDateResolver,
        val actions: HotelDetailsFooterActions,
        val tracker: HotelDetailsTracker
) : MarriottNestedViewModel<HotelDetailsFooterState>(actions),
    EmbraceActions by EmbraceUtils() {

    private val decimalFormatter by lazy {
        DecimalFormat(contentResolver.getString(R.string.DECIMAL_FORMAT_BIG_NUMBERS))
    }

    private val bookingFlow = bookingRepository.booking()

    private var isMGPSearchModalsEnabled: Boolean = false
    private var isMGPYourSearchEnabled: Boolean = false
    private var selectedPropertyPhoneNumber: String? = null

    private var generatedFromDeeplink = false

    override fun buildInitialState() = HotelDetailsFooterState()

    /**
     * Fetch the rate if its missing. May be needed to display Max Occupancy permutation.
     * This is currently possible from the Search Options -> RLM -> Hotel Details flow.
     * Otherwise if the user came from Search Results -> Hotel Details there should be
     * a rate available in the propertyLARModel.
     */
    init {
        // listen for changes and re-fetch rate if needed
        scope.launch {
            isMGPSearchModalsEnabled =
                    featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MGP_SEARCH_MODALS_REDESIGN)
            isMGPYourSearchEnabled =
                    featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MGP_YOUR_SEARCH_REDESIGN)
            bookingRepository.booking().distinctUntilChangedBy {
                it.search.numberOfGuests.toString() +
                        it.search.numberOfRooms.toString() +
                        it.search.startDate.toString() +
                        it.search.endDate.toString() +
                        it.propertyCode.hashString() +
                        it.search.rateNameCodes.hashString() +
                        it.search.propertyLarModel.hashString() +
                        it.search.includeTaxesAndFees.hashCode()
            }.collectLatest { booking ->
                val search = booking.search

                when {
                    booking.propertyCode == null -> {
                        // this is an error and should be handled by parent
                        return@collectLatest
                    }

                    !search.hasDatesSelected() -> {
                        // reset back to default empty view with "Check Availability" button
                        resetToDefaultState()
                    }

                    search.isSearchingWithPoints() && search.propertyLarModel?.points != null -> {
                        updateRateInfoAndState(
                                search,
                                booking.propertyCode
                        ) // has points to display
                    }

                    !search.isSearchingWithPoints() && search.property?.displayRate != null -> {
                        updateRateInfoAndState(search, booking.propertyCode) // has cash to display
                    }

                    else -> {
                        // we don't have the rate in BookingModel so fetch from backend
                        fetchRateFromLar(booking)
                    }
                }
            }
        }
    }

    /**
     * The onClick handling for the full size call to action button that is displayed
     * when rate data is not available -- could be due to missing selections the user
     * still needs to choose or an error (ex. max occupancy).
     */
    @Suppress("LongMethod")
    fun onContinueClicked() {
        scope.launch {
            val bookingModel = bookingFlow.first()
            val didLarFail = bookingModel.search.didLarFail
            val isMaxOccupancyExceeded = bookingModel.search.area.property?.larModel?.isMaxOccupancyExceeded() == true
            val isPermutationFlexDate = bookingModel.search.property?.goToFlexCalendar == true
            val isPermutationCallToBook = bookingModel.search.property?.goToDialer == true
            val navEvent = when {
                didLarFail -> {
                    Pair(
                        if (bookingModel.search.isGroupEventSearch) {
                            HotelDetailsEvents.NavigateToRoomRateList
                        } else {
                            HotelDetailsEvents.NavigateToRoomList
                        },
                        CrashReporter.CrashReporterConstants.RLM
                    )
                }

                isMaxOccupancyExceeded -> {
                    Pair(
                            HotelDetailsEvents.NavigateToEditGuests(isMGPSearchModalsEnabled),
                            CrashReporter.CrashReporterConstants.ROOMS_AND_GUEST
                    )
                }

                isPermutationFlexDate -> {
                    Pair(
                            HotelDetailsEvents.NavigateToFlexCalendar(isMGPSearchModalsEnabled),
                            CrashReporter.CrashReporterConstants.FLEX_CALENDAR
                    )
                }

                isPermutationCallToBook -> {
                    val number = selectedPropertyPhoneNumber.orEmpty()
                    Pair(
                            HotelDetailsEvents.NavigateToDialer(number),
                            "${CrashReporter.CrashReporterConstants.DIALER} $number"
                    )
                }

                isMGPYourSearchEnabled -> {
                    Pair(
                            HotelDetailsEvents.NavigateToYourSearch,
                            CrashReporter.CrashReporterConstants.YOUR_SEARCH
                    )
                }

                generatedFromDeeplink -> {
                    Pair(
                            HotelDetailsEvents.NavigateToFlexDialogCalendar,
                            CrashReporter.CrashReporterConstants.FLEX_CALENDAR
                    )
                }

                else -> {
                    Pair(HotelDetailsEvents.NavigateToCalendar, CrashReporter.CrashReporterConstants.CALENDAR)
                }
            }
            actions.endEmbraceMoment(navigationResult = navEvent.second)
            actions.sendEvent(navEvent.first)
            tracker.trackContinueClick()
        }
    }

    fun updateGeneratedFromDeeplink(generatedFromDeeplink: Boolean) {
        this.generatedFromDeeplink = generatedFromDeeplink
    }

    /**
     * Re-fetches the rate information.
     * Saves the property LAR model in Booking
     */
    private suspend fun fetchRateFromLar(booking: BookingModel) {
        showRateSkeletonLoader()
        larRepository.findLowestRateForPropertyId(booking.search).successValue()
                ?.firstOrNull()?.let { item ->
                    val convertedRate = getConvertedLowestRate(item, booking.search)
                    val displayRate: Int? = convertedRate?.originValue?.zeroOrNegativeToNull()?.toInt()

                    // save the new property LAR model in Booking
                    bookingRepository.updateArea {
                        copy(
                                property = this.property?.copy(
                                        displayRate = displayRate,
                                        displayCurrency = displayRate?.let {
                                            contentResolver.getString(
                                                    R.string.CURRENCY_PER_NIGHT,
                                                    convertedRate.originCurrency
                                            )
                                        }, // only care about cash currency if price is >0
                                        larModel = item.toPropertyLARModel()
                                )
                        )
                    }
                    /**
                     * Even though we update booking there are scenarios that will not cause the
                     * collect in the init to fire (no changes to the property objects above)
                     * keeping this in so that the footer still gets updated.
                     */
                    updateRateInfoAndState(booking.search, booking.propertyCode)
                }
    }

    /**
     * Update the state with the currency, rate, and permutation information from booking model
     * If searching with points, get points rate
     */
    private suspend fun updateRateInfoAndState(
            search: SearchModel,
            propertyCode: String?
    ) {
        val searchResultsReason: SearchResultsReason = if (search.isGroupEventSearch) {
            // if we are within the group booking flow, we don't expect to have a LAR model, but we do have rates
            SearchResultsReason.HAS_RATES
        } else {
            searchResultsUtils.getSearchResultsReason(search) ?: run {
                // if we are within a normal booking flow and missing property LAR model then don't bother calculating - shouldn't be possible
                resetToDefaultState()
                return
            }
        }

        val rateAmount: Int? = if (searchResultsReason.isPermutation) {
            null // NO rates available for permutations
        } else {
            search.getPointsAmount() ?: resolveCashRateAmount(search, propertyCode)
        }
        val rateLabel = if (rateAmount.isGreaterThan(0) == true) {
            decimalFormatter.format(rateAmount).orEmpty()
        } else {
            ""
        }
        val currencyLabel: String = when {
            searchResultsReason.isPermutation -> "" // NO currency for permutations
            search.getPointsAmount() != null -> contentResolver.getString(R.string.POINTS_STAY)
            else -> getCurrencyLabel(propertyCode, search)
        }

        val rateAda = "${contentResolver.getString(R.string.FROM)} $rateLabel $currencyLabel"

        updateState {
            copy(
                    rateLabel = rateLabel,
                    currency = currencyLabel,
                    buttonText = searchResultsReason.listButtonText ?: buttonTextDefaultValue,
                    showSkeletonLoader = false,
                    isPermutation = searchResultsReason.isPermutation,
                    permutationMessageText = searchResultsReason.getListCopy(
                            contentResolver,
                            dateResolver,
                            search.area.property?.larModel
                    ),
                    rateAda = rateAda
            )
        }
    }

    /**
     * Shows the large "Check Availability" button with NO loader or rates.
     */
    private fun resetToDefaultState() {
        updateState {
            copy(
                    rateLabel = "", // no rates available
                    currency = "",
                    rateAda = null,
                    showSkeletonLoader = false,
                    isPermutation = false,
                    buttonText = R.string.PROPERTY_RESULTS_CHECK_AVAILABILITY,
                    permutationMessageText = null,
            )
        }
    }

    /**
     * Updates the sticky bottom section to display the skeleton loader for the rate.
     */
    private fun showRateSkeletonLoader() = updateState {
        copy(
                rateLabel = null,
                currency = "",
                rateAda = null,
                showSkeletonLoader = true,
                isPermutation = false,
                buttonText = buttonTextDefaultValue,
                permutationMessageText = null
        )
    }

    /**
     * Resolves the cash rate for the footer using cached LAR data when available so that toggling
     * taxes and fees updates the displayed price.
     */
    private suspend fun resolveCashRateAmount(
        search: SearchModel,
        propertyCode: String?,
    ): Int? {
        val larItem = propertyCode?.let { larRepository.findCachedLarItem(it) }
            ?: larRepository.findLowestRateForPropertyId(search).successValue()?.firstOrNull()

        return larItem?.let { convertLarItemToDisplayRate(it, search) } ?: search.property?.displayRate
    }

    private suspend fun convertLarItemToDisplayRate(
        larItem: LARItem,
        search: SearchModel,
    ): Int? = getConvertedLowestRate(larItem, search)?.originValue?.zeroOrNegativeToNull()?.toInt()

    private suspend fun getConvertedLowestRate(
        larItem: LARItem,
        search: SearchModel,
    ): RatePrice? = larItem.getLowestRate(search.includeTaxesAndFees)?.let { rate ->
        exchangeRateRepository.convertRatePrice(rate, search.currencyCode)
    }

    /**
     * @return a non-zero # of points with the associated search, only if the user is searching with points
     */
    private fun SearchModel.getPointsAmount(): Int? =
            propertyLarModel?.points.takeIf { isSearchingWithPoints() }?.zeroOrNegativeToNull()

    /**
     * The currency label will either reflect their selection or default to the hotel's currency
     */
    private suspend fun getCurrencyLabel(propertyCode: String?, search: SearchModel): String =
            search.property?.displayCurrency ?: run {
                val currencyToShow: String? = search.currencyCode?.name
                        ?: getPropertyCurrency(propertyCode)
                currencyToShow?.let {
                    contentResolver.getString(R.string.CURRENCY_PER_NIGHT, it)
                }
            }.orEmpty()

    /**
     * The currency value of a selected property
     */
    private suspend fun getPropertyCurrency(propertyCode: String?): String? = propertyCode?.let {
        propertyRepository.getPropertyInformation(it).observeProperty()
                .filterTerminalValues().first().value()?.currency
    }

}

/**
 * The footer button actions:
 *
 * endEmbraceMoment = calls to parent to end embrace moment - ends the embrace transaction
 * onSelectRoomClicked = handling for the half size "Select Room" or "Browse Dates" button
 *      displayed when rate information is available. Progresses the user in the Booking flow.
 */
interface HotelDetailsFooterActions : NestedVMProvider<HotelDetailsEvents> {
    fun endEmbraceMoment(
            endReason: String? = null,
            navigationResult: String? = null
    )
}

/**
 * @param rateLabel used to display the numeric rate (ex. "35,000" or "1,245")
 *                  NULL when loading, otherwise empty string if no rate to be shown
 * @param currency label displayed for the rate (ex. "USD / Night" or "Points / Stay")
 * @param buttonText used for both the full and half-screen size button
 * @param isPermutation TRUE when user does NOT have rates to proceed
 */
data class HotelDetailsFooterState(
        val rateLabel: String? = null,
        val currency: String? = null,
        val showSkeletonLoader: Boolean = true,
        @StringRes val buttonText: Int = buttonTextDefaultValue,
        val isPermutation: Boolean = false,
        val permutationMessageText: String? = null,
        val rateAda: String? = null
) {
    companion object {
        val buttonTextDefaultValue: Int = R.string.PROPERTY_RESULTS_CHECK_AVAILABILITY
    }

    /**
     * Extract currency code from currency label (e.g., "CNY/晚" → "CNY")
     * and get the currency symbol safely with exception handling.
     *
     * @return Currency symbol (e.g., "￥", "$") or empty string if extraction fails
     */
    fun getCurrencySymbol(): String {
        return currency
            ?.split("/")
            ?.firstOrNull()
            ?.takeIf { it.isNotEmpty() }
            ?.let { currencyCode ->
                runCatching {
                    CurrencyUtils.getCurrencySymbol(currencyCode)
                }.getOrNull()
            }
            .orEmpty()
    }

    /**
     * Only show currency text when the rate is not missing AND its NOT a permutation.
     */
    val showCurrencySection: Boolean get() = rateLabel == null || rateLabel.isNotBlank() && !isPermutation

    /**
     * Only show the singular big button when currency is NOT shown.
     */
    val showBigButton: Boolean get() = !showCurrencySection && !showSkeletonLoader

    /**
     * Show the "FROM" subtitle text used on currency displays.
     */
    val showFromSubtitle: Boolean get() = showCurrencySection && !showSkeletonLoader
}
