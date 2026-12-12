package com.marriott.mrt.uiautomation.pages.preferencepages

import androidx.test.uiautomator.UiObject

interface AmbassadorChildrenPage {
    fun backButton(): UiObject
    fun pageTitle(): UiObject
    fun pageDescriptions(): UiObject
    fun childNameField(instance: Int): UiObject
    fun childAgeField(instance: Int): UiObject
    fun saveButton(): UiObject
}