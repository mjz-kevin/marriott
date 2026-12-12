package com.marriott.mrt.uiautomation.pages.accountpages

import androidx.test.uiautomator.UiObject

interface PromotionAndOfferPage {
    fun backButton(): UiObject
    fun pageTitle(): UiObject
    fun categoryTitle(): UiObject
    fun promoCardTitle(): UiObject
    fun promoCardSubTitle(): UiObject
    fun promoCardRegisterButton(): UiObject
    fun promoCardDetailsButton(): UiObject

}
