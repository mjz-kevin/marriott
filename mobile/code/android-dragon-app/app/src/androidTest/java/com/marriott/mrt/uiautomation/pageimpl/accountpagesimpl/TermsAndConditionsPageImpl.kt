package com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl

import androidx.test.uiautomator.UiObject
import androidx.test.uiautomator.UiScrollable
import com.marriott.mrt.uiautomation.helper.findElementByRId
import com.marriott.mrt.uiautomation.helper.findScrollableElementByRId
import com.marriott.mrt.uiautomation.pages.accountpages.TermsAndConditionsPage

class TermsAndConditionsPageImpl : TermsAndConditionsPage {

    override fun closeButton(): UiObject {
        return findElementByRId("backButton")
    }

    override fun pageTitle(): UiObject {
        return findElementByRId("pageTitle")
    }

    override fun marriottTermsAndConditionsButton(): UiObject {
        return findElementByRId("marriottTermsAndConditions")
    }

    override fun otherTermsAndConditionsButton(): UiObject {
        return findElementByRId("otherTermsAndConditions")
    }

    override fun gotItButton(): UiObject {
        return findElementByRId("gotItThanksButton")
    }

    override fun paragraph1(): UiObject {
        return findElementByRId("para1Text")
    }

    override fun pageScroll(): UiScrollable {
        return findScrollableElementByRId("pageScroll")
    }
}
