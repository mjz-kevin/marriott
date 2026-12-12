package com.marriott.mrt.uiautomation.pages.hoteldetailpages

import androidx.test.uiautomator.UiObject

interface HotelAttractionsPage {
    fun backButton(): UiObject
    fun pageTitle(): UiObject
    fun featureAttractionCategoryTitle(text: String): UiObject
    fun attractionSubItemTitle(text: String): UiObject
    fun attractionSubItemPhone(text: String): UiObject
    fun attractionSubItemWebsite(): UiObject
}