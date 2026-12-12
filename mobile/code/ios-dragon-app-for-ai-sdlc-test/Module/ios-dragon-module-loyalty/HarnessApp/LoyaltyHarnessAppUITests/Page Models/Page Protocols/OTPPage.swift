//
//  OTPPage.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 11/19/25.
//

import UITestUtilities
import XCTest
@testable import Common

protocol OTPPage: HasTooltip {
    // Verification
    @discardableResult
    func verifyOTPText(for pageElement: OTPPageElements, with label: String)
        -> Self

    // Interaction
    func sendCode() -> any ConfirmYourIdentityPage
    @discardableResult
    func viewTooltip() -> Self
}

@MainActor
extension OTPPage {
    @discardableResult
    func verifyToolTip(
        title: String,
        contentLabel: String,
        contactUsButton: String
    ) throws -> Self {
        try assertTrue(isTooltipSheetShowing())
        verifyOTPText(for: .customAppBarTitle, with: title)
        verifyOTPText(for: .guideContentLabel, with: contentLabel)
        verifyOTPText(for: .contactUsButton, with: contactUsButton)
        return self
    }
    
    @discardableResult
    func verifyOTPRequiredScreen(
        title: String,
        infoText: String,
        tooltipLabel: String,
        termsLabel: String,
//        email: String,
        dateRatesLabel: String,
        sendCodeButtonLabel: String
    ) throws -> Self {
        assertIsShowing()
        verifyOTPText(for: .navigationHeaderTitle, with: title)
        verifyOTPText(for: .infoText, with: infoText)
        verifyOTPText(for: .sendCodeLabel, with: tooltipLabel)
        verifyOTPText(for: .termsOfUseButton, with: termsLabel)
//        verifyOTPText(for: .emailRadioButton, with: email.maskedEmail(showingFirst: 2))
        verifyOTPText(for: .dataRatesLabel, with: dateRatesLabel)
        verifyOTPText(for: .sendCodeButton, with: sendCodeButtonLabel)
        return self
    }
    
}
