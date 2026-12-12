package com.marriott.mrt.uiautomation.pageimpl.preferencepagesimpl

import androidx.test.uiautomator.UiObject
import com.marriott.mrt.uiautomation.helper.findElementByText
import com.marriott.mrt.uiautomation.pages.preferencepages.SavePreferencePopUpPage

class SavePreferencePopUpPageImpl : SavePreferencePopUpPage {

    private val subtitle = "您的偏好尚未保存。您仍然要退出吗？"

    override fun savePreferenceWindowTitle(): UiObject {
        return findElementByText("保存偏好？")
    }

    override fun savePreferenceWindowSubTitle(): UiObject {
        return findElementByText(subtitle)
    }

    override fun savePreferenceWindowExitButton(): UiObject {
        return findElementByText("退出")
    }

    override fun savePreferenceWindowSaveButton(): UiObject {
        return findElementByText("保存")
    }
}