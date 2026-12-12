package com.marriott.mrt.uiautomation.pages.hoteldetailpages

import androidx.test.uiautomator.UiObject

interface HotelDiningPage {
    fun backButton(): UiObject
    fun pageTitle(): UiObject
    fun sectionHeader(instance: Int): UiObject
    fun tileHotelName(instance: Int): UiObject
    fun tileDefaultImage(instance: Int): UiObject
    fun tileDynamicImage(instance: Int) : UiObject
    fun tileFoodType(instance: Int): UiObject
}