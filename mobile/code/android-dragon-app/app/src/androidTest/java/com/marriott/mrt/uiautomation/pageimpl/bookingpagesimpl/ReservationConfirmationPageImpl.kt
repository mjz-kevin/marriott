package com.marriott.mrt.uiautomation.pageimpl.bookingpagesimpl

import androidx.test.uiautomator.UiObject
import androidx.test.uiautomator.UiScrollable
import com.marriott.mrt.uiautomation.helper.findElementByResourceId
import com.marriott.mrt.uiautomation.helper.findElementByResourceIdAndInstance
import com.marriott.mrt.uiautomation.helper.findElementByText
import com.marriott.mrt.uiautomation.helper.findScrollableElementByResourceId
import com.marriott.mrt.uiautomation.pages.bookingpages.ReservationConfirmationPage

class ReservationConfirmationPageImpl : ReservationConfirmationPage {

    override fun checkImage(): UiObject {
        return findElementByResourceId("reservation_confirmation_check_image_view")
    }

    override fun pageTitle(): UiObject {
        return findElementByText("已为您准备就绪。")
    }

    override fun confirmationMessageWithEmail(): UiObject {
        return findElementByResourceId("reservation_confirmation_confirmation_message_text_view")
    }

    override fun hotelImage(): UiObject {
        return findElementByResourceId("reservation_confirmation_hotel_image_view")
    }

    override fun hotelName(): UiObject {
        return findElementByResourceId("reservation_confirmation_hotel_name_text_view")
    }

    override fun reservationDates(): UiObject {
        return findElementByResourceId("reservation_confirmation_stay_info_booking_date_text_view")
    }

    override fun reservationRoomAndGuestDetails(): UiObject {
        return findElementByResourceId("reservation_confirmation_stay_info_room_details_text_view")
    }

    override fun reservationRoomType(): UiObject {
        return findElementByResourceId("reservation_confirmation_stay_info_room_type_text_view")
    }

    override fun confirmationNumberLabel(): UiObject {
        return findElementByText("确认编号")
    }

    override fun confirmationNumber(): UiObject {
        return findElementByResourceId("reservation_confirmation_confirmation_number_text_view")
    }

    override fun confirmationCard1Image(): UiObject {
        return findElementByResourceId("reservation_confirmation_card1_image_view")
    }

    override fun confirmationCard1Title(): UiObject {
        return findElementByResourceId("reservation_confirmation_card1_title_text_view")
    }

    override fun confirmationCard2Image(): UiObject {
        return findElementByResourceId("reservation_confirmation_card2_image_view")
    }

    override fun confirmationCard2Title(): UiObject {
        return findElementByResourceId("reservation_confirmation_card2_title_text_view")
    }

    override fun confirmationCard3Image(): UiObject {
        return findElementByResourceId("reservation_confirmation_card3_image_view")
    }

    override fun confirmationCard3Title(): UiObject {
        return findElementByResourceId("reservation_confirmation_card3_title_text_view")
    }

    override fun feeSummaryLabel(): UiObject {
        return findElementByText("费用摘要")
    }

    override fun roomSingleDate(instance: Int): UiObject {
        return findElementByResourceIdAndInstance("item_rate_split_discount_date", instance)
    }

    override fun roomRatePerDate(instance: Int): UiObject {
        return findElementByResourceIdAndInstance("item_rate_split_discount_original_cost", instance)
    }

    override fun travelAndConferenceFeeLabel(): UiObject {
        return findElementByText("会议/旅游费")
    }

    override fun totalTravelAndConvenienceFee(): UiObject {
        return findElementByResourceIdAndInstance("rate_item_value_text_view",0)
    }

    override fun taxesAndFeesLabel(): UiObject {
        return findElementByText("预计税费和费用")
    }

    override fun totalTaxesAndFeesValue(): UiObject {
        return findElementByResourceIdAndInstance("rate_item_value_text_view",1)
    }

    override fun summaryTotalChargeLabel(): UiObject {
        return findElementByText("住宿总数")
    }

    override fun summaryTotalCharges(): UiObject {
        return findElementByResourceId("rate_variations_average_rate_text_view")
    }

    override fun roomPreferenceAndAccessibilityLabel(): UiObject {
        return findElementByText("客房偏好与无障碍设施")
    }

    override fun roomPreferenceAndAccessibilityType(text: String): UiObject {
        return findElementByText(text)
    }

    override fun roomPreferenceAndAccessibilityBulletPointText(): UiObject {
        return findElementByResourceId("room_preference_detail_text_view")
    }

    override fun billingInformationLabel(): UiObject {
        return findElementByText("账单信息")
    }

    override fun billingInfoCardImage(): UiObject {
        return findElementByResourceId("reservation_confirmation_billing_info_card_art_image_view")
    }

    override fun billingInfoCardNumber(): UiObject {
        return findElementByResourceId("reservation_confirmation_billing_info_card_no_text_view")
    }

    override fun billingInfoCardType(): UiObject {
        return findElementByResourceId("reservation_confirmation_billing_info_card_type_text_view")
    }

    override fun rateDetailButton(): UiObject {
        return findElementByResourceId("reservation_confirmation_rate_details_m_list_link_view")
    }

    override fun cancelOrModifyButton(): UiObject {
        return findElementByResourceId("reservation_confirmation_cancel_res_m_list_link_view")
    }

    override fun bookAnotherRoomButton(): UiObject {
        return findElementByResourceId("reservation_confirmation_book_another_m_list_link_view")
    }

    override fun technicalSupportLabel(): UiObject {
        return findElementByText("技术支持和信息")
    }

    override fun privacyCenterLink(): UiObject {
        return findElementByResourceId("m_list_link_view_header_one_text_view")
    }

    override fun doneButton(): UiObject {
        return findElementByResourceId("reservation_confirmation_done_button")
    }

    override fun pageScroll(): UiScrollable {
        return findScrollableElementByResourceId("reservation_confirmation_nested_scroll_view")

    }
}