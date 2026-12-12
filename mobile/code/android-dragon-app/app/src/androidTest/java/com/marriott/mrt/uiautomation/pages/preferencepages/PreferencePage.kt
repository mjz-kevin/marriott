package com.marriott.mrt.uiautomation.pages.preferencepages

import androidx.test.uiautomator.UiObject

interface PreferencePage {

    fun backButton(): UiObject
    fun pageTitle(): UiObject
    fun interestAndPassion(): UiObject
    fun foodAndBeverage(): UiObject
    fun roomAndStay(): UiObject
    fun earningAndRewards(): UiObject
    fun communication(): UiObject
    fun folioDelivery(): UiObject
    fun ambassadorPreferences(): UiObject

}