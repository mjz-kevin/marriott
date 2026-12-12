package com.marriott.mrt.uiautomation.pageimpl.preferencepagesimpl

import androidx.test.uiautomator.UiObject
import com.marriott.mrt.uiautomation.helper.findElementByRId
import com.marriott.mrt.uiautomation.helper.findElementByText
import com.marriott.mrt.uiautomation.pages.preferencepages.FoodAndBeverageSelectionPage

class FoodAndBeverageSelectionPageImpl : FoodAndBeverageSelectionPage {

    val foodSelectionSubTitle = "选择您最喜欢的食物和美食类型。"
    val dietarySelectionSubTitle = "选择您的任何饮食偏好。"
    val beverageSelectionSubTitle = "选择您喜欢的非酒精饮品。"
    val beerWineSpiritsSelectionSubTitle = "选择您喜欢的酒精饮品。"


    override fun backButton(): UiObject {
        return findElementByRId("backButton")
    }

    override fun pageTitle(titleText: String): UiObject {
        return findElementByText(titleText)
    }

    override fun subtitleText(text: String): UiObject {
        return findElementByText(text)
    }

    override fun itemSelection(text: String): UiObject {
        return findElementByText(text)
    }

    override fun saveButton(): UiObject {
        return findElementByRId("saveButton")
    }
}