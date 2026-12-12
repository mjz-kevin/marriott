package com.marriott.mrt.uiautomation.pageimpl.preferencepagesimpl

import androidx.test.uiautomator.UiObject
import com.marriott.mrt.uiautomation.helper.findElementByRId
import com.marriott.mrt.uiautomation.helper.findElementByRIdAndInstance
import com.marriott.mrt.uiautomation.pages.preferencepages.AmbassadorPetPage

class AmbassadorPetPageImpl  : AmbassadorPetPage {

    override fun backButton(): UiObject {
        return findElementByRId("backButton")
    }

    override fun pageTitle(): UiObject {
        return findElementByRId("pageTitle")
    }

    override fun pageDescriptions(): UiObject {
        return findElementByRId("pageDescription")
    }

    override fun petNameField(instance: Int): UiObject {
        return findElementByRIdAndInstance("petNameField", instance)
    }

    override fun petTypeField(instance: Int): UiObject {
        return findElementByRIdAndInstance("petTypeField", instance)
    }

    override fun petTravelInfoField(instance: Int): UiObject {
        return findElementByRIdAndInstance("petTravelInfoField", instance)
    }

    override fun saveButton(): UiObject {
        return findElementByRId("saveButton")
    }
}