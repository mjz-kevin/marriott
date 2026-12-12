package com.marriott.mrt.uiautomation.tests.bookingpagetests

import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.bookingpagesimpl.RoomPreferenceAllSubPageImpl
import com.marriott.mrt.uiautomation.pageimpl.bookingpagesimpl.RoomPreferencePageImpl
import com.marriott.mrt.uiautomation.pages.bookingpages.RoomPreferenceAllSubPage
import com.marriott.mrt.uiautomation.pages.bookingpages.RoomPreferencePage
import org.junit.Assert
import org.junit.Test

class RoomLocationPageTests  : Flows() {

    @Test
    fun roomLocationPage_verification() {
        accessNewUserAccountStub()
        accessCartWithItemStub()
        roomPreferenceAccessAsSignedInUser(newUser, idPhrase1)
        val preference: RoomPreferencePage = RoomPreferencePageImpl()
        preference.roomLocationButton().waitForExists(2000)
        preference.roomLocationButton().click()
        // Verify Pillow Type Page
        val roomLocation: RoomPreferenceAllSubPage = RoomPreferenceAllSubPageImpl()
        roomLocation.pageTitle().waitForExists(5000)
        Assert.assertTrue(roomLocation.pageTitle().text == ("客房位置"))
        Assert.assertTrue(roomLocation.backButton().exists())
        Assert.assertTrue(roomLocation.radioButtonText("靠近电梯").exists())
        Assert.assertTrue(roomLocation.radioButtonText("低层").exists())
        Assert.assertTrue(roomLocation.radioButtonText("高层").exists())
        Assert.assertTrue(roomLocation.radioButtonText("无特别偏好").exists())

    }
}
