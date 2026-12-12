package com.marriott.mrt.uiautomation.pageimpl.bookingpagesimpl

import androidx.test.uiautomator.UiObject
import com.marriott.mrt.uiautomation.helper.*
import com.marriott.mrt.uiautomation.pages.bookingpages.DestinationPage

class DestinationPageImpl : DestinationPage {

    private val locationPermissionSubTitle =
            "您目前主动请求的搜索附近酒店功能是基于您当前的位置信息提供的，请您同意我们获取您的位置信息以便为您提供该搜索功能。"

    override fun closeButton(): UiObject {
        return findElementByRId("close")
    }

    override fun pageTitle(): UiObject {
        return findElementByText("目的地")
    }

    override fun mapIcon(): UiObject {
        return findElementByRId("mapIcon")
    }

    override fun mapLabel(): UiObject {
        return findElementByText("地图")
    }

    override fun searchFieldHintText(): UiObject {
        return findElementByText("下次想去哪儿？")
    }

    override fun searchField(): UiObject {
        return findElementByRId("searchBarEditTextField")
    }

    override fun searchFieldSearchIcon(): UiObject {
        return findElementByRId("locationIcon")
    }

    override fun searchFieldClearIcon(): UiObject {
        return findElementByRId("clearFieldButton")
    }

    override fun infoIcon(): UiObject {
        return findElementByRId("infoIcon")
    }

    override fun locationNotAllowedLabel(): UiObject {
        return findElementByText("未开启定位权限")
    }

    override fun allowLocationButton(): UiObject {
        return findElementByRId("allowLocationAccessButton")
    }

    override fun recentSearchLabel(): UiObject {
        return findElementByText("最近搜索")
    }

    override fun recentSearchDeleteIcon(): UiObject {
        return findElementByRId("recentSearchDeleteIcon")
    }

    override fun recentSearchLocationName(): UiObject {
        return findElementByRId("recentSearchLocation")
    }

    override fun recentSearchStartDate(): UiObject {
        return findElementByRId("recentSearchStartDate")
    }

    override fun recentSearchEndDate(): UiObject {
        return findElementByRId("recentSearchEndDate")
    }

    override fun recentSearchRoomIcon(): UiObject {
        return findElementByRId("recentSearchRoomIcon")
    }

    override fun recentSearchNumberOfRooms(): UiObject {
        return findElementByRId("recentSearchNumberOfRooms")
    }

    override fun recentSearchGuestsIcon(): UiObject {
        return findElementByRId("recentSearchGuestsIcon")
    }

    override fun recentSearchNumberOfGuests(): UiObject {
        return findElementByRId("recentSearchNumberOfGuests")
    }

    override fun locationSuggestion(instance: Int): UiObject {
        return findElementByRIdAndInstance("locationSuggestion", instance)
    }

    override fun locationSuggestionIcon(instance: Int): UiObject {
        return findElementByRIdAndInstance("locationSuggestionLocationIcon", instance)
    }

    override fun locationPermissionWindowCloseButton(): UiObject {
        return findElementByResourceId("action_dialog_close_textview")
    }

    override fun locationPermissionWindowLocationImage(): UiObject {
        return findElementByResourceId("action_dialog_header_image_view")
    }

    override fun locationPermissionWindowTitle(): UiObject {
        return findElementByText("位置权限使用说明")
    }

    override fun locationPermissionWindowSubtitle(): UiObject {
        return findElementByText(locationPermissionSubTitle)
    }

    override fun locationPermissionWindowCTA(): UiObject {
        return findElementByResourceId("confirm_action_dialog_button")
    }
}