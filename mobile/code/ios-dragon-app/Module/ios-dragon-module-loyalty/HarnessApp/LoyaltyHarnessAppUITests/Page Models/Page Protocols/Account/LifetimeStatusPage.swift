//
//  LifetimeStatusPage.swift
//  Loyalty
//
//  Created by Ryan Tan on 8/25/25.
//

import UITestUtilities

protocol LifetimeStatusPage: BasePage {
    // Verification
    func verifyPageTitle(_ title: String) throws -> Self
    @discardableResult
    func verifyLifetimeStatusText(for element: LifetimeStatusElements, with label: String) -> Self
    
    // Interaction
    func navigateBackToNightsActivity() -> any NightsActivityPage
    @discardableResult
    func viewAchievementShareSheet() -> Self
    @discardableResult
    func tapShareCta() -> Self
    @discardableResult
    func dismissShareCta() -> Self
}

@MainActor
extension LifetimeStatusPage {
    @discardableResult
    func verifyShareSheet(title: String,
                          message: String,
                          ctaLabel: String) -> Self {
        viewAchievementShareSheet()
        verifyLifetimeStatusText(for: .shareTitle, with: title)
        verifyLifetimeStatusText(for: .shareMessage, with: message)
        verifyLifetimeStatusText(for: .shareSheetCTA, with: ctaLabel)
        return self
    }
    
    @discardableResult
    func verifyActivityShareSheet(_ navId: String) -> Self {
        let activityNav = app.descendant(withType: .navigationBar, id: navId)
        tapShareCta()
        assertTrue(activityNav.waitForState(.exists, timeout: 3))
        app.descendant(withType: .button, id: "header.closeButton").forceTap()
        return self
    }
}
