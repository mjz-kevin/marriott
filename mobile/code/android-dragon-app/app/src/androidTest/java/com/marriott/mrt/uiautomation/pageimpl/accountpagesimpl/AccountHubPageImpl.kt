package com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl

import androidx.test.uiautomator.UiObject
import androidx.test.uiautomator.UiScrollable
import com.marriott.mrt.uiautomation.helper.BasePage
import com.marriott.mrt.uiautomation.helper.findElementByRId
import com.marriott.mrt.uiautomation.helper.findElementByRIdAndChildText
import com.marriott.mrt.uiautomation.helper.findElementByRIdAndInstance
import com.marriott.mrt.uiautomation.helper.findElementByRIdAndText
import com.marriott.mrt.uiautomation.helper.findElementByResourceId
import com.marriott.mrt.uiautomation.helper.findElementByText
import com.marriott.mrt.uiautomation.helper.findScrollableElementByRId
import com.marriott.mrt.uiautomation.pages.accountpages.AccountHubPage

class AccountHubPageImpl : AccountHubPage, BasePage() {

    override fun memberName(): UiObject {
        return findElementByRId("memberName")
    }

    override fun enrollmentDate(): UiObject {
        return findElementByRId("enrollmentDate")
    }

    override fun profileHubButton(): UiObject {
        return findElementByRId("profileImage")
    }

    override fun qrCodeButton(): UiObject {
        return findElementByRId("QrCodeButton")
    }

    override fun statusImage(): UiObject {
        return findElementByRId("statusImage")
    }

    override fun yourLevelButton(): UiObject {
        return findElementByRId("statusImage")
    }

    override fun memberStatusText(): UiObject {
        return findElementByRId("memberLevelText")
    }

    override fun exclusiveBenefitButton(): UiObject {
        return findElementByRId("exclusiveBenefitButton")
    }

    override fun numberOfNights(): UiObject {
        return findElementByRId("numberOfNights")
    }

    override fun nightsThisYearButton(): UiObject {
        return findElementByRId("nightsDetailsButton")
    }

    override fun viewAccountActivityButton(): UiObject {
        return findElementByRId("viewAccountActivityButton")
    }

    override fun noStayAnimatedImage(): UiObject {
        return findElementByRId("animatedImage")
    }

    override fun noStayText(): UiObject {
        return findElementByRId("noStayText")
    }

    override fun dotLevelInformation(text: String): UiObject {
        return findElementByRIdAndChildText("dotLevelInformation", text)
    }

    override fun quickAccessAccountActivityButton(): UiObject {
        return findElementByRIdAndInstance("quickAccessButton", 0)

    }

    override fun quickAccessMyRewardsButton(): UiObject {
        return findElementByRIdAndInstance("quickAccessButton", 1)
    }

    override fun quickAccessMyTripsButton(): UiObject {
        return findElementByRIdAndInstance("quickAccessButton", 2)
    }

    override fun quickAccessWishlistButton(): UiObject {
        return findElementByRIdAndInstance("quickAccessButton", 3)
    }

    override fun quickAccessCustomerSupportButton(): UiObject {
        return findElementByRIdAndInstance("quickAccessButton", 4)
    }

    override fun pointsBalanceLabel(): UiObject {
        return findElementByRId("pointBalanceLabel")
    }

    override fun pointExpirationDate(): UiObject {
        return findElementByRId("balanceExpiryDate")
    }

    override fun expiringSoonLabel(): UiObject {
        return findElementByRId("expiringSoonLabel")
    }

    override fun pointsTotalBalance(): UiObject {
        return findElementByRId("pointsBalance")
    }

    override fun earnPoint(text: String): UiObject {
        return findElementByRIdAndText("pointsCarouselCardText", text)
    }

    override fun redeemPoints(text: String): UiObject {
        return findElementByRIdAndText("pointsCarouselCardText", text)
    }

