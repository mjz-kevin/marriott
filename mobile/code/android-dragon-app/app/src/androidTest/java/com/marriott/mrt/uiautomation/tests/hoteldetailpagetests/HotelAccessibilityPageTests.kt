package com.marriott.mrt.uiautomation.tests.hoteldetailpagetests

import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.hoteldetailpageimpl.HotelAccessibilityPageImpl
import com.marriott.mrt.uiautomation.pageimpl.hoteldetailpageimpl.HotelDetailsPageImpl
import com.marriott.mrt.uiautomation.pages.hoteldetailpages.HotelAccessibilityPage
import com.marriott.mrt.uiautomation.pages.hoteldetailpages.HotelDetailsPage
import org.junit.Assert
import org.junit.Test

class HotelAccessibilityPageTests : Flows() {
    private val moreInfoNote =
            "有关我们的无障碍客房、公共区域、或与特定残障相关特殊服务的物理特征的更多信息，请致电"
    @Test
    fun hotelAccessibilityPage_verification() {
        hotelDetailsPageAccessAsSignedOutUser()
        val hotelDetail: HotelDetailsPage = HotelDetailsPageImpl()
        hotelDetail.pageScroll().flingToEnd(10)
        hotelDetail.pageScroll().scrollIntoView(hotelDetail.accessibilityButton())
        hotelDetail.pageScroll().scrollToEnd(10)
        hotelDetail.accessibilityButton().waitForExists(2000)
        hotelDetail.accessibilityButton().click()
        // Hotel accessibility Page verification
        val accessibilityPage: HotelAccessibilityPage = HotelAccessibilityPageImpl()
        Assert.assertTrue(accessibilityPage.pageTitle().waitForExists(5000))
        Assert.assertTrue(accessibilityPage.featureCategoryTitle("无障碍设施").exists())
        Assert.assertTrue(accessibilityPage.backButton().exists())
        Assert.assertTrue(accessibilityPage.accessibilityMoreInfoText().text.contains(moreInfoNote))
        // Sub Feature
        accessibilityPage.featureCategoryTitle("无障碍设施").click()
        Assert.assertTrue(
                accessibilityPage.featureCategoryBulletText("会议室备提供助听设备")
                        .waitForExists(2000)
        )
        Assert.assertTrue(
                accessibilityPage.featureCategoryBulletText("会议空间和宴会厅").waitForExists(2000)
        )

    }
}