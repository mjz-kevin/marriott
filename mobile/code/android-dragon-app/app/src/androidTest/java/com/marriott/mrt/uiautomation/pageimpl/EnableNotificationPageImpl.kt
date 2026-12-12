package com.marriott.mrt.uiautomation.pageimpl

import androidx.test.uiautomator.UiObject
import com.marriott.mrt.uiautomation.helper.findElementByRId
import com.marriott.mrt.uiautomation.helper.findElementByText
import com.marriott.mrt.uiautomation.pages.EnableNotificationPage

class EnableNotificationPageImpl: EnableNotificationPage {

    override fun skipButton(): UiObject {
        return findElementByRId("skipButton")
    }

    override fun notificationImage(): UiObject {
        return findElementByRId("notificationImage")
    }

    override fun pageTitle(): UiObject {
        return findElementByText("及时获悉前沿资讯")
    }

    override fun pageSubtitle(): UiObject {
        return findElementByText("启动账户更新和行程提醒的通知功能，接收包括客房备妥等相关信息。")
    }

    override fun personalizeOfferCheckBox(): UiObject {
        return findElementByRId("同时获享个性化优惠。")
    }

    override fun personalizeOfferCheckLabel(): UiObject {
        return findElementByText("personalizeOfferCheckBox")
    }

    override fun turOnNotificationButton(): UiObject {
        return findElementByRId("turOnNotificationButton")
    }
}