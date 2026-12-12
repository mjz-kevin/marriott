package com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl

import androidx.test.uiautomator.UiObject
import com.marriott.mrt.uiautomation.helper.findElementByRId
import com.marriott.mrt.uiautomation.helper.findElementByText
import com.marriott.mrt.uiautomation.pages.accountpages.SecurityPage

class SecurityPageImpl : SecurityPage {

    override fun backButton(): UiObject {
        return findElementByRId("backButton")
    }

    override fun pageTitle(): UiObject {
        return findElementByRId("pageTitle")
    }

    override fun enhanceSecurityLabel(): UiObject {
        return findElementByText("安全性能增强")
    }

    override fun enhanceSecurityDescription(): UiObject {
        return findElementByText("通过两步验证保护您的账户。")
    }

    override fun enhanceSecuritySwitch(): UiObject {
        return findElementByRId("enhancedSwitch")
    }

    override fun biometricsLabel(): UiObject {
        return findElementByText("打开生物识别")
    }

    override fun biometricsSwitch(): UiObject {
        return findElementByRId("biometricsSwitch")
    }
}