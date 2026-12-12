package com.marriott.mrt.uiautomation.tests.accountpagetests

import org.junit.Assert
import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.AccountHubPageImpl
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.LifetimeStatusPageImpl
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.ProfileHubPageImpl
import com.marriott.mrt.uiautomation.pages.accountpages.AccountHubPage
import com.marriott.mrt.uiautomation.pages.accountpages.LifetimeStatusPage
import com.marriott.mrt.uiautomation.pages.accountpages.ProfileHubPage
import org.junit.Test

class LifetimeStatusPageTests : Flows() {
    private val description =
            "让礼遇永久相随。您的积分将永不过期，而您现有永久会籍的全部礼遇也将永远伴您畅行。"

    @Test
    fun lifetimeStatusPage_elementsVerification() {
        accessPlatinumUserAccountStub()
        accountHubPageAccessAsSignedInUser(platinumUser, idPhrase1)
        val accountHubPage: AccountHubPage = AccountHubPageImpl()
        Assert.assertTrue(accountHubPage.memberName().waitForExists(5000))
        accountHubPage.profileHubButton().click()
        val profileHub: ProfileHubPage = ProfileHubPageImpl()
        profileHub.lifetimeProgressLabel().waitForExists(5000)
        profileHub.lifetimeProgressLabel().click()

        // Verify the screen with pre existing cards available on the screen
        val lifetimeStatusPage: LifetimeStatusPage = LifetimeStatusPageImpl()
        Assert.assertTrue(lifetimeStatusPage.pageTitle().waitForExists(5000))
        Assert.assertTrue(lifetimeStatusPage.backButton().exists())
        Assert.assertTrue(lifetimeStatusPage.shareButton().exists())
        Assert.assertTrue(lifetimeStatusPage.nextTierStatus().exists())
        Assert.assertTrue(lifetimeStatusPage.nightsStayedLabel1().exists())
        Assert.assertTrue(lifetimeStatusPage.totalNumberOfNightsStayed1().text == ("55"))
        Assert.assertTrue(lifetimeStatusPage.maxNumberOfNights1().text == ("250"))
        Assert.assertTrue(lifetimeStatusPage.nightsStayedLabel2().exists())
        Assert.assertTrue(lifetimeStatusPage.totalNumberOfNightsStayed2().text == ("2"))
        Assert.assertTrue(lifetimeStatusPage.maxNumberOfNights2().text == ("5"))

        // About Lifetime Awards
        lifetimeStatusPage.pageScroll().scrollToEnd(4)
        Assert.assertTrue(lifetimeStatusPage.aboutLifeTimeAwardsLabel().waitForExists(2000))
        Assert.assertTrue(
                lifetimeStatusPage.aboutLifetimeAwardsDescription().text == (description)
        )
        Assert.assertTrue(lifetimeStatusPage.achievingLifetimeStatusLabel().exists())
        Assert.assertTrue(lifetimeStatusPage.lifetimeSilverEliteLabel().exists())
        Assert.assertTrue(lifetimeStatusPage.lifetimeSilverEliteDescription().exists())
        Assert.assertTrue(lifetimeStatusPage.lifetimeGoldEliteLabel().exists())
        Assert.assertTrue(lifetimeStatusPage.lifetimeGoldEliteDescription().exists())
        Assert.assertTrue(lifetimeStatusPage.lifetimePlatinumEliteLabel().waitForExists(2000))
        Assert.assertTrue(lifetimeStatusPage.lifetimePlatinumEliteDescription().waitForExists(1000))
        // Lifetime Statistics
        Assert.assertTrue(lifetimeStatusPage.yearsAsSilverGoldPlatinumLabel().exists())
        Assert.assertTrue(lifetimeStatusPage.yearsAsSilverGoldPlatinumNumberOfYears().text == ("2"))
        Assert.assertTrue(lifetimeStatusPage.yearsAsGoldPlatinumLabel().exists())
        Assert.assertTrue(lifetimeStatusPage.yearsAsGoldPlatinumNumberOfYears().text == ("2"))
        Assert.assertTrue(lifetimeStatusPage.yearsAsPlatinumLabel().exists())
        Assert.assertTrue(lifetimeStatusPage.yearsAsPlatinumNumberOfYears().text == ("2"))
        Assert.assertTrue(lifetimeStatusPage.gotItButton().exists())
        // got it button action
        lifetimeStatusPage.gotItButton().click()
        Assert.assertTrue(profileHub.memberName().waitForExists(2000))

    }
}