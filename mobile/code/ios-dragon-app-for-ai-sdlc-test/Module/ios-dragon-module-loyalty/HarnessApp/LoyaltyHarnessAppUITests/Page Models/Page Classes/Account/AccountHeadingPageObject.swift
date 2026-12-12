//
//  AccountHeadingPageObject.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 4/25/25.
//

import UITestUtilities
import XCTest

enum AccountHeadingElements: String, CaseIterable, ElementMappable {
    case accountName = "accountName"
    case profileButton = "profileButton"
    case loyaltyCardButton = "loyaltyCardButton"
    case loyaltyIcon = "loyaltyIcon"
    case keyStationIcon = "keyStationIcon"
    case memberSinceDate = "memberSinceDate"

    var elementType: XCUIElement.ElementType {
        switch self {
        case .accountName, .memberSinceDate:
            return .staticText
        case .profileButton, .loyaltyCardButton:
            return .button
        case .loyaltyIcon, .keyStationIcon:
            return .image
        }
    }
}

class AccountHeadingPageObject: BasePageObject<AccountHeadingElements>,
    AccountHeadingPage
{

    private var allElements: Set<AccountHeadingElements> {
        return Set(AccountHeadingElements.allCases)
    }

    private var headingIcons: Set<AccountHeadingElements> {
        let icons: Set<AccountHeadingElements> = [
            .loyaltyIcon, .keyStationIcon,
        ]
        return icons
    }

    override func isShowing() throws -> Bool {
        try element(.profileButton).waitForExistence(timeout: 1)
            && isShowing(allElements.subtracting(headingIcons))
    }

    @discardableResult
    func verifyHeadingText(
        for element: AccountHeadingElements,
        with label: String
    ) -> Self {
        assert(getText(for: element), equals: label)
        return self
    }

    func tapProfileButton() -> any MyProfilePage {
        element(.profileButton).forceTap()
        return MyProfilePageObject(app: app)
    }

    func tapLoyaltyButton() -> any LoyaltyCardPage {
        element(.loyaltyCardButton).forceTap()
        return LoyaltyCardPageObject(app: app)
    }
}
