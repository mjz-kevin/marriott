//
//  OfferSectionPage.swift
//  TripsHarnessApp
//
//  Created by Ryan Tan on 10/7/25.
//

import UITestUtilities

protocol OfferSectionPage: BasePage {
    // Verification
    @discardableResult
    func verifyOfferText(for element: OfferSectionElements, with label: String) -> Self
    
    
}
