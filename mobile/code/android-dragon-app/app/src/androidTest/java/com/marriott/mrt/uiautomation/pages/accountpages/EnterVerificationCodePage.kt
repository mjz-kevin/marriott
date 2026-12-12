package com.marriott.mrt.uiautomation.pages.accountpages

import androidx.test.uiautomator.UiObject

interface EnterVerificationCodePage {
    fun backButton(): UiObject
    fun pageTitle(): UiObject
    fun pageSubTitle(): UiObject
    fun verificationField(): UiObject
    fun requestNewOneLink(): UiObject
    fun verifyButton(): UiObject
    fun errorMessage(): UiObject
}