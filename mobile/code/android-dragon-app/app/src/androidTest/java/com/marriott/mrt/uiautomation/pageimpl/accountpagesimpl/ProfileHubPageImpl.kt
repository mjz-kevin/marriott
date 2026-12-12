package com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl

import androidx.test.uiautomator.UiObject
import androidx.test.uiautomator.UiScrollable
import com.marriott.mrt.uiautomation.helper.findElementByRId
import com.marriott.mrt.uiautomation.helper.findElementByRIdAndChildText
import com.marriott.mrt.uiautomation.helper.findElementByText
import com.marriott.mrt.uiautomation.helper.findScrollableElementByRId
import com.marriott.mrt.uiautomation.pages.accountpages.ProfileHubPage

class ProfileHubPageImpl : ProfileHubPage {

    override fun closeButton(): UiObject {
        return findElementByRId("close")
    }

    override fun statusIcon(): UiObject {
        return findElementByRId("eliteStatus")
    }

    override fun memberName(): UiObject {
        return findElementByRId("memberName")
    }

    override fun memberJoinDate(): UiObject {
        return findElementByRId("memberJoinDate")
    }

    override fun accountNumber(): UiObject {
        return findElementByRId("accountNumber")
    }

    override fun accountNumberCopyButton(): UiObject {
        return findElementByRId("copyNumberIcon")
    }

    override fun lifetimeProgressIcon(): UiObject {
        return findElementByRId("lifetimeIcon")
    }

    override fun lifetimeProgressLabel(): UiObject {
        return findElementByRId("lifetimeProgress")
    }

    override fun myProfileLabel(): UiObject {
        return findElementByText("个人资料")
    }

    override fun lifetimeNights(): UiObject {
        return findElementByRId("nightsCount")
    }

    override fun profileHubScroll(): UiScrollable {
        return findScrollableElementByRId("profileHubScroll")
    }

    override fun signOutWindowSignOutButton(): UiObject {
        return findElementByRId("android:id/button1")
    }

    override fun signOutWindowCancelButton(): UiObject {
        return findElementByRId("android:id/button2")
    }

    override fun signOutWindowTitleText(): UiObject {
        return findElementByText("确定？")
    }

    override fun personalInfo(): UiObject {
        return findElementByText("个人信息")

    }

    override fun memberCard(): UiObject {
        return findElementByText("会员卡")
    }

    override fun preference(): UiObject {
        return findElementByText("偏好")
    }

    override fun settingsLabel(): UiObject {
        return findElementByText("设置")
    }

    override fun paymentMethods(): UiObject {
        return findElementByText("付款方式")
    }

    override fun security(): UiObject {
        return findElementByText("安全")
    }

    override fun memberSupport(): UiObject {
        return findElementByText("会员支持服务")
    }

    override fun privacyAccountManagement(): UiObject {
        return findElementByText("隐私和账户管理")
    }

    override fun signOut(): UiObject {
        return findElementByText("退出")
    }

    override fun licenceDisclosure(): UiObject {
        return findElementByRId("licenseDisclosure")
    }

    override fun disclaimerIcon(): UiObject {
        return findElementByRId("disclaimerButton")
    }

    override fun bottomSheetCloseButton(): UiObject {
        return findElementByRId("close")
    }

    override fun bottomSheetTitle(): UiObject {
        return findElementByRId("bottomSheetTitle")
    }

    override fun bottomSheetDescription(): UiObject {
        return findElementByRId("description")
    }

    override fun bottomSheetFAQLink(): UiObject {
        return findElementByRIdAndChildText("textButton1", "常见问题解答")
    }

    override fun bottomSheetViewICPLink(): UiObject {
        return findElementByRIdAndChildText("textButton2", "查看ICP备案号")
    }
}