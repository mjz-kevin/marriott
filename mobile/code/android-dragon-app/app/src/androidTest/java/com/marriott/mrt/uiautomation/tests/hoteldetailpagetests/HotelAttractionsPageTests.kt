package com.marriott.mrt.uiautomation.tests.hoteldetailpagetests

import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.hoteldetailpageimpl.HotelAttractionsPageImpl
import com.marriott.mrt.uiautomation.pageimpl.hoteldetailpageimpl.HotelDetailsPageImpl
import com.marriott.mrt.uiautomation.pages.hoteldetailpages.HotelAttractionsPage
import com.marriott.mrt.uiautomation.pages.hoteldetailpages.HotelDetailsPage
import org.junit.Assert
import org.junit.Test

class HotelAttractionsPageTests : Flows() {

    @Test
    fun hotelAttractionPage_verification() {
        hotelDetailsPageAccessAsSignedOutUser()
        val hotelDetail: HotelDetailsPage = HotelDetailsPageImpl()
        hotelDetail.pageScroll().flingToEnd(10)
        hotelDetail.pageScroll().scrollIntoView(hotelDetail.attractionsButton())
        hotelDetail.pageScroll().scrollToEnd(10)
        hotelDetail.attractionsButton().waitForExists(2000)
        hotelDetail.attractionsButton().click()
        // Hotel Attraction Page verification
        val attractionsPage: HotelAttractionsPage = HotelAttractionsPageImpl()
        Assert.assertTrue(attractionsPage.pageTitle().waitForExists(10000))
        Assert.assertTrue(attractionsPage.featureAttractionCategoryTitle("会议中心").exists())
        Assert.assertTrue(attractionsPage.backButton().exists())

    }
}