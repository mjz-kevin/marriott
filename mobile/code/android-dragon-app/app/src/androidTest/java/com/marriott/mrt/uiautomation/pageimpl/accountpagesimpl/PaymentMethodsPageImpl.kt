package com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl

import androidx.test.uiautomator.UiObject
import com.marriott.mrt.uiautomation.helper.findElementByRId
import com.marriott.mrt.uiautomation.helper.findElementByRIdAndInstance
import com.marriott.mrt.uiautomation.pages.accountpages.PaymentMethodsPage

class PaymentMethodsPageImpl : PaymentMethodsPage {

    override fun backButton(): UiObject {
        return findElementByRId("backButton")
    }

    override fun pageTitle(): UiObject {
        return findElementByRId("pageTitle")
    }

    override fun cardTypeImage(instance: Int): UiObject {
        return findElementByRIdAndInstance("cardTypeImage", instance)
    }

    override fun cardNumber(instance: Int): UiObject {
        return findElementByRIdAndInstance("cardNumber", instance)
    }

    override fun cardTypeLabel(instance: Int): UiObject {
        return findElementByRIdAndInstance("cardTypeLabel", instance)
    }

    override fun expirationDate(instance: Int): UiObject {
        return findElementByRIdAndInstance("expireDate", instance)
    }

    override fun primaryCardLabel(): UiObject {
        return findElementByRId("primaryCardLabel")
    }

    override fun expiringSoonWarningText(instance: Int): UiObject {
        return findElementByRIdAndInstance("cardExpireSoonWarningWithDate", instance)
    }

    override fun addCreditCardButton(): UiObject {
        return findElementByRId("addCreditCardButton")
    }
}