//
//  QuickAccessPageObject.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 4/29/25.
//

import UITestUtilities
import XCTest

enum QuickActionElements: String, CaseIterable , ElementMappable {
    case accountActivityButton = "accountActivityButton"
    case rewardsButton = "rewardsButton"
    case tripsButton = "tripsButton"
    case wishlistButton = "wishlistButton"
    case customerSupportButton = "customerSupportButton"
    
    var elementType: XCUIElement.ElementType {
        switch self {
        case .accountActivityButton, .rewardsButton, .tripsButton,
                .wishlistButton, .customerSupportButton:
            return .button
        }
    }
}

class QuickActionPageObject: BasePageObject<QuickActionElements>, QuickActionPage {
    
    // Account Activity
    var accountActivityImage: XCUIElement { return element(.accountActivityButton).images.firstMatch }
    var accountActivityText: XCUIElement { return element(.accountActivityButton).staticTexts.firstMatch }
    
    // Rewards
    var rewardsImage: XCUIElement { return element(.rewardsButton).images.firstMatch }
    var rewardsText: XCUIElement { return element(.rewardsButton).staticTexts.firstMatch }
    
    // Trips
    var tripsImage: XCUIElement { return element(.tripsButton).images.firstMatch }
    var tripsText: XCUIElement { return element(.tripsButton).staticTexts.firstMatch }
    
    // Wishlist
    var wishlistImage: XCUIElement { return element(.wishlistButton).images.firstMatch }
    var wishlistText: XCUIElement { return element(.wishlistButton).staticTexts.firstMatch }
    
    // Customer Support
    var customerSupportImage: XCUIElement { return element(.customerSupportButton).images.firstMatch }
    var customerSupportText: XCUIElement { return element(.customerSupportButton).staticTexts.firstMatch }
    
    private var quickActionButtons: Set<QuickActionElements> = [
        .accountActivityButton, .rewardsButton, .tripsButton,
        .wishlistButton, .customerSupportButton
    ]
    
    override func isShowing() throws -> Bool {
        let elements: Set = [
            element(.accountActivityButton),
            accountActivityImage,
            accountActivityText,
            element(.rewardsButton),
            rewardsImage,
            rewardsText,
            element(.tripsButton),
            tripsImage,
            tripsText,
            element(.wishlistButton),
            wishlistImage,
            wishlistText,
            element(.customerSupportButton),
            customerSupportImage,
            customerSupportText
        ]
        return elements.allSatisfy { $0.exists }
    }
    
    private func verifyCustomerSupport() -> Bool {
        app.scrollTo(element: element(.customerSupportButton), direction: .left, maxScroll: 1)
        let customerSupport = [
            element(.customerSupportButton),
            customerSupportImage,
            customerSupportText
        ]
        return customerSupport.allSatisfy { $0.exists }
    }
    
    func viewAccountActivity() -> AccountActivityPage {
        element(.accountActivityButton).forceTap()
        return AccountActivityPageObject(app: app)
    }
    
    func viewRewards() -> any RewardsPage {
        element(.rewardsButton).forceTap()
        return RewardsPageObject(app: app)
    }
    
    func isRewardsLabelShowing() -> Bool {
        app.descendant(withType: .other, id: "rewardsBadgeLabel").exists
    }
    
    func viewWishlist() -> any WishlistPage {
        element(.wishlistButton).tap()
        return WishlistPageObject(app: app)
    }
    
    func viewMemberSupport() -> any MemberSupportPage {
        element(.customerSupportButton).forceTap()
        return MemberSupportPageObject(app: app)
    }
    
    func verifyQuickAction(button: QuickActionElements, icon: String, with label: String) -> Self {
        assert(getText(for: button), equals: label)
        return self
    }
    
    func verifyRewardsValue(_ value: String? = "") -> Self {
        let rewardsBadge = app.descendant(withType: .other, id: "rewardsBadgeLabel").staticTexts.firstMatch
        if rewardsBadge.exists {
            assert(rewardsBadge.firstMatch.label, equals: value)
        }
        return self
    }
    
    
    
}
