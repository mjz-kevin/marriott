package com.marriott.mrt.uiautomation.tests.accountpagetests

import org.junit.Assert
import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.AccountHubPageImpl
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.ProfileHubPageImpl
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.SignedOutPageImpl
import com.marriott.mrt.uiautomation.pages.accountpages.AccountHubPage
import com.marriott.mrt.uiautomation.pages.accountpages.ProfileHubPage
import com.marriott.mrt.uiautomation.pages.accountpages.SignedOutPage
import org.junit.Test

class SignedOutPageTests : Flows() {


    @Test
    fun signedOutPage_elementVerification() {
        accessPlatinumUserAccountStub()
        accountHubPageAccessAsSignedInUser(platinumUser, idPhrase1)
        val accountHubPage: AccountHubPage = AccountHubPageImpl()
        Assert.assertTrue(accountHubPage.memberName().waitForExists(5000))
        accountHubPage.profileHubButton().click()
        val profileHub: ProfileHubPage = ProfileHubPageImpl()
        profileHub.profileHubScroll().scrollToEnd(4)
        profileHub.signOut().waitForExists(1000)
        profileHub.signOut().click()
        profileHub.signOutWindowSignOutButton().click()

        // Verify Profile Hub Page Elements - Header
        val signedOutPage : SignedOutPage = SignedOutPageImpl()
        Assert.assertTrue(signedOutPage.titleText().waitForExists(10000))
        Assert.assertTrue(signedOutPage.subTitleText().exists())
        Assert.assertTrue(signedOutPage.signInButton().waitForExists(5000))
        Assert.assertTrue(signedOutPage.joinMarriottButton().exists())

    }
}