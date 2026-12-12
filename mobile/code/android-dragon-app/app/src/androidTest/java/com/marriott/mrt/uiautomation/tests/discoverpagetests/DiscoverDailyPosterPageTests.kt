package com.marriott.mrt.uiautomation.tests.discoverpagetests

import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.BottomNavigationPageImpl
import com.marriott.mrt.uiautomation.pageimpl.HomePageImpl
import com.marriott.mrt.uiautomation.pageimpl.discoverpagesimpl.DiscoverDailyPosterPageImpl
import com.marriott.mrt.uiautomation.pageimpl.discoverpagesimpl.DiscoverPageImpl
import com.marriott.mrt.uiautomation.pages.BottomNavigationPage
import com.marriott.mrt.uiautomation.pages.HomePage
import com.marriott.mrt.uiautomation.pages.discoverpages.DiscoverDailyPosterPage
import com.marriott.mrt.uiautomation.pages.discoverpages.DiscoverPage
import org.junit.Assert
import org.junit.Test

class DiscoverDailyPosterPageTests : Flows() {

    @Test
    fun discoverDailyPosterPage_elements() {
        homeScreenAccessAsSignedOutUser()
        val homePage: HomePage = HomePageImpl()
        Assert.assertTrue(homePage.currentLocation().waitForExists(9000))
        val bottomNav : BottomNavigationPage = BottomNavigationPageImpl()
        bottomNav.bookButton().click()
        val discoverPage : DiscoverPage = DiscoverPageImpl()
        Assert.assertTrue(discoverPage.pageTitle().waitForExists(9000))
        discoverPage.todayInspirationButton().click()
        // Verify the page elements
        val posterPage : DiscoverDailyPosterPage = DiscoverDailyPosterPageImpl()
        Assert.assertTrue(posterPage.currentDate().waitForExists(5000))
        Assert.assertTrue(posterPage.pageDescription().exists())
        Assert.assertTrue(posterPage.favoriteButton().exists())
        Assert.assertTrue(posterPage.posterImage().exists())
        Assert.assertTrue(posterPage.logoImage().exists())
        Assert.assertTrue(posterPage.hotelName().exists())
        Assert.assertTrue(posterPage.viewHotelButton().exists())
        Assert.assertTrue(posterPage.backToExploreButton().exists())


    }
}
