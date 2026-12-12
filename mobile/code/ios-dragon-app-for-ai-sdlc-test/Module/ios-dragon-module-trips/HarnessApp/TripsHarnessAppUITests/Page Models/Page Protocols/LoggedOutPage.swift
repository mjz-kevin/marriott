//
//  LoggedOutPage.swift
//  TripsHarnessApp
//
//  Created by Ryan Tan on 3/5/25.
//

import UITestUtilities

protocol LoggedOutPage: Page {
    
    // Verification
    func getText(for element: LoggedOutPageElements) -> String
    
    // Interaction
//    func signIn() -> SignInPage
    func signIn(with member: String, password: String) -> any TripsPage
    func findReservation() -> FindReservationPage
    
}
