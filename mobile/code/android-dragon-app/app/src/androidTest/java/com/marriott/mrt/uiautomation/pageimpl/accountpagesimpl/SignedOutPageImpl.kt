package com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl

import androidx.test.uiautomator.UiObject
import com.marriott.mrt.uiautomation.helper.findElementByRId
import com.marriott.mrt.uiautomation.pages.accountpages.SignedOutPage

class SignedOutPageImpl : SignedOutPage {

    override fun animationWindow(): UiObject {
        return findElementByRId("animationWindow")
    }
    override fun titleText(): UiObject {
        return findElementByRId("title")
    }

    override fun subTitleText(): UiObject {
        return findElementByRId("subTitle")
    }

    override fun signInButton(): UiObject {
        return findElementByRId("primaryButton")
    }

    override fun joinMarriottButton(): UiObject {
        return findElementByRId("textButton")
    }
}