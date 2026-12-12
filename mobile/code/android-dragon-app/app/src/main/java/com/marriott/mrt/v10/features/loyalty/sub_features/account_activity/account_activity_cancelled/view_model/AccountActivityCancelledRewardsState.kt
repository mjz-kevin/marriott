package com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.account_activity_cancelled.view_model

data class AccountActivityCancelledRewardsState(
        val propertyId: String? = null,
        val title: String = "",
        val date: String = "",
        val description: String? = null,
        val pointsEarnedOrAwardCount: String? = null,
        val cancelledDate: String? = null,
        val orderedDate: String? = null
)
