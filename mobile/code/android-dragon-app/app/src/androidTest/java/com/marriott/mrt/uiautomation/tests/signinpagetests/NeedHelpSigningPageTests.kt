package com.marriott.mrt.uiautomation.tests.signinpagetests

import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.OnboardingPageImpl
import com.marriott.mrt.uiautomation.pageimpl.signinpagesimpl.NeedHelpSigningPageImpl
import com.marriott.mrt.uiautomation.pageimpl.signinpagesimpl.SignInPageImpl
import com.marriott.mrt.uiautomation.pages.OnboardingPage
import com.marriott.mrt.uiautomation.pages.signinpages.NeedHelpSigningPage
import com.marriott.mrt.uiautomation.pages.signinpages.SignInPage
import org.junit.Assert
import org.junit.Test

class NeedHelpSigningPageTests : Flows() {

    @Test
    fun needHelpSigning_elementVerification() {

        val onboardingPage: OnboardingPage = OnboardingPageImpl()
        onboardingPage.clickAgreeConsentIfDisplayed()
        onboardingPage.signInButton().waitForExists(15000)
        onboardingPage.signInButton().click()
        // Verify the sign in page elements
        val signInPage: SignInPage = SignInPageImpl()
        signInPage.pageTitle().waitForExists(3000)
        signInPage.needHelpSigningInButton().click()
        val needHelpPage: NeedHelpSigningPage = NeedHelpSigningPageImpl()

        Assert.assertTrue(needHelpPage.pageTitle().waitForExists(3000))
        Assert.assertTrue(needHelpPage.backButton().exists())
        Assert.assertTrue(needHelpPage.forgotPasswordLabel().exists())
        Assert.assertTrue(needHelpPage.forgotPasswordDescription().exists())
        Assert.assertTrue(needHelpPage.needToActivateYourAccountLabel().exists())
        Assert.assertTrue(needHelpPage.needToActivateYourAccountDescription().exists())
        Assert.assertTrue(needHelpPage.forgotMemberNumberLabel().exists())
        Assert.assertTrue(needHelpPage.forgotMemberNumberDescription().exists())
        Assert.assertTrue(needHelpPage.forgotEmailLabel().exists())
        Assert.assertTrue(needHelpPage.forgotEmailPhoneNumber().exists())
        Assert.assertTrue(needHelpPage.needMoreHelpLabel().exists())
        Assert.assertTrue(needHelpPage.customerSupport().exists())

    }

    /**
     *@jira: CNAPP-735
     */
    @Test
    fun needHelpSigning_forgotEmailVerification() {

        val onboardingPage: OnboardingPage = OnboardingPageImpl()
        onboardingPage.clickAgreeConsentIfDisplayed()
        onboardingPage.signInButton().waitForExists(15000)
        onboardingPage.signInButton().click()
        // Verify the sign in page elements
        val signInPage: SignInPage = SignInPageImpl()
        signInPage.pageTitle().waitForExists(3000)
        signInPage.needHelpSigningInButton().click()
        val needHelpPage: NeedHelpSigningPage = NeedHelpSigningPageImpl()

        Assert.assertEquals("忘记电邮地址？",needHelpPage.forgotEmailLabel().text)
        Assert.assertEquals("请致电400 688 9889联系我们。 ",needHelpPage.forgotEmailPhoneNumber().text)

    }
}
