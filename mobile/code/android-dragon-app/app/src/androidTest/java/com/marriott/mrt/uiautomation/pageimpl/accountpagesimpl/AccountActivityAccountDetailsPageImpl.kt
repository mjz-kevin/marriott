package com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl

import androidx.test.uiautomator.UiObject
import androidx.test.uiautomator.UiScrollable
import com.marriott.mrt.uiautomation.helper.findElementByRId
import com.marriott.mrt.uiautomation.helper.findElementByRIdAndInstance
import com.marriott.mrt.uiautomation.helper.findElementByText
import com.marriott.mrt.uiautomation.helper.findElementByTextAndInstance
import com.marriott.mrt.uiautomation.helper.findScrollableElementByRId
import com.marriott.mrt.uiautomation.pages.accountpages.AccountActivityAccountDetailsPage

class AccountActivityAccountDetailsPageImpl : AccountActivityAccountDetailsPage {

    override fun backButton(): UiObject {
        return findElementByRId("backButton")
    }

    override fun favoriteButton(): UiObject {
        return findElementByRId("favoriteButton")
    }

    override fun date(): UiObject {
        return findElementByRId("overLineText")
    }

    override fun hotelName(): UiObject {
        return findElementByRId("pageTitle")
    }

    override fun nightsLabel(): UiObject {
        return findElementByText("晚")
    }

    override fun numberOfNights(): UiObject {
        return findElementByRId("numberOfNights")
    }

    override fun pointsEarnedLabel(): UiObject {
        return findElementByText("已赚取积分")
    }

    override fun numberOfPointsEarned(): UiObject {
        return findElementByRId("points")
    }

    override fun numberOfBasicPoints(): UiObject {
        return findElementByRId("basicPoints")
    }

    override fun numberOfEliteMemberRewardsPoints(): UiObject {
        return findElementByRId("eliteMemberRewardsPoints")
    }

    override fun numberOfBonusPoints(): UiObject {
        return findElementByRId("bonusPoints")
    }

    override fun hotelBillLabel(instance: Int): UiObject {
        return findElementByTextAndInstance("酒店账单", instance)
    }

    override fun hotelBillAmount(instance: Int): UiObject {
        return findElementByRIdAndInstance("billAmount", instance)
    }

    override fun hotelBillConfirmationNumber(instance: Int): UiObject {
        return findElementByRIdAndInstance("confirmationNumber", instance)
    }

    override fun addressLabel(): UiObject {
        return findElementByText("地址")
    }

    override fun hotelAddress(): UiObject {
        return findElementByRId("hotelAddress")
    }

    override fun hotelPhoneNumber(): UiObject {
        return findElementByRId("hotelPhoneNumber")
    }

    override fun mapButton(): UiObject {
        return findElementByRId("directionButton")
    }

    override fun stayAgainButton(): UiObject {
        return findElementByRId("primaryButton")
    }

    override fun pageScroll(): UiScrollable {
        return findScrollableElementByRId("accountDetailsPageScroll")
    }
}