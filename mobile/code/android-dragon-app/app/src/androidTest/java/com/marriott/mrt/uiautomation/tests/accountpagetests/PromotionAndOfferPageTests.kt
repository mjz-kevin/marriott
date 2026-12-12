package com.marriott.mrt.uiautomation.tests.accountpagetests

import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.AccountHubPageImpl
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.PromotionAndOfferPageImpl
import com.marriott.mrt.uiautomation.pages.accountpages.AccountHubPage
import com.marriott.mrt.uiautomation.pages.accountpages.PromotionAndOfferPage
import org.junit.Assert
import org.junit.Test

class PromotionAndOfferPageTests : Flows() {

    @Test
    fun promotionAndOfferPageTests_verification() {
        accessNewUserAccountStub()
        accountHubPageAccessAsSignedInUser(newUser, idPhrase1)

        // Verify the elements in the header
        val accountHubPage: AccountHubPage = AccountHubPageImpl()
        Assert.assertTrue(accountHubPage.memberName().waitForExists(5000))
        accountHubPage.promoAndOffersTitle().waitForExists(15000)
        accountHubPage.viewMoreButton().click()
        val promoAndOffer : PromotionAndOfferPage = PromotionAndOfferPageImpl()
        // Verify the elements
        Assert.assertTrue(promoAndOffer.pageTitle().waitForExists(5000))
        Assert.assertTrue(promoAndOffer.backButton().exists())
        Assert.assertTrue(promoAndOffer.categoryTitle().text==("新促销"))
        Assert.assertTrue(promoAndOffer.promoCardSubTitle().exists())
        Assert.assertTrue(promoAndOffer.promoCardDetailsButton().exists())
        Assert.assertTrue(promoAndOffer.promoCardRegisterButton().exists())

    }
}

