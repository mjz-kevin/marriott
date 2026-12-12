package com.marriott.mrt.uiautomation.pageimpl.hoteldetailpageimpl

import androidx.test.uiautomator.UiObject
import androidx.test.uiautomator.UiScrollable
import com.marriott.mrt.uiautomation.helper.findElementByRId
import com.marriott.mrt.uiautomation.helper.findElementByRIdAndInstance
import com.marriott.mrt.uiautomation.helper.findElementByRIdAndText
import com.marriott.mrt.uiautomation.helper.findScrollableElementByRId
import com.marriott.mrt.uiautomation.pages.hoteldetailpages.PhotoGalleryPage

class PhotoGalleryPageImpl : PhotoGalleryPage {

    override fun backButton(): UiObject {
        return findElementByRId("backButton")
    }

    override fun selectedTabName(text: String): UiObject {
        return findElementByRIdAndText("selectedTab", text)
    }

    override fun unSelectedTabName(text: String): UiObject {
        return findElementByRIdAndText("unSelectedTab", text)
    }

    override fun image(instance: Int): UiObject {
        return findElementByRIdAndInstance("image", instance)
    }

    override fun tabScroll(): UiScrollable {
        return findScrollableElementByRId("rowScroll").setAsHorizontalList()
    }
}