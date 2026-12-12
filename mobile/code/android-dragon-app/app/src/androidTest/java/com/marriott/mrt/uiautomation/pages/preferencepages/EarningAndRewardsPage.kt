package com.marriott.mrt.uiautomation.pages.preferencepages

import androidx.test.uiautomator.UiObject

interface EarningAndRewardsPage {
    fun backButton(): UiObject
    fun pageTitle(): UiObject
    fun pointsRadioButton(): UiObject
    fun milesRadioButton(): UiObject
    fun airlinesPartnerDropDown(): UiObject
    fun frequentFlyerDropDown(): UiObject
    fun saveButton(): UiObject

}

