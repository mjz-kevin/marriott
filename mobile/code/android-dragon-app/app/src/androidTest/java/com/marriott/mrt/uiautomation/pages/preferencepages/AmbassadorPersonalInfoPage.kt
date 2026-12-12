package com.marriott.mrt.uiautomation.pages.preferencepages

import androidx.test.uiautomator.UiObject

interface AmbassadorPersonalInfoPage {
    fun backButton(): UiObject
    fun pageTitle(): UiObject
    fun pageSubtitle(): UiObject
    fun nameField(): UiObject
    fun occupationDropDown(): UiObject
    fun occupationDropDownItem(text: String): UiObject
    fun spouseNameField(): UiObject
    fun additionalInfoLabel(): UiObject
    fun childrenButton(): UiObject
    fun petsButton(): UiObject
    fun saveButton(): UiObject

}