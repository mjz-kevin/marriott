//
//  SaflokReaderDelegate.swift
//  MarriottMobileKey
//
//  Created by Bain Kennedy on 2025-12-24.
//

import Foundation
@preconcurrency import LegicMobileSdk

/// Delegate for handling BLE reader discovery and connection events.
/// Create an instance when starting a scan or unlock operation,
/// and discard when the operation completes.
final class SaflokReaderDelegate: NSObject, LegicMobileSdk.ReaderEventDelegate {

    // MARK: - Discovery Callbacks

    /// Called when a reader is found during BLE scanning
    var onReaderFound: ((ReaderFoundReport) -> Void)?

    // MARK: - Connection Callbacks

    /// Called when successfully connected to a reader
    var onReaderConnected: ((UUID, RfInterface) -> Void)?

    /// Called when connection to a reader fails
    var onReaderConnectFailed: ((SdkStatus, UUID, RfInterface) -> Void)?

    /// Called when disconnected from a reader
    var onReaderDisconnected: ((UUID, RfInterface) -> Void)?

    // MARK: - ReaderEventDelegate

    func readerReceivedReaderFoundReportEvent(readerFoundReport: ReaderFoundReport) {
        let rssi = readerFoundReport.getRssi()
        if let designator = readerFoundReport.getReaderDesignator() {
            saflokLog.debug("Reader found: \(designator, privacy: .private), RSSI: \(rssi)")
            onReaderFound?(readerFoundReport)
        }
    }

    func readerConnectEvent(
        identifier: UInt,
        mode: AddressingMode,
        readerType: UInt,
        readerUuid: UUID,
        rfInterface: RfInterface
    ) {
        saflokLog.info("Connected to reader: \(readerUuid.uuidString, privacy: .private)")
        onReaderConnected?(readerUuid, rfInterface)
    }

    func readerConnectFailedEvent(
        sdkStatus: SdkStatus,
        readerUuid: UUID,
        rfInterface: RfInterface
    ) {
        saflokLog.error("Connection failed: \(readerUuid.uuidString, privacy: .private)")
        onReaderConnectFailed?(sdkStatus, readerUuid, rfInterface)
    }

    func readerDisconnectEvent(readerUuid: UUID, rfInterface: RfInterface) {
        saflokLog.debug("Disconnected from reader: \(readerUuid.uuidString, privacy: .private)")
        onReaderDisconnected?(readerUuid, rfInterface)
    }

    // MARK: - Cleanup

    /// Clear all callbacks to break any retain cycles
    func invalidate() {
        onReaderFound = nil
        onReaderConnected = nil
        onReaderConnectFailed = nil
        onReaderDisconnected = nil
    }
}
