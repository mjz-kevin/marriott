package com.marriott.mrt.uiautomation.tests.bookingpagetests

import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.bookingpagesimpl.GuestInformationPageImpl
import com.marriott.mrt.uiautomation.pageimpl.bookingpagesimpl.RateListPageImpl
import com.marriott.mrt.uiautomation.pageimpl.bookingpagesimpl.ReviewReservationPageImpl
import com.marriott.mrt.uiautomation.pages.bookingpages.GuestInformationPage
import com.marriott.mrt.uiautomation.pages.bookingpages.RateListPage
import com.marriott.mrt.uiautomation.pages.bookingpages.ReviewReservationPage
import org.junit.Assert.*
import org.junit.Test

class GuestInformationTests : Flows() {

    @Test
    fun guestInformation_pageVerification_loggedInState() {
        accessNewUserAccountStub()
        accessCartWithItemStub()
        rateListPageAccessAsSignedInUser(newUser, idPhrase1)
        val rateListPage: RateListPage = RateListPageImpl()
        rateListPage.selectButton(0).waitForExists(4000)
        rateListPage.selectButton(0).click()
        val reviewReservation: ReviewReservationPage = ReviewReservationPageImpl()
        reviewReservation.summeryChargesTotalValue().waitForExists(5000)
        reviewReservation.pageScroll().scrollIntoView(reviewReservation.guestInformation())
        reviewReservation.guestInformation().click()

        // Verify the page elements
        val guestInformationPage: GuestInformationPage = GuestInformationPageImpl()
        assertTrue(guestInformationPage.pageTitle().waitForExists(4000))
        assertTrue(guestInformationPage.backButton().exists())
        assertTrue(guestInformationPage.pageSubTitle().exists())
        assertTrue(guestInformationPage.marriottNumberLabel().exists())
        assertTrue(guestInformationPage.marriottAccountNumber().exists())
        assertTrue(guestInformationPage.emailLabel().exists())
        assertTrue(guestInformationPage.guestEmail().text == ("JOHNRAMBO29@MAILINATOR.COM"))
        assertTrue(guestInformationPage.firstNameLabel().exists())
        assertTrue(guestInformationPage.guestFirstName().text == ("John"))
        assertTrue(guestInformationPage.lastNameLabel().exists())
        assertTrue(guestInformationPage.guestLastName().text == ("RAMBO"))
        assertTrue(guestInformationPage.alternateEmailField().exists())
        assertTrue(guestInformationPage.phoneNumberLabel().exists())
        assertTrue(guestInformationPage.phoneNumberCountryCodeField().exists())
        assertTrue(guestInformationPage.phoneNumberField().exists())
        assertTrue(guestInformationPage.countryRegionLabel().exists())
        assertTrue(guestInformationPage.countryField().exists())
        //
        guestInformationPage.pageScroll().scrollToEnd(7)
        assertTrue(guestInformationPage.streetAddressField().text == ("SOME ADDRESS LINE1"))
        assertTrue(guestInformationPage.streetAddressLine2Field().text == ("SOME ADDRESS LINE2"))
        assertTrue(guestInformationPage.cityField().exists())
        assertTrue(guestInformationPage.stateProvinceDropDown().waitForExists(3000))
        assertTrue(guestInformationPage.zipCodeField().exists())
        assertTrue(guestInformationPage.addressTypeField().exists())
        assertTrue(guestInformationPage.pageNoteLabel().exists())
        assertTrue(guestInformationPage.pageNoteDescription().exists())
        assertTrue(guestInformationPage.saveButton().exists())

    }

    @Test
    fun guestInformation_pageVerification_LoggedOutState() {
        accessCartWithItemStub()
        stubProductQuery("common-productsAvailabilityAttributeBasicInfoRateDetailsSHORT.json", 200)

        rateListPageAccessAsSignedOutUser()
        val rateListPage: RateListPage = RateListPageImpl()
        rateListPage.selectButton(0).waitForExists(4000)
        rateListPage.selectButton(0).click()

        val reviewReservation: ReviewReservationPage = ReviewReservationPageImpl()
        reviewReservation.summeryChargesTotalValue().waitForExists(5000)
        reviewReservation.pageScroll().scrollIntoView(reviewReservation.guestInformation())
        reviewReservation.guestInformation().click()

        // Verify the page elements
        val guestInformationPage: GuestInformationPage = GuestInformationPageImpl()
        assertTrue(guestInformationPage.pageTitle().waitForExists(4000))
        assertTrue(guestInformationPage.backButton().exists())
        assertFalse(guestInformationPage.marriottNumberLabel().exists())
        assertFalse(guestInformationPage.marriottAccountNumber().exists())
        assertTrue(guestInformationPage.emailLabel().exists())
        assertTrue(guestInformationPage.guestEmailEditField().exists())
        assertTrue(guestInformationPage.firstNameLabel().exists())
        assertTrue(guestInformationPage.guestFirstNameEditTextField().exists())
        assertTrue(guestInformationPage.lastNameLabel().exists())
        assertTrue(guestInformationPage.guestLastNameEditTextField().exists())
        assertTrue(guestInformationPage.phoneNumberLabel().exists())
        assertTrue(guestInformationPage.phoneNumberCountryCodeField().exists())
        assertTrue(guestInformationPage.phoneNumberField().exists())
        assertTrue(guestInformationPage.countryRegionLabel().exists())
        assertTrue(guestInformationPage.countryField().exists())
        //
        guestInformationPage.pageScroll().scrollToEnd(7)
        assertTrue(guestInformationPage.streetAddressField().exists())
        assertTrue(guestInformationPage.streetAddressLine2Field().exists())
        assertTrue(guestInformationPage.cityField().exists())
        assertTrue(guestInformationPage.stateProvinceEditField().waitForExists(1000))
        assertTrue(guestInformationPage.zipCodeField().exists())
        assertTrue(guestInformationPage.saveButton().exists())
        //Field Error
        guestInformationPage.pageScroll().scrollToBeginning(7)
        guestInformationPage.saveButton().click()
        assertTrue(guestInformationPage.fieldError("请输入有效的电子邮箱").waitForExists(3000))
        assertTrue(guestInformationPage.fieldError("请输入名字").exists())
        assertTrue(guestInformationPage.fieldError("请输入姓氏").exists())
        assertTrue(guestInformationPage.fieldError("请输入有效的电话号码").exists())
        // Fill all the field and save the info
        stubCreateGuestList("common-createGuestListSuccess.json", 200)
        guestInformationPage.guestEmailEditField().setText("johnrambo@mailinator.com")
        guestInformationPage.guestFirstNameEditTextField().setText("john")
        guestInformationPage.guestLastNameEditTextField().setText("rambo")
        guestInformationPage.phoneNumberField().setText("9099099099")
        guestInformationPage.saveButton().click()
        // Verify the user lands on Review Reservation page
        assertTrue(reviewReservation.bookNowButton().waitForExists(5000))

    }
}

