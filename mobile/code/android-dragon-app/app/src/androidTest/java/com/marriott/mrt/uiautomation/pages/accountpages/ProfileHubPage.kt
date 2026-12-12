package com.marriott.mrt.uiautomation.pages.accountpages

import androidx.test.uiautomator.UiObject
import androidx.test.uiautomator.UiScrollable

interface ProfileHubPage {
    fun closeButton(): UiObject
    fun statusIcon(): UiObject
    fun memberName(): UiObject
    fun memberJoinDate(): UiObject
    fun accountNumber(): UiObject
    fun accountNumberCopyButton(): UiObject
    fun lifetimeProgressLabel(): UiObject
    fun myProfileLabel(): UiObject
    fun personalInfo(): UiObject
    fun memberCard(): UiObject
    fun preference(): UiObject
    fun settingsLabel(): UiObject
    fun paymentMethods(): UiObject
    fun security(): UiObject
    fun memberSupport(): UiObject
    fun privacyAccountManagement(): UiObject
    fun signOut(): UiObject
    fun lifetimeProgressIcon(): UiObject
    fun lifetimeNights(): UiObject
    fun profileHubScroll(): UiScrollable
    fun signOutWindowSignOutButton(): UiObject
    fun signOutWindowCancelButton(): UiObject
    fun signOutWindowTitleText(): UiObject
    fun licenceDisclosure(): UiObject
    fun disclaimerIcon(): UiObject
    fun bottomSheetCloseButton(): UiObject
    fun bottomSheetTitle(): UiObject
    fun bottomSheetDescription(): UiObject
    fun bottomSheetFAQLink(): UiObject
    fun bottomSheetViewICPLink(): UiObject


}