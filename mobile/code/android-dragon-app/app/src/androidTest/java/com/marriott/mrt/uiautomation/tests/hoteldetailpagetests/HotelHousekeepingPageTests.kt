package com.marriott.mrt.uiautomation.tests.hoteldetailpagetests

import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.hoteldetailpageimpl.HotelDetailsPageImpl
import com.marriott.mrt.uiautomation.pageimpl.hoteldetailpageimpl.HotelHousekeepingPageImpl
import com.marriott.mrt.uiautomation.pages.hoteldetailpages.HotelDetailsPage
import com.marriott.mrt.uiautomation.pages.hoteldetailpages.HotelHousekeepingPage
import org.junit.Assert
import org.junit.Test

class HotelHousekeepingPageTests : Flows() {

    @Test
    fun hotelAttractionPage_verification() {
        hotelDetailsPageAccessAsSignedOutUser()
        val hotelDetail: HotelDetailsPage = HotelDetailsPageImpl()
        hotelDetail.pageScroll().flingToEnd(10)
        hotelDetail.pageScroll().scrollIntoView(hotelDetail.houseKeepingButton())
        hotelDetail.pageScroll().scrollToEnd(10)
        hotelDetail.houseKeepingButton().waitForExists(2000)
        hotelDetail.houseKeepingButton().click()
        // Hotel housekeeping Page verification
        val houseKeeping: HotelHousekeepingPage = HotelHousekeepingPageImpl()
        Assert.assertTrue(houseKeeping.pageTitle().waitForExists(7000))
        Assert.assertTrue(houseKeeping.backButton().exists())
        Assert.assertTrue(houseKeeping.pageDescription().exists())

    }
}