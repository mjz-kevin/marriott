package com.marriott.mrt.uiautomation.pageimpl.bookingpagesimpl

import androidx.test.uiautomator.UiObject
import androidx.test.uiautomator.UiScrollable
import com.marriott.mrt.uiautomation.helper.findElementByRId
import com.marriott.mrt.uiautomation.helper.findElementByResourceId
import com.marriott.mrt.uiautomation.helper.findElementByResourceIdAndInstance
import com.marriott.mrt.uiautomation.helper.findScrollableElementByResourceId
import com.marriott.mrt.uiautomation.pages.bookingpages.RateListPage

class RateListPageImpl : RateListPage {

    override fun backButton(): UiObject {
        return findElementByResourceId("rate_list_back_button")
    }

    override fun carouselIndicator(): UiObject {
        return findElementByResourceId("carousel_indicator")
    }

    override fun imageGalleryImageButton(): UiObject {
        return findElementByResourceId("gallery_total_image_view")
    }

    override fun imageGalleryImageCount(): UiObject {
        return findElementByResourceId("gallery_total_text_view")
    }

    override fun roomType(): UiObject {
        return findElementByResourceId("rate_list_room_bottom_sheet_header_text_view")
    }

    override fun roomDetailsButton(): UiObject {
        return findElementByResourceId("rate_list_room_bottom_sheet_header_text_view_2")
    }

    override fun includeTaxesLabel(): UiObject {
        return findElementByResourceId("taxes_and_fees_toggle_text_vew")
    }

    override fun includeTaxesAndFeesToggle(): UiObject {
        return findElementByResourceId("taxes_and_fees_switch")
    }

    override fun rateCardTitle(instance: Int): UiObject {
        return findElementByResourceIdAndInstance("rate_card_title_text_view", instance)
    }

    override fun rateCardRoomRate(instance: Int): UiObject {
        return findElementByResourceIdAndInstance("rate_card_primary_price_text_view", instance)
    }

    override fun rateCardCurrencyPerNightLabel(instance: Int): UiObject {
        return findElementByResourceIdAndInstance("rate_card_rate_label_text_view", instance)
    }

    override fun rateCardTaxesAndFeeLabel(instance: Int): UiObject {
        return findElementByResourceIdAndInstance("rate_card_rate_includes_text_view", instance)
    }

    override fun rateCardCancellationLabel(instance: Int): UiObject {
        return findElementByResourceIdAndInstance("rate_card_cancellation_text_view", instance)
    }

    override fun rateCardRateDescriptionLabel(instance: Int): UiObject {
        return findElementByResourceIdAndInstance("rate_card_rate_description_text_view", instance)
    }

    override fun rateDetailsButton(instance: Int): UiObject {
        return findElementByResourceIdAndInstance("rate_card_more_info_text_view", instance)
    }

    override fun rateDetailsIcon(instance: Int): UiObject {
        return findElementByResourceIdAndInstance("rate_card_more_info_image_view", instance)
    }

    override fun selectButton(instance: Int): UiObject {
        return findElementByResourceIdAndInstance("rate_list_select_rate_button", instance)
    }

    override fun rateSectionExpandButton(): UiObject {
        return findElementByResourceId("rate_section_expand_label_text_view")
    }

    override fun rateSectionExpandPlusIcon(): UiObject {
        return findElementByResourceId("rate_section_expand_collapse_icon_image_view")
    }

    override fun bestRateGuaranteedTitle(): UiObject {
        return findElementByResourceId("item_best_rate_title_textview")
    }

    override fun bestRateGuaranteedSubTitle(): UiObject {
        return findElementByResourceId("item_best_rate_body_textview")
    }

    override fun bestRateGuaranteedIcon(): UiObject {
        return findElementByResourceId("item_best_rate_icon_imageview")
    }

    override fun pageScroll(): UiScrollable {
        return findScrollableElementByResourceId("rate_list_room_cards_recyclerview")
    }

    override fun bottomSheetCloseButton(): UiObject {
        return findElementByRId("close")
    }

    override fun bottomSheetTitle(): UiObject {
        return findElementByRId("bottomSheetTitle")
    }

    override fun bottomSheetSubTitle(): UiObject {
        return findElementByRId("bottomSheetSubTitle")
    }

    override fun bottomSheetJoinMarriottButton(): UiObject {
        return findElementByRId("joinMarriottButton")
    }

    override fun bottomSheetSignInButton(): UiObject {
        return findElementByRId("signInButton")
    }
}