//
//  MobileKeyEnvironment.swift
//  MarriottMobileKey
//
//  Created by Bain Kennedy on 12/5/25.
//

import CoreBluetooth
import Foundation
import LocalAuthentication
import Observation
import OSLog
import SwiftUI
import UXL
import Common

private let environmentLog = Logger(subsystem: "com.marriott.mobilekey", category: "Environment")

@MainActor
@Observable
class MobileKeyEnvironment {
    // MARK: - Services

    let mobileKeyService: MobileKeyService

    // MARK: - User State

    /// Customer ID from auth state (set via AuthAwareObserver)
    var altCustomerId: String?

    // MARK: - System State

    /// Whether Bluetooth is enabled on the device
    var isBluetoothEnabled: Bool = false

    /// Bluetooth authorization state
    var bluetoothAuthorizationState: CBManagerAuthorization = .notDetermined

    /// Whether the device has a passcode set
    var isPasscodeEnabled: Bool = false

    /// Whether two-factor authentication is enabled (placeholder for future implementation)
    var isTwoFactorAuthEnabled: Bool = true // Default to true to not block users

    /// The system requirement that should be shown to the user (if any)
    /// This is computed based on current system state and automatically updates
    var systemRequirementToShow: SystemRequirement? {
        checkForUnmetRequirements()
    }

    // MARK: - Private Plugin State

    /// Plugin instances by vendor ID (private - use view models instead)
    private var plugins: [String: MobileKeyPlugin] = [:]

    /// Bluetooth manager for monitoring BLE state
    private var bluetoothManager: BluetoothStateManager?

    /// Flag to disable real system checks (for testing/previews)
    private var isTestMode: Bool = false

    var deviceId: String {
        BaseFoundation.deviceIdentifier
    }

    // MARK: - Initialization

    /// Initialize with service and configuration
    /// - Parameters:
    ///   - mobileKeyService: Service for backend communication
    ///   - configuration: Configuration for all vendor plugins
    ///   - isTestMode: Set to true to skip real system checks
    init(
        mobileKeyService: MobileKeyService,
        configuration: MobileKeyConfiguration,
        isTestMode: Bool = false
    ) {
        self.mobileKeyService = mobileKeyService
        self.isTestMode = isTestMode

        // Initialize Bluetooth monitoring (skip in test mode)
        if !isTestMode {
            self.bluetoothManager = BluetoothStateManager { [weak self] isEnabled, authorization in
                Task { @MainActor in
                    self?.isBluetoothEnabled = isEnabled
                    self?.bluetoothAuthorizationState = authorization
                }
            }

            // Check passcode status
            self.checkPasscodeStatus()
        }

        // Register all vendor plugins with their configurations
        let onityPlugin = MobileKeyPluginOnity(configuration: configuration.onity)
        registerPlugin(onityPlugin, for: onityPlugin.vendorId)

        let vingPlugin = MobileKeyPluginVing(configuration: configuration.ving)
        registerPlugin(vingPlugin, for: vingPlugin.vendorId)

        let saflokPlugin = MobileKeyPluginSaflok(
            configuration: configuration.saflok,
            deviceUUID: deviceId
        )
        registerPlugin(saflokPlugin, for: saflokPlugin.vendorId)
    }

    /// Convenience initializer with default development configuration
    /// Note: Saflok will fail to initialize without proper credentials
    convenience init(mobileKeyService: MobileKeyService, isTestMode: Bool = false) {
        // Use development defaults - Saflok needs real credentials
        let config = MobileKeyConfiguration.builder()
            .onity { $0.development() }
            .ving { $0.development() }
            .saflok { $0 }  // Empty - will need credentials before use
            .build()

        self.init(mobileKeyService: mobileKeyService, configuration: config, isTestMode: isTestMode)
    }

    // MARK: - Plugin Management

    /// Register a plugin for a specific vendor
    func registerPlugin(_ plugin: MobileKeyPlugin, for vendorId: String) {
        plugins[vendorId.lowercased()] = plugin
    }

    /// Get all registered vendor IDs
    var registeredVendors: [String] {
        Array(plugins.keys).sorted()
    }

    // MARK: - View Model Creation

    /// Create a view model for a specific vendor
    func viewModel(for vendorId: String) -> MobileKeyVendorViewModel? {
        guard let plugin = findPlugin(for: vendorId) else {
            return nil
        }
        return MobileKeyVendorViewModel(
            plugin: plugin,
            vendorId: vendorId,
            mobileKeyService: mobileKeyService
        )
    }

    /// Get a plugin for a specific vendor
    func plugin(for vendorId: String) -> MobileKeyPlugin? {
        plugins.keys.forEach { plug in
            print("JSZ: Plugin for \(plug)")
        }
            
        return plugins[vendorId]
    }

    /// Find a plugin using case-insensitive vendor ID matching
    private func findPlugin(for vendorId: String) -> MobileKeyPlugin? {
        // Try exact match first
        if let plugin = plugins[vendorId] {
            return plugin
        }
        // Try case-insensitive match
        let lowercased = vendorId.lowercased()
        for (key, plugin) in plugins where key.lowercased() == lowercased {
            return plugin
        }
        return nil
    }

