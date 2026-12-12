package com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl

import androidx.test.uiautomator.UiObject
import com.marriott.mrt.uiautomation.helper.findElementByRId
import com.marriott.mrt.uiautomation.helper.findElementByText
import com.marriott.mrt.uiautomation.pages.accountpages.ShareYourAchievementPage

class ShareYourAchievementPageImpl : ShareYourAchievementPage {

    override fun closeButton(): UiObject {
        return findElementByRId("backButton")
    }

    override fun pageTitle(): UiObject {
        return findElementByText("分享您的成绩")
    }

    override fun shareAchievementDescription(): UiObject {
        return findElementByRId("shareAchievementsDescription")
    }

    override fun statusLevel(): UiObject {
        return findElementByRId("statusLevel")
    }

    override fun totalPointsLabel(): UiObject {
        return findElementByText("总积分")
    }

    override fun totalPoint(): UiObject {
        return findElementByRId("totalPoints")
    }

    override fun nightsThisYearLabel(): UiObject {
        return findElementByText("本年度住宿晚数")
    }

    override fun totalNightsThisYear(): UiObject {
        return findElementByRId("numberOfNightsThisYear")
    }

    override fun loyaltyYearsLabel(): UiObject {
        return findElementByText("加入常客计划的年数")
    }

    override fun numberOfLoyaltyYear(): UiObject {
        return findElementByRId("totalYears")
    }

    override fun lifetimeNightsLabel(): UiObject {
        return findElementByText("加入迄今累积有效房晚")
    }

    override fun numberOfLifetimeNights(): UiObject {
        return findElementByRId("totalLifetimeNights")
    }

    override fun shareButton(): UiObject {
        return findElementByRId("shareButton")
    }
}