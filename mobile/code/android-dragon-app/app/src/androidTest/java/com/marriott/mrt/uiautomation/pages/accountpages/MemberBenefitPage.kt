package com.marriott.mrt.uiautomation.pages.accountpages

import androidx.test.uiautomator.UiObject
import androidx.test.uiautomator.UiScrollable

interface MemberBenefitPage {

    fun backButton(): UiObject
    fun statusCardScroll(): UiScrollable
    fun statusCardTitle(): UiObject
    fun statusCardSubTitle(): UiObject
    fun statusCardIcon(): UiObject
    fun indicator(): UiObject
    fun benefitCard(): UiObject
    fun benefitCardIcon(instance : Int): UiObject
    fun benefitCardText(text : String): UiObject
    fun bottomSheetCloseButton(): UiObject
    fun bottomSheetTopImage(): UiObject
    fun bottomSheetTitle(): UiObject
    fun bottomSheetSubTitle(): UiObject
    fun bottomSheetStatusLabel(status : String): UiObject
    fun bottomSheetStatusBenefit(benefitText : String): UiObject
    fun bottomSheetStatusRequiredDescription(): UiObject
    fun pageScroll(): UiScrollable

}