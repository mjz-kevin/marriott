package com.marriott.mrt.uiautomation.pages.hoteldetailpages

import androidx.test.uiautomator.UiObject
import androidx.test.uiautomator.UiScrollable

interface PhotoGalleryPage {
    fun backButton(): UiObject
    fun selectedTabName(text: String): UiObject
    fun unSelectedTabName(text: String): UiObject
    fun image(instance: Int): UiObject
    fun tabScroll(): UiScrollable
}