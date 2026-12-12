package com.marriott.mrt.uiautomation.pageimpl.bookingpagesimpl

import androidx.test.uiautomator.UiObject
import androidx.test.uiautomator.UiScrollable
import com.marriott.mrt.uiautomation.helper.findElementByResourceId
import com.marriott.mrt.uiautomation.helper.findElementByText
import com.marriott.mrt.uiautomation.helper.findScrollableElementByResourceId
import com.marriott.mrt.uiautomation.pages.bookingpages.GuestInformationPage

class GuestInformationPageImpl : GuestInformationPage {

    override fun backButton(): UiObject {
        return findElementByResourceId("collapsable_header_back_image_view")
    }

    override fun pageTitle(): UiObject {
        return findElementByText("宾客信息")
    }

    override fun pageSubTitle(): UiObject {
        return findElementByText("标注  的字段无法保存至您的个人资料中。")
    }

    override fun marriottNumberLabel(): UiObject {
        return findElementByText("万豪旅享家会员编号")
    }

    override fun marriottAccountNumber(): UiObject {
        return findElementByResourceId("guest_info_page_reservation_number_text_view")
    }

    override fun emailLabel(): UiObject {
        return findElementByText("电子邮箱")
    }

    override fun guestEmail(): UiObject {
        return findElementByResourceId("guest_info_page_email_text_view")
    }

    override fun guestEmailEditField(): UiObject {
        return findElementByResourceId("guest_info_page_email_edit_text")
    }

    override fun firstNameLabel(): UiObject {
        return findElementByText("名字")
    }

    override fun guestFirstName(): UiObject {
        return findElementByResourceId("guest_info_page_first_name_text_view")
    }

    override fun guestFirstNameEditTextField(): UiObject {
        return findElementByResourceId("guest_info_page_first_name_edit_text")
    }

    override fun lastNameLabel(): UiObject {
        return findElementByText("姓氏")
    }

    override fun guestLastName(): UiObject {
        return findElementByResourceId("guest_info_page_last_name_text_view")
    }

    override fun guestLastNameEditTextField(): UiObject {
        return findElementByResourceId("guest_info_page_last_name_edit_text")
    }

    override fun alternateEmailField(): UiObject {
        return findElementByResourceId("guest_info_page_alternate_email_text_input_layout")
    }

    override fun alternateEmailEditTextField(): UiObject {
        return findElementByResourceId("guest_info_page_alternate_email_edit_text")
    }

    override fun phoneNumberLabel(): UiObject {
        return findElementByText("电话号码")
    }

    override fun phoneNumberCountryCodeField(): UiObject {
        return findElementByResourceId("guest_info_page_country_code_drop_down")
    }

    override fun phoneNumberField(): UiObject {
        return findElementByResourceId("guest_info_page_mobile_edit_text")
    }


    override fun countryRegionLabel(): UiObject {
        return findElementByText("国家/地区")
    }

    override fun countryField(): UiObject {
        return findElementByResourceId("guest_info_page_country_drop_down")
    }

    override fun streetAddressField(): UiObject {
        return findElementByResourceId("guest_info_page_street_address_edit_text")
    }

    override fun streetAddressLine2Field(): UiObject {
        return findElementByResourceId("guest_info_page_street_address2_edit_text")
    }

    override fun cityField(): UiObject {
        return findElementByResourceId("guest_info_page_city_edit_text")
    }

    override fun stateProvinceDropDown(): UiObject {
        return findElementByResourceId("guest_info_page_state_drop_down_edit_text")
    }

    override fun stateProvinceEditField(): UiObject {
        return findElementByResourceId("guest_info_page_state_edit_text")
    }

    override fun zipCodeLabel(): UiObject {
        return findElementByText("邮编")
    }

    override fun zipCodeField(): UiObject {
        return findElementByResourceId("guest_info_zip_code_edit_text")
    }

    override fun addressTypeLabel(): UiObject {
        return findElementByText("地址类型")
    }

    override fun addressTypeField(): UiObject {
        return findElementByResourceId("guest_info_page_address_type_edit_text")
    }

    override fun pageNoteLabel(): UiObject {
        return findElementByText("请注意")
    }

    override fun pageNoteDescription(): UiObject {
        return findElementByText("如果宾客的姓名与万豪旅享家会员的姓名不一致，则住宿无法赚取相应的万豪旅享家积分或里程。")
    }

    override fun saveButton(): UiObject {
        return findElementByResourceId("guest_info_page_done_button")
    }

    override fun pageScroll(): UiScrollable {
        return findScrollableElementByResourceId("anchor_view")
    }

    override fun fieldError(text: String): UiObject {
        return findElementByText(text)
    }
}