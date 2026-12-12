package com.marriott.mrt.v10.features.booking.sub_features.room_list.view.adapter_items

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.isGreaterThan
import com.marriott.mrt.core.extensions.zeroOrNegativeToNull
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.booking.GrandTotalLabelParts
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.core.persistence.models.room_product.RoomProductModel
import com.marriott.mrt.v10.core.persistence.models.rooms_rates.RoomTypeLowestRate
import com.marriott.mrt.v10.core.repositories.exchange_rate.convertRatePrice
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.booking.common.CurrencyUtils
import com.marriott.mrt.v10.features.booking.common.RateTypeCode
import com.marriott.mrt.v10.features.booking.common.RoomRateUtils
import com.marriott.mrt.v10.features.booking.sub_features.room_list.view.RoomListCardTile
import com.marriott.mrt.v10.features.booking.sub_features.room_list.view_model.LegacyRoomListViewModel
import com.marriott.mrt.v10.features.booking.sub_features.room_list.view_model.RoomListDependencyProvider
import com.marriott.mrt.v10.features.booking.sub_features.room_list.view_model.RoomListIntent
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
 */
data class RoomTileItem(
    private val mandatoryFeeLabel: String?,
    val roomTypeLowestRate: RoomTypeLowestRate,
    private val mandatoryFeeTooltipFFEnabled: Boolean,
    private val isLuxuryHotel: Boolean,
) : RoomListComposeItem {

    private lateinit var dependencies: RoomListDependencyProvider

    private val roomModels = roomTypeLowestRate.roomProducts

    val roomModel = roomModels.firstOrNull()

    val roomTypeDescription = roomModels.firstOrNull()?.roomDescription

    private val isPointsRoom = roomModels.firstOrNull(RoomProductModel::isPointsRoom) != null
    private val hasOffer = roomTypeLowestRate.hasOffer

    private val contentResolver
        get() = dependencies.contentResolver

    /**
     * Values to hold pricing info that will eventually be applied to the [RoomTileItemState].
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

    /**
     * Show the total price if it has cash rate.
     */
    private var hasCashRate: Boolean = false

    var viewState by mutableStateOf(
        RoomTileItemState(
            roomTypeIds = roomModels.map(RoomProductModel::roomTypeId),
            mandatoryFeeTooltipFFEnabled = mandatoryFeeTooltipFFEnabled,
            hasOffer = hasOffer
        )
    )

    @Composable
    override fun Content(processIntent: (RoomListIntent) -> Unit) {
        ContentInternal(processIntent)
    }

    @Composable
    private fun ContentInternal(
        processIntent: (RoomListIntent) -> Unit,
        viewModel: LegacyRoomListViewModel = viewModel(),
    ) {
        dependencies = viewModel

        SyncRoomTileViewState(viewModel)

        RoomListCardTile(
            item = this,
            processIntent = processIntent,
        )
    }

    /** Syncs pricing, bottom banner, and room photos into [viewState] from booking and list state. */
    @Composable
    private fun SyncRoomTileViewState(viewModel: LegacyRoomListViewModel) {
        val bookingModel = dependencies.bookingRepository.booking().collectAsState(null).value
        val isShowingOfferOnlyRooms = viewModel.viewState.collectAsState().value.isShowingOfferOnlyRooms
        if (bookingModel != null) {
            LaunchedEffect(bookingModel, isShowingOfferOnlyRooms, this@RoomTileItem) {
                buildPricingCompose(
                    booking = bookingModel,
                    isShowingOfferOnlyRooms = isShowingOfferOnlyRooms,
                )
            }

            val propertyCode = bookingModel.search.area.property?.propertyCode.orEmpty()
            LaunchedEffect(propertyCode) {
                updateRoomPhotos(propertyCode)
            }
        }
    }

    override fun key(index: Int): Any {
        return roomTypeLowestRate.hashCode()
    }

    private suspend fun buildPricingCompose(
        booking: BookingModel,
        isShowingOfferOnlyRooms: Boolean,
    ) {
        val includeTaxesAndFees = booking.search.includeTaxesAndFees
        val showStandardCashOnly = booking.roomRate.highlightStandardRates

        when {
            roomTypeLowestRate.lowestPoints != null -> {
                setPointsPricing(
                    includeTaxesAndFees = includeTaxesAndFees,
                    showOnlyStandardCash = showStandardCashOnly,
                    booking = booking,
                )
            }

            roomTypeLowestRate.lowestCombinedBaseCashPrice != null -> {
                // prefer cash over combined in this view, if available
                if (roomTypeLowestRate.baseCashPriceRate != null) {
                    setCashPricing(
                        includeTaxesAndFees = includeTaxesAndFees,
                        showOnlyStandardCash = showStandardCashOnly,
                        booking = booking,
                    )
                } else {
                    setCombinedPricing(
                        includeTaxesAndFees = includeTaxesAndFees,
                        booking = booking,
                    )
                }
            }

            else -> { // cash only rate
                setCashPricing(
                    includeTaxesAndFees = includeTaxesAndFees,
                    showOnlyStandardCash = showStandardCashOnly,
                    booking = booking,
                )
            }
        }

        displayPricing(
            includeTaxesAndFees = includeTaxesAndFees,
            bannerDetail = getBannerDetail(),
            booking = booking,
            isShowingOfferOnlyRooms = isShowingOfferOnlyRooms,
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
        showOnlyStandardCash: Boolean,
        booking: BookingModel,
    ) {
        val cashRate = getCashRate(
            combinedRate = false,
            includeTaxesAndFees = includeTaxesAndFees,
            standardOnly = showOnlyStandardCash,
            booking = booking,
        )
        val cashPrice = getCashPrice(
            includeTaxesAndFees = includeTaxesAndFees,
            cashRate = cashRate,
            isPoints = false,
            booking = booking,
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
                isMultiRoom = booking.isMultiRoom()
            )
        }
        hasCashRate = true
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
        showOnlyStandardCash: Boolean,
        booking: BookingModel,
    ) {
        val cashRate = getCashRate(
            combinedRate = false,
            includeTaxesAndFees = includeTaxesAndFees,
            standardOnly = showOnlyStandardCash,
            booking = booking,
        )
        val pointsRate = roomTypeLowestRate.lowestPoints

        // set up points
        primaryPrice = pointsRate?.points?.toDouble()
        primaryCurrency = contentResolver.getString(R.string.POINTS_STAY)

        // show the alternative cash price (not a points rate)
        alternatePrice = getCashPrice(
            includeTaxesAndFees = includeTaxesAndFees,
            cashRate = cashRate,
            isPoints = false,
            booking = booking,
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
                isMultiRoom = booking.isMultiRoom()
            )
        }
        hasCashRate = cashRate != null
    }

    /**
     * Sets the combined price of cash + points.
     */
    private suspend fun setCombinedPricing(
        includeTaxesAndFees: Boolean,
        booking: BookingModel,
    ) {
        val cashRate = getCashRate(
            combinedRate = true,
            includeTaxesAndFees = includeTaxesAndFees,
            standardOnly = false,
            booking = booking,
        )
        val cashPrice = getCashPrice(
            includeTaxesAndFees = includeTaxesAndFees,
            cashRate = cashRate,
            isPoints = true,
            booking = booking,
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
        hasCashRate = false
    }

    /**
     * Updates the view state with banner detail, pricing & fees information.
     */
    private suspend fun displayPricing(
        includeTaxesAndFees: Boolean,
        bannerDetail: Pair<String, Int?>?,
        booking: BookingModel,
        isShowingOfferOnlyRooms: Boolean,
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
        // only display the cash grand total for cash-only (multi-room / multi-night) stays
        val grandTotalParts = getCashGrandTotalLabelParts(
            includeTaxesAndFees = includeTaxesAndFees,
            booking
        )
        val roomContentDescription = buildRoomContentDescription(
            bannerTitle = bannerTitle,
            includeTaxesAndFees = includeTaxesAndFees,
            mandatoryFeeDescription = mandatoryFeeDescription
        )
        val roomDetailsContentDescription = contentResolver.getString(
            R.string.ROOM_DETAILS_HEADER
        ) + ", " + roomTypeDescription
        val viewRatesContentDescription = contentResolver.getString(
            R.string.ROOM_LIST_VIEW_RATES
        ) + ", " + roomTypeDescription

        // update view with pricing
        val tileItem = this@RoomTileItem
        viewState = viewState.copy(
            shouldDisplayFullPrice = includeTaxesAndFees,
            primaryPrice = tileItem.primaryPrice,
            primaryCurrencySymbol = tileItem.primaryCurrencySymbol,
            primaryCurrency = tileItem.primaryCurrency,
            secondaryPrice = tileItem.secondaryPrice,
            secondaryCurrency = tileItem.secondaryCurrency,
            alternatePrice = tileItem.alternatePrice,
            alternateCurrencySymbol = tileItem.alternateCurrencySymbol,
            alternateCurrency = tileItem.alternateCurrency,
            grandTotalLabelPart = grandTotalParts?.labelPart,
            grandTotalPricePart = grandTotalParts?.pricePart,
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
            mandatoryFeesLabelClickable = mandatoryFeesLabelClickable,
            bottomBannerLabel = getBottomBannerLabel(
                booking = booking,
                isShowingOfferOnlyRooms = isShowingOfferOnlyRooms,
            )
        ).hidePointsIfOfferOnly(isShowingOfferOnlyRooms)
    }

    private fun buildRoomContentDescription(
        bannerTitle: String?,
        includeTaxesAndFees: Boolean,
        mandatoryFeeDescription: String
    ): String = mutableListOf<String>().apply {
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

    private suspend fun getCashGrandTotalLabelParts(
        includeTaxesAndFees: Boolean,
        booking: BookingModel
    ): GrandTotalLabelParts? {
        val search = booking.search
        val numberOfNights = search.getNumberOfStayNights()
        val numberOfRooms = search.numberOfRooms
        val currencyCode = search.currencyCode
        val highlightStandardRates = booking.roomRate.highlightStandardRates

        val isMultiNight = numberOfNights > 1
        val isMultiRoom = numberOfRooms > 1
        val displayGrandTotal = (isMultiNight || isMultiRoom) && hasCashRate
        val grandTotal = roomTypeLowestRate.getCashGrandTotal(
            highlightStandardRates = highlightStandardRates,
            includeTaxesAndFees = includeTaxesAndFees
        )
        return if (displayGrandTotal) {
            dependencies.roomRateUtils.generateGrandTotalLabelParts(
                includeTaxesAndFees = includeTaxesAndFees,
                numberOfNights = numberOfNights,
                numberOfRooms = numberOfRooms,
                cashGrandTotal = grandTotal,
                currencyCode = currencyCode
            )?.let { (label, price) -> GrandTotalLabelParts(label, price) }
        } else {
            null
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
    private suspend fun updateRoomPhotos(propertyCode: String) {
        dependencies.propertyRepository.getMedia(
            propertyCode = propertyCode
        ).observeProperty()
            .filterTerminalValues().first().value()?.let { photos ->
                viewState.roomTypeIds.forEach { _ ->
                    val matchedPhotos = photos.findImagesByRoomType(
                        roomTypeId = roomTypeLowestRate.roomTypeId.orEmpty()
                    )

                    val items = matchedPhotos.mapIndexed { position, model ->
                        RoomRateUtils.imageToGalleryComposeTile(
                            imageModel = model,
                            position = position,
                            totalImageCount = matchedPhotos.size,
                            areNoItemsFocusable = true,
                        )
                    }

                    viewState = viewState.copy(
                        galleryTileItems = items.ifEmpty {
                            listOf(
                                RoomGalleryTileComposeItem("")
                            )
                        }
                    )
                }
            }
    }

    private fun getMandatoryFeeDescription(isFullPrice: Boolean, isPointsAndCash: Boolean) = when {
        isFullPrice || (isPointsRoom && !isPointsAndCash) -> null
        else -> mandatoryFeeLabel
    }

    @SuppressWarnings("ReturnCount")
    private fun getBottomBannerLabel(
        booking: BookingModel,
        isShowingOfferOnlyRooms: Boolean,
    ): String? {
        if (isShowingOfferOnlyRooms) {
            val offerTitle = booking.search.area.offer?.title?.takeIf { it.isNotBlank() } ?: return null
            return contentResolver.getString(
                RateTypeCode.singleSpecialRateLabelRes(offerTitle),
                offerTitle,
            )
        }

        val specialRateCodes = roomModels
            .mapNotNull { it.rateCategoryCode }
            .filter { RateTypeCode.isSpecialCategory(it) }
            .distinct()
        if (specialRateCodes.isEmpty()) return null
        val specialRateNames = specialRateCodes.mapNotNull { code ->
            val rateNameCode = booking.search.rateNameCodes
                .find { it.second.equals(code, ignoreCase = true) }
            rateNameCode?.first
                ?.let { RateTypeCode.stripTrailingClusterCode(it, rateNameCode.second) }
                ?: booking.search.area.offer
                    ?.takeIf { it.clusterCode.equals(code, ignoreCase = true) }
                    ?.title
        }
        return when (specialRateNames.size) {
            0 -> null
            1 -> contentResolver.getString(
                RateTypeCode.singleSpecialRateLabelRes(specialRateNames[0]),
                specialRateNames[0]
            )

            else -> contentResolver.getString(
                R.string.ROOM_TILE_BOTTOM_BANNER_MULTI_SPECIAL_RATES_LABEL,
                specialRateNames.size.toString()
            )
        }
    }

    /**
     * Function to get banner details for room types
     *
     * Returns a limitedRoomsMessage when actualRoomsAvailable is less than 3.
     *
     * Removed the special rate message as per CNAPP-4228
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

        return when {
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
        standardOnly: Boolean,
        booking: BookingModel,
    ): RatePrice? {
        val roomTypeLR = roomTypeLowestRate
        val cashRate = when {
            combinedRate && includeTaxesAndFees -> roomTypeLR.lowestCombinedFullCashPrice
            combinedRate && !includeTaxesAndFees -> roomTypeLR.lowestCombinedBaseCashPrice
            standardOnly && includeTaxesAndFees -> roomTypeLR.fullCashStandardPriceRate
            standardOnly && !includeTaxesAndFees -> roomTypeLR.baseCashStandardPriceRate
            includeTaxesAndFees -> if (hasOffer) roomTypeLR.fullCashOfferPriceRate else roomTypeLR.fullCashPriceRate
            else -> if (hasOffer) roomTypeLR.baseCashOfferPriceRate else roomTypeLR.baseCashPriceRate
        }
        return cashRate?.let {
            dependencies.exchangeRateRepository.convertRatePrice(it, booking.search.currencyCode)
        }
    }

    /**
     * @return Numeric amount of the cash price (ex. "20.00")
     */
    private fun getCashPrice(
        includeTaxesAndFees: Boolean,
        cashRate: RatePrice?,
        isPoints: Boolean,
        booking: BookingModel,
    ): Double? {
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

data class RoomTileItemState(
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
    val grandTotalLabelPart: String? = null,
    val grandTotalPricePart: String? = null,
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
    val galleryTileItems: List<RoomGalleryTileComposeItem> = emptyList(),
    val hasOffer: Boolean = false,
    val bottomBannerLabel: String? = null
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

    fun hidePointsIfOfferOnly(isShowingOfferOnlyRooms: Boolean): RoomTileItemState {
        if (!isShowingOfferOnlyRooms) return this
        val useAlternateAsPrimary = alternatePrice != null
        return copy(
            primaryPrice = if (useAlternateAsPrimary) alternatePrice else primaryPrice,
            primaryCurrencySymbol = if (useAlternateAsPrimary) {
                alternateCurrencySymbol
            } else {
                primaryCurrencySymbol
            },
            primaryCurrency = if (useAlternateAsPrimary) alternateCurrency else primaryCurrency,
            secondaryPrice = null,
            secondaryCurrency = null,
            alternatePrice = null,
            alternateCurrencySymbol = null,
            alternateCurrency = null,
        )
    }
}
