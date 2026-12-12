package com.marriott.mrt.uiautomation.tests.accountpagetests

import org.junit.Assert
import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.AccountHubPageImpl
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.PrivacyAccountManagementPageImpl
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.ProfileHubPageImpl
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.TermsAndConditionsPageImpl
import com.marriott.mrt.uiautomation.pages.accountpages.AccountHubPage
import com.marriott.mrt.uiautomation.pages.accountpages.PrivacyAccountManagementPage
import com.marriott.mrt.uiautomation.pages.accountpages.ProfileHubPage
import com.marriott.mrt.uiautomation.pages.accountpages.TermsAndConditionsPage
import org.junit.Test

class TermsAndConditionsPageTests : Flows() {

    private val para1 =
            "万豪旅享家常客计划会籍及其礼遇由万豪国际集团全权提供。万豪国际及其合作伙伴计划有权随时变更、限制、修改或取消计划细则、规定、奖励内容和奖励级别，无须事先知会，即便此类变更可能会影响已累计积分或飞行里程的价值、使用已累计积分或飞行里程的能力或获取特定奖励的能力。万豪国际及其合作伙伴计划，有权但不限于做出如下行为："

    @Test
    fun termsAndConditions_verifyElements() {
        accessPlatinumUserAccountStub()
        accountHubPageAccessAsSignedInUser(platinumUser, idPhrase1)
        val accountHubPage: AccountHubPage = AccountHubPageImpl()
        Assert.assertTrue(accountHubPage.memberName().waitForExists(5000))
        accountHubPage.profileHubButton().click()
        val profileHub: ProfileHubPage = ProfileHubPageImpl()
        profileHub.profileHubScroll().scrollToEnd(3)
        profileHub.privacyAccountManagement().waitForExists(2000)
        profileHub.privacyAccountManagement().click()
        val privacyAccountPage: PrivacyAccountManagementPage = PrivacyAccountManagementPageImpl()
        privacyAccountPage.termsAndConditionsButton().waitForExists(2000)
        privacyAccountPage.termsAndConditionsButton().click()
        // Verify the page elements
        val termsAndConditions: TermsAndConditionsPage = TermsAndConditionsPageImpl()
        termsAndConditions.pageTitle().waitForExists(2000)
        Assert.assertTrue(termsAndConditions.pageTitle().text == ("细则及条款"))
        Assert.assertTrue(termsAndConditions.closeButton().exists())
        Assert.assertTrue(termsAndConditions.gotItButton().exists())
        Assert.assertTrue(termsAndConditions.paragraph1().text == (para1))
        Assert.assertTrue(termsAndConditions.marriottTermsAndConditionsButton().waitForExists(1000))
        Assert.assertTrue(termsAndConditions.otherTermsAndConditionsButton().exists())

    }
}