package com.marriott.mrt.uiautomation.pageimpl.signinpagesimpl

import androidx.test.uiautomator.UiObject
import com.marriott.mrt.uiautomation.helper.findElementByRId
import com.marriott.mrt.uiautomation.helper.findElementByText
import com.marriott.mrt.uiautomation.pages.signinpages.NeedHelpSigningPage

class NeedHelpSigningPageImpl : NeedHelpSigningPage {

    override fun backButton(): UiObject {
        return findElementByRId("backButton")
    }

    override fun pageTitle(): UiObject {
        return findElementByText("需要帮助登录？")
    }

    override fun forgotPasswordLabel(): UiObject {
        return findElementByText("忘记密码？")
    }

    override fun forgotPasswordDescription(): UiObject {
        return findElementByText("通过您的手机号码或电子邮件地址重置个人密码。")
    }

    override fun needToActivateYourAccountLabel(): UiObject {
        return findElementByText("需要激活您的账户？")
    }

    override fun needToActivateYourAccountDescription(): UiObject {
        return findElementByText("若您通过电话或在酒店现场加入了万豪旅享家， 请在这里激活您的账户。")
    }

    override fun forgotMemberNumberLabel(): UiObject {
        return findElementByText("忘记会员编号？")
    }

    override fun forgotMemberNumberDescription(): UiObject {
        return findElementByText("通过您的电子邮件地址恢复个人会员编号。")
    }

    override fun forgotEmailLabel(): UiObject {
        return findElementByText("忘记电邮地址？")
    }

    override fun forgotEmailPhoneNumber(): UiObject {
        return findElementByText("请致电400 688 9889联系我们。 ")
    }
    override fun needMoreHelpLabel(): UiObject {
        return findElementByText("需要更多帮助？")
    }

    override fun customerSupport(): UiObject {
        return findElementByText("客户支持")
    }
}