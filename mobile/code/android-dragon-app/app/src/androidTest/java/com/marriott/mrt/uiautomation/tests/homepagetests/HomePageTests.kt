package com.marriott.mrt.uiautomation.tests.homepagetests

import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.HomePageImpl
import com.marriott.mrt.uiautomation.pageimpl.OnboardingPageImpl
import com.marriott.mrt.uiautomation.pageimpl.signinpagesimpl.JoinMarriottBonvoyPageImpl
import com.marriott.mrt.uiautomation.pageimpl.signinpagesimpl.SignInPageImpl
import com.marriott.mrt.uiautomation.pages.HomePage
import com.marriott.mrt.uiautomation.pages.OnboardingPage
import com.marriott.mrt.uiautomation.pages.signinpages.JoinMarriottBonvoyPage
import com.marriott.mrt.uiautomation.pages.signinpages.SignInPage
import org.junit.Assert
import org.junit.Test

class HomePageTests : Flows() {

    @Test
    fun homePage_signedOutUser_elementVerification() {
        homeScreenAccessAsSignedOutUser()
        val homePage: HomePage = HomePageImpl()
        // Verify elements on Current screen
        Assert.assertTrue(homePage.currentLocation().waitForExists(9000))
        Assert.assertTrue(homePage.marriottLogo().exists())
        Assert.assertTrue(homePage.bookingStartDate().exists())
        Assert.assertTrue(homePage.bookingEndDate().exists())
        Assert.assertTrue(homePage.tooltipExpandCollapse().exists())
        Assert.assertTrue(homePage.findHotelButton().exists())
        Assert.assertTrue(homePage.signedOutStateTitleText().text == ("与我们一路同行"))
        Assert.assertTrue(
                homePage.signedOutStateSubTitleText().text == ("加入即享精彩礼遇，住宿即得丰厚奖励")
        )
        Assert.assertTrue(homePage.signInButton().exists())
        Assert.assertTrue(homePage.joinMarriottButton().exists())
    }

    @Test
    fun homePage_signedOutUser_navigation() {
        homeScreenAccessAsSignedOutUser()
        val homePage: HomePage = HomePageImpl()
        // join marriott
        homePage.joinMarriottButton().waitForExists(6000)
        homePage.joinMarriottButton().click()
        val joinMarriott: JoinMarriottBonvoyPage = JoinMarriottBonvoyPageImpl()
        Assert.assertTrue(joinMarriott.pageTitle().waitForExists(3000))
        joinMarriott.closeButton().click()
        // Sign in Button
        homePage.signInButton().waitForExists(3000)
        homePage.signInButton().click()
        val signingPage: SignInPage = SignInPageImpl()
        Assert.assertTrue(signingPage.pageTitle().waitForExists(3000))
        signingPage.closeButton().click()
    }

    @Test
    fun homePage_bottomSheet_notification() {
        accessNewUserAccountStub()
        val subTitle = "启动账户更新和行程提醒的通知功能，接收包括客房备妥等相关信息。"
        val onboardingPage: OnboardingPage = OnboardingPageImpl()
        onboardingPage.clickAgreeConsentIfDisplayed()
        onboardingPage.signInButton().waitForExists(20000)
        onboardingPage.signInButton().click()
        val signInPage: SignInPage = SignInPageImpl()
        signInPage.emailField().waitForExists(2000)
        signInPage.emailField().setText(newUser)
        signInPage.passwordField().setText(idPhrase1)
        signInPage.signInButton().click()
        val homePage: HomePage = HomePageImpl()
        Assert.assertTrue(homePage.bottomSheetMarriottImage().waitForExists(7000))
        Assert.assertTrue(homePage.bottomSheetCloseButton().exists())
        Assert.assertTrue(homePage.bottomSheetTitle().text == ("及时获悉前沿资讯"))
        Assert.assertTrue(homePage.bottomSheetSubTitle().text == (subTitle))
        Assert.assertTrue(homePage.bottomSheetNewOffersCheckBox().exists())
        Assert.assertTrue(
                homePage.bottomSheetNewOffersCheckBoxText().text == ("获取前沿资讯和优惠。")
        )
        Assert.assertTrue(homePage.bottomSheetCTA().exists())

    }

