package com.marriott.mrt.uiautomation.tests.preferencpagetests

import org.junit.Assert
import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.preferencepagesimpl.EarningAndRewardsPageImpl
import com.marriott.mrt.uiautomation.pageimpl.preferencepagesimpl.PreferencePageImpl
import com.marriott.mrt.uiautomation.pages.preferencepages.EarningAndRewardsPage
import com.marriott.mrt.uiautomation.pages.preferencepages.PreferencePage
import org.junit.Test

class EarningAndRewardsPageTests : Flows() {


    @Test
    fun earningAndRewards_elementVerification() {
        accessPlatinumUserAccountStub()
        preferencePageAccessAsSignedInUser(platinumUser, idPhrase1)
        val preference: PreferencePage = PreferencePageImpl()
        preference.earningAndRewards().waitForExists(2000)
        preference.earningAndRewards().click()

        val earningAndRewardsPage: EarningAndRewardsPage = EarningAndRewardsPageImpl()
        // Verify Page Elements
        Assert.assertTrue(earningAndRewardsPage.pageTitle().waitForExists(5000))
        Assert.assertTrue(earningAndRewardsPage.backButton().exists())
        Assert.assertTrue(earningAndRewardsPage.pointsRadioButton().exists())
        Assert.assertTrue(earningAndRewardsPage.milesRadioButton().exists())
        //
        earningAndRewardsPage.milesRadioButton().click()
        Assert.assertTrue(earningAndRewardsPage.airlinesPartnerDropDown().exists())
        Assert.assertTrue(earningAndRewardsPage.frequentFlyerDropDown().exists())
        Assert.assertTrue(earningAndRewardsPage.saveButton().exists())

    }
}