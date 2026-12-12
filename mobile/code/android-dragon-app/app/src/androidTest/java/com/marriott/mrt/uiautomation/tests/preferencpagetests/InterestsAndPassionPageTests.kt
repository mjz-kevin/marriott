package com.marriott.mrt.uiautomation.tests.preferencpagetests

import org.junit.Assert
import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.preferencepagesimpl.InterestsAndPassionsPageImpl
import com.marriott.mrt.uiautomation.pageimpl.preferencepagesimpl.PreferencePageBottomSheetPageImpl
import com.marriott.mrt.uiautomation.pageimpl.preferencepagesimpl.PreferencePageImpl
import com.marriott.mrt.uiautomation.pages.preferencepages.InterestsAndPassionsPage
import com.marriott.mrt.uiautomation.pages.preferencepages.PreferencePage
import com.marriott.mrt.uiautomation.pages.preferencepages.PreferencePageBottomSheetPage
import org.junit.Test

class InterestsAndPassionPageTests : Flows() {


    @Test
    fun interestsPassionsPage_elementVerification() {
        accessPlatinumUserAccountStub()
        preferencePageAccessAsSignedInUser(platinumUser, idPhrase1)
        val preferenceBottomNav: PreferencePageBottomSheetPage = PreferencePageBottomSheetPageImpl()
        val preference: PreferencePage = PreferencePageImpl()
        preference.interestAndPassion().waitForExists(2000)
        stubGpcLookUpsByType("common-GpcLookupsByTypes.json",200)
        preference.interestAndPassion().click()

        val interestPassion: InterestsAndPassionsPage = InterestsAndPassionsPageImpl()
        preferenceBottomNav.closeNotificationIfExist()
        // Verify Page Elements
        Assert.assertTrue(interestPassion.pageTitle().waitForExists(2000))
        Assert.assertTrue(interestPassion.backButton().exists())
        Assert.assertTrue(interestPassion.pageSubTitle().exists())
        Assert.assertTrue(interestPassion.spaButton().exists())
        Assert.assertTrue(interestPassion.golfButton().exists())
        Assert.assertTrue(interestPassion.activitiesButton().exists())
        Assert.assertTrue(interestPassion.fitnessButton().exists())

    }
}