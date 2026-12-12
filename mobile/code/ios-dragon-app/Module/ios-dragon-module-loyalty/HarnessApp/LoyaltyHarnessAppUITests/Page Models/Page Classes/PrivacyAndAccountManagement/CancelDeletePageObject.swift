//
//  CancelDeletePageObject.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 8/19/25.
//

import UITestUtilities
import XCTest

enum CancelDeleteElements: String, CaseIterable , ElementMappable {
    case navigationHeaderTitle = "navigationHeaderTitle"
    case backButton = "backButton"
    case cancelAccount = "cancelAccount"
    case deleteAccount = "deleteAccount"
    case additionalSupportTitle = "additionalSupportTitle"
    case customerSupport = "customerSupport"
    case listTrailingIcon = "listTrailingIcon"
    
    var elementType: XCUIElement.ElementType {
        switch self {
        case .navigationHeaderTitle, .additionalSupportTitle:
            return .staticText
        case .backButton, .cancelAccount, .deleteAccount, .customerSupport:
            return .button
        case .listTrailingIcon:
            return .image
        }
    }
}

class CancelDeletePageObject: BasePageObject<CancelDeleteElements>, CancelDeletePage {
    
    private var pageElements: Set<CancelDeleteElements> {
        return Set(CancelDeleteElements.allCases)
    }
    
    @discardableResult
    func dismissWebView() -> Self {
        app.descendant(withType: .button, id: "StopButton").forceTap()
        app.descendant(withType: .button, id: "PageFormatMenuButton").forceTap()
        app.button(withlabel: "格式选项").forceTap()
        app.descendant(withType: .other, id: "TopBrowserBar")
            .buttons.firstMatch.forceTap()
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
    
    func verifyWebviewFor(_ item: CancelDeleteElements) -> Self {
        element(item).forceTap()
        return verifyWebview()
    }
    
    func verifyCancelOrDeleteLabels(_ info: CancelOrDeleteModel) throws -> Self {
        try assertTrue(isShowing(pageElements))
        let infoMap: [(String, CancelDeleteElements)] = [
            (info.navigationHeaderTitle, .navigationHeaderTitle),
            (info.cancelAccountText, .cancelAccount),
            (info.deleteAccountText, .deleteAccount),
            (info.additionalSupportTitle, .additionalSupportTitle),
            (info.customerSupportLabel, .customerSupport),
            (info.listTrailingIcon, .listTrailingIcon),
        ]
        infoMap.forEach { (text, elementLabel) in
            assert(getText(for: elementLabel), equals: text)
        }
        return self
    }
    
    func navigateBackToPrivacy() throws -> any PrivacyAccountManagementPage {
        element(.backButton).forceTap()
        return PrivacyAccountManagementPageObject(app: app)
    }
}
