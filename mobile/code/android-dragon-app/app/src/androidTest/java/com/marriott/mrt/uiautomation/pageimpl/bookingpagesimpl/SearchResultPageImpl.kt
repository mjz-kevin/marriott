package com.marriott.mrt.uiautomation.pageimpl.bookingpagesimpl

import androidx.test.uiautomator.UiObject
import com.marriott.mrt.uiautomation.helper.findElementByRId
import com.marriott.mrt.uiautomation.helper.findElementByRIdAndInstance
import com.marriott.mrt.uiautomation.helper.findElementByRIdAndText
import com.marriott.mrt.uiautomation.helper.findElementByText
import com.marriott.mrt.uiautomation.pages.bookingpages.SearchResultPage

class SearchResultPageImpl : SearchResultPage {

    override fun backButton(): UiObject {
        return findElementByRId("backButton")
    }

    override fun searchedLocation(): UiObject {
        return findElementByRId("searchedLocation")
    }

    override fun checkInDate(): UiObject {
        return findElementByRId("startDate")
    }

    override fun checkOutDate(): UiObject {
        return findElementByRId("endDate")
    }

    override fun guestAndRoomInfo(): UiObject {
        return findElementByRId("guestRoomInfo")
    }

    override fun editButton(): UiObject {
        return findElementByRId("editButton")
    }

    override fun filterDropDown(): UiObject {
        return findElementByRIdAndText("chipFilterText", "排序")
    }

    override fun sortDropDown(): UiObject {
        return findElementByRIdAndText("chipFilterText", "筛选条件")
    }

    override fun includeTaxesAndFeesButton(): UiObject {
        return findElementByText("包含税费和费用")
    }

    override fun searchGrabBar(): UiObject {
        return findElementByRId("grabBar")
    }

    override fun resultCount(): UiObject {
        return findElementByRId("resultCount")
    }

    override fun hotelTileCarouselIndicator(): UiObject {
        return findElementByRId("carouselIndicator")
    }

    override fun hotelTileFavoriteButton(instance: Int): UiObject {
        return findElementByRIdAndInstance("favoriteButton", instance)
    }

    override fun hotelTileHotelName(instance: Int): UiObject {
        return findElementByRIdAndInstance("tileHotelName", instance)
    }

    override fun tileRecentlyViewedLabel(): UiObject {
        return findElementByRId("viewedLabel")
    }

    override fun hotelTileLogo(instance: Int): UiObject {
        return findElementByRIdAndInstance("hotelLogo", instance)
    }

    override fun hotelTileHotelRatingStarIcon(instance: Int): UiObject {
        return findElementByRIdAndInstance("ratingStarIcon", instance)
    }

    override fun hotelTileHotelRating(instance: Int): UiObject {
        return findElementByRIdAndInstance("hotelRating", instance)
    }

    override fun hotelTileHotelRatingInfoButton(instance: Int): UiObject {
        return findElementByRIdAndInstance("ratingInfoButton", instance)
    }

    override fun hotelRatingInfoText(): UiObject {
        return findElementByRId("ratingMessage")
    }

    override fun hotelTileLocationIcon(): UiObject {
        return findElementByRId("locationIcon")
    }

    override fun hotelTileDistance(): UiObject {
        return findElementByRId("locationDistance")
    }

    override fun hotelTileTierLabel(): UiObject {
        return findElementByRId("tileHotelTier")
    }

    override fun hotelTileRate(instance: Int): UiObject {
        return findElementByRIdAndInstance("tileRoomRate", instance)
    }

    override fun hotelTileCurrencyPerNight(): UiObject {
        return findElementByRId("tileCurrencyLabel")
    }

    override fun hotelTileTaxesAndFeesLabel(): UiObject {
        return findElementByRId("taxesFeesIncludedLabel")
    }

    override fun hotelTileLowestRegulaRateLabel(): UiObject {
        return findElementByRId("tileAvailableOfferLabel")
    }

    override fun hotelTileSelectRoomButton(instance: Int): UiObject {
        return findElementByRIdAndInstance("tileRoomRate", instance)
    }

    override fun bottomSheetTitle(): UiObject {
        return findElementByRId("bottomSheetTitle")
    }

    override fun bottomSheetSubTitle(): UiObject {
        return findElementByRId("bottomSheetSubTitle")
    }

    override fun bottomSheetClose(): UiObject {
        return findElementByRId("close")
    }

    override fun bottomSheetJoinMarriottButton(): UiObject {
        return findElementByRId("joinMarriottButton")
    }

    override fun bottomSheetSignInButton(): UiObject {
        return findElementByRId("signInButton")
    }

    private fun viewRoomsButton(): UiObject {
        return findElementByRId("viewHotelButton")
    }

    override fun selectPriceOrViewRoomsButton() {
        val timeout = 15_000L // 15 seconds total
        val pollInterval = 500L // check every 0.5s
        val startTime = System.currentTimeMillis()

        while (System.currentTimeMillis() - startTime < timeout) {
            when {
                hotelTileSelectRoomButton(0).exists() -> {
                    hotelTileSelectRoomButton(0).click()
                    return
                }
                viewRoomsButton().exists() -> {
                    viewRoomsButton().click()
                    return
                }
            }
            Thread.sleep(pollInterval)
        }

        throw AssertionError("Neither 'Select Room' nor 'View Rooms' button appeared within 15 seconds.")
    }
}