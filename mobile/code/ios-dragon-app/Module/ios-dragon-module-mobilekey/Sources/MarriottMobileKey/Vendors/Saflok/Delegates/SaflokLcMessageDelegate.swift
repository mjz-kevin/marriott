//
//  SaflokLcMessageDelegate.swift
//  MarriottMobileKey
//
//  Created by Bain Kennedy on 2025-12-24.
//

import Foundation
@preconcurrency import LegicMobileSdk

/// Delegate for handling LC message events during unlock operations.
/// Create an instance when starting an unlock operation,
/// and discard when the operation completes.
final class SaflokLcMessageDelegate: NSObject, LegicMobileSdk.LcMessageEventDelegate {

    // MARK: - Callbacks

    /// Called when the lock responds to an LC message (unlock command)
    /// The data contains the lock's response which can be parsed with BleDataHandler
    var onLcMessageReceived: ((Data, LcMessageMode, RfInterface) -> Void)?

    // MARK: - LcMessageEventDelegate

    func readerLcMessageEvent(data: Data, mode: LcMessageMode, rfInterface: RfInterface) {
        saflokLog.info("LC message response received, \(data.count) bytes")
        onLcMessageReceived?(data, mode, rfInterface)
    }

    // MARK: - Cleanup

    /// Clear all callbacks to break any retain cycles
    func invalidate() {
        onLcMessageReceived = nil
    }
}
