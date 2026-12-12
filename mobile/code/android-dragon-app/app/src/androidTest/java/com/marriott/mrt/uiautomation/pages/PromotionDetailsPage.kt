package com.marriott.mrt.uiautomation.pages

import androidx.test.uiautomator.UiObject

interface PromotionDetailsPage {
    fun backButton(): UiObject
    fun shareButton(): UiObject
    fun pageTitle(): UiObject
    fun promotionDescription(): UiObject
    fun promotionImage(): UiObject
    fun registerButton(): UiObject
}