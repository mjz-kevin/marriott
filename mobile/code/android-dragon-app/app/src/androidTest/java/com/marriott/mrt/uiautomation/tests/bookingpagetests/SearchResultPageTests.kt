package com.marriott.mrt.uiautomation.tests.bookingpagetests

import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.bookingpagesimpl.SearchResultPageImpl
import com.marriott.mrt.uiautomation.pages.bookingpages.SearchResultPage
import org.junit.Assert
import org.junit.Test

class SearchResultPageTests : Flows() {


    @Test
    fun searchResultPageTest_loggedOutUser_element_verification() {
        accessHotelDetailPageStub()
        searchResultPageAccessAsSignedOutUser()
        val searchResultPage: SearchResultPage = SearchResultPageImpl()
        Assert.assertTrue(searchResultPage.resultCount().waitForExists(10000))

        // Top Section
        Assert.assertTrue(searchResultPage.searchedLocation().waitForExists(3000))
        Assert.assertTrue(searchResultPage.backButton().exists())
        Assert.assertTrue(searchResultPage.checkInDate().exists())
        Assert.assertTrue(searchResultPage.checkOutDate().exists())
        Assert.assertTrue(searchResultPage.guestAndRoomInfo().exists())
        Assert.assertTrue(searchResultPage.editButton().exists())

        // Search Result section
        Assert.assertTrue(searchResultPage.searchGrabBar().exists())
        Assert.assertTrue(searchResultPage.resultCount().exists())
        // Hotel Tile
        Assert.assertTrue(searchResultPage.hotelTileFavoriteButton(0).exists())
        Assert.assertTrue(searchResultPage.hotelTileLogo(0).exists())
        Assert.assertTrue(searchResultPage.hotelTileCarouselIndicator().exists())
        Assert.assertTrue(searchResultPage.hotelTileHotelName(0).exists())
        // TODO: update mocks to display hotel rate tile , issue with app making search call with geo Location
       // Assert.assertTrue(searchResultPage.hotelTileRate(0).exists())
        Assert.assertTrue(searchResultPage.hotelTileHotelRatingStarIcon(0).exists())
        Assert.assertTrue(searchResultPage.hotelTileHotelRating(0).exists())
        Assert.assertTrue(searchResultPage.hotelTileHotelRatingInfoButton(0).exists())

    }

    @Test
    fun searchResultPageTest_loggedOutUser_wishlistSheet() {
        accessHotelDetailPageStub()
        searchResultPageAccessAsSignedOutUser()
        val searchResultPage: SearchResultPage = SearchResultPageImpl()
        searchResultPage.hotelTileFavoriteButton(0).waitForExists(2000)
        searchResultPage.hotelTileFavoriteButton(0).click()
        Assert.assertTrue(searchResultPage.bottomSheetClose().waitForExists(2000))
        Assert.assertTrue(searchResultPage.bottomSheetTitle().text == ("收藏该酒店"))
        Assert.assertTrue(
                searchResultPage.bottomSheetSubTitle().text == ("登录或注册加入万豪旅享家，创建您的愿望清单，开始策划您的下次旅行。")
        )
        Assert.assertTrue(searchResultPage.bottomSheetJoinMarriottButton().exists())
        Assert.assertTrue(searchResultPage.bottomSheetSignInButton().exists())

    }
}
