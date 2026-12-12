package com.marriott.mrt.uiautomation.tests.hoteldetailpagetests

import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.hoteldetailpageimpl.HotelDetailsPageImpl
import com.marriott.mrt.uiautomation.pageimpl.hoteldetailpageimpl.PhotoGalleryPageImpl
import com.marriott.mrt.uiautomation.pages.hoteldetailpages.HotelDetailsPage
import com.marriott.mrt.uiautomation.pages.hoteldetailpages.PhotoGalleryPage
import org.junit.Assert
import org.junit.Test

class PhotoGalleryPageTests : Flows() {

    @Test
    fun photoGalleryPage_verification() {
        hotelDetailsPageAccessAsSignedOutUser()

        val hotelDetail: HotelDetailsPage = HotelDetailsPageImpl()
        hotelDetail.hotelLogo().click()
        val photoGallery: PhotoGalleryPage = PhotoGalleryPageImpl()
        Assert.assertTrue(photoGallery.backButton().waitForExists(5000))
        Assert.assertTrue(photoGallery.selectedTabName("全部").exists())
        Assert.assertTrue(photoGallery.image(0).exists())
        Assert.assertTrue(photoGallery.image(1).exists())
        Assert.assertTrue(photoGallery.unSelectedTabName("酒店景观").exists())
    }
}