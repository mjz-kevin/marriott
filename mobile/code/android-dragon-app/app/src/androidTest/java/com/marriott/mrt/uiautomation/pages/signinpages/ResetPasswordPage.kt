package com.marriott.mrt.uiautomation.pages.signinpages

import androidx.test.uiautomator.UiObject

interface ResetPasswordPage {
    fun backButton(): UiObject
    fun pageTitle(): UiObject
    fun emailOrMemberNumberField(): UiObject
    fun emailOrMemberNumberFieldIcon(): UiObject
    fun firstNameField(): UiObject
    fun lastNameField(): UiObject
    fun countyRegionField(): UiObject
    fun resetPasswordInstructions(): UiObject
    fun submitButton(): UiObject
    fun needMoreHelpLabel(): UiObject
    fun visitHelpCenterButton(): UiObject
    fun description(): UiObject

}