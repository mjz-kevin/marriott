package com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl

import androidx.test.uiautomator.UiObject
import androidx.test.uiautomator.UiScrollable
import com.marriott.mrt.uiautomation.helper.findElementByRId
import com.marriott.mrt.uiautomation.helper.findElementByRIdAndText
import com.marriott.mrt.uiautomation.helper.findElementByText
import com.marriott.mrt.uiautomation.helper.findScrollableElementByRId
import com.marriott.mrt.uiautomation.pages.accountpages.NightsActivityPage

class NightsActivityPageImpl : NightsActivityPage {

    override fun backButton(): UiObject {
        return findElementByRId("backButton")
    }

    override fun pageTitle(): UiObject {
        return findElementByRId("pageTitle")
    }

    override fun memberLevel(): UiObject {
        return findElementByRId("memberLevel")
    }

    override fun nightsStatusTitle(): UiObject {
        return findElementByRId("nightsStatusTitle")
    }

    override fun nightsStatusInfo(): UiObject {
        return findElementByRId("nightsStatusDescription")
    }

    override fun previewBenefitLink(): UiObject {
        return findElementByRId("previewBenefitLink")
    }

    override fun nightsTotalLabel(): UiObject {
        return findElementByText("房晚总数")
    }

    override fun yearDropDown(): UiObject {
        return findElementByRId("yearDropDown")
    }

    override fun nightsStayedLabel(): UiObject {
        return findElementByText("住宿晚数")
    }

    override fun nightsStayedCount(): UiObject {
        return findElementByRId("nightsStayCount")
    }

    override fun paidLabel(): UiObject {
        return findElementByRIdAndText("rowText", "已付")
    }

    override fun paidCount(count: String): UiObject {
        return findElementByRIdAndText("rowCount", count)
    }

    override fun redeemedLabel(): UiObject {
        return findElementByRIdAndText("rowText", "优惠券兑换")
    }

    override fun redeemCount(count: String): UiObject {
        return findElementByRIdAndText("rowCount", count)
    }

    override fun bonusNightsLabel(): UiObject {
        return findElementByText("奖励晚数")
    }

    override fun bonusNightCount(): UiObject {
        return findElementByRId("bonusNightsCount")
    }

    override fun promotionalLabel(): UiObject {
        return findElementByRIdAndText("rowText", "推广活动")
    }

    override fun promotionalCount(count: String): UiObject {
        return findElementByRIdAndText("rowCount", count)
    }

    override fun marriottCreditCardLabel(): UiObject {
        return findElementByRIdAndText("rowText", "万豪旅享家信用卡")
    }

    override fun marriottCreditCardCount(count: String): UiObject {
        return findElementByRIdAndText("rowCount", count)
    }

    override fun marriottEventsLabel(): UiObject {
        return findElementByRIdAndText("rowText", "万豪旅享家“Events”会务计划")
    }

    override fun marriottEventsCount(count: String): UiObject {
        return findElementByRIdAndText("rowCount", count)
    }

    override fun yearTotalNightsLabel(): UiObject {
        return findElementByRId("yearTotalNights")
    }

    override fun yearTotalNightsCount(): UiObject {
        return findElementByRId("totalNightsCount")
    }

    override fun totalQualifiedSpendLabel(): UiObject {
        return findElementByRIdAndText("rowText", "合格消费总额")
    }

    override fun totalQualifiedSpendCount(count: String): UiObject {
        return findElementByRIdAndText("rowCount", count)
    }

    override fun seeAllAccountActivityLink(): UiObject {
        return findElementByRId("seeAllActivityLink")
    }

    override fun seeLifeTimeStatusProgressLink(): UiObject {
        return findElementByRId("seeLifetimeStatusProgressLink")
    }

    override fun missingPastStayButton(): UiObject {
        return findElementByRId("missingPastDayLink")
    }

    override fun toolTipCloseButton(): UiObject {
        return findElementByRId("closeToolTip")
    }

    override fun toolTipTitle(): UiObject {
        return findElementByRId("toolTipTitle")
    }

    override fun toolTipDescription(): UiObject {
        return findElementByRId("toolTipDescription")
    }

    override fun toolTipBulletPoint(text: String): UiObject {
        return findElementByRIdAndText("toolTipBpText", text)
    }

    override fun toolTipTextLink(): UiObject {
        return findElementByRId("toolTipTextLink")
    }

    override fun pageScroll(): UiScrollable {
        return findScrollableElementByRId("pageScroll")
    }
}