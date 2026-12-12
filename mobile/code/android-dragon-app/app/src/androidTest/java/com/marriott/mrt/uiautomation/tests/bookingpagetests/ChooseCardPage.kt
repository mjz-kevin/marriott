package com.marriott.mrt.uiautomation.tests.bookingpagetests

import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.bookingpagesimpl.ChooseCardPageImpl
import com.marriott.mrt.uiautomation.pageimpl.bookingpagesimpl.ReviewReservationPageImpl
import com.marriott.mrt.uiautomation.pages.bookingpages.ChooseCardPage
import com.marriott.mrt.uiautomation.pages.bookingpages.ReviewReservationPage
import org.junit.Assert
import org.junit.Test

class ChooseCardPage : Flows() {

    @Test
    fun chooseCardPage_verification() {
        accessPlatinumUserAccountStub()
        accessCartWithItemStub()
        stubGetConsumerPaymentMethods("common-consumerPaymentMethods.json",200)

        reviewReservationAccessAsSignedInUser(platinumUser, idPhrase1)
        val reviewReservationPage: ReviewReservationPage = ReviewReservationPageImpl()
        reviewReservationPage.pageScroll().scrollIntoView(reviewReservationPage.creditCardNumber())
        reviewReservationPage.creditCardNumber().click()
        // Verify Elements
        val chooseCardPage : ChooseCardPage = ChooseCardPageImpl()
        Assert.assertTrue(chooseCardPage.pageTitle().waitForExists(5000))
        Assert.assertTrue(chooseCardPage.backButton().exists())
        Assert.assertTrue(chooseCardPage.creditCardImage(0).exists())
        Assert.assertTrue(chooseCardPage.creditCardNumber(0).exists())
        Assert.assertTrue(chooseCardPage.creditCardRadioButton(0).isChecked())
        Assert.assertTrue(chooseCardPage.creditCardEditButton(0).exists())
        Assert.assertTrue(chooseCardPage.addAnotherCardButton().exists())

        // 2nd Card
        Assert.assertTrue(chooseCardPage.creditCardImage(1).exists())
        Assert.assertTrue(chooseCardPage.creditCardNumber(1).exists())
        Assert.assertFalse(chooseCardPage.creditCardRadioButton(1).isChecked())
        Assert.assertTrue(chooseCardPage.creditCardEditButton(1).exists())

    }
}
