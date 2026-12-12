package com.marriott.mrt.uiautomation.pages.accountpages

import androidx.test.uiautomator.UiObject
import androidx.test.uiautomator.UiScrollable

interface AccountActivityPage {
    fun backButton(): UiObject
    fun shareButton(): UiObject
    fun pageTitle(): UiObject
    fun totalPointsLabel(): UiObject
    fun nightsThisYearLabel(): UiObject
    fun totalPoints(): UiObject
    fun totalNights(): UiObject
    fun monthDropDownButton(): UiObject
    fun typeDropDownButton(): UiObject
    fun noActivityText(): UiObject
    fun missingStayFormLink(): UiObject
    fun monthListItem(item: String): UiObject
    fun typeListItem(item: String): UiObject
    fun hotelBillMessage(): UiObject
    fun qualifyingActivitiesLabel(): UiObject
    fun qualifyingActivitiesStarIcon(): UiObject
    fun activityTileDate(instance: Int): UiObject
    fun activityTileActivityType(instance: Int): UiObject
    fun activityTileTitle(instance: Int): UiObject
    fun activityTileSubTitle(instance: Int): UiObject
    fun activityTileCta(instance: Int): UiObject
    fun pageScroll(): UiScrollable


}