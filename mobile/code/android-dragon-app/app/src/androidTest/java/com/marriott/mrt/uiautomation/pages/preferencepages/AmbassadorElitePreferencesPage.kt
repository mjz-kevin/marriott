package com.marriott.mrt.uiautomation.pages.preferencepages

import androidx.test.uiautomator.UiObject

interface AmbassadorElitePreferencesPage {
    fun backButton(): UiObject
    fun pageTitle(): UiObject
    fun pageDescriptions(): UiObject
    fun personalInfo(): UiObject
    fun ambassadorService(): UiObject
    fun experiences(): UiObject
    fun closeBottomSheetIfExist()
}