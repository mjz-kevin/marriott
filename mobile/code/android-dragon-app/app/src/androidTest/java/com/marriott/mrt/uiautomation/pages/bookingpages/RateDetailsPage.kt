package com.marriott.mrt.uiautomation.pages.bookingpages

import androidx.test.uiautomator.UiObject
import androidx.test.uiautomator.UiScrollable

interface RateDetailsPage {
    fun closeButton(): UiObject
    fun pageTitle(): UiObject
    fun hotelName(): UiObject
    fun longTermStayLabel(): UiObject
    fun seeRateDetailsLabel(): UiObject
    fun hotelInfoItemTitle(text: String): UiObject
    fun hotelInfoItemDescription(instance : Int): UiObject
    fun pageScroll(): UiScrollable
}

