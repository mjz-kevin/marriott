package com.marriott.mrt.uiautomation.pageimpl.bookingpagesimpl

import androidx.test.uiautomator.UiObject
import com.marriott.mrt.uiautomation.helper.findElementByResourceId
import com.marriott.mrt.uiautomation.helper.findElementByText
import com.marriott.mrt.uiautomation.pages.bookingpages.ReservationDetailsPage

class ReservationDetailsPageImpl : ReservationDetailsPage {

    override fun backButton(): UiObject {
        return findElementByResourceId("")
    }

    override fun pageTitle(): UiObject {
        return findElementByText("预订详情")
    }

    override fun hotelName(): UiObject {
        return findElementByResourceId("")
    }

}