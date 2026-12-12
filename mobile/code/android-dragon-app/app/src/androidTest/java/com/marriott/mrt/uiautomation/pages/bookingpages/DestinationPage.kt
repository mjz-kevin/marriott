package com.marriott.mrt.uiautomation.pages.bookingpages

import androidx.test.uiautomator.UiObject

interface DestinationPage {
    fun closeButton(): UiObject
    fun pageTitle(): UiObject
    fun mapIcon(): UiObject
    fun mapLabel(): UiObject
    fun searchFieldHintText(): UiObject
    fun searchField(): UiObject
    fun searchFieldSearchIcon(): UiObject
    fun searchFieldClearIcon(): UiObject
    fun infoIcon(): UiObject
    fun locationNotAllowedLabel(): UiObject
    fun allowLocationButton(): UiObject
    fun recentSearchLabel(): UiObject
    fun recentSearchDeleteIcon(): UiObject
    fun recentSearchLocationName(): UiObject
    fun recentSearchStartDate(): UiObject
    fun recentSearchEndDate(): UiObject
    fun recentSearchRoomIcon(): UiObject
    fun recentSearchNumberOfRooms(): UiObject
    fun recentSearchGuestsIcon(): UiObject
    fun recentSearchNumberOfGuests(): UiObject
    fun locationSuggestion(instance: Int): UiObject
    fun locationSuggestionIcon(instance: Int): UiObject
    fun locationPermissionWindowCloseButton(): UiObject
    fun locationPermissionWindowLocationImage(): UiObject
    fun locationPermissionWindowTitle(): UiObject
    fun locationPermissionWindowSubtitle(): UiObject
    fun locationPermissionWindowCTA(): UiObject

}