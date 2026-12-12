package com.marriott.mrt.uiautomation.tests.preferencpagetests

import org.junit.Assert
import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.preferencepagesimpl.CommunicationPageImpl
import com.marriott.mrt.uiautomation.pageimpl.preferencepagesimpl.PreferencePageImpl
import com.marriott.mrt.uiautomation.pages.preferencepages.CommunicationPage
import com.marriott.mrt.uiautomation.pages.preferencepages.PreferencePage
import org.junit.Test

class CommunicationPageTests : Flows() {


    @Test
    fun communicationPage_elementVerification() {
        accessPlatinumUserAccountStub()
        preferencePageAccessAsSignedInUser(platinumUser, idPhrase1)
        val preference: PreferencePage = PreferencePageImpl()
        preference.communication().waitForExists(2000)
        preference.communication().click()

        val communicationPage: CommunicationPage = CommunicationPageImpl()
        // Verify Page Elements
        Assert.assertTrue(communicationPage.pageTitle().waitForExists(2000))
        Assert.assertTrue(communicationPage.backButton().exists())
        Thread.sleep(1000)
        Assert.assertTrue(communicationPage.accountTripNotificationLabel().waitForExists(2000))
        Assert.assertTrue(communicationPage.accountTripNotificationDescription().exists())
        Assert.assertTrue(communicationPage.smsTextSwitch1().exists())
        Assert.assertTrue(communicationPage.pushNotificationSwitch1().exists())
        Assert.assertTrue(communicationPage.groupOfferMarketingNotificationDescription().exists())
        Assert.assertTrue(communicationPage.pushNotificationSwitch1().exists())
        Assert.assertTrue(communicationPage.emailSwitch().exists())
        Assert.assertTrue(communicationPage.smsTextSwitch2().exists())
        Assert.assertTrue(communicationPage.postalMailSwitch().exists())
        communicationPage.pageScroll().scrollToEnd(4)
        Assert.assertTrue(communicationPage.pushNotificationSwitch2().exists())
        Assert.assertTrue(communicationPage.shareOpinionSwitch().exists())
        Assert.assertTrue(communicationPage.shareOpinionDescription().exists())
        Assert.assertTrue(communicationPage.pushNotificationSwitch1().exists())
        Assert.assertTrue(communicationPage.personalizedStayExperienceSwitch().exists())
        Assert.assertTrue(communicationPage.personalizedStayExperienceSwitchDescription().exists())
        Assert.assertTrue(communicationPage.languagePreferenceLabel().exists())
        Assert.assertTrue(communicationPage.languageSelectionButton().exists())
        Assert.assertTrue(communicationPage.languagePreferenceDescription().exists())

    }
}