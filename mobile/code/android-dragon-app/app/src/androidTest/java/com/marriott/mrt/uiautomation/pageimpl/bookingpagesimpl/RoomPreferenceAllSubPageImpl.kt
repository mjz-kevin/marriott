package com.marriott.mrt.uiautomation.pageimpl.bookingpagesimpl

import androidx.test.uiautomator.UiObject
import com.marriott.mrt.uiautomation.helper.findElementByRId
import com.marriott.mrt.uiautomation.helper.findElementByRIdAndChildText
import com.marriott.mrt.uiautomation.helper.findElementByRIdAndInstance
import com.marriott.mrt.uiautomation.pages.bookingpages.RoomPreferenceAllSubPage

class RoomPreferenceAllSubPageImpl: RoomPreferenceAllSubPage {

    override fun backButton(): UiObject {
        return findElementByRId("backButton")
    }

    override fun pageTitle(): UiObject {
        return findElementByRId("pageTitle")
    }

    override fun radioButton(instance: Int): UiObject {
        return findElementByRIdAndInstance("radioButton", instance)
    }

    override fun radioButtonText(text: String): UiObject {
        return findElementByRIdAndChildText("radioButton", text)
    }


}