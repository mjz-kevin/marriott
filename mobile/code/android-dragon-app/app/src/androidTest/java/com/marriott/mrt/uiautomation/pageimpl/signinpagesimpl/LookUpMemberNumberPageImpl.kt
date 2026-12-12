package com.marriott.mrt.uiautomation.pageimpl.signinpagesimpl

import androidx.test.uiautomator.UiObject
import com.marriott.mrt.uiautomation.helper.findElementByResourceId
import com.marriott.mrt.uiautomation.helper.findElementByText
import com.marriott.mrt.uiautomation.pages.signinpages.LookUpMemberNumberPage

class LookUpMemberNumberPageImpl : LookUpMemberNumberPage {
    override fun backButton(): UiObject {
        return findElementByResourceId("collapsable_header_back_image_view")
    }

    override fun pageTitle(): UiObject {
        return findElementByText("查找会员编号")
    }

    override fun emailField(): UiObject {
        return findElementByResourceId("look_up_member_number_email_edit_text")
    }

    override fun firstNameField(): UiObject {
        return findElementByResourceId("look_up_member_number_first_name_edit_text")
    }

    override fun lastNameField(): UiObject {
        return findElementByResourceId("look_up_member_number_last_name_edit_text")
    }

    override fun countyRegionLabel(): UiObject {
        return findElementByText("国家/地区")
    }

    override fun countyRegionField(): UiObject {
        return findElementByResourceId("look_up_member_number_country_title_input_layout")
    }

    override fun instructionsForNumber(): UiObject {
        return findElementByText("与此账号关联的万豪旅享家会员编号将通过电子邮件发送给您。")
    }

    override fun submitButton(): UiObject {
        return findElementByResourceId("look_up_member_number_submit_button")
    }

    override fun needMoreHelpLabel(): UiObject {
        return findElementByText("需要更多帮助？")
    }

    override fun visitHelpCenterButton(): UiObject {
        return findElementByText("客户支持")
    }

    override fun dataPrivacyCenterButton(): UiObject {
        return findElementByText("隐私中心")
    }

    override fun errorMessage(text: String): UiObject {
        return findElementByText(text)
    }

    override fun submitSuccessMessage(text: String): UiObject {
        return findElementByText(text)
    }
}