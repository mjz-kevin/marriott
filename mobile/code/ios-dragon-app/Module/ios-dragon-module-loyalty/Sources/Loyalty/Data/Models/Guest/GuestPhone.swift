//
//  GuestPhone.swift
//  MarriottLoyalty
//
//  Created by Bain Kennedy on 2/19/25.
//

import Foundation

struct GuestPhone: Sendable, Codable {
    var number: String
    var countryCode: String
    var countryName: String
    var type: String
    var typeDescription: String
}

// MARK: - Sample Data
extension GuestPhone: Samplable {
    static var sample: Self {
        .init(
            number: "+1234567890",
            countryCode: "US",
            countryName: "United States",
            type: "MOBILE",
            typeDescription: "Mobile"
        )
    }
    
    static var samples: [Self] {
        [
            .sample,
            .init(
                number: "+5491187654321",
                countryCode: "AR",
                countryName: "Argentina",
                type: "HOME",
                typeDescription: "Home"
            ),
            // China
            .init(
                number: "+8613912345678",
                countryCode: LoyaltyUXLConstants.chineseCountryCode,
                countryName: "China",
                type: "MOBILE",
                typeDescription: "Mobile"
            ),
        ]
    }
}