    override fun buyGiftPoints(text: String): UiObject {
        return findElementByRIdAndText("pointsCarouselCardText", text)
    }

    override fun transferPoints(text: String): UiObject {
        return findElementByRIdAndText("pointsCarouselCardText", text)
    }

    override fun promoAndOffersTitle(): UiObject {
        return findElementByRIdAndText("promoOfferTitle", "推广和优惠")
    }

    override fun viewMoreButton(): UiObject {
        return findElementByText("查看更多")
    }

    override fun promoInProgressTitleText(): UiObject {
        return findElementByRId("progressPromoTitle")
    }

    override fun promoInProgressEndDate(): UiObject {
        return findElementByRId("progressPromoEndDate")
    }

    override fun promoInProgressNights(): UiObject {
        return findElementByRId("progressPromoNoOfStay")
    }

    override fun promoInProgressBar(): UiObject {
        return findElementByRId("progressPromoBar")
    }

    override fun newPromoTileTitle(instance: Int): UiObject {
        return findElementByRIdAndInstance("newPromoTitle", instance)
    }

    override fun newPromoTileSubTitle(instance: Int): UiObject {
        return findElementByRIdAndInstance("newPromoSubTitle", instance)
    }

    override fun newPromoTileDetailsButton(instance: Int): UiObject {
        return findElementByRIdAndInstance("detailsButton", instance)
    }

    override fun newPromoTileRegisterButton(instance: Int): UiObject {
        return findElementByRIdAndInstance("registerButton", instance)
    }

    override fun standardPromoTitleText(): UiObject {
        return findElementByRId("standardPromoTitle")
    }

    override fun standardPromoSubTitleText(): UiObject {
        return findElementByRId("standardPromoSubTitle")
    }

    override fun standardPromoScrollWindow(): UiScrollable {
        return findScrollableElementByRId("standardPromoScroll")
    }

    override fun welcomeToProgramLabel(): UiObject {
        return findElementByRId("welcomeHeaderText")
    }

    override fun quickAccessButtonText(text: String): UiObject {
        return findElementByRIdAndChildText("quickAccessButton", text)
    }

    override fun tapDismissIfExist() {
        while (true) {
            val dismiss = findElementByText("Dismiss")
            if (dismiss.waitForExists(5000)) {
                dismiss.click()
                Thread.sleep(2000) // Small delay to allow UI to update
            } else {
                break
            }
        }
    }

    override fun pointsScrollWindow(): UiScrollable {
        return findScrollableElementByRId("pointsSectionWindow")
    }

    override fun accountPageScroll(): UiScrollable {
        return findScrollableElementByRId("accountPageScroll")
    }

    override fun popUpViewDetailsButton(): UiObject {
        return findElementByRIdAndText("popUpTitle", "查看详情")
    }

    override fun popUpRegisterButton(): UiObject {
        return findElementByRIdAndText("popUpTitle", "登记参与")
    }

    override fun popUpShareButton(): UiObject {
        return findElementByRIdAndText("popUpTitle", "分享")
    }

    override fun popUpIcon(instance: Int): UiObject {
        return findElementByRIdAndInstance("popUpIcon", instance)
    }

    override fun bottomSheetCloseButton(): UiObject {
        return findElementByResourceId("point_expired_reminder_close_imageview")
    }

    override fun bottomSheetTitle(): UiObject {
        return findElementByResourceId("point_expired_reminder_title_textview")
    }

    override fun bottomSheetSubTitle(): UiObject {
        return findElementByResourceId("point_expired_reminder_content_textview")
    }

    override fun bottomSheetCTA(): UiObject {
        return findElementByResourceId("feature_highlights_next_button")
    }

    override fun closeNotificationWindowIfExist() {
        while (true) {
            val close = bottomSheetCloseButton()
            if (close.waitForExists(2000)) {
                close.click()
            } else {
                break
            }
        }
    }
}