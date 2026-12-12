package com.marriott.mrt.uiautomation.pageimpl.preferencepagesimpl

import androidx.test.uiautomator.UiObject
import com.marriott.mrt.uiautomation.helper.findElementByRId
import com.marriott.mrt.uiautomation.helper.findElementByRIdAndText
import com.marriott.mrt.uiautomation.pages.preferencepages.AmbassadorElitePreferencesPage

class AmbassadorElitePreferencesPageImpl : AmbassadorElitePreferencesPage {

    override fun backButton(): UiObject {
        return findElementByRId("backButton")
    }

    override fun pageTitle(): UiObject {
        return findElementByRIdAndText("pageTitle","尊贵大使会员偏好")
    }

    override fun pageDescriptions(): UiObject {
        return findElementByRId("subtitleText")
    }

    override fun personalInfo(): UiObject {
        return findElementByRIdAndText("rowTitle","个人信息")
    }

    override fun ambassadorService(): UiObject {
        return findElementByRIdAndText("rowTitle","大使服务")
    }

    override fun experiences(): UiObject {
        return findElementByRIdAndText("rowTitle","精彩体验")
    }

    override fun closeBottomSheetIfExist() {
        val bottomSheetCloseButton = findElementByRId("close")
            if (bottomSheetCloseButton.waitForExists(3000))
                bottomSheetCloseButton.click()

        }    }
