package com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl

import androidx.test.uiautomator.UiObject
import com.marriott.mrt.uiautomation.helper.findElementByRId
import com.marriott.mrt.uiautomation.helper.findElementByResourceId
import com.marriott.mrt.uiautomation.helper.findElementByText
import com.marriott.mrt.uiautomation.pages.accountpages.ConfirmYourIdentityPage

class ConfirmYourIdentityPageImpl : ConfirmYourIdentityPage {

    override fun backButton(): UiObject {
        return findElementByResourceId("collapsable_header_back_image_view")
    }

    override fun pageTitle(): UiObject {
        return findElementByText("请确认您的身份信息")
    }

    override fun otpSubtitle(): UiObject {
        return findElementByText("验证码已通过短信发送。请在下方输入。")
    }

    override fun otpResendCodeButton(): UiObject {
        return findElementByResourceId("cn_otp_common_resend_code_button")
    }

    override fun otpContinueButton(): UiObject {
        return findElementByResourceId("cn_otp_common_continue_button")
    }

    override fun otpNeedMoreHelpLabel(): UiObject {
        return findElementByResourceId("需要更多帮助？")
    }

    override fun otpNeedMoreHelpLink(): UiObject {
        return findElementByResourceId("cn_otp_common_need_more_help_list_link_view")
    }

    override fun otpEditTextField(): UiObject {
        return findElementByResourceId("cn_otp_edit_text")
    }

    override fun pageSubTitle(): UiObject {
        return findElementByResourceId("temp_verification_info_text_view")
    }

    override fun cantAccessCodeButton(): UiObject {
        return findElementByResourceId("otp_cant_access_code_info_text_view")
    }

    override fun emailRadioButton(): UiObject {
        return findElementByResourceId("mfa_phone_email_radio_list_item")
    }

    override fun termsOfUseLink(): UiObject {
        return findElementByResourceId("terms_and_conditions_text_view")
    }

    override fun messageAndDataRatesLabel(): UiObject {
        return findElementByText("可能产生信息和数据费用。")
    }

    override fun sendCodeButton(): UiObject {
        return findElementByResourceId("mfa_submit_button")
    }

    override fun cantAccessCodeSheetTitle(): UiObject {
        return findElementByRId("bottomSheetTitle")
    }

    override fun cantAccessCodeSheetCloseButton(): UiObject {
        return findElementByRId("close")
    }

    override fun cantAccessCodeSheetDescription(): UiObject {
        return findElementByRId("description")
    }

    override fun cantAccessCodeSheetContactUsButton(): UiObject {
        return findElementByRId("textButton1")
    }
}