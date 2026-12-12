package com.marriott.mrt.uiautomation.pageimpl.bookingpagesimpl

import androidx.test.uiautomator.UiObject
import com.marriott.mrt.uiautomation.helper.findElementByResourceId
import com.marriott.mrt.uiautomation.pages.bookingpages.SearchOptionsPage

class SearchOptionsPageImpl : SearchOptionsPage {
    override fun findHotelsButton(): UiObject {
        return findElementByResourceId("search_options_find_hotels_button")
    }
}