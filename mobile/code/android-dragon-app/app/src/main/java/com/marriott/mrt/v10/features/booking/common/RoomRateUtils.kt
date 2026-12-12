package com.marriott.mrt.v10.features.booking.common

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelRoomRateRestrictedType
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.extensions.isGreaterThan
import com.marriott.mrt.core.extensions.isGreaterThanOrEqual
import com.marriott.mrt.core.extensions.plus
import com.marriott.mrt.core.extensions.zeroOrNegativeToNull
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.booking.GrandTotalLabelParts
import com.marriott.mrt.v10.core.persistence.models.booking.PriceData
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.filter.CurrencyType
import com.marriott.mrt.v10.core.persistence.models.reservation.NonRoomProduct
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.core.persistence.models.room_product.QualifiedRateRestriction
import com.marriott.mrt.v10.core.persistence.models.room_product.RateProduct
import com.marriott.mrt.v10.core.persistence.models.room_product.RateTypeEnum
import com.marriott.mrt.v10.core.persistence.models.search.SearchModel
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.exchange_rate.ExchangeRateRepository
import com.marriott.mrt.v10.core.repositories.exchange_rate.convertRatePrice
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.products.ProductsRepository
import com.marriott.mrt.v10.core.repositories.products.observeProducts
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.DateUtils
import com.marriott.mrt.v10.core.util.DateUtils.calculateNumberOfNights
import com.marriott.mrt.v10.core.util.NumberAbbreviationUtils.abbreviateNumber
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.booking.sub_features.mandatory_fees.MandatoryFeesUtils
import com.marriott.mrt.v10.model.property.ImageModel
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.RoomGalleryTileActions
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.RoomGalleryTileComposeItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.RoomGalleryTileItem
import kotlinx.coroutines.flow.first
import java.text.DecimalFormat
import java.util.Date
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomRateUtils @Inject constructor(
        private val bookingRepository: BookingRepository,
        private val productsRepository: ProductsRepository,
        private val exchangeRateRepository: ExchangeRateRepository,
        private val propertyRepository: PropertyRepository,
        private val userRepository: UserRepository,
        private val reservationUtils: ReservationUtils,
        private val mandatoryFeesUtils: MandatoryFeesUtils,
        private val authManager: AuthManager,
        private val contentResolver: MRTContentResolver,
        private val dateResolver: MRTDateResolver,
        private val featureFlagRepository: FeatureFlagRepository,
) {

    private val decimalFormatter by lazy {
        DecimalFormat(contentResolver.getString(R.string.DECIMAL_FORMAT_BIG_NUMBERS))
    }

    companion object {
        /**
         * Utility function for mapping image model to booking gallery tile item.
         */
        fun imageToGalleryTile(
                imageModel: ImageModel,
                position: Int,
                totalImageCount: Int,
                propertyCode: String? = null,
                roomTypeId: String? = null,
                contentResolver: MRTContentResolver,
                action: RoomGalleryTileActions,
                areNoItemsFocusable: Boolean = false
        ) = RoomGalleryTileItem(
                imageURL = imageModel.imageUrl,
                altText = imageModel.alternateText,
                title = imageModel.title,
                propertyCode = propertyCode,
                imageCaption = imageModel.caption,
                roomType = roomTypeId,
                recyclerPosition = position,
                action = action,
                areNoItemsFocusable = areNoItemsFocusable,
                listSize = totalImageCount,
                contentResolver = contentResolver
        )

        /**
         * Utility function for mapping image model to booking gallery tile item.
         */
        fun imageToGalleryComposeTile(
            imageModel: ImageModel,
            position: Int,
            totalImageCount: Int,
            propertyCode: String? = null,
            roomTypeId: String? = null,
            areNoItemsFocusable: Boolean = false
        ) = RoomGalleryTileComposeItem(
            imageURL = imageModel.imageUrl,
            altText = imageModel.alternateText,
            title = imageModel.title,
            propertyCode = propertyCode,
            imageCaption = imageModel.caption,
            roomType = roomTypeId,
            recyclerPosition = position,
            areNoItemsFocusable = areNoItemsFocusable,
            listSize = totalImageCount,
        )
    }

    /**
     * Formats & maps the RateProduct data to PriceData for displaying.
     *
     * @param abbreviateNumber - will abbreviate the points rate if needed (for rate details CTA)
     * @return PriceData
     */
    suspend fun getPriceData(
            rateProduct: RateProduct,
            mandatoryFeeLabel: String?,
            abbreviateNumber: Boolean = false,
            isShowGrandTotal: Boolean = false,
    ): PriceData {
        val booking = bookingRepository.booking().first()
        val currencyCode = booking.search.currencyCode
        return when (rateProduct.rateType) {
            RateTypeEnum.POINTS_ONLY -> buildPointsOnlyPriceData(rateProduct, abbreviateNumber)
            RateTypeEnum.MIXED_CASH_AND_POINTS, RateTypeEnum.POINTS_WITH_CASH_UPGRADE ->
                buildMixedPriceData(rateProduct, currencyCode, abbreviateNumber)
            else -> buildCashOnlyPriceData(
                rateProduct = rateProduct,
                mandatoryFeeLabel = mandatoryFeeLabel,
                booking = booking,
                currencyCode = currencyCode,
                isShowGrandTotal = isShowGrandTotal,
            )
        }
    }

    private fun buildPointsOnlyPriceData(
        rateProduct: RateProduct,
        abbreviateNumber: Boolean,
    ): PriceData {
        val basePrice = if (abbreviateNumber) {
            contentResolver.abbreviateNumber(
                rateProduct.pointsRate?.grandTotalPointsRate?.points?.toString()
            ).orEmpty()
        } else {
            decimalFormatter.format(
                rateProduct.pointsRate?.grandTotalPointsRate?.points?.toDouble().getOrDefault()
            )
        }
        val priceLabel = contentResolver.getString(R.string.POINTS_STAY_SHORT)
        return PriceData(
            basePrice = basePrice,
            fullPrice = null,
            secondaryRate = null,
            rateLabel = priceLabel,
            primaryRateLabel = priceLabel,
            secondaryRateLabel = null,
            grandTotal = null,
            grandTotalExclTax = null,
        )
    }

    private suspend fun buildMixedPriceData(
        rateProduct: RateProduct,
        currencyCode: CurrencyType?,
        abbreviateNumber: Boolean,
    ): PriceData {
        val convertedBasePrice = convertRate(rateProduct.mixedRate?.avgNightlyRate, currencyCode)
        val convertedFullPrice = convertRate(rateProduct.mixedRate?.grandTotalRate, currencyCode)
        val currencySymbol = convertedBasePrice?.originCurrency?.let { CurrencyUtils.getCurrencySymbol(it) }
        val formattedFullPrice = decimalFormatter.format(convertedFullPrice?.originValue.getOrDefault().toInt())
        val formattedBasePrice = decimalFormatter.format(convertedBasePrice?.originValue.getOrDefault().toInt())
        val primaryRateLabel = convertedBasePrice?.originCurrency
        val secondaryRateLabel = contentResolver.getString(R.string.POINTS_STAY_SHORT)
        val secondaryPrice = if (abbreviateNumber) {
            "+ ${contentResolver.abbreviateNumber(
                rateProduct.mixedRate?.grandTotalPointsRate?.points?.toString()
            ).orEmpty()}"
        } else {
            "+ ${decimalFormatter.format(
                rateProduct.mixedRate?.grandTotalPointsRate?.points?.toDouble().getOrDefault()
            )}"
        }
        return PriceData(
            basePrice = "${currencySymbol.orEmpty()}$formattedBasePrice",
            fullPrice = "${currencySymbol.orEmpty()}$formattedFullPrice",
            secondaryRate = secondaryPrice,
            rateLabel = "$primaryRateLabel + $secondaryRateLabel",
            primaryRateLabel = primaryRateLabel,
            secondaryRateLabel = secondaryRateLabel,
            grandTotal = null,
            grandTotalExclTax = null,
        )
    }

    private suspend fun buildCashOnlyPriceData(
        rateProduct: RateProduct,
        mandatoryFeeLabel: String?,
        booking: BookingModel,
        currencyCode: CurrencyType?,
        isShowGrandTotal: Boolean,
    ): PriceData {
        val mandatoryFeeAmount = mandatoryFeeLabel?.let {
            convertRate(rateProduct.taxesFeesRate.dailyMandatoryFees, currencyCode)?.originValue
        }
        val convertedFullPrice = convertRate(rateProduct.cashRate?.grandTotalRate, currencyCode)
        val convertedBasePrice = convertRate(rateProduct.cashRate?.avgNightlyRate, currencyCode)
        val convertedCurrencyCode = convertedFullPrice?.originCurrency
        val currencySymbol = convertedCurrencyCode?.let { CurrencyUtils.getCurrencySymbol(it) }
        val formatResId = if (booking.isMultiRoom()) {
            R.string.CURRENCY_PER_ROOM_PER_NIGHT
        } else {
            R.string.CURRENCY_PER_NIGHT_SHORT
        }
        val formattedFullPrice = decimalFormatter.format(
            convertedFullPrice?.originValue?.getAveragePerNightPerRoom().getOrDefault().toInt()
        )
        val formattedBasePrice = decimalFormatter.format(
            convertedBasePrice?.originValue.plus(mandatoryFeeAmount).toInt()
        )
        val (grandTotal, grandTotalExclTax) = if (isShowGrandTotal) {
            buildGrandTotalLabels(booking, rateProduct, currencyCode)
        } else {
            Pair(null, null)
        }
        return PriceData(
            basePrice = "${currencySymbol.orEmpty()}$formattedBasePrice",
            fullPrice = "${currencySymbol.orEmpty()}$formattedFullPrice",
            secondaryRate = null,
            rateLabel = contentResolver.getString(
                formatResId,
                convertedBasePrice?.originCurrency.orEmpty()
            ),
            primaryRateLabel = convertedCurrencyCode,
            secondaryRateLabel = null,
            grandTotal = grandTotal,
            grandTotalExclTax = grandTotalExclTax,
        )
    }

    private suspend fun buildGrandTotalLabels(
        booking: BookingModel,
        rateProduct: RateProduct,
        currencyCode: CurrencyType?,
    ): Pair<GrandTotalLabelParts?, GrandTotalLabelParts?> {
        val search = booking.search
        val nights = search.getNumberOfStayNights()
        val rooms = search.numberOfRooms
        val cashRate = rateProduct.cashRate
        return Pair(
            generateGrandTotalLabelParts(
                includeTaxesAndFees = true,
                numberOfNights = nights,
                numberOfRooms = rooms,
                cashGrandTotal = cashRate?.grandTotalRate,
                currencyCode = currencyCode
            )?.toGrandTotalLabelParts(),
            generateGrandTotalLabelParts(
                includeTaxesAndFees = false,
                numberOfNights = nights,
                numberOfRooms = rooms,
                cashGrandTotal = cashRate?.grandTotalExclTaxRate,
                currencyCode = currencyCode
            )?.toGrandTotalLabelParts(),
        )
    }

    private fun Pair<String, String>.toGrandTotalLabelParts() =
        GrandTotalLabelParts(labelPart = first, pricePart = second)

    /**
     * Gets the string to display taxes and fees, mandatory fees, or if none exists null
     */
    fun getPriceIncludesLabel(
            isFullPrice: Boolean,
            isPointsRate: Boolean,
            secondaryRate: String?,
            mandatoryFeeLabel: String?
    ) = when {
        isPointsRate && secondaryRate == null -> null
        isFullPrice -> contentResolver.getString(R.string.TAX_FEE_INCLUDED_IN_PRICE)
        else -> mandatoryFeeLabel
    }

    /**
     * Get the selected rate based on whether the Taxes and fees are selected (isFullPrice)
     */
    fun getSelectedRate(isFullPrice: Boolean, fullPrice: String?, basePrice: String?): String? {
        return if (isFullPrice && fullPrice != null) {
            fullPrice
        } else {
            basePrice
        }
    }

    /**
     * Get common events when the user selects a rate either on the rate card
     * on the Rate List screen or the Select buttton on the
     * bottom of the Rate Details Screen
     *
     * @param isMemberRate - rate is a member only rate
     * @param isPoints - is a points search
     * @param pointsRate - points rate (if available)
     * @return [RateNavEvent] enum
     */
    suspend fun getOnRateSelectedNavEvent(
            isMemberRate: Boolean,
            isPoints: Boolean,
            pointsRate: Int?,
            nonRoomProducts: List<NonRoomProduct>,
            qualifiedRateRestriction: QualifiedRateRestriction?,
    ): RateNavEvent {
        val isAuthenticated = !authManager.customerId.isNullOrEmpty()
        val hasFNAs = userRepository.rewards.observeUser().filterTerminalValues().first().value()
            ?.certificates?.details?.size.isGreaterThan(0) == true
        val nonRoomProductEnabled = featureFlagRepository.isFlagEnabled(FeatureFlagEntry.ROOM_RATE_NON_ROOM_PRODUCTS)
        val qrvAssociateRateEnabled =
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_QRV_ASSOCIATE_RATE_FEATURE)
        val corporateRateEnabled = featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_QRV_CORPORATE_RATE_FEATURE)

        val isQrvExploreRate = qrvAssociateRateEnabled && qualifiedRateRestriction?.restrictedRateType == HotelRoomRateRestrictedType.EXPLORE
        val isQrvCorporateRate = corporateRateEnabled && qualifiedRateRestriction?.restrictedRateType == HotelRoomRateRestrictedType.CORPORATE
        val needsQrvAuthorization = qualifiedRateRestriction?.needsQrvAuth() == true

        return when {
            (isQrvExploreRate || isQrvCorporateRate) && !isAuthenticated -> RateNavEvent.NAVIGATE_TO_QRV_MEMBER_RATE
            isQrvExploreRate && needsQrvAuthorization -> RateNavEvent.NAVIGATE_TO_QRV_EXPLORE_RATE_VERIFICATION_PAGE
            isQrvCorporateRate && needsQrvAuthorization -> RateNavEvent.NAVIGATE_TO_QRV_CORPORATE_RATE_VERIFICATION_PAGE
            isMemberRate && !isAuthenticated -> RateNavEvent.NAVIGATE_TO_MEMBER_RATE
            isPoints && !isAuthenticated -> RateNavEvent.NAVIGATE_TO_MEMBER_RATE
            nonRoomProductEnabled && nonRoomProducts.isNotEmpty() -> RateNavEvent.NAVIGATE_TO_CUSTOMIZE_YOUR_STAY
            isPoints && hasFNAs -> RateNavEvent.NAVIGATE_TO_REVIEW_RESERVATION
            isPoints && !hasEnoughPoints(pointsRate) -> RateNavEvent.NAVIGATE_TO_WEB
            else -> {
                RateNavEvent.NAVIGATE_TO_REVIEW_RESERVATION
            }
        }
    }

    /**
     * get deep link needed to navigate the user to the RLM screen on the web app
     */
    suspend fun getDeepLinkURL(): String {
        val booking = bookingRepository.booking().first()
        return reservationUtils.generateLinkToBookingInBrowser(
                booking.search.area.property?.propertyCode,
                booking.search.area.property?.brandCode,
                booking.search.startDate?.let { start ->
                    booking.search.endDate?.let { end ->
                        Pair(start, end)
                    }
                },
                booking.search.numberOfRooms,
                booking.search.numberOfGuests
        )
    }

    /**
     * get string used to display any mandatory fee (Resort or Destination Fee)
     * the property may have on the RoomList, RateList, and RateDetails CTA screens.
     */
    suspend fun getMandatoryFeeLabel(rateProduct: RateProduct): String? =
            rateProduct.taxesFeesRate.dailyMandatoryFees?.let {
                getMandatoryFeeLabel(it)
            }

    /**
     * get string used to display any mandatory fee (Resort or Destination Fee)
     * the property may have on the RoomList, RateList, and RateDetails CTA screens.
     */
    suspend fun getMandatoryFeeLabel(mandatoryFees: RatePrice): String? {
        if (!mandatoryFeesUtils.isMandatoryFeesEnabled()) {
            return null // no need to continue generating the fee label
        }
        val booking = bookingRepository.booking().first()
        val propertyCode = booking.search.area.property?.propertyCode.orEmpty()

        val propertyInfoModel: PropertyInfoModel? = propertyRepository.getPropertyInformation(
                propertyCode
        ).observeProperty().filterTerminalValues().first().takeIf { it.isSuccess }?.value()

        val convertedMandatoryFees: RatePrice =
                exchangeRateRepository.convertRatePrice(mandatoryFees, booking.search.currencyCode)

        val mandatoryFeeLabel: String? = propertyInfoModel?.let {
            mandatoryFeesUtils.getMandatoryFeeString(
                    propertyInfoModel = it,
                    bookingModel = booking,
                    mandatoryFeeAmount = convertedMandatoryFees,
            )
        }

        return mandatoryFeeLabel
    }

    /**
     * Checks a provided [dateString] to see if a cancellation message should be displayed.
     * A cancellation message should be displayed only if the date is over 24 hours in the future.
     *
     * @return the formatted cancellation message if eligible, null if not
     */
    fun getCancellationInfoIfEligible(
        dateString: String?,
        isGroupBooking: Boolean,
    ): String? = dateString?.let {
        if (isGroupBooking) {
            return null
        }

        dateResolver.genericDateParse(dateString)?.let { cancellationDate ->
            val daysInTheFuture = DateUtils.getDaysFromNowToFuture(cancellationDate)
            if (daysInTheFuture > 1) {
                getFormattedCancellationInfo(dateString)
            } else {
                null
            }
        }
    }

    /**
     * Verifies that the [BookingModel.search] within the [BookingRepository] contains the
     * required inputs to request products and display results to the user. (APP-26454).
     *
     * @return true if all required fields are present, false otherwise
     */
    fun verifyValidSearchCriteria(
            search: SearchModel,
            isRedesignEnabled: Boolean
    ): Boolean {
        val currentStart = search.startDate?.zeroOrNegativeToNull()
        val currentEnd = search.endDate?.zeroOrNegativeToNull()

        return if (currentStart != null && currentEnd != null && search.propertyCode != null) {
            // we have the required fields needed - don't need to continue with additional logic
            true
        } else {
            // log info to Embrace to understand what's missing from these requests / frequency
            CrashReporter.logInfo(
                    message = "Missing search criteria from the BookingModel on RLM",
                    properties = mutableMapOf<String, String>().apply {
                        this["isRedesignEnabled"] = isRedesignEnabled.toString()
                        this["startDate"] = (currentStart != null).toString()
                        this["endDate"] = (currentEnd != null).toString()
                        this["propertyCode"] = search.propertyCode.toString()
                    }
            )
            search.leaveSearchModelBreadcrumbs()
            false
        }
    }

    /**
     * Get Non Room Products when user selects a room(rate) on a ACRS hotel
     */
    suspend fun getNonRoomProductAddOns(
            productId: String,
            propertyId: String
    ): List<NonRoomProduct> {
        return productsRepository.getProductExtras(productId, propertyId)
                .observeProducts().filterTerminalValues().first()
                .successValue()?.nonRoomProducts.orEmpty()
    }

    /**
     * Returns the grand total label in the user's preferred currency. (ex. ¥161,299 Total Per Stay)
     *
     * @param includeTaxesAndFees total price contains taxes and fees
     * @param numberOfNights total number of stay nights
     * @param numberOfRooms total number of request rooms
     * @param cashGrandTotal contains the amount and currency for the cash grand total
     *              in the hotel currency, so will need to be converted to preferred currency
     * @param currencyCode the user's preferred currency to display in
     *              when null, use the hotel currency by default
     */
    suspend fun generateGrandTotalLabel(
        includeTaxesAndFees: Boolean,
        numberOfNights: Int,
        numberOfRooms: Int,
        cashGrandTotal: RatePrice?,
        currencyCode: CurrencyType?
    ): String? = generateGrandTotalLabelParts(
        includeTaxesAndFees = includeTaxesAndFees,
        numberOfNights = numberOfNights,
        numberOfRooms = numberOfRooms,
        cashGrandTotal = cashGrandTotal,
        currencyCode = currencyCode
    )?.let { (labelPart, pricePart) ->
        "$labelPart $pricePart"
    }

    /**
     * Returns the descriptive label and the price parts of the grand total
     * in the user's preferred currency, so they can be styled separately.
     * (ex. Pair("2间3晚含税总价", "¥161,299"))
     *
     * @param includeTaxesAndFees total price contains taxes and fees
     * @param numberOfNights total number of stay nights
     * @param numberOfRooms total number of request rooms
     * @param cashGrandTotal contains the amount and currency for the cash grand total
     *              in the hotel currency, so will need to be converted to preferred currency
     * @param currencyCode the user's preferred currency to display in
     *              when null, use the hotel currency by default
     */
    suspend fun generateGrandTotalLabelParts(
        includeTaxesAndFees: Boolean,
        numberOfNights: Int,
        numberOfRooms: Int,
        cashGrandTotal: RatePrice?,
        currencyCode: CurrencyType?
    ): Pair<String, String>? {
        val converted: RatePrice? = convertRate(cashGrandTotal, currencyCode)
        val currencySymbol: String = converted?.originCurrency?.let {
            CurrencyUtils.getCurrencySymbol(it)
        }.orEmpty()
        val cashPrice = converted?.originValue?.zeroOrNegativeToNull()?.toInt()?.let {
            decimalFormatter.format(it)
        }
        return cashPrice?.let {
            val roomLabel = if (numberOfRooms > 1) {
                contentResolver.getString(
                    R.string.GRAND_TOTAL_ROOMS_LABEL,
                    numberOfRooms
                )
            } else {
                ""
            }
            val nightLabel = if (numberOfNights > 1) {
                contentResolver.getString(
                    R.string.GRAND_TOTAL_NIGHTS_LABEL,
                    numberOfNights
                )
            } else {
                ""
            }
            val taxLabel = if (includeTaxesAndFees) {
                contentResolver.getString(
                    R.string.GRAND_TOTAL_INCL_TAX_LABEL
                )
            } else {
                ""
            }
            val totalLabel = contentResolver.getString(R.string.GRAND_TOTAL_LABEL)
            "$roomLabel$nightLabel$taxLabel$totalLabel" to "$currencySymbol$cashPrice"
        }
    }

    /**
     * Utility function to format cancellation date info.
     *
     * @param date to be formatted
     *
     * eg. date = "2024-03-29T00:00:00Z"
     * @return "Free cancellation on or before March 29, 2024"
     */
    private fun getFormattedCancellationInfo(date: String?) = date?.let {
        val cancellationDate = dateResolver.genericDateParse(date)?.let {
            dateResolver.dateToString(
                    date = it,
                    formatResolver = R.string.DATE_MONTH_DAY_YEAR_SHORT,
            )
        }
        cancellationDate?.let { contentResolver.getString(R.string.FREE_CANCELLATION_LABEL, it) }
    }

    /**
     * Logs breadcrumbs to Embrace to indicate what the user has in the [SearchModel].
     * This is likely MORE info than needed but just putting in case it helps triage.
     */
    private fun SearchModel.leaveSearchModelBreadcrumbs() {
        CrashReporter.leaveBreadCrumb(
                currentClass = RoomRateUtils::class.java,
                methodName = "verifyValidSearchCriteria",
                details = "AreaModel: ${this.area}"
        )

        CrashReporter.leaveBreadCrumb(
                currentClass = RoomRateUtils::class.java,
                methodName = "verifyValidSearchCriteria",
                details = "startDate: ${
                    this.startDate?.zeroOrNegativeToNull()?.let {
                        dateResolver.dateToString(Date(it))
                    }
                }"
        )

        CrashReporter.leaveBreadCrumb(
                currentClass = RoomRateUtils::class.java,
                methodName = "verifyValidSearchCriteria",
                details = "endDate: ${
                    this.endDate?.zeroOrNegativeToNull()?.let {
                        dateResolver.dateToString(Date(it))
                    }
                }"
        )

        CrashReporter.leaveBreadCrumb(
                currentClass = RoomRateUtils::class.java,
                methodName = "verifyValidSearchCriteria",
                details = "travelerDetails: ${this.travelerDetails}"
        )

        CrashReporter.leaveBreadCrumb(
                currentClass = RoomRateUtils::class.java,
                methodName = "verifyValidSearchCriteria",
                details = "rateNameCodes: ${this.rateNameCodes}"
        )
    }

    private suspend fun convertRate(rate: RatePrice?, currencyCode: CurrencyType?) = rate?.let {
        exchangeRateRepository.convertRatePrice(it, currencyCode)
    }

    /**
     * Utility function to take the grand total and average it out per night per room.
     */
    private suspend fun Double.getAveragePerNightPerRoom(): Double {
        val booking = bookingRepository.booking().first()
        val numOfRooms = booking.search.numberOfRooms.toDouble()
        val numNights = Date(booking.search.startDate.getOrDefault())
                .calculateNumberOfNights(Date(booking.search.endDate.getOrDefault()))
        return this / numOfRooms / numNights
    }

    private suspend fun hasEnoughPoints(pointsRate: Int?): Boolean {
        return pointsRate?.let {
            val userPointsBalance = userRepository.rewards.observeUser().first()
                    .successValue()?.availablePoints
            userPointsBalance.isGreaterThanOrEqual(pointsRate).getOrFalse()
        } ?: false
    }
}

/**
 * Enum used to determine which events to send when the user selects a
 * Room Rate on either the Rate List or Rate Details screen.
 */
enum class RateNavEvent {
    NAVIGATE_TO_MEMBER_RATE,
    NAVIGATE_TO_REVIEW_RESERVATION,
    NAVIGATE_TO_WEB,
    NAVIGATE_TO_CUSTOMIZE_YOUR_STAY,
    NAVIGATE_TO_QRV_MEMBER_RATE,
    NAVIGATE_TO_QRV_EXPLORE_RATE_VERIFICATION_PAGE,
    NAVIGATE_TO_QRV_CORPORATE_RATE_VERIFICATION_PAGE,
}
