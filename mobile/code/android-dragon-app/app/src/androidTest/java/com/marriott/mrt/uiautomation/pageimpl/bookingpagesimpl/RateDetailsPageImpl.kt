package com.marriott.mrt.uiautomation.pageimpl.bookingpagesimpl

import androidx.test.uiautomator.UiObject
import androidx.test.uiautomator.UiScrollable
import com.marriott.mrt.uiautomation.helper.findElementByResourceId
import com.marriott.mrt.uiautomation.helper.findElementByResourceIdAndInstance
import com.marriott.mrt.uiautomation.helper.findElementByResourceIdAndText
import com.marriott.mrt.uiautomation.helper.findElementByText
import com.marriott.mrt.uiautomation.helper.findScrollableElementByRId
import com.marriott.mrt.uiautomation.pages.bookingpages.RateDetailsPage

class RateDetailsPageImpl : RateDetailsPage {

    override fun closeButton(): UiObject {
        return findElementByResourceId("collapsable_header_back_image_view")
    }

    override fun pageTitle(): UiObject {
        return findElementByText("房价详情")
    }

    override fun hotelName(): UiObject {
        return findElementByResourceId("room_and_rate_detail_hotel_name_title_text_view")
    }

    override fun longTermStayLabel(): UiObject {
        return findElementByText("长住房价")
    }

    override fun seeRateDetailsLabel(): UiObject {
        return findElementByText("查看房价详情")
    }

    override fun hotelInfoItemTitle(text: String): UiObject {
        return findElementByResourceIdAndText("rate_detail_hotel_info_item_title_text_view", text)
    }

    override fun hotelInfoItemDescription(instance: Int): UiObject {
        return findElementByResourceIdAndInstance("rate_detail_hotel_info_item_description_text_view", instance)
    }

    override fun pageScroll(): UiScrollable {
        return findScrollableElementByRId("search_result_filters_root_view")
    }
}