package com.marriott.mrt.v10.core.persistence.models.user

/**
 * This data class associated with Previous Years Nights Detail Summary
 */
data class UserPreviousYearsNightsDetailSummaryModel(
        val year: Int, // Year
        val nonStayNights: Int, // Non Stay Nights
        val paidNights: Int, // Paid Nights
        val redemptionNights: Int, // Redemption Nights
        val stayNights: Int, // Nights Stay
        val totalNights: Int, // Total Nights
        val totalRevenue: Int, // Total Revenue
        val promotional: Int, //Promotions available
        val creditCardRewards: Int, //Credit Card rewards available
        val rewardsEvents: Int, // Reward events available
        val promotionalDescription: String, //Promotions available Description
        val creditCardRewardsDescription: String, //Credit Card rewards available Description
        val rewardsEventsDescription: String, // reward events available Description
)
