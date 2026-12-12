package com.marriott.mrt.uiautomation.tests.preferencpagetests

import org.junit.Assert
import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.preferencepagesimpl.FoodAndBeveragePageImpl
import com.marriott.mrt.uiautomation.pageimpl.preferencepagesimpl.PreferencePageBottomSheetPageImpl
import com.marriott.mrt.uiautomation.pageimpl.preferencepagesimpl.PreferencePageImpl
import com.marriott.mrt.uiautomation.pages.preferencepages.FoodAndBeveragePage
import com.marriott.mrt.uiautomation.pages.preferencepages.PreferencePage
import com.marriott.mrt.uiautomation.pages.preferencepages.PreferencePageBottomSheetPage
import org.junit.Test

class FoodAndBeveragePageTests : Flows() {


    @Test
    fun foodAndBeveragePage_elementVerification() {
        accessPlatinumUserAccountStub()
        preferencePageAccessAsSignedInUser(platinumUser, idPhrase1)
        val preferenceBottomNav: PreferencePageBottomSheetPage = PreferencePageBottomSheetPageImpl()
        val preference: PreferencePage = PreferencePageImpl()
        preference.foodAndBeverage().waitForExists(2000)
        stubGpcLookUpsByType("common-GpcLookupsByTypes.json",200)
        preference.foodAndBeverage().click()

        val foodAndBeverageSelectionPage: FoodAndBeveragePage = FoodAndBeveragePageImpl()
        preferenceBottomNav.closeNotificationIfExist()
        // Verify Page Elements
        Assert.assertTrue(foodAndBeverageSelectionPage.pageTitle().waitForExists(2000))
        Assert.assertTrue(foodAndBeverageSelectionPage.backButton().exists())
        //Thread.sleep(900000)
        Assert.assertTrue(foodAndBeverageSelectionPage.pageSubTitle().exists())
        Assert.assertTrue(foodAndBeverageSelectionPage.foodButton().exists())
        Assert.assertTrue(foodAndBeverageSelectionPage.dietaryPreferencesButton().exists())
        Assert.assertTrue(foodAndBeverageSelectionPage.beveragesButton().exists())
        Assert.assertTrue(foodAndBeverageSelectionPage.beerWineSpiritsButton().exists())

    }
}