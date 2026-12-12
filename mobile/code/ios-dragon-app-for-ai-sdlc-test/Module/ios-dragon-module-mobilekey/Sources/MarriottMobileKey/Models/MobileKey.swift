//
//  MobileKey.swift
//  MarriottMobileKey
//
//  Created by Bain Kennedy on 12/3/25.
//

import Foundation

/// Common mobile key model for UI display (ephemeral)
/// Vendor SDKs own the actual key storage
public struct MobileKey: Identifiable, Sendable {
    public let id: String
    public let confirmationNumber: String
    public let vendorId: String
    public let issueDate: Date
    public let expirationDate: Date
    public let roomNumber: String?
    public let propertyCode: String?
    public let additionalAccess: [String]
    public let isKeyLinkedToDevice: Bool
    public let sharedKeyInfo: KeyShareInfo?

    public var isExpired: Bool {
        Date() > expirationDate
    }
    
    public init(
        id: String,
        confirmationNumber: String,
        vendorId: String,
        issueDate: Date,
        expirationDate: Date,
        roomNumber: String? = nil,
        propertyCode: String? = nil,
        additionalAccess: [String] = [],
        isKeyLinkedToDevice: Bool = false,
        sharedKeyInfo: KeyShareInfo? = nil
    ) {
        self.id = id
        self.confirmationNumber = confirmationNumber
        self.vendorId = vendorId
        self.issueDate = issueDate
        self.expirationDate = expirationDate
        self.roomNumber = roomNumber
        self.propertyCode = propertyCode
        self.additionalAccess = additionalAccess
        self.isKeyLinkedToDevice = isKeyLinkedToDevice
        self.sharedKeyInfo = sharedKeyInfo
    }
}

extension MobileKey {
    public enum Vendor: String, Equatable, Sendable {
        case saflok
        case onity
        case ving
    }
}

extension MobileKey {
    public struct KeyShareInfo: Equatable, Sendable {
        public let isShareEligible: Bool
        public let keyShareTokenValidityPeriod: String?
        public let maxSharedKeys: Int
        public let remainingSharedKeys: Int
        public let sharedKeys: [SharedKey]
                
        var canShare: Bool {
            isShareEligible && remainingSharedKeys > 0
        }
        
        public init(
            isShareEligible: Bool = false,
            keyShareTokenValidityPeriod: String? = nil,
            maxSharedKeys: Int = 0,
            remainingSharedKeys: Int = 0,
            sharedKeys: [SharedKey] = []
        ) {
            self.isShareEligible = isShareEligible
            self.keyShareTokenValidityPeriod = keyShareTokenValidityPeriod
            self.maxSharedKeys = maxSharedKeys
            self.remainingSharedKeys = remainingSharedKeys
            self.sharedKeys = sharedKeys
        }
    }
}

extension MobileKey {
    public struct SharedKey: Equatable, Hashable, Sendable {
        var token: String
        var tokenExpiresAt: Date?
        var status: Status = .invited
        var recipient: Recipient
        var isDownloaded: Bool = false
        var downloadedAt: Date?
        
        enum Status: Equatable, Hashable, Sendable{
            case accepted
            case approved
            case denied
            case expired
            case invited
            case removed
        }
        
        var isActive: Bool {
            [.invited, .accepted, .approved].contains(self.status)
        }
        
        struct Recipient: Equatable, Hashable {
            var givenName: String?
            var surname: String?
            var nickName: String?
        }
    }
}

// MARK: - Mock Data for Testing
extension MobileKey {
    public static let mock = MobileKey(
        id: "mock-key-1",
        confirmationNumber: "12345678",
        vendorId: "ving",
        issueDate: Date().addingTimeInterval(-86400), // Yesterday
        expirationDate: Date().addingTimeInterval(86400 * 2), // 2 days from now
        roomNumber: "1234",
        propertyCode: "PROP123"
    )

    public static let mockExpired = MobileKey(
        id: "mock-key-2",
        confirmationNumber: "87654321",
        vendorId: "onity",
        issueDate: Date().addingTimeInterval(-86400 * 3), // 3 days ago
        expirationDate: Date().addingTimeInterval(-86400), // Yesterday
        roomNumber: "5678",
        propertyCode: "PROP456"
    )
}
