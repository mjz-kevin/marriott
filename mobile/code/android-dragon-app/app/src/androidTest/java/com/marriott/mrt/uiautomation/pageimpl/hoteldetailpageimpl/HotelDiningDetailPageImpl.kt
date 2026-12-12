package com.marriott.mrt.uiautomation.pageimpl.hoteldetailpageimpl

import androidx.test.uiautomator.UiObject
import com.marriott.mrt.uiautomation.helper.findElementByResourceId
import com.marriott.mrt.uiautomation.pages.hoteldetailpages.HotelDiningDetailPage

class HotelDiningDetailPageImpl : HotelDiningDetailPage {
    override fun backButton(): UiObject {
        return findElementByResourceId("top_action_overlay_back_button")
    }

    override fun shareButton(): UiObject {
        return findElementByResourceId("top_action_overlay_share_button")
    }

    override fun restaurantName(): UiObject {
        return findElementByResourceId("amenity_details_card_title_text_view")
    }

    override fun restaurantType(): UiObject {
        return findElementByResourceId("amenity_details_subtitle_text_view")
    }

    override fun restaurantDescription(): UiObject {
        return findElementByResourceId("amenity_details_card_description_text_view")
    }

    override fun restaurantHours(): UiObject {
        return findElementByResourceId("operation_hours_text_view")
    }

    override fun makeReservationButton(): UiObject {
        return findElementByResourceId("dining_details_make_reservation_button")
    }
}