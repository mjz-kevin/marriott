//
//  File.swift
//  UXL
//
//  Created by Alan Downs on 12/6/24.
//

import Foundation
import Common

/// Guest information interface
public protocol GuestData: Equatable, Sendable, Codable {
    var customerId: String { get }
    var altCustomerId: String { get }
}

/// Internal GuestData implementation 
struct UXLGuest: GuestData {
    var customerId: String
    var altCustomerId: String
}

public struct CachedGuestData: Equatable, Sendable, Codable {
    static let cachedKey: String = "cachedUserGuestInfo"
    
    var firstName: String
    var lastName: String
    var phone: String
    var email: String
    var postalCode: String
    var country: String
    var city: String
    var addressLine1: String
    var addressLine2: String
    var stateProvince: String
    var altCustomerId: String
    var customerId: String
    
    public init(firstName: String,
                lastName: String,
                phone: String,
                email: String,
                postalCode: String,
                country: String,
                city: String,
                addressLine1: String,
                addressLine2: String,
                stateProvince: String,
                altCustomerId: String,
                customerId: String) {
        self.firstName = firstName
        self.lastName = lastName
        self.phone = phone
        self.email = email
        self.postalCode = postalCode
        self.country = country
        self.city = city
        self.addressLine1 = addressLine1
        self.addressLine2 = addressLine2
        self.stateProvince = stateProvince
        self.altCustomerId = altCustomerId
        self.customerId = customerId
    }
    
    public mutating func update(from guestData: GuestProfile) {
        self.firstName = guestData.givenName.nilIfBlank() ?? ""
        self.lastName = guestData.familyName.nilIfBlank() ?? ""
        self.phone = guestData.phoneNumber.nilIfBlank() ?? ""
        self.email = guestData.email.nilIfBlank() ?? ""
        self.postalCode = guestData.postalCode?.nilIfBlank() ?? ""
        self.city = guestData.city?.nilIfBlank() ?? ""
        self.addressLine1 = guestData.address1?.nilIfBlank() ?? ""
        self.addressLine2 = guestData.address2?.nilIfBlank() ?? ""
        self.stateProvince = guestData.state?.nilIfBlank() ?? ""
    }
    
    public func saveUserCache() {
        UserDefaults.forUser(altCustomerId: customerId).saveBase64Data(obj: self, for: Self.cachedKey)
    }
    
    public static func cachedUser(for altCustomerId: String) -> CachedGuestData? {
        UserDefaults.forUser(altCustomerId: altCustomerId).cachedBase64Data(for: Self.cachedKey)
    }
}


