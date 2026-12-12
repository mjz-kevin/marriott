package com.marriott.mrt.v10.features.loyalty.account_hub.viewModel

import androidx.annotation.StringRes
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.model.EarnRedeemType

sealed class AccountHubEvent {
    data class ChangeStatusBarIconColors(val isLightColor: Boolean) : AccountHubEvent()

    data class PointsCentralCardClicked(val url: String) : AccountHubEvent()

    data class PointsExpirationTipsDialog(
            @StringRes val titleRes: Int,
            val lastQualifyingDate: String,
            val pointsExpireTip: String,
            val qualifyingActivityTip: String,
            @StringRes val termsAndConditionsButtonRes: Int,
            @StringRes val missingStayButtonRes: Int,
    ) : AccountHubEvent()

    data class NavigateToWebView(val url: String) : AccountHubEvent()
    data class NavigateToMemberSupport(val memberSupportUrl: String) : AccountHubEvent()
    data class NavigateToDialer(val phoneNumber: String) : AccountHubEvent()
    data class MakeSupportRequest(val emailOrNumber: String) : AccountHubEvent()
    data class DisplayAccountHubApiSnackbar(
            val section: AccountHubApiError
    ) : AccountHubEvent()

    data class NavigateToNewPromotion(
            val promotionId: String,
            val registerNewPromotion: Boolean = false
    ) : AccountHubEvent()

    data class NavigateToRegisteredPromotion(
            val promotionId: String,
            val isRegisteredClicked: Boolean
    ) : AccountHubEvent()

    data class SharePromotionDetails(
            val promotionTitle: String,
            val promotionId: String,
            val promotionImageUrl: String?,
            val isBypassInterruptEnabled: Boolean,
            val analyticsPageName: String
    ) : AccountHubEvent()

    data class NavigateToRegisteredPromotionNotInProgress(
            val promotionId: String
    ) : AccountHubEvent()

    data class NavigateToCoBrandWebView(val url: String) : AccountHubEvent()
    data class CopyOfferDetails(val destinationUrl: String?) : AccountHubEvent()
    data class NavigateToShare(val text: String, val analyticsPageName: String) : AccountHubEvent()
    data class DisplayFullScreenProgressLoader(val isVisible: Boolean) : AccountHubEvent()
    data class NavigateToOfferDetails(val offerId: String, val pageName: String) : AccountHubEvent()

    data class NavigateToWelcomeToProgramScreen(
            val videoTitle: String,
            val videoUrl: String,
            val videoId: String,
            val shouldAutoplay: Boolean
    ) : AccountHubEvent()

    data class NavigateToBenefits(val levelCode: String) :
        AccountHubEvent()

    data object NavigateToRewardsHub : AccountHubEvent()

    data object NavigateToAccountActivity : AccountHubEvent()
    data object NavigateToExploreHotels : AccountHubEvent()
    data object NavigateToNightsDetail : AccountHubEvent()
    data object NavigateToAnnualQualifyingSpendInfo : AccountHubEvent()

    data object NavigateToMyMemberCard : AccountHubEvent()
    data object NavigateToBookAStay : AccountHubEvent()
    data object NavigateToPromotionLanding : AccountHubEvent()
    data object NavigateToTrips : AccountHubEvent()

    data object RewardsOnboardingGetStartedClicked : AccountHubEvent()

    data object NavigateToProfileHub : AccountHubEvent()

    data object ShowNewFeatureOnboarding : AccountHubEvent()

    data object NavigateToExpiredReminderDialog : AccountHubEvent()

    data class NavigateToEarnSummary(val propertyCode: String, val brandCode: String) : AccountHubEvent()
    data class NavigateToDialerEvent(val phoneNumber: String) : AccountHubEvent()

    data object NavigateToWishList: AccountHubEvent()

    data class NavigateToHotelDetail(val propertyCode: String) : AccountHubEvent()
    data object NavigateToSearchFlow : AccountHubEvent()

    data class NavigateToEarnPoints(
            val isPageEnabled: Boolean,
            val url: String,
            val pageType: EarnRedeemType
    ) : AccountHubEvent()

    data class NavigateToRedeemPoints(
            val isPageEnabled: Boolean,
            val url: String,
            val pageType: EarnRedeemType
    ) : AccountHubEvent()

    data object NavigateToWalletDetail : AccountHubEvent()
    data object OnGiftCardsClick : AccountHubEvent()
}

enum class AccountHubApiError(val id: Int) {
    ARC_DEM(0),
    USER_INFO(1)
}
