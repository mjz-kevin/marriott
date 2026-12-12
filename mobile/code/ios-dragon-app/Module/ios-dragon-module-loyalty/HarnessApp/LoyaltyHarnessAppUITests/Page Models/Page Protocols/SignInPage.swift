//
//  SignInPage.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 4/24/25.
//

import UITestUtilities

protocol SignInPage: Page {
    
    // Interaction
    func loginWith(emailMember: String, password: String) -> AccountPage
}
