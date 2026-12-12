package com.marriott.mrt.uiautomation.tests.bookingpagetests

import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.bookingpagesimpl.RateDetailsPageImpl
import com.marriott.mrt.uiautomation.pageimpl.bookingpagesimpl.RateListPageImpl
import com.marriott.mrt.uiautomation.pageimpl.bookingpagesimpl.ReviewReservationPageImpl
import com.marriott.mrt.uiautomation.pages.bookingpages.RateDetailsPage
import com.marriott.mrt.uiautomation.pages.bookingpages.RateListPage
import com.marriott.mrt.uiautomation.pages.bookingpages.ReviewReservationPage
import org.junit.Assert.*
import org.junit.Test

class RateDetailsPageTests : Flows() {

    @Test
    fun rateDetails_verification() {
        accessNewUserAccountStub()
        accessCartWithItemStub()
        rateListPageAccessAsSignedInUser(newUser, idPhrase1)
        val rateListPage: RateListPage = RateListPageImpl()
        rateListPage.selectButton(0).waitForExists(4000)
        rateListPage.selectButton(0).click()
        val reviewReservation: ReviewReservationPage = ReviewReservationPageImpl()
        reviewReservation.summeryChargesTotalValue().waitForExists(5000)
        reviewReservation.pageScroll().scrollIntoView(reviewReservation.viewRoomRateDetailsButton())
        reviewReservation.viewRoomRateDetailsButton().click()

        // Verify the Rate Details Page Elements
        val rateDetail: RateDetailsPage = RateDetailsPageImpl()

        assertTrue(rateDetail.pageTitle().waitForExists(3000))
        assertTrue(rateDetail.closeButton().exists())

        assertTrue(rateDetail.hotelName().exists())
        assertTrue(rateDetail.longTermStayLabel().exists())
        assertTrue(rateDetail.seeRateDetailsLabel().exists())

        assertTrue(rateDetail.hotelInfoItemTitle("住宿细则").exists())
        assertTrue(rateDetail.hotelInfoItemDescription(0).text==("住宿等于或多于 5 晚。"))

        assertTrue(rateDetail.hotelInfoItemTitle("担保政策").exists())
        assertTrue(rateDetail.hotelInfoItemDescription(1).text==("我们需要您提供信用卡号码来预订客房。"))

        assertTrue(rateDetail.hotelInfoItemTitle("修改您的预订").exists())
        assertTrue(rateDetail.hotelInfoItemDescription(2).text==("如变更预订住宿日期或住宿时长，将可能导致房价发生变化。"))

        assertTrue(rateDetail.hotelInfoItemTitle("取消政策").exists())
        assertTrue(rateDetail.hotelInfoItemDescription(3).text.contains("您可于酒店当地时间夜间"))

        rateDetail.closeButton().click()
        assertTrue(reviewReservation.summeryChargesTotalValue().waitForExists(5000))

    }
}