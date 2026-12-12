package com.marriott.mrt.uiautomation.pageimpl.preferencepagesimpl

import androidx.test.uiautomator.UiObject
import androidx.test.uiautomator.UiScrollable
import com.marriott.mrt.uiautomation.helper.findElementByRId
import com.marriott.mrt.uiautomation.helper.findElementByRIdAndChildText
import com.marriott.mrt.uiautomation.helper.findElementByRIdAndInstance
import com.marriott.mrt.uiautomation.helper.findElementByRIdAndText
import com.marriott.mrt.uiautomation.helper.findElementByText
import com.marriott.mrt.uiautomation.helper.findScrollableElementByRId
import com.marriott.mrt.uiautomation.pages.preferencepages.AmbassadorServicePage

class AmbassadorServicePageImpl : AmbassadorServicePage {


    override fun backButton(): UiObject {
        return findElementByRId("backButton")
    }

    override fun pageTitle(): UiObject {
        return findElementByRIdAndText("pageTitle", "大使服务")
    }

    override fun sectionHeaderText(text: String): UiObject {
        return findElementByText(text)
    }

    override fun radioButton(instance: Int): UiObject {
        return findElementByRIdAndInstance("radioButton", instance)
    }

    override fun checkBox(instance: Int): UiObject {
        return findElementByRIdAndInstance("checkBox", instance)
    }

    override fun emailRadioButtonText(): UiObject {
        return findElementByRIdAndChildText("radioButton", "电子邮箱")
    }

    override fun phoneRadioButtonText(): UiObject {
        return findElementByRIdAndChildText("radioButton", "电话")
    }

    override fun bothRadioButtonText(): UiObject {
        return findElementByRIdAndChildText("radioButton", "二者兼有")
    }

    override fun noContactRadioButtonText(): UiObject {
        return findElementByRIdAndChildText("radioButton", "不要联系我")
    }

    override fun morningCheckBoxText(): UiObject {
        return findElementByRIdAndChildText("checkBox", "上午")
    }

    override fun afternoonCheckBoxText(): UiObject {
        return findElementByRIdAndChildText("checkBox", "下午")
    }

    override fun eveningCheckBoxText(): UiObject {
        return findElementByRIdAndChildText("checkBox", "晚间")
    }

    override fun businessTravelTab(): UiObject {
        return findElementByText("商务旅行")
    }

    override fun leisureTravelTab(): UiObject {
        return findElementByText("休闲旅行")
    }

    override fun hotelsLogo(instance: Int): UiObject {
        return findElementByRIdAndInstance("hotelLogo", instance)
    }

    override fun saveButton(): UiObject {
        return findElementByRId("primaryCTA")
    }

    override fun pageScroll(): UiScrollable {
        return findScrollableElementByRId("pageScroll")
    }
}