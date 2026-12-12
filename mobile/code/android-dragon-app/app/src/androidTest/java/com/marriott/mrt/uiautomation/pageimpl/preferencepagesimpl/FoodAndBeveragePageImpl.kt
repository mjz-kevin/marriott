package com.marriott.mrt.uiautomation.pageimpl.preferencepagesimpl

import androidx.test.uiautomator.UiObject
import com.marriott.mrt.uiautomation.helper.findElementByRId
import com.marriott.mrt.uiautomation.helper.findElementByText
import com.marriott.mrt.uiautomation.pages.preferencepages.FoodAndBeveragePage

class FoodAndBeveragePageImpl : FoodAndBeveragePage {

    override fun backButton(): UiObject {
        return findElementByRId("backButton")
    }

    override fun pageTitle(): UiObject {
        return findElementByText("餐饮")
    }

    override fun pageSubTitle(): UiObject {
        return findElementByText("请标明您的餐饮偏好。")
    }

    override fun foodButton(): UiObject {
        return findElementByText("餐食")
    }

    override fun dietaryPreferencesButton(): UiObject {
        return findElementByText("饮食偏好")
    }

    override fun beveragesButton(): UiObject {
        return findElementByText("饮品")
    }

    override fun beerWineSpiritsButton(): UiObject {
        return findElementByText("啤酒、葡萄酒和烈酒")
    }
}