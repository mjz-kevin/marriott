package com.marriott.mrt.uiautomation.pages.discoverpages

import androidx.test.uiautomator.UiObject
import androidx.test.uiautomator.UiScrollable

interface DiscoverPage {
    fun pageTitle(): UiObject
    fun inspirationTab(): UiObject
    fun brandsTab(): UiObject
    fun todayInspirationButton(): UiObject
    fun inspirationCardTitle(instance: Int): UiObject
    fun inspirationCardSubTitle(instance: Int): UiObject

    fun destinationSectionTitle(): UiObject
    fun destinationSectionViewSwitch(): UiObject
    fun destinationCardTitle(instance: Int): UiObject
    fun destinationCardSubTitle(instance: Int): UiObject
    fun pageScroll(): UiScrollable

    fun learnAboutBrandsLabel(): UiObject
    fun brandsPageDescription(): UiObject
    fun brandSectionTypeLabel(text: String): UiObject
    fun findBrandNearByButton(): UiObject
    fun brandCarouselLogo(): UiObject

    fun brandCardHotelName(): UiObject
    fun brandCardKnowTheBrandButton(): UiObject
    fun brandCardDescription(): UiObject
    fun brandCardExploreBrandButton(): UiObject

    fun bottomSheetCloseButton(): UiObject
    fun bottomSheetCtaButton(): UiObject
    fun bottomSheetImage(): UiObject
    fun bottomSheetTitle(): UiObject
    fun bottomSheetDescription(): UiObject
    fun systemDialog(text: String): UiObject

}