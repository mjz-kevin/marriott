package com.marriott.mrt.uiautomation.pages.accountpages

import androidx.test.uiautomator.UiObject

interface SecurityPage {

    fun backButton(): UiObject
    fun pageTitle(): UiObject
    fun enhanceSecurityLabel(): UiObject
    fun enhanceSecurityDescription(): UiObject
    fun enhanceSecuritySwitch(): UiObject
    fun biometricsLabel(): UiObject
    fun biometricsSwitch(): UiObject


}