package com.marriott.mrt.uiautomation.tests.preferencpagetests

import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.preferencepagesimpl.AmbassadorElitePreferencesPageImpl
import com.marriott.mrt.uiautomation.pageimpl.preferencepagesimpl.AmbassadorExperiencesPageImpl
import com.marriott.mrt.uiautomation.pageimpl.preferencepagesimpl.AmbassadorPersonalInfoPageImpl
import com.marriott.mrt.uiautomation.pageimpl.preferencepagesimpl.AmbassadorServicePageImpl
import com.marriott.mrt.uiautomation.pageimpl.preferencepagesimpl.PreferencePageImpl
import com.marriott.mrt.uiautomation.pages.preferencepages.AmbassadorElitePreferencesPage
import com.marriott.mrt.uiautomation.pages.preferencepages.AmbassadorExperiencesPage
import com.marriott.mrt.uiautomation.pages.preferencepages.AmbassadorPersonalInfoPage
import com.marriott.mrt.uiautomation.pages.preferencepages.AmbassadorServicePage
import com.marriott.mrt.uiautomation.pages.preferencepages.PreferencePage
import org.junit.Assert
import org.junit.Test

class AmbassadorElitePreferencesPageTests : Flows() {

    @Test
    fun ambassadorElitePreferences_elementVerification() {
        accessAmbassadorUserAccountStub()
        preferencePageAccessAsSignedInUser(ambassadorUser, idPhrase2)
        val preference: PreferencePage = PreferencePageImpl()
        Assert.assertTrue(preference.ambassadorPreferences().waitForExists(5000))
        preference.ambassadorPreferences().click()
        val ambassadorPage: AmbassadorElitePreferencesPage = AmbassadorElitePreferencesPageImpl()
        ambassadorPage.closeBottomSheetIfExist()
        Assert.assertTrue(ambassadorPage.pageTitle().waitForExists(5000))
        Assert.assertTrue(ambassadorPage.pageDescriptions().exists())
        Assert.assertTrue(ambassadorPage.personalInfo().exists())
        Assert.assertTrue(ambassadorPage.ambassadorService().exists())
        Assert.assertTrue(ambassadorPage.experiences().exists())
    }

    @Test
    fun ambassadorElitePreferences_navigation() {
        accessAmbassadorUserAccountStub()
        preferencePageAccessAsSignedInUser(ambassadorUser, idPhrase2)
        val preference: PreferencePage = PreferencePageImpl()
        Assert.assertTrue(preference.ambassadorPreferences().waitForExists(5000))
        preference.ambassadorPreferences().click()
        val ambassadorPreferencesPage: AmbassadorElitePreferencesPage = AmbassadorElitePreferencesPageImpl()
        ambassadorPreferencesPage.closeBottomSheetIfExist()
        Assert.assertTrue(ambassadorPreferencesPage.pageTitle().waitForExists(5000))

        //Experience
        ambassadorPreferencesPage.experiences().click()
        val experiencesPage : AmbassadorExperiencesPage = AmbassadorExperiencesPageImpl()
        Assert.assertTrue(experiencesPage.pageTitle().waitForExists(5000))
        experiencesPage.backButton().click()
        Assert.assertTrue(ambassadorPreferencesPage.pageTitle().waitForExists(3000))

        //Ambassador Service
        ambassadorPreferencesPage.ambassadorService().click()
        val amService : AmbassadorServicePage = AmbassadorServicePageImpl()
        Assert.assertTrue(amService.pageTitle().waitForExists(5000))
        amService.backButton().click()
        Assert.assertTrue(ambassadorPreferencesPage.pageTitle().waitForExists(3000))

        // Personal Info
        ambassadorPreferencesPage.personalInfo().click()
        val amPersonalInfo : AmbassadorPersonalInfoPage = AmbassadorPersonalInfoPageImpl()
        Assert.assertTrue(amPersonalInfo.pageTitle().waitForExists(5000))

    }
}