package com.marriott.mrt.uiautomation.tests.preferencpagetests

import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.preferencepagesimpl.AmbassadorElitePreferencesPageImpl
import com.marriott.mrt.uiautomation.pageimpl.preferencepagesimpl.AmbassadorExperiencesPageImpl
import com.marriott.mrt.uiautomation.pageimpl.preferencepagesimpl.PreferencePageImpl
import com.marriott.mrt.uiautomation.pages.preferencepages.AmbassadorElitePreferencesPage
import com.marriott.mrt.uiautomation.pages.preferencepages.AmbassadorExperiencesPage
import com.marriott.mrt.uiautomation.pages.preferencepages.PreferencePage
import org.junit.Assert
import org.junit.Test

class AmbassadorExperiencesPageTests : Flows() {

    @Test
    fun ambassadorExperiencePage_elementVerification() {
        accessAmbassadorUserAccountStub()
        preferencePageAccessAsSignedInUser(ambassadorUser, idPhrase2)
        val preference: PreferencePage = PreferencePageImpl()
        Assert.assertTrue(preference.ambassadorPreferences().waitForExists(5000))
        preference.ambassadorPreferences().click()
        val ambassadorPage: AmbassadorElitePreferencesPage = AmbassadorElitePreferencesPageImpl()
        ambassadorPage.closeBottomSheetIfExist()
        ambassadorPage.experiences().click()
        val amExperience: AmbassadorExperiencesPage = AmbassadorExperiencesPageImpl()
        // Verify the page elements
        Assert.assertTrue(amExperience.pageTitle().waitForExists(5000))
        Assert.assertTrue(amExperience.backButton().exists())
        Assert.assertTrue(amExperience.pageSubTitle().exists())
        // header Labels
        Assert.assertTrue(amExperience.sportsLabel().exists())
        Assert.assertTrue(amExperience.musicLabel().exists())
        Assert.assertTrue(amExperience.otherEventsLabel().exists())
        Assert.assertTrue(amExperience.pageSubTitle().exists())
        // Selectable buttons
        Assert.assertTrue(amExperience.selectableButton("棒球").exists())
        Assert.assertTrue(amExperience.selectableButton("古典舞").exists())
        Assert.assertTrue(amExperience.selectableButton("颁奖典礼").exists())

    }
}