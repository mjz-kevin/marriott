//
//  TripsBaseTest.swift
//  TripsHarnessApp
//
//  Created by Ryan Tan on 9/23/25.
//

import CoreTestUtilities
import UITestUtilities
import XCTest

class TripsBaseTest: TestCase {

    var tripsPage: (any TripsPage)!
    lazy var mockHelper = MockGraphQLHelper.create(
        withBundle: Bundle(for: type(of: self))
    )

    override func setUp() async throws {

        try? mockHelper.setupServer()
        try mockHelper.registerMock(
            data: MockSignInUserData.ambassadorUser(),
            for: "DragonSignInUser"
        )
        
        try mockHelper.registerMock(
            data: MockGuestProfileData.userProfile(rewardScenario: .lifetimeTitanium()),
            for: "dragonGuestProfile"
        )
        
        try mockHelper.registerMock(
            data: MockTripsData.mockDragonTripData(
                orderScenario: CommerceOrderScenario.multipleUpcomingReservation()
            ),
            for: "DragonBasicTrips"
        )
        try mockHelper.registerMock(data: MockDragonPropertyBasicInformationData.newYorkMarquis(), for: "DragonPropertyBasicInformation", variables: [
            "marshaCode": "NYCMQ",
            "useDacMedia": false
        ])
        
        try mockHelper.registerMock(data: MockDragonPropertyBasicInformationData.seGrowth(), for: "DragonPropertyBasicInformation", variables: [
            "marshaCode": "AQASE",
            "useDacMedia": false
        ])
                
        // Checkout Eligible
        try mockHelper.registerMock(data: MockDragonStayData.checkOutEligble(), for: "DragonStay", variables: [
            "confirmationNumber": "80130087",
            "orderId": "80130087",
            "useCommerce": true
        ])
        
        try mockHelper.registerMock(data: MockDragonGuestServicesData.services("80130087"), for: "DragonGuestServices", variables: [
            "confirmationNumber": "80130087",
            "orderId": "80130087",
            "useCommerce": true
        ])
        
        // In stay
        try mockHelper.registerMock(data: MockDragonStayData.inStay(), for: "DragonStay", variables: [
            "confirmationNumber": "80131968",
            "orderId": "80131968",
            "useCommerce": true
        ])
        
        try mockHelper.registerMock(data: MockDragonGuestServicesData.services("80131968"), for: "DragonGuestServices", variables: [
            "confirmationNumber": "80131968",
            "orderId": "80131968",
            "useCommerce": true
        ])
        
        // Day of
        try mockHelper.registerMock(data: MockDragonStayData.dayOf(), for: "DragonStay", variables: [
            "confirmationNumber": "80131135",
            "orderId": "80131135",
            "useCommerce": true
        ])
        
        mockHelper.loadMock(named: "DragonPropertyBasicInformationList")
        mockHelper.loadMock(named: "DragonRoom")
        mockHelper.loadMock(named: "DragonAwards")
        mockHelper.loadMock(named: "DragonPropertyRestaurantsQuery")
        
        mockHelper.configureApp(app)
        try await super.setUpWithError()
        let configPage = ConfigPageObject(app: app)
        let startingPage =
            configPage
            .logOut(true)
            .selectTrips() as? LoggedOutPage
        tripsPage =
            startingPage?.signIn(
                with: TestUsers.silverElite.memberNumber,
                password: TestUsers.silverElite.password
            ) as? (any TripsPage)
    }

    override func tearDown() async throws {
        try mockHelper.tearDownServer()
        try await super.tearDownWithError()
    }

    // Current Stay Card
    let notificationsButton = "Bell"
    let tripDetailsButtonIcon = "List View"
    let tripDetailsButtonTitle = "行程详情"
    let requestServicesIcon = "Service Request"
    let requestServicesTitle = "服务"
    let messageIcon = "Chat"
    let messageTitle = "消息"
    let getDirectionsButtonIcon = "Directions"
    let getDirectionsButtonTitle = "地图与导航"
    let checkOutButtonIcon = "Checkout"
    let checkOutButtonTitle = "退房"
    let shareButtonIcon = "Share-iOS"
    let shareButtonTitle = "分享"
    let callUsButtonIcon = "Phone"
    let callUsButtonTitle = "致电"
    
