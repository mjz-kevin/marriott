package com.marriott.mrt.uiautomation.pageimpl.hoteldetailpageimpl

import androidx.test.uiautomator.UiObject
import androidx.test.uiautomator.UiScrollable
import com.marriott.mrt.uiautomation.helper.findElementByRId
import com.marriott.mrt.uiautomation.helper.findElementByRIdAndInstance
import com.marriott.mrt.uiautomation.helper.findElementByRIdAndText
import com.marriott.mrt.uiautomation.helper.findElementByResourceId
import com.marriott.mrt.uiautomation.helper.findElementByText
import com.marriott.mrt.uiautomation.helper.findScrollableElementByRId
import com.marriott.mrt.uiautomation.pages.hoteldetailpages.HotelDetailsPage

class HotelDetailsPageImpl : HotelDetailsPage {

    override fun backButton(): UiObject {
        return findElementByRId("backButton")
    }

    override fun shareButton(): UiObject {
        return findElementByRId("shareButton")
    }

    override fun favoriteButton(): UiObject {
        return findElementByRId("favoriteButton")
    }

    override fun hotelLogo(): UiObject {
        return findElementByRId("hotelNameLogo")
    }

    override fun imageCount(): UiObject {
        return findElementByRId("imageCounter")
    }

    override fun hotelName(): UiObject {
        return findElementByRId("hotelName")
    }

    override fun hotelRating(): UiObject {
        return findElementByRId("rating")
    }

    override fun hotelAddress(): UiObject {
        return findElementByRId("hotelAddress")
    }

    override fun planYourStayLabel(): UiObject {
        return findElementByRIdAndText("hotelDetailFeatureInfoLabel", "提前计划您的住宿")
    }

    override fun planYourStayDescription(): UiObject {
        return findElementByRIdAndText("hotelAddress", "了解更多有关抵达后您即将尊享的体贴服务和精彩体验。")
    }

    override fun navigationImage(): UiObject {
        return findElementByRId("directionButton")
    }

    override fun hotelPhone(): UiObject {
        return findElementByRId("hotelPhoneNumber")
    }

    override fun hotelMapView(): UiObject {
        return findElementByRId("mapView")
    }

    override fun hotelRate(): UiObject {
        return findElementByRId("roomRate")
    }

    override fun hotelDescriptionExpandableText(): UiObject {
        return findElementByRId("expandableText")
    }

    override fun hotelDescriptionTextExpandCollapseButton(): UiObject {
        return findElementByRId("expandCollapseTextIcon")
    }

    override fun galleryLabel(): UiObject {
        return findElementByText("画廊")
    }

    override fun galleryViewAllButton(): UiObject {
        return findElementByResourceId("header_view_all_text_view")
    }

    override fun galleryViewImage(instance: Int): UiObject {
        return findElementByRIdAndInstance("galleryDynamicImage", instance)
    }

    override fun galleryViewText(text: String): UiObject {
        return findElementByRIdAndText("galleryDynamicImage", text)
    }

    override fun keyAmenitiesLabel(): UiObject {
        return findElementByText("主要设施")
    }

    override fun keyAmenitiesViewAllButton(): UiObject {
        return findElementByRId("viewAllButton")
    }

    override fun keyAmenitiesFeatureMobileKey(): UiObject {
        return findElementByText("手机房卡")
    }

    override fun keyAmenitiesFeaturePets(): UiObject {
        return findElementByText("允许携带宠物")
    }

    override fun keyAmenitiesFeaturePool(): UiObject {
        return findElementByText("泳池")
    }

    override fun exploreLabel(): UiObject {
        return findElementByText("探索")
    }

    override fun diningButton(): UiObject {
        return findElementByRIdAndText("hotelDetailsCardTitle", "餐饮")
    }

    override fun attractionsButton(): UiObject {
        return findElementByRIdAndText("hotelDetailsCardTitle", "风景名胜")
    }

    override fun fitnessButton(): UiObject {
        return findElementByRIdAndText("hotelDetailsCardTitle", "健身")
    }

    override fun houseKeepingButton(): UiObject {
        return findElementByRIdAndText("hotelDetailsCardTitle", "客房服务")
    }

    override fun parkingAndTransitButton(): UiObject {
        return findElementByRIdAndText("hotelDetailFeatureInfoLabel", "停车与交通")
    }

    override fun accessibilityButton(): UiObject {
        return findElementByRIdAndText("hotelDetailFeatureInfoLabel", "无障碍")
    }

    override fun footerCTA(): UiObject {
        return findElementByRId("HotelDetailFooterCTA")
    }

    override fun pageScroll(): UiScrollable {
        return findScrollableElementByRId("HotelDetailPageScroll").setAsVerticalList()

    }

    override fun scrolledToolbarBackButton(): UiObject {
        return findElementByRId("scrolledToolBarBackButton")
    }

    override fun scrolledToolbarShareButton(): UiObject {
        return findElementByRId("scrolledToolBarShareButton")
    }

    override fun scrolledToolbarFavoriteButton(): UiObject {
        return findElementByRId("scrolledToolBarFavoriteButton")
    }

    override fun scrolledToolbarHotelName(): UiObject {
        return findElementByRId("scrolledToolBarHotelName")
    }
}