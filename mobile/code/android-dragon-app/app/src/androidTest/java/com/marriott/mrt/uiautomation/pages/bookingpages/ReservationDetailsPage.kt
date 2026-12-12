package com.marriott.mrt.uiautomation.pages.bookingpages

import androidx.test.uiautomator.UiObject

interface ReservationDetailsPage {
    fun backButton(): UiObject
    fun pageTitle(): UiObject
    fun hotelName(): UiObject
}
