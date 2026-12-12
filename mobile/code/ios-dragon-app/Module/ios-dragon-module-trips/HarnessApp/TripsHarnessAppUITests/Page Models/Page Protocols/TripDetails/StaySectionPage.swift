//
//  StaySectionPage.swift
//  TripsHarnessApp
//
//  Created by Ryan Tan on 10/4/25.
//

import UITestUtilities

protocol StaySectionPage: BasePage {
    // Verification
    @discardableResult
    func verifyStayText(for element: StaySectionElements, with label: String) -> Self
    func verifyQuickActionOrder(_ buttons: [StaySectionElements]) -> Self
    
    // Interaction
    
}
