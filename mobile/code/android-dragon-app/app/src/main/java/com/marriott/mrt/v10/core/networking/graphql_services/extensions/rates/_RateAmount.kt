package com.marriott.mrt.v10.core.networking.graphql_services.extensions.rates

import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidRateAmountCashAndPoints
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidRateAmountPoints
import com.marriott.mrt.v10.core.persistence.models.carts.NightlyMixedRateModel
import com.marriott.mrt.v10.core.persistence.models.carts.NightlyPointsRateModel
import com.marriott.mrt.v10.core.persistence.models.reservation.toRatePrice

/**
 * Utility to convert RateAmountPoints GQL to Nightly Points
 *
 * @param isFreeNightAward true if user applied an FNA to the cart
 * @param isFreeNight true if the nightly points is a free night currently the 5th night free
 * @param isPointSaver true if a PointSavers rate
 * @param fnaTopOff number of points required even after applying FNA
 */
fun AndroidRateAmountPoints.toNightlyPoints(
        isFreeNightAward: Boolean?,
        isFreeNight: Boolean?,
        isPointSaver: Boolean?,
        fnaTopOff: Int?
) = NightlyPointsRateModel(
        points = points,
        pointsSaved = pointsSaved,
        freeNightPoints = freeNightsPoints,
        isFreeNightAward = isFreeNightAward,
        isFreeNight = isFreeNight,
        isPointSaver = isPointSaver,
        fnaTopOff = fnaTopOff
)

/**
 * Utility to convert RateAmountCashAndPoints to Nightly Mixed Rates
 */
fun AndroidRateAmountCashAndPoints.toNightlyMixedRate() = NightlyMixedRateModel(
        cashRate = this.amount?.androidDttMonetaryAmount?.toRatePrice(),
        points = this.points,
        pointsSaved = this.pointsSaved
)
