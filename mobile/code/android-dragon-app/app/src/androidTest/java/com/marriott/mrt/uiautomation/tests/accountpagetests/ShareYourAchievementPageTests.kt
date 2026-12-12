package com.marriott.mrt.uiautomation.tests.accountpagetests

import org.junit.Assert
import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.AccountHubPageImpl
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.LifetimeStatusPageImpl
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.ProfileHubPageImpl
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.ShareYourAchievementPageImpl
import com.marriott.mrt.uiautomation.pages.accountpages.AccountHubPage
import com.marriott.mrt.uiautomation.pages.accountpages.LifetimeStatusPage
import com.marriott.mrt.uiautomation.pages.accountpages.ProfileHubPage
import com.marriott.mrt.uiautomation.pages.accountpages.ShareYourAchievementPage
import org.junit.Test

class ShareYourAchievementPageTests : Flows() {

    private val description =
            "精彩体验值得炫！这份速览卡片汇总了迄今为止您在万豪旅享家所取得的非凡成绩，精彩体验值得与大家分享。"

    @Test
    fun shareAchievementPage_elementsVerification() {
        accessPlatinumUserAccountStub()
        accountHubPageAccessAsSignedInUser(platinumUser, idPhrase1)

        val accountHubPage: AccountHubPage = AccountHubPageImpl()
        Assert.assertTrue(accountHubPage.memberName().waitForExists(5000))
        accountHubPage.profileHubButton().click()
        val profileHub: ProfileHubPage = ProfileHubPageImpl()
        profileHub.lifetimeProgressLabel().waitForExists(2000)
        profileHub.lifetimeProgressLabel().click()
        val lifetimeStatusPage: LifetimeStatusPage = LifetimeStatusPageImpl()
        lifetimeStatusPage.shareButton().waitForExists(2000)
        lifetimeStatusPage.shareButton().click()
        // Verify the elements
        val shareAchievementPage: ShareYourAchievementPage = ShareYourAchievementPageImpl()
        shareAchievementPage.pageTitle().waitForExists(5000)
        Assert.assertTrue(shareAchievementPage.pageTitle().exists())
        Assert.assertTrue(shareAchievementPage.closeButton().exists())
        Assert.assertTrue(shareAchievementPage.shareAchievementDescription().text == (description))
        // Card Elements
        Assert.assertTrue(shareAchievementPage.statusLevel().text == ("尊贵白金卡会员"))
        Assert.assertTrue(shareAchievementPage.totalPointsLabel().exists())
        Assert.assertTrue(shareAchievementPage.totalPoint().exists())
        Assert.assertTrue(shareAchievementPage.nightsThisYearLabel().exists())
        Assert.assertTrue(shareAchievementPage.totalNightsThisYear().exists())
        Assert.assertTrue(shareAchievementPage.loyaltyYearsLabel().exists())
        Assert.assertTrue(shareAchievementPage.numberOfLoyaltyYear().exists())
        Assert.assertTrue(shareAchievementPage.lifetimeNightsLabel().exists())
        Assert.assertTrue(shareAchievementPage.numberOfLifetimeNights().exists())
        Assert.assertTrue(shareAchievementPage.shareButton().exists())

    }
}
