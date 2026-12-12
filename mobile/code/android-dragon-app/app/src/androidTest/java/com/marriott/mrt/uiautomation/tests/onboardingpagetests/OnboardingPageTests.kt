package com.marriott.mrt.uiautomation.tests.onboardingpagetests

import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.OnboardingPageImpl
import com.marriott.mrt.uiautomation.pages.OnboardingPage
import org.junit.Assert
import org.junit.Test

class OnboardingPageTests : Flows() {

    @Test
    fun onboardingPage_verification() {

        val onboardingPage: OnboardingPage = OnboardingPageImpl()
        onboardingPage.clickAgreeConsentIfDisplayed()
        Assert.assertTrue(onboardingPage.signInButton().waitForExists(90000))
        Assert.assertTrue(onboardingPage.skipButton().exists())
        Assert.assertTrue(onboardingPage.onBoardingImage().exists())
        Assert.assertTrue(onboardingPage.onBoardingTitle().text == ("开启无限精彩体验"))
        Assert.assertTrue(onboardingPage.onBoardingSubTitle().text == ("探索心仪目的地非凡体验。"))
        Assert.assertTrue(onboardingPage.carouselIndicator().exists())
        Assert.assertTrue(onboardingPage.joinNowBtn().exists())
        onboardingPage.swipeLeft()
        Thread.sleep(500)
        Assert.assertTrue(onboardingPage.onBoardingTitle().text == ("享受会员房价"))
        Assert.assertTrue(onboardingPage.onBoardingSubTitle().text == ("会员入住全球 8,000 余间酒店，享受优惠价格。"))
        Thread.sleep(500)
        onboardingPage.swipeLeft()
        Assert.assertTrue(onboardingPage.onBoardingTitle().text == ("联系我们，登记入住，开启房门"))
        Assert.assertTrue(onboardingPage.onBoardingSubTitle().text == ("获享免费 Wi-Fi，使用手机登记入住，出入客房。"))
    }

    @Test
    fun onboardingPage_disagreePrivacyStatement() {
        val onboardingPage: OnboardingPage = OnboardingPageImpl()
        //verify Search Bar in browse mode
        onboardingPage.clickDisagreeConsentIfDisplayed()
        onboardingPage.enterBrowseModeButton().waitForExists(2000)
        // //CNAPP-401
        Assert.assertTrue(onboardingPage.privatePolicyAlertTitle().exists())
        Assert.assertTrue(onboardingPage.privatePolicyAlertContent().exists())
        onboardingPage.enterBrowseModeButton().click()
        //CNAPP-398
        Assert.assertTrue(onboardingPage.browseModeSearchBar().waitForExists(5000))
        onboardingPage.browseModeSearchBar().click()
        //verify Member Benefits in browse mode
        onboardingPage.clickDisagreeConsentIfDisplayed()
        onboardingPage.enterBrowseModeButton().click()
        Assert.assertTrue(onboardingPage.browseModeMemberBenefit().waitForExists(5000))
        onboardingPage.browseModeMemberBenefitButton().click()
        //verify Sign in in browse mode
        onboardingPage.clickDisagreeConsentIfDisplayed()
        onboardingPage.enterBrowseModeButton().click()
        Assert.assertTrue(onboardingPage.browseModeSignInButton().waitForExists(5000))
        onboardingPage.browseModeSignInButton().click()
        //verify Join in browse mode
        onboardingPage.clickDisagreeConsentIfDisplayed()
        onboardingPage.enterBrowseModeButton().click()
        Assert.assertTrue(onboardingPage.browseModeJoinButton().waitForExists(5000))
        onboardingPage.browseModeJoinButton().click()
        //verify Brand Information in browse mode
        onboardingPage.clickDisagreeConsentIfDisplayed()
        onboardingPage.enterBrowseModeButton().click()
        Assert.assertTrue(onboardingPage.browseModeBrandInfo().waitForExists(5000))
        onboardingPage.browseModePageScroll().scrollToEnd(3)
        onboardingPage.browseModeFirstBrand().click()
        //verify floating message at the bottom
        onboardingPage.clickDisagreeConsentIfDisplayed()
        onboardingPage.enterBrowseModeButton().click()
        Assert.assertTrue(onboardingPage.browseModeFloatingMessage().waitForExists(3000))
        onboardingPage.browseModeFloatingMessageAgreeButton().click()
        //verify user clicks on the "同意万豪政策"
        onboardingPage.clickDisagreeConsentIfDisplayed()
        onboardingPage.agreeMarriottPolicyButton().click()
        Assert.assertTrue(onboardingPage.welcomeNudge().waitForExists(15000))
    }

    @Test //CNAPP-402 and //CNAPP-405
    fun onboardingPage_validateBrowseModePageUI() {
        val onboardingPage: OnboardingPage = OnboardingPageImpl()
        onboardingPage.clickDisagreeConsentIfDisplayed()
        onboardingPage.enterBrowseModeButton().click()
        //validate Search Bar
        Assert.assertTrue(onboardingPage.browseModeSearchBar().waitForExists(5000))
        //validate Member Benefits
        Assert.assertTrue(onboardingPage.browseModeMemberBenefit().waitForExists(1000))
        //validate Sign in and Join CTA
        Assert.assertTrue(onboardingPage.browseModeSignInButton().waitForExists(1000))
        Assert.assertTrue(onboardingPage.browseModeJoinButton().waitForExists(1000))
        //validate Brand Information
        Assert.assertTrue(onboardingPage.browseModeBrandInfo().waitForExists(1000))
        onboardingPage.browseModePageScroll().scrollToEnd(3)
        Assert.assertTrue(onboardingPage.browseModeBrandLuxury().waitForExists(1000))
        onboardingPage.browseModeBrandLuxuryScroll().scrollForward()
        Assert.assertTrue(onboardingPage.browseModeBrandPremium().waitForExists(1000))
        onboardingPage.browseModeBrandPremiumScroll().scrollForward()
        Assert.assertTrue(onboardingPage.browseModeBrandSelectCollections().waitForExists(1000))
        onboardingPage.browseModeBrandSelectCollectionsScroll().scrollForward()
        Assert.assertTrue(onboardingPage.browseModeBrandLongStays().waitForExists(1000))
        onboardingPage.browseModeBrandLongStaysScroll().scrollForward()
        //validate Floating window
        Assert.assertTrue(onboardingPage.browseModeFloatingMessage().waitForExists(1000))
    }
}
