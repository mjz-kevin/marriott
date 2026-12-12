package com.marriott.mrt.uiautomation.tests.accountpagetests

import org.junit.Assert
import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.AccountHubPageImpl
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.AddEditCardPageImpl
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.PaymentMethodsPageImpl
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.ProfileHubPageImpl
import com.marriott.mrt.uiautomation.pages.accountpages.AccountHubPage
import com.marriott.mrt.uiautomation.pages.accountpages.AddEditCardPage
import com.marriott.mrt.uiautomation.pages.accountpages.PaymentMethodsPage
import com.marriott.mrt.uiautomation.pages.accountpages.ProfileHubPage
import org.junit.Test

class PaymentMethodsPageTests : Flows() {

    private val agreement =
            "您可以选择保存您的支付卡信息以加快未来的预订。请注意，保存该信息是可选的。通过选择保存您的支付卡信息，您理解并同意万豪集团将根据我们的隐私声明收集、处理和保护您的信息。我们的信息保护措施包括只显示您的支付卡号的最后4位数字、卡类型和到期日。请参考我们的隐私声明以了解更多信息。"

    @Test
    fun paymentMethodPage_preExistingCards() {
        accessPlatinumUserAccountStub()
        stubGetPromotionsForAnyConsumer("common-consumerPromotions.json",200)
        accountHubPageAccessAsSignedInUser(platinumUser, idPhrase1)
        val accountHubPage: AccountHubPage = AccountHubPageImpl()
        Assert.assertTrue(accountHubPage.memberName().waitForExists(5000))
        accountHubPage.profileHubButton().click()
        val profileHub: ProfileHubPage = ProfileHubPageImpl()
        profileHub.profileHubScroll().flingToEnd(2)
        profileHub.paymentMethods().waitForExists(2000)
        stubGetPaymentMethod("platinumPaymentMethods.json", 200)
        profileHub.paymentMethods().click()
        // Verify the screen with pre existing cards available on the screen
        val paymentPage: PaymentMethodsPage = PaymentMethodsPageImpl()
        Assert.assertTrue(paymentPage.pageTitle().waitForExists(3000))
        Assert.assertTrue(paymentPage.pageTitle().text == ("信用卡"))
        Assert.assertTrue(paymentPage.backButton().exists())
        // List of cards
        Assert.assertTrue(paymentPage.cardTypeImage(0).exists())
        Assert.assertTrue(paymentPage.cardNumber(0).exists())
        Assert.assertTrue(paymentPage.cardTypeLabel(0).exists())
        Assert.assertTrue(paymentPage.expirationDate(0).exists())
        Assert.assertTrue(paymentPage.primaryCardLabel().exists())
        Assert.assertTrue(paymentPage.cardTypeImage(1).exists())
        Assert.assertTrue(paymentPage.cardNumber(1).exists())
        Assert.assertTrue(paymentPage.cardTypeLabel(1).exists())

    }

    @Test
    fun paymentMethodPage_noCard() {
        accessNewUserAccountStub()
        accountHubPageAccessAsSignedInUser(newUser, idPhrase1)
        val accountHubPage: AccountHubPage = AccountHubPageImpl()
        Assert.assertTrue(accountHubPage.memberName().waitForExists(5000))
        accountHubPage.profileHubButton().click()
        val profileHub: ProfileHubPage = ProfileHubPageImpl()
        profileHub.profileHubScroll().flingToEnd(2)
        profileHub.paymentMethods().waitForExists(2000)
        stubGetPaymentMethod("common-emptyCreditCard.json",200)
        profileHub.paymentMethods().click()
        // Verify the screen with pre existing cards available on the screen
        val addEditCardPage: AddEditCardPage = AddEditCardPageImpl()
        Assert.assertTrue(addEditCardPage.pageTitle().waitForExists(5000))
        Assert.assertTrue(addEditCardPage.pageTitle().text == ("添加银行卡"))
        Assert.assertTrue(addEditCardPage.backButton().exists())
        // Add a cards page elements
        Assert.assertTrue(addEditCardPage.scanCardIcon().exists())
        Assert.assertTrue(addEditCardPage.scanYourCardText().exists())
        Assert.assertTrue(addEditCardPage.creditCardNumberHintText().exists())
        addEditCardPage.pageScroll().scrollToEnd(3)
        Assert.assertTrue(addEditCardPage.creditCardExpirationHintText().exists())
        Assert.assertTrue(addEditCardPage.zipCodeHintText().exists())
        Assert.assertTrue(addEditCardPage.cardNickNameHintText().exists())
        Assert.assertTrue(addEditCardPage.agreementNote().text == (agreement))

    }

    @Test
    fun paymentMethodPage_invalidCard() {
        accessNewUserAccountStub()
        accountHubPageAccessAsSignedInUser(newUser, idPhrase1)
        val accountHubPage: AccountHubPage = AccountHubPageImpl()
        Assert.assertTrue(accountHubPage.memberName().waitForExists(5000))
        accountHubPage.profileHubButton().click()
        val profileHub: ProfileHubPage = ProfileHubPageImpl()
        stubGetLookupsPurposeTypes("common-lookupsPurposeTypes.json",200)
        stubGetLookUpsCreditCardTypes("common-creditCardTypes.json",200)
        stubGetPaymentMethod("common-paymentMethodEmpty.json",200)
        profileHub.profileHubScroll().flingToEnd(2)
        profileHub.paymentMethods().waitForExists(2000)
        profileHub.paymentMethods().click()
        // Verify the screen with pre existing cards available on the screen
        val addEditCardPage: AddEditCardPage = AddEditCardPageImpl()
        Assert.assertTrue(addEditCardPage.pageTitle().waitForExists(5000))
        Assert.assertTrue(addEditCardPage.pageTitle().text == ("添加银行卡"))
        Assert.assertTrue(addEditCardPage.backButton().exists())
        // Add a cards page
        addEditCardPage.creditCardNumberField().setText("54429822222222")
        addEditCardPage.expirationField().setText("1230")
        addEditCardPage.zipCodeField().setText("20008")
        addEditCardPage.purposeField().click()
        addEditCardPage.purposeFieldItem("公司").waitForExists(2000)
        addEditCardPage.purposeFieldItem("公司").click()
        stubPostAnyConsumerPaymentMethods("common-paymentMethodError.json",422)
        addEditCardPage.doneButton().click()
        // Verify the error messages
        Assert.assertTrue(addEditCardPage.errorMessage().waitForExists(7000))

    }
}