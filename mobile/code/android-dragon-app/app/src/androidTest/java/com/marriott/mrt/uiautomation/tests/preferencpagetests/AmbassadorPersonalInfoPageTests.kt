package com.marriott.mrt.uiautomation.tests.preferencpagetests

import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.preferencepagesimpl.AmbassadorElitePreferencesPageImpl
import com.marriott.mrt.uiautomation.pageimpl.preferencepagesimpl.AmbassadorPersonalInfoPageImpl
import com.marriott.mrt.uiautomation.pageimpl.preferencepagesimpl.PreferencePageImpl
import com.marriott.mrt.uiautomation.pageimpl.preferencepagesimpl.SavePreferencePopUpPageImpl
import com.marriott.mrt.uiautomation.pages.preferencepages.AmbassadorElitePreferencesPage
import com.marriott.mrt.uiautomation.pages.preferencepages.AmbassadorPersonalInfoPage
import com.marriott.mrt.uiautomation.pages.preferencepages.PreferencePage
import com.marriott.mrt.uiautomation.pages.preferencepages.SavePreferencePopUpPage
import org.junit.Assert
import org.junit.Test

class AmbassadorPersonalInfoPageTests : Flows() {

    private val subTitle = "请介绍一些关于您和家人的情况，便于我们更好地提升您的体验。"

    @Test
    fun ambassadorPersonalInfoPage_elementVerification() {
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
        Assert.assertTrue(amPersonalInfo.pageSubtitle().text == (subTitle))
        Assert.assertTrue(amPersonalInfo.nameField().exists())
        Assert.assertTrue(amPersonalInfo.occupationDropDown().exists())
        Assert.assertTrue(amPersonalInfo.spouseNameField().exists())
        Assert.assertTrue(amPersonalInfo.additionalInfoLabel().exists())
        Assert.assertTrue(amPersonalInfo.childrenButton().exists())
        Assert.assertTrue(amPersonalInfo.petsButton().exists())
        Assert.assertTrue(amPersonalInfo.saveButton().exists())
        // Occupation Drop Down
        amPersonalInfo.occupationDropDown().click()
        Assert.assertTrue(amPersonalInfo.occupationDropDownItem("航空").waitForExists(2000))
        Assert.assertTrue(amPersonalInfo.occupationDropDownItem("金融与保险").exists())
        amPersonalInfo.occupationDropDownItem("金融与保险").click()
        // Save Preference Window
        amPersonalInfo.backButton().click()
        val savePreference: SavePreferencePopUpPage = SavePreferencePopUpPageImpl()
        Assert.assertTrue(savePreference.savePreferenceWindowTitle().waitForExists(2000))
        Assert.assertTrue(savePreference.savePreferenceWindowSubTitle().waitForExists(2000))
        Assert.assertTrue(savePreference.savePreferenceWindowExitButton().exists())
        Assert.assertTrue(savePreference.savePreferenceWindowSaveButton().exists())

    }
}