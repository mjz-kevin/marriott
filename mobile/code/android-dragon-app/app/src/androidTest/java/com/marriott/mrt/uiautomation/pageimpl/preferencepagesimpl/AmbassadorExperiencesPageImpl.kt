package com.marriott.mrt.uiautomation.pageimpl.preferencepagesimpl

import androidx.test.uiautomator.UiObject
import com.marriott.mrt.uiautomation.helper.findElementByRId
import com.marriott.mrt.uiautomation.helper.findElementByRIdAndText
import com.marriott.mrt.uiautomation.helper.findElementByText
import com.marriott.mrt.uiautomation.pages.preferencepages.AmbassadorExperiencesPage

class AmbassadorExperiencesPageImpl : AmbassadorExperiencesPage {


    override fun backButton(): UiObject {
        return findElementByRId("backButton")
    }

    override fun pageTitle(): UiObject {
        return findElementByRIdAndText("pageTitle", "精彩体验")
    }

    override fun pageSubTitle(): UiObject {
        return findElementByText("您喜欢体验哪类活动？")
    }

    override fun sportsLabel(): UiObject {
        return findElementByText("运动比赛")
    }

    override fun selectableButton(text: String): UiObject {
        return findElementByText(text)
    }

    override fun musicLabel(): UiObject {
        return findElementByText("音乐")
    }

    override fun otherEventsLabel(): UiObject {
        return findElementByText("其他活动")
    }

    override fun saveButton(): UiObject {
        return findElementByRId("primaryCTA")
    }
}