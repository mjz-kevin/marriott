//
//  HotelSectionPage.swift
//  TripsHarnessApp
//
//  Created by Ryan Tan on 10/5/25.
//

import UITestUtilities

protocol HotelSectionPage: BasePage {
    // Verification
    @discardableResult
    func verifyHotelText(for element: HotelSectionElements, with label: String) -> Self
    
    // Interaction
    
}
