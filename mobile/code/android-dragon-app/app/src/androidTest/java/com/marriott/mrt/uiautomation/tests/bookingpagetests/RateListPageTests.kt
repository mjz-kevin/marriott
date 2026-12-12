package com.marriott.mrt.uiautomation.tests.bookingpagetests

import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.bookingpagesimpl.RateListPageImpl
import com.marriott.mrt.uiautomation.pageimpl.signinpagesimpl.JoinMarriottBonvoyPageImpl
import com.marriott.mrt.uiautomation.pageimpl.signinpagesimpl.SignInPageImpl
import com.marriott.mrt.uiautomation.pages.bookingpages.RateListPage
import com.marriott.mrt.uiautomation.pages.signinpages.JoinMarriottBonvoyPage
import com.marriott.mrt.uiautomation.pages.signinpages.SignInPage
import org.junit.Assert
import org.junit.Test

class RateListPageTests : Flows() {


    @Test
    fun rateListPageTest_bottomSheet_verification() {
        accessCartWithItemStub()
        rateListPageAccessAsSignedOutUser()
        val rateListPage: RateListPage = RateListPageImpl()
        rateListPage.selectButton(0).waitForExists(4000)
        rateListPage.selectButton(0).click()

        // Verify the BottomSheet Elements
        Assert.assertTrue(rateListPage.bottomSheetTitle().waitForExists(3000))
        Assert.assertTrue(rateListPage.bottomSheetCloseButton().exists())
        Assert.assertTrue(rateListPage.bottomSheetTitle().text == ("专享会员房价"))
        Assert.assertTrue(
                rateListPage.bottomSheetSubTitle().text == ("您所选择的房价仅供万豪旅享家会员专享。")
        )
        Assert.assertTrue(rateListPage.bottomSheetJoinMarriottButton().exists())
        Assert.assertTrue(rateListPage.bottomSheetSignInButton().exists())

        // Bottom Sheet actions - Join Marriott
        rateListPage.bottomSheetJoinMarriottButton().click()
        val joinMarriott: JoinMarriottBonvoyPage = JoinMarriottBonvoyPageImpl()
        Assert.assertTrue(joinMarriott.pageTitle().waitForExists(4000))
        joinMarriott.closeButton().click()
        // Sign In
        rateListPage.selectButton(0).waitForExists(2000)
        rateListPage.selectButton(0).click()
        rateListPage.bottomSheetSignInButton().waitForExists(2000)
        rateListPage.bottomSheetSignInButton().click()
        val signInPage: SignInPage = SignInPageImpl()
        Assert.assertTrue(signInPage.pageTitle().waitForExists(2000))

    }

    @Test
    fun rateListPageTest_verification() {
        accessNewUserAccountStub()
        accessCartWithItemStub()
        rateListPageAccessAsSignedInUser(newUser, idPhrase1)

        // Verify the Rate list Page Elements
        val rateListPage: RateListPage = RateListPageImpl()
        rateListPage.selectButton(0).waitForExists(4000)
        Assert.assertTrue(rateListPage.backButton().exists())
        Assert.assertTrue(rateListPage.roomType().exists())
        Assert.assertTrue(rateListPage.roomDetailsButton().exists())
        Assert.assertTrue(rateListPage.includeTaxesLabel().exists())
        Assert.assertTrue(rateListPage.includeTaxesAndFeesToggle().exists())
        // Rate Card
        Assert.assertTrue(rateListPage.rateCardTitle(0).exists())
        Assert.assertTrue(rateListPage.rateCardRoomRate(0).exists())
        Assert.assertTrue(rateListPage.rateCardRateDescriptionLabel(0).exists())
        Assert.assertTrue(rateListPage.rateCardTaxesAndFeeLabel(0).exists())
        Assert.assertTrue(rateListPage.rateCardCurrencyPerNightLabel(0).exists())
        Assert.assertTrue(rateListPage.rateDetailsButton(0).exists())
        Assert.assertTrue(rateListPage.rateDetailsIcon(0).exists())
        // Expand bar verification and action
        Assert.assertTrue(rateListPage.rateSectionExpandButton().text == ("显示 3 更多 套餐房价  费率"))
        Assert.assertTrue(rateListPage.rateSectionExpandPlusIcon().exists())
        rateListPage.rateSectionExpandButton().click()
        rateListPage.pageScroll().scrollForward(9)
        Assert.assertTrue(rateListPage.rateSectionExpandButton().text == ("隐藏3条套餐房价 费率"))
        // Scroll to bottom and verify elements
        Assert.assertTrue(rateListPage.bestRateGuaranteedTitle().exists())
        Assert.assertTrue(rateListPage.bestRateGuaranteedIcon().exists())
        Assert.assertTrue(rateListPage.bestRateGuaranteedSubTitle().exists())

    }
}
