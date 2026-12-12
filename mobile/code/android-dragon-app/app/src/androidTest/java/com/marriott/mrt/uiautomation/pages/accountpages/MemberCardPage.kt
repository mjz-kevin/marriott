package com.marriott.mrt.uiautomation.pages.accountpages

import androidx.test.uiautomator.UiObject

interface MemberCardPage {

    fun closeButton(): UiObject
    fun switchLanguageInfoText(): UiObject
    fun marriottTextImage(): UiObject
    fun memberName(): UiObject
    fun eliteLevel(): UiObject
    fun accountNumber(): UiObject
    fun hidePointsButton(): UiObject
    fun totalPoints(): UiObject
    fun qrCode(): UiObject
    fun qrCodeInfo(): UiObject
    fun programBenefitButton(): UiObject

}