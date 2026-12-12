package com.marriott.mrt.uiautomation.pageimpl

import androidx.test.uiautomator.UiObject
import com.marriott.mrt.uiautomation.helper.findElementByRId
import com.marriott.mrt.uiautomation.helper.findElementByText
import com.marriott.mrt.uiautomation.pages.FindReservationPage

class FindReservationPageImpl : FindReservationPage {

    override fun backButton(): UiObject {
        return findElementByRId("backButton")
    }

    override fun pageTitle(): UiObject {
        return findElementByText("查找预订")
    }

    override fun pageSubtitle(): UiObject {
        return findElementByText("没有查到预订信息？在此添加订单，查看和管理即将开始的酒店住宿。")
    }

    override fun firstNameField(): UiObject {
        TODO("Not yet implemented")
    }

    override fun lastNameField(): UiObject {
        TODO("Not yet implemented")
    }

    override fun confirmationNumber(): UiObject {
        TODO("Not yet implemented")
    }

    override fun checkInDateLabel(): UiObject {
        TODO("Not yet implemented")
    }

    override fun checkInDateDate(): UiObject {
        TODO("Not yet implemented")
    }
}