//
//  MemberSupportPage.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 7/10/25.
//

import UITestUtilities

protocol MemberSupportPage: WebViewPage {
    
    // Verification
    func verifyMemberSupportText(for: MemberSupportElements, with label: String) -> Self
    
    // Interactions
    func verifyWebviewFor(_ item: MemberSupportElements) -> Self
    func viewAmbassadorSuppport() -> any AmbassadorSummaryPage
    func navigateBackToAccount() -> AccountPage
}
