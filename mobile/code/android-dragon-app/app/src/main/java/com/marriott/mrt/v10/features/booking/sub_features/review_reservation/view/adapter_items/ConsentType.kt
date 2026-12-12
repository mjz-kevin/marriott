package com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items

import androidx.annotation.StringRes
import com.marriott.mrt.R

/**
 * Enum class defining different consents.
 */
enum class ConsentType(@param:StringRes val consentsTitle: Int = R.string.REQUIRED_CONSENTS_TITLE) {
    VENEZUELA_CONSENT,
    GERMAN_CONSENT,
    CHINA_CONSENT(R.string.CN_REQUIRED_CONSENTS_TITLE),
    HMT_CONSENT,
    KOREA_CONSENT,
    JAPAN_CONSENT,
    VIETNAM_CONSENT,
    ARGOS_US_GUEST_CONSENT,
}
