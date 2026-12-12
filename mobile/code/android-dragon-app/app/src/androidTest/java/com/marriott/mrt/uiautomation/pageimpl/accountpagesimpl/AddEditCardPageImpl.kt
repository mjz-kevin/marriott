package com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl

import androidx.test.uiautomator.UiObject
import androidx.test.uiautomator.UiScrollable
import com.marriott.mrt.uiautomation.helper.findElementByRId
import com.marriott.mrt.uiautomation.helper.findElementByRIdAndChildId
import com.marriott.mrt.uiautomation.helper.findElementByRIdAndChildText
import com.marriott.mrt.uiautomation.helper.findElementByRIdAndText
import com.marriott.mrt.uiautomation.helper.findElementByText
import com.marriott.mrt.uiautomation.helper.findScrollableElementByRId
import com.marriott.mrt.uiautomation.pages.accountpages.AddEditCardPage

class AddEditCardPageImpl : AddEditCardPage {


    override fun backButton(): UiObject {
        return findElementByRId("backButton")
    }

    override fun pageTitle(): UiObject {
        return findElementByRId("pageTitle")
    }

    override fun scanCardIcon(): UiObject {
        return findElementByRId("scanCardIcon")
    }

    override fun scanYourCardText(): UiObject {
        return findElementByText("扫描您的信用卡")
    }

    override fun creditCardNumberHintText(): UiObject {
        return findElementByRIdAndText("hintText", "信用卡号码")
    }

    override fun creditCardNumberField(): UiObject {
        return findElementByRIdAndChildId("creditCardNumberField", "innerTextField")
    }

    override fun cardTypeField(): UiObject {
        return findElementByRIdAndChildId("cardTypeField", "innerTextField")
    }

    override fun creditCardTypeHintText(): UiObject {
        return findElementByRIdAndText("hintText", "银行卡类型")
    }

    override fun expirationField(): UiObject {
        return findElementByRIdAndChildId("cardExpField", "innerTextField")
    }

    override fun creditCardExpirationHintText(): UiObject {
        return findElementByRIdAndText("hintText", "有效日期（月／年）")
    }

    override fun zipCodeField(): UiObject {
        return findElementByRIdAndChildId("zipCodeField", "innerTextField")
    }

    override fun zipCodeHintText(): UiObject {
        return findElementByRIdAndText("hintText", "邮编")
    }

    override fun purposeField(): UiObject {
        return findElementByRIdAndChildId("purposeField", "innerTextField")
    }

    override fun purposeFieldItem(text: String): UiObject {
        return findElementByText(text)
    }

    override fun purposeHintText(): UiObject {
        return findElementByRIdAndText("hintText", "用途")
    }

    override fun nicknameField(): UiObject {
        return findElementByRIdAndChildId("nickNameField", "innerTextField")
    }

    override fun cardNickNameHintText(): UiObject {
        return findElementByRIdAndText("hintText", "信用卡别称（可选）")
    }

    override fun primaryCardLabel(): UiObject {
        return findElementByRIdAndChildText("primaryCardSwitch", "首选信用卡")
    }

    override fun primaryCardSwitch(): UiObject {
        return findElementByRId("primaryCardSwitch")
    }

    override fun removeCardButton(): UiObject {
        return findElementByRId("removeCardButton")
    }

    override fun agreementNote(): UiObject {
        return findElementByRId("agreementNote")
    }

    override fun doneButton(): UiObject {
        return findElementByRId("doneButton")
    }

    override fun pageScroll(): UiScrollable {
        return findScrollableElementByRId("pageScroll")
    }

    override fun errorMessage(): UiObject {
        return findElementByText(
                "信用卡号、有效日期、邮政编码或 CVV 号码无效。如果您确定这些数字输入无误，请尝试使用新卡或致电信用卡背面的电话号码寻求帮助。"
        )
    }
}