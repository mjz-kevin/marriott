//
//  MobileKeyVendorViewModel.swift
//  MarriottMobileKey
//
//  Created by Bain Kennedy on 12/5/25.
//

import Foundation
import Observation

/// View model for managing vendor-specific mobile key operations
/// Handles initialization, registration, key syncing, scanning, and unlocking
@MainActor
@Observable
public class MobileKeyVendorViewModel {
    // MARK: - Private Dependencies

    private let plugin: MobileKeyPlugin
    private let mobileKeyService: MobileKeyService

    // MARK: - Public State

    public let vendorId: String
    public var statusMessage: String = "Not initialized"
    public private(set) var isInitialized: Bool = false
    public private(set) var isRegistered: Bool = false
    public private(set) var keys: [MobileKey] = []
    public private(set) var discoveredLocks: [LockInfo] = []
    public private(set) var isScanning: Bool = false
    public private(set) var unlockResult: UnlockResult?
    public private(set) var deviceIdentifier: String?
    public private(set) var capabilities: PluginCapabilities?

    /// Registration credential (token or invitation code)
    public var registrationCredential: String = ""

    /// Whether a token fetch is in progress
    public private(set) var isFetchingToken: Bool = false

    // MARK: - Private State

    private var scanTask: Task<Void, Never>?

    // MARK: - Initialization

    init(plugin: MobileKeyPlugin, vendorId: String, mobileKeyService: MobileKeyService) {
        self.plugin = plugin
        self.vendorId = vendorId
        self.mobileKeyService = mobileKeyService

        // Load initial state
        Task {
            await refreshState()
        }
    }

    // MARK: - State Management

    /// Refresh the current state from the plugin
    public func refreshState() async {
        isInitialized = await plugin.isInitialized()
        isRegistered = await plugin.isDeviceRegistered()
        deviceIdentifier = await plugin.deviceIdentifier
        capabilities = await plugin.capabilities()

        if isInitialized && isRegistered {
            statusMessage = "\(vendorId) ready"
        } else if isInitialized {
            statusMessage = "\(vendorId) initialized (not registered)"
        } else {
            statusMessage = "Not initialized"
        }
    }

    // MARK: - Plugin Operations

    /// Initialize the plugin
    public func initialize() async {
        statusMessage = "Initializing \(vendorId)..."

        do {
            try await plugin.initialize()
            await refreshState()
            statusMessage = "\(vendorId) initialized ✓"
        } catch {
            statusMessage = "Initialization failed: \(error.localizedDescription)"
        }
    }

    /// Register the device with the vendor cloud
    public func registerDevice() async {
        guard !registrationCredential.isEmpty else {
            statusMessage = "Please enter registration credential"
            return
        }

        statusMessage = "Registering device..."

        do {
            try await plugin.registerDevice(token: registrationCredential)
            await refreshState()
            statusMessage = "Device registered ✓"
        } catch {
            statusMessage = "Registration failed: \(error.localizedDescription)"
        }
    }

    /// What is this to be used in?
    /// Unregister the device (if supported by vendor)
    public func unregisterDevice() async {
        statusMessage = "Unregistering device..."

        do {
            try await plugin.unregisterDevice()
            await refreshState()
            statusMessage = "Device unregistered ✓"
        } catch {
            statusMessage = "Unregister failed: \(error.localizedDescription)"
        }
    }

    /// Fetch a registration token from the backend
    /// Uses the mobileKeyService directly - plugins no longer handle token fetching
    public func fetchRegistrationToken(propertyCode: String) async {
        isFetchingToken = true
        statusMessage = "Fetching registration token..."

        do {
            guard let deviceId = await plugin.deviceIdentifier else {
                throw MobileKeyError.initializationFailed(reason: "Device identifier not available. Initialize plugin first.")
            }

            let result = try await mobileKeyService.fetchRegistrationToken(
                deviceId: deviceId,
                vendorId: vendorId,
                propertyCode: propertyCode
            )
            registrationCredential = result.token
            statusMessage = "Token fetched ✓"
        } catch {
            statusMessage = "Token fetch failed: \(error.localizedDescription)"
        }

        isFetchingToken = false
    }

    /// Sync keys from the vendor cloud
    public func syncKeys() async {
        statusMessage = "Syncing keys..."

        do {
            try await plugin.syncKeys()
            keys = try await plugin.getKeys()
            statusMessage = "Synced \(keys.count) keys ✓"
        } catch {
            statusMessage = "Sync failed: \(error.localizedDescription)"
        }
    }

    /// Start scanning for nearby locks
    public func startScanning() async {
        scanTask?.cancel()
        discoveredLocks.removeAll()
        isScanning = true
        statusMessage = "Scanning for locks..."

        scanTask = Task {
            do {
                let lockStream = try await plugin.scanForLocks()
                for await lock in lockStream {
                    guard !Task.isCancelled else { break }
                    discoveredLocks.append(lock)
                    statusMessage = "Found \(discoveredLocks.count) locks"
                }
                isScanning = false
                statusMessage = "Scan complete. Found \(discoveredLocks.count) locks"
            } catch {
                isScanning = false
                statusMessage = "Scan failed: \(error.localizedDescription)"
            }
        }
    }

    /// Stop scanning for locks
    public func stopScanning() {
        scanTask?.cancel()
        isScanning = false
        statusMessage = "Scan stopped"
    }

    /// Unlock a door using a confirmation number
    public func unlock(confirmationNumber: String) async {
        // CRITICAL: Some vendors (Onity) require stopping scan before unlock
        if isScanning {
            stopScanning()
            // Give it a moment to fully stop
            try? await Task.sleep(for: .milliseconds(100))
        }

        statusMessage = "Unlocking..."

        do {
            let result = try await plugin.unlock(confirmationNumber: confirmationNumber)
            unlockResult = result
            statusMessage = result.success ? "Unlock successful ✓" : "Unlock failed ✗"
        } catch {
            statusMessage = "Unlock error: \(error.localizedDescription)"
            unlockResult = UnlockResult(
                success: false,
                lockId: "",
                timestamp: Date(),
                error: .unlockFailed(reason: error.localizedDescription)
            )
        }
    }

    // MARK: - UI Helpers

    /// Label for registration credential (vendor-specific)
    public var credentialLabel: String {
        switch vendorId.lowercased() {
        case "onity":
            return "Registration Token"
        case "ving":
            return "Invitation Code"
        default:
            return "Token"
        }
    }

    /// Placeholder text for registration credential
    public var credentialPlaceholder: String {
        switch vendorId.lowercased() {
        case "onity":
            return "Enter registration token"
        case "ving":
            return "XXXX-XXXX-XXXX-XXXX"
        default:
            return "test-token-12345"
        }
    }

    /// Whether vendor supports unregister operation
    public var supportsUnregister: Bool {
        vendorId.lowercased() == "ving"
    }

    /// Whether to show device identifier (Onity only)
    public var showsDeviceId: Bool {
        vendorId.lowercased() == "onity"
    }
}
