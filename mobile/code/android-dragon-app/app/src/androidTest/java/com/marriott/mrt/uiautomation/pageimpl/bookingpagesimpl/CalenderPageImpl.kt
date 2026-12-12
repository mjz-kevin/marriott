package com.marriott.mrt.uiautomation.pageimpl.bookingpagesimpl

import androidx.test.uiautomator.UiObject
import com.marriott.mrt.uiautomation.helper.findElementByRId
import com.marriott.mrt.uiautomation.helper.findElementByText
import com.marriott.mrt.uiautomation.pages.bookingpages.CalenderPage

class CalenderPageImpl : CalenderPage {

    override fun calenderTitle(): UiObject {
        return findElementByText("日期")
    }

    override fun closeButton(): UiObject {
        return findElementByRId("close")
    }

    override fun checkInDate(): UiObject {
        return findElementByRId("checkInDate")
    }

    override fun rightArrowIcon(): UiObject {
        return findElementByRId("arrowIcon")
    }

    override fun checkOutDate(): UiObject {
        return findElementByRId("checkOutDate")
    }

    override fun monthTitle(): UiObject {
        return findElementByRId("monthTitle")
    }

    override fun viewPriceLabel(): UiObject {
        return findElementByText("查看价格日历")
    }

    override fun viewPriceCheckBox(): UiObject {
        return findElementByRId("checkbox")
    }

    override fun dayOfWeek(text: String): UiObject {
        return findElementByText(text)
    }

    override fun continueBookingButton(): UiObject {
        return findElementByRId("calenderPrimaryButton")
    }

}
