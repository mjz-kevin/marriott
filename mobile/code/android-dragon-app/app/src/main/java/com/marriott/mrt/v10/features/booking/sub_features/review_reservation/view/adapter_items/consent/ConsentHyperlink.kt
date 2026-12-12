package com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.consent

import androidx.annotation.StringRes

/**
 * Link definition for consent hyperlink text.
 * [linkTextResId] is resolved in Compose; [wrapWithCnBookTitleMarks] adds 《》 when locale is Chinese.
 */
internal data class ConsentHyperlink(
    @param:StringRes val linkTextResId: Int,
    val linkUrl: String,
    val linkPosition: Int = 1,
    val wrapWithCnBookTitleMarks: Boolean = false,
)

internal data class ConsentLinkRange(
    val start: Int,
    val end: Int,
    val linkUrl: String,
)
