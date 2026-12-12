package com.marriott.mrt.uiautomation.pageimpl.preferencepagesimpl

import androidx.test.uiautomator.UiObject
import com.marriott.mrt.uiautomation.helper.findElementByRId
import com.marriott.mrt.uiautomation.helper.findElementByText
import com.marriott.mrt.uiautomation.pages.preferencepages.PreferencePage

class PreferencePageImpl : PreferencePage {

    override fun backButton(): UiObject {
        return findElementByRId("backButton")
    }

    override fun pageTitle(): UiObject {
        return findElementByText("偏好")
    }

    override fun interestAndPassion(): UiObject {
        return findElementByText("兴趣和爱好")
    }

    override fun foodAndBeverage(): UiObject {
        return findElementByText("餐饮")
    }

    override fun roomAndStay(): UiObject {
        return findElementByText("客房与住宿")
    }

    override fun earningAndRewards(): UiObject {
        return findElementByText("赚取与奖励")
    }

    override fun communication(): UiObject {
        return findElementByText("通讯")
    }

    override fun folioDelivery(): UiObject {
        return findElementByText("账单送达")
    }

    override fun ambassadorPreferences(): UiObject {
        return findElementByText("大使会员偏好")
    }
}