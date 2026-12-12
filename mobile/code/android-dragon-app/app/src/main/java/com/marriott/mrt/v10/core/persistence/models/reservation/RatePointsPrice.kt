package com.marriott.mrt.v10.core.persistence.models.reservation

import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidHotelRoomRate
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidRateAmountPoints
import com.marriott.mrt.core.extensions.getOrDefault

/**
 * The rate in points for a specific rate.
 */
data class RatePointsPrice(
        val freeNights: Int?,
        val points: Int?
)

val RatePointsPrice?.isPoints: Boolean
    get() = this != null && (freeNights.getOrDefault() > 0 || points.getOrDefault() > 0)

/**
 * Converts [AndroidHotelRoomRate.RateModes] to [RatePointsPrice] if points rate exists
 */
fun AndroidHotelRoomRate.RateModes.getRatePointsPrice(): RatePointsPrice? =
        this.androidHotelRoomRateModesPoints?.pointsPerUnit?.let {
            RatePointsPrice(
                    freeNights = it.androidRateAmountPoints.freeNightsPoints,
                    points = it.androidRateAmountPoints.points
            )
        } ?: this.androidHotelRoomRateModesCashAndPoints?.cashAndPointsPerUnit?.let {
            RatePointsPrice(
                    freeNights = it.androidRateAmountCashAndPoints.freeNightsPoints,
                    points = it.androidRateAmountCashAndPoints.points
            )
        } ?: this.androidHotelRoomRateModesPointsPlusCashUpgrade?.pointsPlusCashUpgradePerUnit?.let {
            RatePointsPrice(
                    freeNights = it.androidRateAmountCashAndPoints.freeNightsPoints,
                    points = it.androidRateAmountCashAndPoints.points
            )
        }

/**
 * Converts [AndroidRateAmountPoints] to [RatePointsPrice]
 */
fun AndroidRateAmountPoints.getRatePointsPrice(numberOfRooms: Int): RatePointsPrice =
    RatePointsPrice(
        freeNights = this.freeNightsPoints ?: 0,
        points = this.points?.times(numberOfRooms)
    )

/**
 * Converts [AndroidRateAmountPoints] to [RatePointsPrice]
 */
fun AndroidRateAmountPoints.getRatePointsPrice(): RatePointsPrice =
        RatePointsPrice(
                freeNights = this.freeNightsPoints ?: 0,
                points = this.points
        )

fun getTotalRatePoint(points: Any?): RatePointsPrice? = (points as? Int)?.let {
    RatePointsPrice(
            freeNights = null, // This is not getting used for carts and not returned by UXL
            points = it
    )
}
