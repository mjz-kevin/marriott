package com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.cobrand

import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.persistence.models.dem.DEMContent
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.core.repositories.cobrand.CoBrandRepository
import com.marriott.mrt.v10.core.repositories.dem.DynamicContentGQLBuilder
import com.marriott.mrt.v10.core.repositories.dem.TargetMbox
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.filterTerminalValues
import kotlinx.coroutines.flow.first
import java.text.DecimalFormat

/**
 * Handle logic for CoBrandMarketingTileItem math type ad which is available
 * for CoBrand reservation path mboxes(ReviewRes, ResConf and ResDetails).
 *
 * Math offer can be of type
 *      1. Currency
 *      2. Nights
 *      3. Points
 */
class CoBrandMarketingItemMathUseCase(
        private val coBrandRepository: CoBrandRepository,
        private val userRepository: UserRepository,
        private val contentResolver: MRTContentResolver,
        private val analytics: BaseAnalytics,
        private val actions: CoBrandMarketingTileActions
) {

    private val decimalFormatter by lazy {
        DecimalFormat(contentResolver.getString(R.string.DECIMAL_FORMAT_TWO_DECIMALS))
    }

    private val decimalFormatterBigNumber by lazy {
        DecimalFormat(contentResolver.getString(R.string.DECIMAL_FORMAT_BIG_NUMBERS))
    }

    /**
     * Can be used by any of the CoBrand respath mboxes capable of showing math for a bonus offer
     *
     * @param target - content mbox name
     * @param grandTotalPrice - total cash cost for the reservation/trip
     * @param tripId
     */
    suspend fun loadCoBrandMarketingTile(
            target: Any,
            grandTotalPrice: RatePrice?,
            tripId: String? = null
    ): LoadingState<CoBrandMarketingTileItem?> {
        val cobrandResponse = coBrandRepository.loadCoBrandContent(
                target,
                tripId
        )
        return when {
            cobrandResponse.isSuccess -> {
                cobrandResponse.value()?.let { demModel ->
                    demModel.demContentList.firstOrNull()?.let {
                        val coBrandItem = processMarketingTile(it, grandTotalPrice, target.toString())
                        LoadingState.Success(coBrandItem)
                    }
                } ?: run {
                    LoadingState.Error(
                            value = null,
                            error = ApiError(message = "Failed to Load user Info")
                    )
                }
            }

            else -> {
                LoadingState.Error(
                        value = null,
                        error = cobrandResponse.getApiError()
                )
            }
        }

    }

    /**
     * Decide what type of math calculation - if any, to show
     *
     * @param demContent - cobrand data, including info for math calculations
     * @param ratePrice - total cash cost for the reservation
     * @param target - content mbox name
     */
    private suspend fun processMarketingTile(
            demContent: DEMContent,
            ratePrice: RatePrice?,
            target: String
    ): CoBrandMarketingTileItem {
        // we need a non-zero credit value for the math to make sense,
        // so checking for this before we get the mathType
        return if (demContent.creditAmount.getOrDefault() > 0) {
            val type = demContent.mathType
            when {
                type.equals(DynamicContentGQLBuilder.MATH_TYPE_CURRENCY, true) -> {
                    ratePrice?.let {
                        getCurrencyOffer(demContent, it)
                    } ?: getBaseMarketingAd(demContent) // don't show currency math without a cash total
                }

                type.equals(DynamicContentGQLBuilder.MATH_TYPE_NIGHTS, true) -> {
                    getRedemptionOffer(demContent, getTotalNightsThisYear())
                }

                type.equals(DynamicContentGQLBuilder.MATH_TYPE_POINTS, true) -> {
                    getRedemptionOffer(demContent, getPointsBalance())
                }

                /*
                 * Need this check because mathType field is only available in DCA/MBOP
                 * content and until DCA goes live, reviewRes eGift offers must continue
                 * to work as expected.
                 */
                (
                    type.isEmpty() && target.equals(
                        TargetMbox.Booking.REVIEW_RESERVATION_CREDIT_CARD.toString(),
                        true
                    )
                ) -> {
                    ratePrice?.let {
                        getCurrencyOffer(demContent, it)
                    } ?: getBaseMarketingAd(demContent)
                }

                else -> {
                    getBaseMarketingAd(demContent)
                }
            }
        } else {
            getBaseMarketingAd(demContent)
        }
    }

    /**
     * CoBrand Marketing Item with math calculation that uses total cost of reservation
     */
    private fun getCurrencyOffer(
            demContent: DEMContent,
            grandTotalPrice: RatePrice
    ): CoBrandMarketingTileItem {
        val grandTotalString = "${
            decimalFormatter.format(
                    grandTotalPrice.originValue
            )
        } ${grandTotalPrice.originCurrency}"

        val statementCreditAmount =
                decimalFormatter.format(demContent.creditAmount.getOrDefault(0))
        val statementCreditString = "-$statementCreditAmount ${grandTotalPrice.originCurrency}"

        val discountedGrandTotalPrice =
                (grandTotalPrice.originValue - demContent.creditAmount.getOrDefault()).let {
                    if (it < 0) 0.0 else it
                }
        val totalAfterStatementCreditString = "${
            decimalFormatter.format(
                    discountedGrandTotalPrice
            )
        } ${grandTotalPrice.originCurrency}"

        val item = demContent.toCoBrandMarketingTileItem(
                destinationUrl = demContent.destinationUrl,
                grandTotalLabel = demContent.uxlContent?.mathLabel1
                        ?: contentResolver.getString(
                                R.string.TOTAL_BEFORE_STATEMENT_CREDIT_LABEL
                        ),
                grandTotalString = grandTotalString,
                statementCreditLabel = demContent.mathDescriptionText.getOrDefault(
                        contentResolver.getString(R.string.STATEMENT_CREDIT_LABEL)
                ),
                statementCreditString = statementCreditString,
                totalAfterStatementCreditLabel = demContent.mathTotalDescriptionText.getOrDefault(
                        contentResolver.getString(
                                R.string.TOTAL_AFTER_STATEMENT_CREDIT_LABEL
                        )
                ),
                totalAfterStatementCreditString = totalAfterStatementCreditString,
                analytics = analytics
        ) { baseDEMTileItem ->
            actions.onMarketingItemClicked(baseDEMTileItem.destinationUrl.getOrDefault())
        }

        return item
    }

    /**
     * CoBrand Marketing Item with math calculation that uses member's points balance or
     * member's total nights this year.
     *
     * The math calculation for Points and Nights mathType is based on the member's balance
     * at the time the CoBrand Marketing Item loads and does not account for any points or
     * nights that might be redeemed as part of the reservation.
     */
    private fun getRedemptionOffer(
            demContent: DEMContent,
            memberTotal: Int
    ): CoBrandMarketingTileItem {
        val totalAfterCredit = demContent.creditAmount?.let {
            memberTotal.plus(it)
        } ?: 0

        val item = demContent.toCoBrandMarketingTileItem(
                destinationUrl = demContent.destinationUrl,
                grandTotalLabel = demContent.balanceDescriptionText,
                grandTotalString = decimalFormatterBigNumber.format(memberTotal),
                statementCreditLabel = demContent.mathDescriptionText,
                statementCreditString = "+${decimalFormatterBigNumber.format(demContent.creditAmount)}",
                totalAfterStatementCreditLabel = demContent.mathTotalDescriptionText,
                totalAfterStatementCreditString = decimalFormatterBigNumber.format(totalAfterCredit),
                analytics = analytics
        ) { baseDEMTileItem ->
            actions.onMarketingItemClicked(baseDEMTileItem.destinationUrl.getOrDefault())
        }

        return item
    }

    /**
     * CoBrand Marketing Item without any math calculation
     */
    private fun getBaseMarketingAd(
            demContent: DEMContent
    ): CoBrandMarketingTileItem = demContent.toCoBrandMarketingTileItem(
                destinationUrl = demContent.destinationUrl,
                grandTotalLabel = null,
                grandTotalString = null,
                statementCreditLabel = null,
                statementCreditString = null,
                totalAfterStatementCreditLabel = null,
                totalAfterStatementCreditString = null,
                analytics = analytics
        ) { baseDEMTileItem ->
            actions.onMarketingItemClicked(baseDEMTileItem.destinationUrl.getOrDefault())
        }

    private suspend fun getTotalNightsThisYear() =
            userRepository.rewards.observeUser().filterTerminalValues().first()
                    .value()?.totalNightsThisYear.getOrDefault(0)

    private suspend fun getPointsBalance() =
            userRepository.rewards.observeUser().filterTerminalValues().first()
                    .value()?.availablePoints.getOrDefault(0)

}

interface CoBrandMarketingTileActions : GenericItemActionCallback {
    fun onMarketingItemClicked(destinationUrl: String)

    companion object {
        /**
         * Use when tile clicks are handled outside the legacy [CoBrandMarketingTileItem.event] path,
         * e.g. Compose screens that supply their own [CoBrandMarketingTileItemView] onClick.
         */
        val NoOp: CoBrandMarketingTileActions = object : CoBrandMarketingTileActions {
            override fun onMarketingItemClicked(destinationUrl: String) = Unit
        }
    }
}
