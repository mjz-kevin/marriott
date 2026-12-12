package com.marriott.mrt.uiautomation.tests.preferencpagetests

import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.preferencepagesimpl.AmbassadorElitePreferencesPageImpl
import com.marriott.mrt.uiautomation.pageimpl.preferencepagesimpl.AmbassadorServicePageImpl
import com.marriott.mrt.uiautomation.pageimpl.preferencepagesimpl.PreferencePageImpl
import com.marriott.mrt.uiautomation.pages.preferencepages.AmbassadorElitePreferencesPage
import com.marriott.mrt.uiautomation.pages.preferencepages.AmbassadorServicePage
import com.marriott.mrt.uiautomation.pages.preferencepages.PreferencePage
import org.junit.Assert
import org.junit.Test

class AmbassadorServicePageTests : Flows() {

    private val ambassadorServiceContactText = "您希望大使服务团队如何联系您？"
    private val bestTimeContactText = "什么时间联系您更合适？"
    private val bookmarkFavoriteHotelText = "通过旅行类型从我们万豪旅享家旗下酒店选择 3 个酒店品牌添加书签。"

    @Test
    fun ambassadorServicePage_elementVerification() {
        accessAmbassadorUserAccountStub()
        preferencePageAccessAsSignedInUser(ambassadorUser, idPhrase2)
        val preference: PreferencePage = PreferencePageImpl()
        Assert.assertTrue(preference.ambassadorPreferences().waitForExists(5000))
        preference.ambassadorPreferences().click()
        val ambassadorPage: AmbassadorElitePreferencesPage = AmbassadorElitePreferencesPageImpl()
        ambassadorPage.closeBottomSheetIfExist()
        ambassadorPage.ambassadorService().click()
        val amService: AmbassadorServicePage = AmbassadorServicePageImpl()
        // Verify the page elements
        Assert.assertTrue(amService.pageTitle().waitForExists(5000))
        Assert.assertTrue(amService.backButton().exists())
        Assert.assertTrue(amService.sectionHeaderText(ambassadorServiceContactText).exists())
        // Radio Buttons
        Assert.assertTrue(amService.emailRadioButtonText().exists())
        Assert.assertTrue(amService.phoneRadioButtonText().exists())
        Assert.assertTrue(amService.bothRadioButtonText().exists())
        Assert.assertTrue(amService.noContactRadioButtonText().exists())
        // Check Boxes
        Assert.assertTrue(amService.sectionHeaderText(bestTimeContactText).exists())
        Assert.assertTrue(amService.morningCheckBoxText().exists())
        Assert.assertTrue(amService.afternoonCheckBoxText().exists())
        Assert.assertTrue(amService.eveningCheckBoxText().exists())
        // Bottom elements
        amService.pageScroll().scrollIntoView(amService.hotelsLogo(1))
        Assert.assertTrue(amService.sectionHeaderText(bookmarkFavoriteHotelText).waitForExists(2000))
        Assert.assertTrue(amService.businessTravelTab().waitForExists(1000))
        Assert.assertTrue(amService.leisureTravelTab().exists())

    }
}