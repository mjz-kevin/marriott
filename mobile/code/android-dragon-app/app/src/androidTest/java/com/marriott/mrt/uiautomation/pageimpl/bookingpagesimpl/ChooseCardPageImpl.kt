package com.marriott.mrt.uiautomation.pageimpl.bookingpagesimpl

import androidx.test.uiautomator.UiObject
import com.marriott.mrt.uiautomation.helper.findElementByResourceId
import com.marriott.mrt.uiautomation.helper.findElementByResourceIdAndInstance
import com.marriott.mrt.uiautomation.helper.findElementByResourceIdAndText
import com.marriott.mrt.uiautomation.pages.bookingpages.ChooseCardPage

class ChooseCardPageImpl : ChooseCardPage {

    override fun backButton(): UiObject {
        return findElementByResourceId("collapsable_header_back_image_view")
    }

    override fun pageTitle(): UiObject {
        return findElementByResourceIdAndText("collapsable_header_large_text_view","选择一张银行卡")
    }

    override fun creditCardNumber(instance: Int): UiObject {
        return findElementByResourceIdAndInstance(
                "list_item_payment_info_tile_card_number_preview_text_view", instance
        )
    }

    override fun creditCardImage(instance: Int): UiObject {
        return findElementByResourceIdAndInstance(
                "list_item_payment_info_tile_card_art_image_view", instance
        )
    }

    override fun creditCardEditButton(instance: Int): UiObject {
        return findElementByResourceIdAndInstance(
                "list_item_payment_info_tile_edit_text_view", instance
        )
    }

    override fun creditCardRadioButton(instance: Int): UiObject {
        return findElementByResourceIdAndInstance("list_item_payment_info_radio_button", instance)
    }

    override fun addAnotherCardButton(): UiObject {
        return findElementByResourceId("item_card_action_text")
    }
}