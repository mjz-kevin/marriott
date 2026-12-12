package com.marriott.mrt.core.network.v3.services.common.models

import com.marriott.mrt.core.network.services.common.models.RateAmount
import com.marriott.mrt.core.util.Convert
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePointsPrice
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice

/**
 * Used to encapsulate helper / Kotlin extension functions on the Java [RateAmount] class.
 */
object RateAmount {

    /**
     * Looks at the rate amount provided and conditionally returns a RatePoint for us to use.
     */
    fun RateAmount.toRatePoint(): RatePointsPrice? = if (points != null) {
        RatePointsPrice(
                freeNights = freeNightsPoints ?: 0,
                points = points
        )
    } else {
        null
    }

    /**
     * Looks at the rate amount provided and returns a RateProductAmount if the amount is not null.
     */
    fun RateAmount.toRateProductAmount(): RatePrice? =
            amount?.let {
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
                        code = this.rateMode.code,
                        description = this.rateMode.description
                )
            }

    /**
     * Looks at the rate amount provided and returns a RateProductAmount if the amount is not null.
     */
    fun RateAmount.toDailyRateProductAmount(numberOfNights: Int, numberOfRooms: Int): RatePrice? =
            amount?.let {
                RatePrice(
                        originCurrency = it.originCurrency.orEmpty(),
                        localCurrency = it.localeCurrency.orEmpty(),
                        originValue = Convert.formatToDecimalPlaces(
                                it.originValue / numberOfNights / numberOfRooms,
                                it.originValueDecimalPoint
                        ),
                        localValue = Convert.formatToDecimalPlaces(
                                it.localeValue / numberOfNights / numberOfRooms,
                                it.localeValueDecimalPoint
                        ),
                        code = this.rateMode.code,
                        description = this.rateMode.description
                )
            }

    /**
     * Sometimes the user has requested to use points. This parses through the RateAmounts to find a point
     * valuation for a specific unit.
     *
     * doc from legacy: There is an API defect for ERS properties where the "points-per-unit"
     * rate mode is not returned in the response. All consuming channels have
     * been advised to use "points-plus-cash-upgrade-per-unit" rate mode to get
     * total points for ERS properties.
     */
    fun List<RateAmount>.getRatePoint(): RatePointsPrice? = (
            firstOrNull { it.rateMode.code == RateAmount.CODE_POINTS_PER_UNIT }
                    ?: firstOrNull { it.rateMode.code == RateAmount.CODE_POINTS_PLUS_CASH_UPGRADE_PER_UNIT }
                    ?: firstOrNull { it.rateMode.code == RateAmount.CODE_CASH_AND_POINTS_PER_UNIT }
            )?.toRatePoint()

    /**
     * Sometimes the user has requested to use points. This parses through the RateAmounts to find a point
     * valuation for a specific unit.
     *
     * doc from legacy: There is an API defect for ERS properties where the "points-per-quantity"
     * rate mode is not returned in the response. All consuming channels have
     * been advised to use "points-plus-cash-upgrade-per-quantity" rate mode to get
     * total points for ERS properties.
     */
    fun List<RateAmount>.getTotalRatePoint(): RatePointsPrice? = (
            firstOrNull { it.rateMode.code == RateAmount.CODE_POINTS_PER_QUANTITY }
                    ?: firstOrNull { it.rateMode.code == RateAmount.CODE_POINTS_PLUS_CASH_UPGRADE_PER_QUANTITY }
            )?.toRatePoint()

    /**
     * Get total point cost of reservation when all eligible certificates are applied
     * regardless if the certification is FNA or Top off FNA
     *
     * @return will be null if no certs are present
     */
    fun List<RateAmount>.getTotalPointCostWithCertificates(): RatePointsPrice? = firstOrNull {
        it.rateMode.code == RateAmount.CODE_CERTIFICATE_REDEMPTION_OPTION
    }?.toRatePoint()

    /**
     * Utility to grab the grand total rate from the list of rate amounts. Can return null if not found.
     */
    fun List<RateAmount>.getGrandTotalRate(): RatePrice? =
            firstOrNull { it.rateMode.code == RateAmount.CODE_GRAND_TOTAL }
                    ?.toRateProductAmount()

    /**
     * Utility to grab the just the total taxes and fees from the list of rate amounts. Can return null if not found.
     */
    fun List<RateAmount>.getGrandTotalTaxesFees(): RatePrice? =
            firstOrNull { it.rateMode.code == RateAmount.CODE_TOTAL_TAXES_PER_QUANTITY }
                    ?.toRateProductAmount()

    /**
     * Utility to grab the just the total mandatory fees from the list of rate amounts. Can return null if not found.
     */
    fun List<RateAmount>.getMandatoryFees(numberOfNights: Int, numberOfRooms: Int): RatePrice? =
            firstOrNull { it.rateMode.code == RateAmount.CODE_TOTAL_MANDATORY_FEES_PER_QUANTITY }
                    ?.toDailyRateProductAmount(
                            numberOfNights = numberOfNights,
                            numberOfRooms = numberOfRooms
                    )

    /**
     * Utility to grab the Default Charge rate from the list of rate amounts. Can return null if not found.
     */
    fun List<RateAmount>.getDefaultChargeRate(): RatePrice? =
            firstOrNull { it.rateMode.code == RateAmount.CODE_DEFAULT_CHARGE }
                    ?.toRateProductAmount()

    /**
     * Utility to grab the Default Service Charge from the list of rate amounts. Can return null if not found.
     */
    fun List<RateAmount>.getDefaultServiceCharge(): RatePrice? =
            firstOrNull { it.rateMode.code == RateAmount.CODE_DEFAULT_SERVICE_CHARGE }
                    ?.toRateProductAmount()

    /**
     * Utility to grab the sub total rate from the list of rate amounts. Can return null if not found.
     */
    fun List<RateAmount>.getSubTotalRate(): RatePrice? =
            firstOrNull { it.rateMode.code == RateAmount.CODE_SUB_TOTAL_PER_QUANTITY }
                    ?.toRateProductAmount()

}
