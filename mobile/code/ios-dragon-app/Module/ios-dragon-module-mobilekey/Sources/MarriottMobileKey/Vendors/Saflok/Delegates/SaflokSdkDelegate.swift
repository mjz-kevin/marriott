//
//  SaflokSdkDelegate.swift
//  MarriottMobileKey
//
//  Created by Bain Kennedy on 2025-12-24.
//

import Foundation
@preconcurrency import LegicMobileSdk

/// Delegate for handling SDK-level events (errors, etc.).
/// This delegate can be kept alive for the lifetime of the plugin
/// to receive error notifications.
final class SaflokSdkDelegate: NSObject, LegicMobileSdk.SdkEventDelegate {

    // MARK: - Callbacks

    /// Called when an SDK error occurs
    var onSdkError: ((SdkStatus) -> Void)?

    // MARK: - SdkEventDelegate

    func sdkErrorEvent(sdkStatus: SdkStatus) {
        let errorDesc = sdkStatus.getReason().getErrorDescription()
        saflokLog.error("SDK error: \(errorDesc)")
        onSdkError?(sdkStatus)
    }

    // MARK: - Cleanup

    /// Clear all callbacks to break any retain cycles
    func invalidate() {
        onSdkError = nil
    }
}
