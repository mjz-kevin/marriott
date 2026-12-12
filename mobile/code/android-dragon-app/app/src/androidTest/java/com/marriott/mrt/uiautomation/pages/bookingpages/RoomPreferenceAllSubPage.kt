package com.marriott.mrt.uiautomation.pages.bookingpages

import androidx.test.uiautomator.UiObject

interface RoomPreferenceAllSubPage {
    fun backButton(): UiObject
    fun pageTitle(): UiObject
    fun radioButton(instance: Int): UiObject
    fun radioButtonText(text: String): UiObject

}