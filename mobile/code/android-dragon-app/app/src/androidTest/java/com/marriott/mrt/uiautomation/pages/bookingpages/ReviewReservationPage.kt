package com.marriott.mrt.uiautomation.pages.bookingpages

import androidx.test.uiautomator.UiObject
import androidx.test.uiautomator.UiScrollable

interface ReviewReservationPage {


    fun backButton(): UiObject
    fun pageTitle(): UiObject
    fun hotelImage(): UiObject
    fun hotelName(): UiObject
    fun stayInformationLabel(): UiObject
    fun stayInfoDateButton(): UiObject
    fun stayInfoGuestButton(): UiObject
    fun stayRoomDetailsButton(): UiObject
    fun summeryOfChargesLabel(): UiObject
    fun summeryChargesDate(instance: Int): UiObject
    fun summeryChargesPrice(instance: Int): UiObject
    fun summeryChargesTaxesAndFeesLabel(): UiObject
    fun summeryChargesTotalTaxes(): UiObject
    fun summeryChargesTotalLabel(): UiObject
    fun summeryChargesTotalValue(): UiObject
    fun rateDetailsLabel(): UiObject
    fun viewRoomRateDetailsButton(): UiObject
    fun additionalChargesLabel(): UiObject
    fun additionalChargesDetails(): UiObject
    fun noCardAvailableText(): UiObject
    fun paymentInformationLabel(): UiObject
    fun creditCardNumber(): UiObject
    fun paymentInformationCardNickName(): UiObject
    fun guestInformation(): UiObject
    fun guestName(): UiObject
    fun guestAddress(): UiObject
    fun guestEmail(): UiObject
    fun preferenceAndAccessibilityButton(): UiObject
    fun preferenceAndAccessibilityBulletText(): UiObject
    fun modifyingYourReservationLabel(): UiObject
    fun modifyingYourReservationDescription(): UiObject
    fun cancellationPolicyLabel(): UiObject
    fun cancellationPolicyDescription(): UiObject
    fun planYourStayLabel(): UiObject
    fun planYourStayDescription(): UiObject
    fun bookNowButton(): UiObject
    fun bookNowButtonText(): UiObject
    fun petPolicyButton(): UiObject
    fun pageScroll(): UiScrollable
    fun bottomSheetTitle(): UiObject
    fun bottomSheetCloseButton(): UiObject
    fun bottomSheetDescription(): UiObject

}