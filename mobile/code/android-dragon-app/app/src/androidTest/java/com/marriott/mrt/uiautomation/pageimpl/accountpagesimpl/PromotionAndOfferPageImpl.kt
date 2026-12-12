package com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl

import androidx.test.uiautomator.UiObject
import com.marriott.mrt.uiautomation.helper.findElementByContentDescription
import com.marriott.mrt.uiautomation.helper.findElementByRId
import com.marriott.mrt.uiautomation.helper.findElementByText
import com.marriott.mrt.uiautomation.pages.accountpages.PromotionAndOfferPage

class PromotionAndOfferPageImpl : PromotionAndOfferPage {
    override fun backButton(): UiObject {
        return findElementByRId("backButton")
    }

    override fun pageTitle(): UiObject {
        return findElementByText("推广和优惠")
    }

    override fun categoryTitle(): UiObject {
        return findElementByRId("categoryTitleText")
    }

    override fun promoCardTitle(): UiObject {
        return findElementByRId("newPromoTitle")
    }

    override fun promoCardSubTitle(): UiObject {
        return findElementByContentDescription("androidTextView")
    }

    override fun promoCardRegisterButton(): UiObject {
        return findElementByRId("registerButton")
    }

    override fun promoCardDetailsButton(): UiObject {
        return findElementByRId("detailsButton")
    }
}