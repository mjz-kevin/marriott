package com.marriott.mrt.uiautomation.pages.discoverpages

import androidx.test.uiautomator.UiObject

interface DiscoverDailyPosterPage {
    fun currentDate(): UiObject
    fun pageDescription(): UiObject
    fun favoriteButton(): UiObject
    fun posterImage(): UiObject
    fun logoImage(): UiObject
    fun hotelName(): UiObject
    fun viewHotelButton(): UiObject
    fun backToExploreButton(): UiObject

}