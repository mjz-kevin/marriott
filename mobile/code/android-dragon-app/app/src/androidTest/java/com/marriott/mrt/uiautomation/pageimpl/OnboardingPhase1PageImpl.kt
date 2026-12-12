package com.marriott.mrt.uiautomation.pageimpl

import androidx.test.uiautomator.UiObject
import com.marriott.mrt.uiautomation.helper.findElementByResourceId
import com.marriott.mrt.uiautomation.pages.OnboardingPhase1Page

class OnboardingPhase1PageImpl : OnboardingPhase1Page {
    override fun imageLogo(): UiObject {
        return findElementByResourceId("onboard_phase_one_marriott_logo_image_view")
    }

    override fun onBoardingTitle(): UiObject {
        return findElementByResourceId("onboarding_phase_title_text_view")
    }

    override fun onBoardingSubTitle(): UiObject {
        return findElementByResourceId("onboarding_phase_sub_title_text_view")
    }

    override fun joinNowBtn(): UiObject {
        return findElementByResourceId("onboarding_phase_one_sign_in_button")
    }

    override fun signInBtn(): UiObject {
        return findElementByResourceId("onboarding_phase_one_join_button")
    }

    override fun continueAsGuestButton(): UiObject {
        return findElementByResourceId("onboarding_phase_one_marriott_continue_button_text_view")
    }
}