package com.marriott.mrt.uiautomation.tests.bookingpagetests

import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.bookingpagesimpl.RateDetailsPageImpl
import com.marriott.mrt.uiautomation.pageimpl.bookingpagesimpl.RateListPageImpl
import com.marriott.mrt.uiautomation.pageimpl.bookingpagesimpl.ReservationConfirmationPageImpl
import com.marriott.mrt.uiautomation.pageimpl.bookingpagesimpl.ReservationDetailsPageImpl
import com.marriott.mrt.uiautomation.pageimpl.bookingpagesimpl.ReviewReservationPageImpl
import com.marriott.mrt.uiautomation.pageimpl.bookingpagesimpl.RoomListPageImpl
import com.marriott.mrt.uiautomation.pages.bookingpages.RateDetailsPage
import com.marriott.mrt.uiautomation.pages.bookingpages.RateListPage
import com.marriott.mrt.uiautomation.pages.bookingpages.ReservationConfirmationPage
import com.marriott.mrt.uiautomation.pages.bookingpages.ReservationDetailsPage
import com.marriott.mrt.uiautomation.pages.bookingpages.ReviewReservationPage
import com.marriott.mrt.uiautomation.pages.bookingpages.RoomListPage
import org.junit.Assert.*
import org.junit.Test

class ReservationConfirmationPageTests : Flows() {

    @Test
    fun reservationConfirmation_verification() {
        accessPlatinumUserAccountStub()
        stubGetConsumerPaymentMethods("common-consumerPaymentMethods.json", 200)
        accessCartWithItemStub()
        stubTrips("common-V3TripsSuccess.json", 200)

        rateListPageAccessAsSignedInUser(platinumUser, idPhrase1)
        val rateListPage: RateListPage = RateListPageImpl()
        rateListPage.selectButton(0).waitForExists(4000)
        rateListPage.selectButton(0).click()
        val reviewReservation: ReviewReservationPage = ReviewReservationPageImpl()
        reviewReservation.summeryChargesTotalValue().waitForExists(5000)
        reviewReservation.bookNowButton().click()

        // Verify Reservation Confirmation page elements
        val reservationConfirmationPage: ReservationConfirmationPage = ReservationConfirmationPageImpl()
        assertTrue(reservationConfirmationPage.pageTitle().waitForExists(10000))
        assertTrue(reservationConfirmationPage.checkImage().exists())
        assertTrue(reservationConfirmationPage.confirmationMessageWithEmail().exists())

        assertTrue(reservationConfirmationPage.hotelImage().exists())
        assertTrue(reservationConfirmationPage.hotelName().exists())
        assertTrue(reservationConfirmationPage.reservationDates().exists())
        assertTrue(reservationConfirmationPage.reservationRoomAndGuestDetails().exists())
        assertTrue(reservationConfirmationPage.reservationRoomType().exists())

        assertTrue(reservationConfirmationPage.confirmationNumberLabel().exists())
        assertTrue(reservationConfirmationPage.confirmationNumber().exists())

        assertTrue(reservationConfirmationPage.confirmationCard1Image().exists())
        assertTrue(reservationConfirmationPage.confirmationCard1Title().text == ("分享"))
        assertTrue(reservationConfirmationPage.confirmationCard2Image().exists())
        assertTrue(reservationConfirmationPage.confirmationCard2Title().text == ("保存"))
        assertTrue(reservationConfirmationPage.confirmationCard3Image().exists())
        assertTrue(reservationConfirmationPage.confirmationCard3Title().text == ("添加至日历"))

        assertTrue(reservationConfirmationPage.feeSummaryLabel().exists())
        reservationConfirmationPage.pageScroll().scrollIntoView(reservationConfirmationPage.roomSingleDate(0))
        assertTrue(reservationConfirmationPage.roomSingleDate(0).waitForExists(1000))
        assertTrue(reservationConfirmationPage.roomRatePerDate(0).text == ("169.00 USD"))

        reservationConfirmationPage.pageScroll().scrollToEnd(9)
        assertTrue(reservationConfirmationPage.totalTravelAndConvenienceFee().text == ("3.52 USD"))
        assertTrue(reservationConfirmationPage.taxesAndFeesLabel().exists())
        assertTrue(reservationConfirmationPage.totalTaxesAndFeesValue().text == ("190.90 USD"))
        assertTrue(reservationConfirmationPage.summaryTotalChargeLabel().exists())
        assertTrue(reservationConfirmationPage.summaryTotalCharges().text == ("1,387.56 USD"))

        assertTrue(reservationConfirmationPage.roomPreferenceAndAccessibilityLabel().exists())
        assertTrue(reservationConfirmationPage.roomPreferenceAndAccessibilityBulletPointText().exists())

        assertTrue(reservationConfirmationPage.billingInformationLabel().exists())
        assertTrue(reservationConfirmationPage.billingInfoCardImage().exists())
        assertTrue(reservationConfirmationPage.billingInfoCardNumber().exists())
        assertTrue(reservationConfirmationPage.billingInfoCardType().text == ("DISCOVER"))

        assertTrue(reservationConfirmationPage.rateDetailButton().exists())
        assertTrue(reservationConfirmationPage.cancelOrModifyButton().exists())
        assertTrue(reservationConfirmationPage.bookAnotherRoomButton().exists())

        assertTrue(reservationConfirmationPage.technicalSupportLabel().exists())
        assertTrue(reservationConfirmationPage.privacyCenterLink().exists())
        assertTrue(reservationConfirmationPage.privacyCenterLink().text == ("隐私中心"))
        assertTrue(reservationConfirmationPage.doneButton().exists())

        // rate Details navigation
        Thread.sleep(1000)
        reservationConfirmationPage.rateDetailButton().click()
        val rateDetails: RateDetailsPage = RateDetailsPageImpl()
        assertTrue(rateDetails.pageTitle().waitForExists(3000))
        rateDetails.closeButton().click()

        // Cancel Booking navigation
        reservationConfirmationPage.cancelOrModifyButton().waitForExists(5000)
        reservationConfirmationPage.cancelOrModifyButton().click()
        val reservationDetails: ReservationDetailsPage = ReservationDetailsPageImpl()
        assertTrue(reservationDetails.pageTitle().waitForExists(5000))

    }

    @Test
    fun reservationConfirmation_bookAgain() {
        accessPlatinumUserAccountStub()
        stubGetConsumerPaymentMethods("common-consumerPaymentMethods.json", 200)
        accessCartWithItemStub()
        stubTrips("common-V3TripsSuccess.json", 200)
        stubLowestAvailableRateByLocation("common-lowestAvailableRateByLocation.json", 200)

        rateListPageAccessAsSignedInUser(platinumUser, idPhrase1)
        val rateListPage: RateListPage = RateListPageImpl()
        rateListPage.selectButton(0).waitForExists(4000)
        rateListPage.selectButton(0).click()
        val reviewReservation: ReviewReservationPage = ReviewReservationPageImpl()
        reviewReservation.summeryChargesTotalValue().waitForExists(5000)
        reviewReservation.bookNowButton().click()

        // Select Book again
        val reservationConfirmationPage: ReservationConfirmationPage = ReservationConfirmationPageImpl()
        assertTrue(reservationConfirmationPage.pageTitle().waitForExists(10000))
        reservationConfirmationPage.pageScroll().scrollToEnd(9)
        Thread.sleep(1000)
        reservationConfirmationPage.bookAnotherRoomButton().click()

        val roomListPage : RoomListPage = RoomListPageImpl()
        assertTrue(roomListPage.hotelLogo().waitForExists(10000))

    }
}