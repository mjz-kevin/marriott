package com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model

import androidx.annotation.StringRes
import com.marriott.mrt.R
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.ReviewReservationContentBaseItem

data class ReviewReservationState(
    @param:StringRes val toolbarTitleRes: Int = R.string.RESERVATION_CONTROLLER_HEADER_TEXT,
    val contentList: List<ReviewReservationContentBaseItem<*>> = emptyList(),
    val bookNowButtonText: String? = null,
    val bookNowContentDescription: String = "",
    val isModifyingReservation: Boolean = false,
    val scrollToIndex: Int? = null,
)
