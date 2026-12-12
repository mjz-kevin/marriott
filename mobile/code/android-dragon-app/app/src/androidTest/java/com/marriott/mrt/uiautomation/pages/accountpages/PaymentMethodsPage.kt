package com.marriott.mrt.uiautomation.pages.accountpages

import androidx.test.uiautomator.UiObject

interface PaymentMethodsPage {

    fun backButton(): UiObject
    fun pageTitle(): UiObject
    fun cardTypeImage(instance : Int): UiObject
    fun cardNumber(instance : Int): UiObject
    fun cardTypeLabel(instance : Int): UiObject
    fun expirationDate(instance : Int): UiObject
    fun primaryCardLabel(): UiObject
    fun expiringSoonWarningText(instance : Int): UiObject
    fun addCreditCardButton(): UiObject

}