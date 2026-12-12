package com.marriott.mrt.uiautomation.tests.preferencpagetests

import org.junit.Assert
import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.preferencepagesimpl.FolioDeliveryPageImpl
import com.marriott.mrt.uiautomation.pageimpl.preferencepagesimpl.PreferencePageImpl
import com.marriott.mrt.uiautomation.pages.preferencepages.FolioDeliveryPage
import com.marriott.mrt.uiautomation.pages.preferencepages.PreferencePage
import org.junit.Test

class FolioDeliveryPageTests : Flows() {


    @Test
    fun folioDeliveryPage_elementVerification() {
        accessPlatinumUserAccountStub()
        preferencePageAccessAsSignedInUser(platinumUser, idPhrase1)
        val preference: PreferencePage = PreferencePageImpl()
        preference.folioDelivery().waitForExists(2000)
        stubGpcLookUpsByType("common-GpcLookupsByTypes.json",200)
        preference.folioDelivery().click()

        val folioDeliveryPage: FolioDeliveryPage = FolioDeliveryPageImpl()
        // Verify Page Elements
        Assert.assertTrue(folioDeliveryPage.pageTitle().waitForExists(5000))
        Assert.assertTrue(folioDeliveryPage.backButton().exists())
        Assert.assertTrue(
                folioDeliveryPage.pageSubTitle().text == ("请告知我们您愿意通过何种方式接收万豪账单。")
        )
        Assert.assertTrue(folioDeliveryPage.emailRadioButton().waitForExists(3000))
        Assert.assertTrue(folioDeliveryPage.printRadioButton().exists())
        Assert.assertTrue(folioDeliveryPage.saveButton().exists())

    }
}