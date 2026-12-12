//
//  LoyaltyCardPageObject.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 4/30/25.
//

import UITestUtilities
import XCTest

public enum LoyaltyCardElements {
    case guestName
    case tier
    case customerNumber
    case pointsSubtitle
    case points
    case qrCodeMessage
    case benefitsButton
    case addToWalletButton
}

class LoyaltyCardPageObject: PageObject, LoyaltyCardPage {
    var dismissButton: XCUIElement { return app.descendant(withType: .button, id: "dismissButton") }
    var bonvoyLogo: XCUIElement { return app.descendant(withType: .image, id: "bonvoyLogo") }
    var guestName: XCUIElement { return app.descendant(withType: .staticText, id: "guestName") }
    var currentTier: XCUIElement { return app.descendant(withType: .staticText, id: "currentTier") }
    var customerNumber: XCUIElement { return app.descendant(withType: .staticText, id: "customerNumber") }
    var loyaltyPointsSubtitle: XCUIElement { return app.descendant(withType: .staticText, id: "loyaltyPointsSubtitle") }
    var showPointsButton: XCUIElement { return app.descendant(withType: .button, id: "showPointsButton") }
    var pointsView: XCUIElement { return app.descendant(withType: .staticText, id: "pointsView") }
    var qrCode: XCUIElement { return app.descendant(withType: .image, id: "qrCode") }
    var scanQRCodeMessage: XCUIElement { return app.descendant(withType: .staticText, id: "scanQRCodeMessage") }
    var loyaltyProgramBenefitsButton: XCUIElement { return app.descendant(withType: .button, id: "loyaltyProgramBenefits") }
    var loyaltyAddToMyWalletButton: XCUIElement { return app.descendant(withType: .button, id: "loyaltyAddToMyWallet") }
    
    override func isShowing() throws -> Bool {
        let elements: Set = [
            dismissButton,
            bonvoyLogo,
            guestName,
            currentTier,
            customerNumber,
            loyaltyPointsSubtitle,
            showPointsButton,
            pointsView,
            qrCode,
            scanQRCodeMessage,
            loyaltyProgramBenefitsButton,
            loyaltyAddToMyWalletButton
        ]
        return elements.allSatisfy { $0.exists }
    }
    
    func getText(for element: LoyaltyCardElements) -> String {
        switch element {
        case .guestName:
            return guestName.label
        case .tier:
            return currentTier.label
        case .customerNumber:
            return customerNumber.label
        case .pointsSubtitle:
            return loyaltyPointsSubtitle.label
        case .points:
            return pointsView.label
        case .qrCodeMessage:
            return scanQRCodeMessage.label
        case .benefitsButton:
            return loyaltyProgramBenefitsButton.label
        case .addToWalletButton:
            return loyaltyAddToMyWalletButton.label
        }
    }
    
    @discardableResult
    func togglePointsView() -> Self {
        showPointsButton.forceTap()
        XCTAssert(pointsView.waitForState(.exists))
        return self
    }
    
    func dismissLoyalty() -> any Page {
        let account = AccountHeadingPageObject(app: app)
        let profile = MyProfilePageObject(app: app)
        dismissButton.forceTap()
        
        return try! account.isShowing() ? account : profile
    }
}
