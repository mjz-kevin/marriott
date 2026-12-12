package com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl

import androidx.test.uiautomator.UiObject
import androidx.test.uiautomator.UiScrollable
import com.marriott.mrt.uiautomation.helper.findElementByRId
import com.marriott.mrt.uiautomation.helper.findElementByRIdAndChildId
import com.marriott.mrt.uiautomation.helper.findElementByRIdAndChildText
import com.marriott.mrt.uiautomation.helper.findElementByRIdAndText
import com.marriott.mrt.uiautomation.helper.findElementByText
import com.marriott.mrt.uiautomation.helper.findScrollableElementByRId
import com.marriott.mrt.uiautomation.pages.accountpages.LifetimeStatusPage

class LifetimeStatusPageImpl : LifetimeStatusPage {

    override fun backButton(): UiObject {
        return findElementByRId("backButton")
    }

    override fun shareButton(): UiObject {
        return findElementByRId("shareButton")
    }

    override fun pageTitle(): UiObject {
        return findElementByRIdAndText("pageTitle","终生会籍资格")
    }

    override fun nextTierStatus(): UiObject {
        return findElementByRId("nextTierStatus")
    }

    override fun totalNumberOfNightsStayed1(): UiObject {
        return findElementByRIdAndChildId("progressBarCell1", "totalNights")
    }

    override fun maxNumberOfNights1(): UiObject {
        return findElementByRIdAndChildId("progressBarCell1", "maxNights")
    }

    override fun totalNumberOfNightsStayed2(): UiObject {
        return findElementByRIdAndChildId("progressBarCell2", "totalNights")
    }

    override fun maxNumberOfNights2(): UiObject {
        return findElementByRIdAndChildId("progressBarCell2", "maxNights")
    }

    override fun nightsStayedLabel1(): UiObject {
        return findElementByRIdAndChildText("progressBarCell1", "住宿晚数")
    }

    override fun nightsStayedLabel2(): UiObject {
        return findElementByRIdAndChildText("progressBarCell2", "获享尊贵银卡及以上会籍的年数")
    }

    override fun aboutLifeTimeAwardsLabel(): UiObject {
        return findElementByText("关于终生会籍礼遇")
    }

    override fun aboutLifetimeAwardsDescription(): UiObject {
        return findElementByRId("aboutLifetimeAwardsDescription")
    }

    override fun achievingLifetimeStatusLabel(): UiObject {
        return findElementByText("获享终生会籍")
    }

    override fun lifetimeSilverEliteLabel(): UiObject {
        return findElementByText("尊贵银卡终生会员")
    }

    override fun lifetimeSilverEliteDescription(): UiObject {
        return findElementByText("加入迄今累积 250 个有效房晚 + 已获 5 年尊贵会籍")
    }

    override fun lifetimeGoldEliteLabel(): UiObject {
        return findElementByText("尊贵金卡终生会员")
    }

    override fun lifetimeGoldEliteDescription(): UiObject {
        return findElementByText("加入迄今累积 400 个有效房晚 + 已获 7 年尊贵金卡会籍或更高级别")
    }

    override fun lifetimePlatinumEliteLabel(): UiObject {
        return findElementByText("尊贵白金卡终生会员")
    }

    override fun lifetimePlatinumEliteDescription(): UiObject {
        return findElementByText("加入迄今累积 600 个有效房晚 + 已获 10 年尊贵白金卡会籍")
    }

    override fun yourLifetimeStatisticsLabel(): UiObject {
        return findElementByText("您的终生会籍统计")
    }

    override fun yearsAsSilverGoldPlatinumLabel(): UiObject {
        return findElementByText("获享银卡、金卡或白金卡会籍的年数")
    }

    override fun yearsAsSilverGoldPlatinumNumberOfYears(): UiObject {
        return findElementByRId("silverGoldPlatinumYear")
    }

    override fun yearsAsGoldPlatinumLabel(): UiObject {
        return findElementByText("获享金卡或白金卡会籍的年数")
    }

    override fun yearsAsGoldPlatinumNumberOfYears(): UiObject {
        return findElementByRId("goldPlatinumYear")
    }

    override fun yearsAsPlatinumLabel(): UiObject {
        return findElementByText("获享白金卡会籍的年数")
    }

    override fun yearsAsPlatinumNumberOfYears(): UiObject {
        return findElementByRId("platinumYear")
    }

    override fun gotItButton(): UiObject {
        return findElementByRId("gotItButton")
    }

    override fun pageScroll(): UiScrollable {
        return findScrollableElementByRId("pageScroll")
    }
}