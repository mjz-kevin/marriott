package com.marriott.mrt.uiautomation.pages.accountpages

import androidx.test.uiautomator.UiObject
import androidx.test.uiautomator.UiScrollable

interface HotelBillPage {
    fun backButton(): UiObject
    fun shareButton(): UiObject
    fun hotelName(): UiObject
    fun pageTitle(): UiObject
    fun addressLabel(): UiObject
    fun hotelAddress(): UiObject
    fun hotelPhoneNumber(): UiObject
    fun directionIcon(): UiObject
    fun guestInformationLabel(): UiObject
    fun guestAddress(): UiObject
    fun checkInLabel(): UiObject
    fun checkInDate(): UiObject
    fun checkOutLabel(): UiObject
    fun checkOutDate(): UiObject
    fun roomNumberLabel(): UiObject
    fun roomNumberValue(): UiObject
    fun guestNumberLabel(): UiObject
    fun guestNumberValue(): UiObject
    fun memberNumberLabel(): UiObject
    fun memberNumberValue(text: String): UiObject
    fun groupNumberLabel(): UiObject
    fun groupNumberValue(text: String): UiObject
    fun chargesCreditCardLabel(): UiObject
    fun dropDownText(): UiObject
    fun dropDownIcon(): UiObject
    fun totalChargesLabel(): UiObject
    fun totalChargesValue(): UiObject
    fun totalBalanceLabel(): UiObject
    fun totalBalanceValue(): UiObject
    fun authenticityOfHotelBillLabel(): UiObject
    fun authenticityOfHotelBillDescription(): UiObject
    fun privacyLabel(): UiObject
    fun privacyDescriptionTextLink(): UiObject
    fun marriottBonusPointsLabel(): UiObject
    fun marriottBonusPointsDescription(): UiObject
    fun questionAboutBillLabel(): UiObject
    fun contactHotelDirectlyLink(): UiObject
    fun pageScroll(): UiScrollable

}