    /// Get vendor status across all registered plugins
    func vendorStatuses() async -> [(vendor: String, initialized: Bool, registered: Bool)] {
        var statuses: [(vendor: String, initialized: Bool, registered: Bool)] = []

        for vendorId in registeredVendors {
            if let plugin = plugins[vendorId] {
                let initialized = await plugin.isInitialized()
                let registered = await plugin.isDeviceRegistered()
                statuses.append((vendor: vendorId, initialized: initialized, registered: registered))
            }
        }

        return statuses
    }

    // MARK: - High-Level Key Operations

    /// Find keys matching a confirmation number across all plugins
    func findKeys(confirmationNumber: String, propertyCode: String?) async -> [MobileKey] {
        var matchingKeys: [MobileKey] = []

        for (_, plugin) in plugins {
            do {
                let keys = try await plugin.getKeys()
                let matches = keys.filter { key in
                    let confirmationMatch = key.confirmationNumber.lowercased().contains(confirmationNumber.lowercased())
                    let propertyMatch = propertyCode == nil || key.propertyCode?.lowercased() == propertyCode?.lowercased()
                    return confirmationMatch && propertyMatch
                }
                matchingKeys.append(contentsOf: matches)
            } catch {
                // Continue checking other plugins
                continue
            }
        }

        // Sort by expiration date (newest first)
        return matchingKeys.sorted { $0.expirationDate > $1.expirationDate }
    }

    func unlockNearestDoor(confirmationNumber: String, propertyCode: String?) async throws -> UnlockResult {
        if let plugin = plugins["Onity"] {
            try await plugin.initialize()

            for await _ in try await plugin.scanForLocks() {
                let unlockResult = try await plugin.unlock(confirmationNumber: confirmationNumber)
                return unlockResult
            }
        }

        throw MobileKeyError.unlockFailed(reason: "Plugin Not initialized")
    }

    // MARK: - Device Registration & Key Creation

    /// Confirm device registration with the backend for a specific trip
    /// Performs the full registration flow:
    /// 1. Initialize plugin
    /// 2. Check if device is registered with vendor SDK
    /// 3. If not registered: fetch token from GraphQL → register device with vendor SDK
    /// 4. Always confirm registration status to GraphQL backend (success or failure)
    /// - Parameters:
    ///   - confirmationNumber: The reservation confirmation number
    ///   - propertyCode: The property code
    ///   - arrivalDate: The arrival date
    ///   - vendorId: The vendor identifier (e.g., "Onity", "Ving")
    /// - Returns: True if confirmation succeeded
    func confirmDeviceRegistration(
        confirmationNumber: String,
        propertyCode: String,
        arrivalDate: Date,
        vendorId: String
    ) async throws -> Bool {
        guard let altCustomerId = altCustomerId else {
            throw MobileKeyError.initializationFailed(reason: "Customer ID not set - user must be logged in")
        }

        guard let plugin = findPlugin(for: vendorId) else {
            throw MobileKeyError.initializationFailed(reason: "No plugin registered for vendor: \(vendorId)")
        }

        // Step 1: Initialize plugin
        try await plugin.initialize()
        let sdkVersion = await plugin.sdkVersion

        // Step 2: Check if device is already registered with vendor SDK
        let isAlreadyRegistered = await plugin.isDeviceRegistered()

        var registrationSuccess = isAlreadyRegistered
        var registrationStatus = isAlreadyRegistered ? "AlreadyRegistered" : "Pending"

        // Step 3: If not registered, perform full SDK registration
        if !isAlreadyRegistered {
            do {
                // Environment fetches token from service (orchestrating backend communication)
                let tokenResult = try await mobileKeyService.fetchRegistrationToken(
                    deviceId: deviceId,
                    vendorId: vendorId,
                    propertyCode: propertyCode
                )

                // Pass token to plugin for vendor SDK registration
                try await plugin.registerDevice(token: tokenResult.token)

                registrationSuccess = true
                registrationStatus = "Success"
            } catch {
                // Registration failed - still report to backend
                registrationSuccess = false
                registrationStatus = "Failed: \(error.localizedDescription)"
                environmentLog.error("Registration failed: \(error.localizedDescription)")
            }
        }

        // Step 4: Always confirm registration status to backend (success or failure)
        return try await mobileKeyService.confirmDeviceRegistration(
            confirmationNumber: confirmationNumber,
            propertyCode: propertyCode,
            arrivalDate: arrivalDate,
            deviceId: deviceId,
            vendorId: vendorId,
            vendorSdkVersion: sdkVersion,
            customerId: altCustomerId,
            isDeviceRegistered: registrationSuccess,
            registrationStatus: registrationStatus
        )
    }

