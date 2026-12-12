package com.marriott.mrt.uiautomation.pages.bookingpages

import androidx.test.uiautomator.UiObject

interface CalenderPage {
    fun calenderTitle(): UiObject
    fun closeButton(): UiObject
    fun checkInDate(): UiObject
    fun rightArrowIcon(): UiObject
    fun checkOutDate(): UiObject
    fun monthTitle(): UiObject
    fun viewPriceLabel(): UiObject
    fun viewPriceCheckBox(): UiObject
    fun dayOfWeek(text: String): UiObject
    fun continueBookingButton(): UiObject

}