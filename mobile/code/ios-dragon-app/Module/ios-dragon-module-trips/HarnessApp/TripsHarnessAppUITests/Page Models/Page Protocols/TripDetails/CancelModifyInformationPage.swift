//
//  CancelModifyInformationPage.swift
//  TripsHarnessApp
//
//  Created by Ryan Tan on 3/29/25.
//

import UITestUtilities

protocol CancelModifyInformationPage: Page {
    // Verification
    func getText(for element: CancelModifyElements) -> String
    
    // Interaction
    @discardableResult func togglePolicy() -> Self
}
