package com.marriott.mrt.uiautomation.pages.hoteldetailpages

import androidx.test.uiautomator.UiObject

interface HotelAccessibilityPage {
    fun backButton(): UiObject
    fun pageTitle(): UiObject
    fun featureCategoryTitle(text: String): UiObject
    fun featureCategoryBulletText(text: String): UiObject
    fun accessibilityMoreInfoText(): UiObject
}