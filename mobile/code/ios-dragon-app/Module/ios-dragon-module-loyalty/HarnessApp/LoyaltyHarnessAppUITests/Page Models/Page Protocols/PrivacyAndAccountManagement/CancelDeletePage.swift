//
//  CancelDeletePage.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 8/19/25.
//

import UITestUtilities

protocol CancelDeletePage: WebViewPage {
    // Verification
    func verifyCancelOrDeleteLabels(_ info: CancelOrDeleteModel) throws -> Self

    // Interaction
    func verifyWebviewFor(_ item: CancelDeleteElements) -> Self
    func navigateBackToPrivacy() throws -> any PrivacyAccountManagementPage

}
