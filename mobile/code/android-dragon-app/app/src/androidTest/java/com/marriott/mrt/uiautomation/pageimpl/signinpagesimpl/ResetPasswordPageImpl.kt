package com.marriott.mrt.uiautomation.pageimpl.signinpagesimpl

import androidx.test.uiautomator.UiObject
import com.marriott.mrt.uiautomation.helper.findElementByRId
import com.marriott.mrt.uiautomation.helper.findElementByText
import com.marriott.mrt.uiautomation.helper.findElementByClassNameAndInstance
import com.marriott.mrt.uiautomation.pages.signinpages.ResetPasswordPage

class ResetPasswordPageImpl : ResetPasswordPage {

    override fun backButton(): UiObject {
        return findElementByRId("backButton")
    }

    override fun pageTitle(): UiObject {
        return findElementByText("重设密码")
    }

    override fun emailOrMemberNumberField(): UiObject {
        return findElementByClassNameAndInstance("android.widget.EditText", 0)
    }

    override fun emailOrMemberNumberFieldIcon(): UiObject {
        return findElementByRId("memberFieldIcon")
    }

    override fun firstNameField(): UiObject {
        return findElementByRId("firstNameField")
    }

    override fun lastNameField(): UiObject {
        return findElementByRId("lastNameField")
    }

    override fun countyRegionField(): UiObject {
        return findElementByRId("countryField")
    }

    override fun resetPasswordInstructions(): UiObject {
        return findElementByRId("instructionText")
    }

    override fun submitButton(): UiObject {
        return findElementByRId("submitButton")
    }

    override fun needMoreHelpLabel(): UiObject {
        return findElementByRId("needMoreHelpLabel")
    }

    override fun visitHelpCenterButton(): UiObject {
        return findElementByRId("visitHelpCenterLink")
    }

    override fun description(): UiObject {
        return findElementByText("拥有多个账户？")
    }
}