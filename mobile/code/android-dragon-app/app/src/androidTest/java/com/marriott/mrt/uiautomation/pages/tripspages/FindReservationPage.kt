package com.marriott.mrt.uiautomation.pages.tripspages

import androidx.test.uiautomator.UiObject

interface FindReservationPage {
    fun backButton(): UiObject
    fun pageTitle(): UiObject
    fun pageDescription(): UiObject
    fun firstNameField(): UiObject
    fun lastNameField(): UiObject
    fun confirmationNumberField(): UiObject
    fun confirmationNumberFieldInfoIcon(): UiObject
    fun checkInDateField(): UiObject
    fun continueButton(): UiObject
    fun bottomSheetTitle(): UiObject
    fun bottomSheetSubTitle(): UiObject
    fun bottomSheetInfo(): UiObject
    fun bottomSheetDoneButton(): UiObject
    fun bottomSheetCloseButton(): UiObject
}