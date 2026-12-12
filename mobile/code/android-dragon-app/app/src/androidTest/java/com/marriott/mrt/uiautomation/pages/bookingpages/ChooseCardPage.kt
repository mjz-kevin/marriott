package com.marriott.mrt.uiautomation.pages.bookingpages

import androidx.test.uiautomator.UiObject

interface ChooseCardPage {

    fun backButton(): UiObject
    fun pageTitle(): UiObject
    fun creditCardNumber(instance: Int): UiObject
    fun creditCardImage(instance: Int): UiObject
    fun creditCardEditButton(instance: Int): UiObject
    fun creditCardRadioButton(instance: Int): UiObject
    fun addAnotherCardButton(): UiObject

}