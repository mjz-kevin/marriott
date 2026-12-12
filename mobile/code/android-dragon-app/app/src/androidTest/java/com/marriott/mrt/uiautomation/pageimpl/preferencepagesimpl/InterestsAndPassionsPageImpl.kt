package com.marriott.mrt.uiautomation.pageimpl.preferencepagesimpl

import androidx.test.uiautomator.UiObject
import com.marriott.mrt.uiautomation.helper.findElementByRId
import com.marriott.mrt.uiautomation.helper.findElementByText
import com.marriott.mrt.uiautomation.pages.preferencepages.InterestsAndPassionsPage

class InterestsAndPassionsPageImpl : InterestsAndPassionsPage {

    override fun backButton(): UiObject {
        return findElementByRId("backButton")
    }

    override fun pageTitle(): UiObject {
        return findElementByText("兴趣和爱好")
    }

    override fun pageSubTitle(): UiObject {
        return findElementByText("与我们分享您的兴趣和爱好。")
    }

    override fun spaButton(): UiObject {
        return findElementByText("水疗")
    }

    override fun golfButton(): UiObject {
        return findElementByText("高尔夫")
    }

    override fun activitiesButton(): UiObject {
        return findElementByText("活动")
    }

    override fun hobbyButton(): UiObject {
        return findElementByText("爱好")
    }

    override fun fitnessButton(): UiObject {
        return findElementByText("健身")
    }
}