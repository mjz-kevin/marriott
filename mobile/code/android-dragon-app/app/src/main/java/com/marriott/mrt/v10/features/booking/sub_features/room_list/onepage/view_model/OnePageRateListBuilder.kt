package com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view_model

import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.zeroOrNegativeToNull
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.room_product.RateProduct
import com.marriott.mrt.v10.core.persistence.models.room_product.RoomProductModel
import com.marriott.mrt.v10.core.persistence.models.rooms_rates.RoomTypeLowestRate
import com.marriott.mrt.v10.core.repositories.products.ProductsRepository
import com.marriott.mrt.v10.features.booking.common.RateTypeCode
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_GROUP
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_PACKAGES
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_PREPAY
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_REDEMPTION
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_SPECIAL
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_STANDARD
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.PACKAGE_RATES
import com.marriott.mrt.v10.features.booking.common.RewardsMessageActions
import com.marriott.mrt.v10.features.booking.common.RoomRateUtils
import com.marriott.mrt.v10.features.booking.sub_features.rate_list.view_model.RateType
import com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view.adapter_items.OnePagePointsAndFNAItem
import com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view.adapter_items.OnePageRateCardItem
import com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view.adapter_items.OnePageRateTypeSectionItem
import com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view.adapter_items.RoomListComposeItem
import java.text.DecimalFormat

