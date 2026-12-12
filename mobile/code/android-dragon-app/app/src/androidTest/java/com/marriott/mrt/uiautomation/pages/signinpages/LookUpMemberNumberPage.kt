package com.marriott.mrt.uiautomation.pages.signinpages

import androidx.test.uiautomator.UiObject

interface LookUpMemberNumberPage {
    fun backButton(): UiObject
    fun pageTitle(): UiObject
    fun emailField(): UiObject
    fun firstNameField(): UiObject
    fun lastNameField(): UiObject
    fun countyRegionLabel(): UiObject
    fun countyRegionField(): UiObject
    fun instructionsForNumber(): UiObject
    fun submitButton(): UiObject
    fun needMoreHelpLabel(): UiObject
    fun visitHelpCenterButton(): UiObject
    fun dataPrivacyCenterButton(): UiObject
    fun errorMessage(text: String): UiObject
    fun submitSuccessMessage(text: String): UiObject

}