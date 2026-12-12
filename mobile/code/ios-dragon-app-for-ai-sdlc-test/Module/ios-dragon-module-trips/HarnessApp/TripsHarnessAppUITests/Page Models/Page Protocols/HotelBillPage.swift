//
//  HotelBillPage.swift
//  TripsHarnessApp
//
//  Created by Ryan Tan on 10/2/25.
//

import UITestUtilities

protocol HotelBillPage: BasePage {
    
    // Verification
    func verifyText(for element: HotelBillElements, with label: String) -> Self
    
    // Interaction
    func callContact() -> Self
    func navigateBack() -> any TripCardPage
    
}
