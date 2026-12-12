package com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl

import androidx.test.uiautomator.UiObject
import androidx.test.uiautomator.UiScrollable
import com.marriott.mrt.uiautomation.helper.findElementByRId
import com.marriott.mrt.uiautomation.helper.findElementByRIdAndInstance
import com.marriott.mrt.uiautomation.helper.findElementByRIdAndText
import com.marriott.mrt.uiautomation.helper.findElementByText
import com.marriott.mrt.uiautomation.helper.findScrollableElementByRId
import com.marriott.mrt.uiautomation.pages.accountpages.HotelBillPage

class HotelBillPageImpl : HotelBillPage {

    override fun backButton(): UiObject {
        return findElementByRId("backButton")
    }

    override fun shareButton(): UiObject {
        return findElementByRId("shareButton")
    }

    override fun hotelName(): UiObject {
        return findElementByRId("overLineText")
    }

    override fun pageTitle(): UiObject {
        return findElementByRId("pageTitle")
    }

    override fun addressLabel(): UiObject {
        return findElementByRId("addressLabel")
    }

    override fun hotelAddress(): UiObject {
        return findElementByRId("hotelAddress")
    }

    override fun hotelPhoneNumber(): UiObject {
        return findElementByRId("hotelPhoneNumber")
    }

    override fun directionIcon(): UiObject {
        return findElementByRId("directionButton")
    }

    override fun guestInformationLabel(): UiObject {
        return findElementByRId("guestInformationLabel")
    }

    override fun guestAddress(): UiObject {
        return findElementByRId("guestAddress")
    }

    override fun checkInLabel(): UiObject {
        return findElementByText("登记入住")
    }

    override fun checkInDate(): UiObject {
        return findElementByRIdAndInstance("value1", 0)
    }

    override fun checkOutLabel(): UiObject {
        return findElementByText("退房")
    }

    override fun checkOutDate(): UiObject {
        return findElementByRIdAndInstance("value2", 0)
    }

    override fun roomNumberLabel(): UiObject {
        return findElementByText("客房号")
    }

    override fun roomNumberValue(): UiObject {
        return findElementByRIdAndInstance("value1", 1)
    }

    override fun guestNumberLabel(): UiObject {
        return findElementByText("宾客编号")
    }

    override fun guestNumberValue(): UiObject {
        return findElementByRIdAndInstance("value2", 1)
    }

    override fun memberNumberLabel(): UiObject {
        return findElementByText("会员编号")
    }

    override fun memberNumberValue(text: String): UiObject {
        return findElementByRIdAndText("value1", text)
    }

    override fun groupNumberLabel(): UiObject {
        return findElementByText("团体编号")
    }

    override fun groupNumberValue(text: String): UiObject {
        return findElementByRIdAndText("value2", text)
    }

    override fun chargesCreditCardLabel(): UiObject {
        return findElementByText("收费/贷记")
    }

    override fun dropDownText(): UiObject {
        return findElementByRId("dropDownText")
    }

    override fun dropDownIcon(): UiObject {
        return findElementByRId("dropDownIcon")
    }

    override fun totalChargesLabel(): UiObject {
        return findElementByText("总消费额")
    }

    override fun totalChargesValue(): UiObject {
        return findElementByRId("totalChargesValue")
    }

    override fun totalBalanceLabel(): UiObject {
        return findElementByText("总余额")
    }

    override fun totalBalanceValue(): UiObject {
        return findElementByRId("totalBalanceValue")
    }

    override fun authenticityOfHotelBillLabel(): UiObject {
        return findElementByText("酒店账单验真")
    }

    override fun authenticityOfHotelBillDescription(): UiObject {
        return findElementByText("万豪国际会保留计入您账户的所有消费及累积数额的正式记录，并将仅以这些记录为准。")
    }

    override fun privacyLabel(): UiObject {
        return findElementByText("隐私")
    }

    override fun privacyDescriptionTextLink(): UiObject {
        return findElementByText("我们非常重视保护您的隐私。如需了解完整详情，请查看隐私声明。")
    }

    override fun marriottBonusPointsLabel(): UiObject {
        return findElementByText("万豪旅享家积分累计")
    }

    override fun marriottBonusPointsDescription(): UiObject {
        return findElementByText("万豪旅享家积分将于住宿完成后 7 天内计入您的账户。")
    }

    override fun questionAboutBillLabel(): UiObject {
        return findElementByText("对账单有疑问？")
    }

    override fun contactHotelDirectlyLink(): UiObject {
        return findElementByRId("autoSizeText")
    }

    override fun pageScroll(): UiScrollable {
        return findScrollableElementByRId("hotelBillPageScroll")
    }
}