package com.marriott.mrt.uiautomation.tests.accountpagetests

import org.junit.Assert
import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.AccountHubPageImpl
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.RewardsPageImpl
import com.marriott.mrt.uiautomation.pages.accountpages.AccountHubPage
import com.marriott.mrt.uiautomation.pages.accountpages.RewardsPage
import org.junit.Test

class RewardsPageTests : Flows() {

    private val noRewardsDescription =
            "达到75个尊贵会籍有效房晚累计，选择年度礼遇选项，或持有万豪旅享家信用卡，即可解锁精彩礼赏。"
    private val freeNightsDescription =
            "您可在参与万豪旅享家计划的任何酒店获享一晚标准客房免费住宿。部分酒店会收取度假酒店维护费。"
    private val freeNightsHowToEarnDescription =
            "达到 75 个尊贵会籍有效房晚累计，选择万豪旅享家信用卡或选择免费住宿奖励作为年度礼遇选项，即可获得免费住宿奖励。"
    private val nightlyUpgradeDescription =
            "尊享升级体验，入住精选尊贵客房住宿或指定套房（视供应情况而定）。"
    private val nightlyUpgradeHowToEarnDescription =
            "达到 50 或 75 个尊贵会籍有效房晚累计，选择万豪旅享家信用卡或选择 5 晚房晚升级奖励作为年度礼遇选项，即可获得房晚升级奖励。"
    private val annualChoiceDescription =
            "达到 50 或 75 个尊贵会籍有效房晚累计，即可选择您的优先会籍礼遇。奖励选项包括房晚升级奖励、免费住宿奖励、额外尊贵会籍有效房晚累计以及其他礼遇。"
    private val annualChoiceHowItWorksDescription =
            "我们将尽快邀请合格会员通过年度礼遇页面选择自己的优先会籍礼遇。若您届时未做选择，系统将默认为您选择五晚房晚升级奖励。"
    private val marriottGiftCardDescription =
            "享受一天水疗服务、一次美食体验或一个周末出游——每张礼品卡都可兑享酒店住宿或更多精彩礼遇。"
    private val dialogDescription =
            "请在酒店搜索栏中选择“使用积分/奖励”。当您选定酒店和客房类型，从房价列表中选择“兑换”选项。您可在确认最终预订之前选择使用免费房晚奖励入住酒店。"
    private val noteText =
            "每晚免费住宿奖励【“奖励”】内含一定的积分价值，可用于一间标准客房的一（1）晚住宿，含房价和适用税。免费住宿奖励可与至多25,000点积分合用。如果在预订时该奖励无法得到确认，相应奖励将会退回至您的账户。您在使用奖励时一次仅能预订一间客房。如果您有多份奖励可用，可以在做出最终预订时选择使用。部分酒店会收取度假酒店维护费。"

    @Test
    fun rewardsPage_platinum_user_verification() {
        accessPlatinumUserAccountStub()
        accountHubPageAccessAsSignedInUser(platinumUser, idPhrase1)
        val accountHubPage: AccountHubPage = AccountHubPageImpl()
        accountHubPage.quickAccessMyRewardsButton().waitForExists(5000)
        accountHubPage.quickAccessMyRewardsButton().click()

        // Verify Rewards Page elements
        val rewardsPage: RewardsPage = RewardsPageImpl()
        Assert.assertTrue(rewardsPage.pageTitle().waitForExists(7000))
        Assert.assertTrue(rewardsPage.backButton().exists())
        // First Section
        Assert.assertTrue(rewardsPage.sectionTitle(0).text == ("免费住宿券"))
        Assert.assertTrue(rewardsPage.sectionTitleAwardsCount(0).text == ("3"))
        // Rewards Card 1
        Assert.assertTrue(rewardsPage.rewardsCellIcon(0).exists())
        Assert.assertTrue(
                rewardsPage.rewardsCellRewardsName(0).text == ("BAN Free Night Award 25k Pts")
        )
        Assert.assertTrue(rewardsPage.rewardsCellExpiryDate(0).text == ("10/31/2025到期"))

        // 2nd Section
        Assert.assertTrue(rewardsPage.sectionTitle(1).text == ("房晚升级奖励"))
        Assert.assertTrue(rewardsPage.sectionTitleAwardsCount(1).text == ("10"))

        // Click a Rewards and verify the rewards dialog elements
        rewardsPage.rewardsCellRewardsName(0).click()
        Assert.assertTrue(rewardsPage.rewardsDialogImage().waitForExists(2000))
        Assert.assertTrue(rewardsPage.rewardsDialogCloseButton().exists())
        Assert.assertTrue(rewardsPage.rewardsDialogTitle().text == ("BAN Free Night Award 25k Pts"))
        Assert.assertTrue(rewardsPage.rewardsDialogSubTitle().text == ("10/31/2025到期"))
        Assert.assertTrue(rewardsPage.rewardsDialogHowToRedeemTitle().text == ("如何兑换"))
        Assert.assertTrue(
                rewardsPage.rewardsDialogHowToRedeemDescription().text == (dialogDescription)
        )
        Assert.assertTrue(rewardsPage.rewardsDialogNoteText().text == (noteText))
        Assert.assertTrue(rewardsPage.rewardsDialogCTA().exists())
        rewardsPage.rewardsDialogCloseButton().click()


        // Marriott Rewards
        rewardsPage.pageScroll().scrollToEnd(7)
        Assert.assertTrue(rewardsPage.marriottBonvoyRewardsLabel().waitForExists(1000))
        Assert.assertTrue(rewardsPage.freeNightAwardsInfo().waitForExists(5000))
        Assert.assertTrue(rewardsPage.nightlyUpgradeAwards().exists())
        Assert.assertTrue(rewardsPage.annualChoiceBenefit().waitForExists(1000))
        Assert.assertTrue(rewardsPage.marriottGiftCard().exists())

    }

