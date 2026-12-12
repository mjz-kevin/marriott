package com.marriott.mrt.uiautomation.pages.bookingpages

import androidx.test.uiautomator.UiObject
import androidx.test.uiautomator.UiScrollable

interface ReservationConfirmationPage {

    fun checkImage(): UiObject
    fun pageTitle(): UiObject
    fun confirmationMessageWithEmail(): UiObject
    fun hotelImage(): UiObject
    fun hotelName(): UiObject
    fun reservationDates(): UiObject
    fun reservationRoomAndGuestDetails(): UiObject
    fun reservationRoomType(): UiObject
    fun confirmationNumberLabel(): UiObject
    fun confirmationNumber(): UiObject
    fun confirmationCard1Image(): UiObject
    fun confirmationCard1Title(): UiObject
    fun confirmationCard2Image(): UiObject
    fun confirmationCard2Title(): UiObject
    fun confirmationCard3Image(): UiObject
    fun confirmationCard3Title(): UiObject
    fun feeSummaryLabel(): UiObject
    fun roomSingleDate(instance: Int): UiObject
    fun roomRatePerDate(instance: Int): UiObject
    fun travelAndConferenceFeeLabel(): UiObject
    fun totalTravelAndConvenienceFee(): UiObject
    fun taxesAndFeesLabel(): UiObject
    fun totalTaxesAndFeesValue(): UiObject
    fun summaryTotalChargeLabel(): UiObject
    fun summaryTotalCharges(): UiObject
    fun roomPreferenceAndAccessibilityLabel(): UiObject
    fun roomPreferenceAndAccessibilityType(text: String): UiObject
    fun roomPreferenceAndAccessibilityBulletPointText(): UiObject
    fun billingInformationLabel (): UiObject
    fun billingInfoCardImage (): UiObject
    fun billingInfoCardNumber (): UiObject
    fun billingInfoCardType (): UiObject
    fun rateDetailButton (): UiObject
    fun cancelOrModifyButton (): UiObject
    fun bookAnotherRoomButton (): UiObject
    fun technicalSupportLabel (): UiObject
    fun privacyCenterLink (): UiObject
    fun doneButton (): UiObject
    fun pageScroll (): UiScrollable


}