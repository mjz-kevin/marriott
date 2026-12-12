package com.marriott.mrt.uiautomation.pages

import androidx.test.uiautomator.UiObject
import androidx.test.uiautomator.UiScrollable

interface OnboardingPage {
    fun onBoardingImage(): UiObject
    fun onBoardingTitle(): UiObject
    fun onBoardingSubTitle(): UiObject
    fun carouselIndicator(): UiObject
    fun joinNowBtn(): UiObject
    fun skipButton(): UiObject
    fun signInButton(): UiObject
    fun pageScroll(): UiScrollable
    fun swipeLeft()
    fun agreeConsentButton(): UiObject
    fun disagreeConsentButton(): UiObject
    fun clickAgreeConsentIfDisplayed()
    fun clickDisagreeConsentIfDisplayed()
    fun enterBrowseModeButton(): UiObject
    fun agreeMarriottPolicyButton(): UiObject
    fun browseModeSearchBar(): UiObject
    fun browseModeMemberBenefit(): UiObject
    fun browseModeMemberBenefitButton(): UiObject
    fun browseModeSignInButton(): UiObject
    fun browseModeJoinButton(): UiObject
    fun browseModeBrandInfo(): UiObject
    fun browseModeFirstBrand(): UiObject
    fun browseModePageScroll(): UiScrollable
    fun browseModeFloatingMessage(): UiObject
    fun browseModeFloatingMessageAgreeButton(): UiObject
    fun welcomeNudge(): UiObject
    fun privatePolicyAlertTitle(): UiObject
    fun privatePolicyAlertContent(): UiObject
    fun browseModeBrandLuxury(): UiObject
    fun browseModeBrandLuxuryScroll(): UiScrollable
    fun browseModeBrandPremium(): UiObject
    fun browseModeBrandPremiumScroll(): UiScrollable
    fun browseModeBrandSelectCollections(): UiObject
    fun browseModeBrandSelectCollectionsScroll(): UiScrollable
    fun browseModeBrandLongStays(): UiObject
    fun browseModeBrandLongStaysScroll(): UiScrollable
}