package com.marriott.mrt.uiautomation.pageimpl.preferencepagesimpl

import androidx.test.uiautomator.UiObject
import androidx.test.uiautomator.UiScrollable
import com.marriott.mrt.uiautomation.helper.findElementByRId
import com.marriott.mrt.uiautomation.helper.findElementByText
import com.marriott.mrt.uiautomation.helper.findScrollableElementByRId
import com.marriott.mrt.uiautomation.pages.preferencepages.RoomAndStayPage

class RoomAndStayPageImpl : RoomAndStayPage {

    override fun backButton(): UiObject {
        return findElementByRId("backButton")
    }

    override fun pageTitle(): UiObject {
        return findElementByText("管理客房偏好")
    }

    override fun roomPreferenceDescription(): UiObject {
        return findElementByRId("preferenceDescription")
    }

    override fun roomOptionsLabel(): UiObject {
        return findElementByText("房间选择")
    }

    override fun featherFreeRoomSwitch(): UiObject {
        return findElementByRId("featherFreeSwitch")
    }

    override fun accessibilityButton(): UiObject {
        return findElementByText("无障碍设施")
    }

    override fun roomLocationButton(): UiObject {
        return findElementByText("客房位置")
    }

    override fun roomTypeButton(): UiObject {
        return findElementByText("客房类型")
    }

    override fun otherPreferenceLabel(): UiObject {
        return findElementByText("其他偏好")
    }

    override fun extraTowelCheckBox(): UiObject {
        return findElementByText("已申请额外毛巾")
    }

    override fun refrigeratorCheckBox(): UiObject {
        return findElementByText("已申请冰箱")
    }

    override fun pillowTypeButton(): UiObject {
        return findElementByText("枕头类型")
    }

    override fun saveButton(): UiObject {
        return findElementByRId("saveButton")
    }

    override fun pageScroll(): UiScrollable {
        return findScrollableElementByRId("roomPageScroll")
    }
}