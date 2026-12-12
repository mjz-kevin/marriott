package com.marriott.mrt.uiautomation.pages.preferencepages

import androidx.test.uiautomator.UiObject

interface AmbassadorPetPage {
    fun backButton(): UiObject
    fun pageTitle(): UiObject
    fun pageDescriptions(): UiObject
    fun petNameField(instance: Int): UiObject
    fun petTypeField(instance: Int): UiObject
    fun petTravelInfoField(instance: Int): UiObject
    fun saveButton(): UiObject
}