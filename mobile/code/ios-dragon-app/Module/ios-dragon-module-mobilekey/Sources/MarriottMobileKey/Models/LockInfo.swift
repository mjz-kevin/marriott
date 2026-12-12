//
//  LockInfo.swift
//  MarriottMobileKey
//
//  Created by Bain Kennedy on 12/3/25.
//

import Foundation

/// Distance category based on RSSI
public enum LockDistance: CustomLocalizedStringResourceConvertible, Sendable {
    case immediate  // < -65 dBm (phone) or < -85 dBm (watch)
    case near       // -65 to -80 dBm
    case far        // > -80 dBm

    public init(rssi: Int, isWatch: Bool = false) {
        let threshold = isWatch ? -85 : -65
        if rssi > threshold {
            self = .immediate
        } else if rssi > -80 {
            self = .near
        } else {
            self = .far
        }
    }
    
    public var localizedStringResource: LocalizedStringResource {
        switch self {
        case .immediate: return "Immediate"
        case .near: return "Near"
        case .far: return "Far"
        }
    }
}

/// Information about a discovered BLE lock
public struct LockInfo: Identifiable, Sendable {
    public let id: String
    public let name: String
    public let rssi: Int
    public let confirmationNumber: String?
    public let distance: LockDistance

    public init(
        id: String,
        name: String,
        rssi: Int,
        confirmationNumber: String? = nil
    ) {
        self.id = id
        self.name = name
        self.rssi = rssi
        self.confirmationNumber = confirmationNumber
        self.distance = LockDistance(rssi: rssi)
    }
}

// MARK: - Mock Data for Testing
extension LockInfo {
    public static let mockImmediate = LockInfo(
        id: "lock-1",
        name: "Room 1234",
        rssi: -55,
        confirmationNumber: "12345678"
    )

    public static let mockNear = LockInfo(
        id: "lock-2",
        name: "Room 1235",
        rssi: -72,
        confirmationNumber: "12345678"
    )

    public static let mockFar = LockInfo(
        id: "lock-3",
        name: "Room 1236",
        rssi: -85,
        confirmationNumber: "87654321"
    )
}
