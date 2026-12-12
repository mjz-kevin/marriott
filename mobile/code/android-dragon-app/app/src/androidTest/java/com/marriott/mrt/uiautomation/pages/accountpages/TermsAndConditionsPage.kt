package com.marriott.mrt.uiautomation.pages.accountpages

import androidx.test.uiautomator.UiObject
import androidx.test.uiautomator.UiScrollable

interface TermsAndConditionsPage {

    fun closeButton(): UiObject
    fun pageTitle(): UiObject
    fun marriottTermsAndConditionsButton(): UiObject
    fun otherTermsAndConditionsButton(): UiObject
    fun gotItButton(): UiObject
    fun paragraph1(): UiObject
    fun pageScroll(): UiScrollable

}