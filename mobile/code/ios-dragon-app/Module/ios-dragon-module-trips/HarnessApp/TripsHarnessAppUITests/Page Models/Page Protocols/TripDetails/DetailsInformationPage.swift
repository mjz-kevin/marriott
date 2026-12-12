//
//  DetailsInformationPage.swift
//  TripsHarnessApp
//
//  Created by Ryan Tan on 3/29/25.
//

import UITestUtilities

protocol DetailsInformationPage: Page {
    // Verification
    func getText(for element: DetailsInformationElements) -> String
    
    // Interaction
}
