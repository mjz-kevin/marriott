package com.marriott.mrt.v10.features.loyalty.actionable_sharing.view_model

import android.net.Uri

data class ActionableSharingState(
        val rewardsLevelName: String? = "",
        val totalPoints: String? = "-",
        val nightsThisYear: String? = "-",
        val lifetimeNights: String? = "-",
        val totalYears: String? = "-",
        val rewardLevelCard: Int? = null,
        val chooserTitle: String? = null,
        val intentType: String = "",
        val subject: String? = null,
        val text: String? = null,
        val imageFileUri: Uri? = null
)
