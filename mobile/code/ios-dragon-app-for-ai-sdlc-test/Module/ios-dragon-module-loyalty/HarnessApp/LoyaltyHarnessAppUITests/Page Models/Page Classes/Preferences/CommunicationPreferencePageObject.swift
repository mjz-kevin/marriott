//
//  CommunicationPreferencePageObject.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 7/29/25.
//

import UITestUtilities
import XCTest

public enum CommunicationElements: String, CaseIterable, ElementMappable {
    case navigationHeaderTitle = "navigationHeaderTitle"
    case saveButton = "saveButton"

    case accountTripNotificationsTitle = "accountTripNotificationsTitle"
    case accountTripNotificationsBody = "accountTripNotificationsBody"
    case accountSmsToggle = "accountSmsToggle"
    /*, accountPnsToggle*/
    case marriottGroupOffersTitle = "marriottGroupOffersTitle"
    case marriottGroupOffersBody = "marriottGroupOffersBody"

    case emailToggle = "emailToggle"
    case emailHeading = "emailToggle.listSwitchHeading"
    case emailSwitch = "emailToggle.listSwitch"

    case marketingSmsToggle = "marketingSmsToggle"
    case marketingSmsHeading = "marketingSmsToggle.listSwitchHeading"
    case marketingSmsSwitch = "marketingSmsToggle.listSwitch"

    case postalMailToggle = "postalMailToggle"
    case postalMailHeading = "postalMailToggle.listSwitchHeading"
    case postalMailSwitch = "postalMailToggle.listSwitch"

    case authorizedLicenseEmailToggle = "authorizedLicenseEmailToggle"
    case authorizedLicenseHeading =
        "authorizedLicenseEmailToggle.listSwitchHeading"
    case authorizedLicenseBody = "authorizedLicenseEmailToggle.listSwitchBody"
    case authorizedLicenseSwitch = "authorizedLicenseEmailToggle.listSwitch"

    case targetedAdvertisingToggle = "targetedAdvertisingToggle"
    case targetedAdvertisingHeading =
        "targetedAdvertisingToggle.listSwitchHeading"
    case targetedAdvertisingBody = "targetedAdvertisingToggle.listSwitchBody"
    case targetedAdvertisingSwitch = "targetedAdvertisingToggle.listSwitch"

    case shareOpinionToggle = "shareOpinionToggle"
    case shareOpinionHeading = "shareOpinionToggle.listSwitchHeading"
    case shareOpinionBody = "shareOpinionToggle.listSwitchBody"
    case shareOpinionSwitch = "shareOpinionToggle.listSwitch"

    case personalizationToggle = "personalizationToggle"
    case personalizationHeading = "personalizationToggle.listSwitchHeading"
    case personalizationBody = "personalizationToggle.listSwitchBody"
    case personalizationSwitch = "personalizationToggle.listSwitch"

    public var elementType: XCUIElement.ElementType {
        switch self {
        case .accountTripNotificationsTitle, .accountTripNotificationsBody,
            .marriottGroupOffersTitle, .marriottGroupOffersBody, .emailHeading,
            .marketingSmsHeading, .postalMailHeading, .authorizedLicenseHeading,
            .authorizedLicenseBody, .targetedAdvertisingHeading,
            .targetedAdvertisingBody, .shareOpinionHeading, .shareOpinionBody,
            .personalizationHeading, .personalizationBody,
            .navigationHeaderTitle:
            return .staticText
        case .accountSmsToggle, .emailSwitch, .marketingSmsSwitch,
            .postalMailSwitch, .authorizedLicenseSwitch,
            .targetedAdvertisingSwitch, .shareOpinionSwitch,
            .personalizationSwitch:
            return .switch
        case .emailToggle, .marketingSmsToggle, .postalMailToggle,
            .authorizedLicenseEmailToggle, .targetedAdvertisingToggle,
            .shareOpinionToggle, .personalizationToggle:
            return .other
        case .saveButton:
            return .button
        }
    }
}

class CommunicationPreferencePageObject: BasePageObject<CommunicationElements>,
    CommunicationPreferencePage
{

    private var communicationElements: Set<CommunicationElements> {
        Set(CommunicationElements.allCases)
    }

    override func isShowing() throws -> Bool {
        try isShowing(communicationElements)
    }

    func verifyPreferenceText(
        for element: CommunicationElements,
        with label: String
    ) -> Self {
        assert(getText(for: element), equals: label)
    }

    func switchToggle(for toggle: CommunicationElements) -> Self {
        element(toggle).forceTap()
        return self
    }

    func isToggleActive(_ toggle: XCUIElement) -> Bool {
        return toggle.value as? Int == 0
    }
}
