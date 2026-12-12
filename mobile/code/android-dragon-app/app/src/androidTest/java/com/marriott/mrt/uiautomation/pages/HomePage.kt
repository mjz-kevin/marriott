package com.marriott.mrt.uiautomation.pages

import androidx.test.uiautomator.UiObject
import androidx.test.uiautomator.UiScrollable

interface HomePage {
    fun searchFieldSignedOutState(): UiObject
    fun searchFieldSignedInState(): UiObject
    fun signedOutStateTitleText(): UiObject
    fun signedOutStateSubTitleText(): UiObject
    fun signedOutStateSearchHubTipMessage(): UiObject
    fun joinMarriottButton(): UiObject
    fun signInButton(): UiObject
    fun marriottLogo(): UiObject
    fun heroHeadlineAd(): UiObject
    fun bookNowButton(): UiObject
    fun memberNameGreeting(): UiObject
    fun memberStatus(): UiObject
    fun memberPoints(): UiObject
    fun starIcon(): UiObject
    fun numberOfNights(): UiObject
    fun memberNextLevel(): UiObject
    fun currentLocation(): UiObject
    fun bookingStartDate(): UiObject
    fun bookingEndDate(): UiObject
    fun tooltipExpandCollapse(): UiObject
    fun findHotelButton(): UiObject
    fun tooltipLocationIcon(): UiObject
    fun tooltipCurrentLocation(): UiObject
    fun tooltipLocationSearchIcon(): UiObject
    fun tooltipStartDate(): UiObject
    fun tooltipStartDayOfTheWeek(): UiObject
    fun tooltipEndDate(): UiObject
    fun tooltipEndDayOfTheWeek(): UiObject
    fun tooltipUserIcon(): UiObject
    fun tooltipRoomAndGuestInfo(): UiObject
    fun tooltipSpecialRateButton(): UiObject
    fun tooltipUsePointsButton(): UiObject
    fun dropDownDescriptionText(): UiObject
    fun bottomSheetCloseButton(): UiObject
    fun bottomSheetMarriottImage(): UiObject
    fun bottomSheetTitle(): UiObject
    fun bottomSheetSubTitle(): UiObject
    fun bottomSheetNewOffersCheckBox(): UiObject
    fun bottomSheetNewOffersCheckBoxText(): UiObject
    fun bottomSheetCTA(): UiObject
    fun closeNotificationIfExist()
    fun closeMfaNotificationIfExist()
    fun pageScroll(): UiScrollable
    fun mfaNotificationCloseButton(): UiObject
    fun categoryTitle(text: String): UiObject
    fun promoTitle(instance: Int): UiObject
    fun promoTitleText(text: String): UiObject
    fun promoSubTitle(instance: Int): UiObject
    fun promoDetailsButton(instance: Int): UiObject
    fun promoRegisterButton(instance: Int): UiObject
    fun promoScroll(): UiScrollable


}