package com.marriott.mrt.uiautomation.tests.bookingpagetests

import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.bookingpagesimpl.RoomPreferenceAllSubPageImpl
import com.marriott.mrt.uiautomation.pageimpl.bookingpagesimpl.RoomPreferencePageImpl
import com.marriott.mrt.uiautomation.pages.bookingpages.RoomPreferenceAllSubPage
import com.marriott.mrt.uiautomation.pages.bookingpages.RoomPreferencePage
import org.junit.Assert
import org.junit.Test

class PillowTypePageTests : Flows() {

    @Test
    fun pillowTypePage_verification() {
        accessNewUserAccountStub()
        accessCartWithItemStub()
        roomPreferenceAccessAsSignedInUser(newUser, idPhrase1)
        val preference: RoomPreferencePage = RoomPreferencePageImpl()
        preference.pageTitle().waitForExists(5000)
        preference.pageScroll().scrollToEnd(5)
        preference.pillowTypeButton().waitForExists(2000)
        Thread.sleep(1000)
        preference.pillowTypeButton().click()
        // Verify Pillow Type Page
        val pillowTypePage: RoomPreferenceAllSubPage = RoomPreferenceAllSubPageImpl()
        pillowTypePage.pageTitle().waitForExists(5000)
        Assert.assertTrue(pillowTypePage.pageTitle().text == ("枕头类型"))
        Assert.assertTrue(pillowTypePage.backButton().exists())
        Assert.assertTrue(pillowTypePage.radioButtonText("已申请额外的羽绒枕").exists())
        Assert.assertTrue(pillowTypePage.radioButtonText("已申请太空枕").exists())
        Assert.assertTrue(pillowTypePage.radioButtonText("已申请额外的太空枕").exists())
        Assert.assertTrue(pillowTypePage.radioButtonText("无特别偏好").exists())

    }
}
