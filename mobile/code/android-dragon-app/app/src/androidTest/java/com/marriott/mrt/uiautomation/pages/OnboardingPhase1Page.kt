package com.marriott.mrt.uiautomation.pages

import androidx.test.uiautomator.UiObject

interface OnboardingPhase1Page {
    fun imageLogo(): UiObject
    fun onBoardingTitle(): UiObject
    fun onBoardingSubTitle(): UiObject
    fun joinNowBtn(): UiObject
    fun signInBtn(): UiObject
    fun continueAsGuestButton(): UiObject

}