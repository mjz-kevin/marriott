//
//  HomePage.swift
//  CommonHarnessAppUITests
//
//  Created by Ryan Tan on 2/19/25.
//

import Foundation
import UITestUtilities

protocol HomePage: Page {
    func tapButtonsRow() -> ButtonsPage
    func tapTokensRow() -> TokensPage
    func tapInputRow() -> InputPage
}
