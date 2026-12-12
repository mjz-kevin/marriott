package com.marriott.mrt.uiautomation.tests.discoverpagetests

import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.BottomNavigationPageImpl
import com.marriott.mrt.uiautomation.pageimpl.HomePageImpl
import com.marriott.mrt.uiautomation.pageimpl.bookingpagesimpl.OfferDetailsPageImpl
import com.marriott.mrt.uiautomation.pageimpl.discoverpagesimpl.DiscoverPageImpl
import com.marriott.mrt.uiautomation.pages.BottomNavigationPage
import com.marriott.mrt.uiautomation.pages.HomePage
import com.marriott.mrt.uiautomation.pages.bookingpages.OfferDetailsPage
import com.marriott.mrt.uiautomation.pages.discoverpages.DiscoverPage
import org.junit.Assert
import org.junit.Test

class OfferDetailsPageTests : Flows() {
    private val termsConditionText = "Offer must fall within valid dates and is only valid through the stay window end date. Limited number of rooms are available for this promotion. Tax is additional. Offer does not apply to groups of 10 or more rooms. Offer cannot be combined with any other promotions. Blackout dates may apply. Advance reservations required. Other restrictions apply. Rates are per room, per night and based on availability at the time of reservations."
    @Test
    fun offerDetailsPage_elementVerification() {
        homeScreenAccessAsSignedOutUser()
        stubOfferById("offerById.json", 200)
        val homePage: HomePage = HomePageImpl()
        Assert.assertTrue(homePage.currentLocation().waitForExists(9000))
        val bottomNav: BottomNavigationPage = BottomNavigationPageImpl()
        bottomNav.bookButton().click()
        val discoverPage: DiscoverPage = DiscoverPageImpl()
        Assert.assertTrue(discoverPage.pageTitle().waitForExists(9000))
        discoverPage.inspirationCardTitle(1).click()
        val offerDetails: OfferDetailsPage = OfferDetailsPageImpl()
        Assert.assertTrue(offerDetails.offerTitle().waitForExists(5000))
        // Verify the elements
        Assert.assertTrue(offerDetails.backButton().exists())
        Assert.assertTrue(offerDetails.shareButton().exists())
        Assert.assertTrue(offerDetails.offerTagImage().exists())
        Assert.assertTrue(offerDetails.offerTitle().text == ("Marriott Bonvoy Squad Family Room"))
        Assert.assertTrue(offerDetails.offerBeginsLabel().exists())
        Assert.assertTrue(offerDetails.offerBeginDate().exists())
        Assert.assertTrue(offerDetails.offerEndsLabel().exists())
        Assert.assertTrue(offerDetails.offerEndDate().exists())
        Assert.assertTrue(offerDetails.minimumStayLabel().exists())
        Assert.assertTrue(offerDetails.minimumStayValue().exists())
        Assert.assertTrue(offerDetails.searchButton().exists())
        // scroll to the bottom
        offerDetails.offerDescription().dragTo(offerDetails.backButton(),5)
        Assert.assertTrue(offerDetails.offerDescriptionHeading().waitForExists(1000))
        Assert.assertTrue(offerDetails.offerDescriptionTeaser().exists())
        Assert.assertTrue(offerDetails.offerDescription().exists())
        Assert.assertTrue(offerDetails.termsAndConditionsButton().exists())
        Assert.assertTrue(offerDetails.searchButton().exists())
        // Access Terms and Conditions Window and verify the elements
        offerDetails.termsAndConditionsButton().click()
        Assert.assertTrue(offerDetails.termsConditionWindowTitle().waitForExists(1000))
        Assert.assertTrue(offerDetails.termsConditionWindowCloseButton().exists())
        Assert.assertTrue(offerDetails.termsConditionWindowDescriptionText().exists())
        Assert.assertTrue(offerDetails.termsConditionWindowDescriptionText().text==(termsConditionText))

    }
}
