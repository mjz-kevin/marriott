//
//  AdditionalInformationPage.swift
//  TripsHarnessApp
//
//  Created by Ryan Tan on 3/29/25.
//

import UITestUtilities

protocol AdditionalInformationPage: Page {
    // Verification
    func areLineDescriptionsShowing() -> Bool
    var getLineTitles: [String] { get }
    var getLineBodies: [String] { get }
    
    // Interaction
}
