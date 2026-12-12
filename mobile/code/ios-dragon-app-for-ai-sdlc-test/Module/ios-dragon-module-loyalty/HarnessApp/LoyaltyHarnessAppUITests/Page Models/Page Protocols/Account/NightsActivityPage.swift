//
//  NightsActivityPage.swift
//  Loyalty
//
//  Created by Ryan Tan on 8/22/25.
//

import UITestUtilities
import XCTest

protocol NightsActivityPage: WebViewPage {
    // Verification
    func verifyPageTitle(_ title: String) throws -> Self
    @discardableResult
    func verifyNightsActivityDetails(_ info: NightsActivityModel) throws -> Self
    @discardableResult
    func verifyNightsActivityText(for element: NightsActivityElements, with label: String) -> Self
    func verifySelectedYearPicker(_ year: String) -> Self
    func verifyWebviewForReportMissingStay() -> Self
    
    // Interaction
    func viewAllAccountActivity() -> AccountActivityPage
    func viewLifetimeStatus() -> any LifetimeStatusPage
    func viewNightsStayedTooltipSheet() -> Self
    func viewBonusNightsTooltipSheet() -> Self
    func dismissInformationSheet() -> Self
    func viewMissingPastStaySheet() -> Self
    func viewBenefits() -> BenefitsPage
}

@MainActor
extension NightsActivityPage {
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
}
