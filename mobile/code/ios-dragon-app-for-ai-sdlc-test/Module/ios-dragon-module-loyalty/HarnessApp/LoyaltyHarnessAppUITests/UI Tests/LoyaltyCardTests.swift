//
//  LoyaltyCardTests.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 5/16/25.
//

@testable import Loyalty
import CoreTestUtilities
import UITestUtilities
import XCTest

final class LoyaltyCardTests: TestCase {
    
    var accountPage: AccountPage!
    
    lazy var mockHelper = MockGraphQLHelper.create(withBundle: Bundle(for: type(of: self)))
    
    override func setUp() async throws {
        try mockHelper.setupServer()
        try mockHelper.registerMock(data: MockSignInUserData.user(), for: "iOSChinaSignInUserQuery")
        try mockHelper.registerMock(data: MockGuestProfileData.userProfile(rewardScenario: .ambassadorAccount()), for: "iOSChinaGuestProfileQuery")
        try mockHelper.registerMock(
            data: MockParntershipsAndRelationships.partnership(),
            for: "iOSChinaGetPartnershipsAndRelationshipsQuery")
        try mockHelper.registerMock(data: MockGuestQRCode.eliteUser(), for: "iOSChinaGuestQRCodeQuery")
        mockHelper.configureApp(app)
        
        try await super.setUpWithError()
        let configPage = ConfigPageObject(app: app)
        let startingPage = configPage
            .selectAccount() as? (any LoggedOutPage)
        accountPage = try startingPage?.signIn(with: TestUsers.silverElite.memberNumber, password: TestUsers.silverElite.password)
    }
    
    override func tearDown() async throws {
        try mockHelper.tearDownServer()
        try await super.tearDownWithError()
    }
    
    func testLoyaltyCard() throws {
        // Loyalty Card strings
        let accountName = "CHRIS"
        let tier = "尊贵大使会员"
        let customerNumber = "590832236"
        let loyaltyPointsSubtitle = "总积分"
        let points = "288,695"
        let qrCodeMessage = "在参与活动的酒店和餐厅扫描二维码，赚取或兑换积分"
        let loyaltyBenefitsButtonLabel = "计划礼遇"
        let loyaltyAddToWalletButtonLabel = "加入我的钱包"
        
        var accountHeading = accountPage.viewAccountHeading()
        XCTAssertTrue(try accountHeading.isShowing())
        
        var loyaltyCardPage = accountHeading.tapLoyaltyButton()
        XCTAssertTrue(try loyaltyCardPage.isShowing())
        XCTAssertEqual(loyaltyCardPage.getText(for: .guestName), accountName)
        XCTAssertEqual(loyaltyCardPage.getText(for: .tier), tier)
        XCTAssertEqual(loyaltyCardPage.getText(for: .customerNumber), customerNumber)
        XCTAssertEqual(loyaltyCardPage.getText(for: .pointsSubtitle), loyaltyPointsSubtitle)
        XCTAssertEqual(loyaltyCardPage.getText(for: .points), points)
        XCTAssertEqual(loyaltyCardPage.getText(for: .qrCodeMessage), qrCodeMessage)
        XCTAssertEqual(loyaltyCardPage.getText(for: .pointsSubtitle), loyaltyPointsSubtitle)
        XCTAssertEqual(loyaltyCardPage.getText(for: .benefitsButton), loyaltyBenefitsButtonLabel)
        XCTAssertEqual(loyaltyCardPage.getText(for: .addToWalletButton), loyaltyAddToWalletButtonLabel)
        
        // Toggle points view
        loyaltyCardPage.togglePointsView()
        XCTAssertEqual(loyaltyCardPage.getText(for: .points), "••••••")
        loyaltyCardPage.togglePointsView()
        XCTAssertEqual(loyaltyCardPage.getText(for: .points), points)
        
        // Dismiss page
        accountHeading = loyaltyCardPage.dismissLoyalty() as! (any AccountHeadingPage)
        XCTAssertTrue(try accountHeading.isShowing())
        
        // View Loyalty Card from My Profile
        loyaltyCardPage = accountHeading.tapProfileButton().viewMemberCard()
        XCTAssertTrue(try loyaltyCardPage.isShowing())
        XCTAssertEqual(loyaltyCardPage.getText(for: .guestName), accountName)
        XCTAssertEqual(loyaltyCardPage.getText(for: .tier), tier)
        XCTAssertEqual(loyaltyCardPage.getText(for: .customerNumber), customerNumber)
        XCTAssertEqual(loyaltyCardPage.getText(for: .points), points)
    }
}

