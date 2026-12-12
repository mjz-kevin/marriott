package com.marriott.mrt.uiautomation.pages.preferencepages

import androidx.test.uiautomator.UiObject

interface PreferencePageBottomSheetPage {

    fun closeButton(): UiObject
    fun pageTitle(): UiObject
    fun pageSubtitle(): UiObject
    fun personalizedStaySwitch(): UiObject
    fun personalizedStayDescription(): UiObject
    fun saveButton(): UiObject
    fun closeNotificationIfExist()

}