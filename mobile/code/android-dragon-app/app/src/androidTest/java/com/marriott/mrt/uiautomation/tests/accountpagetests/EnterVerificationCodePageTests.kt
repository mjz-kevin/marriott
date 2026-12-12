package com.marriott.mrt.uiautomation.tests.accountpagetests

import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.AccountHubPageImpl
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.ConfirmYourIdentityPageImpl
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.EnterVerificationCodePageImpl
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.PersonalInformationPageImpl
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.ProfileHubPageImpl
import com.marriott.mrt.uiautomation.pages.accountpages.AccountHubPage
import com.marriott.mrt.uiautomation.pages.accountpages.ConfirmYourIdentityPage
import com.marriott.mrt.uiautomation.pages.accountpages.EnterVerificationCodePage
import com.marriott.mrt.uiautomation.pages.accountpages.PersonalInformationPage
import com.marriott.mrt.uiautomation.pages.accountpages.ProfileHubPage
import org.junit.Assert
import org.junit.Test

class EnterVerificationCodePageTests : Flows() {

    @Test
    fun enterVerificationCodePage_elementVerification() {
        stubFeatureFlags("featureFlags/featureFlagsMRT403False.json", 200)
        accessNewUserAccountStub()
        personalInfoPageStub()
        accountHubPageAccessAsSignedInUser(newUser, idPhrase1)

        val accountHubPage: AccountHubPage = AccountHubPageImpl()
        Assert.assertTrue(accountHubPage.profileHubButton().waitForExists(2000))
        accountHubPage.profileHubButton().click()
        val profileHub: ProfileHubPage = ProfileHubPageImpl()
        profileHub.personalInfo().click()

        val confirmId: ConfirmYourIdentityPage = ConfirmYourIdentityPageImpl()
        confirmId.pageTitle().waitForExists(2000)
        confirmId.sendCodeButton().click()

        // Verify the page elements
        val enterCodePage: EnterVerificationCodePage = EnterVerificationCodePageImpl()
        Assert.assertTrue(enterCodePage.pageTitle().waitForExists(6000))
        Assert.assertTrue(enterCodePage.backButton().exists())
        Assert.assertTrue(enterCodePage.pageSubTitle().exists())
        Assert.assertTrue(enterCodePage.verificationField().exists())
        Assert.assertTrue(enterCodePage.requestNewOneLink().exists())
        Assert.assertTrue(enterCodePage.verifyButton().exists())

        // Error verification - Stub error response
        stubValidateCustomerOneTimePassword("common-validateCustomerOneTimePasswordFail.json", 200)
        enterCodePage.verifyButton().click()
        enterCodePage.errorMessage().waitForExists(2000)
        Assert.assertTrue(enterCodePage.errorMessage().text == ("验证码错误。"))
        enterCodePage.verificationField().setText("44444")
        Thread.sleep(500)
        enterCodePage.verifyButton().click()
        enterCodePage.errorMessage().waitForExists(2000)
        Assert.assertTrue(enterCodePage.errorMessage().text == ("密码无效"))

        // Enter valid code and assert user is on Personal info page
        stubValidateCustomerOneTimePassword("common-validateCustomerOneTimePasswordSuccess.json", 200)
        enterCodePage.verifyButton().click()
        val personalInfo : PersonalInformationPage = PersonalInformationPageImpl()
        Assert.assertTrue(personalInfo.pageTitle().waitForExists(5000))

    }
}
