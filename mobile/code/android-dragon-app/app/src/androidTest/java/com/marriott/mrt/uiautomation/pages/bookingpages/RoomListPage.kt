package com.marriott.mrt.uiautomation.pages.bookingpages

import androidx.test.uiautomator.UiObject

interface RoomListPage {
    fun backButton(): UiObject
    fun hotelLogo(): UiObject
    fun hotelName(): UiObject
    fun hotelDetailsButton(): UiObject
    fun selectedDateButton(): UiObject
    fun roomAndGuestButton(): UiObject
    fun usePointsButton(): UiObject
    fun specialRateButton(): UiObject
    fun accessibleRoomMessage(): UiObject
    fun roomTileImageGalley(instance: Int): UiObject
    fun roomTileCarouselIndicator(instance: Int): UiObject
    fun roomTileRoomName(instance: Int): UiObject
    fun roomTileRoomDetailsButton(instance: Int): UiObject
    fun roomTileRoomRate(instance: Int): UiObject
    fun roomTileCurrencyPerNightLabel(instance: Int): UiObject
    fun roomTileTaxesAndFeesLabel(instance: Int): UiObject
    fun roomTileViewRatesButton(instance: Int): UiObject
    fun tryAgainButton(): UiObject

}