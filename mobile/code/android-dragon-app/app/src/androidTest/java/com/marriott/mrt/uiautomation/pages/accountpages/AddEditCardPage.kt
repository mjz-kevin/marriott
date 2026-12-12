package com.marriott.mrt.uiautomation.pages.accountpages

import androidx.test.uiautomator.UiObject
import androidx.test.uiautomator.UiScrollable

interface AddEditCardPage {

    fun backButton(): UiObject
    fun pageTitle(): UiObject
    fun scanCardIcon(): UiObject
    fun scanYourCardText(): UiObject
    fun creditCardNumberHintText(): UiObject
    fun creditCardNumberField(): UiObject
    fun cardTypeField(): UiObject
    fun creditCardTypeHintText(): UiObject
    fun expirationField(): UiObject
    fun creditCardExpirationHintText(): UiObject
    fun zipCodeField(): UiObject
    fun zipCodeHintText(): UiObject
    fun purposeField(): UiObject
    fun purposeFieldItem(text: String): UiObject
    fun purposeHintText(): UiObject
    fun nicknameField(): UiObject
    fun cardNickNameHintText(): UiObject
    fun primaryCardLabel(): UiObject
    fun primaryCardSwitch(): UiObject
    fun removeCardButton(): UiObject
    fun agreementNote(): UiObject
    fun doneButton(): UiObject
    fun pageScroll(): UiScrollable
    fun errorMessage(): UiObject

}