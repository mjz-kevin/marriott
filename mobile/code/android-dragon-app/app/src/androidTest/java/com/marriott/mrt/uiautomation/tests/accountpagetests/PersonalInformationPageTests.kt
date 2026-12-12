package com.marriott.mrt.uiautomation.tests.accountpagetests

import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.PersonalInformationPageImpl
import com.marriott.mrt.uiautomation.pages.accountpages.PersonalInformationPage
import org.junit.Assert
import org.junit.Test

class PersonalInformationPageTests : Flows() {

    @Test
    fun personalInfoPage_elementVerification() {
        accessPlatinumUserAccountStub()
        personalInfoPageAccessAsSignedInUser(platinumUser, idPhrase1)

        // Verify the Page elements
        val personalInfo: PersonalInformationPage = PersonalInformationPageImpl()
        Assert.assertTrue(personalInfo.pageTitle().waitForExists(5000))
        Assert.assertTrue(personalInfo.backButton().exists())
        Assert.assertTrue(personalInfo.allFieldRequiredText().exists())
        Assert.assertTrue(personalInfo.customerCareNumberWithText().exists())
        Assert.assertTrue(personalInfo.nameLabel().exists())
        Assert.assertTrue(personalInfo.memberName().text == ("Yu Lilianna"))
        Assert.assertTrue(personalInfo.streetAddressLabel().exists())
        Assert.assertTrue(personalInfo.editableAddressField1().text == ("11 12TH STREET"))
        Assert.assertTrue(personalInfo.addressField2Hint().exists())
        Assert.assertTrue(personalInfo.cityLabel().exists())
        Assert.assertTrue(personalInfo.cityField().text == ("NEW YORK"))
        Assert.assertTrue(personalInfo.stateProvinceLabel().exists())
        Assert.assertTrue(personalInfo.stateDropDown().text == ("纽约州"))
        Assert.assertTrue(personalInfo.countryLabel().exists())
        Assert.assertTrue(personalInfo.countryDropDown().text == ("美国"))
        personalInfo.pageScroll().scrollIntoView(personalInfo.emailLabel())
        Assert.assertTrue(personalInfo.zipCodeLabel().waitForExists(1000))
        Assert.assertTrue(personalInfo.backButton().exists())
    }

}