    @Test
    fun homePage_signedInUser_elementVerification() {
        accessNewUserAccountStub()
        homeScreenAccessAsSignedInUser(newUser, idPhrase1)
        val homePage: HomePage = HomePageImpl()
        // Verify elements on Current screen
        Assert.assertTrue(homePage.marriottLogo().waitForExists(5000))
        // booking section
        Assert.assertTrue(homePage.memberNameGreeting().text == ("您好，John"))
        Assert.assertTrue(homePage.starIcon().exists())
        Assert.assertTrue(homePage.memberPoints().exists())
        Assert.assertTrue(homePage.memberStatus().text == ("会员"))
        Assert.assertTrue(homePage.numberOfNights().exists())
        Assert.assertTrue(homePage.memberNextLevel().exists())
        Assert.assertTrue(homePage.currentLocation().exists())
        Assert.assertTrue(homePage.bookingStartDate().exists())
        Assert.assertTrue(homePage.bookingEndDate().exists())
        Assert.assertTrue(homePage.tooltipExpandCollapse().exists())
        Assert.assertTrue(homePage.findHotelButton().exists())
        // Tool Tip elements verification
        homePage.tooltipExpandCollapse().click()
        Assert.assertTrue(homePage.tooltipLocationIcon().waitForExists(2000))
        Assert.assertTrue(homePage.tooltipCurrentLocation().exists())
        Assert.assertTrue(homePage.tooltipLocationSearchIcon().exists())
        Assert.assertTrue(homePage.tooltipStartDate().exists())
        Assert.assertTrue(homePage.tooltipStartDayOfTheWeek().exists())
        Assert.assertTrue(homePage.tooltipEndDate().exists())
        Assert.assertTrue(homePage.tooltipEndDayOfTheWeek().exists())
        Assert.assertTrue(homePage.tooltipUserIcon().exists())
        Assert.assertTrue(homePage.tooltipRoomAndGuestInfo().exists())
        Assert.assertTrue(homePage.tooltipUsePointsButton().exists())
        Assert.assertTrue(homePage.tooltipSpecialRateButton().exists())

    }

    @Test
    fun book_elementVerification() {
        homeScreenAccessAsSignedOutUser()
        val homePage: HomePage = HomePageImpl()
        // Verify elements on Current screen
        Assert.assertTrue(homePage.currentLocation().waitForExists(9000))
        Assert.assertTrue(homePage.marriottLogo().exists())
        Assert.assertTrue(homePage.bookingStartDate().exists())
        Assert.assertTrue(homePage.bookingEndDate().exists())
        Assert.assertTrue(homePage.tooltipExpandCollapse().exists())
        Assert.assertTrue(homePage.findHotelButton().exists())
        Assert.assertTrue(homePage.signedOutStateTitleText().text == ("与我们一路同行"))
        Assert.assertTrue(
                homePage.signedOutStateSubTitleText().text == ("加入即享精彩礼遇，住宿即得丰厚奖励")
        )
        Assert.assertTrue(homePage.signInButton().exists())
        Assert.assertTrue(homePage.joinMarriottButton().exists())
    }

    @Test
    fun homePage_signedInUser_promotions() {
        accessNewUserAccountStub()
        homeScreenAccessAsSignedInUser(newUser, idPhrase1)
        val homePage: HomePage = HomePageImpl()
        // Verify elements on Current screen
        Assert.assertTrue(homePage.marriottLogo().waitForExists(5000))
        homePage.pageScroll().flingToEnd(4)
        Assert.assertTrue(homePage.categoryTitle("促销活动").waitForExists(3000))
        // Verify the Promo Card
        Assert.assertTrue(homePage.promoTitle(0).exists())
        Assert.assertTrue(homePage.promoSubTitle(0).waitForExists(2000))
        Assert.assertTrue(homePage.promoDetailsButton(0).exists())
        Assert.assertTrue(homePage.promoRegisterButton(0).exists())
    }
}
