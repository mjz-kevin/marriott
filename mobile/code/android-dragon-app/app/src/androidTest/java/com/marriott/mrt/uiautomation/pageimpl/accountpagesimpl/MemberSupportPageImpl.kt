package com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl

import androidx.test.uiautomator.UiObject
import com.marriott.mrt.uiautomation.helper.findElementByRId
import com.marriott.mrt.uiautomation.helper.findElementByRIdAndText
import com.marriott.mrt.uiautomation.pages.accountpages.MemberSupportPage

class MemberSupportPageImpl : MemberSupportPage {

    override fun backButton(): UiObject {
        return findElementByRId("backButton")
    }

    override fun pageTitle(): UiObject {
        return findElementByRId("pageTitle")
    }

    override fun visitHelpCenterButton(): UiObject {
        return findElementByRIdAndText("rowTitle", "访问帮助中心")
    }

    override fun giveUsFeedbackButton(): UiObject {
        return findElementByRIdAndText("rowTitle", "向我们提供反馈")
    }

    override fun ambassadorServiceLabel(): UiObject {
        return findElementByRIdAndText("ambassadorServiceLabel","大使服务")
    }

    override fun personalAmbassadorLabel(): UiObject {
        return findElementByRIdAndText("personalAmbassadorTitle","私人大使")
    }

    override fun ambassadorServiceErrorMessage(): UiObject {
        return findElementByRId("serviceErrorMessage")
    }

    override fun callTollFreeLink(): UiObject {
        return findElementByRIdAndText("rowTitle","拨打免费电话")
    }

    override fun emailUsLink(): UiObject {
        return findElementByRIdAndText("rowTitle","通过电子邮件联系我们")
    }

    override fun available247Label(): UiObject {
        return findElementByRId("ambSupportSubTitle")
    }

    override fun anytimeAmbassadorTeamLabel(): UiObject {
        return findElementByRId("ambSupportTitle")
    }

}