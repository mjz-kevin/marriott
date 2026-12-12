package com.marriott.mrt.uiautomation.tests.tripspagetests

import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.tripspagesimpl.FindReservationPageImpl
import com.marriott.mrt.uiautomation.pageimpl.tripspagesimpl.TripsPageImpl
import com.marriott.mrt.uiautomation.pages.tripspages.FindReservationPage
import com.marriott.mrt.uiautomation.pages.tripspages.TripsPage
import org.junit.Assert
import org.junit.Test

class FindReservationPageTests : Flows() {

    @Test
    fun findReservation_elementVerification() {
        accessNewUserAccountStub()
        tripsScreenAccessAsSignedInUser(newUser, idPhrase1)
        val trips: TripsPage = TripsPageImpl()
        // Verify elements on Current screen
        trips.pageTitle().waitForExists(2000)
        trips.missingStayIcon().click()
        trips.bottomSheetFindReservationButton().waitForExists(1000)
        trips.bottomSheetFindReservationButton().click()

        // Verify Find Reservation Page elements
        val findReservation : FindReservationPage = FindReservationPageImpl()
        findReservation.pageTitle().waitForExists(3000)
        Assert.assertTrue(findReservation.pageTitle().text==("查找预订"))
        Assert.assertTrue(findReservation.pageDescription().text==("没有查到预订信息？在此添加订单，查看和管理即将开始的酒店住宿。"))
        Assert.assertTrue(findReservation.firstNameField().exists())
        Assert.assertTrue(findReservation.lastNameField().exists())
        Assert.assertTrue(findReservation.confirmationNumberField().exists())
        Assert.assertTrue(findReservation.confirmationNumberFieldInfoIcon().exists())
        Assert.assertTrue(findReservation.checkInDateField().exists())
        Assert.assertTrue(findReservation.continueButton().exists())

        // Bottom sheet verification
        findReservation.confirmationNumberFieldInfoIcon().click()
        Assert.assertTrue(findReservation.bottomSheetCloseButton().waitForExists(2000))
        Assert.assertTrue(findReservation.bottomSheetTitle().text==("在哪里可以找到？"))
        Assert.assertTrue(findReservation.bottomSheetSubTitle().text==("检查您的万豪确认电子邮件。"))
        Assert.assertTrue(findReservation.bottomSheetInfo().text==("您的万豪确认号码将由 8 位数字组成。"))
        Assert.assertTrue(findReservation.bottomSheetDoneButton().exists())

    }
}