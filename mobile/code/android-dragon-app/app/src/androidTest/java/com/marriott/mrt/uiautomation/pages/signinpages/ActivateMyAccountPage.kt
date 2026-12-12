package com.marriott.mrt.uiautomation.pages.signinpages

import androidx.test.uiautomator.UiObject

interface ActivateMyAccountPage {
    fun closeButton(): UiObject
    fun pageTitle(): UiObject
    fun step1Of2Label(): UiObject
    fun memberNumberField(): UiObject
    fun memberNumberFieldToolTipButton(): UiObject
    fun firstNameField(): UiObject
    fun lastNameField(): UiObject
    fun countyRegionField(): UiObject
    fun zipCodeField(): UiObject
    fun continueButton(): UiObject
    fun needMoreHelpLabel(): UiObject
    fun visitHelpCenterButton(): UiObject
    fun dataPrivacyCenterButton(): UiObject
    fun toolTipTitle(): UiObject
    fun toolTipSubTitle(): UiObject
    fun toolTipCloseButton(): UiObject
    fun toastText(): UiObject
    fun cancelButton(): UiObject
    fun signInButton(): UiObject

}