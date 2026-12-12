package com.marriott.mrt.uiautomation.pages.accountpages

import androidx.test.uiautomator.UiObject

interface ShareYourAchievementPage {

    fun closeButton(): UiObject
    fun pageTitle(): UiObject
    fun shareAchievementDescription(): UiObject
    fun statusLevel(): UiObject
    fun totalPointsLabel(): UiObject
    fun totalPoint(): UiObject
    fun nightsThisYearLabel(): UiObject
    fun totalNightsThisYear(): UiObject
    fun loyaltyYearsLabel(): UiObject
    fun numberOfLoyaltyYear(): UiObject
    fun lifetimeNightsLabel(): UiObject
    fun numberOfLifetimeNights(): UiObject
    fun shareButton(): UiObject

}