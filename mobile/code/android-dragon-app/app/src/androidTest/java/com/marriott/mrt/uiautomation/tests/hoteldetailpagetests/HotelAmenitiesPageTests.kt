package com.marriott.mrt.uiautomation.tests.hoteldetailpagetests

import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.hoteldetailpageimpl.HotelAmenitiesPageImpl
import com.marriott.mrt.uiautomation.pageimpl.hoteldetailpageimpl.HotelDetailsPageImpl
import com.marriott.mrt.uiautomation.pages.hoteldetailpages.HotelAmenitiesPage
import com.marriott.mrt.uiautomation.pages.hoteldetailpages.HotelDetailsPage
import org.junit.Assert
import org.junit.Test

class HotelAmenitiesPageTests : Flows() {

    @Test
    fun hotelAmenitiesPage_verification() {
        hotelDetailsPageAccessAsSignedOutUser()
        val hotelDetail: HotelDetailsPage = HotelDetailsPageImpl()
        hotelDetail.pageScroll().flingToEnd(9)
        hotelDetail.pageScroll().flingToEnd(5)

        hotelDetail.keyAmenitiesViewAllButton().waitForExists(2000)
        hotelDetail.keyAmenitiesViewAllButton().click()
        // Hotel accessibility Page verification
        val amenities: HotelAmenitiesPage = HotelAmenitiesPageImpl()
        Assert.assertTrue(amenities.pageTitle().waitForExists(8000))
        Assert.assertTrue(amenities.backButton().exists())
        Assert.assertTrue(amenities.featureCategoryTitle("一般客房设施").exists())
        Assert.assertTrue(amenities.featureCategoryTitle("停车服务").exists())
        Assert.assertTrue(amenities.featureCategoryTitle("免费服务").exists())
        Assert.assertTrue(amenities.featureCategoryTitle("厨房设施").exists())
        Assert.assertTrue(amenities.featureCategoryTitle("商务服务").exists())
        Assert.assertTrue(amenities.featureCategoryTitle("商务设施").exists())
        Assert.assertTrue(amenities.featureCategoryTitle("宠物政策").exists())
        // extended page elements
        amenities.featureCategoryTitle("一般客房设施").click()
        Assert.assertTrue(amenities.bulletText("咖啡/茶饮服务").waitForExists(4000))
        Assert.assertTrue(amenities.bulletText("保险箱").waitForExists(3000))
        Assert.assertTrue(amenities.bulletText("折叠床").waitForExists(3000))
        Assert.assertTrue(amenities.bulletText("折叠沙发床").waitForExists(3000))
        Assert.assertTrue(amenities.bulletText("熨斗和熨衣板").waitForExists(3000))

    }
}