    /// Create a digital key for a specific trip
    /// - Parameters:
    ///   - confirmationNumber: The reservation confirmation number
    ///   - propertyCode: The property code
    ///   - arrivalDate: The arrival date
    ///   - vendorId: The vendor identifier (e.g., "Onity", "Ving")
    func createDigitalKey(
        confirmationNumber: String,
        propertyCode: String,
        arrivalDate: Date,
        vendorId: String
    ) async throws {
        guard let plugin = findPlugin(for: vendorId) else {
            throw MobileKeyError.initializationFailed(reason: "No plugin registered for vendor: \(vendorId)")
        }

        // Ensure plugin is initialized
        try await plugin.initialize()

        let sdkVersion = await plugin.sdkVersion

        try await mobileKeyService.createDigitalKey(
            confirmationNumber: confirmationNumber,
            propertyCode: propertyCode,
            arrivalDate: arrivalDate,
            deviceId: deviceId,
            vendorId: vendorId,
            vendorSdkVersion: sdkVersion,
            termsAccepted: true
        )
    }

    // MARK: - System State Checks

    /// Check if device has a passcode enabled
    private func checkPasscodeStatus() {
        let context = LAContext()
        var error: NSError?

        // Check if device can evaluate passcode policy
        let canEvaluate = context.canEvaluatePolicy(.deviceOwnerAuthentication, error: &error)

        // Device has passcode if it can evaluate the policy
        isPasscodeEnabled = canEvaluate
    }

    /// Manually refresh system state checks
    func refreshSystemState() {
        checkPasscodeStatus()
        // Bluetooth state is automatically monitored by BluetoothStateManager
    }

    // MARK: - System Requirements Check

    /// Checks for any unmet system requirements and determines which one to show
    /// Returns the first unmet requirement in priority order
    /// This method is called by the computed property `systemRequirementToShow`
    @MainActor
    private func checkForUnmetRequirements() -> SystemRequirement? {
        // Priority order: Bluetooth permission > Bluetooth enabled > Passcode > 2FA

        // Check Bluetooth authorization first
        if bluetoothAuthorizationState != .allowedAlways {
            return .bluetoothPermission
        }

        // Then check if Bluetooth is enabled
//        if !isBluetoothEnabled {
//            return .bluetoothDisabled
//        }

        // Check passcode
        if !isPasscodeEnabled {
            return .passcodeRequired
        }

        // Check two-factor auth (optional - can be skipped)
        if !isTwoFactorAuthEnabled {
            return .twoFactorAuthRecommended
        }

        // All requirements met
        return nil
    }

    /// Determines which system requirement needs to be addressed
    /// Returns the first unmet requirement in priority order
    @MainActor
    func firstUnmetRequirement() -> SystemRequirement? {
        return checkForUnmetRequirements()
    }

    /// Check if all required system requirements are met (2FA is optional)
    var allRequiredSystemRequirementsMet: Bool {
        let requirement = systemRequirementToShow
        return requirement == nil || requirement == .twoFactorAuthRecommended
    }
}

// MARK: - System Requirement Enum

/// Represents the different system requirements for Mobile Key
public enum SystemRequirement: Identifiable {
    case bluetoothPermission      // App doesn't have Bluetooth permission
    case bluetoothDisabled         // Bluetooth is authorized but turned off
    case passcodeRequired          // Device doesn't have a passcode set
    case twoFactorAuthRecommended  // 2FA is recommended but not required

    public var id: String {
        switch self {
        case .bluetoothPermission: return "bluetoothPermission"
        case .bluetoothDisabled: return "bluetoothDisabled"
        case .passcodeRequired: return "passcodeRequired"
        case .twoFactorAuthRecommended: return "twoFactorAuthRecommended"
        }
    }
}

// MARK: - Bluetooth State Manager

/// Helper class to monitor Bluetooth state changes
private class BluetoothStateManager: NSObject, CBCentralManagerDelegate {
    private var centralManager: CBCentralManager?
    private let stateChangeHandler: (Bool, CBManagerAuthorization) -> Void

    init(stateChangeHandler: @escaping (Bool, CBManagerAuthorization) -> Void) {
        self.stateChangeHandler = stateChangeHandler
        super.init()

        // Initialize CBCentralManager - will trigger delegate callback
        self.centralManager = CBCentralManager(delegate: self, queue: nil)
    }

    func centralManagerDidUpdateState(_ central: CBCentralManager) {
        let isEnabled = central.state == .poweredOn
        let authorization = CBCentralManager.authorization
        stateChangeHandler(isEnabled, authorization)
    }
}

// MARK: - AuthAwareObserver

extension MobileKeyEnvironment: AuthAwareObserver {
    public nonisolated func observeAuthState(_ stream: some AsyncSequence<AuthState, Never>) async {
        for await state in stream {
            await MainActor.run {
                switch state {
                case .loggedIn(let guestData):
                    self.altCustomerId = guestData.altCustomerId
                case .loggedOut:
                    self.altCustomerId = nil
                case .authenticating, .unknown:
                    break
                }
            }
        }
    }
}
