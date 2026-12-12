//
//  PointsSummaryPage.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 4/29/25.
//

import UITestUtilities
import XCTest

protocol PointsSummaryPage: WebViewPage {
    // Verification
    @discardableResult
    func verifySummaryText(for element: PointsSummaryElements, with label: String) -> Self
    @discardableResult
    func verifySummaryImage(for image: PointsSummaryElements, with label: String) -> Self
    func verifyWebviewFor(_ item: PointsSummaryElements) -> Self
    func verifyExpirationSheet() throws -> Self
    
    // Interaction
    @discardableResult
    func dismissExpirationSheet() -> Self
    
}
