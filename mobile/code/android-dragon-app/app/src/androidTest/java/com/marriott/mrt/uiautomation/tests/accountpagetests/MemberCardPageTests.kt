package com.marriott.mrt.uiautomation.tests.accountpagetests

import org.junit.Assert
import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.AccountHubPageImpl
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.MemberCardPageImpl
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.ProfileHubPageImpl
import com.marriott.mrt.uiautomation.pages.accountpages.AccountHubPage
import com.marriott.mrt.uiautomation.pages.accountpages.MemberCardPage
import com.marriott.mrt.uiautomation.pages.accountpages.ProfileHubPage
import org.junit.Test

class MemberCardPageTests : Flows() {


    @Test
    fun memberCardPage_elementVerification() {
        accessPlatinumUserAccountStub()
        accountHubPageAccessAsSignedInUser(platinumUser, idPhrase1)
        // Verify the elements in the header
        val accountHubPage: AccountHubPage = AccountHubPageImpl()
        Assert.assertTrue(accountHubPage.profileHubButton().waitForExists(2000))
        accountHubPage.profileHubButton().click()
        val profileHub: ProfileHubPage = ProfileHubPageImpl()
        profileHub.memberCard().click()

        // Verify Member Card elements
        val memberCard: MemberCardPage = MemberCardPageImpl()
        Assert.assertTrue(memberCard.marriottTextImage().waitForExists(5000))
        Assert.assertTrue(memberCard.closeButton().exists())
        Assert.assertTrue(memberCard.switchLanguageInfoText().exists())
        Assert.assertTrue(memberCard.memberName().text == ("Lilianna"))
        Assert.assertTrue(memberCard.eliteLevel().text == ("尊贵白金卡会员"))
        Assert.assertTrue(memberCard.accountNumber().text == ("523301614"))
        Assert.assertTrue(memberCard.hidePointsButton().exists())
        Assert.assertTrue(memberCard.totalPoints().exists())
        Assert.assertTrue(memberCard.totalPoints().exists())
        // TODO: QR code not showing with stubbing
       // Assert.assertTrue(memberCard.qrCode().exists())
        Assert.assertTrue(memberCard.qrCodeInfo().exists())
        Assert.assertTrue(memberCard.programBenefitButton().exists())
        // Hide Points and verify
        memberCard.hidePointsButton().click()
        Assert.assertFalse(memberCard.totalPoints().text == ("******"))

    }
}