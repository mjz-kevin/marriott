package com.marriott.mrt.uiautomation.tests.screenshottests

import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.helper.ScreenshotHelper.compareWithStoredScreenShot
import com.marriott.mrt.uiautomation.pageimpl.BottomNavigationPageImpl
import com.marriott.mrt.uiautomation.pageimpl.HomePageImpl
import com.marriott.mrt.uiautomation.pageimpl.OnboardingPageImpl
import com.marriott.mrt.uiautomation.pageimpl.OnboardingPhase1PageImpl
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.AccountHubPageImpl
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.ProfileHubPageImpl
import com.marriott.mrt.uiautomation.pageimpl.preferencepagesimpl.PreferencePageImpl
import com.marriott.mrt.uiautomation.pageimpl.signinpagesimpl.SignInPageImpl
import com.marriott.mrt.uiautomation.pages.BottomNavigationPage
import com.marriott.mrt.uiautomation.pages.HomePage
import com.marriott.mrt.uiautomation.pages.OnboardingPage
import com.marriott.mrt.uiautomation.pages.OnboardingPhase1Page
import com.marriott.mrt.uiautomation.pages.accountpages.AccountHubPage
import com.marriott.mrt.uiautomation.pages.accountpages.ProfileHubPage
import com.marriott.mrt.uiautomation.pages.preferencepages.PreferencePage
import com.marriott.mrt.uiautomation.pages.signinpages.SignInPage
import org.junit.Test

/*
SCREEN TESTS ONLY RUN WITH PIXEL 8 API 34 EMULATORS . ON OTHER DEVICES/EMULATOR TESTS MAY FAIL
 */
class ScreenshotTests : Flows() {

    @Test
    fun signIn_screenshotTest() {

        val onboardingPage: OnboardingPage = OnboardingPageImpl()
        onboardingPage.clickAgreeConsentIfDisplayed()
        onboardingPage.signInButton().waitForExists(25000)

        onboardingPage.signInButton().click()
        val signInPage: SignInPage = SignInPageImpl()
        signInPage.emailField().waitForExists(2000)
        compareWithStoredScreenShot("signInScreen")

    }

    @Test
    fun accountHub_platinumUser_screenShotTest() {
        accessPlatinumUserAccountStub()
        accountHubPageAccessAsSignedInUser(platinumUser, idPhrase1)

        val accountHubPage: AccountHubPage = AccountHubPageImpl()
        accountHubPage.memberName().waitForExists(5000)
        accountHubPage.tapDismissIfExist()
        Thread.sleep(5000)
        compareWithStoredScreenShot("accountHubPlatinumUser")

    }

    @Test
    fun profileHub_platinumUser_screenShotTest() {
        accessPlatinumUserAccountStub()
        accountHubPageAccessAsSignedInUser(platinumUser, idPhrase1)

        val accountHubPage: AccountHubPage = AccountHubPageImpl()
        accountHubPage.memberName().waitForExists(5000)
        accountHubPage.tapDismissIfExist()
        accountHubPage.profileHubButton().click()
        //
        val profile: ProfileHubPage = ProfileHubPageImpl()
        Thread.sleep(3000)
        compareWithStoredScreenShot("profileHubPlatinumUser")

    }

    @Test
    fun profileHub_newUser_screenShotTest() {
        accessNewUserAccountStub()
        accountHubPageAccessAsSignedInUser(newUser, idPhrase1)

        val accountHubPage: AccountHubPage = AccountHubPageImpl()
        accountHubPage.memberName().waitForExists(5000)
        accountHubPage.tapDismissIfExist()
        accountHubPage.profileHubButton().click()
        //
        val profile: ProfileHubPage = ProfileHubPageImpl()
        Thread.sleep(3000)
        compareWithStoredScreenShot("profileHubNewUser")

    }

    @Test
    fun preference_newUser_screenShotTest() {
        accessNewUserAccountStub()
        accountHubPageAccessAsSignedInUser(newUser, idPhrase1)

        val accountHubPage: AccountHubPage = AccountHubPageImpl()
        accountHubPage.memberName().waitForExists(5000)
        accountHubPage.tapDismissIfExist()
        accountHubPage.profileHubButton().click()
        //
        val profile: ProfileHubPage = ProfileHubPageImpl()
        profile.preference().click()
        val preference: PreferencePage = PreferencePageImpl()
        Thread.sleep(3000)
        compareWithStoredScreenShot("preference")

    }

    @Test
    fun signedOutUSer_bottomBarNavigation() {

        val onboardingPage: OnboardingPage = OnboardingPageImpl()
        onboardingPage.clickAgreeConsentIfDisplayed()
        onboardingPage.signInButton().waitForExists(20000)
        onboardingPage.skipButton().click()
        val onboardingPagePhase1: OnboardingPhase1Page = OnboardingPhase1PageImpl()
        onboardingPagePhase1.continueAsGuestButton().waitForExists(5000)
        onboardingPagePhase1.continueAsGuestButton().click()
        val homePage : HomePage = HomePageImpl()
        homePage.dropDownDescriptionText().waitForExists(7000)
        Thread.sleep(5000) // wait for the screen animation

        // Home Page
        val bottomNavigationPage: BottomNavigationPage = BottomNavigationPageImpl()
        compareWithStoredScreenShot("signedOutHomePage")

        // Trips Page
        bottomNavigationPage.tripsButton().click()
        Thread.sleep(3000)
        compareWithStoredScreenShot("signedOutTripsPage")

        // Account Page
        bottomNavigationPage.accountButton().click()
        Thread.sleep(3000)
        compareWithStoredScreenShot("signedOutAccountPage")


    }

}