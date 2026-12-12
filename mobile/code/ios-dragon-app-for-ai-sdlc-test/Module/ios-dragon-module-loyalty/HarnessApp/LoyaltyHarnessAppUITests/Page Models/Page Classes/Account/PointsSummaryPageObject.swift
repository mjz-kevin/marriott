//
//  PointsSummaryPageObject.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 4/29/25.
//

import UITestUtilities
import XCTest

enum PointsSummaryElements: String, CaseIterable, ElementMappable {
    case totalPointsLabel = "totalPointsLabel"
    case totalPoints = "totalPoints"
    case earnPointsButton = "earnPointsButton"
    case redeemPointsButton = "redeemPointsButton"
    case buyGiftPointsButton = "buyGiftPointsButton"
    case transferPointsButton = "transferPointsButton"

    case validityDate = "validityDate"
    case maintainYourPointsTitle = "maintainYourPointsTitle"
    case maintainYourPointsSubtitle = "maintainYourPointsSubtitle"
    case maintainYourPointsBody = "maintainYourPointsBody"
    case maintainYourPointsBody2 = "maintainYourPointsBody2"
    case loyaltyTermsButton = "loyaltyTermsButton"
    case missingRequestButton = "missingRequestButton"
    case dismissButton = "dismissButton"

    var elementType: XCUIElement.ElementType {
        switch self {
        case .totalPointsLabel, .totalPoints, .maintainYourPointsTitle,
            .maintainYourPointsSubtitle, .maintainYourPointsBody,
            .maintainYourPointsBody2:
            return .staticText
        case .earnPointsButton, .redeemPointsButton, .buyGiftPointsButton,
            .transferPointsButton, .validityDate, .loyaltyTermsButton,
            .missingRequestButton, .dismissButton:
            return .button
        }
    }
}

class PointsSummaryPageObject: BasePageObject<PointsSummaryElements>,
    PointsSummaryPage
{
    var earnPointsImage: XCUIElement {
        return element(.earnPointsButton).images.firstMatch
    }
    var redeemPointsImage: XCUIElement {
        return element(.redeemPointsButton).images.firstMatch
    }
    var buyPointsImage: XCUIElement {
        return element(.buyGiftPointsButton).images.firstMatch
    }
    var transferPointsImage: XCUIElement {
        return element(.transferPointsButton).images.firstMatch
    }

    private var allElements: Set<PointsSummaryElements> {
        Set(PointsSummaryElements.allCases)
    }

    private var expirationDateSheet: Set<PointsSummaryElements> {
        let sheet: Set<PointsSummaryElements> = [
            .validityDate, .maintainYourPointsTitle, .dismissButton,
            .maintainYourPointsSubtitle, .maintainYourPointsBody,
            .maintainYourPointsBody2,
            .loyaltyTermsButton, .missingRequestButton,
        ]
        return sheet
    }

    override func isShowing() throws -> Bool {
        try isShowing(allElements.subtracting(expirationDateSheet))
    }

    @discardableResult
    func verifySummaryText(
        for element: PointsSummaryElements,
        with label: String
    ) -> Self {
        assert(getText(for: element), equals: label)
        return self
    }

    @discardableResult
    func verifySummaryImage(
        for image: PointsSummaryElements,
        with label: String
    ) -> Self {
        switch image {
        case .earnPointsButton:
            assert(earnPointsImage.label, equals: label)
        case .redeemPointsButton:
            assert(redeemPointsImage.label, equals: label)
        case .buyGiftPointsButton:
            assert(buyPointsImage.label, equals: label)
        case .transferPointsButton:
            assert(transferPointsImage.label, equals: label)
        default: break
        }
        return self
    }

    func verifyExpirationSheet() throws -> Self {
        element(.validityDate).forceTap()
        return try assertTrue(isShowing(expirationDateSheet))
    }

    @discardableResult
    func dismissExpirationSheet() -> Self {
        element(.dismissButton).forceTap()
        return self
    }

    @discardableResult
    func dismissWebView() -> Self {
        app.descendant(withType: .button, id: "StopButton").forceTap()
        app.descendant(withType: .button, id: "PageFormatMenuButton").forceTap()
        app.button(withlabel: "格式选项").forceTap()
        //        app.descendant(withType: .other, id: "TopBrowserBar")
        //            .buttons.firstMatch.forceTap()
        //        app.descendant(withType: .button, id: "OpenInSafariButton").forceTap()
        //        OpenInSafariButton
        //        let safari = XCUIApplication(bundleIdentifier: "com.apple.mobilesafari")
        //        let breadCrumb = XCUIApplication(bundleIdentifier: "com.apple.springboard").descendant(withType: .button, id: "breadcrumb")
        //        breadCrumb.forceTap()

        return self
    }

    internal func verifyWebview() -> Self {
        assertTrue(app.webViews.firstMatch.waitForState(.exists, timeout: 15))
        return self
    }

    func verifyWebviewFor(_ item: PointsSummaryElements) -> Self {
        switch item {
        case .loyaltyTermsButton:
            element(item).forceTap()
        case .missingRequestButton:
            element(item).forceTap()
        default: break
        }
        return verifyWebview()
    }
}
