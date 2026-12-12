package com.marriott.mrt.uiautomation.tests.hoteldetailpagetests

import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.hoteldetailpageimpl.HotelDetailsPageImpl
import com.marriott.mrt.uiautomation.pageimpl.hoteldetailpageimpl.HotelFitnessPageImpl
import com.marriott.mrt.uiautomation.pages.hoteldetailpages.HotelDetailsPage
import com.marriott.mrt.uiautomation.pages.hoteldetailpages.HotelFitnessPage
import org.junit.Assert
import org.junit.Test

class HotelFitnessPageTests  : Flows() {

    @Test
    fun hotelFitnessPage_verification() {
        hotelDetailsPageAccessAsSignedOutUser()
        val hotelDetail: HotelDetailsPage = HotelDetailsPageImpl()
        hotelDetail.pageScroll().flingToEnd(10)
        hotelDetail.pageScroll().scrollIntoView(hotelDetail.fitnessButton())
        hotelDetail.pageScroll().scrollToEnd(10)
        hotelDetail.fitnessButton().waitForExists(2000)
        hotelDetail.fitnessButton().click()
        // Hotel Fitness Page verification
        val fitness: HotelFitnessPage = HotelFitnessPageImpl()
        Assert.assertTrue(fitness.pageTitle().waitForExists(5000))
        Assert.assertTrue(fitness.backButton().exists())
        //
        Assert.assertTrue(fitness.sectionHeader(0).exists())
        Assert.assertTrue(fitness.tileTitle(0).exists())
        Assert.assertTrue(fitness.tileInfoHeader(0).exists())
        Assert.assertTrue(fitness.tileFeatureItems(0).exists())

    }
}