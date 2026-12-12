package com.marriott.mrt.uiautomation.pageimpl

import androidx.test.uiautomator.UiObject
import com.marriott.mrt.uiautomation.helper.findElementByRId
import com.marriott.mrt.uiautomation.pages.PromotionDetailsPage

class PromotionDetailsPageImpl : PromotionDetailsPage {

    override fun backButton(): UiObject {
        return findElementByRId("backButton")
    }

    override fun shareButton(): UiObject {
        return findElementByRId("shareButton")
    }

    override fun pageTitle(): UiObject {
        return findElementByRId("pageTitle")
    }

    override fun promotionDescription(): UiObject {
        return findElementByRId("promoDescription")
    }

    override fun promotionImage(): UiObject {
        return findElementByRId("promoImage")
    }

    override fun registerButton(): UiObject {
        return findElementByRId("registerButton")
    }

}