package com.marriott.mrt.uiautomation.pages.accountpages

import androidx.test.uiautomator.UiObject

interface ConfirmYourIdentityPage {
    fun backButton(): UiObject
    fun pageTitle(): UiObject
    fun otpSubtitle(): UiObject
    fun otpResendCodeButton(): UiObject
    fun otpContinueButton(): UiObject
    fun otpNeedMoreHelpLabel(): UiObject
    fun otpNeedMoreHelpLink(): UiObject
    fun otpEditTextField(): UiObject
    fun pageSubTitle(): UiObject
    fun cantAccessCodeButton(): UiObject
    fun emailRadioButton(): UiObject
    fun termsOfUseLink(): UiObject
    fun messageAndDataRatesLabel(): UiObject
    fun sendCodeButton(): UiObject
    fun cantAccessCodeSheetTitle(): UiObject
    fun cantAccessCodeSheetCloseButton(): UiObject
    fun cantAccessCodeSheetDescription(): UiObject
    fun cantAccessCodeSheetContactUsButton(): UiObject

}