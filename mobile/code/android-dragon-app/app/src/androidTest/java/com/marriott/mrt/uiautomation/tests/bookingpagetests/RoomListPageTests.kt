package com.marriott.mrt.uiautomation.tests.bookingpagetests

import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.bookingpagesimpl.RoomListPageImpl
import com.marriott.mrt.uiautomation.pages.bookingpages.RoomListPage
import org.junit.Assert
import org.junit.Test

class RoomListPageTests : Flows() {


    @Test
    fun roomList_pageVerification() {
        accessNewUserAccountStub()
        accessCartWithItemStub()
        roomListPageAccessAsSignedInUser(newUser, idPhrase1)
        val roomListPage: RoomListPage = RoomListPageImpl()
        // Verify elements - Top
        Assert.assertTrue(roomListPage.hotelLogo().waitForExists(4000))
        Assert.assertTrue(roomListPage.backButton().exists())
        Assert.assertTrue(roomListPage.hotelName().exists())
        Assert.assertTrue(roomListPage.hotelDetailsButton().exists())
        Assert.assertTrue(roomListPage.selectedDateButton().exists())
        Assert.assertTrue(roomListPage.roomAndGuestButton().exists())
        Assert.assertTrue(roomListPage.usePointsButton().exists())
        Assert.assertTrue(roomListPage.specialRateButton().exists())

        // Room Tile
        roomListPage.roomTileRoomName(0).dragTo(roomListPage.backButton(), 3)
        roomListPage.roomTileViewRatesButton(0).waitForExists(1000)
        Assert.assertTrue(roomListPage.roomTileImageGalley(0).exists())
        Assert.assertTrue(roomListPage.roomTileRoomDetailsButton(0).exists())
        Assert.assertTrue(roomListPage.roomTileRoomRate(0).exists())
        Assert.assertTrue(roomListPage.roomTileCurrencyPerNightLabel(0).exists())
        Assert.assertTrue(roomListPage.roomTileViewRatesButton(0).exists())

    }
}