//
//  SaflokNeonFileDelegate.swift
//  MarriottMobileKey
//
//  Created by Bain Kennedy on 2025-12-24.
//

import Foundation
@preconcurrency import LegicMobileSdk

/// Delegate for handling NeonFile read events during unlock operations.
/// Create an instance when starting an unlock operation,
/// and discard when the operation completes.
final class SaflokNeonFileDelegate: NSObject, LegicMobileSdk.NeonFileEventDelegate {

    // MARK: - Callbacks

    /// Called when a reader reads a NeonFile from the device
    /// This indicates the lock has read our key and is ready for unlock command
    var onNeonFileRead: ((NeonFile, RfInterface) -> Void)?

    // MARK: - NeonFileEventDelegate

    func readerReadNeonFileEvent(file: NeonFile, rfInterface: RfInterface) {
        saflokLog.info("Reader read file: \(file.getDescription())")
        onNeonFileRead?(file, rfInterface)
    }

    // MARK: - Cleanup

    /// Clear all callbacks to break any retain cycles
    func invalidate() {
        onNeonFileRead = nil
    }
}
