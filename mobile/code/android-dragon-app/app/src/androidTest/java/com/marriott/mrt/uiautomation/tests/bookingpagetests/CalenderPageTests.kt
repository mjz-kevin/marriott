package com.marriott.mrt.uiautomation.tests.bookingpagetests

import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.HomePageImpl
import com.marriott.mrt.uiautomation.pageimpl.bookingpagesimpl.CalenderPageImpl
import com.marriott.mrt.uiautomation.pageimpl.bookingpagesimpl.DestinationPageImpl
import com.marriott.mrt.uiautomation.pages.HomePage
import com.marriott.mrt.uiautomation.pages.bookingpages.CalenderPage
import com.marriott.mrt.uiautomation.pages.bookingpages.DestinationPage
import org.junit.Assert
import org.junit.Test

class CalenderPageTests : Flows() {

    @Test
    fun calenderPage_verification() {
        accessNewUserAccountStub()
        accessCartWithItemStub()
        homeScreenAccessAsSignedInUser(newUser, idPhrase1)
        val homePage : HomePage = HomePageImpl()
        homePage.currentLocation().waitForExists(9000)
        homePage.currentLocation().click()
        val destinationPage : DestinationPage = DestinationPageImpl()
        destinationPage.pageTitle().waitForExists(3000)
        destinationPage.searchField().setText("Los Angeles")
        destinationPage.locationSuggestion(0).waitForExists(5000)
        Thread.sleep(4000)
        destinationPage.locationSuggestion(0).click()
        homePage.bookingStartDate().waitForExists(3000)
        homePage.bookingStartDate().click()
        // verify the Calender Elements
        val calender: CalenderPage = CalenderPageImpl()
        Assert.assertTrue(calender.continueBookingButton().waitForExists(5000))
        Assert.assertTrue(calender.calenderTitle().exists())
        Assert.assertTrue(calender.closeButton().exists())
        Assert.assertTrue(calender.checkInDate().exists())
        Assert.assertTrue(calender.checkOutDate().exists())
        Assert.assertTrue(calender.dayOfWeek("日").exists())
        Assert.assertTrue(calender.dayOfWeek("三").exists())
        Assert.assertTrue(calender.dayOfWeek("四").exists())
        Assert.assertTrue(calender.dayOfWeek("五").exists())
        Assert.assertTrue(calender.dayOfWeek("六").exists())
        Assert.assertTrue(calender.monthTitle().exists())
        Assert.assertTrue(calender.viewPriceLabel().exists())
        Assert.assertTrue(calender.viewPriceCheckBox().exists())

    }
}
