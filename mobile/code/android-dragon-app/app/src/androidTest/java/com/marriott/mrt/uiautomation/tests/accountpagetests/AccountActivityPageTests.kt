package com.marriott.mrt.uiautomation.tests.accountpagetests

import org.junit.Assert.*
import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.AccountActivityPageImpl
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.AccountHubPageImpl
import com.marriott.mrt.uiautomation.pageimpl.hoteldetailpageimpl.HotelDetailsPageImpl
import com.marriott.mrt.uiautomation.pages.accountpages.AccountActivityPage
import com.marriott.mrt.uiautomation.pages.accountpages.AccountHubPage
import com.marriott.mrt.uiautomation.pages.hoteldetailpages.HotelDetailsPage
import org.junit.Test

class AccountActivityPageTests : Flows() {

    @Test
    fun accountActivity_elementVerification() {
        accessPlatinumUserAccountStub()
        accountHubPageAccessAsSignedInUser(platinumUser, idPhrase1)
        val accountHubPage: AccountHubPage = AccountHubPageImpl()
        assertTrue(accountHubPage.memberName().waitForExists(5000))
        accountHubPage.quickAccessAccountActivityButton().click()
        // Verify the elements in the header
        val accountActivity: AccountActivityPage = AccountActivityPageImpl()
        accountActivity.pageTitle().waitForExists(3000)
        assertTrue(accountActivity.totalPointsLabel().waitForExists(2000))
        assertTrue(accountActivity.totalPoints().exists())
        assertTrue(accountActivity.nightsThisYearLabel().exists())
        assertTrue(accountActivity.totalNights().exists())
        assertTrue(accountActivity.monthDropDownButton().exists())
        assertTrue(accountActivity.typeDropDownButton().exists())
    }

    @Test
    fun accountActivity_newUser() {
        accessNewUserAccountStub()
        accountHubPageAccessAsSignedInUser(newUser, idPhrase1)
        val accountHubPage: AccountHubPage = AccountHubPageImpl()
        assertTrue(accountHubPage.memberName().waitForExists(5000))
        accountHubPage.quickAccessAccountActivityButton().click()
        // Verify the elements in the header
        val accountActivity: AccountActivityPage = AccountActivityPageImpl()
        accountActivity.pageTitle().waitForExists(3000)
        assertTrue(accountActivity.totalPointsLabel().exists())
        assertTrue(accountActivity.totalPoints().exists())
        assertTrue(accountActivity.nightsThisYearLabel().exists())
        assertTrue(accountActivity.totalNights().exists())
        assertTrue(accountActivity.monthDropDownButton().exists())
        assertTrue(accountActivity.typeDropDownButton().exists())
        assertTrue(accountActivity.noActivityText().text == ("未发现活动"))
        assertTrue(accountActivity.missingStayFormLink().exists()) //     *@jira: CNAPP-301

        // Months Drop Down List items
        accountActivity.monthDropDownButton().click()
        assertTrue(accountActivity.monthListItem("最近 12 个月").exists())
        assertTrue(accountActivity.monthListItem("最近 6 个月").exists())
        assertTrue(accountActivity.monthListItem("最近 3 个月").exists())
        assertTrue(accountActivity.monthListItem("当前月份").exists())
        assertTrue(accountActivity.monthListItem("当前年度").exists())
        assertTrue(accountActivity.monthListItem("月计余额").exists())
        accountActivity.monthListItem("最近 6 个月").click()
        // Type Drop Down List items
        accountActivity.typeDropDownButton().click()
        assertTrue(accountActivity.typeListItem("所有类别").waitForExists(2000))
        assertTrue(accountActivity.typeListItem("礼赏").exists())
        assertTrue(accountActivity.typeListItem("酒店住宿").exists())
        assertTrue(accountActivity.typeListItem("奖励").exists())
        assertTrue(accountActivity.typeListItem("奖赏").exists())
        assertTrue(accountActivity.typeListItem("积分迁移").exists())
        assertTrue(accountActivity.typeListItem("徽章").exists())
        assertTrue(accountActivity.typeListItem("活动").exists())
        assertTrue(accountActivity.typeListItem("所有增加项").exists())
        assertTrue(accountActivity.typeListItem("所有扣减项").exists())
        assertTrue(accountActivity.typeListItem("所有符合项").exists())
    }

    @Test
    fun accountActivity_availableActivity() {
        accessGoldUserAccountStub()
        stubUserAccountActivity("goldUser-userAccountActivityAvailable.json", 200)
        stubPropertyBasicInformationList("goldUser-propertyBasicInformationForAA.json", 200)
        stubFolios("common-folios.json", 200)
        accountHubPageAccessAsSignedInUser(goldUser, idPhrase1)

        val accountHubPage: AccountHubPage = AccountHubPageImpl()
        assertTrue(accountHubPage.memberName().waitForExists(5000))
        accountHubPage.quickAccessAccountActivityButton().click()

        // Verify the elements in the header
        val accountActivity: AccountActivityPage = AccountActivityPageImpl()
        accountActivity.pageTitle().waitForExists(3000)
        assertTrue(accountActivity.hotelBillMessage().exists())
        assertTrue(accountActivity.qualifyingActivitiesLabel().exists())
        assertTrue(accountActivity.qualifyingActivitiesStarIcon().exists())
        // Tile elements
        assertTrue(accountActivity.activityTileDate(0).exists())
        assertTrue(accountActivity.activityTileActivityType(0).exists())
        assertTrue(accountActivity.activityTileTitle(0).exists())
        assertTrue(accountActivity.activityTileSubTitle(0).exists())
        assertTrue(accountActivity.activityTileCta(0).exists())
        assertTrue(accountActivity.missingStayFormLink().exists())

        // Check in again button navigation and navigate back to account activity page
        stubPropertyPhotoTours("common-propertyPhotoTours.json", 200)
        accountActivity.activityTileCta(0).click()
        val hotelDetail: HotelDetailsPage = HotelDetailsPageImpl()
        assertTrue(hotelDetail.hotelName().waitForExists(5000))
        hotelDetail.backButton().click()
        accountActivity.pageTitle().waitForExists(3000)

    }
}