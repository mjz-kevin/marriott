package com.marriott.mrt.uiautomation.tests.signinpagetests

import androidx.test.espresso.Espresso
import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.EnableNotificationPageImpl
import com.marriott.mrt.uiautomation.pageimpl.OnboardingPageImpl
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.ConfirmYourIdentityPageImpl
import com.marriott.mrt.uiautomation.pageimpl.signinpagesimpl.JoinMarriottBonvoyPageImpl
import com.marriott.mrt.uiautomation.pages.EnableNotificationPage
import com.marriott.mrt.uiautomation.pages.OnboardingPage
import com.marriott.mrt.uiautomation.pages.accountpages.ConfirmYourIdentityPage
import com.marriott.mrt.uiautomation.pages.signinpages.JoinMarriottBonvoyPage
import org.junit.Assert.*
import org.junit.Test

class JoinInPageTests : Flows() {

    @Test
    fun joinIn_errors() {
        stubGetLookupsCountryDialingCodeTypes("common-lookupsCountryDialingCodeTypes.json", 200)
        stubGetLookupsLanguageTypes("common-lookupsLanguageTypes.json", 200)
        val onboardingPage: OnboardingPage = OnboardingPageImpl()
        onboardingPage.clickAgreeConsentIfDisplayed()
        onboardingPage.joinNowBtn().waitForExists(15000)
        onboardingPage.joinNowBtn().click()
        val joinInPage: JoinMarriottBonvoyPage = JoinMarriottBonvoyPageImpl()

        // Verify Join in page elements
        assertTrue(joinInPage.pageTitle().waitForExists(5000))
        joinInPage.joinButton().click()
        assertTrue(joinInPage.fieldError("请输入姓氏").exists())
        assertTrue(joinInPage.fieldError("请输入名字").exists())
        assertTrue(joinInPage.fieldError("请输入 11 位数字的电话号码").waitForExists(9000))
        Thread.sleep(3000)
        joinInPage.pageScroll().swipeUp(1)
        joinInPage.pageScroll().scrollIntoView(joinInPage.fieldError("两次输入的密码不一致"))
        assertTrue(joinInPage.fieldError("两次输入的密码不一致").waitForExists(1000))
        Espresso.closeSoftKeyboard()
        // Fill the fields with existing account error same email and generate error
        joinInPage.pageScroll().scrollToBeginning(4)
        joinInPage.firstNameField().setText("John")
        joinInPage.lastNameField().setText("Rambo")
        joinInPage.phoneNumberField().setText("18818209198")
        joinInPage.emailField().setText("johnRambo@mailinator.com")
        joinInPage.passwordField().setText("Password123")
        joinInPage.confirmPasswordField().setText("Password123")
        joinInPage.pageScroll().scrollToEnd(4)
        Thread.sleep(1000)
        joinInPage.consentCheckBox1().click()
        // Duplicate email error
        stubGeneratedAccountOneTimePassword("common-GeneratedAccountOneTimePassDuplicateAccount.json", 200)
        joinInPage.joinButton().click()
        assertTrue(joinInPage.fieldError("您提交的电子邮箱地址已被另一个账户占用。请使用其他电子邮箱地址。").waitForExists(3000))

    }


