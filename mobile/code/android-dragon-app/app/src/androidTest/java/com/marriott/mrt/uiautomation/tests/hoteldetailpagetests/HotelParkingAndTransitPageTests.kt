package com.marriott.mrt.uiautomation.tests.hoteldetailpagetests

import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.hoteldetailpageimpl.HotelDetailsPageImpl
import com.marriott.mrt.uiautomation.pageimpl.hoteldetailpageimpl.HotelParkingAndTransitPageImpl
import com.marriott.mrt.uiautomation.pages.hoteldetailpages.HotelDetailsPage
import com.marriott.mrt.uiautomation.pages.hoteldetailpages.HotelParkingAndTransitPage
import org.junit.Assert
import org.junit.Test

class HotelParkingAndTransitPageTests : Flows() {

    @Test
    fun hotelParkingAndTransitPage_verification() {
        hotelDetailsPageAccessAsSignedOutUser()
        val hotelDetail: HotelDetailsPage = HotelDetailsPageImpl()
        hotelDetail.pageScroll().flingToEnd(10)
        hotelDetail.pageScroll().scrollIntoView(hotelDetail.parkingAndTransitButton())
        hotelDetail.pageScroll().scrollToEnd(10)
        hotelDetail.parkingAndTransitButton().waitForExists(2000)
        hotelDetail.parkingAndTransitButton().click()
        // Parking and Transit Page Verification
        val hotelTransit: HotelParkingAndTransitPage = HotelParkingAndTransitPageImpl()
        Assert.assertTrue(hotelTransit.pageTitle().waitForExists(7000))
        Assert.assertTrue(hotelTransit.backButton().exists())
        Assert.assertTrue(hotelTransit.featureCategoryTitle("机场").exists())
        Assert.assertTrue(hotelTransit.featureCategoryTitle("租车").exists())
        Assert.assertTrue(hotelTransit.featureCategoryTitle("本地公共汽车站").exists())
        Assert.assertTrue(hotelTransit.featureCategoryTitle("酒店内停车").exists())
        Assert.assertTrue(hotelTransit.featureCategoryTitle("停车").exists())
        Assert.assertTrue(hotelTransit.featureCategoryTitle("地铁站").exists())
        Assert.assertTrue(hotelTransit.featureCategoryTitle("火车站").exists())
        Assert.assertTrue(hotelTransit.featureCategoryTitle("代客停车").exists())
        hotelTransit.featureCategoryTitle("机场").click()
        // Expended window element
        Assert.assertTrue(hotelTransit.expendedWindowTitle("Hollywood Burbank Airport (BUR)").waitForExists(3000))
        Assert.assertTrue(hotelTransit.expendedWindowTitle("John Wayne Airport-Orange County (SNA)").exists())
        Assert.assertTrue(hotelTransit.expendedWindowTitle("Long Beach Airport (LGB)").exists())
    }
}