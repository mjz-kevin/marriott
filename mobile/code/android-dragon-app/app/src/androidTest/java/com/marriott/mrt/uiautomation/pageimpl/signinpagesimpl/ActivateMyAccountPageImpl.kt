package com.marriott.mrt.uiautomation.pageimpl.signinpagesimpl

import androidx.test.uiautomator.UiObject
import com.marriott.mrt.uiautomation.helper.findElementByRId
import com.marriott.mrt.uiautomation.helper.findElementByRIdAndInstance
import com.marriott.mrt.uiautomation.helper.findElementByResourceId
import com.marriott.mrt.uiautomation.pages.signinpages.ActivateMyAccountPage

class ActivateMyAccountPageImpl : ActivateMyAccountPage {

    override fun closeButton(): UiObject {
        return findElementByRId("close")
    }

    override fun pageTitle(): UiObject {
        return findElementByRId("ActivateAccountPageTitle")
    }

    override fun step1Of2Label(): UiObject {
        return findElementByRId("steps")
    }

    override fun memberNumberField(): UiObject {
        return findElementByRIdAndInstance("innerTextField",0)
    }

    override fun memberNumberFieldToolTipButton(): UiObject {
        return findElementByRId("memberNumberFieldIcon")
    }

    override fun firstNameField(): UiObject {
        return findElementByRIdAndInstance("innerTextField",2)
    }

    override fun lastNameField(): UiObject {
        return findElementByRIdAndInstance("innerTextField",1)
    }

    override fun countyRegionField(): UiObject {
        return findElementByRId("countryField")
    }

    override fun zipCodeField(): UiObject {
        return findElementByRId("zipCodeField")
    }

    override fun continueButton(): UiObject {
        return findElementByRId("continueButton")
    }

    override fun needMoreHelpLabel(): UiObject {
        return findElementByRId("needMoreHelpLabel")
    }

    override fun visitHelpCenterButton(): UiObject {
        return findElementByRId("visitHelpCenterLink")
    }

    override fun dataPrivacyCenterButton(): UiObject {
        return findElementByRId("dataPrivacyLink")
    }

    override fun toolTipTitle(): UiObject {
        return findElementByRId("bottomSheetTitle")
    }

    override fun toolTipSubTitle(): UiObject {
        return findElementByRId("toolTipSubtitle")
    }

    override fun toolTipCloseButton(): UiObject {
        return findElementByRId("close")
    }

    override fun toastText(): UiObject {
        return findElementByResourceId("message_text_view")
    }

    override fun cancelButton(): UiObject {
        return findElementByResourceId("first_button")
    }

    override fun signInButton(): UiObject {
        return findElementByResourceId("second_button")
    }
}