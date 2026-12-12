package com.marriott.mrt.uiautomation.pages.preferencepages

import androidx.test.uiautomator.UiObject

interface FoodAndBeverageSelectionPage {
    fun backButton(): UiObject
    fun pageTitle(titleText: String): UiObject
    fun subtitleText(text: String): UiObject
    fun itemSelection(text: String): UiObject
    fun saveButton(): UiObject

}