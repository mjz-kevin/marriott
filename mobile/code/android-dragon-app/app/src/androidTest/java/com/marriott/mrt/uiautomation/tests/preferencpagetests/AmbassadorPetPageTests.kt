package com.marriott.mrt.uiautomation.tests.preferencpagetests

import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.preferencepagesimpl.AmbassadorElitePreferencesPageImpl
import com.marriott.mrt.uiautomation.pageimpl.preferencepagesimpl.AmbassadorPersonalInfoPageImpl
import com.marriott.mrt.uiautomation.pageimpl.preferencepagesimpl.AmbassadorPetPageImpl
import com.marriott.mrt.uiautomation.pageimpl.preferencepagesimpl.PreferencePageImpl
import com.marriott.mrt.uiautomation.pages.preferencepages.AmbassadorElitePreferencesPage
import com.marriott.mrt.uiautomation.pages.preferencepages.AmbassadorPersonalInfoPage
import com.marriott.mrt.uiautomation.pages.preferencepages.AmbassadorPetPage
import com.marriott.mrt.uiautomation.pages.preferencepages.PreferencePage
import org.junit.Assert
import org.junit.Test

class AmbassadorPetPageTests : Flows() {

    private val description = "请介绍一下您的宠物"

    @Test
    fun ambassadorPetPage_elementVerification() {
        accessAmbassadorUserAccountStub()
        preferencePageAccessAsSignedInUser(ambassadorUser, idPhrase2)
        val preference: PreferencePage = PreferencePageImpl()
        Assert.assertTrue(preference.ambassadorPreferences().waitForExists(5000))
        preference.ambassadorPreferences().click()
        val ambassadorPage: AmbassadorElitePreferencesPage = AmbassadorElitePreferencesPageImpl()
        ambassadorPage.closeBottomSheetIfExist()
        ambassadorPage.personalInfo().click()
        val amPersonalInfo: AmbassadorPersonalInfoPage = AmbassadorPersonalInfoPageImpl()
        Assert.assertTrue(amPersonalInfo.pageTitle().waitForExists(5000))
        amPersonalInfo.petsButton().click()

        // Verify page elements
        val amPets: AmbassadorPetPage = AmbassadorPetPageImpl()
        amPets.pageTitle().waitForExists(2000)
        Assert.assertTrue(amPets.pageTitle().text == ("宠物"))
        Assert.assertTrue(amPets.pageDescriptions().text == (description))
        Assert.assertTrue(amPets.petNameField(0).exists())
        Assert.assertTrue(amPets.petTypeField(0).exists())
        Assert.assertTrue(amPets.petTravelInfoField(0).exists())
        Assert.assertTrue(amPets.saveButton().exists())

    }
}