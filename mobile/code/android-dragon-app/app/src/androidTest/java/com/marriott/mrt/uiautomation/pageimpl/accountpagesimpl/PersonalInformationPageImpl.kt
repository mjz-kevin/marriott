package com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl

import androidx.test.uiautomator.UiObject
import androidx.test.uiautomator.UiScrollable
import com.marriott.mrt.uiautomation.helper.findElementByRId
import com.marriott.mrt.uiautomation.helper.findElementByRIdAndChildId
import com.marriott.mrt.uiautomation.helper.findElementByRIdAndChildText
import com.marriott.mrt.uiautomation.helper.findElementByRIdAndInstance
import com.marriott.mrt.uiautomation.helper.findElementByText
import com.marriott.mrt.uiautomation.helper.findScrollableElementByRId
import com.marriott.mrt.uiautomation.pages.accountpages.PersonalInformationPage

class PersonalInformationPageImpl : PersonalInformationPage {

    override fun backButton(): UiObject {
        return findElementByRId("backButton")
    }

    override fun pageTitle(): UiObject {
        return findElementByText("个人信息")
    }

    override fun allFieldRequiredText(): UiObject {
        return findElementByText("所有字段必填，除非另有说明。")
    }

    override fun customerCareNumberWithText(): UiObject {
        return findElementByRId("customerCarePhoneNumber")
    }

    override fun nameLabel(): UiObject {
        return findElementByText("姓名")
    }

    override fun memberName(): UiObject {
        return findElementByRId("memberName")
    }

    override fun streetAddressLabel(): UiObject {
        return findElementByText("街道地址第 1 行（可选）")
    }

    override fun editableAddressField1(): UiObject {
        return findElementByRIdAndChildId("address1", "innerTextField")
    }

    override fun addressField2Hint(): UiObject {
        return findElementByRIdAndChildText("address2", "街道地址第 2 行（可选）")
    }

    override fun cityLabel(): UiObject {
        return findElementByText("城市")
    }

    override fun cityField(): UiObject {
        return findElementByRIdAndChildId("cityField", "innerTextField")
    }

    override fun stateProvinceLabel(): UiObject {
        return findElementByText("州／省")
    }

    override fun stateDropDown(): UiObject {
        return findElementByRIdAndChildId("stateDropDown", "innerTextField")
    }

    override fun countryLabel(): UiObject {
        return findElementByText("国家/地区")
    }

    override fun countryDropDown(): UiObject {
        return findElementByRIdAndChildId("countryDropDown", "innerTextField")
    }

    override fun zipCodeLabel(): UiObject {
        return findElementByText("邮编")
    }

    override fun zipCodeField(): UiObject {
        return findElementByRIdAndChildId("zipCodeField", "innerTextField")
    }

    override fun emailLabel(): UiObject {
        return findElementByText("电子邮件")
    }

    override fun emailField(): UiObject {
        return findElementByRIdAndChildId("emailField", "innerTextField")
    }

    override fun reEnterEmailLabel(): UiObject {
        return findElementByText("再次输入电子邮箱")
    }

    override fun reEnterEmailField(): UiObject {
        return findElementByRIdAndChildId("reEnterEmailField", "innerTextField")
    }

    override fun mobilePhoneLabel(): UiObject {
        return findElementByText("手机（可选）")
    }

    override fun mobilePhoneDropDown(): UiObject {
        return findElementByRIdAndChildId("mobilePhoneDropDown", "innerTextField")
    }

    override fun mobilePhoneTextField(): UiObject {
        return findElementByRIdAndInstance("formattedPhoneField", 0)
    }

    override fun homePhoneLabel(): UiObject {
        return findElementByText("家庭电话（可选）")
    }

    override fun homePhoneDropDown(): UiObject {
        return findElementByRIdAndChildId("homePhoneDropDown", "innerTextField")

    }

    override fun homePhoneTextField(): UiObject {
        return findElementByRIdAndInstance("formattedPhoneField", 1)
    }

    override fun businessPhoneLabel(): UiObject {
        return findElementByText("Business Phone (Optional)")
    }

    override fun businessPhoneDropDown(): UiObject {
        return findElementByRIdAndChildId("businessPhoneDropDown", "innerTextField")

    }

    override fun businessPhoneTextField(): UiObject {
        return findElementByRIdAndInstance("formattedPhoneField", 2)
    }

    override fun dateOfBirtLabel(): UiObject {
        return findElementByText("出生日期")
    }

    override fun dateOfBirtLabelField(): UiObject {
        return findElementByRId("dateOfBirthField")
    }

    override fun weddingAnniversaryLabel(): UiObject {
        return findElementByText("结婚纪念日 (可选)")
    }

    override fun weddingAnniversaryDown(): UiObject {
        return findElementByRId("weddingDateDropDown")
    }

    override fun genderLabel(): UiObject {
        return findElementByText("性别")
    }

    override fun genderDropDown(): UiObject {
        return findElementByRIdAndChildId("genderDropDown", "innerTextField")
    }

    override fun additionalSupportLabel(): UiObject {
        return findElementByText("额外支持")
    }

    override fun visitHelpCenterButton(): UiObject {
        return findElementByText("访问帮助中心")
    }

    override fun cancelOrDeleteAccountButton(): UiObject {
        return findElementByText("取消或删除账户")
    }

    override fun codeVerifiedMessage(): UiObject {
        return findElementByText("验证码已通过核验。您已准备就绪，可以更改个人资料。")
    }

    override fun codeVerifiedMessageCancelButton(): UiObject {
        return findElementByText("取消")
    }

    override fun saveButton(): UiObject {
        return findElementByRId("saveButton")
    }

    override fun pageScroll(): UiScrollable {
        return findScrollableElementByRId("pageScroll")
    }
}