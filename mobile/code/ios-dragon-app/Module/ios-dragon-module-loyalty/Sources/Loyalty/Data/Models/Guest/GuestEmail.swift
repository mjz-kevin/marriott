//
//  GuestEmail.swift
//  MarriottLoyalty
//
//  Created by Bain Kennedy on 2/19/25.
//

import Foundation

struct GuestEmail: Sendable, Codable {
    var address: String
    var primary: Bool
    var suspendEmailCommunications: Bool
}

// MARK: - Sample Data

extension GuestEmail: Samplable {
    static var sample: Self {
        .init(
            address: "sampleuser@marriott.com",
            primary: true,
            suspendEmailCommunications: false
        )
    }
    
    static var samples: [Self] {
        return [
            .sample,
            .init(address: "homeaddress@example.com", primary: false, suspendEmailCommunications: false),
            .init(address: "workaddress@example.com", primary: false, suspendEmailCommunications: true),
        ]
    }
}
