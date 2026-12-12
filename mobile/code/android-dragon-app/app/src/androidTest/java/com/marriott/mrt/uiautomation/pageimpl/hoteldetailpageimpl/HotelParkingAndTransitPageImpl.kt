package com.marriott.mrt.uiautomation.pageimpl.hoteldetailpageimpl

import androidx.test.uiautomator.UiObject
import com.marriott.mrt.uiautomation.helper.findElementByRId
import com.marriott.mrt.uiautomation.helper.findElementByRIdAndText
import com.marriott.mrt.uiautomation.helper.findElementByText
import com.marriott.mrt.uiautomation.pages.hoteldetailpages.HotelParkingAndTransitPage

class HotelParkingAndTransitPageImpl : HotelParkingAndTransitPage {

    override fun backButton(): UiObject {
        return findElementByRId("backButton")
    }

    override fun pageTitle(): UiObject {
        return findElementByRIdAndText("pageTitle", "停车与交通")
    }

    override fun featureCategoryTitle(text: String): UiObject {
        return findElementByRIdAndText("featureTitle", text)
    }

    override fun featureCategorySubTitle(text: String): UiObject {
        return findElementByRIdAndText("featureSubTitle", text)
    }

    override fun expendedWindowTitle(text: String): UiObject {
        return findElementByText(text)
    }

    override fun expendedWindowBulletPoint(text: String): UiObject {
        return findElementByRIdAndText("bulletText", text)
    }

}