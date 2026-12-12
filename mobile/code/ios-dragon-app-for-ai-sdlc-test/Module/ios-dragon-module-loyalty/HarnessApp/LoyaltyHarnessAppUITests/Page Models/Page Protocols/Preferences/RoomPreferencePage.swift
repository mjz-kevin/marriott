//
//  RoomPreferencePage.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 7/28/25.
//

import UITestUtilities

protocol RoomPreferencePage: BasePage {
    // Verification
    @discardableResult
    func verifyPreferenceText(for element: RoomPreferenceElements, with label: String) -> Self

}

@MainActor
extension RoomPreferencePage {
    @discardableResult
    func verifyPage(title: String, subtitle: String) throws -> Self {
        assertIsShowing()
        verifyPreferenceText(for: .roomPreferenceTitle, with: title)
        verifyPreferenceText(for: .roomPreferenceSubtitle, with: subtitle)
        return self
    }
}
