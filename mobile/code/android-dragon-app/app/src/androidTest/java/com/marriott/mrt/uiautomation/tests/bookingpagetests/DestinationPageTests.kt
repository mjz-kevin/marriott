package com.marriott.mrt.uiautomation.tests.bookingpagetests

import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.HomePageImpl
import com.marriott.mrt.uiautomation.pageimpl.bookingpagesimpl.DestinationPageImpl
import com.marriott.mrt.uiautomation.pages.HomePage
import com.marriott.mrt.uiautomation.pages.bookingpages.DestinationPage
import org.junit.Assert.*
import org.junit.Test

class DestinationPageTests : Flows() {

    @Test
    fun destinationPage_verification() {
        accessHotelDetailPageStub()
        homeScreenAccessAsSignedOutUser()
        val homePage: HomePage = HomePageImpl()
        assertTrue(homePage.currentLocation().waitForExists(10000))
        homePage.currentLocation().click()
        val destinationPage: DestinationPage = DestinationPageImpl()
        destinationPage.pageTitle().waitForExists(3000)
        assertTrue(destinationPage.pageTitle().waitForExists(3000))
        assertTrue(destinationPage.mapIcon().exists())
        assertTrue(destinationPage.mapLabel().exists())
        assertTrue(destinationPage.closeButton().exists())
        assertTrue(destinationPage.searchFieldHintText().exists())
        assertTrue(destinationPage.searchFieldSearchIcon().exists())
        assertTrue(destinationPage.infoIcon().exists())
        assertTrue(destinationPage.locationNotAllowedLabel().exists())
        assertTrue(destinationPage.allowLocationButton().exists())

        // Search field Verification
        destinationPage.searchField().setText("Los Angeles")
        assertTrue(destinationPage.locationSuggestion(0).waitForExists(5000))
        assertTrue(destinationPage.locationSuggestion(0).text.contains("Los Angeles"))
        assertTrue(destinationPage.locationSuggestionIcon(0).exists())
        assertTrue(destinationPage.searchFieldClearIcon().exists())
        // Clear Field
        destinationPage.searchFieldClearIcon().click()
        assertTrue(destinationPage.searchFieldHintText().waitForExists(2000))

        // Location Permission Window - Element verification
        destinationPage.allowLocationButton().click()
        assertTrue(destinationPage.locationPermissionWindowTitle().waitForExists(2000))
        assertTrue(destinationPage.locationPermissionWindowSubtitle().exists())
        assertTrue(destinationPage.locationPermissionWindowCloseButton().exists())
        assertTrue(destinationPage.locationPermissionWindowLocationImage().exists())
        assertTrue(destinationPage.locationPermissionWindowCTA().exists())
        destinationPage.locationPermissionWindowCloseButton().click()
        // Map icon interaction
        destinationPage.mapIcon().waitForExists(1000)
        destinationPage.mapIcon().click()
        assertTrue(destinationPage.locationPermissionWindowTitle().waitForExists(2000))
        destinationPage.locationPermissionWindowCloseButton().click()

        // Close page button
        destinationPage.closeButton().waitForExists(1000)
        destinationPage.closeButton().click()
        assertTrue(homePage.signInButton().waitForExists(3000))

    }
}
