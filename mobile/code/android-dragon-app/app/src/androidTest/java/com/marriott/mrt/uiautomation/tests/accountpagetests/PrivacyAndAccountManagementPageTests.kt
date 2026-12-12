package com.marriott.mrt.uiautomation.tests.accountpagetests

import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.AccountHubPageImpl
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.PrivacyAccountManagementPageImpl
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.ProfileHubPageImpl
import com.marriott.mrt.uiautomation.pages.accountpages.AccountHubPage
import com.marriott.mrt.uiautomation.pages.accountpages.PrivacyAccountManagementPage
import com.marriott.mrt.uiautomation.pages.accountpages.ProfileHubPage
import org.junit.Assert
import org.junit.Test

class PrivacyAndAccountManagementPageTests : Flows() {

    @Test
    fun privacyAccountManagement_verification() {
        accessPlatinumUserAccountStub()
        accountHubPageAccessAsSignedInUser(platinumUser, idPhrase1)
        val accountHubPage: AccountHubPage = AccountHubPageImpl()
        Assert.assertTrue(accountHubPage.memberName().waitForExists(5000))
        accountHubPage.profileHubButton().click()
        val profileHub: ProfileHubPage = ProfileHubPageImpl()
        profileHub.profileHubScroll().scrollToEnd(3)
        profileHub.privacyAccountManagement().waitForExists(2000)
        profileHub.privacyAccountManagement().click()
        // Verify the elements
        val privacyAccountPage: PrivacyAccountManagementPage = PrivacyAccountManagementPageImpl()
        Assert.assertTrue(privacyAccountPage.pageTitle().waitForExists(3000))
        Assert.assertTrue(privacyAccountPage.pageTitle().text == ("隐私和账户管理"))
        Assert.assertTrue(privacyAccountPage.yourPrivacyChoiceButton().exists())
        Assert.assertTrue(privacyAccountPage.dataPrivacyCenterButton().exists())
        Assert.assertTrue(privacyAccountPage.termsAndConditionsButton().exists())
        Assert.assertTrue(privacyAccountPage.thirdPartyLicensingButton().exists())
        Assert.assertTrue(privacyAccountPage.californiaNoticeOfFinancialButton().exists())
        Assert.assertTrue(privacyAccountPage.cancelOrDeleteAccountButton().exists())

    }
}
//CNAPP-386- "test cant verify the chrome page