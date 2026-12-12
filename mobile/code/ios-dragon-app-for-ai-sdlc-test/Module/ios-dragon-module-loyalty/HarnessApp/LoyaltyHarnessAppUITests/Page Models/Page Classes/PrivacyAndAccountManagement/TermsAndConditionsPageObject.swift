//
//  TermsAndConditionsPageObject.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 8/19/25.
//

import UITestUtilities
import XCTest

enum TermsAndConditionsElements: String, CaseIterable, ElementMappable {
    case navigationHeaderTitle = "navigationHeaderTitle"
    case backButton = "backButton"
    case termsContent = "termsContent"
    case bulletPoint1 = "bulletPoint1"
    case bulletPoint2 = "bulletPoint2"
    case bulletPoint3 = "bulletPoint3"
    case bulletPoint4 = "bulletPoint4"
    case bulletPoint5 = "bulletPoint5"
    case seeAllTerms = "seeAllTermsButton"
    case seeOtherTerms = "seeOtherTermsButton"
    case termsCTA = "termsCTA"
    
    var elementType: XCUIElement.ElementType {
        switch self {
        case .navigationHeaderTitle, .termsContent,
                .bulletPoint1, .bulletPoint2, .bulletPoint3,
                .bulletPoint4, .bulletPoint5:
            return .staticText
        case .backButton, .seeAllTerms,
                .seeOtherTerms, .termsCTA:
            return .button
        }
    }
}

class TermsAndConditionsPageObject: BasePageObject<TermsAndConditionsElements>, TermsAndConditionPage {
    
    private var pageElements: Set<TermsAndConditionsElements> {
        return Set(TermsAndConditionsElements.allCases)
    }
    
    func verifyPage(title: String, ctaButton: String?) throws -> Self {
        assertTrue(try isShowing(pageElements))
        assert(getText(for: .navigationHeaderTitle), equals: title)
        if let ctaButton = ctaButton {
            assert(getText(for: .termsCTA), equals: ctaButton)
        }
        return self
    }
    
    func verifyPrivacyAccount(item: TermsAndConditionsElements, with label: String) -> Self {
        assert(getText(for: item), equals: label)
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
    
    func verifyWebviewFor(_ item: TermsAndConditionsElements) -> Self {
        element(item).forceTap()
        return verifyWebview()
    }
    
    func verifyTermsTexts(_ info: TermsAndConditionsModel) throws -> Self {
        try assertTrue(isShowing(pageElements))
        let infoMap: [(String, TermsAndConditionsElements)] = [
            (info.termsContent, .termsContent),
            (info.bulletPoint1, .bulletPoint1),
            (info.bulletPoint2, .bulletPoint2),
            (info.bulletPoint3, .bulletPoint3),
            (info.bulletPoint4, .bulletPoint4),
            (info.bulletPoint5, .bulletPoint5),
            (info.seeAllTermsLabel, .seeAllTerms),
            (info.seeOtherTermsLabel, .seeOtherTerms),
            (info.termsCTALabel, .termsCTA)
        ]
        infoMap.forEach { (text, elementLabel) in
            assert(getText(for: elementLabel), equals: text)
        }
        return self
    }
    
    func tapCTA() -> any PrivacyAccountManagementPage {
        element(.termsCTA).forceTap()
        return PrivacyAccountManagementPageObject(app: app)
    }
}
