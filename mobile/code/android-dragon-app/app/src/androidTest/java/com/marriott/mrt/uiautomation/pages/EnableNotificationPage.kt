package com.marriott.mrt.uiautomation.pages

import androidx.test.uiautomator.UiObject

interface EnableNotificationPage {
    fun skipButton(): UiObject
    fun notificationImage(): UiObject
    fun pageTitle(): UiObject
    fun pageSubtitle(): UiObject
    fun personalizeOfferCheckBox(): UiObject
    fun personalizeOfferCheckLabel(): UiObject
    fun turOnNotificationButton(): UiObject
}