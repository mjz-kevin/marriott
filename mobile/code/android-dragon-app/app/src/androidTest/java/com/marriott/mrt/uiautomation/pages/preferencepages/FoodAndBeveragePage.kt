package com.marriott.mrt.uiautomation.pages.preferencepages

import androidx.test.uiautomator.UiObject

interface FoodAndBeveragePage {
    fun backButton(): UiObject
    fun pageTitle(): UiObject
    fun pageSubTitle(): UiObject
    fun foodButton(): UiObject
    fun dietaryPreferencesButton(): UiObject
    fun beveragesButton(): UiObject
    fun beerWineSpiritsButton(): UiObject

}