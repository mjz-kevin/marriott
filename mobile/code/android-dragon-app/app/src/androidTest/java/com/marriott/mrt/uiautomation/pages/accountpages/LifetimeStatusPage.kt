package com.marriott.mrt.uiautomation.pages.accountpages

import androidx.test.uiautomator.UiObject
import androidx.test.uiautomator.UiScrollable

interface LifetimeStatusPage {
    fun backButton(): UiObject
    fun shareButton(): UiObject
    fun pageTitle(): UiObject
    fun nextTierStatus(): UiObject
    fun totalNumberOfNightsStayed1(): UiObject
    fun maxNumberOfNights1(): UiObject
    fun totalNumberOfNightsStayed2(): UiObject
    fun maxNumberOfNights2(): UiObject
    fun nightsStayedLabel1(): UiObject
    fun nightsStayedLabel2(): UiObject
    fun aboutLifeTimeAwardsLabel(): UiObject
    fun aboutLifetimeAwardsDescription(): UiObject
    fun achievingLifetimeStatusLabel(): UiObject
    fun lifetimeSilverEliteLabel(): UiObject
    fun lifetimeSilverEliteDescription(): UiObject
    fun lifetimeGoldEliteLabel(): UiObject
    fun lifetimeGoldEliteDescription(): UiObject
    fun lifetimePlatinumEliteLabel(): UiObject
    fun lifetimePlatinumEliteDescription(): UiObject
    fun yourLifetimeStatisticsLabel(): UiObject
    fun yearsAsSilverGoldPlatinumLabel(): UiObject
    fun yearsAsSilverGoldPlatinumNumberOfYears(): UiObject
    fun yearsAsGoldPlatinumLabel(): UiObject
    fun yearsAsGoldPlatinumNumberOfYears(): UiObject
    fun yearsAsPlatinumLabel(): UiObject
    fun yearsAsPlatinumNumberOfYears(): UiObject
    fun gotItButton(): UiObject
    fun pageScroll(): UiScrollable

}