package com.marriott.mrt.v10.features.booking.sub_features.rate_details.view_model

import com.marriott.mrt.v10.core.persistence.models.room_product.QualifiedRateRestriction

data class RateDetailsHeader(
    val hotelName: String,
    val rateName: String,
    val rateDescription: String,
)

data class RateDetailsInfoSection(
    val title: String,
    val description: String,
)

data class RateDetailsState(
    val title: Int = Int.MIN_VALUE,
    val header: RateDetailsHeader? = null,
    val infoSections: List<RateDetailsInfoSection> = emptyList(),
    val date: String? = null,
    val primaryRate: String? = null,
    val primaryRateLabel: String? = null,
    val secondaryRate: String? = null,
    val secondaryRateLabel: String? = null,
    val isMemberRate: Boolean = false,
    val isPointsRate: Boolean = false,
    val pointsRate: Int? = null,
    val isBookingCTAVisible: Boolean = false,
    val isLoading: Boolean = false,
    val feeDescription: String? = null,
    val rateSectionAda: String? = null,
    val qualifiedRateRestriction: QualifiedRateRestriction? = null,
)
