package com.marriott.mrt.uiautomation.tests.accountpagetests

import org.junit.Assert
import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.AccountHubPageImpl
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.ProfileHubPageImpl
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.SignedOutPageImpl
import com.marriott.mrt.uiautomation.pages.accountpages.AccountHubPage
import com.marriott.mrt.uiautomation.pages.accountpages.ProfileHubPage
import com.marriott.mrt.uiautomation.pages.accountpages.SignedOutPage
import org.junit.Test

class ProfileHubPageTests : Flows() {

    private val disclosure =
            "Marriott.com.cn 上列出的酒店或是万豪国际集团或其附属公司授权许可经营的酒店。"
    private val description =
            "上海姜根酒店管理有限公司系万豪国际集团(Marriott International, Inc.)在华成立的子公司，且为万豪中文App的ICP备案主体，但并不提供App中展示的任何针对消费者的服务。该等服务，视情况由万豪国际集团的酒店或万豪国际集团或其子公司提供，例如，万豪旅享家® 常客计划的有关服务是由万豪国际集团子公司Marriott Rewards LLC提供的。在万豪中文App上产生的交易的客服事宜由广州星木酒店咨询服务有限公司处理。"

    @Test
    fun profileHub_elementVerification() {
        accessPlatinumUserAccountStub()
        accountHubPageAccessAsSignedInUser(platinumUser, idPhrase1)
        val accountHubPage: AccountHubPage = AccountHubPageImpl()
        Assert.assertTrue(accountHubPage.memberName().waitForExists(5000))
        accountHubPage.profileHubButton().click()
        val profileHub: ProfileHubPage = ProfileHubPageImpl()

        // Verify Profile Hub Page Elements - Header
        Assert.assertTrue(profileHub.lifetimeProgressIcon().waitForExists(3000))
        Assert.assertTrue(profileHub.closeButton().exists())
        Assert.assertTrue(profileHub.memberName().text == ("Yu Lilianna"))
        Assert.assertTrue(profileHub.memberJoinDate().text == ("会籍始于2023年8月"))
        Assert.assertTrue(profileHub.accountNumber().text == ("523301614"))
        Assert.assertTrue(profileHub.accountNumberCopyButton().exists())
        Assert.assertTrue(profileHub.lifetimeProgressIcon().exists())
        Assert.assertTrue(profileHub.lifetimeProgressLabel().exists())
        Assert.assertTrue(profileHub.lifetimeNights().exists())
        // Profile Menu Card Items     *@jira: CNAPP-270
        Assert.assertTrue(profileHub.myProfileLabel().exists())
        Assert.assertTrue(profileHub.personalInfo().exists())
        Assert.assertTrue(profileHub.memberCard().exists())
        Assert.assertTrue(profileHub.preference().exists())
        profileHub.profileHubScroll().scrollToEnd(5)
        Assert.assertTrue(profileHub.paymentMethods().waitForExists(1000))
        Assert.assertTrue(profileHub.security().waitForExists(1000))
        Assert.assertTrue(profileHub.memberSupport().exists())
        Assert.assertTrue(profileHub.privacyAccountManagement().exists())
        Assert.assertTrue(profileHub.signOut().exists())
        Assert.assertTrue(profileHub.licenceDisclosure().text == (disclosure))
        // Disclaimer
        profileHub.disclaimerIcon().click()
        Assert.assertTrue(profileHub.bottomSheetTitle().waitForExists(2000))
        Assert.assertTrue(profileHub.bottomSheetTitle().text == ("特别声明"))
        Assert.assertTrue(profileHub.bottomSheetDescription().text == (description))
        Assert.assertTrue(profileHub.bottomSheetFAQLink().exists())
        Assert.assertTrue(profileHub.bottomSheetViewICPLink().exists())
        profileHub.bottomSheetCloseButton().click()

        // Sign out button action
        profileHub.signOut().waitForExists(2000)
        profileHub.signOut().click()
        Assert.assertTrue(profileHub.signOutWindowTitleText().waitForExists(1000))
        Assert.assertTrue(profileHub.signOutWindowSignOutButton().exists())
        Assert.assertTrue(profileHub.signOutWindowCancelButton().exists())
        // sign out button navigation
        profileHub.signOutWindowCancelButton().click()
        profileHub.signOut().waitForExists(1000)
        profileHub.signOut().click()
        profileHub.signOutWindowSignOutButton().click()
        val signedOutPage: SignedOutPage = SignedOutPageImpl()
        Assert.assertTrue(signedOutPage.titleText().waitForExists(10000))
    }
}