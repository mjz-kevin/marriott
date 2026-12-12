package com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl

import androidx.test.uiautomator.UiObject
import com.marriott.mrt.uiautomation.helper.findElementByRId
import com.marriott.mrt.uiautomation.pages.accountpages.MemberCardPage

class MemberCardPageImpl : MemberCardPage {

    override fun closeButton(): UiObject {
        return findElementByRId("closeButton")
    }

    override fun switchLanguageInfoText(): UiObject {
        return findElementByRId("switchLanguageInfo")
    }

    override fun marriottTextImage(): UiObject {
        return findElementByRId("marriottTextImage")
    }

    override fun memberName(): UiObject {
        return findElementByRId("memberName")
    }

    override fun eliteLevel(): UiObject {
        return findElementByRId("eliteLevel")
    }

    override fun accountNumber(): UiObject {
        return findElementByRId("accountNumber")
    }

    override fun hidePointsButton(): UiObject {
        return findElementByRId("hidePointsIcon")
    }

    override fun totalPoints(): UiObject {
        return findElementByRId("totalPoints")
    }

    override fun qrCode(): UiObject {
        return findElementByRId("qrCode")
    }

    override fun qrCodeInfo(): UiObject {
        return findElementByRId("qrCodeInfoText")
    }

    override fun programBenefitButton(): UiObject {
        return findElementByRId("programBenefitButton")
    }
}