package com.marriott.mrt.uiautomation.tests.tripspagetests

import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.HotelBillPageImpl
import com.marriott.mrt.uiautomation.pageimpl.tripspagesimpl.TripsPageImpl
import com.marriott.mrt.uiautomation.pages.accountpages.HotelBillPage
import com.marriott.mrt.uiautomation.pages.tripspages.TripsPage
import org.junit.Assert.*
import org.junit.Test

class HotelBillPageTests : Flows() {

    @Test
    fun hotelBillPage_elementVerification() {
        accessNewUserAccountStub()
        stubUserAccountActivity("common-userAccountActivityWithPastTrips.json", 200)
        stubAndroidTrips("common-TripsAvailable.json", 200)
        stubPropertyBasicInformation("propertyBasicInformationLA.json", 200)
        stubFolio("common-folio.json", 200)
        stubFolios("common-folios.json", 200)

        tripsScreenAccessAsSignedInUser(newUser, idPhrase1)
        val trips: TripsPage = TripsPageImpl()
        trips.pageTitle().waitForExists(2000)
        trips.pastButton().click()
        trips.pastTripFolioButton(0).waitForExists(7000)
        trips.pastTripFolioButton(0).click()
        // Verify elements on HotelBill screen
        val hotelBill: HotelBillPage = HotelBillPageImpl()
        assertTrue(hotelBill.pageTitle().waitForExists(5000))
        assertTrue(hotelBill.backButton().exists())
        assertTrue(hotelBill.shareButton().exists())
        assertTrue(hotelBill.hotelName().text == ("洛杉矶博纳旺蒂尔威斯汀套房酒店"))
        // Hotel info
        assertTrue(hotelBill.addressLabel().exists())
        assertTrue(hotelBill.hotelAddress().exists())
        assertTrue(hotelBill.hotelPhoneNumber().exists())
        assertTrue(hotelBill.directionIcon().exists())
        // Guest Info
        assertTrue(hotelBill.guestInformationLabel().exists())
        assertTrue(hotelBill.guestAddress().exists())
        // check in check out
        assertTrue(hotelBill.checkInLabel().exists())
        assertTrue(hotelBill.checkOutLabel().exists())
        assertTrue(hotelBill.checkInDate().exists())
        assertTrue(hotelBill.checkOutDate().exists())
        // member account info section
        assertTrue(hotelBill.roomNumberLabel().exists())
        assertTrue(hotelBill.guestNumberLabel().exists())
        assertTrue(hotelBill.guestNumberValue().text == ("100353101"))
        assertTrue(hotelBill.memberNumberLabel().exists())
        assertTrue(hotelBill.memberNumberValue("607329002").exists())
        assertTrue(hotelBill.memberNumberValue("607329002").exists())
        assertTrue(hotelBill.groupNumberLabel().exists())
        assertTrue(hotelBill.groupNumberValue("1003531").exists())
        //
        assertTrue(hotelBill.chargesCreditCardLabel().exists())
        assertTrue(hotelBill.dropDownText().text == ("概述"))
        assertTrue(hotelBill.dropDownIcon().exists())
        // charges and balance
        hotelBill.pageScroll().flingToEnd(3)
        assertTrue(hotelBill.totalChargesLabel().waitForExists(2000))
        assertTrue(hotelBill.totalChargesValue().text == ("$571.00"))
        assertTrue(hotelBill.totalBalanceLabel().exists())
        assertTrue(hotelBill.totalBalanceValue().text == ("$0.00 CAD"))
        // Links
        assertTrue(hotelBill.authenticityOfHotelBillLabel().exists())
        assertTrue(hotelBill.authenticityOfHotelBillDescription().exists())
        assertTrue(hotelBill.privacyLabel().exists())
        assertTrue(hotelBill.privacyDescriptionTextLink().exists())
        assertTrue(hotelBill.marriottBonusPointsLabel().exists())
        assertTrue(hotelBill.marriottBonusPointsDescription().exists())
        assertTrue(hotelBill.questionAboutBillLabel().exists())
        assertTrue(hotelBill.contactHotelDirectlyLink().exists())
        assertTrue(hotelBill.contactHotelDirectlyLink().text == ("请直接联系您的酒店：+1 213-624-1000。"))

    }
}
