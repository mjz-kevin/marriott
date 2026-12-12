//
//  GuestAddress.swift
//  MarriottLoyalty
//
//  Created by Bain Kennedy on 2/19/25.
//

import Foundation

struct GuestAddress: Sendable, Codable {
    var type: String
    var primary: Bool
    var isMailable: Bool
    
    var line1: String?
    var line2: String?
    var city: String?
    var stateProvince: String?
    var countryCode: String?
    var countryName: String?
    var postalCode: String?
    
    var addressLine1: String? {
        line1?.lowercased() == LoyaltyUXLConstants.addressLine1PlaceHolder ? "" : line1
    }
}

// MARK: - Sample Data
extension GuestAddress: Samplable {
    static var sample: Self {
        .init(
            type: "HOME",
            primary: true,
            isMailable: true,
            line1: "1000 Amphitheatre Parkway",
            line2: nil,
            city: "Mountain View",
            stateProvince: "MA",
            countryCode: "US",
            countryName: "United States",
            postalCode: "94043"
        )
    }
    
}
