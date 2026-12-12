//
//  FindReservationsTests.swift
//  TripsHarnessAppUITests
//
//  Created by Ryan Tan on 3/5/25.
//

import UITestUtilities
import CoreTestUtilities
import XCTest

final class FindReservationsTests: TestCase {

    var loggedOutPage: LoggedOutPage!
    lazy var mockHelper = MockGraphQLHelper.create(
        withBundle: Bundle(for: type(of: self))
    )
    
    override func setUp() async throws {
        try mockHelper.setupServer()
        
        mockHelper.configureApp(app)
        try await super.setUpWithError()
                
        let configPage = ConfigPageObject(app: app)
        loggedOutPage = configPage
            .logOut()
            .selectTrips() as? LoggedOutPage
        
    }
    
    override func tearDown() async throws {
        try mockHelper.tearDownServer()
        try await super.tearDownWithError()
    }
    
    
    // Logged out strings
    let loggedOutBody = "立即加入并保存行程信息，享用手机房卡、客房用餐及更多礼遇。"
    let loggedOutSubtitle = "欢享非凡旅行"
    let signInButton = "登录"
    let findReservationButton = "查找现有预订"
    
    // Find Reservation out strings
    let title = "查找预订"
    let body = "没有查到预订信息？在此添加订单，查看和管理即将开始的酒店住宿。"
    let subtext = "通过万豪国际官方渠道完成的预订仅含预订编号。"
    let confirmationError = "确认号码应为8位数字"
    let firstName = "名字"
    let lastName = "姓氏"
    let confirmatioNumber = "万豪确认号码"
    let checkInDateLabel = "入住日期"
    let checkInDate = Calendar.current.date(byAdding: .day, value: -7, to: Date())!
    let errorToastMessage = "对不起，我们无法找到该预订。请重试。"
    let secondErrorToastMessage = "如需帮助，请致电 +1 800-468-4000 联系客服中心。"
    
    func testFindReservationsPageErrors() throws {
        /// https://marriottcloud.atlassian.net/browse/GTI-2820
        
        // Given: Users do NOT log in with valid credentials and visit as guest
        loggedOutPage.assertIsShowing()
            .assert(loggedOutPage.getText(for: .body), equals: loggedOutBody)
            .assert(loggedOutPage.getText(for: .subtitle), equals: loggedOutSubtitle)
            .assert(loggedOutPage.getText(for: .signInButton), equals: signInButton)
            .assert(loggedOutPage.getText(for: .findReservationButton), equals: findReservationButton)
        
        // When: Users click on the 'Trips' at the bottom
        // And: Users click on 'Find Existing Reservation->
        let findReservationPage = loggedOutPage.findReservation()
        
        // Then: Find a Reservation page should be displayed
        findReservationPage.assertIsShowing()
            .assert(findReservationPage.getText(for: .header), equals: title)
            .assert(findReservationPage.getText(for: .body), equals: body)
                
        // Check Textfields
            .assert(findReservationPage.getPlaceholderText(for: .firstName), equals: firstName)
            .assert(findReservationPage.getPlaceholderText(for: .lastName), equals: lastName)
            .assert(findReservationPage.getPlaceholderText(for: .confirmation), equals: confirmatioNumber)
            .assert(findReservationPage.getPlaceholderText(for: .date), equals: checkInDateLabel)
            .assertFalse(findReservationPage.isConfirmationSubtextShowing()) // No subtext until tapped, verification below
            .assert(findReservationPage.getText(for: .subtext), equals: subtext)
        
        // When: the user clicks on Continue and any of the fields aren’t filled out
        // Then: the first missing field will be focused and the soft keyboard will show
        findReservationPage.enterConfirmationNumber("A")
            .assertTrue(findReservationPage.isConfirmationErrorShowing())
        
        findReservationPage.enterConfirmationNumber("1")
            .assertTrue(findReservationPage.isConfirmationErrorShowing())
        
        findReservationPage.enterConfirmationNumber("12345678")
            .assertFalse(findReservationPage.isConfirmationErrorShowing())
        
        findReservationPage.enterConfirmationNumber("123456789")
            .assertTrue(findReservationPage.isConfirmationErrorShowing())
            .assert(findReservationPage.getText(for: .confirmationError), equals: confirmationError)
            .assertFalse(findReservationPage.isContinueButtonEnabled())
        
        // When: the user input a incorrect reservation number and click on Continue
        // Then: an error message should be popped up
        try mockHelper.registerMock(data: MockDragonOrderByFactorData.findReservationError(), for: "DragonOrderByFactor")
        findReservationPage.findReservationFor(firstName: "A", lastName: "B", confirmationNumber: "12345678", checkinDate: checkInDate)
            .viewFindReservationError(message: errorToastMessage)
        
        // View second error
            .viewFindReservationError(message: secondErrorToastMessage)
        
    }
    
    func testFindReservationsPage() throws {
                
        // When: the user clicks on Continue and all the fields are filled out with valid content
        // Then: the corresponding result should be displayed
        foundBug("Crashing on search", "Needs to be implemented") {
            let findReservationPage = loggedOutPage.findReservation()
                mockHelper.loadMock(named: "DragonOrderByFactor")
                findReservationPage.findReservationFor(firstName: "A", lastName: "B", confirmationNumber: "12345678", checkinDate: checkInDate)
                .sendEntry()
                .viewFindReservationError(message: errorToastMessage)
        }
    }
}
