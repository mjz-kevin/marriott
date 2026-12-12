package com.marriott.mrt.uiautomation.tests.preferencpagetests

import org.junit.Assert
import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.preferencepagesimpl.PreferencePageImpl
import com.marriott.mrt.uiautomation.pageimpl.preferencepagesimpl.RoomAndStayPageImpl
import com.marriott.mrt.uiautomation.pages.preferencepages.PreferencePage
import com.marriott.mrt.uiautomation.pages.preferencepages.RoomAndStayPage
import org.junit.Test

class RoomAndStayPageTests : Flows() {

    private val description =
            "请在下面分享您的住宿偏好。仅在有空房时预订才能保证无障碍客房。请选择无障碍房型，点击“保存偏好”查看空房情况。我们将竭尽全力满足您的额外偏好，但入住时可能无法保证。"

    @Test
    fun roomAndStayPage_elementVerification() {
        accessPlatinumUserAccountStub()
        preferencePageAccessAsSignedInUser(platinumUser, idPhrase1)
        val preference: PreferencePage = PreferencePageImpl()
        preference.roomAndStay().waitForExists(2000)
        preference.roomAndStay().click()

        val roomAndStay: RoomAndStayPage = RoomAndStayPageImpl()
        // Verify Page Elements
        Assert.assertTrue(roomAndStay.pageTitle().waitForExists(5000))
        Assert.assertTrue(roomAndStay.backButton().exists())
        Assert.assertTrue(
                roomAndStay.roomPreferenceDescription().text == (description)
        )
        Assert.assertTrue(roomAndStay.roomOptionsLabel().waitForExists(2000))
        Assert.assertTrue(roomAndStay.featherFreeRoomSwitch().exists())
        Assert.assertTrue(roomAndStay.accessibilityButton().exists())
        Assert.assertTrue(roomAndStay.roomLocationButton().exists())
        Assert.assertTrue(roomAndStay.roomTypeButton().exists())
        Assert.assertTrue(roomAndStay.otherPreferenceLabel().exists())
        roomAndStay.pageScroll().scrollToEnd(5)
        Assert.assertTrue(roomAndStay.extraTowelCheckBox().waitForExists(2000))
        Assert.assertTrue(roomAndStay.refrigeratorCheckBox().waitForExists(10000))
        Assert.assertTrue(roomAndStay.pillowTypeButton().exists())
        Assert.assertTrue(roomAndStay.saveButton().exists())

    }
}