package com.marriott.mrt.uiautomation.pages.hoteldetailpages

import androidx.test.uiautomator.UiObject
import androidx.test.uiautomator.UiScrollable

interface HotelDetailsPage {

    fun backButton(): UiObject
    fun shareButton(): UiObject
    fun favoriteButton(): UiObject
    fun hotelLogo(): UiObject
    fun imageCount(): UiObject
    fun hotelName(): UiObject
    fun hotelRating(): UiObject
    fun hotelAddress(): UiObject
    fun planYourStayLabel(): UiObject
    fun planYourStayDescription(): UiObject
    fun navigationImage(): UiObject
    fun hotelPhone(): UiObject
    fun hotelMapView(): UiObject
    fun hotelRate(): UiObject
    fun hotelDescriptionExpandableText(): UiObject
    fun hotelDescriptionTextExpandCollapseButton(): UiObject
    fun galleryLabel(): UiObject
    fun galleryViewAllButton(): UiObject
    fun galleryViewImage(instance: Int): UiObject
    fun galleryViewText(text: String): UiObject
    fun keyAmenitiesLabel(): UiObject
    fun keyAmenitiesViewAllButton(): UiObject
    fun keyAmenitiesFeatureMobileKey(): UiObject
    fun keyAmenitiesFeaturePets(): UiObject
    fun keyAmenitiesFeaturePool(): UiObject
    fun exploreLabel(): UiObject
    fun attractionsButton(): UiObject
    fun fitnessButton(): UiObject
    fun houseKeepingButton(): UiObject
    fun parkingAndTransitButton(): UiObject
    fun accessibilityButton(): UiObject
    fun diningButton(): UiObject
    fun footerCTA(): UiObject
    fun pageScroll(): UiScrollable
    fun scrolledToolbarBackButton(): UiObject
    fun scrolledToolbarShareButton(): UiObject
    fun scrolledToolbarFavoriteButton(): UiObject
    fun scrolledToolbarHotelName(): UiObject
}