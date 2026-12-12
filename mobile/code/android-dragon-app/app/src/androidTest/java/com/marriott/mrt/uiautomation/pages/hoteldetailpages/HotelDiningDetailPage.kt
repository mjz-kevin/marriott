package com.marriott.mrt.uiautomation.pages.hoteldetailpages

import androidx.test.uiautomator.UiObject

interface HotelDiningDetailPage {
    fun backButton(): UiObject
    fun shareButton(): UiObject
    fun restaurantName(): UiObject
    fun restaurantType(): UiObject
    fun restaurantDescription(): UiObject
    fun restaurantHours(): UiObject
    fun makeReservationButton(): UiObject
}