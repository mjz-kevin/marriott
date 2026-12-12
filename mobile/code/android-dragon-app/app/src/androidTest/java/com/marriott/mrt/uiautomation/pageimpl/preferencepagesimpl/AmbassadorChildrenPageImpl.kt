package com.marriott.mrt.uiautomation.pageimpl.preferencepagesimpl

import androidx.test.uiautomator.UiObject
import com.marriott.mrt.uiautomation.helper.findElementByRId
import com.marriott.mrt.uiautomation.helper.findElementByRIdAndInstance
import com.marriott.mrt.uiautomation.pages.preferencepages.AmbassadorChildrenPage

class AmbassadorChildrenPageImpl : AmbassadorChildrenPage {

    override fun backButton(): UiObject {
        return findElementByRId("backButton")
    }

    override fun pageTitle(): UiObject {
        return findElementByRId("pageTitle")
    }

    override fun pageDescriptions(): UiObject {
        return findElementByRId("pageDescription")
    }

    override fun childNameField(instance: Int): UiObject {
        return findElementByRIdAndInstance("nameField", instance)
    }

    override fun childAgeField(instance: Int): UiObject {
        return findElementByRIdAndInstance("ageField", instance)
    }

    override fun saveButton(): UiObject {
        return findElementByRId("saveButton")
    }
}