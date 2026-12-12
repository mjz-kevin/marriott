package com.marriott.mrt.uiautomation.pageimpl.hoteldetailpageimpl

import androidx.test.uiautomator.UiObject
import com.marriott.mrt.uiautomation.helper.findElementByRId
import com.marriott.mrt.uiautomation.helper.findElementByRIdAndInstance
import com.marriott.mrt.uiautomation.helper.findElementByRIdAndText
import com.marriott.mrt.uiautomation.pages.hoteldetailpages.HotelFitnessPage

class HotelFitnessPageImpl: HotelFitnessPage {

    override fun backButton(): UiObject {
        return findElementByRId("backButton")
    }

    override fun pageTitle(): UiObject {
        return findElementByRIdAndText("pageTitle", "健身")
    }

    override fun sectionHeader(instance: Int): UiObject {
        return findElementByRIdAndInstance("sectionHeader", instance)
    }

    override fun tileTitle(instance: Int): UiObject {
        return findElementByRIdAndInstance("tileTitle", instance)
    }

    override fun tileInfoHeader(instance: Int): UiObject {
        return findElementByRIdAndInstance("tileInfoHeader", instance)
    }

    override fun tileFeatureItems(instance: Int): UiObject {
        return findElementByRIdAndInstance("featuresList", instance)
    }
}