package com.marriott.mrt.uiautomation.pageimpl.preferencepagesimpl

import androidx.test.uiautomator.UiObject
import com.marriott.mrt.uiautomation.helper.findElementByRId
import com.marriott.mrt.uiautomation.helper.findElementByRIdAndChildId
import com.marriott.mrt.uiautomation.helper.findElementByText
import com.marriott.mrt.uiautomation.pages.preferencepages.EarningAndRewardsPage

class EarningAndRewardsPageImpl : EarningAndRewardsPage {

    override fun backButton(): UiObject {
        return findElementByRId("backButton")
    }

    override fun pageTitle(): UiObject {
        return findElementByText("赚取与奖励")
    }

    override fun pointsRadioButton(): UiObject {
        return findElementByRId("pointsRadioButton")
    }

    override fun milesRadioButton(): UiObject {
        return findElementByRId("milesRadioButton")
    }

    override fun airlinesPartnerDropDown(): UiObject {
        return findElementByRIdAndChildId("airlineDropDown", "innerTextField")
    }

    override fun frequentFlyerDropDown(): UiObject {
        return findElementByRIdAndChildId("frequentFlyerDropDown", "innerTextField")
    }

    override fun saveButton(): UiObject {
        return findElementByRId("saveButton")
    }
}