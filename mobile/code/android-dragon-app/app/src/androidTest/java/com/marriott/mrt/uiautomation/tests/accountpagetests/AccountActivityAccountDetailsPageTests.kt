package com.marriott.mrt.uiautomation.tests.accountpagetests

import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.AccountActivityAccountDetailsPageImpl
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.AccountActivityPageImpl
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.AccountHubPageImpl
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.HotelBillPageImpl
import com.marriott.mrt.uiautomation.pageimpl.hoteldetailpageimpl.HotelDetailsPageImpl
import com.marriott.mrt.uiautomation.pages.accountpages.AccountActivityAccountDetailsPage
import com.marriott.mrt.uiautomation.pages.accountpages.AccountActivityPage
import com.marriott.mrt.uiautomation.pages.accountpages.AccountHubPage
import com.marriott.mrt.uiautomation.pages.accountpages.HotelBillPage
import com.marriott.mrt.uiautomation.pages.hoteldetailpages.HotelDetailsPage
import org.junit.Assert.assertTrue
import org.junit.Test

class AccountActivityAccountDetailsPageTests : Flows() {

    @Test
    fun accountActivityAccountDetails_verification() {
        accessGoldUserAccountStub()
        stubUserAccountActivity("goldUser-userAccountActivityAvailable.json", 200)
        stubPropertyBasicInformationList("goldUser-propertyBasicInformationForAA.json", 200)
        stubFolios("common-folios.json", 200)
        stubPropertyPhotoTours("common-propertyPhotoTours.json", 200)
        accountHubPageAccessAsSignedInUser(goldUser, idPhrase1)

        val accountHubPage: AccountHubPage = AccountHubPageImpl()
        assertTrue(accountHubPage.memberName().waitForExists(5000))
        accountHubPage.quickAccessAccountActivityButton().click()
        val accountActivity: AccountActivityPage = AccountActivityPageImpl()
        accountActivity.pageTitle().waitForExists(3000)
        accountActivity.activityTileTitle(0).click()

        // Verify the elements on Account Details Page
        val accountDetailsPage: AccountActivityAccountDetailsPage = AccountActivityAccountDetailsPageImpl()
        assertTrue(accountDetailsPage.hotelName().waitForExists(5000))
        assertTrue(accountDetailsPage.backButton().exists())
        assertTrue(accountDetailsPage.favoriteButton().exists())
        assertTrue(accountDetailsPage.date().exists())
        // Points
        assertTrue(accountDetailsPage.nightsLabel().exists())
        assertTrue(accountDetailsPage.numberOfNights().exists())
        assertTrue(accountDetailsPage.pointsEarnedLabel().exists())
        assertTrue(accountDetailsPage.numberOfPointsEarned().text == ("2271点积分"))
        assertTrue(accountDetailsPage.numberOfBasicPoints().exists())
        assertTrue(accountDetailsPage.numberOfEliteMemberRewardsPoints().exists())
        assertTrue(accountDetailsPage.numberOfBonusPoints().exists())
        // Hotel bill tile
        assertTrue(accountDetailsPage.hotelBillLabel(0).exists())
        assertTrue(accountDetailsPage.hotelBillAmount(0).exists())
        assertTrue(accountDetailsPage.hotelBillConfirmationNumber(0).text == ("1Q1F6Y9DRJ"))
        assertTrue(accountDetailsPage.stayAgainButton().exists())
        // Hotel Address
        accountDetailsPage.pageScroll().flingToEnd(5)
        assertTrue(accountDetailsPage.addressLabel().waitForExists(1000))
        assertTrue(accountDetailsPage.hotelAddress().exists())
        assertTrue(accountDetailsPage.hotelPhoneNumber().exists())
        assertTrue(accountDetailsPage.mapButton().exists())
        // Stay again navigation
        accountDetailsPage.stayAgainButton().click()
        val hotelDetail: HotelDetailsPage = HotelDetailsPageImpl()
        assertTrue(hotelDetail.hotelName().waitForExists(4000))
        hotelDetail.backButton().click()
        // navigation back to account Activity Account Details page
        assertTrue(accountDetailsPage.stayAgainButton().waitForExists(5000))
        // Bill Details Navigation
        accountDetailsPage.hotelBillAmount(0).click()
        val hotelBill: HotelBillPage = HotelBillPageImpl()
        assertTrue(hotelBill.pageTitle().waitForExists(5000))
        assertTrue(hotelBill.pageTitle().text == ("酒店账单"))

    }
}