package com.marriott.mrt.v10.features.loyalty.sub_features.nights_detail.view_model

import androidx.annotation.DrawableRes
import java.util.Calendar

data class NightsDetailState(
        val nightsDetailNightsStayed: String = "",
        val nightsDetailPaid: String = "",
        val nightsDetailRedeemed: String = "",
        val nightsDetailBonusNights: String = "",
        val nightsDetailPromotional: String = "",
        val nightsDetailRewardsCreditCard: String = "",
        val nightsDetailRewardsEvents: String = "",
        val nightsDetailPromotionalDescription: String = "",
        val nightsDetailRewardsCreditCardDescription: String = "",
        val nightsDetailRewardsEventsDescription: String = "",
        val nightsDetailTotalNights: String = "",
        val displayNightsDetailYear: String = "", // Passed back to XML
        val nightsDetailStretchMessage: String = "",
        val nightsDetailProgramBenefitMemberLevel: String = "", // Program benefit Member Level text appending with default from strings.xml and current reward level dynamic value
        val nightsDetailCongratulationsDescription: String = "", // Congratulation Description text appending with default from strings.xml and current reward level dynamic value
        @DrawableRes val eliteLevelRenewalStatusIcon: Int, // Setting icon based on renewal status
        val currentLevelType: String? = null,
        val nightsDetailRenewalStatusLabel: String = "", // Setting Label based on renewal status
        val isDisplayNightsDetailsEliteLevelCongratulations: Boolean? = null, // Setting visibility based on member level achieved at a time
        val isTotalQualifiedSpendLabelVisibility: Boolean, // Setting Total qualified spend label text visibility for Ambassador & Titanium member
        val isNightsRenewFeatureFlag: Boolean? = null, // Nights Renew Feature Flag
        val totalQualifiedSpend: String, // Total qualified spend value for Ambassador & Titanium member
        val isNightsDetailBearWithUsMessagingVisible: Boolean? = null, // Setting Nights Detail Bear With Us Messaging section visibility
        val nightsDetailBearWithUsMessagingTitle: String, // Nights detail bear with us messaging title
        val nightsDetailBearWithUsMessagingSubTitle: String, // Nights detail bear with us messaging title
        val previousYearsList: List<String> = emptyList(),
        val selectedYear: Int = Calendar.getInstance().get(Calendar.YEAR),
        val isLoading: Boolean = true, //Default display Skeleton View
)
