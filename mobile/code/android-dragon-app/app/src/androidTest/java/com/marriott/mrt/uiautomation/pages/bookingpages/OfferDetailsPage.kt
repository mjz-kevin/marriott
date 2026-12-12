package com.marriott.mrt.uiautomation.pages.bookingpages

import androidx.test.uiautomator.UiObject

interface OfferDetailsPage {
    fun backButton(): UiObject
    fun shareButton(): UiObject
    fun offerTagImage(): UiObject
    fun offerTitle(): UiObject
    fun offerBeginsLabel(): UiObject
    fun offerBeginDate(): UiObject
    fun offerEndsLabel(): UiObject
    fun offerEndDate(): UiObject
    fun minimumStayLabel(): UiObject
    fun minimumStayValue(): UiObject
    fun offerDescriptionHeading(): UiObject
    fun offerDescriptionTeaser(): UiObject
    fun offerDescription(): UiObject
    fun termsAndConditionsButton(): UiObject
    fun searchButton(): UiObject
    fun termsConditionWindowTitle(): UiObject
    fun termsConditionWindowCloseButton(): UiObject
    fun termsConditionWindowDescriptionText(): UiObject


}