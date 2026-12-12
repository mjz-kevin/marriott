package com.marriott.mrt.uiautomation.tests.signinpagetests

import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.OnboardingPageImpl
import com.marriott.mrt.uiautomation.pageimpl.signinpagesimpl.LookUpMemberNumberPageImpl
import com.marriott.mrt.uiautomation.pageimpl.signinpagesimpl.NeedHelpSigningPageImpl
import com.marriott.mrt.uiautomation.pageimpl.signinpagesimpl.SignInPageImpl
import com.marriott.mrt.uiautomation.pages.OnboardingPage
import com.marriott.mrt.uiautomation.pages.signinpages.LookUpMemberNumberPage
import com.marriott.mrt.uiautomation.pages.signinpages.NeedHelpSigningPage
import com.marriott.mrt.uiautomation.pages.signinpages.SignInPage
import org.junit.Assert
import org.junit.Test

class LookUpMemberNumberPageTests : Flows() {

    @Test
    fun lookUpMemberNumberPage_verification() {

        val onboardingPage: OnboardingPage = OnboardingPageImpl()
        onboardingPage.clickAgreeConsentIfDisplayed()
        onboardingPage.signInButton().waitForExists(25000)
        onboardingPage.signInButton().click()
        // Verify the sign in page elements
        val signInPage: SignInPage = SignInPageImpl()
        signInPage.pageTitle().waitForExists(3000)
        signInPage.needHelpSigningInButton().click()
        val needHelpPage: NeedHelpSigningPage = NeedHelpSigningPageImpl()
        needHelpPage.forgotMemberNumberLabel().click()
        val lookUpMember: LookUpMemberNumberPage = LookUpMemberNumberPageImpl()
        Assert.assertTrue(lookUpMember.pageTitle().waitForExists(5000))
        Assert.assertTrue(lookUpMember.backButton().exists())
        Assert.assertTrue(lookUpMember.emailField().exists())
        Assert.assertTrue(lookUpMember.firstNameField().exists())
        Assert.assertTrue(lookUpMember.lastNameField().exists())
       // Assert.assertTrue(lookUpMember.countyRegionLabel().exists())
        Assert.assertTrue(lookUpMember.countyRegionField().exists())
        Assert.assertTrue(lookUpMember.instructionsForNumber().exists())
        Assert.assertTrue(lookUpMember.submitButton().exists())
        Assert.assertTrue(lookUpMember.needMoreHelpLabel().exists())
        Assert.assertTrue(lookUpMember.visitHelpCenterButton().exists())
        Assert.assertTrue(lookUpMember.dataPrivacyCenterButton().exists())

    }

    @Test
    fun lookUpMemberNumberPage_Action() {

        val onboardingPage: OnboardingPage = OnboardingPageImpl()
        onboardingPage.clickAgreeConsentIfDisplayed()
        onboardingPage.signInButton().waitForExists(25000)
        onboardingPage.signInButton().click()
        // Verify the sign in page elements
        val signInPage: SignInPage = SignInPageImpl()
        signInPage.pageTitle().waitForExists(3000)
        signInPage.needHelpSigningInButton().click()
        val needHelpPage: NeedHelpSigningPage = NeedHelpSigningPageImpl()
        needHelpPage.forgotMemberNumberLabel().click()
        val lookUpMember: LookUpMemberNumberPage = LookUpMemberNumberPageImpl()
        Assert.assertTrue(lookUpMember.pageTitle().waitForExists(5000))
        // Enter the required info verify the account not found error
        stubLookupCustomerProfiles("lookupCustomerProfiles-ErrorNotFound.json",200)
        lookUpMember.emailField().setText("johnRambo@mailinator.com")
        lookUpMember.firstNameField().setText("john")
        lookUpMember.lastNameField().setText("rambo")
        lookUpMember.submitButton().click()
        Assert.assertTrue(lookUpMember.errorMessage("This information does not match your account.").waitForExists(5000))
        // Verify the server error message
        stubLookupCustomerProfiles("lookupCustomerProfiles-serverError.json", 200)
        lookUpMember.submitButton().click()
        Assert.assertTrue(lookUpMember.errorMessage("Service Unavailable").waitForExists(5000))
        // Verify the success response
        stubLookupCustomerProfiles("lookupCustomerProfiles-success.json", 200)
        lookUpMember.submitButton().click()
        Assert.assertTrue(lookUpMember.submitSuccessMessage("请查看您的电子邮件 我们已向您发送 johnRambo@mailinator.com 的关联会员编号。日后请使用该编号登录或重设密码。").waitForExists(5000))

    }
}