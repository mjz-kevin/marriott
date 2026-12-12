package com.marriott.mrt.uiautomation.tests.accountpagetests

import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.AccountHubPageImpl
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.MemberBenefitPageImpl
import com.marriott.mrt.uiautomation.pages.accountpages.AccountHubPage
import com.marriott.mrt.uiautomation.pages.accountpages.MemberBenefitPage
import org.junit.Assert
import org.junit.Test

class MemberBenefitPageTests : Flows() {


    @Test
    fun memberBenefitPage_elementVerification() {
        accessPlatinumUserAccountStub()
        accountHubPageAccessAsSignedInUser(platinumUser, idPhrase1)
        val accountHubPage: AccountHubPage = AccountHubPageImpl()
        Assert.assertTrue(accountHubPage.memberName().waitForExists(5000))
        accountHubPage.exclusiveBenefitButton().click()

        val benefitPage: MemberBenefitPage = MemberBenefitPageImpl()
        Assert.assertTrue(benefitPage.backButton().waitForExists(5000))
        // Verify that the Platinum Card is displayed
        Assert.assertTrue(benefitPage.statusCardTitle().text == ("尊贵白金卡会员"))
        Assert.assertTrue(benefitPage.statusCardSubTitle().text == ("您当前的级别"))
        Assert.assertTrue(benefitPage.statusCardIcon().exists())
        Assert.assertTrue(benefitPage.indicator().exists())
        Assert.assertTrue(benefitPage.benefitCardText("迎宾赠礼").exists())
        Assert.assertTrue(benefitPage.benefitCardIcon(0).exists())
        // swipe and assert the user can access other cards , swipe to Ambassador Card
        benefitPage.statusCardScroll().flingToEnd(4)
        benefitPage.statusCardScroll().flingToEnd(4)
        Thread.sleep(1000)
        Assert.assertTrue(benefitPage.statusCardTitle().text == ("尊贵大使会员"))
        Assert.assertTrue(benefitPage.statusCardSubTitle().text == ("至少完成100晚住宿 + 23,000美元消费"))
        Assert.assertTrue(benefitPage.statusCardIcon().exists())
        // Swipe right to Titanium card and verify the elements
        benefitPage.statusCardTitle().dragTo(benefitPage.statusCardIcon(), 2)
        Thread.sleep(2000)
        Assert.assertTrue(benefitPage.statusCardTitle().text == ("尊贵钛金卡会员"))
        Assert.assertTrue(benefitPage.statusCardSubTitle().text == ("住满75晚或更多即可解锁"))
        Assert.assertTrue(benefitPage.statusCardIcon().exists())
        // Swipe right to Platinum card and verify the elements
        benefitPage.statusCardTitle().dragTo(benefitPage.statusCardIcon(), 2)
        Thread.sleep(2000)
        Assert.assertTrue(benefitPage.statusCardTitle().text == ("尊贵白金卡会员"))
        Assert.assertTrue(benefitPage.statusCardSubTitle().text == ("您当前的级别"))
        Assert.assertTrue(benefitPage.statusCardIcon().exists())
        // Swipe right to Gold card and verify the elements
        benefitPage.statusCardTitle().dragTo(benefitPage.statusCardIcon(), 2)
        Thread.sleep(2000)
        Assert.assertTrue(benefitPage.statusCardTitle().text == ("尊贵金卡会员"))
        Assert.assertTrue(benefitPage.statusCardSubTitle().text == ("目标达成"))
        Assert.assertTrue(benefitPage.statusCardIcon().exists())
        // Swipe right to Silver card and verify the elements
        benefitPage.statusCardTitle().dragTo(benefitPage.statusCardIcon(), 2)
        Thread.sleep(2000)
        Assert.assertTrue(benefitPage.statusCardTitle().text == ("尊贵银卡会员"))
        Assert.assertTrue(benefitPage.statusCardSubTitle().text == ("目标达成"))
        Assert.assertTrue(benefitPage.statusCardIcon().exists())
        // Swipe right to Member card and verify the elements
        benefitPage.statusCardTitle().dragTo(benefitPage.statusCardIcon(), 2)
        Thread.sleep(2000)
        Assert.assertTrue(benefitPage.statusCardTitle().text == ("会员"))
        Assert.assertTrue(benefitPage.statusCardSubTitle().text == ("会籍始于2023年8月"))
        Assert.assertTrue(benefitPage.statusCardIcon().exists())

    }

