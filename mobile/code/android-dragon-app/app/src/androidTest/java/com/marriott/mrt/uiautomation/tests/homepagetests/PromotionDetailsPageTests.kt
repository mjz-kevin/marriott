package com.marriott.mrt.uiautomation.tests.homepagetests

import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.HomePageImpl
import com.marriott.mrt.uiautomation.pageimpl.PromotionDetailsPageImpl
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.AccountHubPageImpl
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.PromotionAndOfferPageImpl
import com.marriott.mrt.uiautomation.pages.HomePage
import com.marriott.mrt.uiautomation.pages.PromotionDetailsPage
import com.marriott.mrt.uiautomation.pages.accountpages.AccountHubPage
import com.marriott.mrt.uiautomation.pages.accountpages.PromotionAndOfferPage
import org.junit.Assert
import org.junit.Test

class PromotionDetailsPageTests : Flows() {

    @Test
    fun promotionDetailsPage_verification_homePageAccess() {
        accessNewUserAccountStub()
        homeScreenAccessAsSignedInUser(newUser, idPhrase1)
        // Access Promotion Details Page from Home Page
        val homePage: HomePage = HomePageImpl()
        homePage.marriottLogo().waitForExists(5000)
        homePage.pageScroll().flingToEnd(4)
        homePage.promoDetailsButton(0).click()
        // Verify the Promotion Details Page
        val promoDetailsPage: PromotionDetailsPage = PromotionDetailsPageImpl()
        Assert.assertTrue(promoDetailsPage.pageTitle().waitForExists(5000))
        Assert.assertTrue(promoDetailsPage.backButton().exists())
        Assert.assertTrue(promoDetailsPage.shareButton().exists())
        Assert.assertTrue(promoDetailsPage.pageTitle().text == ("两晚连住，双重精彩"))
        Assert.assertTrue(promoDetailsPage.promotionDescription().text.contains("感受迷人第二夜。"))
        Assert.assertTrue(promoDetailsPage.promotionImage().exists())
        Assert.assertTrue(promoDetailsPage.registerButton().exists())

    }

    @Test
    fun promotionDetailsPage_verification_AccountHubAccess() {
        accessNewUserAccountStub()
        accountHubPageAccessAsSignedInUser(newUser, idPhrase1)

        // Access Promotion Details Page from Account Hub
        val accountHubPage: AccountHubPage = AccountHubPageImpl()
        Assert.assertTrue(accountHubPage.memberName().waitForExists(5000))
        accountHubPage.promoAndOffersTitle().waitForExists(15000)
        accountHubPage.viewMoreButton().click()
        val promoAndOffer: PromotionAndOfferPage = PromotionAndOfferPageImpl()
        // Verify the elements
        Assert.assertTrue(promoAndOffer.pageTitle().waitForExists(5000))
        promoAndOffer.promoCardDetailsButton().click()
        // Verify the Promotion Details Page
        val promoDetailsPage: PromotionDetailsPage = PromotionDetailsPageImpl()
        Assert.assertTrue(promoDetailsPage.pageTitle().waitForExists(5000))
        Assert.assertTrue(promoDetailsPage.backButton().exists())
        Assert.assertTrue(promoDetailsPage.shareButton().exists())
        Assert.assertTrue(promoDetailsPage.pageTitle().text == ("两晚连住，双重精彩"))
        Assert.assertTrue(promoDetailsPage.promotionDescription().text.contains("感受迷人第二夜。"))
        Assert.assertTrue(promoDetailsPage.promotionImage().exists())
        Assert.assertTrue(promoDetailsPage.registerButton().exists())

    }
}
