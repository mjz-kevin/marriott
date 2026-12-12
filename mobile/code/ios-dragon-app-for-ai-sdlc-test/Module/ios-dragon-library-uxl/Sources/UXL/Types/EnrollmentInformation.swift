//
//  File.swift
//  UXL
//
//  Created by Alan Downs on 12/6/24.
//

import Foundation
import Common

// Enrollment input
// Subset of values, add as needed (compare to EnrollCustomerInlineInput)
public struct EnrollmentInformation: Sendable {
    let givenName: String
    let surname: String
    let emailAddress: String?
    let password: String?
    let phoneCountry: String?
    let phoneNumber: String?
    let phoneType: String?
    let addressType: AddressType
    let addressCompanyName: String?
    let addressLine1: String?
    let addressLine2: String?
    let addressLine3: String?
    let addressCity: String?
    let addressState: String?
    let adressCountry: String?
    let addressPostalCode: String?
    let currencyCode: String?
    let transliteratedGivenName: String?
    let transliteratedSurname: String?
    let consentSubscriptionsOffer: Bool
    let consentSubscriptions3rdParty: Bool
    let consentTermsConditions: Bool
    let consentCrossBorderDataTransfer: Bool
    let consentSensitiveConsentUsage: Bool
    let consentPersonalizedInfoExport: Bool
    
    public init(
        givenName: String,
        surname: String,
        emailAddress: String? = nil,
        password: String? = nil,
        phoneCountry: String? = nil,
        phoneNumber: String? = nil,
        phoneType: String? = nil,
        addressType: AddressType,
        addressCompanyName: String? = nil,
        addressLine1: String? = nil,
        addressLine2: String? = nil,
        addressLine3: String? = nil,
        addressCity: String? = nil,
        addressState: String? = nil,
        adressCountry: String? = nil,
        addressPostalCode: String? = nil,
        currencyCode: String? = nil,
        transliteratedGivenName: String?,
        transliteratedSurname: String?,
        consentSubscriptionsOffer: Bool,
        consentSubscriptions3rdParty: Bool,
        consentTermsConditions: Bool = false,
        consentCrossBorderDataTransfer: Bool = false,
        consentSensitiveConsentUsage: Bool,
        consentPersonalizedInfoExport: Bool
    ) {
        self.givenName = givenName
        self.surname = surname
        self.emailAddress = emailAddress
        self.password = password
        self.phoneCountry = phoneCountry
        self.phoneNumber = phoneNumber
        self.phoneType = phoneType
        self.addressType = addressType
        self.addressCompanyName = addressCompanyName
        self.addressLine1 = addressLine1
        self.addressLine2 = addressLine2
        self.addressLine3 = addressLine3
        self.addressCity = addressCity
        self.addressState = addressState
        self.adressCountry = adressCountry
        self.addressPostalCode = addressPostalCode
        self.currencyCode = currencyCode
        self.transliteratedGivenName = transliteratedGivenName
        self.transliteratedSurname = transliteratedSurname
        self.consentSubscriptionsOffer = consentSubscriptionsOffer
        self.consentSubscriptions3rdParty = consentSubscriptions3rdParty
        self.consentTermsConditions = consentTermsConditions
        self.consentCrossBorderDataTransfer = consentCrossBorderDataTransfer
        self.consentSensitiveConsentUsage = consentSensitiveConsentUsage
        self.consentPersonalizedInfoExport = consentPersonalizedInfoExport
    }
}

public extension EnrollmentInformation {
    enum AddressType: String, Sendable {
        case home = "HOME"
        case business = "BUSINESS"
    }
}

// build mutation input from user input - TODO: determine required values etc
extension EnrollmentInformation {
    func buildEnrollmentInput() -> UXLGraph.EnrollCustomerInlineInput {
        let input = UXLGraph.EnrollCustomerInlineInput(givenName: self.givenName, surname: self.surname, redirectUri: "", scope: "", state: "", deviceInformation: BaseFoundation.deviceIdentifier)
        
        return input
    }
}
