package com.marriott.mrt.uiautomation.pages.accountpages

import androidx.test.uiautomator.UiObject

interface PrivacyAccountManagementPage {
    fun backButton(): UiObject
    fun pageTitle(): UiObject
    fun yourPrivacyChoiceButton(): UiObject
    fun dataPrivacyCenterButton(): UiObject
    fun termsAndConditionsButton(): UiObject
    fun thirdPartyLicensingButton(): UiObject
    fun californiaNoticeOfFinancialButton(): UiObject
    fun cancelOrDeleteAccountButton(): UiObject

}