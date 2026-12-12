package com.marriott.mrt.uiautomation.pageimpl.tripspagesimpl

import androidx.test.uiautomator.UiObject
import com.marriott.mrt.uiautomation.helper.findElementByRId
import com.marriott.mrt.uiautomation.helper.findElementByResourceId
import com.marriott.mrt.uiautomation.helper.findElementByResourceIdAndInstance
import com.marriott.mrt.uiautomation.helper.findElementByText
import com.marriott.mrt.uiautomation.pages.tripspages.TripsPage

class TripsPageImpl : TripsPage {

    override fun pageTitle(): UiObject {
        return findElementByText("行程")
    }

    override fun currentButton(): UiObject {
        return findElementByText("当前")
    }

    override fun pastButton(): UiObject {
        return findElementByText("过往住宿")
    }

    override fun canceledButton(): UiObject {
        return findElementByText("已取消")
    }

    override fun chatButton(): UiObject {
        return findElementByResourceId("chat_with_us_icon_image_view")
    }

    override fun missingStayText(): UiObject {
        return findElementByResourceId("info_text_view")
    }

    override fun missingStayIcon(): UiObject {
        return findElementByResourceId("info_image_view")
    }

    override fun emptyStateImage(): UiObject {
        return findElementByResourceId("trips_empty_state_image_view")
    }

    override fun tripDescriptionText(): UiObject {
        return findElementByResourceId("trips_description_text_view")
    }

    override fun bookTripButton(): UiObject {
        return findElementByText("预订行程")
    }

    override fun currentReservationHotelName(instance: Int): UiObject {
        return findElementByResourceIdAndInstance("property_name_text_view", instance)
    }

    override fun currentReservationDate(instance: Int): UiObject {
        return findElementByResourceIdAndInstance("trips_dates_text_view", instance)
    }

    override fun currentReservationConfirmationNumber(instance: Int): UiObject {
        return findElementByResourceIdAndInstance("confirmation_number_text_view", instance)
    }

    override fun currentReservationAlertButton(instance: Int): UiObject {
        return findElementByResourceIdAndInstance("trips_alert_button", instance)
    }

    override fun reservationHotelLogo(instance: Int): UiObject {
        return findElementByResourceIdAndInstance("brand_logo_imageView", instance)
    }

    override fun reservationHotelImage(instance: Int): UiObject {
        return findElementByResourceIdAndInstance("property_imageView", instance)
    }

    override fun cancelledHotelName(): UiObject {
        return findElementByResourceId("property_name_text_view")
    }

    override fun cancelledDate(): UiObject {
        return findElementByResourceId("reservation_dates_text_view")
    }

    override fun cancelledConfirmationNumber(): UiObject {
        return findElementByResourceId("confirmation_number_text_view")
    }

    override fun cancellationNumber(): UiObject {
        return findElementByResourceId("cancellation_number_text_view")
    }

    override fun pastTripSaveButton(instance: Int): UiObject {
        return findElementByResourceIdAndInstance("property_save_image_view", instance)
    }

    override fun pastTripPropertyName(instance: Int): UiObject {
        return findElementByResourceIdAndInstance("past_trips_property_name", instance)
    }

    override fun pastTripFolioIcon(instance: Int): UiObject {
        return findElementByResourceIdAndInstance("attachable_icon_1", instance)
    }

    override fun pastTripFolioButton(instance: Int): UiObject {
        return findElementByResourceIdAndInstance("past_trip_attachable_text_view_1", instance)
    }

    override fun pastTripDate(instance: Int): UiObject {
        return findElementByResourceIdAndInstance("past_trips_date", instance)
    }

    override fun pastTripPoints(instance: Int): UiObject {
        return findElementByResourceIdAndInstance("past_trips_points", instance)
    }

    override fun loggedOutTripTitle(): UiObject {
        return findElementByText("欢享非凡旅行")
    }

    override fun loggedOutTripSubtitle(): UiObject {
        return findElementByText("立即加入并保存行程信息，享用手机房卡、客房用餐及更多礼遇。")
    }

    override fun joinMarriottButton(): UiObject {
        return findElementByRId("primaryButton")
    }

    override fun findExistingReservationButton(): UiObject {
        return findElementByRId("textButton")
    }

    override fun bottomSheetCloseButton(): UiObject {
        return findElementByResourceId("message_dialog_close_imageview")
    }

    override fun bottomSheetTitle(): UiObject {
        return findElementByResourceId("message_dialog_title_textview")
    }

    override fun bottomSheetSubtitle(): UiObject {
        return findElementByResourceId("message_dialog_body_textview")
    }

    override fun bottomSheetBulletText(instance: Int): UiObject {
        return findElementByResourceIdAndInstance("bullet_text_detail_text_view", instance)
    }

    override fun bottomSheetFindReservationButton(): UiObject {
        return findElementByResourceId("message_dialog_button")
    }
}