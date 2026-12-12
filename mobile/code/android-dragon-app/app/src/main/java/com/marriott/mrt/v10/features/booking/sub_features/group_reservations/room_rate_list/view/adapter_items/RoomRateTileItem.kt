package com.marriott.mrt.v10.features.booking.sub_features.group_reservations.room_rate_list.view.adapter_items

import androidx.annotation.DrawableRes
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.isGreaterThan
import com.marriott.mrt.core.extensions.zeroOrNegativeToNull
import com.marriott.mrt.v10.core.android_components.MarriottStateGenericItem
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.core.persistence.models.room_product.RoomProductModel
import com.marriott.mrt.v10.core.persistence.models.rooms_rates.RoomTypeLowestRate
import com.marriott.mrt.v10.core.repositories.exchange_rate.convertRatePrice
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.booking.common.CurrencyUtils
import com.marriott.mrt.v10.features.booking.common.RateTypeCode
import com.marriott.mrt.v10.features.booking.common.RoomRateUtils
import com.marriott.mrt.v10.features.booking.sub_features.group_reservations.room_rate_list.view_model.RoomRateListDependencyProvider
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.RoomGalleryTileComposeItem
import kotlinx.coroutines.flow.first
import java.text.DecimalFormat

/**
 * The item describing the rate card for a given room on RLM.
 *
 * @param mandatoryFeeLabel - Text for the mandatory fee label
 * @param roomTypeLowestRate - The [RoomTypeLowestRate] holding rates for display on this card
 * @param mandatoryFeeTooltipFFEnabled - Describes whether the mandatory fees tooltip is enabled
 * @param isLuxuryHotel - used to not show limit room message UI if hotel is part of the luxury category
 * @param dependencies - Dependencies for room list
 * @param actions - Actions to be taken on the room list card
 */
