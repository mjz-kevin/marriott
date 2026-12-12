package com.marriott.mrt.uiautomation.pageimpl.hoteldetailpageimpl

import androidx.test.uiautomator.UiObject
import com.marriott.mrt.uiautomation.helper.findElementByRId
import com.marriott.mrt.uiautomation.helper.findElementByRIdAndText
import com.marriott.mrt.uiautomation.pages.hoteldetailpages.HotelHousekeepingPage

class HotelHousekeepingPageImpl : HotelHousekeepingPage {

    private val description = "这家酒店在您住宿期间每天都提供客房服务。"

    override fun backButton(): UiObject {
        return findElementByRId("backButton")
    }

    override fun pageTitle(): UiObject {
        return findElementByRIdAndText("pageTitle", "客房服务")
    }

    override fun pageDescription(): UiObject {
        return findElementByRIdAndText("pageDescription", description)
    }
}