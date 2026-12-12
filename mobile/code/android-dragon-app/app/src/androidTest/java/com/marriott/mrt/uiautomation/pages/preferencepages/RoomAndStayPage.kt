package com.marriott.mrt.uiautomation.pages.preferencepages

import androidx.test.uiautomator.UiObject
import androidx.test.uiautomator.UiScrollable

interface RoomAndStayPage {

    fun backButton(): UiObject
    fun pageTitle(): UiObject
    fun roomPreferenceDescription(): UiObject
    fun roomOptionsLabel(): UiObject
    fun featherFreeRoomSwitch(): UiObject
    fun accessibilityButton(): UiObject
    fun roomLocationButton(): UiObject
    fun roomTypeButton(): UiObject
    fun otherPreferenceLabel(): UiObject
    fun extraTowelCheckBox(): UiObject
    fun refrigeratorCheckBox(): UiObject
    fun pillowTypeButton(): UiObject
    fun saveButton(): UiObject
    fun pageScroll(): UiScrollable

}