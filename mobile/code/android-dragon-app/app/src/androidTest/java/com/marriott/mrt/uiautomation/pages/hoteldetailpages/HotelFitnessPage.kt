package com.marriott.mrt.uiautomation.pages.hoteldetailpages

import androidx.test.uiautomator.UiObject

interface HotelFitnessPage {
    fun backButton(): UiObject
    fun pageTitle(): UiObject
    fun sectionHeader(instance: Int): UiObject
    fun tileTitle(instance: Int): UiObject
    fun tileInfoHeader(instance: Int): UiObject
    fun tileFeatureItems(instance: Int): UiObject
}