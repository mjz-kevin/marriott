package com.marriott.mrt.uiautomation.pageimpl.bookingpagesimpl

import androidx.test.uiautomator.UiObject
import com.marriott.mrt.uiautomation.helper.findElementByResourceId
import com.marriott.mrt.uiautomation.helper.findElementByResourceIdAndInstance
import com.marriott.mrt.uiautomation.helper.findElementByText
import com.marriott.mrt.uiautomation.pages.bookingpages.RoomListPage

class RoomListPageImpl : RoomListPage {

    override fun backButton(): UiObject {
        return findElementByResourceId("room_list_back_button")
    }

    override fun hotelLogo(): UiObject {
        return findElementByResourceId("room_list_hotel_logo_container")
    }

    override fun hotelName(): UiObject {
        return findElementByResourceId("room_list_hotel_name_textview")
    }

    override fun hotelDetailsButton(): UiObject {
        return findElementByResourceId("room_list_hotel_detail_textview")
    }

    override fun selectedDateButton(): UiObject {
        return findElementByResourceId("room_list_calender_text_view")
    }

    override fun roomAndGuestButton(): UiObject {
        return findElementByResourceId("room_list_rooms_and_guests_text_view")
    }

    override fun usePointsButton(): UiObject {
        return findElementByResourceId("item_search_points_chip")
    }

    override fun specialRateButton(): UiObject {
        return findElementByResourceId("chip_label_text_view")
    }

    override fun accessibleRoomMessage(): UiObject {
        return findElementByResourceId("accessible_room_message_text_view")
    }

    override fun roomTileImageGalley(instance: Int): UiObject {
        return findElementByResourceIdAndInstance(
                "list_item_room_list_image_gallery_recycler_view", instance
        )
    }

    override fun roomTileCarouselIndicator(instance: Int): UiObject {
        return findElementByResourceIdAndInstance(
                "list_item_room_list_carousel_indicator", instance
        )
    }

    override fun roomTileRoomName(instance: Int): UiObject {
        return findElementByResourceIdAndInstance("list_item_room_list_name_text_view", instance)
    }

    override fun roomTileRoomDetailsButton(instance: Int): UiObject {
        return findElementByResourceIdAndInstance("list_item_room_list_room_details_view", instance)
    }

    override fun roomTileRoomRate(instance: Int): UiObject {
        return findElementByResourceIdAndInstance("list_item_room_list_primary_price", instance)
    }

    override fun roomTileCurrencyPerNightLabel(instance: Int): UiObject {
        return findElementByResourceIdAndInstance("list_item_room_list_primary_currency", instance)
    }

    override fun roomTileTaxesAndFeesLabel(instance: Int): UiObject {
        return findElementByResourceIdAndInstance(
                "list_item_room_list_full_price_text_view", instance
        )
    }

    override fun roomTileViewRatesButton(instance: Int): UiObject {
        return findElementByResourceIdAndInstance("list_item_room_list_view_rates_button", instance)
    }

    override fun tryAgainButton(): UiObject {
        return findElementByText("请重试")
    }
}