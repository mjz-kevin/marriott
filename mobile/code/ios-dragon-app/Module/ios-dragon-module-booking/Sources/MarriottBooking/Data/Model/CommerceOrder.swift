//
//  CommerceOrder.swift
//  MarriottBooking
//
//  Created by mai092 on 2025/8/14.
//

import Foundation

struct CommerceOrder: Sendable {
    let id: String
    let items: [Item]?
    let orderRevisionNumber: Int?

    struct Item: Sendable {
        let id: String
        let confirmationId: String?
        let reservationRevisionNumber: Int?
        let requestedBy: String?
    }
}

/// Display state for NUA upgrade view
enum NUADisplayState {
    case eligible   // Can apply for upgrade
    case pending    // Already applied, waiting for result
    case hidden     // Not eligible or already processed
}

extension CommerceOrder {
    static var mockOrder: Self {
        .init(id: UUID().uuidString, items: [
            .init(id: "1", confirmationId: "12345678", reservationRevisionNumber: 1, requestedBy: nil)
        ], orderRevisionNumber: 1)
    }
}
