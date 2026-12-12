package com.marriott.mrt.uiautomation.pages.accountpages

import androidx.test.uiautomator.UiObject
import androidx.test.uiautomator.UiScrollable

interface NightsActivityPage {
    fun backButton(): UiObject
    fun pageTitle(): UiObject
    fun memberLevel(): UiObject
    fun nightsStatusTitle(): UiObject
    fun nightsStatusInfo(): UiObject
    fun previewBenefitLink(): UiObject
    fun nightsTotalLabel(): UiObject
    fun yearDropDown(): UiObject
    fun nightsStayedLabel(): UiObject
    fun nightsStayedCount(): UiObject
    fun paidLabel(): UiObject
    fun paidCount(count : String): UiObject
    fun redeemedLabel(): UiObject
    fun redeemCount(count: String): UiObject
    fun bonusNightsLabel(): UiObject
    fun bonusNightCount(): UiObject
    fun promotionalLabel(): UiObject
    fun promotionalCount(count: String): UiObject
    fun marriottCreditCardLabel(): UiObject
    fun marriottCreditCardCount(count: String): UiObject
    fun marriottEventsLabel(): UiObject
    fun marriottEventsCount(count: String): UiObject
    fun yearTotalNightsLabel(): UiObject
    fun yearTotalNightsCount(): UiObject
    fun totalQualifiedSpendLabel(): UiObject
    fun totalQualifiedSpendCount(count: String): UiObject
    fun seeAllAccountActivityLink(): UiObject
    fun seeLifeTimeStatusProgressLink(): UiObject
    fun missingPastStayButton(): UiObject
    fun toolTipCloseButton(): UiObject
    fun toolTipTitle(): UiObject
    fun toolTipDescription(): UiObject
    fun toolTipBulletPoint(text : String): UiObject
    fun toolTipTextLink(): UiObject
    fun pageScroll(): UiScrollable

}