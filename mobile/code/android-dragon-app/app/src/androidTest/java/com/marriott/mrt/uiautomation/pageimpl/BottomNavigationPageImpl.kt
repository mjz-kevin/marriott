package com.marriott.mrt.uiautomation.pageimpl

import androidx.test.uiautomator.UiObject
import com.marriott.mrt.uiautomation.helper.findElementByResourceIdAndInstance
import com.marriott.mrt.uiautomation.pages.BottomNavigationPage

class BottomNavigationPageImpl : BottomNavigationPage {
    override fun homeButton(): UiObject {
        return findElementByResourceIdAndInstance("navigation_bar_item_labels_group", 0)
    }

    override fun bookButton(): UiObject {
        return findElementByResourceIdAndInstance("navigation_bar_item_labels_group", 1)
    }

    override fun tripsButton(): UiObject {
        return findElementByResourceIdAndInstance("navigation_bar_item_labels_group", 2)
    }

    override fun wishlistButton(): UiObject {
        return findElementByResourceIdAndInstance("navigation_bar_item_labels_group", 4)
    }

    override fun accountButton(): UiObject {
        return findElementByResourceIdAndInstance("navigation_bar_item_labels_group", 3)
    }
}