class OnePageRateListBuilder(
    private val productsRepository: ProductsRepository,
    private val contentResolver: MRTContentResolver,
    private val roomRateUtils: RoomRateUtils,
    private val rewardsMessageActions: RewardsMessageActions
) {

    companion object {
        private const val POSITION_POINTS_AND_FNAS = 0
    }

    private val decimalFormatter by lazy {
        DecimalFormat(contentResolver.getString(R.string.DECIMAL_FORMAT_BIG_NUMBERS))
    }

    /**
     * Method for building all sections of a single room type.
     */
    suspend fun build(
        roomType: RoomTypeLowestRate,
        booking: BookingModel,
        isAuthenticated: Boolean,
        isOfferOnly: Boolean,
    ): List<RoomListComposeItem> {
        val roomProducts = if (isOfferOnly) {
            roomType.getOfferOnlyRoomProducts()
        } else {
            roomType.roomProducts
        }
        if (roomProducts.isEmpty()) return emptyList()

        val clusterCode = booking.search.area.offer?.clusterCode.orEmpty()
        val rewardsInfo = getPointsAndFNAListItem(booking)
        val isFullPrice = booking.search.includeTaxesAndFees
        val mandatoryFeeLabel = roomType.dailyMandatoryFeeRate?.let {
            roomRateUtils.getMandatoryFeeLabel(it)
        }

        val rateCardList = roomProducts
            // Removes unwanted rates
            .filterRates(isAuthenticated)
            // Gives map of section headers and corresponding rates
            .groupBy {
                getCategory(
                    rateCategoryCode = it.rateCategoryCode.orEmpty(),
                    clusterCode = clusterCode,
                    isGroupBooking = booking.search.isGroupEventSearch,
                )
            }
            // Builds rate section with sorted price cards
            .buildRateSections(
                booking = booking,
                roomTypeLowestRate = roomType,
                isFullPrice = isFullPrice,
                mandatoryFeeLabel = mandatoryFeeLabel
            )
            //Sort Sections
            .sortSections(
                includeTaxesAndFees = booking.search.includeTaxesAndFees,
                highlightStandardRates = booking.roomRate.highlightStandardRates,
            )
            // Adds the points & fna data
            .apply { rewardsInfo?.let { addUserRewardsInfo(it) } }

        return rateCardList
    }

    private suspend fun getPointsAndFNAListItem(booking: BookingModel): OnePagePointsAndFNAItem? {
        val isPointsSearch = booking.search.isSearchingWithPoints()
        val rewardsBalance = rewardsMessageActions.getPointsFNAMessages(isPointsSearch) ?: return null
        val pointsMessage = contentResolver.getQuantityString(
            R.plurals.REWARD_PTS_PLURAL,
            rewardsBalance.first,
            decimalFormatter.format(rewardsBalance.first),
        )
        val fnaMessage = rewardsBalance.second?.let { numberOfFNAs ->
            contentResolver.getQuantityString(
                R.plurals.REWARD_FNA_PLURAL,
                numberOfFNAs,
                numberOfFNAs,
            )
        }
        return OnePagePointsAndFNAItem(
            pointsMessage = pointsMessage,
            fnaMessage = fnaMessage,
        )
    }

    /**
     * Method for integrating the points and fna information with redemption rates section header
     * if there is any, else just ignore the rewards info in One Page RLM design.
     * When the user is not searching with points or not signed in, we hide the rewards info.
     */
    private fun MutableList<RoomListComposeItem>.addUserRewardsInfo(
        rewardsInfo: OnePagePointsAndFNAItem,
    ): List<RoomListComposeItem> {
        filterIsInstance<OnePageRateTypeSectionItem>().firstOrNull {
            it.rateCategory == RateType.POINTS_MORE
        }?.let { pointsSection ->
            val index = indexOf(pointsSection)
            this[index] = pointsSection.copy(
                rateCardList = pointsSection.rateCardList.toMutableList().apply {
                    add(POSITION_POINTS_AND_FNAS, rewardsInfo)
                }
            )
        }
        return this
    }

    /**
     * Method filters all the unwanted rates before processing.
     * Ex: non member rates
     */
    private fun List<RoomProductModel>.filterRates(isAuthenticated: Boolean): List<RoomProductModel> = map { room ->
        val isStandardOrPrepayRoom = room.isStandardRatesRoom() || room.isPrepayRoom()
        val displayOnlyMemberRates = isAuthenticated &&
            isStandardOrPrepayRoom && room.productRates.any { it.isMembersOnly }

        if (displayOnlyMemberRates) {
            room.copy(productRates = room.productRates.filter { it.isMembersOnly })
        } else {
            room
        }
    }

    /**
     * Gives formatted section header for the rate category code.
     */
    private fun getCategory(
        rateCategoryCode: String,
        clusterCode: String,
        isGroupBooking: Boolean,
    ): RateType = when {
        isGroupBooking -> CODE_GROUP
        clusterCode == rateCategoryCode -> rateCategoryCode
        rateCategoryCode in PACKAGE_RATES -> CODE_PACKAGES
        RateTypeCode.isInAllRedemptionRates(rateCategoryCode) -> CODE_REDEMPTION
        RateTypeCode.isSpecialCategory(rateCategoryCode) -> CODE_SPECIAL
        else -> rateCategoryCode
    }.let { category ->
        mapCategory(category, clusterCode)
    }

    /**
     * Maps categoryCode to Rate Section Header
     */
    private fun mapCategory(categoryCode: String, offerClusterCode: String): RateType =
        when (categoryCode) {
            offerClusterCode -> RateType.OFFERS
            CODE_REDEMPTION -> RateType.POINTS_MORE
            CODE_STANDARD -> RateType.STANDARD
            CODE_PREPAY -> RateType.PREPAY
            CODE_PACKAGES -> RateType.PACKAGE
            CODE_GROUP -> RateType.GROUP
            else -> RateType.SPECIAL
        }

    /**
     * Sort the sections on RateList
     * 1. Standard (if the Standard rates only chip is enabled)
     * 2. Offer
     * 3. Points
     * 4. Lowest Price
     */
    private fun MutableList<OnePageRateTypeSectionItem>.sortSections(
        includeTaxesAndFees: Boolean,
        highlightStandardRates: Boolean
    ): MutableList<RoomListComposeItem> = sortedBy {
        when (it.rateCategory) {
            // Standard (if highlighted) -> Offers -> Points -> THEN Sorted by lowest rate
            RateType.STANDARD -> {
                if (highlightStandardRates) { // only bump Standard to the top if highlight turned on
                    RateType.STANDARD.prioritySectionDisplayOrder?.plus(Double.MIN_VALUE)
                } else {
                    it.roomTypeLowestRate.getLowestCashOnlyPrice(includeTaxesAndFees)
                }
            }

            RateType.OFFERS -> {
                RateType.OFFERS.prioritySectionDisplayOrder?.plus(Double.MIN_VALUE)
            }

            RateType.POINTS_MORE -> {
                RateType.POINTS_MORE.prioritySectionDisplayOrder?.plus(Double.MIN_VALUE)
            }

            else -> {
                // everything else sorted by Lowest Rate Ascending
                it.roomTypeLowestRate.getLowestCashOnlyPrice(includeTaxesAndFees)
            }
        }.getOrDefault()
    }.toMutableList()

    /**
     * Builder for Rate Type Section Item
     * Maps all the available rates to the RateCardItem for a specific rate category
     */
    private suspend fun Map<RateType, List<RoomProductModel>>.buildRateSections(
        booking: BookingModel,
        roomTypeLowestRate: RoomTypeLowestRate,
        isFullPrice: Boolean,
        mandatoryFeeLabel: String?,
    ): MutableList<OnePageRateTypeSectionItem> = map { roomTypes ->
        val isMarshaGroupBooking = booking.search.isGroupEventSearch && !booking.isACRS
        val isShowGrandTotal = booking.search.isMultiNight() || booking.isMultiRoom()

        OnePageRateTypeSectionItem(
            booking = booking,
            rateCategory = roomTypes.key,
            expandButtonLabel = roomTypes.getExpandLabel(),
            roomTypeLowestRate = roomTypeLowestRate,
            rateCardList = roomTypes.value.getSortedRates().map { rate ->
                val priceData = roomRateUtils.getPriceData(
                    rateProduct = rate,
                    mandatoryFeeLabel = mandatoryFeeLabel,
                    isShowGrandTotal = isShowGrandTotal
                )
                val cancellationLabel = rate.getCancellationLabel(isMarshaGroupBooking)
                val mandatoryFee =
                    if (rate.taxesFeesRate.dailyMandatoryFees?.originValue.getOrDefault() > 0) mandatoryFeeLabel else null
                OnePageRateCardItem(
                    rate = rate,
                    priceData = priceData,
                    rateCategory = roomTypes.key,
                    cancellationLabel = cancellationLabel,
                    mandatoryFeeLabel = mandatoryFee,
                    isFullPrice = isFullPrice,
                    roomRateUtils = roomRateUtils,
                    rateDetailsLabel = contentResolver.getString(R.string.RATE_TYPE),
                    isMarshaGroupBooking = isMarshaGroupBooking,
                    roomTypeLowestRate = roomTypeLowestRate,
                    productsRepository = productsRepository,
                    qualifiedRateRestriction = rate.qualifiedRateRestriction,
                )
            }
        )
    }.toMutableList()

    /**
     * Returns pair of expand/collapse labels when there is more than 2 rates in a section.
     * This is different from 2-page RLM
     */
    private fun Map.Entry<RateType?, List<RoomProductModel>>.getExpandLabel(): Pair<String, String>? {
        val numRates = value.sumOf { it.productRates.size }
        val rateTitle = key?.let { contentResolver.getString(it.label) }.orEmpty()
        return if (numRates > 2) {
            val expandBaseLabel = Pair(
                contentResolver.getString(
                    R.string.ONE_PAGE_RLM_RATE_SECTION_SHOW_MORE_LABEL,
                    (numRates - 2),
                    rateTitle
                ),
                contentResolver.getString(
                    R.string.RATE_SECTION_HIDE_LABEL,
                    (numRates - 2),
                    rateTitle
                ),
            )
            expandBaseLabel
        } else {
            null
        }
    }

    /**
     * Converts all Room Models of a rate category to a sorted list of rates.
     */
    private fun List<RoomProductModel>.getSortedRates(): List<RateProduct> = flatMap {
        it.productRates
    }.sortedBy {
        it.grandTotalPointsRate?.points?.zeroOrNegativeToNull()
            ?: it.grandTotalRate?.originValue?.toInt()
    }

    /**
     * Converts the cancellation data to display format.
     */
    private fun RateProduct.getCancellationLabel(isMarshaGroupBooking: Boolean): String? =
        roomRateUtils.getCancellationInfoIfEligible(
            dateString = freeCancellationUntil,
            isGroupBooking = isMarshaGroupBooking,
        )
}
