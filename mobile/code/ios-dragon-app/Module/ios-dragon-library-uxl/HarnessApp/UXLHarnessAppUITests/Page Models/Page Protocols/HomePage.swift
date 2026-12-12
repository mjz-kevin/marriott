//
//  HomePage.swift
//  UXLHarnessApp
//
//  Created by Ryan Tan on 3/10/25.
//

import UITestUtilities

protocol HomePage: Page {
    // Verification
    func isLoggedIn() -> Bool
    var getCustomerId: String { get }
    var getAltCustomerId: String { get }
    
    // Interaction
    func goToSignInPage() -> any SignInPage
}
