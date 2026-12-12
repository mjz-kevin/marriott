//
//  OTPPageObject.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 11/19/25.
//

import UITestUtilities
import XCTest

enum OTPPageElements: String, CaseIterable, ElementMappable {
    case navigationHeaderTitle, dismissButton
    case infoText, sendCodeLabel, infoIcon
    case otpEmail = "otp_emailRadioButton"
    case emailRadioButton = "otp_emailRadioButton.radioButton"
    case termsOfUseButton, dataRatesLabel
    case sendCodeButton
    
    case otpTooltip
    case guideContentLabel, contactUsButton, customAppBarTitle
    case dismissTooltipButton = "otpTooltip.dismissButton"
    
    var elementType: XCUIElement.ElementType {
        switch self {
            case .dismissButton, .sendCodeButton, .emailRadioButton, .termsOfUseButton, .contactUsButton, .dismissTooltipButton:
                return .button
            case .navigationHeaderTitle, .infoText, .sendCodeLabel, .dataRatesLabel, .guideContentLabel, .customAppBarTitle:
                return .staticText
            case .infoIcon:
                return .image
            case .otpTooltip, .otpEmail:
                return .other
        }
    }
}

class OTPPageObject: BasePageObject<OTPPageElements>, OTPPage {
    
    private var otpElements: Set<OTPPageElements> {
        Set(OTPPageElements.allCases).subtracting(tooltipElements)
    }
    
    private let tooltipElements: Set<OTPPageElements> = [
        .otpTooltip, .guideContentLabel, .contactUsButton, .customAppBarTitle, .dismissTooltipButton
    ]
    
    override func isShowing() throws -> Bool {
        return try isShowing(otpElements)
    }
    
    func verifyOTPText(for pageElement: OTPPageElements, with label: String) -> Self {
        assert(getText(for: pageElement), equals: label)
    }
    
    func sendCode() -> any ConfirmYourIdentityPage {
        element(.emailRadioButton).forceTap()
        element(.sendCodeButton).forceTap()
        return ConfirmYourIdentityPageObject(app: app)
    }
    
    func viewTooltip() -> Self {
        element(.sendCodeLabel).forceTap()
        return self
    }
    
    func isTooltipSheetShowing() throws -> Bool {
        return try isShowing(tooltipElements)
    }
    
    func tapDismisTooltip() -> Self {
        element(.dismissTooltipButton).forceTap()
        return self
    }
}
