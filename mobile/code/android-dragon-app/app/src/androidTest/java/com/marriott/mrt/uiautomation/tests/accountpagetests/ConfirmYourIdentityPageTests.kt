package com.marriott.mrt.uiautomation.tests.accountpagetests

import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.AccountHubPageImpl
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.ConfirmYourIdentityPageImpl
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.EnterVerificationCodePageImpl
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.ProfileHubPageImpl
import com.marriott.mrt.uiautomation.pages.accountpages.AccountHubPage
import com.marriott.mrt.uiautomation.pages.accountpages.ConfirmYourIdentityPage
import com.marriott.mrt.uiautomation.pages.accountpages.EnterVerificationCodePage
import com.marriott.mrt.uiautomation.pages.accountpages.ProfileHubPage
import org.junit.Assert
import org.junit.Test

class ConfirmYourIdentityPageTests : Flows() {

    @Test
    fun confirmYourIdentityPage_elementVerification() {
        stubFeatureFlags("featureFlags/featureFlagsMRT403False.json", 200)
        accessNewUserAccountStub()
        personalInfoPageStub()
        accountHubPageAccessAsSignedInUser(newUser, idPhrase1)

        // Access Confirm Your Identity Screen
        val accountHubPage: AccountHubPage = AccountHubPageImpl()
        Assert.assertTrue(accountHubPage.profileHubButton().waitForExists(2000))
        accountHubPage.profileHubButton().click()
        val profileHub: ProfileHubPage = ProfileHubPageImpl()
        profileHub.personalInfo().click()

        // Verify Confirm Your Identity Elements
        val confirmId: ConfirmYourIdentityPage = ConfirmYourIdentityPageImpl()
        confirmId.pageTitle().waitForExists(2000)
        Assert.assertTrue(confirmId.pageTitle().waitForExists(6000))
        Assert.assertTrue(confirmId.backButton().exists())
        Assert.assertTrue(confirmId.pageSubTitle().exists())
        Assert.assertTrue(
                confirmId.pageSubTitle().text == ("我们将发送验证码来确保是您本人在操作。")
        )
        Assert.assertTrue(confirmId.cantAccessCodeButton().exists())
        Assert.assertTrue(confirmId.emailRadioButton().exists())
        Assert.assertTrue(confirmId.termsOfUseLink().exists())
        Assert.assertTrue(confirmId.messageAndDataRatesLabel().exists())
        Assert.assertTrue(confirmId.sendCodeButton().exists())
        // Can't Access Code Sheet Verification
        confirmId.cantAccessCodeButton().click()
        confirmId.cantAccessCodeSheetTitle().waitForExists(3000)
        Assert.assertTrue(confirmId.cantAccessCodeSheetTitle().text == ("无法收到该码？"))
        Assert.assertTrue(confirmId.cantAccessCodeSheetCloseButton().exists())
        Assert.assertTrue(confirmId.cantAccessCodeSheetDescription().exists())
        Assert.assertTrue(confirmId.cantAccessCodeSheetContactUsButton().exists())
        confirmId.cantAccessCodeSheetCloseButton().click()
        confirmId.sendCodeButton().click()

        val enterVerification: EnterVerificationCodePage = EnterVerificationCodePageImpl()
        enterVerification.pageTitle().waitForExists(3000)

    }
}