    @Test
    fun memberBenefitPage_NewUser() {
        accessNewUserAccountStub()
        val subtitle = "保持联系。会员可享免费Wi-Fi。尊贵金卡及以上级别会员可享受免费快速上网连接。"
        accountHubPageAccessAsSignedInUser(newUser, idPhrase1)
        val accountHubPage: AccountHubPage = AccountHubPageImpl()
        Assert.assertTrue(accountHubPage.memberName().waitForExists(5000))
        accountHubPage.exclusiveBenefitButton().click()
        val benefitPage: MemberBenefitPage = MemberBenefitPageImpl()
        // Verify that the Member Card is displayed
        Assert.assertTrue(benefitPage.statusCardTitle().waitForExists(4000))
        Assert.assertTrue(benefitPage.statusCardTitle().text == ("会员"))
        Assert.assertTrue(benefitPage.statusCardSubTitle().text == ("会籍始于2025年5月"))
        Assert.assertTrue(benefitPage.statusCardIcon().exists())
        benefitPage.benefitCardIcon(0).click()

        // Access the Bottom Sheet elements and verify
        Assert.assertTrue(benefitPage.bottomSheetTitle().waitForExists(2000))
        Assert.assertTrue(benefitPage.bottomSheetTitle().text == ("免费 Wi-Fi 网络"))
        Assert.assertTrue(
                benefitPage.bottomSheetSubTitle().text == (subtitle)
        )
        Assert.assertTrue(benefitPage.bottomSheetCloseButton().exists())
        Assert.assertTrue(benefitPage.bottomSheetTopImage().exists())
        benefitPage.bottomSheetCloseButton().click()

        // Select unavailable benefit
        benefitPage.benefitCardIcon(8).click()
        Assert.assertTrue(benefitPage.bottomSheetTitle().waitForExists(2000))
        Assert.assertTrue(benefitPage.bottomSheetTitle().text == ("奖励积分"))
        Assert.assertTrue(
                benefitPage.bottomSheetSubTitle().text == ("合格酒店消费皆可赚取奖励积分。")
        )
        Assert.assertTrue(benefitPage.bottomSheetCloseButton().exists())
        Assert.assertTrue(benefitPage.bottomSheetTopImage().exists())
        Assert.assertTrue(benefitPage.bottomSheetStatusLabel("尊贵银卡会员").exists())
        Assert.assertTrue(benefitPage.bottomSheetStatusLabel("尊贵金卡会员").exists())
        Assert.assertTrue(benefitPage.bottomSheetStatusLabel("尊贵白金卡会员").exists())
        Assert.assertTrue(benefitPage.bottomSheetStatusLabel("尊贵钛金卡会员").exists())
        Assert.assertTrue(benefitPage.bottomSheetStatusBenefit("10% 奖励积分").exists())
        Assert.assertTrue(benefitPage.bottomSheetStatusBenefit("25% 奖励积分").exists())
        Assert.assertTrue(benefitPage.bottomSheetStatusBenefit("50% 奖励积分").exists())
        Assert.assertTrue(benefitPage.bottomSheetStatusBenefit("75% 奖励积分").exists())
        benefitPage.bottomSheetCloseButton().click()

    }

    @Test
    fun memberBenefitPage_SilverUser() {
        accessSilverUserAccountStub()
        accountHubPageAccessAsSignedInUser(silverUser, idPhrase1)
        val accountHubPage: AccountHubPage = AccountHubPageImpl()
        Assert.assertTrue(accountHubPage.memberName().waitForExists(5000))
        accountHubPage.exclusiveBenefitButton().click()
        val benefitPage: MemberBenefitPage = MemberBenefitPageImpl()
        // Verify that the Silver Card is displayed
        Assert.assertTrue(benefitPage.statusCardTitle().waitForExists(4000))
        Assert.assertTrue(benefitPage.statusCardTitle().text == ("尊贵银卡会员"))
        Assert.assertTrue(benefitPage.statusCardSubTitle().text == ("您当前的级别"))
        Assert.assertTrue(benefitPage.statusCardIcon().exists())
    }

    @Test
    fun memberBenefitPage_GoldUser() {
        accessGoldUserAccountStub()
        accountHubPageAccessAsSignedInUser(goldUser, idPhrase1)
        val accountHubPage: AccountHubPage = AccountHubPageImpl()
        Assert.assertTrue(accountHubPage.memberName().waitForExists(5000))
        accountHubPage.exclusiveBenefitButton().click()
        val benefitPage: MemberBenefitPage = MemberBenefitPageImpl()
        // Verify that the Silver Card is displayed
        Assert.assertTrue(benefitPage.statusCardTitle().waitForExists(4000))
        Assert.assertTrue(benefitPage.statusCardTitle().text == ("尊贵金卡会员"))
        Assert.assertTrue(benefitPage.statusCardSubTitle().text == ("您当前的级别"))
        Assert.assertTrue(benefitPage.statusCardIcon().exists())
    }
    @Test
    fun memberBenefitPage_TitaniumUser() {
        accessTitaniumUserAccountStub()
        accountHubPageAccessAsSignedInUser(titaniumUser, idPhrase1)
        val accountHubPage: AccountHubPage = AccountHubPageImpl()
        Assert.assertTrue(accountHubPage.memberName().waitForExists(5000))
        accountHubPage.exclusiveBenefitButton().click()
        val benefitPage: MemberBenefitPage = MemberBenefitPageImpl()
        // Verify that the Titanium Card is displayed
        Assert.assertTrue(benefitPage.statusCardTitle().waitForExists(4000))
        Assert.assertTrue(benefitPage.statusCardTitle().text == ("尊贵钛金卡会员"))
        Assert.assertTrue(benefitPage.statusCardSubTitle().text == ("您当前的级别"))
        Assert.assertTrue(benefitPage.statusCardIcon().exists())
    }
    @Test
    fun memberBenefitPage_AmbassadorUser() {
        accessAmbassadorUserAccountStub()
        accountHubPageAccessAsSignedInUser(ambassadorUser, idPhrase2)
        val accountHubPage: AccountHubPage = AccountHubPageImpl()
        Assert.assertTrue(accountHubPage.memberName().waitForExists(5000))
        accountHubPage.exclusiveBenefitButton().click()
        val benefitPage: MemberBenefitPage = MemberBenefitPageImpl()
        // Verify that the Ambassador Card is displayed
        Assert.assertTrue(benefitPage.statusCardTitle().waitForExists(4000))
        Assert.assertTrue(benefitPage.statusCardTitle().text == ("尊贵大使会员"))
        Assert.assertTrue(benefitPage.statusCardSubTitle().text == ("您当前的级别"))
        Assert.assertTrue(benefitPage.statusCardIcon().exists())
    }
}