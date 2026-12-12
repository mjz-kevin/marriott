package com.marriott.mrt.uiautomation.pages.preferencepages

import androidx.test.uiautomator.UiObject

interface SavePreferencePopUpPage {
    fun savePreferenceWindowTitle(): UiObject
    fun savePreferenceWindowSubTitle(): UiObject
    fun savePreferenceWindowExitButton(): UiObject
    fun savePreferenceWindowSaveButton(): UiObject
}