package com.marriott.mrt.uiautomation.tests.hoteldetailpagetests

import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.hoteldetailpageimpl.HotelDetailsPageImpl
import com.marriott.mrt.uiautomation.pageimpl.hoteldetailpageimpl.HotelDiningPageImpl
import com.marriott.mrt.uiautomation.pages.hoteldetailpages.HotelDetailsPage
import com.marriott.mrt.uiautomation.pages.hoteldetailpages.HotelDiningPage
import org.junit.Assert
import org.junit.Test

class HotelDiningPageTests : Flows() {

    @Test
    fun hotelDiningPage_verification() {
        hotelDetailsPageAccessAsSignedOutUser()
        val hotelDetail: HotelDetailsPage = HotelDetailsPageImpl()
        hotelDetail.pageScroll().flingToEnd(10)
        hotelDetail.pageScroll().scrollIntoView(hotelDetail.diningButton())
        hotelDetail.pageScroll().scrollToEnd(10)
        hotelDetail.diningButton().waitForExists(2000)
        hotelDetail.diningButton().click()
        // Hotel dining Page verification
        val dining: HotelDiningPage = HotelDiningPageImpl()
        Assert.assertTrue(dining.pageTitle().waitForExists(5000))
        Assert.assertTrue(dining.backButton().exists())
        //
        Assert.assertTrue(dining.sectionHeader(0).exists())
        Assert.assertTrue(dining.tileHotelName(0).exists())
        Assert.assertTrue(dining.tileFoodType(0).exists())
    }
}