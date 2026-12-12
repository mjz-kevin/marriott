package com.marriott.mrt.uiautomation.tests.onboardingpagetests

import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.OnboardingPageImpl
import com.marriott.mrt.uiautomation.pageimpl.OnboardingPhase1PageImpl
import com.marriott.mrt.uiautomation.pages.OnboardingPage
import com.marriott.mrt.uiautomation.pages.OnboardingPhase1Page
import org.junit.Assert
import org.junit.Test

class OnboardingPhase1PageTests : Flows() {

    @Test
    fun onboardingPhase1Page_verification() {

        val onboardingPage: OnboardingPage = OnboardingPageImpl()
        onboardingPage.clickAgreeConsentIfDisplayed()
        Assert.assertTrue(onboardingPage.signInButton().waitForExists(20000))
        Assert.assertTrue(onboardingPage.skipButton().click())
        val onboardingPhase1Page: OnboardingPhase1Page = OnboardingPhase1PageImpl()
        Assert.assertTrue(onboardingPhase1Page.onBoardingTitle().waitForExists(2000))
        Assert.assertTrue(
                onboardingPhase1Page.onBoardingTitle().text == ("乐享精彩旅行，解锁缤纷奖励")
        )
        Assert.assertTrue(
                onboardingPhase1Page.onBoardingSubTitle().text == ("赚取万豪旅享家积分，兑享免费住宿与非凡体验")
        )
        Assert.assertTrue(onboardingPhase1Page.imageLogo().exists())
        Assert.assertTrue(onboardingPhase1Page.joinNowBtn().exists())
        Assert.assertTrue(onboardingPhase1Page.signInBtn().exists())
        Assert.assertTrue(onboardingPhase1Page.continueAsGuestButton().exists())

    }
}
