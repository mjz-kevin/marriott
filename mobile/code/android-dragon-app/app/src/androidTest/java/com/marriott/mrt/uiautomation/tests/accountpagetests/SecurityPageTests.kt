package com.marriott.mrt.uiautomation.tests.accountpagetests

import org.junit.Assert
import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.AccountHubPageImpl
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.ProfileHubPageImpl
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.SecurityPageImpl
import com.marriott.mrt.uiautomation.pages.accountpages.AccountHubPage
import com.marriott.mrt.uiautomation.pages.accountpages.ProfileHubPage
import com.marriott.mrt.uiautomation.pages.accountpages.SecurityPage
import org.junit.Test

class SecurityPageTests : Flows() {


    @Test
    fun securityPage_elementsVerification() {
        accessPlatinumUserAccountStub()
        accountHubPageAccessAsSignedInUser(platinumUser, idPhrase1)
        val accountHubPage: AccountHubPage = AccountHubPageImpl()
        Assert.assertTrue(accountHubPage.memberName().waitForExists(5000))
        accountHubPage.profileHubButton().click()
        val profileHub: ProfileHubPage = ProfileHubPageImpl()
        profileHub.profileHubScroll().scrollToEnd(5)
        profileHub.security().waitForExists(2000)
        profileHub.security().click()
        // Verify the screen with pre existing cards available on the screen
        val securityPage: SecurityPage = SecurityPageImpl()
        Assert.assertTrue(securityPage.pageTitle().waitForExists(3000))
        Assert.assertTrue(securityPage.pageTitle().text == ("安全"))
        Assert.assertTrue(securityPage.backButton().exists())
        Assert.assertTrue(securityPage.enhanceSecurityLabel().exists())
        Assert.assertTrue(securityPage.enhanceSecurityDescription().exists())
        Assert.assertFalse(securityPage.enhanceSecuritySwitch().isChecked())
        Assert.assertTrue(securityPage.biometricsLabel().exists())
        Assert.assertFalse(securityPage.biometricsSwitch().isChecked())
        securityPage.biometricsSwitch().click()
        Thread.sleep(1000)
        Assert.assertTrue(securityPage.biometricsSwitch().isChecked())

    }
}