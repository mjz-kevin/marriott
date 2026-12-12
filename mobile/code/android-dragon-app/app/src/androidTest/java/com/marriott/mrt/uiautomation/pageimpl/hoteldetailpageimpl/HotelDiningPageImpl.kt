package com.marriott.mrt.uiautomation.pageimpl.hoteldetailpageimpl

import androidx.test.uiautomator.UiObject
import com.marriott.mrt.uiautomation.helper.findElementByRId
import com.marriott.mrt.uiautomation.helper.findElementByRIdAndInstance
import com.marriott.mrt.uiautomation.helper.findElementByRIdAndText
import com.marriott.mrt.uiautomation.pages.hoteldetailpages.HotelDiningPage

class HotelDiningPageImpl : HotelDiningPage {
    override fun backButton(): UiObject {
        return findElementByRId("backButton")
    }

    override fun pageTitle(): UiObject {
        return findElementByRIdAndText("pageTitle", "餐饮")
    }

    override fun sectionHeader(instance: Int): UiObject {
        return findElementByRIdAndInstance("sectionHeader", instance)
    }

    override fun tileHotelName(instance: Int): UiObject {
        return findElementByRIdAndInstance("hotelName", instance)
    }

    override fun tileDefaultImage(instance: Int): UiObject {
        return findElementByRIdAndInstance("defaultImage", instance)
    }

    override fun tileDynamicImage(instance: Int): UiObject {
        return findElementByRIdAndInstance("defaultImage", instance)
    }

    override fun tileFoodType(instance: Int): UiObject {
        return findElementByRIdAndInstance("foodType", instance)
    }
}