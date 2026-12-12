package com.marriott.mrt.uiautomation.pageimpl.hoteldetailpageimpl

import androidx.test.uiautomator.UiObject
import com.marriott.mrt.uiautomation.helper.findElementByRId
import com.marriott.mrt.uiautomation.helper.findElementByRIdAndText
import com.marriott.mrt.uiautomation.pages.hoteldetailpages.HotelAttractionsPage

class HotelAttractionsPageImpl : HotelAttractionsPage {

    override fun backButton(): UiObject {
        return findElementByRId("backButton")
    }

    override fun pageTitle(): UiObject {
        return findElementByRIdAndText("pageTitle", "风景名胜")
    }

    override fun featureAttractionCategoryTitle(text: String): UiObject {
        return findElementByRIdAndText("featureTitle", text)
    }

    override fun attractionSubItemTitle(text: String): UiObject {
        return findElementByRIdAndText("subItemTitle", text)
    }

    override fun attractionSubItemPhone(text: String): UiObject {
        return findElementByRIdAndText("subItemPhone", text)
    }

    override fun attractionSubItemWebsite(): UiObject {
        return findElementByRIdAndText("subItemWebsite", "访问网站")
    }
}