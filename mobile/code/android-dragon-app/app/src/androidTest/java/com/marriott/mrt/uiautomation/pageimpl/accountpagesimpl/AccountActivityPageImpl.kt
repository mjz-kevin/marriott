package com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl

import androidx.test.uiautomator.UiObject
import androidx.test.uiautomator.UiScrollable
import com.marriott.mrt.uiautomation.helper.findElementByRId
import com.marriott.mrt.uiautomation.helper.findElementByRIdAndInstance
import com.marriott.mrt.uiautomation.helper.findElementByText
import com.marriott.mrt.uiautomation.helper.findScrollableElementByRId
import com.marriott.mrt.uiautomation.pages.accountpages.AccountActivityPage

class AccountActivityPageImpl : AccountActivityPage {

    override fun backButton(): UiObject {
        return findElementByRId("backButton")
    }

    override fun shareButton(): UiObject {
        return findElementByRId("ShareButton")
    }

    override fun pageTitle(): UiObject {
        return findElementByText("账户活动")
    }

    override fun totalPointsLabel(): UiObject {
        return findElementByRId("totalPointLabel")
    }

    override fun nightsThisYearLabel(): UiObject {
        return findElementByRId("nightsThisYearLabel")
    }

    override fun totalPoints(): UiObject {
        return findElementByRId("totalPoints")
    }

    override fun totalNights(): UiObject {
        return findElementByRId("numberOfNights")
    }

    override fun monthDropDownButton(): UiObject {
        return findElementByRId("dateDropDown")
    }

    override fun typeDropDownButton(): UiObject {
        return findElementByRId("typeDropDown")
    }

    override fun noActivityText(): UiObject {
        return findElementByRId("noActivityLabel")
    }

    override fun missingStayFormLink(): UiObject {
        return findElementByRId("missingStayOrBillHeader")
    }

    override fun monthListItem(item: String): UiObject {
        return findElementByText(item)
    }

    override fun typeListItem(item: String): UiObject {
        return findElementByText(item)
    }

    override fun hotelBillMessage(): UiObject {
        return findElementByText("遗漏住宿或账单？")
    }

    override fun qualifyingActivitiesLabel(): UiObject {
        return findElementByText("符合资格的活动")
    }

    override fun qualifyingActivitiesStarIcon(): UiObject {
        return findElementByRId("qualifyingActivityStarIcon")
    }

    override fun activityTileDate(instance: Int): UiObject {
        return findElementByRIdAndInstance("tileDate", instance)
    }

    override fun activityTileActivityType(instance: Int): UiObject {
        return findElementByRIdAndInstance("tileActivityType", instance)
    }

    override fun activityTileTitle(instance: Int): UiObject {
        return findElementByRIdAndInstance("tileTitle", instance)
    }

    override fun activityTileSubTitle(instance: Int): UiObject {
        return findElementByRIdAndInstance("tileSubTitle", instance)
    }

    override fun activityTileCta(instance: Int): UiObject {
        return findElementByRIdAndInstance("tileCTA", instance)
    }

    override fun pageScroll(): UiScrollable {
        return findScrollableElementByRId("pageScroll")
    }
}