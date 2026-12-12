package com.marriott.mrt.uiautomation.pages.accountpages

import androidx.test.uiautomator.UiObject
import androidx.test.uiautomator.UiScrollable

interface AccountActivityAccountDetailsPage {

    fun backButton(): UiObject
    fun favoriteButton(): UiObject
    fun date(): UiObject
    fun hotelName(): UiObject
    fun nightsLabel(): UiObject
    fun numberOfNights(): UiObject
    fun pointsEarnedLabel(): UiObject
    fun numberOfPointsEarned(): UiObject
    fun numberOfBasicPoints(): UiObject
    fun numberOfEliteMemberRewardsPoints(): UiObject
    fun numberOfBonusPoints(): UiObject
    fun hotelBillLabel(instance: Int): UiObject
    fun hotelBillAmount(instance: Int): UiObject
    fun hotelBillConfirmationNumber(instance: Int): UiObject
    fun addressLabel(): UiObject
    fun hotelAddress(): UiObject
    fun hotelPhoneNumber(): UiObject
    fun mapButton(): UiObject
    fun stayAgainButton(): UiObject
    fun pageScroll(): UiScrollable

}