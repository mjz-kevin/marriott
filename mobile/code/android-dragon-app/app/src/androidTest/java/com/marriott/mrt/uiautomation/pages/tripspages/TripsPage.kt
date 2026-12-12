package com.marriott.mrt.uiautomation.pages.tripspages

import androidx.test.uiautomator.UiObject

interface TripsPage {
    fun pageTitle(): UiObject
    fun currentButton(): UiObject
    fun pastButton(): UiObject
    fun canceledButton(): UiObject
    fun chatButton(): UiObject
    fun missingStayText(): UiObject
    fun missingStayIcon(): UiObject
    fun emptyStateImage(): UiObject
    fun tripDescriptionText(): UiObject
    fun bookTripButton(): UiObject
    fun currentReservationHotelName(instance: Int): UiObject
    fun currentReservationDate(instance: Int): UiObject
    fun currentReservationConfirmationNumber(instance: Int): UiObject
    fun currentReservationAlertButton(instance: Int): UiObject
    fun reservationHotelLogo(instance: Int): UiObject
    fun reservationHotelImage(instance: Int): UiObject
    fun cancelledHotelName(): UiObject
    fun cancelledDate(): UiObject
    fun cancelledConfirmationNumber(): UiObject
    fun cancellationNumber(): UiObject
    fun pastTripSaveButton(instance: Int): UiObject
    fun pastTripDate(instance: Int): UiObject
    fun pastTripPoints(instance: Int): UiObject
    fun pastTripPropertyName(instance: Int): UiObject
    fun pastTripFolioIcon(instance: Int): UiObject
    fun pastTripFolioButton(instance: Int): UiObject
    fun loggedOutTripTitle(): UiObject
    fun loggedOutTripSubtitle(): UiObject
    fun joinMarriottButton(): UiObject
    fun findExistingReservationButton(): UiObject
    fun bottomSheetCloseButton(): UiObject
    fun bottomSheetTitle(): UiObject
    fun bottomSheetSubtitle(): UiObject
    fun bottomSheetBulletText(instance: Int): UiObject
    fun bottomSheetFindReservationButton(): UiObject

}
