package com.marriott.mrt.uiautomation.tests.signinpagetests

import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.OnboardingPageImpl
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.AccountHubPageImpl
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.ProfileHubPageImpl
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.SignedOutPageImpl
import com.marriott.mrt.uiautomation.pageimpl.signinpagesimpl.NeedHelpSigningPageImpl
import com.marriott.mrt.uiautomation.pageimpl.signinpagesimpl.ResetPasswordPageImpl
import com.marriott.mrt.uiautomation.pageimpl.signinpagesimpl.SignInPageImpl
import com.marriott.mrt.uiautomation.pages.OnboardingPage
import com.marriott.mrt.uiautomation.pages.accountpages.AccountHubPage
import com.marriott.mrt.uiautomation.pages.accountpages.ProfileHubPage
import com.marriott.mrt.uiautomation.pages.accountpages.SignedOutPage
import com.marriott.mrt.uiautomation.pages.signinpages.NeedHelpSigningPage
import com.marriott.mrt.uiautomation.pages.signinpages.ResetPasswordPage
import com.marriott.mrt.uiautomation.pages.signinpages.SignInPage
import org.junit.Assert
import org.junit.Test

class ResetPasswordPageTests  : Flows() {

    @Test
    fun resetPassword_elementVerification() {

        val onboardingPage: OnboardingPage = OnboardingPageImpl()
        onboardingPage.clickAgreeConsentIfDisplayed()
        onboardingPage.signInButton().waitForExists(15000)
        onboardingPage.signInButton().click()
        // Verify the sign in page elements
        val signInPage: SignInPage = SignInPageImpl()
        signInPage.pageTitle().waitForExists(3000)
        signInPage.needHelpSigningInButton().click()
        val needHelpPage : NeedHelpSigningPage = NeedHelpSigningPageImpl()
        needHelpPage.forgotPasswordLabel().waitForExists(3000)
        needHelpPage.forgotPasswordLabel().click()
        val resetPassword : ResetPasswordPage = ResetPasswordPageImpl()
        Assert.assertTrue(resetPassword.pageTitle().waitForExists(2000))
        Assert.assertTrue(resetPassword.backButton().waitForExists(2000))
        Assert.assertTrue(resetPassword.emailOrMemberNumberField().exists())
        Assert.assertTrue(resetPassword.firstNameField().exists())
        Assert.assertTrue(resetPassword.lastNameField().exists())
        Assert.assertTrue(resetPassword.countyRegionField().exists())
        Assert.assertTrue(resetPassword.resetPasswordInstructions().exists())
        Assert.assertTrue(resetPassword.submitButton().exists())
        Assert.assertTrue(resetPassword.needMoreHelpLabel().exists())
        Assert.assertTrue(resetPassword.visitHelpCenterButton().exists())

    }

    /**
    *@jira: CNAPP-744
     */
    @Test
    fun resetPassword_verifyMemberNumber_NotPrefilled() {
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
        Assert.assertTrue(signedOutPage.subTitleText().waitForExists(10000))
        signedOutPage.signInButton().click()
        val signInPage: SignInPage = SignInPageImpl()
        signInPage.pageTitle().waitForExists(3000)
        signInPage.needHelpSigningInButton().click()
        val needHelpPage: NeedHelpSigningPage = NeedHelpSigningPageImpl()

        Assert.assertTrue(needHelpPage.pageTitle().waitForExists(3000))
        needHelpPage.forgotPasswordLabel().click()

        val resetPassword : ResetPasswordPage = ResetPasswordPageImpl()
        Assert.assertTrue(resetPassword.pageTitle().waitForExists(5000))
        Assert.assertTrue(resetPassword.emailOrMemberNumberField().exists())
        Assert.assertTrue(resetPassword.emailOrMemberNumberField().text == "")
    }

    /**
     *@jira: CNAPP-740
     */
    @Test
    fun resetPassword_verifyMemberNumber_Prefilled() {

        val onboardingPage: OnboardingPage = OnboardingPageImpl()
        onboardingPage.clickAgreeConsentIfDisplayed()
        onboardingPage.signInButton().waitForExists(15000)
        onboardingPage.signInButton().click()
        // Verify the sign in page elements
        val signInPage: SignInPage = SignInPageImpl()
        signInPage.pageTitle().waitForExists(3000)
        signInPage.emailField().setText(newUser)
        signInPage.needHelpSigningInButton().click()
        val needHelpPage : NeedHelpSigningPage = NeedHelpSigningPageImpl()
        needHelpPage.forgotPasswordLabel().waitForExists(3000)
        needHelpPage.forgotPasswordLabel().click()
        val resetPassword : ResetPasswordPage = ResetPasswordPageImpl()
        Assert.assertTrue(resetPassword.pageTitle().waitForExists(5000))
        Assert.assertTrue(resetPassword.emailOrMemberNumberField().exists())
        Assert.assertTrue(resetPassword.emailOrMemberNumberField().text != "")
        Assert.assertTrue(resetPassword.emailOrMemberNumberField().text == newUser)

    }

    /**
     *@jira: CNAPP-380
     */
    @Test
    fun resetPassword_lookupMemberNumberLinkVerification() {

        val onboardingPage: OnboardingPage = OnboardingPageImpl()
        onboardingPage.clickAgreeConsentIfDisplayed()
        onboardingPage.signInButton().waitForExists(15000)
        onboardingPage.signInButton().click()
        // Verify the sign in page elements
        val signInPage: SignInPage = SignInPageImpl()
        signInPage.pageTitle().waitForExists(3000)
        signInPage.needHelpSigningInButton().click()
        val needHelpPage : NeedHelpSigningPage = NeedHelpSigningPageImpl()
        needHelpPage.forgotPasswordLabel().waitForExists(3000)
        needHelpPage.forgotPasswordLabel().click()
        val resetPassword : ResetPasswordPage = ResetPasswordPageImpl()
        Assert.assertTrue(resetPassword.pageTitle().waitForExists(2000))
        Assert.assertTrue(resetPassword.emailOrMemberNumberFieldIcon().exists())
        resetPassword.emailOrMemberNumberFieldIcon().click()
        //Verify Lookup Member Number Link Popup
        Assert.assertTrue(resetPassword.description().waitForExists((2000)))

    }

}