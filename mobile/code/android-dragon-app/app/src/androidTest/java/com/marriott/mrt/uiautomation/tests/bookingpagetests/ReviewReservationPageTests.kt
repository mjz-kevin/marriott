package com.marriott.mrt.uiautomation.tests.bookingpagetests

import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.bookingpagesimpl.RateListPageImpl
import com.marriott.mrt.uiautomation.pageimpl.bookingpagesimpl.ReviewReservationPageImpl
import com.marriott.mrt.uiautomation.pageimpl.bookingpagesimpl.RoomPreferencePageImpl
import com.marriott.mrt.uiautomation.pages.bookingpages.RateListPage
import com.marriott.mrt.uiautomation.pages.bookingpages.ReviewReservationPage
import com.marriott.mrt.uiautomation.pages.bookingpages.RoomPreferencePage
import org.junit.Assert
import org.junit.Test

class ReviewReservationPageTests : Flows() {
    private val contactInfo = "请联系酒店了解进一步信息。关于服务型动物的更多要求，请访问我们的网站。"

    @Test
    fun reviewReservation_verification() {
        accessNewUserAccountStub()
        accessCartWithItemStub()
        rateListPageAccessAsSignedInUser(newUser, idPhrase1)
        val rateListPage: RateListPage = RateListPageImpl()
        rateListPage.selectButton(0).waitForExists(4000)
        rateListPage.selectButton(0).click()
        // Verify the Review reservation page
        val reviewReservation: ReviewReservationPage = ReviewReservationPageImpl()
        reviewReservation.summeryChargesTotalValue().waitForExists(5000)
        Assert.assertTrue(reviewReservation.pageTitle().exists())
        Assert.assertTrue(reviewReservation.hotelImage().exists())
        Assert.assertTrue(reviewReservation.hotelName().exists())
        Assert.assertTrue(reviewReservation.stayInformationLabel().exists())
        Assert.assertTrue(reviewReservation.stayInfoDateButton().exists())
        Assert.assertTrue(reviewReservation.stayInfoGuestButton().exists())
        Assert.assertTrue(reviewReservation.stayRoomDetailsButton().exists())
        //
        Assert.assertTrue(reviewReservation.summeryChargesDate(0).exists())
        Assert.assertTrue(reviewReservation.summeryChargesPrice(0).text == ("169.00 USD"))
        Assert.assertTrue(reviewReservation.summeryChargesTaxesAndFeesLabel().exists())
        Assert.assertTrue(reviewReservation.summeryChargesTotalTaxes().exists())
        Assert.assertTrue(reviewReservation.summeryChargesTotalLabel().exists())
        Assert.assertTrue(reviewReservation.summeryChargesTotalValue().exists())

        // TODO: verify all the page elements
        reviewReservation.pageScroll().scrollToEnd(6)

    }

    @Test
    fun reviewReservation_pet_policy() {
        accessNewUserAccountStub()
        accessCartWithItemStub()
        rateListPageAccessAsSignedInUser(newUser, idPhrase1)
        val rateListPage: RateListPage = RateListPageImpl()
        rateListPage.selectButton(0).waitForExists(4000)
        rateListPage.selectButton(0).click()
        // Access Room Preference and select the Pet
        stubCartsWithId("updatedCartWithPet.json", 201)
        stubGetPaymentMethod("platinumPaymentMethods.json", 200)
        stubProductQuery("common-productsAvailabilityAttributeBasicInfoRateDetails.json", 200)

        val reviewReservation: ReviewReservationPage = ReviewReservationPageImpl()
        reviewReservation.summeryChargesTotalValue().waitForExists(5000)
        reviewReservation.pageScroll().scrollToEnd(6)
        reviewReservation.preferenceAndAccessibilityButton().waitForExists(4000)
        Thread.sleep(500)
        reviewReservation.preferenceAndAccessibilityButton().longClick()
        val preference: RoomPreferencePage = RoomPreferencePageImpl()
        preference.pageTitle().waitForExists(2000)
        preference.pageScroll().scrollToEnd(3)
        preference.petsCheckBox().waitForExists(2000)
        preference.petsCheckBox().click()
        preference.saveButton().click()
        reviewReservation.petPolicyButton().waitForExists(9000)
        reviewReservation.petPolicyButton().click()

        // Verify the BottomSheet Pop up
        reviewReservation.bottomSheetTitle().waitForExists(4000)
        Assert.assertTrue(reviewReservation.bottomSheetTitle().text == ("宠物政策"))
        Assert.assertTrue(reviewReservation.bottomSheetCloseButton().exists())
        Assert.assertTrue(reviewReservation.bottomSheetDescription().text == (contactInfo))

    }
}
