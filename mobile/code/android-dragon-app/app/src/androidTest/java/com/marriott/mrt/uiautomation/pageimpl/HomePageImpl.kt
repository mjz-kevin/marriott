package com.marriott.mrt.uiautomation.pageimpl

import androidx.test.uiautomator.UiObject
import androidx.test.uiautomator.UiScrollable
import com.marriott.mrt.uiautomation.helper.BasePage
import com.marriott.mrt.uiautomation.helper.findElementByContentDescriptionAndInstance
import com.marriott.mrt.uiautomation.helper.findElementByRId
import com.marriott.mrt.uiautomation.helper.findElementByRIdAndChildId
import com.marriott.mrt.uiautomation.helper.findElementByRIdAndInstance
import com.marriott.mrt.uiautomation.helper.findElementByResourceId
import com.marriott.mrt.uiautomation.helper.findElementByText
import com.marriott.mrt.uiautomation.helper.findScrollableElementByRId
import com.marriott.mrt.uiautomation.pages.HomePage

class HomePageImpl : HomePage, BasePage() {

    override fun marriottLogo(): UiObject {
        return findElementByRId("logoImage")
    }

    override fun searchFieldSignedOutState(): UiObject {
        return findElementByResourceId("home_signed_out_state_search_bar_include")
    }

    override fun searchFieldSignedInState(): UiObject {
        return findElementByRId("searchFieldSignedInState")
    }

    override fun signedOutStateTitleText(): UiObject {
        return findElementByText("与我们一路同行")
    }

    override fun signedOutStateSubTitleText(): UiObject {
        return findElementByText("加入即享精彩礼遇，住宿即得丰厚奖励")
    }

    override fun signedOutStateSearchHubTipMessage(): UiObject {
        return findElementByText("展开以选择使用积分或者特别房价")
    }

    override fun joinMarriottButton(): UiObject {
        return findElementByRId("joinMarriottButton")
    }

    override fun signInButton(): UiObject {
        return findElementByRId("signInButton")
    }

    override fun heroHeadlineAd(): UiObject {
        return findElementByRId("headlineText")
    }

    override fun bookNowButton(): UiObject {
        return findElementByRId("bookNowButton")
    }

    override fun memberNameGreeting(): UiObject {
        return findElementByRId("userGreeting")
    }

    override fun memberStatus(): UiObject {
        return findElementByRId("memberStatus")
    }

    override fun memberPoints(): UiObject {
        return findElementByRId("points")
    }

    override fun starIcon(): UiObject {
        return findElementByRId("starIcon")
    }

    override fun numberOfNights(): UiObject {
        return findElementByRId("numberOfNights")
    }

    override fun memberNextLevel(): UiObject {
        return findElementByRId("nextMemberLevel")
    }

    override fun currentLocation(): UiObject {
        return findElementByRId("location")
    }

    override fun bookingStartDate(): UiObject {
        return findElementByRId("startDate")
    }

    override fun bookingEndDate(): UiObject {
        return findElementByRId("endDate")
    }

    override fun tooltipExpandCollapse(): UiObject {
        return findElementByRId("tooltipExpandCollapseButton")
    }

    override fun findHotelButton(): UiObject {
        return findElementByRId("findHotelButton")
    }

    override fun tooltipLocationIcon(): UiObject {
        return findElementByRId("tooltipLocationIcon")
    }

    override fun tooltipCurrentLocation(): UiObject {
        return findElementByRId("tooltipLocation")
    }

    override fun tooltipLocationSearchIcon(): UiObject {
        return findElementByRId("tooltipLocationSearchIcon")
    }

    override fun tooltipStartDate(): UiObject {
        return findElementByRId("tooltipStartDate")
    }

    override fun tooltipStartDayOfTheWeek(): UiObject {
        return findElementByRId("tooltipStartDayOfTheWeek")
    }

    override fun tooltipEndDate(): UiObject {
        return findElementByRId("tooltipEndDate")
    }

    override fun tooltipEndDayOfTheWeek(): UiObject {
        return findElementByRId("tooltipEndDayOfTheWeek")
    }

    override fun tooltipUserIcon(): UiObject {
        return findElementByRId("tooltipUserIcon")
    }

    override fun tooltipRoomAndGuestInfo(): UiObject {
        return findElementByRId("tooltipRoomAndGuest")
    }

    override fun tooltipSpecialRateButton(): UiObject {
        return findElementByRId("tooltipSpecialRate")
    }

    override fun tooltipUsePointsButton(): UiObject {
        return findElementByRId("tooltipUsePoints")
    }

    override fun dropDownDescriptionText(): UiObject {
        return findElementByText("展开以选择使用积分或者特别房价")
    }

    override fun bottomSheetCloseButton(): UiObject {
        return findElementByRId("close")
    }

    override fun bottomSheetMarriottImage(): UiObject {
        return findElementByRId("notificationImage")
    }

    override fun bottomSheetTitle(): UiObject {
        return findElementByRId("notificationTitle")
    }

    override fun bottomSheetSubTitle(): UiObject {
        return findElementByRId("notificationSubTitle")
    }

    override fun bottomSheetNewOffersCheckBox(): UiObject {
        return findElementByRIdAndChildId("notificationCheckBox", "checkbox")
    }

    override fun bottomSheetNewOffersCheckBoxText(): UiObject {
        return findElementByRIdAndChildId("notificationCheckBox", "checkboxText")
    }

    override fun bottomSheetCTA(): UiObject {
        return findElementByRId("notificationCTA")
    }

    override fun closeNotificationIfExist() {
        if (bottomSheetCloseButton().waitForExists(10000))
            bottomSheetCloseButton().click()

    }

    override fun mfaNotificationCloseButton(): UiObject {
        return findElementByRId("close")
    }

    override fun categoryTitle(text: String): UiObject {
        return findElementByText(text)
    }

    override fun promoTitle(instance: Int): UiObject {
        return findElementByRIdAndInstance("newPromoTitle", instance)
    }

    override fun promoTitleText(text: String): UiObject {
        return findElementByText(text)
    }

    override fun promoSubTitle(instance: Int): UiObject {
        return findElementByContentDescriptionAndInstance("androidTextView", instance)
    }

    override fun promoDetailsButton(instance: Int): UiObject {
        return findElementByRIdAndInstance("detailsButton", instance)
    }

    override fun promoRegisterButton(instance: Int): UiObject {
        return findElementByRIdAndInstance("registerButton", instance)
    }

    override fun promoScroll(): UiScrollable {
        return findScrollableElementByRId("standardPromoScroll").setAsHorizontalList()
    }

    override fun pageScroll(): UiScrollable {
        return findScrollableElementByRId("homePageScroll")
    }

    override fun closeMfaNotificationIfExist() {

        if (mfaNotificationCloseButton().waitForExists(3000))
            mfaNotificationCloseButton().click()

    }

}