    @Test
    fun rewardsPage_new_user() {
        accessNewUserAccountStub()
        accountHubPageAccessAsSignedInUser(newUser, idPhrase1)
        val accountHubPage: AccountHubPage = AccountHubPageImpl()
        accountHubPage.quickAccessMyRewardsButton().waitForExists(5000)
        accountHubPage.quickAccessMyRewardsButton().click()
        // Verify Rewards Page elements
        val rewardsPage: RewardsPage = RewardsPageImpl()
        Assert.assertTrue(rewardsPage.pageTitle().waitForExists(5000))
        Assert.assertTrue(rewardsPage.backButton().exists())
        // No Active Rewards Section
        Assert.assertTrue(rewardsPage.noRewardsIcon().exists())
        Assert.assertTrue(rewardsPage.noActiveRewardTitle().exists())
        Assert.assertTrue(
                rewardsPage.noRewardsDescription().text == (noRewardsDescription)
        )
        Assert.assertTrue(rewardsPage.learnMoreButton().exists())

        Assert.assertTrue(rewardsPage.marriottBonvoyRewardsLabel().exists())
        Assert.assertTrue(rewardsPage.freeNightAwardsInfo().waitForExists(5000))
        Assert.assertTrue(rewardsPage.nightlyUpgradeAwards().exists())
        Assert.assertTrue(rewardsPage.annualChoiceBenefit().exists())
        Assert.assertTrue(rewardsPage.marriottGiftCard().exists())


    }

    @Test
    fun rewardsPage_toolTip() {
        accessNewUserAccountStub()
        accountHubPageAccessAsSignedInUser(newUser, idPhrase1)
        val accountHubPage: AccountHubPage = AccountHubPageImpl()
        accountHubPage.quickAccessMyRewardsButton().waitForExists(5000)
        accountHubPage.quickAccessMyRewardsButton().click()
        val rewardsPage: RewardsPage = RewardsPageImpl()
        Assert.assertTrue(rewardsPage.pageTitle().waitForExists(5000))

        // Tooltip - Free Nights Awards
        rewardsPage.freeNightAwardsInfo().click()
        Assert.assertTrue(rewardsPage.tooltipAwardTitle().waitForExists(3000))
        Assert.assertTrue(rewardsPage.tooltipIcon().exists())
        Assert.assertTrue(rewardsPage.tooltipAwardTitle().text == ("免费住宿券"))
        Assert.assertTrue(rewardsPage.tooltipAwardDescription().text == (freeNightsDescription))
        Assert.assertTrue(rewardsPage.tooltipHowToSectionTitle().text == ("如何赚取积分"))
        Assert.assertTrue(
                rewardsPage.tooltipHowToDescription().text == (freeNightsHowToEarnDescription)
        )
        Assert.assertTrue(rewardsPage.tooltipCTA("了解详情").exists())
        rewardsPage.tooltipCloseButton().click()

        // Nightly Upgrade Rewards
        rewardsPage.nightlyUpgradeAwards().waitForExists(2000)
        rewardsPage.nightlyUpgradeAwards().click()
        Assert.assertTrue(rewardsPage.tooltipAwardTitle().waitForExists(3000))
        Assert.assertTrue(rewardsPage.tooltipIcon().exists())
        Assert.assertTrue(rewardsPage.tooltipAwardTitle().text == ("房晚升级奖励"))
        Assert.assertTrue(rewardsPage.tooltipAwardDescription().text == (nightlyUpgradeDescription))
        Assert.assertTrue(rewardsPage.tooltipHowToSectionTitle().text == ("如何赚取积分"))
        Assert.assertTrue(
                rewardsPage.tooltipHowToDescription().text == (nightlyUpgradeHowToEarnDescription)
        )
        Assert.assertTrue(rewardsPage.tooltipCTA("了解详情").exists())
        rewardsPage.tooltipCloseButton().click()

        // Annual Choice Benefit
        rewardsPage.annualChoiceBenefit().waitForExists(2000)
        rewardsPage.annualChoiceBenefit().click()
        Assert.assertTrue(rewardsPage.tooltipAwardTitle().waitForExists(3000))
        Assert.assertTrue(rewardsPage.tooltipIcon().exists())
        Assert.assertTrue(rewardsPage.tooltipAwardTitle().text == ("年度礼遇选项"))
        Assert.assertTrue(rewardsPage.tooltipAwardDescription().text == (annualChoiceDescription))
        Assert.assertTrue(rewardsPage.tooltipHowToSectionTitle().text == ("如何操作"))
        Assert.assertTrue(
                rewardsPage.tooltipHowToDescription().text == (annualChoiceHowItWorksDescription)
        )
        Assert.assertTrue(rewardsPage.tooltipCTA("了解详情").exists())
        rewardsPage.tooltipCloseButton().click()

        // Marriott Gift Cards
        rewardsPage.marriottGiftCard().waitForExists(2000)
        rewardsPage.marriottGiftCard().click()
        Assert.assertTrue(rewardsPage.tooltipAwardTitle().waitForExists(3000))
        Assert.assertTrue(rewardsPage.tooltipIcon().exists())
        Assert.assertTrue(rewardsPage.tooltipAwardTitle().text == ("万豪礼品卡"))
        Assert.assertTrue(
                rewardsPage.tooltipAwardDescription().text == (marriottGiftCardDescription)
        )
        Assert.assertTrue(rewardsPage.tooltipCTA("浏览礼品卡").exists())
    }
}