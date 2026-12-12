package com.marriott.mrt.uiautomation.pageimpl.signinpagesimpl

import androidx.test.uiautomator.UiObject
import androidx.test.uiautomator.UiScrollable
import com.marriott.mrt.uiautomation.helper.findElementByResourceId
import com.marriott.mrt.uiautomation.helper.findElementByResourceIdAndInstance
import com.marriott.mrt.uiautomation.helper.findElementByText
import com.marriott.mrt.uiautomation.helper.findScrollableElementByResourceId
import com.marriott.mrt.uiautomation.pages.signinpages.JoinMarriottBonvoyPage

class JoinMarriottBonvoyPageImpl : JoinMarriottBonvoyPage {

    private val checkBox1Description =
            "我同意以下所有內容"

    private val checkBox2Description =
            "我确认我已满18周岁，我同意万豪集团的《使用条款》和《常客计划细则及条款》，且我同意万豪集团根据《中国大陆隐私声明》处理我的个人信息（包括但不限于以下个人信息处理活动）。"

    private val checkBox3Description =
            "我同意万豪集团跨境传输我的个人信息。"

    private val checkBox4Description =
            "我同意万豪集团跨境传输我的个人信息。"

    private val checkBox5Description =
            "我同意万豪集团向第三方提供我的个人信息。"

    private val checkBox6Description =
            "我同意接收万豪集团提供的账户更新、计划资讯和优惠信息。"

    private val checkBox7Description =
            "我同意万豪集团出于营销目的向受权许可方（详见《中国大陆隐私声明》）提供我的个人信息。"


    override fun closeButton(): UiObject {
        return findElementByResourceId("collapsable_header_back_image_view")
    }

    override fun pageTitle(): UiObject {
        return findElementByText("加入万豪旅享家")
    }

    override fun fieldRequirementInstruction(): UiObject {
        return findElementByText("所有字段必填，除非另有说明。")
    }

    override fun firstNameField(): UiObject {
        return findElementByResourceId("join_first_name_edit_text")
    }

    override fun lastNameField(): UiObject {
        return findElementByResourceId("join_last_name_edit_text")
    }

    override fun countyRegionLabel(): UiObject {
        return findElementByText("国家/地区")
    }

    override fun countyRegionDropDown(): UiObject {
        return findElementByResourceId("join_country_dropdown_layout")
    }

    override fun zipCodeField(): UiObject {
        return findElementByResourceId("join_zip_code_edit_text")
    }

    override fun mobilePhoneLabel(): UiObject {
        return findElementByText("手机（可选）")
    }

    override fun phoneCountryCodeField(): UiObject {
        return findElementByResourceId("join_country_code_selection_text_view")
    }

    override fun phoneNumberField(): UiObject {
        return findElementByResourceId("join_mobile_edit_text")
    }

    override fun emailField(): UiObject {
        return findElementByResourceId("join_email_edit_text")
    }

    override fun passwordField(): UiObject {
        return findElementByResourceId("join_password_edit_text")
    }

    override fun confirmPasswordField(): UiObject {
        return findElementByResourceId("join_confirm_password_edit_text")
    }

    override fun enableBiometricsLabel(): UiObject {
        return findElementByText("打开生物识别")
    }

    override fun enableBiometricsToggle(): UiObject {
        return findElementByResourceId("m_list_switch_view_body_switch_material")
    }

    override fun accountUpdateMembershipInfoLabel(): UiObject {
        return findElementByText("推荐选项")
    }

    override fun consentCheckBox1Description(): UiObject {
        return findElementByText(checkBox1Description)
    }

    override fun consentCheckBox1(): UiObject {
        return findElementByResourceIdAndInstance("join_privacy_consents_check_box_view", 0)
    }

    override fun consentCheckBox2Description(): UiObject {
        return findElementByText(checkBox2Description)
    }

    override fun consentCheckBox2(): UiObject {
        return findElementByResourceIdAndInstance("join_privacy_consents_check_box", 0)
    }

    override fun marriottPolicyLabel(): UiObject {
        return findElementByText("万豪政策")
    }

    override fun toContinueReadAndAgreeLabel(): UiObject {
        return findElementByText("同意以继续")
    }

    override fun consentCheckBox3Description(): UiObject {
        return findElementByText(checkBox1Description)
    }

    override fun consentCheckBox3(): UiObject {
        return findElementByResourceIdAndInstance("join_privacy_consents_check_box_view",1)
    }

    override fun consentCheckBox4Description(): UiObject {
        return findElementByText(checkBox1Description)
    }

    override fun consentCheckBox4(): UiObject {
        return findElementByResourceIdAndInstance("join_privacy_consents_check_box_view", 2)
    }

    override fun consentCheckBox5Description(): UiObject {
        return findElementByText(checkBox5Description)
    }

    override fun consentCheckBox5(): UiObject {
        return findElementByResourceIdAndInstance("join_privacy_consents_check_box_view", 3)
    }

    override fun consentCheckBox6Description(): UiObject {
        return findElementByText(checkBox6Description)
    }

    override fun consentCheckBox6(): UiObject {
        return findElementByResourceIdAndInstance("join_privacy_consents_check_box_view", 4)
    }

    override fun consentCheckBox7Description(): UiObject {
        return findElementByText(checkBox7Description)
    }

    override fun consentCheckBox7(): UiObject {
        return findElementByResourceIdAndInstance("join_privacy_consents_check_box", 1)
    }

    override fun joinButton(): UiObject {
        return findElementByResourceId("join_bonvoy_button")
    }

    override fun pageScroll(): UiScrollable {
        return findScrollableElementByResourceId("anchor_view")
    }

    override fun fieldError(text: String): UiObject {
        return findElementByText(text)
    }
}