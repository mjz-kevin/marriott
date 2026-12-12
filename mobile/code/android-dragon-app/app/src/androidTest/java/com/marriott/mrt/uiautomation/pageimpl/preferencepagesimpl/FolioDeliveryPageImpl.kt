package com.marriott.mrt.uiautomation.pageimpl.preferencepagesimpl

import androidx.test.uiautomator.UiObject
import com.marriott.mrt.uiautomation.helper.findElementByRId
import com.marriott.mrt.uiautomation.helper.findElementByRIdAndInstance
import com.marriott.mrt.uiautomation.helper.findElementByText
import com.marriott.mrt.uiautomation.pages.preferencepages.FolioDeliveryPage

class FolioDeliveryPageImpl : FolioDeliveryPage {

    private val subtitle = "请告知我们您愿意通过何种方式接收万豪账单。"

    override fun backButton(): UiObject {
        return findElementByRId("backButton")
    }

    override fun pageTitle(): UiObject {
        return findElementByText("账单送达")
    }

    override fun pageSubTitle(): UiObject {
        return findElementByRId("subtitle")
    }

    override fun emailRadioButton(): UiObject {
        return findElementByRIdAndInstance("radioButton",0)
    }

    override fun printRadioButton(): UiObject {
        return findElementByRIdAndInstance("radioButton",1)
    }

    override fun saveButton(): UiObject {
        return findElementByRId("saveButton")
    }
}