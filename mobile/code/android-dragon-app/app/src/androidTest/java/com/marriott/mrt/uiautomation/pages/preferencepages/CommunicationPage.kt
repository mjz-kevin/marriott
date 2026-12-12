package com.marriott.mrt.uiautomation.pages.preferencepages

import androidx.test.uiautomator.UiObject
import androidx.test.uiautomator.UiScrollable

interface CommunicationPage {

    fun backButton(): UiObject
    fun pageTitle(): UiObject
    fun accountTripNotificationLabel(): UiObject
    fun accountTripNotificationDescription(): UiObject
    fun smsTextSwitch1(): UiObject
    fun pushNotificationSwitch1(): UiObject
    fun marriottGroupOffersMarketingLabel(): UiObject
    fun groupOfferMarketingNotificationDescription(): UiObject
    fun emailSwitch(): UiObject
    fun smsTextSwitch2(): UiObject
    fun postalMailSwitch(): UiObject
    fun pushNotificationSwitch2(): UiObject
    fun shareOpinionSwitch(): UiObject
    fun shareOpinionDescription(): UiObject
    fun personalizedStayExperienceSwitch(): UiObject
    fun personalizedStayExperienceSwitchDescription(): UiObject
    fun languagePreferenceLabel(): UiObject
    fun languageSelectionButton(): UiObject
    fun languagePreferenceDescription(): UiObject
    fun pageScroll(): UiScrollable

}