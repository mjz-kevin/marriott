package com.marriott.mrt.uiautomation.pages.bookingpages

import androidx.test.uiautomator.UiObject
import androidx.test.uiautomator.UiScrollable

interface RateListPage {
    fun backButton(): UiObject
    fun carouselIndicator(): UiObject
    fun imageGalleryImageButton(): UiObject
    fun imageGalleryImageCount(): UiObject
    fun roomType(): UiObject
    fun roomDetailsButton(): UiObject
    fun includeTaxesLabel(): UiObject
    fun includeTaxesAndFeesToggle(): UiObject
    fun rateCardTitle(instance: Int): UiObject
    fun rateCardRoomRate(instance: Int): UiObject
    fun rateCardCurrencyPerNightLabel(instance: Int): UiObject
    fun rateCardTaxesAndFeeLabel(instance: Int): UiObject
    fun rateCardCancellationLabel(instance: Int): UiObject
    fun rateCardRateDescriptionLabel(instance: Int): UiObject
    fun rateDetailsButton(instance: Int): UiObject
    fun rateDetailsIcon(instance: Int): UiObject
    fun selectButton(instance :Int): UiObject
    fun rateSectionExpandButton():UiObject
    fun rateSectionExpandPlusIcon(): UiObject
    fun bestRateGuaranteedTitle():UiObject
    fun bestRateGuaranteedSubTitle():UiObject
    fun bestRateGuaranteedIcon():UiObject
    fun pageScroll(): UiScrollable
    fun bottomSheetCloseButton():UiObject
    fun bottomSheetTitle():UiObject
    fun bottomSheetSubTitle():UiObject
    fun bottomSheetJoinMarriottButton():UiObject
    fun bottomSheetSignInButton(): UiObject


}