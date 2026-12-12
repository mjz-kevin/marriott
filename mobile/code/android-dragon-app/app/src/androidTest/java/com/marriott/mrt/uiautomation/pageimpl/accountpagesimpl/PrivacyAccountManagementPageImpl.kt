package com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl

import androidx.test.uiautomator.UiObject
import com.marriott.mrt.uiautomation.helper.findElementByRId
import com.marriott.mrt.uiautomation.helper.findElementByText
import com.marriott.mrt.uiautomation.pages.accountpages.PrivacyAccountManagementPage

class PrivacyAccountManagementPageImpl : PrivacyAccountManagementPage {

    override fun backButton(): UiObject {
        return findElementByRId("backButton")
    }

    override fun pageTitle(): UiObject {
        return findElementByRId("pageTitle")
    }

    override fun yourPrivacyChoiceButton(): UiObject {
        return findElementByText("您的隐私选择")
    }

    override fun dataPrivacyCenterButton(): UiObject {
        return findElementByText("隐私中心")
    }

    override fun termsAndConditionsButton(): UiObject {
        return findElementByText("细则及条款")
    }

    override fun thirdPartyLicensingButton(): UiObject {
        return findElementByText("第三方许可")
    }

    override fun californiaNoticeOfFinancialButton(): UiObject {
        return findElementByText("加州财政激励政策")
    }

    override fun cancelOrDeleteAccountButton(): UiObject {
        return findElementByText("取消或删除账户")
    }
}