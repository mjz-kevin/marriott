package com.marriott.mrt.uiautomation.tests.accountpagetests

import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.AccountHubPageImpl
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.CancelOrDeleteAccountPageImpl
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.PrivacyAccountManagementPageImpl
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.ProfileHubPageImpl
import com.marriott.mrt.uiautomation.pages.accountpages.AccountHubPage
import com.marriott.mrt.uiautomation.pages.accountpages.CancelOrDeleteAccountPage
import com.marriott.mrt.uiautomation.pages.accountpages.PrivacyAccountManagementPage
import com.marriott.mrt.uiautomation.pages.accountpages.ProfileHubPage
import org.junit.Assert
import org.junit.Test

class CancelOrDeleteAccountPageTests : Flows() {
    private val deleteDescription =
            "提交请求删除您的万豪旅享家账户信息。所有未兑换的积分、奖励和所获会籍将被放弃，且不能复原或转让。此数据无法恢复。"
    private val cancelDescription =
            "提交请求停用您的万豪旅享家账户。所有未兑换的积分、奖励和所获会籍都将被放弃。"

    @Test
    fun cancelOrDelete_page_verification() {
        accessNewUserAccountStub()
        accountHubPageAccessAsSignedInUser(newUser, idPhrase1)
        val accountHubPage: AccountHubPage = AccountHubPageImpl()
        Assert.assertTrue(accountHubPage.memberName().waitForExists(5000))
        accountHubPage.profileHubButton().click()
        val profileHub: ProfileHubPage = ProfileHubPageImpl()
        profileHub.profileHubScroll().scrollToEnd(3)
        profileHub.privacyAccountManagement().waitForExists(2000)
        profileHub.privacyAccountManagement().click()
        val privacyAccountPage: PrivacyAccountManagementPage = PrivacyAccountManagementPageImpl()
        Assert.assertTrue(privacyAccountPage.pageTitle().waitForExists(3000))
        privacyAccountPage.cancelOrDeleteAccountButton().click()
        // Verify Cancel Or Delete page elements
        val cancelDeletePage: CancelOrDeleteAccountPage = CancelOrDeleteAccountPageImpl()
        Assert.assertTrue(cancelDeletePage.pageTitle().waitForExists(2000))
        Assert.assertTrue(cancelDeletePage.pageTitle().text == ("取消或删除账户"))
        Assert.assertTrue(cancelDeletePage.cancelAccountTitle("取消账户").exists())
        Assert.assertTrue(cancelDeletePage.cancelAccountDescription(cancelDescription).exists())
        Assert.assertTrue(cancelDeletePage.deleteAccountTitle("删除账户").exists())
        Assert.assertTrue(cancelDeletePage.deleteAccountDescription(deleteDescription).exists())
        Assert.assertTrue(cancelDeletePage.additionalSupportLabel().text == ("额外支持"))
        Assert.assertTrue(cancelDeletePage.customerSupportLink().exists())

    }
}