package com.marriott.mrt.uiautomation.pages.signinpages

import androidx.test.uiautomator.UiObject

interface SignInPage {
    fun closeButton(): UiObject
    fun pageTitle(): UiObject
    fun emailField(): UiObject
    fun emailFieldHintText(): UiObject
    fun passwordField(): UiObject
    fun passwordFieldHintText(): UiObject
    fun showHidePasswordButton(): UiObject
    fun signInButton(): UiObject
    fun enableBiometricsLabel(): UiObject
    fun enableBiometricsToggle(): UiObject
    fun quickLoginDropDown(): UiObject
    fun quickLoginDropDownItems(text: String): UiObject
    fun needHelpSigningInButton(): UiObject
    fun joinMarriottButton(): UiObject
    fun enjoyOurLowestRatesLabel(): UiObject
    fun dataPrivacyCenterButton(): UiObject
    fun bottomSheetTitle(): UiObject
    fun bottomSheetCloseButton(): UiObject
    fun bottomSheetMemberNoField(): UiObject
    fun bottomSheetPasswordField(): UiObject
    fun bottomSheetDescriptionField(): UiObject
    fun bottomSheetSubmitButton(): UiObject
    fun errorMessage(errorText : String): UiObject
    fun error(): UiObject


}