//
//  MobileKeyPlugin.swift
//  MarriottMobileKey
//
//  Created by Bain Kennedy on 12/5/25.
//

import Foundation
import UXL

/// Represents the current operational state of a plugin
public enum PluginState: Equatable, Sendable {
    case idle
    case initializing
    case syncing
    case scanning
    case unlocking(confirmationNumber: String)

    public var description: String {
        switch self {
        case .idle: return "Idle"
        case .initializing: return "Initializing"
        case .syncing: return "Syncing keys"
        case .scanning: return "Scanning for locks"
        case .unlocking(let confirmation): return "Unlocking (\(confirmation))"
        }
    }
}

/// Plugin protocol for vendor-specific mobile key implementations
/// Each vendor (Onity, Ving, Saflok) implements this protocol
public protocol MobileKeyPlugin: Actor {
    // MARK: - Identity
    var vendorId: String { get }
    var deviceIdentifier: String? { get }
    var sdkVersion: String { get }

    // MARK: - Lifecycle
    func initialize() async throws
    func isInitialized() async -> Bool
    func shutdown() async

    // MARK: - State Management
    /// Returns the current operational state of the plugin
    func currentState() async -> PluginState

    // MARK: - Device Registration
    func registerDevice(token: String) async throws
    func isDeviceRegistered() async -> Bool
    func unregisterDevice() async throws

    // MARK: - Key Management
    func syncKeys() async throws
    func getKeys() async throws -> [MobileKey]
    func hasKey(for confirmationNumber: String) async -> Bool

    // MARK: - Discovery & Unlock
    /// Starts scanning for nearby locks and returns a stream of discovered locks
    /// Stream terminates when cancelled, when another operation starts, or on error
    func scanForLocks() async throws -> AsyncStream<LockInfo>
    func unlock(confirmationNumber: String) async throws -> UnlockResult

    // MARK: - Error Handling
    /// Translates vendor-specific errors to detailed error information for logging
    func translateError(_ vendorError: Error) -> ErrorDetails

    // MARK: - Capabilities
    func capabilities() -> PluginCapabilities
}


