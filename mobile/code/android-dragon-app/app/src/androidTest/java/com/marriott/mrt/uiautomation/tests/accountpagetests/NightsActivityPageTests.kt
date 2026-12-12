package com.marriott.mrt.uiautomation.tests.accountpagetests

import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.AccountActivityPageImpl
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.AccountHubPageImpl
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.LifetimeStatusPageImpl
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.NightsActivityPageImpl
import com.marriott.mrt.uiautomation.pages.accountpages.AccountActivityPage
import com.marriott.mrt.uiautomation.pages.accountpages.AccountHubPage
import com.marriott.mrt.uiautomation.pages.accountpages.LifetimeStatusPage
import com.marriott.mrt.uiautomation.pages.accountpages.NightsActivityPage
import org.junit.Assert
import org.junit.Test

class NightsActivityPageTests : Flows() {
    private val bonusToolTipDescription =
            "奖励房晚指通过推广活动、万豪旅享家信用卡或万豪旅享家会务活动赚取的房晚。此类房晚与已住宿的房晚不同。"
    private val nightsStayedToolTipDescription =
            "在万豪旅享家旗下参与酒店于一个日历年内按合格房价支付或通过积分或奖励兑换并已完成的房晚。"
    private val missingStayDescription = "我们很愿意提供帮助。您的住宿未能体现可能存在这些原因："
    private val missingStayBP1 = "住宿信息可能需要至多两周时间更新才能体现"
    private val missingStayBP2 =
            "通过第三方网站或旅行社、以团体价格或使用礼券/奖励完成的预订不符合积分赚取条件"

    @Test
    fun nightsActivity_platinumUser_elementVerification() {
        accessPlatinumUserAccountStub()
        accountHubPageAccessAsSignedInUser(platinumUser, idPhrase1)
        val accountHubPage: AccountHubPage = AccountHubPageImpl()
        Assert.assertTrue(accountHubPage.nightsThisYearButton().waitForExists(5000))
        accountHubPage.nightsThisYearButton().click()
        val nightsActivity: NightsActivityPage = NightsActivityPageImpl()
        // Verify Elements - Top Section
        nightsActivity.pageTitle().waitForExists(3000)
        Assert.assertTrue(nightsActivity.pageTitle().text == ("房晚动态"))
        Assert.assertTrue(nightsActivity.memberLevel().text == ("您是尊贵白金卡会员"))

        // Total Nights Section
        Assert.assertTrue(nightsActivity.nightsTotalLabel().exists())
        Assert.assertTrue(nightsActivity.yearDropDown().exists())
        Assert.assertTrue(nightsActivity.nightsStayedLabel().exists())
        Assert.assertTrue(nightsActivity.nightsStayedCount().text == ("17"))
        Assert.assertTrue(nightsActivity.paidLabel().exists())
        Assert.assertTrue(nightsActivity.paidCount("11").exists())
        Assert.assertTrue(nightsActivity.redeemedLabel().exists())
        Assert.assertTrue(nightsActivity.redeemCount("6").exists())
        //
        Assert.assertTrue(nightsActivity.bonusNightsLabel().exists())
        Assert.assertTrue(nightsActivity.bonusNightCount().text == ("38"))
        Assert.assertTrue(nightsActivity.promotionalLabel().exists())
        Assert.assertTrue(nightsActivity.promotionalCount("38").exists())
        Assert.assertTrue(nightsActivity.marriottCreditCardLabel().exists())
        Assert.assertTrue(nightsActivity.marriottCreditCardCount("0").exists())
        Assert.assertTrue(nightsActivity.marriottEventsLabel().exists())
        Assert.assertTrue(nightsActivity.marriottEventsCount("0").exists())
        //
        Assert.assertTrue(nightsActivity.yearTotalNightsLabel().text == ("2025总晚数"))
        Assert.assertTrue(nightsActivity.yearTotalNightsCount().text == ("55"))
        Assert.assertTrue(nightsActivity.totalQualifiedSpendLabel().exists())
        Assert.assertTrue(nightsActivity.totalQualifiedSpendCount("$4,100 USD").exists())
        //
        nightsActivity.pageScroll().scrollToEnd(5)
        Assert.assertTrue(nightsActivity.seeAllAccountActivityLink().waitForExists(1000))
        Assert.assertTrue(nightsActivity.seeLifeTimeStatusProgressLink().waitForExists(1000))
        Assert.assertTrue(nightsActivity.missingPastStayButton().waitForExists(3000))

    }

    @Test
    fun nightsActivity_platinumUser_toolTipAndNav() {
        accessPlatinumUserAccountStub()
        accountHubPageAccessAsSignedInUser(platinumUser, idPhrase1)
        val accountHubPage: AccountHubPage = AccountHubPageImpl()
        Assert.assertTrue(accountHubPage.nightsThisYearButton().waitForExists(5000))
        accountHubPage.nightsThisYearButton().click()
        val nightsActivity: NightsActivityPage = NightsActivityPageImpl()
        // Verify Elements - Top Section
        nightsActivity.pageTitle().waitForExists(6000)

        // Night Stay tool Tip
        nightsActivity.nightsStayedLabel().click()
        nightsActivity.toolTipTitle().waitForExists(2000)
        Assert.assertTrue(nightsActivity.toolTipCloseButton().exists())
        Assert.assertTrue(nightsActivity.toolTipTitle().text == ("住宿晚数"))
        Assert.assertTrue(
                nightsActivity.toolTipDescription().text == (nightsStayedToolTipDescription)
        )
        nightsActivity.toolTipCloseButton().click()
        // Bonus Nights
        nightsActivity.bonusNightsLabel().click()
        nightsActivity.toolTipTitle().waitForExists(2000)
        Assert.assertTrue(nightsActivity.toolTipTitle().text == ("奖励晚数"))
        Assert.assertTrue(nightsActivity.toolTipDescription().text == (bonusToolTipDescription))
        nightsActivity.toolTipCloseButton().click()

        // See all account activity
        nightsActivity.seeAllAccountActivityLink().waitForExists(2000)
        nightsActivity.seeAllAccountActivityLink().click()
        val accountActivityPage: AccountActivityPage = AccountActivityPageImpl()
        Assert.assertTrue(accountActivityPage.pageTitle().waitForExists(3000))
        accountActivityPage.backButton().click()

        // lifetime status
        nightsActivity.pageScroll().scrollToEnd(3)
        nightsActivity.seeLifeTimeStatusProgressLink().waitForExists(2000)
        nightsActivity.seeLifeTimeStatusProgressLink().click()
        val lifetimeStatus: LifetimeStatusPage = LifetimeStatusPageImpl()
        Assert.assertTrue(lifetimeStatus.pageTitle().waitForExists(3000))
        lifetimeStatus.backButton().click()

        // Missing a past stay tooltip
        nightsActivity.missingPastStayButton().waitForExists(2000)
        nightsActivity.missingPastStayButton().click()
        nightsActivity.toolTipTitle().waitForExists(2000)
        Assert.assertTrue(nightsActivity.toolTipTitle().text == ("遗漏了住宿？"))
        Assert.assertTrue(nightsActivity.toolTipDescription().text == (missingStayDescription))
        Assert.assertTrue(nightsActivity.toolTipBulletPoint(missingStayBP1).exists())
        Assert.assertTrue(nightsActivity.toolTipBulletPoint(missingStayBP2).exists())
        nightsActivity.toolTipCloseButton().click()

    }
}
