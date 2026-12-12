package com.marriott.mrt.uiautomation.pages.bookingpages

import androidx.test.uiautomator.UiObject
import androidx.test.uiautomator.UiScrollable

interface GuestInformationPage {
    fun backButton(): UiObject
    fun pageTitle(): UiObject
    fun pageSubTitle(): UiObject
    fun marriottNumberLabel(): UiObject
    fun marriottAccountNumber(): UiObject
    fun emailLabel(): UiObject
    fun guestEmail(): UiObject
    fun guestEmailEditField(): UiObject
    fun firstNameLabel(): UiObject
    fun guestFirstName(): UiObject
    fun guestFirstNameEditTextField(): UiObject
    fun lastNameLabel(): UiObject
    fun guestLastNameEditTextField(): UiObject
    fun guestLastName(): UiObject
    fun alternateEmailField(): UiObject
    fun alternateEmailEditTextField(): UiObject
    fun phoneNumberLabel(): UiObject
    fun phoneNumberCountryCodeField(): UiObject
    fun phoneNumberField(): UiObject
    fun countryRegionLabel(): UiObject
    fun countryField(): UiObject
    fun streetAddressField(): UiObject
    fun streetAddressLine2Field(): UiObject
    fun cityField(): UiObject
    fun stateProvinceDropDown(): UiObject
    fun stateProvinceEditField(): UiObject
    fun zipCodeLabel(): UiObject
    fun zipCodeField(): UiObject
    fun addressTypeLabel(): UiObject
    fun addressTypeField(): UiObject
    fun pageNoteLabel(): UiObject
    fun pageNoteDescription(): UiObject
    fun saveButton(): UiObject
    fun pageScroll(): UiScrollable
    fun fieldError(text: String): UiObject

}