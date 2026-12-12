package com.marriott.mrt.uiautomation.pageimpl.preferencepagesimpl

import androidx.test.uiautomator.UiObject
import androidx.test.uiautomator.UiScrollable
import com.marriott.mrt.uiautomation.helper.findElementByRId
import com.marriott.mrt.uiautomation.helper.findElementByText
import com.marriott.mrt.uiautomation.helper.findElementByTextAndInstance
import com.marriott.mrt.uiautomation.helper.findScrollableElementByRId
import com.marriott.mrt.uiautomation.pages.preferencepages.CommunicationPage

class CommunicationPageImpl : CommunicationPage {

    private val description2 = "接收个性化通信，包括优惠、资讯详情、促销、旅游相关产品。"
    private val description1 =
            "接收账户通知和行程提醒，包括所赚积分、客房备妥、登记入住/退房以及邮件提醒等更多。"
    private val shareOpinionDescription =
            "与我们携手共塑未来。了解精彩纷呈的新活动，与我们分享您的看法（不包括关于酒店住宿及活动的满意度调查）。"
    private val personalizedStayDescription = "允许万豪集团使用本人偏好信息，以提供个性化服务。"
    private val languagePreferenceDescription =
            "我们会尽力满足您的偏好，但您有时可能会收到来自我们的英文信息。"

    override fun backButton(): UiObject {
        return findElementByRId("backButton")
    }

    override fun pageTitle(): UiObject {
        return findElementByText("通讯偏好")
    }

    override fun accountTripNotificationLabel(): UiObject {
        return findElementByText("账户和行程通知")
    }

    override fun accountTripNotificationDescription(): UiObject {
        return findElementByText(description1)
    }

    override fun smsTextSwitch1(): UiObject {
        return findElementByTextAndInstance("短信", 0)
    }

    override fun pushNotificationSwitch1(): UiObject {
        return findElementByText("推送通知")
    }

    override fun marriottGroupOffersMarketingLabel(): UiObject {
        return findElementByText("万豪集团优惠与营销")
    }

    override fun groupOfferMarketingNotificationDescription(): UiObject {
        return findElementByText(description2)
    }

    override fun emailSwitch(): UiObject {
        return findElementByText("电子邮件")
    }

    override fun smsTextSwitch2(): UiObject {
        return findElementByTextAndInstance("短信", 1)
    }

    override fun postalMailSwitch(): UiObject {
        return findElementByText("邮寄信件")
    }

    override fun pushNotificationSwitch2(): UiObject {
        return findElementByText("推送通知")
    }

    override fun shareOpinionSwitch(): UiObject {
        return findElementByText("分享您的观点")
    }

    override fun shareOpinionDescription(): UiObject {
        return findElementByText(shareOpinionDescription)
    }

    override fun personalizedStayExperienceSwitch(): UiObject {
        return findElementByText("个性化住宿体验")
    }

    override fun personalizedStayExperienceSwitchDescription(): UiObject {
        return findElementByText(personalizedStayDescription)
    }

    override fun languagePreferenceLabel(): UiObject {
        return findElementByText("语言偏好")
    }

    override fun languageSelectionButton(): UiObject {
        return findElementByRId("languageSelection")
    }

    override fun languagePreferenceDescription(): UiObject {
        return findElementByText(languagePreferenceDescription)
    }

    override fun pageScroll(): UiScrollable {
        return findScrollableElementByRId("pageScroll")
    }
}