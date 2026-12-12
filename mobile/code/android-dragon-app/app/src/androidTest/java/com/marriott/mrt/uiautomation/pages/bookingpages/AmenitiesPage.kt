package com.marriott.mrt.uiautomation.pages.bookingpages

import androidx.test.uiautomator.UiObject

interface AmenitiesPage {
    fun backButton(): UiObject
    fun pageTitle(): UiObject
    fun amenityName(): UiObject
    fun amenityItemName(): UiObject

}