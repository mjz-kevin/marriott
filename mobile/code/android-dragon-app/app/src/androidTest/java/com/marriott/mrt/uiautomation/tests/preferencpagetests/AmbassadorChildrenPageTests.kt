package com.marriott.mrt.uiautomation.tests.preferencpagetests

import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.preferencepagesimpl.AmbassadorChildrenPageImpl
import com.marriott.mrt.uiautomation.pageimpl.preferencepagesimpl.AmbassadorElitePreferencesPageImpl
import com.marriott.mrt.uiautomation.pageimpl.preferencepagesimpl.AmbassadorPersonalInfoPageImpl
import com.marriott.mrt.uiautomation.pageimpl.preferencepagesimpl.PreferencePageImpl
import com.marriott.mrt.uiautomation.pages.preferencepages.AmbassadorChildrenPage
import com.marriott.mrt.uiautomation.pages.preferencepages.AmbassadorElitePreferencesPage
import com.marriott.mrt.uiautomation.pages.preferencepages.AmbassadorPersonalInfoPage
import com.marriott.mrt.uiautomation.pages.preferencepages.PreferencePage
import org.junit.Assert
import org.junit.Test

class AmbassadorChildrenPageTests : Flows() {

    private val description = "我们尊重您的隐私，且只会将信息用于更好地为您和家人提供帮助。"

    @Test
    fun ambassadorChildrenPage_elementVerification() {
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
        amPersonalInfo.childrenButton().click()

        // Verify page elements
        val amChildren: AmbassadorChildrenPage = AmbassadorChildrenPageImpl()
        amChildren.pageTitle().waitForExists(2000)
        Assert.assertTrue(amChildren.pageTitle().text == ("儿童"))
        Assert.assertTrue(amChildren.pageDescriptions().text == (description))
        Assert.assertTrue(amChildren.childNameField(0).exists())
        Assert.assertTrue(amChildren.saveButton().exists())

    }
}