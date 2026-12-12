//
//  ReservationSectionPage.swift
//  TripsHarnessApp
//
//  Created by Ryan Tan on 10/6/25.
//

import UITestUtilities

protocol ReservationSectionPage: BasePage {
    // Verification
    @discardableResult
    func verifyReservationText(for element: ReservationSectionElements, with label: String) -> Self
    
    
}
