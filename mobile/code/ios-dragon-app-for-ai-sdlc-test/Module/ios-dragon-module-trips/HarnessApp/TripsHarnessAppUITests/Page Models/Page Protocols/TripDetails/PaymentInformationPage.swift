//
//  PaymentInformationPage.swift
//  TripsHarnessApp
//
//  Created by Ryan Tan on 3/29/25.
//

import UITestUtilities

protocol PaymentInformationPage: Page {
    // Verification
    func getText(for element: PaymentInformationElements) -> String
    
    // Interaction
    
}
