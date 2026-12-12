package com.marriott.mrt.uiautomation.pageimpl.bookingpagesimpl

import androidx.test.uiautomator.UiObject
import androidx.test.uiautomator.UiScrollable
import com.marriott.mrt.uiautomation.helper.findElementByResourceId
import com.marriott.mrt.uiautomation.helper.findElementByResourceIdAndText
import com.marriott.mrt.uiautomation.helper.findScrollableElementByResourceId
import com.marriott.mrt.uiautomation.pages.bookingpages.RoomPreferencePage

class RoomPreferencePageImpl : RoomPreferencePage {

    override fun backButton(): UiObject {
        return findElementByResourceId("backButton")
    }

    override fun pageTitle(): UiObject {
        return findElementByResourceId("collapsedHeaderTitle")
    }

    override fun pageDescription(): UiObject {
        return findElementByResourceId("roomPreferencesDescription")
    }

    override fun featherFreeRoomCheckBox(): UiObject {
        return findElementByResourceId("toggleSwitch")
    }

    override fun accessibilityButton(): UiObject {
        return findElementByResourceIdAndText("list_item_room_preferences_picker_header_one_text_view", "无障碍设施")
    }

    override fun roomLocationButton(): UiObject {
        return findElementByResourceIdAndText("list_item_room_preferences_picker_header_one_text_view", "客房位置")
    }

    override fun petsCheckBox(): UiObject {
        return findElementByResourceIdAndText("list_item_room_preferences_checkbox_label_text_view", "宠物客房")
    }

    override fun cribPackPlayCheckBox(): UiObject {
        return findElementByResourceIdAndText("list_item_room_preferences_checkbox_label_text_view", "婴儿床或游戏床")
    }

    override fun rollAwayBedCheckBox(): UiObject {
        return findElementByResourceIdAndText("list_item_room_preferences_checkbox_label_text_view", "折叠床")
    }

    override fun pillowTypeButton(): UiObject {
        return findElementByResourceIdAndText("list_item_room_preferences_picker_header_one_text_view", "枕头类型")
    }

    override fun saveButton(): UiObject {
        return findElementByResourceId("roomPreferencesSaveButton")
    }

    override fun pageScroll(): UiScrollable {
        return findScrollableElementByResourceId("roomPreferencesScroll")
    }
}
