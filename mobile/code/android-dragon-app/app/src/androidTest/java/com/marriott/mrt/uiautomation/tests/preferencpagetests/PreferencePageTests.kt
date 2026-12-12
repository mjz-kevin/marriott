package com.marriott.mrt.uiautomation.tests.preferencpagetests

import org.junit.Assert
import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.preferencepagesimpl.PreferencePageImpl
import com.marriott.mrt.uiautomation.pages.preferencepages.PreferencePage
import org.junit.Test

class PreferencePageTests : Flows() {


    @Test
    fun preferencesPage_elementVerification() {
        accessPlatinumUserAccountStub()
        preferencePageAccessAsSignedInUser(platinumUser, idPhrase1)
        val preference: PreferencePage = PreferencePageImpl()
        Assert.assertTrue(preference.pageTitle().waitForExists(2000))
        Assert.assertTrue(preference.backButton().exists())
        Assert.assertTrue(preference.interestAndPassion().exists())
        Assert.assertTrue(preference.foodAndBeverage().exists())
        Assert.assertTrue(preference.roomAndStay().exists())
        Assert.assertTrue(preference.earningAndRewards().exists())
        Assert.assertTrue(preference.communication().exists())
        Assert.assertTrue(preference.folioDelivery().exists())

    }
    @Test
    fun preferencesPage_ambassador_elementVerification() {
        accessAmbassadorUserAccountStub()
        preferencePageAccessAsSignedInUser(ambassadorUser, idPhrase2)
        val preference: PreferencePage = PreferencePageImpl()
        Assert.assertTrue(preference.pageTitle().waitForExists(2000))
        Assert.assertTrue(preference.backButton().exists())
        Assert.assertTrue(preference.interestAndPassion().exists())
        Assert.assertTrue(preference.foodAndBeverage().exists())
        Assert.assertTrue(preference.roomAndStay().exists())
        Assert.assertTrue(preference.earningAndRewards().exists())
        Assert.assertTrue(preference.communication().exists())
        Assert.assertTrue(preference.folioDelivery().exists())
        Assert.assertTrue(preference.ambassadorPreferences().exists())

    }
}