data class RoomRateTileItem(
    private val mandatoryFeeLabel: String?,
    val roomTypeLowestRate: RoomTypeLowestRate,
    private val mandatoryFeeTooltipFFEnabled: Boolean,
    private val isLuxuryHotel: Boolean,
    private val dependencies: RoomRateListDependencyProvider,
    private val actions: RoomRateTileActions
) : MarriottStateGenericItem<RoomRateTileItemState>(),
    RoomRateListDependencyProvider by dependencies {

    private val roomModels: List<RoomProductModel> = roomTypeLowestRate.roomProducts

    val roomModel: RoomProductModel? = roomModels.firstOrNull()

    val roomTypeDescription = roomModels.firstOrNull()?.roomDescription

    var startingPos: Int = 0

    private val isPointsRoom = roomModels.firstOrNull { it.isPointsRoom } != null

    private val bookingFlow = bookingRepository.booking()

    private val decimalFormatter by lazy {
        DecimalFormat(contentResolver.getString(R.string.DECIMAL_FORMAT_BIG_NUMBERS))
    }

    /**
     * Values to hold pricing info that will eventually be applied to the [RoomRateTileItemState].
     * We keep global references to allow these values to be populated from different functions
     * as needed, and to help us compile an accessibility description.
     */
    private var primaryPrice: Double? = null
    private var primaryCurrencySymbol: String? = null
    private var primaryCurrency: String? = null
    private var secondaryPrice: Double? = null
    private var secondaryCurrency: String? = null
    private var alternatePrice: Double? = null
    private var alternateCurrencySymbol: String? = null
    private var alternateCurrency: String? = null

    override fun buildInitialState() = RoomRateTileItemState(
        roomTypeIds = roomModels.map { it.roomTypeId },
        mandatoryFeeTooltipFFEnabled = mandatoryFeeTooltipFFEnabled
    )

    override fun getLayoutId() = 0

    override fun getItemActionCallback() = actions

    override fun onItemCreated() {
        super.onItemCreated()
        lifecycleScope.launchWhenCreated {
            buildPricing(bookingFlow.first())
            updateRoomPhotos()
        }
    }

    fun onItemCreated(lifecycleOwner: LifecycleOwner) {
        lifecycleOwner.lifecycleScope.launchWhenCreated {
            buildPricingCompose(bookingFlow.first())
            updateRoomPhotos()
        }
    }

    /**
     * Add Currency Symbol to rate where symbol is available
     */
    fun getFormattedRate(rate: Double?, currencySymbol: String?): String {
        return rate?.let {
            "${currencySymbol.orEmpty()}${decimalFormatter.format(rate.toInt())}"
        }.orEmpty()
    }

    /**
     * Add a plus symbol to the secondary rate
     */
    fun getFormattedSecondaryRate(rate: Double?): String {
        return rate?.let {
            "+${decimalFormatter.format(rate.toInt())}"
        }.orEmpty()
    }

    /**
     * Compiles information for the room tile, including banner detail, price & currency,
     * and taxes & fees inclusion.  Calls [displayPricing] to update state after processing.
     *
     * Will rebuild the UI to show ONLY standard cash rates when
     * [booking.roomRate.highlightStandardRates] is changed.
     */
    fun buildPricing(booking: BookingModel) = lifecycleScope.launchWhenCreated {
        val includeTaxesAndFees = booking.search.includeTaxesAndFees
        val showStandardCashOnly = booking.roomRate.highlightStandardRates

        if (roomTypeLowestRate.lowestPoints != null) {
            setPointsPricing(includeTaxesAndFees, showStandardCashOnly)
        } else if (roomTypeLowestRate.lowestCombinedBaseCashPrice != null) {
            // prefer cash over combined in this view, if available
            if (roomTypeLowestRate.baseCashPriceRate != null) {
                setCashPricing(includeTaxesAndFees, showStandardCashOnly)
            } else {
                setCombinedPricing(includeTaxesAndFees)
            }
        } else { // cash only rate
            setCashPricing(includeTaxesAndFees, showStandardCashOnly)
        }

        displayPricing(
            includeTaxesAndFees = includeTaxesAndFees,
            bannerDetail = getBannerDetail()
        )
    }

    suspend fun buildPricingCompose(booking: BookingModel) {
        val includeTaxesAndFees = booking.search.includeTaxesAndFees
        val showStandardCashOnly = booking.roomRate.highlightStandardRates

        if (roomTypeLowestRate.lowestPoints != null) {
            setPointsPricing(includeTaxesAndFees, showStandardCashOnly)
        } else if (roomTypeLowestRate.lowestCombinedBaseCashPrice != null) {
            // prefer cash over combined in this view, if available
            if (roomTypeLowestRate.baseCashPriceRate != null) {
                setCashPricing(includeTaxesAndFees, showStandardCashOnly)
            } else {
                setCombinedPricing(includeTaxesAndFees)
            }
        } else { // cash only rate
            setCashPricing(includeTaxesAndFees, showStandardCashOnly)
        }

        displayPricing(
            includeTaxesAndFees = includeTaxesAndFees,
            bannerDetail = getBannerDetail()
        )
    }

    /**
     * Sets the cash price as the primary display for this item.
     *
     * @param includeTaxesAndFees whether or not T&F is included in the cash rate returned
     * @param showOnlyStandardCash when TRUE, the cash rate returned will be the lowest standard rate
     */
    private suspend fun setCashPricing(
        includeTaxesAndFees: Boolean,
        showOnlyStandardCash: Boolean
    ) {
        val cashRate = getCashRate(
            combinedRate = false,
            includeTaxesAndFees = includeTaxesAndFees,
            standardOnly = showOnlyStandardCash
        )
        val cashPrice = getCashPrice(
            includeTaxesAndFees = includeTaxesAndFees,
            cashRate = cashRate,
            isPoints = false
        )

        primaryPrice = cashPrice
        primaryCurrencySymbol = cashRate?.originCurrency?.let {
            CurrencyUtils.getCurrencySymbol(
                it
            )
        }
        primaryCurrency = cashRate?.originCurrency?.let {
            CurrencyUtils.getCurrencyLabel(
                contentResolver = contentResolver,
                originCurrency = it,
                isMultiRoom = bookingFlow.first().isMultiRoom(),
            )
        }
    }

    /**
     * Sets the points price as the primary display for this item,
     * with a cash price displayed as the alternate.
     *
     * @param includeTaxesAndFees whether or not to include T&F in the alternate cash rate shown
     * @param showOnlyStandardCash when TRUE the alternate cash price displayed will ONLY be for standard rates
     */
    private suspend fun setPointsPricing(
        includeTaxesAndFees: Boolean,
        showOnlyStandardCash: Boolean
    ) {
        val cashRate = getCashRate(
            combinedRate = false,
            includeTaxesAndFees = includeTaxesAndFees,
            standardOnly = showOnlyStandardCash
        )
        val pointsRate = roomTypeLowestRate.lowestPoints

        // set up points
        primaryPrice = pointsRate?.points?.toDouble()
        primaryCurrency = contentResolver.getString(R.string.POINTS_STAY)

        // show the alternative cash price (not a points rate)
        alternatePrice = getCashPrice(
            includeTaxesAndFees = includeTaxesAndFees,
            cashRate = cashRate,
            isPoints = false
        )
        alternateCurrencySymbol = cashRate?.originCurrency?.let {
            CurrencyUtils.getCurrencySymbol(
                it
            )
        }
        alternateCurrency = cashRate?.originCurrency?.let {
            CurrencyUtils.getCurrencyLabel(
                contentResolver = contentResolver,
                originCurrency = it,
                isMultiRoom = bookingFlow.first().isMultiRoom(),
            )
        }
    }

    /**
     * Sets the combined price of cash + points.
     */
    private suspend fun setCombinedPricing(includeTaxesAndFees: Boolean) {
        val cashRate = getCashRate(
            combinedRate = true,
            includeTaxesAndFees = includeTaxesAndFees,
            standardOnly = false
        )
        val cashPrice = getCashPrice(
            includeTaxesAndFees = includeTaxesAndFees,
            cashRate = cashRate,
            isPoints = true
        )

        primaryPrice = cashPrice
        primaryCurrencySymbol = cashRate?.originCurrency?.let {
            CurrencyUtils.getCurrencySymbol(
                it
            )
        }
        primaryCurrency = cashRate?.originCurrency
        secondaryPrice = roomTypeLowestRate.lowestCombinedPoints?.points?.toDouble()
        secondaryCurrency = contentResolver.getString(R.string.POINTS_STAY)
    }

    /**
     * Updates the view state with banner detail, pricing & fees information.
     */
    private fun displayPricing(
        includeTaxesAndFees: Boolean,
        bannerDetail: Pair<String, Int?>?,
    ) {
        // build labels & descriptions
        val mandatoryFeeDescription = getMandatoryFeeDescription(
            isFullPrice = includeTaxesAndFees,
            isPointsAndCash = secondaryPrice != null
        ).getOrDefault()
        val bannerTitle = bannerDetail?.first
        val hideTaxesAndFeesAccessibilityRole =
            !mandatoryFeeTooltipFFEnabled || mandatoryFeeDescription.isEmpty()
        val showMandatoryFeesLabel = mandatoryFeeDescription.isNotEmpty()
        val mandatoryFeesLabelClickable = mandatoryFeeTooltipFFEnabled
        val roomContentDescription = mutableListOf<String>().apply {
            bannerTitle?.let { add(it) }
            roomTypeDescription?.let { add(it) }
            primaryPrice?.let { add(it.toString()) }
            primaryCurrency?.let { add(it) }
            secondaryPrice?.let { add(it.toString()) }
            secondaryCurrency?.let { add(it) }
            alternatePrice?.let { add(it.toString()) }
            alternateCurrency?.let { add(it) }
            if (includeTaxesAndFees) {
                add(contentResolver.getString(R.string.FULL_PRICE_DISPLAY_LABEL))
            }
            add(mandatoryFeeDescription)
        }.joinToString()
        val roomDetailsContentDescription = contentResolver.getString(
            R.string.ROOM_DETAILS_HEADER
        ) + ", " + roomTypeDescription
        val viewRatesContentDescription = contentResolver.getString(
            R.string.ROOM_LIST_VIEW_RATES
        ) + ", " + roomTypeDescription

        // update view with pricing
        val tileItem = this@RoomRateTileItem
        updateState {
            copy(
                shouldDisplayFullPrice = includeTaxesAndFees,
                primaryPrice = tileItem.primaryPrice,
                primaryCurrencySymbol = tileItem.primaryCurrencySymbol,
                primaryCurrency = tileItem.primaryCurrency,
                secondaryPrice = tileItem.secondaryPrice,
                secondaryCurrency = tileItem.secondaryCurrency,
                alternatePrice = tileItem.alternatePrice,
                alternateCurrencySymbol = tileItem.alternateCurrencySymbol,
                alternateCurrency = tileItem.alternateCurrency,
                mandatoryFeeDescription = mandatoryFeeDescription,
                bannerTitle = bannerDetail?.first,
                bannerIconResId = bannerDetail?.second,
                roomContentDescription = roomContentDescription,
                taxesAndFeesContentDescription = createTaxesAndFeesContentDescription(
                    mandatoryFeeDescription
                ),
                roomDetailsButtonContentDescription = roomDetailsContentDescription,
                viewRatesButtonContentDescription = viewRatesContentDescription,
                hideTaxesAndFeesAccessibilityRole = hideTaxesAndFeesAccessibilityRole,
                showMandatoryFeesLabel = showMandatoryFeesLabel,
                mandatoryFeesLabelClickable = mandatoryFeesLabelClickable
            )
        }
    }

    private fun createTaxesAndFeesContentDescription(mandatoryFeeDescription: String) =
        if (mandatoryFeeTooltipFFEnabled && mandatoryFeeDescription.isNotEmpty()) {
            "$mandatoryFeeDescription, ${
                contentResolver.getString(
                    R.string.MANDATORY_FEE_DETAILS
                )
            }"
        } else {
            null
        }

    /**
     * To reduce load latency, load room photos for each room's
     * photo carousel after the room data is loaded.
     */
    private suspend fun updateRoomPhotos() {
        propertyRepository.getMedia(
            bookingFlow.first().search.area.property?.propertyCode.orEmpty()
        ).observeProperty()
            .filterTerminalValues().first().value()?.let { photos ->
                currentState.roomTypeIds.forEach { roomType ->
                    val matchedPhotos = photos.findImagesByRoomType(roomType)

                    val items = matchedPhotos.mapIndexed { position, model ->
                        RoomRateUtils.imageToGalleryComposeTile(
                            model,
                            position,
                            matchedPhotos.size,
                            areNoItemsFocusable = true
                        )
                    }

                    updateState {
                        copy(
                            galleryTileItems = items.ifEmpty {
                                listOf(
                                    RoomGalleryTileComposeItem("")
                                )
                            }
                        )
                    }
                }
            }
    }

    private fun getMandatoryFeeDescription(isFullPrice: Boolean, isPointsAndCash: Boolean) = when {
        isFullPrice || (isPointsRoom && !isPointsAndCash) -> null
        else -> mandatoryFeeLabel
    }

    /**
     * Function to get banner details for room types
     *
     * Returns a special rate message when there is offer or special rate available for the room type,
     * or limitedRoomsMessage when actualRoomsAvailable is less than 3.
     *
     * Per Business Rules we don't show limit room message for luxury brands
     */
    private fun getBannerDetail(): Pair<String, Int?>? {
        // All the roomModel in the list has the same actualRoomsAvailable count as the roomModels in
        // the list are different rateTypes of each room type
        val limitedRoomsMessage: String? = when {
            isLuxuryHotel -> null // don't show any message for lux brands
            else -> {
                roomModels.firstOrNull {
                    it.actualRoomsAvailable.isGreaterThan(0) == true
                }?.let { roomModel ->
                    roomModel.getLimitedRoomCount()?.let {
                        contentResolver.getQuantityString(R.plurals.ROOMS_AVAILABILITY_TEXT_PLURAL, it, it)
                    }
                }
            }
        }

        val showSpecialRateBanner: Boolean = roomModels.any {
            RateTypeCode.isSpecialCategory(
                it.rateCategoryCode
            )
        }

        return when {
            showSpecialRateBanner -> Pair(
                first = contentResolver.getString(
                    R.string.ROOM_LIST_SPECIAL_RATE_AVAILABLE_TITLE
                ),
                second = R.drawable.ic_tag_10
            )

            limitedRoomsMessage != null -> Pair(limitedRoomsMessage, null)
            else -> null
        }
    }

    /**
     * Returns the lowest cash rate available for display on UI as the primary rate
     *
     * @param combinedRate when true, means this the cash part of a rate containing cash&points
     * @param includeTaxesAndFees when true, will include the T&F amount in the cash rate returned
     * @param standardOnly when true, will only return the lowest standard cash rate
     */
    private suspend fun getCashRate(
        combinedRate: Boolean,
        includeTaxesAndFees: Boolean,
        standardOnly: Boolean
    ): RatePrice? {
        val booking = bookingFlow.first()
        val cashRate = when {
            combinedRate && includeTaxesAndFees -> roomTypeLowestRate.lowestCombinedFullCashPrice
            combinedRate && !includeTaxesAndFees -> roomTypeLowestRate.lowestCombinedBaseCashPrice
            standardOnly && includeTaxesAndFees -> roomTypeLowestRate.fullCashStandardPriceRate
            standardOnly && !includeTaxesAndFees -> roomTypeLowestRate.baseCashStandardPriceRate
            includeTaxesAndFees -> roomTypeLowestRate.fullCashPriceRate
            else -> roomTypeLowestRate.baseCashPriceRate
        }
        return cashRate?.let {
            exchangeRateRepository.convertRatePrice(it, booking.search.currencyCode)
        }
    }

    /**
     * @return Numeric amount of the cash price (ex. "20.00")
     */
    private suspend fun getCashPrice(
        includeTaxesAndFees: Boolean,
        cashRate: RatePrice?,
        isPoints: Boolean
    ): Double? {
        val booking = bookingFlow.first()

        var price: Double? = cashRate?.originValue
        when {
            isPoints -> cashRate?.originValue
            includeTaxesAndFees -> price = booking.search.getAveragePerNightPerRoom(
                cashRate?.originValue
            )

            mandatoryFeeLabel != null -> price = cashRate?.originValue?.plus(
                roomTypeLowestRate.dailyMandatoryFeeRate?.originValue.getOrDefault()
            )
        }

        return price?.zeroOrNegativeToNull()
    }
}

