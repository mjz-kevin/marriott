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

class DiscoverPageTests : Flows() {

    @Test
    fun discoverPage_elementVerification() {
        homeScreenAccessAsSignedOutUser()
        val homePage: HomePage = HomePageImpl()
        Assert.assertTrue(homePage.currentLocation().waitForExists(9000))
        val bottomNav: BottomNavigationPage = BottomNavigationPageImpl()
        bottomNav.bookButton().click()

        // Verify Explore page elements // inspiration Section
        val discoverPage: DiscoverPage = DiscoverPageImpl()
        Assert.assertTrue(discoverPage.pageTitle().waitForExists(9000))
        Assert.assertTrue(discoverPage.inspirationTab().exists())
        Assert.assertTrue(discoverPage.brandsTab().exists())
        Assert.assertTrue(discoverPage.todayInspirationButton().exists())
        Assert.assertTrue(discoverPage.inspirationCardSubTitle(0).exists())
        Assert.assertTrue(discoverPage.inspirationCardTitle(0).exists())
        Assert.assertTrue(discoverPage.inspirationCardSubTitle(1).exists())
        Assert.assertTrue(discoverPage.inspirationCardTitle(1).exists())
        Assert.assertFalse(discoverPage.inspirationCardSubTitle(2).exists())
        Assert.assertTrue(discoverPage.inspirationCardTitle(2).exists())
        Assert.assertFalse(discoverPage.inspirationCardSubTitle(3).exists())
        Assert.assertTrue(discoverPage.inspirationCardTitle(3).exists())
        discoverPage.pageScroll().flingToEnd(4)
        // Verify Destination Section
        Assert.assertTrue(discoverPage.destinationSectionTitle().waitForExists(1000))
        Assert.assertTrue(discoverPage.destinationSectionViewSwitch().exists())
        Assert.assertTrue(discoverPage.destinationCardTitle(0).exists())
        Assert.assertTrue(discoverPage.destinationCardSubTitle(0).exists())
        Assert.assertTrue(discoverPage.destinationCardTitle(1).exists())
        Assert.assertTrue(discoverPage.destinationCardSubTitle(1).exists())
        Assert.assertTrue(discoverPage.destinationCardTitle(2).exists())
        Assert.assertTrue(discoverPage.destinationCardSubTitle(2).exists())
        // Click the Brands Tab and verify the Brands page Elements
        discoverPage.brandsTab().click()
        Assert.assertTrue(discoverPage.learnAboutBrandsLabel().waitForExists(1000))
        Assert.assertTrue(discoverPage.brandsPageDescription().exists())
        Assert.assertTrue(discoverPage.brandSectionTypeLabel("奢华").exists())
        Assert.assertTrue(discoverPage.findBrandNearByButton().exists())
        Assert.assertTrue(discoverPage.brandCarouselLogo().exists())

        Assert.assertTrue(discoverPage.brandCardHotelName().exists())
        Assert.assertTrue(discoverPage.brandCardKnowTheBrandButton().exists())
        Assert.assertTrue(discoverPage.brandCardDescription().exists())
        Assert.assertTrue(discoverPage.brandCardExploreBrandButton().exists())

    }

    @Test
    fun discoverPage_BottomSheet() {
        homeScreenAccessAsSignedOutUser()
        val homePage: HomePage = HomePageImpl()
        Assert.assertTrue(homePage.currentLocation().waitForExists(9000))
        val bottomNav: BottomNavigationPage = BottomNavigationPageImpl()
        bottomNav.bookButton().click()
        val discoverPage: DiscoverPage = DiscoverPageImpl()
        Assert.assertTrue(discoverPage.pageTitle().waitForExists(9000))
        discoverPage.brandsTab().click()
        Assert.assertTrue(discoverPage.learnAboutBrandsLabel().waitForExists(1000))
        // click Explore brand button and verify the bottom sheet elements
        discoverPage.brandCardExploreBrandButton().click()
        Assert.assertTrue(discoverPage.bottomSheetTitle().waitForExists(1000))
        Assert.assertTrue(discoverPage.bottomSheetTitle().text == ("位置权限使用说明"))
        Assert.assertTrue(discoverPage.bottomSheetCloseButton().exists())
        Assert.assertTrue(discoverPage.bottomSheetImage().exists())
        Assert.assertTrue(
                discoverPage.bottomSheetDescription().text == ("您目前主动请求的搜索附近酒店功能是基于您当前的位置信息提供的，请您同意我们获取您的位置信息以便为您提供该搜索功能。")
        )
        Assert.assertTrue(discoverPage.bottomSheetCtaButton().exists())
        // Close the bottom sheet and access it with Hotel Nearby button
        discoverPage.bottomSheetCloseButton().click()
        discoverPage.findBrandNearByButton().click()
        Assert.assertTrue(discoverPage.bottomSheetTitle().waitForExists(1000))
    }

    @Test
    fun discoverPage_inspirationAndDestinationCardActions() {
        homeScreenAccessAsSignedOutUser()
        stubOfferById("offerById.json", 200)
        val homePage: HomePage = HomePageImpl()
        Assert.assertTrue(homePage.currentLocation().waitForExists(9000))
        val bottomNav: BottomNavigationPage = BottomNavigationPageImpl()
        bottomNav.bookButton().click()
        val discoverPage: DiscoverPage = DiscoverPageImpl()
        Assert.assertTrue(discoverPage.pageTitle().waitForExists(9000))
        discoverPage.inspirationCardTitle(1).click()
        val offerDetails : OfferDetailsPage = OfferDetailsPageImpl()
        Assert.assertTrue(offerDetails.offerTitle().waitForExists(5000))

    }
}
