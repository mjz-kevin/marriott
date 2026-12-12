//
//  SaflokBackendDelegate.swift
//  MarriottMobileKey
//
//  Created by Bain Kennedy on 2025-12-24.
//

import Foundation
@preconcurrency import LegicMobileSdk

/// Delegate for handling backend registration and synchronization events.
/// Create an instance when starting registration or sync operations,
/// and discard after the operation completes.
final class SaflokBackendDelegate: NSObject, LegicMobileSdk.BackendEventDelegate, @unchecked Sendable {

    // MARK: - Registration Callbacks

    /// Called when initiateRegistrationWithBackend completes
    var onRegistrationInitialized: ((SdkStatus) -> Void)?

    /// Called when registerWithBackendRegistrationCode completes
    var onRegistrationFinished: ((SdkStatus) -> Void)?

    // MARK: - Sync Callbacks

    /// Called when synchronizeWithBackend starts
    var onSyncStarted: (() -> Void)?

    /// Called when synchronizeWithBackend completes
    var onSyncComplete: ((SdkStatus) -> Void)?

    /// Called when a NeonFile changes on the backend
    var onNeonFileChanged: ((NeonFile) -> Void)?

    // MARK: - BackendEventDelegate

    func backendRegistrationInitializedEvent(sdkStatus: SdkStatus) {
        saflokLog.info("Registration initialized, success: \(sdkStatus.isSuccess())")
        onRegistrationInitialized?(sdkStatus)
    }

    func backendRegistrationFinishedEvent(sdkStatus: SdkStatus) {
        saflokLog.info("Registration finished, success: \(sdkStatus.isSuccess())")
        onRegistrationFinished?(sdkStatus)
    }

    func backendSynchronizeStartEvent() {
        saflokLog.info("Sync started")
        onSyncStarted?()
    }

    func backendSynchronizeDoneEvent(sdkStatus: SdkStatus) {
        saflokLog.info("Sync done, success: \(sdkStatus.isSuccess())")
        onSyncComplete?(sdkStatus)
    }

    func backendNeonFileChangedEvent(file: NeonFile) {
        saflokLog.debug("NeonFile changed: \(file.getDescription())")
        onNeonFileChanged?(file)
    }

    // MARK: - Cleanup

    /// Clear all callbacks to break any retain cycles
    func invalidate() {
        onRegistrationInitialized = nil
        onRegistrationFinished = nil
        onSyncStarted = nil
        onSyncComplete = nil
        onNeonFileChanged = nil
    }
}
