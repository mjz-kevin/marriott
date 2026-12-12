package com.marriott.mrt.uiautomation.pages.accountpages

import androidx.test.uiautomator.UiObject

interface CancelOrDeleteAccountPage {
    fun backButton(): UiObject
    fun pageTitle(): UiObject
    fun cancelAccountTitle(text:String): UiObject
    fun cancelAccountDescription(text:String): UiObject
    fun deleteAccountTitle(text:String): UiObject
    fun deleteAccountDescription(text:String): UiObject
    fun additionalSupportLabel(): UiObject
    fun visitHelpCenterLink(): UiObject
    fun customerSupportLink(): UiObject

}