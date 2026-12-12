package com.marriott.mrt.uiautomation.pages.accountpages

import androidx.test.uiautomator.UiObject
import androidx.test.uiautomator.UiScrollable

interface AccountHubPage {
    // Header
    fun memberName(): UiObject
    fun enrollmentDate(): UiObject
    fun profileHubButton(): UiObject
    fun qrCodeButton(): UiObject

    // Arc Tile Section
    fun statusImage(): UiObject
    fun yourLevelButton(): UiObject
    fun memberStatusText(): UiObject
    fun exclusiveBenefitButton(): UiObject
    fun numberOfNights(): UiObject
    fun nightsThisYearButton(): UiObject
    fun viewAccountActivityButton(): UiObject
    fun noStayAnimatedImage(): UiObject
    fun noStayText(): UiObject
    fun dotLevelInformation(text: String): UiObject


    // Quick Access Section
    fun quickAccessAccountActivityButton(): UiObject
    fun quickAccessMyRewardsButton(): UiObject
    fun quickAccessMyTripsButton(): UiObject
    fun quickAccessWishlistButton(): UiObject
    fun quickAccessCustomerSupportButton(): UiObject
    fun quickAccessButtonText(text: String): UiObject

    // Points Section
    fun pointsBalanceLabel(): UiObject
    fun pointExpirationDate(): UiObject
    fun expiringSoonLabel(): UiObject
    fun pointsTotalBalance(): UiObject
    fun earnPoint(text: String): UiObject
    fun redeemPoints(text: String): UiObject
    fun buyGiftPoints(text: String): UiObject
    fun transferPoints(text: String): UiObject

    // Promotion & Offers
    fun promoAndOffersTitle(): UiObject
    fun viewMoreButton(): UiObject
    fun promoInProgressTitleText(): UiObject
    fun promoInProgressEndDate(): UiObject
    fun promoInProgressNights(): UiObject
    fun promoInProgressBar(): UiObject

    // New Promo
    fun newPromoTileTitle(instance: Int): UiObject
    fun newPromoTileSubTitle(instance: Int): UiObject
    fun newPromoTileDetailsButton(instance: Int): UiObject
    fun newPromoTileRegisterButton(instance: Int): UiObject

    // Standard Promo Section
    fun standardPromoTitleText(): UiObject
    fun standardPromoSubTitleText(): UiObject
    fun standardPromoScrollWindow(): UiScrollable
    fun welcomeToProgramLabel(): UiObject

    fun tapDismissIfExist()
    fun pointsScrollWindow(): UiScrollable
    fun accountPageScroll(): UiScrollable

    // Pop Up window
    fun popUpViewDetailsButton(): UiObject
    fun popUpRegisterButton(): UiObject
    fun popUpShareButton(): UiObject
    fun popUpIcon(instance: Int): UiObject


    // Bottom sheet
    fun bottomSheetCloseButton(): UiObject
    fun bottomSheetTitle(): UiObject
    fun bottomSheetSubTitle(): UiObject
    fun bottomSheetCTA(): UiObject
    fun closeNotificationWindowIfExist()

}