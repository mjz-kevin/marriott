package com.marriott.mrt.uiautomation.tests.accountpagetests

import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.AccountHubPageImpl
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.MemberSupportPageImpl
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.ProfileHubPageImpl
import com.marriott.mrt.uiautomation.pages.accountpages.AccountHubPage
import com.marriott.mrt.uiautomation.pages.accountpages.MemberSupportPage
import com.marriott.mrt.uiautomation.pages.accountpages.ProfileHubPage
import org.junit.Assert
import org.junit.Test

class MemberSupportPageTests : Flows() {

    private val errorMessage =
            "非常抱歉，当前无法提供具体的联系方式。请稍后再次查看。"

    @Test
    fun memberSupportPage_elementsVerification() {
        accessNewUserAccountStub()
        accountHubPageAccessAsSignedInUser(newUser, idPhrase1)
        val accountHubPage: AccountHubPage = AccountHubPageImpl()
        Assert.assertTrue(accountHubPage.memberName().waitForExists(5000))
        accountHubPage.profileHubButton().click()
        val profileHub: ProfileHubPage = ProfileHubPageImpl()
        profileHub.profileHubScroll().scrollToEnd(3)
        profileHub.memberSupport().waitForExists(5000)
        profileHub.memberSupport().click()
        // Verify the screen with pre existing cards available on the screen
        val supportPage: MemberSupportPage = MemberSupportPageImpl()
        Assert.assertTrue(supportPage.pageTitle().waitForExists(5000))
        Assert.assertTrue(supportPage.pageTitle().text == ("会员支持服务"))
        Assert.assertTrue(supportPage.visitHelpCenterButton().exists())
        Assert.assertTrue(supportPage.giveUsFeedbackButton().exists())

    }

    @Test
    fun memberSupportPage_ambassadorUser() {
        accessAmbassadorUserAccountStub()
        accountHubPageAccessAsSignedInUser(ambassadorUser, idPhrase2)
        val accountHubPage: AccountHubPage = AccountHubPageImpl()
        Assert.assertTrue(accountHubPage.memberName().waitForExists(5000))
        accountHubPage.profileHubButton().click()
        val profileHub: ProfileHubPage = ProfileHubPageImpl()
        profileHub.profileHubScroll().scrollToEnd(3)
        profileHub.memberSupport().waitForExists(5000)
        profileHub.memberSupport().click()
        // Verify the screen with pre existing cards available on the screen
        val supportPage: MemberSupportPage = MemberSupportPageImpl()
        Assert.assertTrue(supportPage.pageTitle().waitForExists(5000))
        Assert.assertTrue(supportPage.pageTitle().text == ("会员支持服务"))
        Assert.assertTrue(supportPage.ambassadorServiceLabel().exists())
        Assert.assertTrue(supportPage.personalAmbassadorLabel().exists())
        Assert.assertTrue(supportPage.ambassadorServiceErrorMessage().text == (errorMessage))
        Assert.assertTrue(supportPage.anytimeAmbassadorTeamLabel().exists())
        Assert.assertTrue(supportPage.available247Label().text == ("全天 24 小时提供"))
        Assert.assertTrue(supportPage.callTollFreeLink().exists())
        Assert.assertTrue(supportPage.emailUsLink().exists())
        Assert.assertTrue(supportPage.visitHelpCenterButton().exists())
        Assert.assertTrue(supportPage.giveUsFeedbackButton().exists())

    }
}
