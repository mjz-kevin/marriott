package com.marriott.mrt.uiautomation.pages.signinpages

import androidx.test.uiautomator.UiObject

interface NeedHelpSigningPage {
    fun backButton(): UiObject
    fun pageTitle(): UiObject
    fun forgotPasswordLabel(): UiObject
    fun forgotPasswordDescription(): UiObject
    fun needToActivateYourAccountLabel(): UiObject
    fun needToActivateYourAccountDescription(): UiObject
    fun forgotMemberNumberLabel(): UiObject
    fun forgotMemberNumberDescription(): UiObject
    fun forgotEmailLabel(): UiObject
    fun forgotEmailPhoneNumber(): UiObject
    fun needMoreHelpLabel(): UiObject
    fun customerSupport(): UiObject
}