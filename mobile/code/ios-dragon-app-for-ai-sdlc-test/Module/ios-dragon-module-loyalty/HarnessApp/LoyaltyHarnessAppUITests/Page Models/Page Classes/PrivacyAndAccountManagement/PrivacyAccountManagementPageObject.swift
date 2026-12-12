//
//  PrivacyAccountManagementPageObject.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 8/15/25.
//

import UITestUtilities
import XCTest

enum PrivacyAccountManagementElements: String, CaseIterable, ElementMappable {
    case navigationHeaderTitle = "navigationHeaderTitle"
    case backButton = "backButton"
    case privacyStatement = "privacyStatement"
    case dataPrivacyCenter = "dataPrivacyCenter"
    case termsAndConditions = "termsAndConditions"
    case cancelOrDeleteAccount = "cancelOrDeleteAccount"
    case personalizedRecommendation = "personalizedRecommendation"
    
    // TODO: Need more buttons?
    var elementType: XCUIElement.ElementType {
        switch self {
        case .navigationHeaderTitle:
            return .staticText
        case .backButton, .privacyStatement, .dataPrivacyCenter,
                .termsAndConditions, .cancelOrDeleteAccount, .personalizedRecommendation:
            return .button
        }
    }
}

class PrivacyAccountManagementPageObject: BasePageObject<PrivacyAccountManagementElements>, PrivacyAccountManagementPage {
    
    private var pageElements: Set<PrivacyAccountManagementElements> {
        return Set(PrivacyAccountManagementElements.allCases)
    }
    
    func verifyPage(title: String, ctaButton: String? = nil) throws -> Self {
        assertTrue(try isShowing(pageElements))
        assert(getText(for: .navigationHeaderTitle), equals: title)
        return self
    }
    
    func verifyPrivacyElementLabels(_ info: PrivacyAccountManagementModel) throws -> Self {
        try assertTrue(isShowing(pageElements))
        let infoMap: [(String, PrivacyAccountManagementElements)] = [
            (info.navigationHeaderTitle, .navigationHeaderTitle),
            (info.privacyStatementLabel, .privacyStatement),
            (info.dataPrivacyCenterLabel, .dataPrivacyCenter),
            (info.termsAndConditionsLabel, .termsAndConditions),
            (info.cancelOrDeleteAccountLabel, .cancelOrDeleteAccount),
            (info.personalizedRecommendationLabel, .personalizedRecommendation)
        ]
        infoMap.forEach { (text, elementLabel) in
            assert(getText(for: elementLabel), equals: text)
        }
        return self
    }
    
    func verifyPrivacyAccount(item: PrivacyAccountManagementElements, with label: String) -> Self {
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
    
    func verifyWebviewFor(_ item: PrivacyAccountManagementElements) -> Self {
        element(item).staticTexts.firstMatch.forceTap()
        return verifyWebview()
    }
    
    func viewTermsAndConditions() -> any TermsAndConditionPage {
        element(.termsAndConditions).staticTexts.firstMatch.forceTap()
        return TermsAndConditionsPageObject(app: app)
    }
    
    func viewCancelOrDelete() -> any CancelDeletePage {
        element(.cancelOrDeleteAccount).staticTexts.firstMatch.forceTap()
        return CancelDeletePageObject(app: app)
    }
    
    func viewPersonalizedRec() -> any PersonalizedRecommendationPage {
        element(.personalizedRecommendation).staticTexts.firstMatch.forceTap()
        return PersonalizedRecommendationPageObject(app: app)
    }
}
