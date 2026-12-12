package com.marriott.mrt.uiautomation.pageimpl.tripspagesimpl

import androidx.test.uiautomator.UiObject
import com.marriott.mrt.uiautomation.helper.findElementByRId
import com.marriott.mrt.uiautomation.pages.tripspages.FindReservationPage

class FindReservationPageImpl : FindReservationPage {

    override fun backButton(): UiObject {
        return findElementByRId("backButton")
    }

    override fun pageTitle(): UiObject {
        return findElementByRId("pageTitle")
    }

    override fun pageDescription(): UiObject {
        return findElementByRId("pageDescription")
    }

    override fun firstNameField(): UiObject {
        return findElementByRId("firstNameField")
    }

    override fun lastNameField(): UiObject {
        return findElementByRId("lastNameField")
    }

    override fun confirmationNumberField(): UiObject {
        return findElementByRId("confirmationNumberField")
    }

    override fun confirmationNumberFieldInfoIcon(): UiObject {
        return findElementByRId("infoIcon")
    }

    override fun checkInDateField(): UiObject {
        return findElementByRId("checkInDateField")
    }

    override fun continueButton(): UiObject {
        return findElementByRId("continueButton")
    }

    override fun bottomSheetTitle(): UiObject {
        return findElementByRId("toolTipTitle")
    }

    override fun bottomSheetSubTitle(): UiObject {
        return findElementByRId("tooltipSubtitle")
    }

    override fun bottomSheetInfo(): UiObject {
        return findElementByRId("tooltipInfo")
    }

    override fun bottomSheetDoneButton(): UiObject {
        return findElementByRId("doneButton")
    }

    override fun bottomSheetCloseButton(): UiObject {
        return findElementByRId("close")
    }
}