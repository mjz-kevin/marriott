package com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl

import androidx.test.uiautomator.UiObject
import androidx.test.uiautomator.UiScrollable
import com.marriott.mrt.uiautomation.helper.findElementByRId
import com.marriott.mrt.uiautomation.helper.findElementByRIdAndChildText
import com.marriott.mrt.uiautomation.helper.findElementByRIdAndInstance
import com.marriott.mrt.uiautomation.helper.findElementByRIdAndText
import com.marriott.mrt.uiautomation.helper.findElementByText
import com.marriott.mrt.uiautomation.helper.findScrollableElementByRId
import com.marriott.mrt.uiautomation.pages.accountpages.RewardsPage

class RewardsPageImpl : RewardsPage {

    override fun backButton(): UiObject {
        return findElementByRId("backButton")
    }

    override fun pageTitle(): UiObject {
        return findElementByText("礼赏")
    }

    override fun marriottBonvoyRewardsLabel(): UiObject {
        return findElementByText("万豪旅享家礼赏")
    }

    override fun freeNightAwardsInfo(): UiObject {
        return findElementByRIdAndText("marriottRewardsCardName", "免费住宿券")
    }

    override fun nightlyUpgradeAwards(): UiObject {
        return findElementByRIdAndText("marriottRewardsCardName", "房晚升级奖励")
    }

    override fun annualChoiceBenefit(): UiObject {
        return findElementByRIdAndText("marriottRewardsCardName", "年度礼遇选项")
    }

    override fun marriottGiftCard(): UiObject {
        return findElementByRIdAndText("marriottRewardsCardName", "万豪礼品卡")
    }

    override fun noRewardsIcon(): UiObject {
        return findElementByRId("noRewardsIcon")
    }

    override fun noActiveRewardTitle(): UiObject {
        return findElementByText("无活跃礼赏")
    }

    override fun noRewardsDescription(): UiObject {
        return findElementByRId("noRewardsDescription")
    }

    override fun learnMoreButton(): UiObject {
        return findElementByRId("learnMoreButton")
    }

    override fun rewardsCellIcon(instance: Int): UiObject {
        return findElementByRIdAndInstance("rewardTypeIcon", instance)
    }

    override fun rewardsCellRewardsName(instance: Int): UiObject {
        return findElementByRIdAndInstance("rewardName", instance)
    }

    override fun rewardsCellExpiryDate(instance: Int): UiObject {
        return findElementByRIdAndInstance("rewardsExpiryDate", instance)
    }

    override fun sectionTitle(instance: Int): UiObject {
        return findElementByRIdAndInstance("sectionTitle", instance)
    }

    override fun sectionTitleAwardsCount(instance: Int): UiObject {
        return findElementByRIdAndInstance("sectionTitleCount", instance)
    }

    override fun pageScroll(): UiScrollable {
        return findScrollableElementByRId("pageScroll")
    }

    override fun tooltipCloseButton(): UiObject {
        return findElementByRId("close")
    }

    override fun tooltipIcon(): UiObject {
        return findElementByRId("tooltipIcon")
    }

    override fun tooltipAwardTitle(): UiObject {
        return findElementByRId("toolTipAwardTitle")
    }

    override fun tooltipAwardDescription(): UiObject {
        return findElementByRId("toolTipAwardsDescription")
    }

    override fun tooltipHowToSectionTitle(): UiObject {
        return findElementByRId("howToSectionTitle")
    }

    override fun tooltipHowToDescription(): UiObject {
        return findElementByRId("howToSectionDescription")
    }

    override fun tooltipCTA(text: String): UiObject {
        return findElementByRIdAndChildText("tooltipCTA", text)
    }

    override fun rewardsDialogCloseButton(): UiObject {
        return findElementByRId("close")
    }

    override fun rewardsDialogImage(): UiObject {
        return findElementByRId("rewardsDialogImage")
    }

    override fun rewardsDialogTitle(): UiObject {
        return findElementByRId("rewardsDialogTitle")
    }

    override fun rewardsDialogSubTitle(): UiObject {
        return findElementByRId("rewardsDialogSubTitle")
    }

    override fun rewardsDialogHowToRedeemTitle(): UiObject {
        return findElementByRId("howToRedeemTitle")
    }

    override fun rewardsDialogHowToRedeemDescription(): UiObject {
        return findElementByRId("howToRedeemDescription")
    }

    override fun rewardsDialogNoteText(): UiObject {
        return findElementByRId("noteText")
    }

    override fun rewardsDialogCTA(): UiObject {
        return findElementByRId("primaryCTA")
    }
}