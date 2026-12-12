package com.marriott.mrt.uiautomation.pages.accountpages

import androidx.test.uiautomator.UiObject

interface SignedOutPage {
    fun animationWindow(): UiObject
    fun titleText(): UiObject
    fun subTitleText(): UiObject
    fun signInButton(): UiObject
    fun joinMarriottButton(): UiObject

}