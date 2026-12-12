//
//  UnlockResult.swift
//  MarriottMobileKey
//
//  Created by Bain Kennedy on 12/3/25.
//

import Foundation

/// Result of an unlock operation
public struct UnlockResult: Sendable {
    public let success: Bool
    public let lockId: String
    public let timestamp: Date
    public let error: MobileKeyError?

    public init(
        success: Bool,
        lockId: String,
        timestamp: Date = Date(),
        error: MobileKeyError? = nil
    ) {
        self.success = success
        self.lockId = lockId
        self.timestamp = timestamp
        self.error = error
    }
}

// MARK: - Mock Data for Testing
extension UnlockResult {
    public static let mockSuccess = UnlockResult(
        success: true,
        lockId: "lock-1",
        timestamp: Date()
    )

    public static let mockFailure = UnlockResult(
        success: false,
        lockId: "lock-1",
        timestamp: Date(),
        error: .unlockFailed(reason: "Lock did not respond")
    )
}
