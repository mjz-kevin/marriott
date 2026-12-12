package com.marriott.mrt.uiautomation.tests.tripspagetests

import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.helper.GraphQLWireMockUtils.stubRawGraphQLResponseFromFile
import com.marriott.mrt.uiautomation.pageimpl.BottomNavigationPageImpl
import com.marriott.mrt.uiautomation.pageimpl.tripspagesimpl.TripsPageImpl
import com.marriott.mrt.uiautomation.pages.BottomNavigationPage
import com.marriott.mrt.uiautomation.pages.tripspages.TripsPage
import org.junit.Assert
import org.junit.Test

class TripsPageTests : Flows() {

    @Test
    fun tripsPage_elementVerification_NoTrips() {
        accessNewUserAccountStub()
        stubRawGraphQLResponseFromFile("empty-AndroidTrips.json", "/v1/graph/query/androidTrips")

        tripsScreenAccessAsSignedInUser(newUser, idPhrase1)
        val trips: TripsPage = TripsPageImpl()
        // Verify elements on Current screen
        trips.pageTitle().waitForExists(2000)
        Assert.assertTrue(trips.pastButton().exists())
        Assert.assertTrue(trips.canceledButton().exists())
        Assert.assertTrue(trips.missingStayText().text == ("未看到近期的行程？"))
        Assert.assertTrue(trips.emptyStateImage().exists())
        Assert.assertTrue(
                trips.tripDescriptionText().text == ("暂无近期行程。如果您有行程安排，信息会在这里显示。")
        )
        Assert.assertTrue(trips.bookTripButton().exists())
        // Verify elements on Past screen
        trips.pastButton().click()
        Assert.assertTrue(trips.missingStayText().text == ("遗漏了住宿？"))
        Assert.assertTrue(
                trips.tripDescriptionText().text == ("没有以往行程。如果需要，信息会在这里显示。")
        )
        Assert.assertTrue(trips.bookTripButton().exists())
        // Verify elements on Canceled screen
        trips.canceledButton().click()
        Assert.assertTrue(
                trips.tripDescriptionText().text == ("暂无取消的行程。如果取消了行程，信息会在这里显示。")
        )
        Assert.assertTrue(trips.bookTripButton().exists())

        // Bottom Sheet elements
        trips.currentButton().click()
        trips.missingStayIcon().click()
        Assert.assertTrue(trips.bottomSheetCloseButton().waitForExists(2000))
        Assert.assertTrue(trips.bottomSheetTitle().text == ("未看到近期的行程？"))
        Assert.assertTrue(
                trips.bottomSheetSubtitle().text == ("如果行程未被列出，通常原因是：")
        )
        Assert.assertTrue(
                trips.bottomSheetBulletText(0).text == ("您预订时并未处于登录状态。")
        )
        Assert.assertTrue(
                trips.bottomSheetBulletText(
                        1
                ).text == ("通过第三方网站预订。我们将查找您的预订，但该预订将无法赚取积分。")
        )
        Assert.assertTrue(trips.bottomSheetFindReservationButton().exists())

    }

    @Test
    fun tripsPage_unauthorized_user_elements() {

        homeScreenAccessAsSignedOutUser()
        val bottomNavigation: BottomNavigationPage = BottomNavigationPageImpl()
        bottomNavigation.tripsButton().click()
        val trips: TripsPage = TripsPageImpl()
        // Verify elements on Current screen
        Assert.assertTrue(trips.loggedOutTripTitle().waitForExists(2000))
        Assert.assertTrue(trips.loggedOutTripSubtitle().exists())
        Assert.assertTrue(trips.joinMarriottButton().exists())
        Assert.assertTrue(trips.findExistingReservationButton().exists())

    }

    @Test
    fun tripsPage_elementVerification_available_trips() {
        accessNewUserAccountStub()
        stubUserAccountActivity("common-userAccountActivityWithPastTrips.json", 200)
        stubAndroidTrips("common-TripsAvailable.json", 200)
        stubPropertyBasicInformation("propertyBasicInformationLA.json", 200)


        tripsScreenAccessAsSignedInUser(newUser, idPhrase1)
        val trips: TripsPage = TripsPageImpl()
        trips.pageTitle().waitForExists(2000)

        // Verify elements on Current screen
        Assert.assertTrue(trips.missingStayText().exists())
        Assert.assertTrue(trips.missingStayIcon().exists())
        Assert.assertTrue(trips.reservationHotelImage(0).exists())
        Assert.assertTrue(trips.currentReservationAlertButton(0).exists())
        Assert.assertTrue(trips.currentReservationDate(0).exists())
        Assert.assertTrue(trips.currentReservationConfirmationNumber(0).exists())
        Assert.assertTrue(trips.currentReservationHotelName(0).exists())

        // Verify Elements for Cancelled Elements
        trips.canceledButton().click()
        Assert.assertTrue(trips.cancelledDate().waitForExists(2000))
        Assert.assertTrue(trips.cancellationNumber().exists())
        Assert.assertTrue(trips.cancelledConfirmationNumber().exists())

        // Verify Elements for Past Elements
        trips.pastButton().click()
        Assert.assertTrue(trips.reservationHotelImage(0).exists())
        Assert.assertTrue(trips.reservationHotelLogo(0).waitForExists(25000))
        Assert.assertTrue(trips.pastTripSaveButton(0).exists())
        Assert.assertTrue(trips.pastTripPropertyName(0).exists())
        Assert.assertTrue(trips.pastTripDate(0).exists())
        Assert.assertTrue(trips.pastTripPoints(0).exists())
        Assert.assertTrue(trips.pastTripFolioIcon(0).exists())
        Assert.assertTrue(trips.pastTripFolioButton(0).exists())

    }
}
