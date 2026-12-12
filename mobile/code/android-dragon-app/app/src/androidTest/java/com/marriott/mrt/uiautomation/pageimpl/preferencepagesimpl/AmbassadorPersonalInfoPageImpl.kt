package com.marriott.mrt.uiautomation.pageimpl.preferencepagesimpl

import androidx.test.uiautomator.UiObject
import com.marriott.mrt.uiautomation.helper.findElementByRId
import com.marriott.mrt.uiautomation.helper.findElementByRIdAndText
import com.marriott.mrt.uiautomation.helper.findElementByText
import com.marriott.mrt.uiautomation.pages.preferencepages.AmbassadorPersonalInfoPage

class AmbassadorPersonalInfoPageImpl : AmbassadorPersonalInfoPage {

    override fun backButton(): UiObject {
        return findElementByRId("backButton")
    }

    override fun pageTitle(): UiObject {
        return findElementByRIdAndText("pageTitle", "个人信息")
    }

    override fun pageSubtitle(): UiObject {
        return findElementByRId("subtitle")
    }

    override fun nameField(): UiObject {
        return findElementByRId("nameField")
    }

    override fun occupationDropDown(): UiObject {
        return findElementByRId("occupationField")
    }

    override fun occupationDropDownItem(text: String): UiObject {
        return findElementByText(text)
    }

    override fun spouseNameField(): UiObject {
        return findElementByRId("spouseField")
    }

    override fun additionalInfoLabel(): UiObject {
        return findElementByRId("additionalInfoLabel")
    }

    override fun childrenButton(): UiObject {
        return findElementByRId("childrenLink")
    }

    override fun petsButton(): UiObject {
        return findElementByRId("petsLink")
    }

    override fun saveButton(): UiObject {
        return findElementByRId("saveButton")
    }

}