    @Test
    fun joinIn_emptyPageVerification() {
        val onboardingPage: OnboardingPage = OnboardingPageImpl()
        onboardingPage.clickAgreeConsentIfDisplayed()
        onboardingPage.joinNowBtn().waitForExists(15000)
        onboardingPage.joinNowBtn().click()
        val joinInPage: JoinMarriottBonvoyPage = JoinMarriottBonvoyPageImpl()
        // Verify Join in page elements
        assertTrue(joinInPage.pageTitle().waitForExists(5000))
        assertTrue(joinInPage.closeButton().exists())
        assertTrue(joinInPage.fieldRequirementInstruction().exists())
        assertTrue(joinInPage.firstNameField().exists())
        assertTrue(joinInPage.lastNameField().exists())
        assertTrue(joinInPage.countyRegionLabel().exists())
        assertTrue(joinInPage.countyRegionDropDown().exists())
        assertTrue(joinInPage.phoneCountryCodeField().exists())
        assertTrue(joinInPage.phoneNumberField().exists())
        assertTrue(joinInPage.emailField().exists())
        assertTrue(joinInPage.passwordField().exists())
        assertTrue(joinInPage.confirmPasswordField().waitForExists(4000))
        joinInPage.pageScroll().scrollToEnd(4)
        Thread.sleep(1000)
        assertTrue(joinInPage.enableBiometricsToggle().waitForExists(2000))
        // Consent and Policy Section
        assertTrue(joinInPage.accountUpdateMembershipInfoLabel().exists())
        assertTrue(joinInPage.consentCheckBox1Description().exists())
        assertTrue(joinInPage.consentCheckBox1().exists())
        assertTrue(joinInPage.consentCheckBox2Description().exists())
        assertTrue(joinInPage.consentCheckBox2().exists())
        assertTrue(joinInPage.marriottPolicyLabel().exists())
        assertTrue(joinInPage.toContinueReadAndAgreeLabel().exists())
        assertTrue(joinInPage.consentCheckBox3Description().exists())
        assertTrue(joinInPage.consentCheckBox3().exists())
        assertTrue(joinInPage.consentCheckBox4Description().exists())
        assertTrue(joinInPage.consentCheckBox4().exists())
        assertTrue(joinInPage.consentCheckBox5Description().exists())
        assertTrue(joinInPage.consentCheckBox5().exists())
        assertTrue(joinInPage.consentCheckBox6Description().exists())
        assertTrue(joinInPage.consentCheckBox6().exists())
        assertTrue(joinInPage.consentCheckBox7Description().exists())
        assertTrue(joinInPage.consentCheckBox7().exists())
        assertTrue(joinInPage.joinButton().exists())
        // Checkbox interaction
        joinInPage.consentCheckBox1().click()
        assertTrue(joinInPage.consentCheckBox1().isChecked())
        assertTrue(joinInPage.consentCheckBox2().isChecked())
        assertTrue(joinInPage.consentCheckBox3().isChecked())
        assertTrue(joinInPage.consentCheckBox4().isChecked())
        assertTrue(joinInPage.consentCheckBox5().isChecked())
        assertTrue(joinInPage.consentCheckBox6().isChecked())
        assertTrue(joinInPage.consentCheckBox7().isChecked())

    }

    @Test
    fun joinIn_success() {
        stubGetLookupsCountryDialingCodeTypes("common-lookupsCountryDialingCodeTypes.json", 200)
        stubGetLookupsLanguageTypes("common-lookupsLanguageTypes.json", 200)
        val onboardingPage: OnboardingPage = OnboardingPageImpl()
        onboardingPage.clickAgreeConsentIfDisplayed()
        onboardingPage.joinNowBtn().waitForExists(15000)
        onboardingPage.joinNowBtn().click()
        val joinInPage: JoinMarriottBonvoyPage = JoinMarriottBonvoyPageImpl()

        // fill the form and submit
        assertTrue(joinInPage.pageTitle().waitForExists(5000))
        joinInPage.firstNameField().setText("John")
        joinInPage.lastNameField().setText("Rambo")
        joinInPage.phoneNumberField().setText("18818209198")
        joinInPage.emailField().setText("newjohnRambo@mailinator.com")
        joinInPage.passwordField().setText("Password123")
        joinInPage.confirmPasswordField().setText("Password123")
        joinInPage.pageScroll().scrollToEnd(4)

        // Stub OTP and Enrollment
        stubGeneratedAccountOneTimePassword("common-generateAccountOtpSuccess.json", 200)
        stubEnrollCustomer("common-enrollCustomerSuccess.json", 200)
        accessNewUserAccountStub()
        Thread.sleep(1000)
        joinInPage.consentCheckBox1().click()
        joinInPage.joinButton().click()

        // Confirm Id and verify the user is lands on the Enable notification Page
        val confirmId: ConfirmYourIdentityPage = ConfirmYourIdentityPageImpl()
        assertTrue(confirmId.pageTitle().waitForExists(4000))
        confirmId.otpEditTextField().setText("122129822")
        confirmId.otpContinueButton().click()
        val enableNotification : EnableNotificationPage = EnableNotificationPageImpl()
        assertTrue(enableNotification.pageTitle().waitForExists(5000))
    }

}

