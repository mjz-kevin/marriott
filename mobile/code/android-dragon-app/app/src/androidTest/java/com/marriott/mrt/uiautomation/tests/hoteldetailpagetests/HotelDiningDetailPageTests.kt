package com.marriott.mrt.uiautomation.tests.hoteldetailpagetests

import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.hoteldetailpageimpl.HotelDetailsPageImpl
import com.marriott.mrt.uiautomation.pageimpl.hoteldetailpageimpl.HotelDiningDetailPageImpl
import com.marriott.mrt.uiautomation.pageimpl.hoteldetailpageimpl.HotelDiningPageImpl
import com.marriott.mrt.uiautomation.pages.hoteldetailpages.HotelDetailsPage
import com.marriott.mrt.uiautomation.pages.hoteldetailpages.HotelDiningDetailPage
import com.marriott.mrt.uiautomation.pages.hoteldetailpages.HotelDiningPage
import org.junit.Assert
import org.junit.Test

class HotelDiningDetailPageTests : Flows() {

    @Test
    fun hotelDiningDetailPage_verification() {
        hotelDetailsPageAccessAsSignedOutUser()
        val hotelDetail: HotelDetailsPage = HotelDetailsPageImpl()
        hotelDetail.pageScroll().flingToEnd(10)
        hotelDetail.pageScroll().scrollIntoView(hotelDetail.diningButton())
        hotelDetail.pageScroll().scrollToEnd(10)
        hotelDetail.diningButton().waitForExists(2000)
        hotelDetail.diningButton().click()
        val dining: HotelDiningPage = HotelDiningPageImpl()
        Assert.assertTrue(dining.pageTitle().waitForExists(7000))
        Assert.assertTrue(dining.tileHotelName(0).click())
        // Hotel Dining Details Page verification
        val diningDetail: HotelDiningDetailPage = HotelDiningDetailPageImpl()
        Assert.assertTrue(diningDetail.backButton().waitForExists(10000))
        Assert.assertTrue(diningDetail.restaurantName().exists())
        Assert.assertTrue(diningDetail.restaurantType().exists())
        Assert.assertTrue(diningDetail.restaurantDescription().exists())
        Assert.assertTrue(diningDetail.restaurantHours().exists())
        Assert.assertTrue(diningDetail.makeReservationButton().exists())

    }
}