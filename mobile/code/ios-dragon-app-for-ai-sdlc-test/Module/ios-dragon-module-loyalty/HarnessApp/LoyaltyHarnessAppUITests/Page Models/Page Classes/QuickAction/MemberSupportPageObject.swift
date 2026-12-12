//
//  MemberSupportPageObject.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 7/10/25.
//

import UITestUtilities
import XCTest

enum MemberSupportElements: String, CaseIterable , ElementMappable {
    case navigationHeaderTitle = "navigationHeaderTitle"
    case backButton = "backButton"
    case visitHelpCenterButton = "visitHelpCenterButton"
    case giveFeedBackButton = "giveFeedBackButton"
    case appVersionLabel = "appVersionLabel"
    case disclosureLabel = "disclosureLabel"
    
    var elementType: XCUIElement.ElementType {
        switch self {
        case .navigationHeaderTitle, .appVersionLabel, .disclosureLabel:
            return .staticText
        case .backButton, .visitHelpCenterButton, .giveFeedBackButton:
            return .button
        }
    }
}

class MemberSupportPageObject: BasePageObject<MemberSupportElements>, MemberSupportPage {
    
    private var allElements: Set<MemberSupportElements> {
        Set(MemberSupportElements.allCases)
    }
    
    override func isShowing() throws -> Bool {
        try isShowing(allElements)
    }
    
    func verifyMemberSupportText(for element: MemberSupportElements, with label: String) -> Self {
        assert(getText(for: element), equals: label)
        return self
    }
    
    internal func verifyWebview() -> Self {
        assertTrue(app.webViews.firstMatch.waitForState(.exists, timeout: 15))
        return self
    }
    
    func verifyWebviewFor(_ item: MemberSupportElements) -> Self {
        element(item).forceTap()
        return verifyWebview()
    }
    
    func dismissWebView() -> Self {
        app.descendant(withType: .other, id: "TopBrowserBar")
            .buttons.firstMatch.forceTap()
        return self
    }
    
    func viewAmbassadorSuppport() -> any AmbassadorSummaryPage {
        AmbassadorSummaryPageObject(app: app)
    }
    
    func navigateBackToAccount() -> any AccountPage {
        element(.backButton).forceTap()
        return AccountPageObject(app: app)
    }
}
