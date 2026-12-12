package com.marriott.mrt.uiautomation.tests.bookingpagetests

import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.bookingpagesimpl.RoomPreferenceAllSubPageImpl
import com.marriott.mrt.uiautomation.pageimpl.bookingpagesimpl.RoomPreferencePageImpl
import com.marriott.mrt.uiautomation.pages.bookingpages.RoomPreferenceAllSubPage
import com.marriott.mrt.uiautomation.pages.bookingpages.RoomPreferencePage
import org.junit.Assert
import org.junit.Test

class AccessibilityPageTests : Flows() {

    @Test
    fun accessibilityPage_verification() {
        accessNewUserAccountStub()
        accessCartWithItemStub()

        roomPreferenceAccessAsSignedInUser(newUser, idPhrase1)
        val preference: RoomPreferencePage = RoomPreferencePageImpl()
        preference.pageTitle().waitForExists(5000)
        preference.accessibilityButton().click()

        // Verify Accessibility Page
        val accessibilityPage: RoomPreferenceAllSubPage = RoomPreferenceAllSubPageImpl()
        accessibilityPage.pageTitle().waitForExists(5000)
        Assert.assertTrue(accessibilityPage.pageTitle().text == ("无障碍设施"))
        Assert.assertTrue(accessibilityPage.backButton().exists())
        Assert.assertTrue(accessibilityPage.radioButtonText("听力无障碍客房").exists())
        Assert.assertTrue(
                accessibilityPage.radioButtonText("带浴缸的无障碍客房").exists()
        )
        Assert.assertTrue(
                accessibilityPage.radioButtonText("带轮椅淋浴间的无障碍客房")
                        .exists()
        )
        Assert.assertTrue(accessibilityPage.radioButtonText("无特别偏好").exists())

    }
}
