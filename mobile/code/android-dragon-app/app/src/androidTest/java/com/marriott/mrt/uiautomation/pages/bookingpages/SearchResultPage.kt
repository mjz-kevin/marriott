package com.marriott.mrt.uiautomation.pages.bookingpages

import androidx.test.uiautomator.UiObject

interface SearchResultPage {
    fun backButton(): UiObject
    fun searchedLocation(): UiObject
    fun checkInDate(): UiObject
    fun checkOutDate(): UiObject
    fun guestAndRoomInfo(): UiObject
    fun editButton(): UiObject
    fun filterDropDown(): UiObject
    fun sortDropDown(): UiObject
    fun includeTaxesAndFeesButton(): UiObject
    fun searchGrabBar(): UiObject
    fun resultCount(): UiObject
    fun hotelTileCarouselIndicator(): UiObject
    fun hotelTileFavoriteButton(instance: Int): UiObject
    fun tileRecentlyViewedLabel(): UiObject
    fun hotelTileHotelName(instance: Int): UiObject
    fun hotelTileLogo(instance: Int): UiObject
    fun hotelTileHotelRatingStarIcon(instance: Int): UiObject
    fun hotelTileHotelRating(instance: Int): UiObject
    fun hotelTileHotelRatingInfoButton(instance: Int): UiObject
    fun hotelRatingInfoText(): UiObject
    fun hotelTileLocationIcon(): UiObject
    fun hotelTileDistance(): UiObject
    fun hotelTileTierLabel(): UiObject
    fun hotelTileRate(instance: Int): UiObject
    fun hotelTileCurrencyPerNight(): UiObject
    fun hotelTileTaxesAndFeesLabel(): UiObject
    fun hotelTileLowestRegulaRateLabel(): UiObject
    fun hotelTileSelectRoomButton(instance: Int): UiObject
    fun bottomSheetTitle(): UiObject
    fun bottomSheetSubTitle(): UiObject
    fun bottomSheetClose(): UiObject
    fun bottomSheetJoinMarriottButton(): UiObject
    fun bottomSheetSignInButton(): UiObject
    fun selectPriceOrViewRoomsButton()

}