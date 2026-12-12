package com.marriott.mrt.uiautomation.pages.preferencepages

import androidx.test.uiautomator.UiObject

interface FolioDeliveryPage {
    fun backButton(): UiObject
    fun pageTitle(): UiObject
    fun pageSubTitle(): UiObject
    fun emailRadioButton(): UiObject
    fun printRadioButton(): UiObject
    fun saveButton(): UiObject

}
