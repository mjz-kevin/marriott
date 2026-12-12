package com.marriott.mrt.uiautomation.pages.accountpages

import androidx.test.uiautomator.UiObject
import androidx.test.uiautomator.UiScrollable

interface RewardsPage {

    fun backButton(): UiObject
    fun pageTitle(): UiObject
    fun marriottBonvoyRewardsLabel(): UiObject
    fun freeNightAwardsInfo(): UiObject
    fun nightlyUpgradeAwards(): UiObject
    fun annualChoiceBenefit(): UiObject
    fun marriottGiftCard(): UiObject
    fun noRewardsIcon(): UiObject
    fun noActiveRewardTitle(): UiObject
    fun noRewardsDescription(): UiObject
    fun learnMoreButton(): UiObject
    fun rewardsCellIcon(instance: Int): UiObject
    fun rewardsCellRewardsName(instance: Int): UiObject
    fun rewardsCellExpiryDate(instance: Int): UiObject
    fun sectionTitle(instance: Int): UiObject
    fun sectionTitleAwardsCount(instance: Int): UiObject
    fun pageScroll(): UiScrollable
    fun tooltipCloseButton(): UiObject
    fun tooltipIcon(): UiObject
    fun tooltipAwardTitle(): UiObject
    fun tooltipAwardDescription(): UiObject
    fun tooltipHowToSectionTitle(): UiObject
    fun tooltipHowToDescription(): UiObject
    fun tooltipCTA(text: String): UiObject
    fun rewardsDialogCloseButton(): UiObject
    fun rewardsDialogImage(): UiObject
    fun rewardsDialogTitle(): UiObject
    fun rewardsDialogSubTitle(): UiObject
    fun rewardsDialogHowToRedeemTitle(): UiObject
    fun rewardsDialogHowToRedeemDescription(): UiObject
    fun rewardsDialogNoteText(): UiObject
    fun rewardsDialogCTA(): UiObject


}