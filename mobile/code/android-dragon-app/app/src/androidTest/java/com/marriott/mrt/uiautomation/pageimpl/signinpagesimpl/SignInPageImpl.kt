package com.marriott.mrt.uiautomation.pageimpl.signinpagesimpl

import androidx.test.uiautomator.UiObject
import com.marriott.mrt.uiautomation.helper.findElementByRId
import com.marriott.mrt.uiautomation.helper.findElementByRIdAndChildId
import com.marriott.mrt.uiautomation.helper.findElementByResourceId
import com.marriott.mrt.uiautomation.helper.findElementByText
import com.marriott.mrt.uiautomation.pages.signinpages.SignInPage

class SignInPageImpl : SignInPage {
    override fun closeButton(): UiObject {
        return findElementByRId("close")
    }

    override fun pageTitle(): UiObject {
        return findElementByRId("pageTitle")
    }

    override fun emailField(): UiObject {
        return findElementByRIdAndChildId("emailField", "innerTextField")
    }

    override fun emailFieldHintText(): UiObject {
        return findElementByRIdAndChildId("emailField", "hintText")
    }

    override fun passwordField(): UiObject {
        return findElementByRIdAndChildId("passwordField", "innerTextField")
    }

    override fun passwordFieldHintText(): UiObject {
        return findElementByRIdAndChildId("passwordField", "hintText")
    }

    override fun showHidePasswordButton(): UiObject {
        return findElementByRId("passwordIcon")
    }

    override fun signInButton(): UiObject {
        return findElementByRId("signInButton")
    }

    override fun enableBiometricsLabel(): UiObject {
        return findElementByText("打开生物识别")
    }

    override fun enableBiometricsToggle(): UiObject {
        return findElementByRIdAndChildId("biometricsSwitch", "toggleSwitch")
    }

    override fun quickLoginDropDown(): UiObject {
        return findElementByRIdAndChildId("quickLoginField", "innerTextField")
    }

    override fun quickLoginDropDownItems(text: String): UiObject {
        return findElementByText(text)
    }

    override fun needHelpSigningInButton(): UiObject {
        return findElementByText("需要帮助登录？")
    }

    override fun joinMarriottButton(): UiObject {
        return findElementByText("加入万豪旅享家")
    }

    override fun enjoyOurLowestRatesLabel(): UiObject {
        return findElementByText("享受我们的优惠房价，时时刻刻。")
    }

    override fun dataPrivacyCenterButton(): UiObject {
        return findElementByText("隐私中心")
    }

    override fun bottomSheetTitle(): UiObject {
        return findElementByResourceId("titleTextView")
    }

    override fun bottomSheetCloseButton(): UiObject {
        return findElementByResourceId("account")
    }

    override fun bottomSheetMemberNoField(): UiObject {
        return findElementByResourceId("sign_in_email_edit_text")
    }

    override fun bottomSheetPasswordField(): UiObject {
        return findElementByResourceId("sign_in_password_edit_text")
    }

    override fun bottomSheetDescriptionField(): UiObject {
        return findElementByResourceId("sign_in_add_description_edit_text")
    }

    override fun bottomSheetSubmitButton(): UiObject {
        return findElementByResourceId("quick_submit_button")
    }

    override fun errorMessage(errorText: String): UiObject {
        return findElementByText(errorText)
    }

    override fun error(): UiObject {
        return findElementByRId("errorMessage")
    }
}