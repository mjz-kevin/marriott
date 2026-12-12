package com.marriott.mrt.uiautomation.pageimpl.bookingpagesimpl

import androidx.test.uiautomator.UiObject
import androidx.test.uiautomator.UiScrollable
import com.marriott.mrt.uiautomation.helper.findElementByParentAndChildResourceId
import com.marriott.mrt.uiautomation.helper.findElementByRId
import com.marriott.mrt.uiautomation.helper.findElementByResourceId
import com.marriott.mrt.uiautomation.helper.findElementByResourceIdAndInstance
import com.marriott.mrt.uiautomation.helper.findElementByText
import com.marriott.mrt.uiautomation.helper.findScrollableElementByResourceId
import com.marriott.mrt.uiautomation.pages.bookingpages.ReviewReservationPage

class ReviewReservationPageImpl : ReviewReservationPage {
    override fun backButton(): UiObject {
        return findElementByResourceId("collapsable_header_back_image_view")
    }

    override fun pageTitle(): UiObject {
        return findElementByResourceId("collapsable_header_large_text_view")
    }

    override fun hotelImage(): UiObject {
        return findElementByResourceId("review_reservation_hotel_image_view")
    }

    override fun hotelName(): UiObject {
        return findElementByResourceId("review_reservation_hotel_name_text_view")
    }

    override fun stayInformationLabel(): UiObject {
        return findElementByResourceId("review_reservation_stay_information_title_text_view")
    }

    override fun stayInfoDateButton(): UiObject {
        return findElementByResourceId("review_reservation_stay_dates_text_view")
    }

    override fun stayInfoGuestButton(): UiObject {
        return findElementByResourceId("review_reservation_guest_details_text_view")
    }

    override fun stayRoomDetailsButton(): UiObject {
        return findElementByResourceId("review_reservation_room_details_text_view")
    }

    override fun summeryOfChargesLabel(): UiObject {
        return findElementByResourceId("review_reservation_summary_title_text_view")
    }

    override fun summeryChargesDate(instance: Int): UiObject {
        return findElementByResourceIdAndInstance("item_rate_split_discount_date", instance)
    }

    override fun summeryChargesPrice(instance: Int): UiObject {
        return findElementByResourceIdAndInstance("item_rate_split_discount_original_cost", instance)
    }

    override fun summeryChargesTaxesAndFeesLabel(): UiObject {
        return findElementByText("住宿总数")
    }

    override fun summeryChargesTotalTaxes(): UiObject {
        return findElementByResourceId("rate_item_value_text_view")
    }

    override fun summeryChargesTotalLabel(): UiObject {
        return findElementByResourceId("rate_variations_average_text_view")
    }

    override fun summeryChargesTotalValue(): UiObject {
        return findElementByResourceId("rate_variations_average_rate_text_view")
    }

    override fun rateDetailsLabel(): UiObject {
        return findElementByText("房价详情")
    }

    override fun viewRoomRateDetailsButton(): UiObject {
        return findElementByParentAndChildResourceId("review_reservation_rate_details_mlistlinkview","m_list_link_view_parent_constraint_layout")
    }

    override fun additionalChargesLabel(): UiObject {
        return findElementByText("额外费用")
    }

    override fun additionalChargesDetails(): UiObject {
        return findElementByResourceIdAndInstance("m_ist_link_view_body_text_view",1)
    }

    override fun paymentInformationLabel(): UiObject {
        return findElementByText("付款信息")
    }

    override fun creditCardNumber(): UiObject {
        return findElementByResourceId("review_reservation_payment_info_card_last_four_digits_text_view")
    }

    override fun noCardAvailableText(): UiObject {
        return findElementByText("您尚未储存银行卡信息。 请更新您的银行卡信息。")
    }

    override fun paymentInformationCardNickName(): UiObject {
        TODO("Not yet implemented")
    }

    override fun guestInformation(): UiObject {
        return findElementByResourceId("review_reservation_guest_info_header_text_view")
    }

    override fun guestName(): UiObject {
        TODO("Not yet implemented")
    }

    override fun guestAddress(): UiObject {
        TODO("Not yet implemented")
    }

    override fun guestEmail(): UiObject {
        TODO("Not yet implemented")
    }

    override fun preferenceAndAccessibilityButton(): UiObject {
        return findElementByResourceId("review_reservation_room_pref_info_header_text_view")
    }

    override fun preferenceAndAccessibilityBulletText(): UiObject {
        return findElementByResourceId("room_preference_detail_text_view")
    }

    override fun modifyingYourReservationLabel(): UiObject {
        return findElementByText("修改您的预订")
    }

    override fun modifyingYourReservationDescription(): UiObject {
        return findElementByText("如变更预订住宿日期或住宿时长，将可能导致房价发生变化。")
    }

    override fun cancellationPolicyLabel(): UiObject {
        return findElementByText("取消政策")
    }

    override fun cancellationPolicyDescription(): UiObject {
        return findElementByText("")
    }

    override fun planYourStayLabel(): UiObject {
        return findElementByText("提前计划您的住宿")
    }

    override fun planYourStayDescription(): UiObject {
        return findElementByText("了解更多有关抵达后您即将尊享的体贴服务和精彩体验。")
    }

    override fun bookNowButton(): UiObject {
        return findElementByResourceId("review_reservation_book_now_button")
    }

    override fun bookNowButtonText(): UiObject {
        return findElementByResourceId("button_text_view")
    }

    override fun petPolicyButton(): UiObject {
        return findElementByResourceId("review_reservation_pet_policy_text_view")
    }

    override fun pageScroll(): UiScrollable {
        return findScrollableElementByResourceId("anchor_view")
    }

    override fun bottomSheetTitle(): UiObject {
        return findElementByRId("bottomSheetTitle")
    }

    override fun bottomSheetCloseButton(): UiObject {
        return findElementByRId("close")
    }

    override fun bottomSheetDescription(): UiObject {
        return findElementByRId("contactInfoText")
    }
}