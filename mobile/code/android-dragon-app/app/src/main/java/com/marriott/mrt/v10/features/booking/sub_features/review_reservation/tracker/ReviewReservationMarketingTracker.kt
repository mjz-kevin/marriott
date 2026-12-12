package com.marriott.mrt.v10.features.booking.sub_features.review_reservation.tracker

import com.marriott.mrt.R
import com.marriott.mrt.v10.core.analytics.service.MarketingService
import com.marriott.mrt.v10.core.analytics.tracker.BaseMarketingTracker
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.date.formatMs
import kotlinx.coroutines.CoroutineScope
import javax.inject.Inject

private const val EVENT_REVIEW_RESERVATION_PAGE = "review_reservation_page"

class ReviewReservationMarketingTracker @Inject constructor(
    marketingService: MarketingService,
    applicationScope: CoroutineScope,
    private val dateResolver: MRTDateResolver,
) : BaseMarketingTracker(marketingService, applicationScope) {

    private val dateFormatter by lazy {
        dateResolver.getDateFormatter(R.string.YEAR_MONTH_DATE_YYYY_MM_DD)
    }

    fun trackReviewReservationPage(bookingModel: BookingModel) {
        trackEvent(EVENT_REVIEW_RESERVATION_PAGE) {
            put("check-in_date", dateFormatter.formatMs(bookingModel.staging.startDate))
        }
    }
}