    let checkInButtonIcon = "Checkin"
    let checkInButtonTitle = "登记入住"
    let modifyReservationButtonIcon = "Edit"
    let modifyReservationButtonTitle = "修改预订"
    
    // Checkout Eligible
    let checkoutStatusBadgeText = "checkOutEligible"
    let checkoutBrandLogoImage = "Marriott"
    let checkoutPropertyText = "纽约马奎斯万豪酒店"
    let checkoutStayDate =
        "\(TripTestDates.dateRangeFormat(.yesterday)("M月d日", "d日", duration: 86400, separator: "至"))"
    
    // In Stay
    let inStayStatusBadgeText = "inStay"
    let inStayBrandLogoImage = "Series by Marriott"
    let inStayPropertyText = "SE Growth Test Hotel"
    let inStayDate =
        "\(TripTestDates.dateRangeFormat(.yesterday)("M月d日", "d日", duration: 86400 * 5, separator: "至"))"
    
    // Check In Eligible
    let checkInEligibleStatusBadgeText = "dayOfArrival"
    let checkInEligibleBrandLogoImage = "JW Marriott"
    let checkInEligiblePropertyText = "上海明天广场 JW 万豪酒店"
    let checkInEligibleDate =
        "\(TripTestDates.dateRangeFormat(.tomorrow)("M月d日", "d日", duration: 86400 * 2, separator: "至")) 2 晚"
    let checkInEligibleConfirmationNumberLabel = "确认编号: 80131135"
    
    // Pre-Arrival
    let preArrivalStatusBadgeText = "future"
    let preArrivalBrandLogoImage = "Autograph Collection"
    let preArrivalPropertyText = "The Cosmopolitan of Las Vegas, Autograph Collection"
    let preArrivalDate =
        "\(TripTestDates.dateRangeFormat(.nextWeek)("M月d日", "d日", duration: 86400 * 3, separator: "至")) 3 晚"
    let confirmationNumberLabel = "确认编号: 80047925"

    // Past Stay Card
    let pastStatusBadgeText = "past"
    let favoriteOverlayButton = "Heart Outline"
    let hotelBillButtonTitle = "酒店账单"
    let rebookButtonTitle = "再次预定"
    let pastStayDate =
        "\(TripTestDates.dateRangeFormat(.pastMonth)("M月d日", "d日", duration: 86400, separator: "至")) 1 晚"

    // Cancelled Stay Card
    let cancelledPropertyText = "纽约马奎斯万豪酒店"
    let cancelledStayDate =
        "\(TripTestDates.dateRangeFormat(.nextWeek)("M月d日", "d日", duration: 86400, separator: "至")) 1 晚"
    let cancelledConfirmationNumberLabel = "确认编号: 80104049"

    // Details
    let propertName = "Delta Hotels Riviera Nayarit, An All-Inclusive Resort"
    let header = "Reservation Details"
    //        let confirmationNumber = "CONFIRMATION NO. 80003424"
    let tripDuration = "Apr 21 - 22 (1 Night)"
    //        let roomInfo = "All-Inclusive, Guest room, 1 King, Sofa bed, Balcony"
    let awardsText = "Request Nightly Upgrade Award(s)"
    let upgradeText = "Upgrade Your Room"

    // Payment
    let paymentSectionHeader = "Payment Information"
    let costTitle = "Total Cost"
    let amountTotal = "369.00"
    //        let currency = "USD"
    let summaryCharges = "Summary of Charges"
    let payment = "Business Card"
    //        let lastFour = "**** 4242"
    //        let creditCardImage = "BonvoyCreditCard"
    let creditTitle = "Earn 75,000 Points"
    let creditCardBody = "With the Bonvoy Brilliant Amex Card.\nTerms Apply"
    let creditButtonLabel = "Learn More"

    // Cancel Modify
    let cancelModifyHeader = "Cancellation and Modification Policy"
    let cancelModifyNote =
        "Please note that any change in the length or dates of a reservation may result in a rate change. Modify your reservation or add another room until August 8. Free cancelation on or by lorem ipsum. Please note that any change in the length or dates of a reservation may result in a rate change. Modify your reservation or add another room until August 8. Free cancelation on or by lorem ipsum."
    let expandToggle = "More"
    let collapseToggle = "Less"
    let bookAnotherRoomTitle = "Book Another Room"
    let modifyDatesTitle = "Modify Dates"
    let cancelReservationTitle = "Cancel Reservation"
    
}
