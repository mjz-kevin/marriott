package com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl

import androidx.test.uiautomator.UiObject
import androidx.test.uiautomator.UiScrollable
import com.marriott.mrt.uiautomation.helper.findElementByRId
import com.marriott.mrt.uiautomation.helper.findElementByRIdAndInstance
import com.marriott.mrt.uiautomation.helper.findElementByRIdAndText
import com.marriott.mrt.uiautomation.helper.findScrollableElementByRId
import com.marriott.mrt.uiautomation.pages.accountpages.MemberBenefitPage

class MemberBenefitPageImpl : MemberBenefitPage {

    override fun backButton(): UiObject {
        return findElementByRId("backButton")
    }

    override fun statusCardScroll(): UiScrollable {
        return findScrollableElementByRId("headerScroll").setAsHorizontalList()
    }

    override fun statusCardTitle(): UiObject {
        return findElementByRId("statusCardTitle")
    }

    override fun statusCardSubTitle(): UiObject {
        return findElementByRId("statusCardSubTitle")
    }

    override fun statusCardIcon(): UiObject {
        return findElementByRId("statusCardIcon")
    }

    override fun indicator(): UiObject {
        return findElementByRId("CarouselIndicator")
    }

    override fun benefitCard(): UiObject {
        return findElementByRId("benefitCard")
    }

    override fun benefitCardIcon(instance : Int): UiObject {
        return findElementByRIdAndInstance("benefitIcon",instance)
    }

    override fun benefitCardText(text : String): UiObject {
        return findElementByRIdAndText("benefitCardText",text)
    }

    override fun bottomSheetCloseButton(): UiObject {
        return findElementByRId("close")
    }

    override fun bottomSheetTopImage(): UiObject {
        return findElementByRId("bottomSheetImage")
    }

    override fun bottomSheetTitle(): UiObject {
        return findElementByRId("bottomSheetTitleText")
    }

    override fun bottomSheetSubTitle(): UiObject {
        return findElementByRId("bottomSheetSubTitleText")
    }

    override fun bottomSheetStatusLabel(status : String): UiObject {
        return findElementByRIdAndText("statusLabel",status)
    }

    override fun bottomSheetStatusBenefit(benefitText : String): UiObject {
        return findElementByRIdAndText("statusBenefit",benefitText)
    }

    override fun bottomSheetStatusRequiredDescription(): UiObject {
        return findElementByRId("statusRequired")
    }

    override fun pageScroll(): UiScrollable {
        return findScrollableElementByRId("pageScroll")
    }

}