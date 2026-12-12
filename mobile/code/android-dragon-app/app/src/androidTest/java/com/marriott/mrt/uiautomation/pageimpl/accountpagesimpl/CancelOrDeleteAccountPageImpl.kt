package com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl

import androidx.test.uiautomator.UiObject
import com.marriott.mrt.uiautomation.helper.findElementByRId
import com.marriott.mrt.uiautomation.helper.findElementByRIdAndText
import com.marriott.mrt.uiautomation.helper.findElementByText
import com.marriott.mrt.uiautomation.pages.accountpages.CancelOrDeleteAccountPage

class CancelOrDeleteAccountPageImpl : CancelOrDeleteAccountPage {

    override fun backButton(): UiObject {
        return findElementByRId("backButton")
    }

    override fun pageTitle(): UiObject {
        return findElementByRId("pageTitle")
    }

    override fun cancelAccountTitle(text: String): UiObject {
        return findElementByRIdAndText("rowTitle", text)
    }

    override fun cancelAccountDescription(text: String): UiObject {
        return findElementByRIdAndText("rowDescription", text)
    }

    override fun deleteAccountTitle(text: String): UiObject {
        return findElementByRIdAndText("rowTitle", text)
    }

    override fun deleteAccountDescription(text: String): UiObject {
        return findElementByRIdAndText("rowDescription", text)
    }

    override fun additionalSupportLabel(): UiObject {
        return findElementByRId("additionalSupportTitle")
    }

    override fun visitHelpCenterLink(): UiObject {
        return findElementByText("访问帮助中心")
    }

    override fun customerSupportLink(): UiObject {
        return findElementByText("客户支持")
    }
}