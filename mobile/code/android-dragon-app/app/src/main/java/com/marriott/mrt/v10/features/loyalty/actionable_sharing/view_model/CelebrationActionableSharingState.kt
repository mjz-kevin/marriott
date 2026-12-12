package com.marriott.mrt.v10.features.loyalty.actionable_sharing.view_model

import androidx.annotation.ColorRes

data class CelebrationActionableSharingState(
        val bodyTitle: String? = null,
        val subHeader: String? = null,
        val subTitle: String? = null,
        val cardBackground: Int? = null,
        val imageBackground: Int? = null,
        @ColorRes val imageBackgroundColor: Int? = null,
        val chooserTitle: String? = null,
        val intentType: String = "",
        val subject: String? = null,
        val text: String? = null,
        val type: CelebrationType = CelebrationType.LIFETIME_ACHIEVEMENT
)

enum class CelebrationType {
    BIRTHDAY,
    LIFETIME_ACHIEVEMENT
}
