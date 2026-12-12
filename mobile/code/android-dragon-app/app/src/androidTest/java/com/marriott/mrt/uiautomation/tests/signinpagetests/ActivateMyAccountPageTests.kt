package com.marriott.mrt.uiautomation.tests.signinpagetests

import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.OnboardingPageImpl
import com.marriott.mrt.uiautomation.pageimpl.signinpagesimpl.ActivateMyAccountPageImpl
import com.marriott.mrt.uiautomation.pageimpl.signinpagesimpl.NeedHelpSigningPageImpl
import com.marriott.mrt.uiautomation.pageimpl.signinpagesimpl.SignInPageImpl
import com.marriott.mrt.uiautomation.pages.OnboardingPage
import com.marriott.mrt.uiautomation.pages.signinpages.ActivateMyAccountPage
import com.marriott.mrt.uiautomation.pages.signinpages.NeedHelpSigningPage
import com.marriott.mrt.uiautomation.pages.signinpages.SignInPage
import org.junit.Assert
import org.junit.Test

class ActivateMyAccountPageTests : Flows() {

    @Test
    fun activateMyAccount_elementVerification() {

        val onboardingPage: OnboardingPage = OnboardingPageImpl()
        onboardingPage.clickAgreeConsentIfDisplayed()
        onboardingPage.signInButton().waitForExists(15000)
        onboardingPage.signInButton().click()
        // Verify the sign in page elements
        val signInPage: SignInPage = SignInPageImpl()
        signInPage.pageTitle().waitForExists(3000)
        signInPage.needHelpSigningInButton().click()
        val needHelpPage: NeedHelpSigningPage = NeedHelpSigningPageImpl()
        needHelpPage.needToActivateYourAccountLabel().waitForExists(3000)
        needHelpPage.needToActivateYourAccountLabel().click()
        // Verify page elements
        val activateAccount: ActivateMyAccountPage = ActivateMyAccountPageImpl()
        Assert.assertTrue(activateAccount.pageTitle().waitForExists(4000))
        Assert.assertTrue(activateAccount.closeButton().exists())
        Assert.assertTrue(activateAccount.step1Of2Label().exists())
        Assert.assertTrue(activateAccount.memberNumberField().exists())
        Assert.assertTrue(activateAccount.firstNameField().exists())
        Assert.assertTrue(activateAccount.lastNameField().exists())
        Assert.assertTrue(activateAccount.countyRegionField().exists())
        Assert.assertTrue(activateAccount.continueButton().exists())
        Assert.assertTrue(activateAccount.needMoreHelpLabel().exists())
        Assert.assertTrue(activateAccount.visitHelpCenterButton().exists())
        Assert.assertTrue(activateAccount.dataPrivacyCenterButton().exists())
        // Tool Tip
        activateAccount.memberNumberFieldToolTipButton().click()
        Assert.assertTrue(activateAccount.toolTipTitle().waitForExists(1000))
        Assert.assertTrue(activateAccount.toolTipTitle().text == ("忘记会员编号？"))
        Assert.assertTrue(
                activateAccount.toolTipSubTitle().text == ("通过电子邮件查询您的会员编号。")
        )
        Assert.assertTrue(activateAccount.toolTipCloseButton().exists())

    }

    /**
     *@jira: CNAPP-765
     */
    @Test
    fun activateMyAccount_errMsgWithExistingMemberNumber() {

        val onboardingPage: OnboardingPage = OnboardingPageImpl()
        onboardingPage.clickAgreeConsentIfDisplayed()
        onboardingPage.signInButton().waitForExists(15000)
        onboardingPage.signInButton().click()
        // Verify the sign in page elements
        val signInPage: SignInPage = SignInPageImpl()
        signInPage.pageTitle().waitForExists(3000)
        signInPage.needHelpSigningInButton().click()
        val needHelpPage: NeedHelpSigningPage = NeedHelpSigningPageImpl()
        needHelpPage.needToActivateYourAccountLabel().waitForExists(3000)
        needHelpPage.needToActivateYourAccountLabel().click()
        // Verify page elements
        val activateAccount: ActivateMyAccountPage = ActivateMyAccountPageImpl()
        activateAccount.pageTitle().waitForExists(4000)
        activateAccount.memberNumberField().setText("606931196")
        activateAccount.lastNameField().setText("John")
        activateAccount.firstNameField().setText("Rambo")
        stubAccountActivationReadiness("common-accountActivationReadiness.json", 200)
        activateAccount.continueButton().click()

        activateAccount.toastText().waitForExists(5000)
        Assert.assertEquals(
                "您所输入的会员编号已激活。请登录或重设您的密码。", activateAccount.toastText().text
        )
        Assert.assertTrue(activateAccount.cancelButton().exists())
        Assert.assertTrue(activateAccount.signInButton().exists())
        activateAccount.signInButton().click()
        signInPage.pageTitle().waitForExists(3000)

    }
}
