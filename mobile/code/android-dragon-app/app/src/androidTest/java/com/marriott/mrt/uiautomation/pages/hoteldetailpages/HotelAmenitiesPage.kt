package com.marriott.mrt.uiautomation.pages.hoteldetailpages

import androidx.test.uiautomator.UiObject

interface HotelAmenitiesPage {
    fun backButton(): UiObject
    fun pageTitle(): UiObject
    fun featureCategoryTitle(text: String): UiObject
    fun bulletText(text: String): UiObject
}