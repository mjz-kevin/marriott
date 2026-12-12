package com.marriott.mrt.uiautomation.pages

import androidx.test.uiautomator.UiObject

interface FindReservationPage {

    fun backButton(): UiObject
    fun pageTitle(): UiObject
    fun pageSubtitle(): UiObject
    fun firstNameField(): UiObject
    fun lastNameField(): UiObject
    fun confirmationNumber(): UiObject
    fun checkInDateLabel(): UiObject
    fun checkInDateDate(): UiObject

}
