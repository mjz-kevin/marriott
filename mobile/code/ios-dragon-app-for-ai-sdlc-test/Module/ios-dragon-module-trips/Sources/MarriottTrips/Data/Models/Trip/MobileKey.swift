//
//  MobileKey.swift
//  MarriottTrips
//
//  Created by Paul Kim on 6/29/25.
//

import Foundation

struct MobileKeyService {
    var isEligible: Bool = false
//    var status: Lookup<MobileKeyStatus> = .init(code: .none)
    var keyStatus: MobileKeyStatus = .none
    var issuedKey: MobileKey?
}

struct MobileKey: Equatable, Hashable {
    // MARK: - Key Properties
    var issuedAt: Date?
    var vendor: Vendor?
    var additionalAccess: [String] = []
    var isKeyLinkedToDevice: Bool = false
    var roomNumber: String?
    
    // MARK: - Share Information
    var isShareEligible: Bool = false
    var keyShareTokenValidityPeriod: String?
    var maxSharedKeys: Int = 0
    var remainingSharedKeys: Int = 0
    var sharedKeys: [SharedKey] = []
    
    // Computed property for UI
    var canShare: Bool {
        isShareEligible && remainingSharedKeys > 0
    }
}

// MARK: - Shared Key

extension MobileKey {
    struct SharedKey: Equatable, Hashable {
        var token: String
        var tokenExpiresAt: Date?
        var status: Status = .invited
        var recipient: Recipient
        var isDownloaded: Bool = false
        var downloadedAt: Date?
        
        enum Status: Equatable, Hashable {
            case accepted
            case approved
            case denied
            case expired
            case invited
            case removed
        }
        
        struct Recipient: Equatable, Hashable {
            var givenName: String?
            var surname: String?
            var nickName: String?
        }
    }
}

// MARK: - Vendor

extension MobileKey {
    enum Vendor: Equatable {
        case saflok
        case onity
        case ving
    }
}
