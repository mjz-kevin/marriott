package com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl

import androidx.test.uiautomator.UiObject
import com.marriott.mrt.uiautomation.helper.findElementByResourceId
import com.marriott.mrt.uiautomation.helper.findElementByText
import com.marriott.mrt.uiautomation.pages.accountpages.EnterVerificationCodePage

class EnterVerificationCodePageImpl : EnterVerificationCodePage {

    override fun backButton(): UiObject {
        return findElementByResourceId("collapsable_header_back_image_view")
    }

    override fun pageTitle(): UiObject {
        return findElementByText("请输入您的验证码")
    }

    override fun pageSubTitle(): UiObject {
        return findElementByText("我们刚刚发送了包含验证码的电子邮箱，请在下面输入验证码。")
    }

    override fun verificationField(): UiObject {
        return findElementByResourceId("verification_code_edit_text")
    }

    override fun requestNewOneLink(): UiObject {
        return findElementByResourceId("request_a_new_one_text_view")
    }

    override fun verifyButton(): UiObject {
        return findElementByResourceId("verify_button")
    }

    override fun errorMessage(): UiObject {
        return findElementByResourceId("message_inline_body_text_view")
    }
}