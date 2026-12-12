package com.marriott.mrt.uiautomation.pages.hoteldetailpages

import androidx.test.uiautomator.UiObject

interface HotelParkingAndTransitPage {
    fun backButton(): UiObject
    fun pageTitle(): UiObject
    fun featureCategoryTitle(text: String): UiObject
    fun featureCategorySubTitle(text: String): UiObject
    fun expendedWindowTitle(text: String): UiObject
    fun expendedWindowBulletPoint(text: String): UiObject

}