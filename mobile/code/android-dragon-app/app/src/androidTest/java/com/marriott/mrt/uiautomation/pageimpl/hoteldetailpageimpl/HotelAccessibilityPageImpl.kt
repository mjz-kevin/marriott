package com.marriott.mrt.uiautomation.pageimpl.hoteldetailpageimpl

import androidx.test.uiautomator.UiObject
import com.marriott.mrt.uiautomation.helper.findElementByRId
import com.marriott.mrt.uiautomation.helper.findElementByRIdAndText
import com.marriott.mrt.uiautomation.pages.hoteldetailpages.HotelAccessibilityPage

class HotelAccessibilityPageImpl: HotelAccessibilityPage {


    override fun backButton(): UiObject {

        return findElementByRId("backButton")
    }

    override fun pageTitle(): UiObject {
        return findElementByRIdAndText("pageTitle", "无障碍")
    }

    override fun featureCategoryTitle(text: String): UiObject {
        return findElementByRIdAndText("featureTitle", text)
    }

    override fun featureCategoryBulletText(text: String): UiObject {
        return findElementByRIdAndText("bulletText", text)
    }

    override fun accessibilityMoreInfoText(): UiObject {
        return findElementByRId("accessibilityMoreInfo")
    }
}