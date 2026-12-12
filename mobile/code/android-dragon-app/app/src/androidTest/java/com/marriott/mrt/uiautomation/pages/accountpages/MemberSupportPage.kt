package com.marriott.mrt.uiautomation.pages.accountpages

import androidx.test.uiautomator.UiObject

interface MemberSupportPage {

    fun backButton(): UiObject
    fun pageTitle(): UiObject
    fun visitHelpCenterButton(): UiObject
    fun giveUsFeedbackButton(): UiObject
    fun ambassadorServiceLabel(): UiObject
    fun personalAmbassadorLabel(): UiObject
    fun ambassadorServiceErrorMessage(): UiObject
    fun callTollFreeLink(): UiObject
    fun emailUsLink(): UiObject
    fun available247Label(): UiObject
    fun anytimeAmbassadorTeamLabel(): UiObject

}