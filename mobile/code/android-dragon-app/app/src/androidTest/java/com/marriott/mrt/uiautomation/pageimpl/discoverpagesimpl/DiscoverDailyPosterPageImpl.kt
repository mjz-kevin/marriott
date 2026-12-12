package com.marriott.mrt.uiautomation.pageimpl.discoverpagesimpl

import androidx.test.uiautomator.UiObject
import com.marriott.mrt.uiautomation.helper.findElementByRId
import com.marriott.mrt.uiautomation.pages.discoverpages.DiscoverDailyPosterPage

class DiscoverDailyPosterPageImpl : DiscoverDailyPosterPage {
    override fun currentDate(): UiObject {
        return findElementByRId("currentDate")
    }

    override fun pageDescription(): UiObject {
        return findElementByRId("posterPageDescription")
    }

    override fun favoriteButton(): UiObject {
        return findElementByRId("favoriteButton")
    }

    override fun posterImage(): UiObject {
        return findElementByRId("posterImage")
    }

    override fun logoImage(): UiObject {
        return findElementByRId("logoImage")
    }

    override fun hotelName(): UiObject {
        return findElementByRId("hotelName")
    }

    override fun viewHotelButton(): UiObject {
        return findElementByRId("viewHotelButton")
    }

    override fun backToExploreButton(): UiObject {
        return findElementByRId("backToExploreButton")
    }
}