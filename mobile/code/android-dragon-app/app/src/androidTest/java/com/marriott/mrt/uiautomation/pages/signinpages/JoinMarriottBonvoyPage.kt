package com.marriott.mrt.uiautomation.pages.signinpages

import androidx.test.uiautomator.UiObject
import androidx.test.uiautomator.UiScrollable

interface JoinMarriottBonvoyPage {
    fun closeButton(): UiObject
    fun pageTitle(): UiObject
    fun fieldRequirementInstruction(): UiObject
    fun firstNameField(): UiObject
    fun lastNameField(): UiObject
    fun countyRegionLabel(): UiObject
    fun countyRegionDropDown(): UiObject
    fun zipCodeField(): UiObject
    fun mobilePhoneLabel(): UiObject
    fun phoneCountryCodeField(): UiObject
    fun phoneNumberField(): UiObject
    fun emailField(): UiObject
    fun passwordField(): UiObject
    fun confirmPasswordField(): UiObject
    fun enableBiometricsLabel(): UiObject
    fun enableBiometricsToggle(): UiObject
    fun consentCheckBox1Description(): UiObject
    fun consentCheckBox1(): UiObject
    fun consentCheckBox2Description(): UiObject
    fun consentCheckBox2(): UiObject
    fun marriottPolicyLabel(): UiObject
    fun toContinueReadAndAgreeLabel(): UiObject
    fun consentCheckBox3Description(): UiObject
    fun consentCheckBox3(): UiObject
    fun consentCheckBox4Description(): UiObject
    fun consentCheckBox4(): UiObject
    fun consentCheckBox5Description(): UiObject
    fun consentCheckBox5(): UiObject
    fun consentCheckBox6Description(): UiObject
    fun consentCheckBox6(): UiObject
    fun consentCheckBox7Description(): UiObject
    fun consentCheckBox7(): UiObject
    fun accountUpdateMembershipInfoLabel(): UiObject
    fun joinButton(): UiObject
    fun pageScroll(): UiScrollable
    fun fieldError(text: String): UiObject


}