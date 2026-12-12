//
//  MobileKeyStatus.swift
//  MarriottMobileKey
//
//  Created by John Suarez on 12/5/25.
//

public enum MobileKeyStatus: String, Equatable, Hashable {
    case none = "NONE"
    case eligible = "ELIGIBLE"
    case ready = "READY"
    case requested = "REQUESTED"
    case physicalCheckInRequired = "PHYSICAL_CHECK_IN_REQUIRED"
    case revokeRequested = "REVOKE_REQUESTED"
    case revoked = "REVOKED"
}

enum MobileKeyUnlockStatus: Sendable, Codable, Equatable, Hashable {
    case unavailable
    case ready
    case unlocking
    case unlocked
    case failed(errorMsg: String)
}

public enum UnlockingMobileKeyCardState: Sendable, Codable, Equatable, Hashable
{
    case notConnected
    case connecting
    case connectingFailure(count: Int)
    case unlocking
    case unlockingFailure(count: Int)
    case success
}

extension UnlockingMobileKeyCardState {
    var failureCount: Int? {
        switch self {
        case .connectingFailure(count: let count):
            return count
        case .unlockingFailure(count: let count):
            return count
        default:
            return nil
        }
    }
}