interface RoomRateTileActions : GenericItemActionCallback {
    fun onRoomSelected(roomType: RoomTypeLowestRate)
    fun onRoomDetailsSelected(roomModel: RoomProductModel?)
    fun onRateDetailsSelected(roomType: RoomTypeLowestRate)
    fun onMandatoryFeesDetailsSelected()
}

data class RoomRateTileItemState(
    val shouldDisplayFullPrice: Boolean = false,
    /**
     * The primary price displayed on the card, which could be either cash or points.
     */
    val primaryPrice: Double? = null,
    /**
     * Currency symbol to display for the [primaryPrice].
     */
    val primaryCurrencySymbol: String? = null,
    /**
     * Currency label to display for the [primaryPrice].
     */
    val primaryCurrency: String? = null,
    /**
     * An optional secondary price to display below the [primaryPrice]. This is used
     * in combined rate scenarios, when we show a points + cash rate (cash being secondary).
     */
    val secondaryPrice: Double? = null,
    /**
     * Currency label to display for the [secondaryPrice].
     */
    val secondaryCurrency: String? = null,
    /**
     * An alternate, but not additive price to show in a smaller display below the [primaryPrice].
     * This is used in a points-only rate scenario to show the equivalent cash rate.
     */
    val alternatePrice: Double? = null,
    /**
     * Currency symbol to display for the [alternatePrice].
     */
    val alternateCurrencySymbol: String? = null,
    /**
     * Currency label to display for the [alternatePrice]. Usually a 3 digit-code (ex. "USD")
     */
    val alternateCurrency: String? = null,
    val mandatoryFeeDescription: String? = null,
    val roomTypeDescription: String? = null,
    val roomContentDescription: String? = null,
    val roomDetailsButtonContentDescription: String? = null,
    val viewRatesButtonContentDescription: String? = null,
    val bannerTitle: String? = null,
    @DrawableRes val bannerIconResId: Int? = null,
    val mandatoryFeeTooltipFFEnabled: Boolean = false,
    val taxesAndFeesContentDescription: String? = null,
    val hideTaxesAndFeesAccessibilityRole: Boolean = false,
    val showMandatoryFeeClickableView: Boolean = false,
    val roomTypeIds: List<String>,
    val showMandatoryFeesLabel: Boolean = false,
    val mandatoryFeesLabelClickable: Boolean = false,
    val galleryTileItems: List<RoomGalleryTileComposeItem> = emptyList()
) {
    fun getFormattedRate(formatPattern: String, rate: Double?, currencySymbol: String?): String {
        return rate?.let {
            "${currencySymbol.orEmpty()}${DecimalFormat(formatPattern).format(rate.toInt())}"
        }.orEmpty()
    }

    fun getFormattedSecondaryRate(formatPattern: String, rate: Double?): String {
        return rate?.let {
            "+${DecimalFormat(formatPattern).format(rate.toInt())}"
        }.orEmpty()
    }
}
