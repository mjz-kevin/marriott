//
//  GuestSubscriptions.swift
//  Loyalty
//
//  Created by mai092 on 2025/11/11.
//

import Foundation

struct GuestSubscription: Sendable, Codable {
    let subscribed: Bool
    let guestServiceDeviceId: String
}

extension GuestSubscription {
    static var sample: Self {
        .init(subscribed: true, guestServiceDeviceId: UUID().uuidString)
    }
}
