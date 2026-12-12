package com.marriott.mrt.uiautomation.pages.bookingpages

import androidx.test.uiautomator.UiObject
import androidx.test.uiautomator.UiScrollable

interface RoomPreferencePage {
    fun backButton(): UiObject
    fun pageTitle(): UiObject
    fun pageDescription(): UiObject
    fun featherFreeRoomCheckBox(): UiObject
    fun accessibilityButton(): UiObject
    fun roomLocationButton(): UiObject
    fun petsCheckBox(): UiObject
    fun cribPackPlayCheckBox(): UiObject
    fun rollAwayBedCheckBox(): UiObject
    fun pillowTypeButton(): UiObject
    fun saveButton(): UiObject
    fun pageScroll(): UiScrollable

}