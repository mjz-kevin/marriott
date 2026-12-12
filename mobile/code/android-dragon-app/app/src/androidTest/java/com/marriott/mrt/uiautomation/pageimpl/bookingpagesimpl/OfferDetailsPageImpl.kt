package com.marriott.mrt.uiautomation.pageimpl.bookingpagesimpl

import androidx.test.uiautomator.UiObject
import com.marriott.mrt.uiautomation.helper.findElementByContentDescription
import com.marriott.mrt.uiautomation.helper.findElementByRId
import com.marriott.mrt.uiautomation.helper.findElementByResourceId
import com.marriott.mrt.uiautomation.helper.findElementByText
import com.marriott.mrt.uiautomation.pages.bookingpages.OfferDetailsPage

class OfferDetailsPageImpl : OfferDetailsPage {

    override fun backButton(): UiObject {
        return findElementByResourceId("offer_details_back_button")
    }

    override fun shareButton(): UiObject {
        return findElementByResourceId("offer_details_share_button")
    }

    override fun offerTagImage(): UiObject {
        return findElementByResourceId("offer_tag_image_view")
    }

    override fun offerTitle(): UiObject {
        return findElementByResourceId("offer_label_text_view")
    }

    override fun offerBeginsLabel(): UiObject {
        return findElementByText("优惠开始")
    }

    override fun offerBeginDate(): UiObject {
        return findElementByResourceId("offer_begins_value_text_view")
    }

    override fun offerEndsLabel(): UiObject {
        return findElementByText("优惠截止")
    }

    override fun offerEndDate(): UiObject {
        return findElementByResourceId("offer_ends_value_text_view")
    }

    override fun minimumStayLabel(): UiObject {
        return findElementByText("住宿下限时间")
    }

    override fun minimumStayValue(): UiObject {
        return findElementByResourceId("offer_minimum_stay_value_text_view")
    }

    override fun offerDescriptionHeading(): UiObject {
        return findElementByResourceId("offer_description_heading_text_view")
    }

    override fun offerDescriptionTeaser(): UiObject {
        return findElementByResourceId("offer_description_teaser_text_view")
    }

    override fun offerDescription(): UiObject {
        return findElementByResourceId("offer_description_text_view")
    }

    override fun termsAndConditionsButton(): UiObject {
        return findElementByResourceId("offer_terms_heading_text_view")
    }

    override fun searchButton(): UiObject {
        return findElementByResourceId("offer_details_search_button")
    }

    override fun termsConditionWindowTitle(): UiObject {
        return findElementByText("细则及条款")
    }

    override fun termsConditionWindowCloseButton(): UiObject {
        return findElementByRId("close")
    }

    override fun termsConditionWindowDescriptionText(): UiObject {
        return findElementByContentDescription("androidTextView")
    }
}