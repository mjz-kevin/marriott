package com.marriott.mrt.uiautomation.tests.signinpagetests

import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.OnboardingPageImpl
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.AccountHubPageImpl
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.ProfileHubPageImpl
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.SignedOutPageImpl
import com.marriott.mrt.uiautomation.pageimpl.signinpagesimpl.JoinMarriottBonvoyPageImpl
import com.marriott.mrt.uiautomation.pageimpl.signinpagesimpl.SignInPageImpl
import com.marriott.mrt.uiautomation.pages.OnboardingPage
import com.marriott.mrt.uiautomation.pages.accountpages.AccountHubPage
import com.marriott.mrt.uiautomation.pages.accountpages.ProfileHubPage
import com.marriott.mrt.uiautomation.pages.accountpages.SignedOutPage
import com.marriott.mrt.uiautomation.pages.signinpages.JoinMarriottBonvoyPage
import com.marriott.mrt.uiautomation.pages.signinpages.SignInPage
import org.junit.Assert
import org.junit.Test

class SignInPageTests : Flows() {

    @Test
    fun signInPage_elementVerification() {

        val onboardingPage: OnboardingPage = OnboardingPageImpl()
        onboardingPage.clickAgreeConsentIfDisplayed()
        onboardingPage.signInButton().waitForExists(15000)
        onboardingPage.signInButton().click()
        // Verify the sign in page elements
        val signInPage: SignInPage = SignInPageImpl()
        signInPage.pageTitle().waitForExists(3000)
        Assert.assertTrue(signInPage.pageTitle().text == ("登录"))
        Assert.assertTrue(signInPage.closeButton().exists())
        Assert.assertTrue(signInPage.emailField().exists())
        Assert.assertTrue(signInPage.passwordField().exists())
        Assert.assertTrue(signInPage.showHidePasswordButton().exists())
        Assert.assertTrue(signInPage.enableBiometricsLabel().exists())
        Assert.assertFalse(signInPage.enableBiometricsToggle().isChecked())
        Assert.assertTrue(signInPage.quickLoginDropDown().text == ("Profile Description"))
        Assert.assertTrue(signInPage.signInButton().exists())
        Assert.assertTrue(signInPage.needHelpSigningInButton().exists())
        Assert.assertTrue(signInPage.joinMarriottButton().exists())
        Assert.assertTrue(signInPage.enjoyOurLowestRatesLabel().exists())
        Assert.assertTrue(signInPage.dataPrivacyCenterButton().exists())

    }

    @Test
    fun signInPage_errors() {

        val onboardingPage: OnboardingPage = OnboardingPageImpl()
        onboardingPage.clickAgreeConsentIfDisplayed()
        onboardingPage.signInButton().waitForExists(15000)
        onboardingPage.signInButton().click()
        val signInPage: SignInPage = SignInPageImpl()
        signInPage.pageTitle().waitForExists(3000)
        // wrong email and password error
        signInPage.emailField().setText("johnwrong@mailinator.com")
        signInPage.passwordField().setText("wrongPassword")
        signInPage.signInButton().click()
        Assert.assertTrue(signInPage.error().waitForExists(10000))
        // Biometrics switch
        Assert.assertFalse(signInPage.enableBiometricsToggle().isChecked())
        signInPage.enableBiometricsToggle().click()
        Assert.assertTrue(signInPage.enableBiometricsToggle().isChecked())

        // Join marriott navigation
        signInPage.joinMarriottButton().click()
        val joinMarriott: JoinMarriottBonvoyPage = JoinMarriottBonvoyPageImpl()
        Assert.assertTrue(joinMarriott.pageTitle().waitForExists(3000))

    }

    @Test
    fun signInPage_quickLogin() {

        val onboardingPage: OnboardingPage = OnboardingPageImpl()
        onboardingPage.clickAgreeConsentIfDisplayed()
        onboardingPage.signInButton().waitForExists(15000)
        onboardingPage.signInButton().click()
        val signInPage: SignInPage = SignInPageImpl()
        signInPage.pageTitle().waitForExists(3000)
        // Quick Login
        signInPage.quickLoginDropDown().click()
        Assert.assertTrue(
                signInPage.quickLoginDropDownItems("Add User Credential").waitForExists(2000)
        )
        Assert.assertTrue(signInPage.quickLoginDropDownItems("Import Credential").exists())
        Assert.assertTrue(signInPage.quickLoginDropDownItems("Export Credential").exists())

    }

    /**
     *@jira: CNAPP-713
     */
    @Test
    fun signInPage_incorrectPasswordErrors() {

        val onboardingPage: OnboardingPage = OnboardingPageImpl()
        onboardingPage.clickAgreeConsentIfDisplayed()
        onboardingPage.signInButton().waitForExists(15000)
        onboardingPage.signInButton().click()
        val signInPage: SignInPage = SignInPageImpl()
        signInPage.pageTitle().waitForExists(3000)
        // wrong email and password error
        signInPage.emailField().setText("15221568831")
        signInPage.passwordField().setText("wrongPassword")
        stubSignInUserWithoutMFA("common-signInWrongPassword.json", 200)
        signInPage.signInButton().click()
        Assert.assertTrue(signInPage.error().waitForExists(10000))
        Assert.assertEquals(
                "您的手机号码、电子邮箱、会员编号和/或密码不正确。", signInPage.error().text
        )

    }

    /**
     *@jira: CNAPP-712
     */
    @Test
    fun signInPage_signInWaysVerification() {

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
        val signedOutPage: SignedOutPage = SignedOutPageImpl()
        Assert.assertTrue(signedOutPage.subTitleText().waitForExists(10000))
        signedOutPage.signInButton().click()
        val signInPage: SignInPage = SignInPageImpl()
        signInPage.emailField().waitForExists(2000)
        signInPage.emailField().setText(platinumUser)
        signInPage.passwordField().setText(idPhrase1)
        signInPage.signInButton().click()
        Assert.assertTrue(accountHubPage.memberName().waitForExists(5000))
    }

}