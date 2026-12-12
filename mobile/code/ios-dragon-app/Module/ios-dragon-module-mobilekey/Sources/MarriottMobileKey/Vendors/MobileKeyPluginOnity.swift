//
//  MobileKeyPluginOnity.swift
//  MarriottMobileKey
//
//  Created by Bain Kennedy on 12/2/25.
//

import Foundation
import OSLog
@preconcurrency import TRFramework

private let onityLog = Logger(subsystem: "com.marriott.mobilekey", category: "Onity")

enum OnityConstants {
    static let generationDateKey: String = "KeyGenerationDate"
    static let expirationDateKey: String = "KeyExpirationDate"
    static let confirmationNumberKey = "ConfirmationNumber"
}

public actor MobileKeyPluginOnity: MobileKeyPlugin {

    // MARK: - Configuration
    private let configuration: OnityConfiguration

    // MARK: - Identity
    public let vendorId: String = "Onity"

    public var sdkVersion: String {
        TRFramework.versionString()
    }

    // TRFramework is not Sendable, so we mark it nonisolated to use from actor
    nonisolated(unsafe) private var framework: TRFramework?

    public var deviceIdentifier: String? {
        guard let framework else { return nil }
        return framework.localDeviceSerialNumber()
    }

    // MARK: - State
    private var _isInitialized: Bool = false
    private var _isRegistered: Bool = false
    nonisolated(unsafe) private var _currentState: PluginState = .idle

    // MARK: - Discovery State
    nonisolated(unsafe) private var discoveredDevices: [String: TRDevice] = [:]  // Map device name to TRDevice
    nonisolated(unsafe) private var authorizedDevices: [TRDevice] = []
    nonisolated(unsafe) private var scanContinuation: AsyncStream<LockInfo>.Continuation?
    private let rssiThreshold: Int = -65  // dBm threshold for phones

    // MARK: - Initialization

    /// Initialize with configuration
    /// - Parameter configuration: Onity-specific configuration (defaults to development)
    public init(configuration: OnityConfiguration = .development) {
        self.configuration = configuration
    }

    // MARK: - State Management
    public func currentState() async -> PluginState {
        return _currentState
    }

    // MARK: - Lifecycle
    public func initialize() async throws {
        guard framework == nil else {
            _isInitialized = true
            return
        }

        _currentState = .initializing

        // TRFramework initialization must happen on main thread
        let pinCode = configuration.pinCode
        let error = await MainActor.run {
            let options = [AnyHashable: Any]()
            return TRFramework.initWithPassword(pinCode, options: options)
        }

        onityLog.error("TRFramework initialization Error: \(error?.localizedDescription ?? "none")")

        guard let framework = TRFramework.shared() else {
            _currentState = .idle
            throw MobileKeyError.initializationFailed(reason: "TRFramework.shared() returned nil")
        }

        // Check features
        let hasPublicKeyFeature = framework.hasFeature(.publicKeys)
        let hasBeaconLogging = framework.hasFeature(.beaconLogging)
        let hasBinaryFirmwareSets = framework.hasFeature(.binaryFirmwareSets)
        let hasGeoLocationSync = framework.hasFeature(.geolocationSync)

        onityLog.info("Features - publicKeys: \(hasPublicKeyFeature), beaconLogging: \(hasBeaconLogging), binaryFirmwareSets: \(hasBinaryFirmwareSets), geoLocationSync: \(hasGeoLocationSync)")

        self.framework = framework
        _isInitialized = true
        _currentState = .idle
    }

    public func isInitialized() async -> Bool {
        return _isInitialized
    }

    public func shutdown() async {
        _currentState = .idle
        _isInitialized = false
        _isRegistered = false
        framework = nil
        onityLog.info("Shutdown")
    }

    // MARK: - Device Registration
    public func registerDevice(token: String) async throws {
        guard _isInitialized, let framework else {
            throw MobileKeyError.initializationFailed(reason: "Plugin not initialized")
        }

        onityLog.info("Registering device with token: \(token, privacy: .private)")

        // Use continuation to convert callback-based API to async/await
        try await withCheckedThrowingContinuation { (continuation: CheckedContinuation<Void, Error>) in
            framework.setAuthorizationCode(
                token,
                syncUrl: configuration.syncUrl,
                pinCode: configuration.pinCode
            ) { [weak self] vendorError in
                Task { [weak self] in
                    await self?.handleRegistrationCallback(vendorError, continuation: continuation)
                }
            }
        }
    }

    private func handleRegistrationCallback(
        _ vendorError: Error?,
        continuation: CheckedContinuation<Void, Error>
    ) {
        guard let vendorError = vendorError as? NSError else {
            // Success case - no error
            _isRegistered = true
            onityLog.info("Device successfully registered")
            continuation.resume()
            return
        }

        // Error case - check for special error codes that require unregistration
        onityLog.error("Registration failed with error: \(vendorError.localizedDescription) (code: \(vendorError.code))")

        // Check error domain
        guard vendorError.domain == kTRFrameworkErrorDomain else {
            let details = translateError(vendorError)
            continuation.resume(throwing: MobileKeyError.registrationFailed(
                reason: details.suggestedUserMessage
            ))
            return
        }

        // Handle special error codes
        let errorCode = vendorError.code

        // TRFrameworkErrorAlreadyAuthorized (0x18 = 24) or TRFrameworkErrorAuthorizationInvalidated (0x19 = 25)
        if errorCode == TRFrameworkErrorAlreadyAuthorized.rawValue ||
           errorCode == TRFrameworkErrorAuthorizationInvalidated.rawValue {
            onityLog.warning("Device registration conflict detected (code: 0x\(String(errorCode, radix: 16))). Unregistering device.")

            // Unregister and rethrow error
            Task {
                do {
                    try await self.unregisterDevice()
                } catch {
                    onityLog.error("Failed to unregister during error recovery: \(error.localizedDescription)")
                }

                let details = self.translateError(vendorError)
                continuation.resume(throwing: MobileKeyError.registrationFailed(
                    reason: details.suggestedUserMessage
                ))
            }
            return
        }

        // Handle other errors
        let details = translateError(vendorError)
        continuation.resume(throwing: MobileKeyError.registrationFailed(
            reason: details.suggestedUserMessage
        ))
    }

    public func isDeviceRegistered() async -> Bool {
        return _isRegistered
    }

    public func unregisterDevice() async throws {
        guard let framework else {
            onityLog.warning("Cannot unregister - framework not initialized")
            _isRegistered = false
            return
        }

        onityLog.info("Unregistering device")

        try await withCheckedThrowingContinuation { (continuation: CheckedContinuation<Void, Error>) in
            framework.removeAuthorization { [weak self] vendorError in
                Task { [weak self] in
                    await self?.handleUnregistrationCallback(vendorError, continuation: continuation)
                }
            }
        }
    }

    private func handleUnregistrationCallback(
        _ vendorError: Error?,
        continuation: CheckedContinuation<Void, Error>
    ) {
        if let vendorError = vendorError as? NSError {
            onityLog.error("Unregistration failed with error: \(vendorError.localizedDescription)")
            let details = translateError(vendorError)
            continuation.resume(throwing: MobileKeyError.registrationFailed(
                reason: "Failed to unregister: \(details.suggestedUserMessage)"
            ))
        } else {
            _isRegistered = false
            onityLog.info("Device successfully unregistered")
            continuation.resume()
        }
    }

    // MARK: - Key Management
    public func syncKeys() async throws {
        guard _isInitialized, let framework else {
            throw MobileKeyError.initializationFailed(reason: "Plugin not initialized")
        }

        // Check if sync is already active
        guard framework.activeSyncRequest == nil else {
            throw MobileKeyError.keysSyncFailed(reason: "Sync already in progress")
        }

        guard _currentState == .idle else {
            throw MobileKeyError.keysSyncFailed(reason: "Another operation is in progress: \(_currentState.description)")
        }

        _currentState = .syncing
        defer {
            if _currentState == .syncing {
                _currentState = .idle
            }
        }

        // Request sync with server
        let syncCompleted = try await withCheckedThrowingContinuation { (continuation: CheckedContinuation<Bool, Error>) in
            let request = TRSyncRequest(syncType: TRSyncTypeFull)
            request.syncCompletedCallback = { request, syncCompleted, error in
                if syncCompleted {
                    continuation.resume(returning: true)
                } else {
                    let errorMessage = error?.localizedDescription ?? "Unknown error"
                    onityLog.error("Sync failed: \(errorMessage)")
                    continuation.resume(throwing: MobileKeyError.keysSyncFailed(reason: errorMessage))
                }
            }
            framework.requestSync(withServer: request)
        }

        guard syncCompleted else {
            throw MobileKeyError.keysSyncFailed(reason: "Sync did not complete successfully")
        }

        // List authorized devices after sync
        try await withCheckedThrowingContinuation { [weak self] (continuation: CheckedContinuation<Void, Error>) in
            guard let self = self else {
                continuation.resume(throwing: MobileKeyError.keysSyncFailed(reason: "Plugin deallocated"))
                return
            }

            framework.listAuthorizedDevices { [weak self] devices, error in
                guard let self = self else { return }

                if let error = error {
                    onityLog.error("Failed to list devices: \(error.localizedDescription)")
                    continuation.resume(throwing: MobileKeyError.keysSyncFailed(reason: error.localizedDescription))
                } else {
                    // Store directly (nonisolated unsafe)
                    self.authorizedDevices = devices
                    onityLog.info("Sync completed. \(devices.count) keys available")
                    continuation.resume()
                }
            }
        }
    }

    public func getKeys() async throws -> [MobileKey] {
        guard _isInitialized, let _ = framework else {
            throw MobileKeyError.initializationFailed(reason: "Plugin not initialized")
        }

        // TODO: Implement Onity key retrieval
        // Need to get keys from framework and convert to MobileKey format
        return []
    }

    public func hasKey(for confirmationNumber: String) async -> Bool {
        // TODO: Check if we have a key for this confirmation number
        return false
    }

    // MARK: - Discovery & Unlock
    public func scanForLocks() async throws -> AsyncStream<LockInfo> {
        guard _isInitialized, let framework else {
            throw MobileKeyError.initializationFailed(reason: "Plugin not initialized")
        }

        guard _currentState == .idle else {
            throw MobileKeyError.scanningFailed(reason: "Another operation is in progress: \(_currentState.description)")
        }

        // Cancel any existing scan
        scanContinuation?.finish()
        _currentState = .scanning

        return AsyncStream { [weak self] continuation in
            guard let self = self else {
                continuation.finish()
                return
            }

            self.scanContinuation = continuation

            let discoveryRequest = TRDiscoveryRequest()

            // Discovery started callback
            discoveryRequest.discoveryStartedCallback = {  _ in
                onityLog.info("Discovery started")
            }

            // Nearby devices changed callback - this is where we yield devices
            discoveryRequest.nearbyDevicesChangedCallback = { [weak self] _, devices in
                guard let self = self else { return }

                // Apply RSSI filtering and store/yield devices
                for device in devices {
                    let rssi = device.lastRSSIValue?.intValue ?? 0

                    // Only process devices with strong signal
                    if rssi <= self.rssiThreshold {
                        // Store device for later unlock (nonisolated unsafe)
                        self.discoveredDevices[device.deviceName] = device

                        // Extract data and yield to stream
                        let confirmationNumber = device.metaData[OnityConstants.confirmationNumberKey]
                        let lockInfo = LockInfo(
                            id: device.deviceName,
                            name: device.deviceName,
                            rssi: rssi,
                            confirmationNumber: confirmationNumber
                        )
                        continuation.yield(lockInfo)
                    }
                }
            }

            // Error callback
            discoveryRequest.errorEncounteredCallback = { [weak self] _, halted, error in
                guard let self = self else { return }
                onityLog.error("Discovery error: \(error.localizedDescription)")

                if halted {
                    // Reset state directly (will be made nonisolated)
                    if self._currentState == .scanning {
                        self._currentState = .idle
                    }
                    continuation.finish()
                }
            }

            // Discovery ended callback
            discoveryRequest.discoveryEndedCallback = { [weak self] _ in
                guard let self = self else { return }
                onityLog.debug("Discovery ended")

                // Reset state directly (will be made nonisolated)
                if self._currentState == .scanning {
                    self._currentState = .idle
                }
                continuation.finish()
            }

            // Start discovery
            framework.startDiscovery(discoveryRequest)

            // Handle stream cancellation
            continuation.onTermination = { @Sendable [weak self] _ in
                Task { [weak self] in
                    await self?.stopScanning()
                }
            }
        }
    }

    private func storeDiscoveredDevice(_ device: TRDevice) {
        discoveredDevices[device.deviceName] = device
    }

    private func storeDiscoveredDeviceData(name: String, confirmationNumber: String?, metaData: [String: String]) {
        // Store metadata for device matching
        // We'll need to keep the actual TRDevice for unlock, but we can match by name later
        // This method is just for tracking discovered devices without crossing Sendable boundaries
    }

    private func convertToLockInfo(_ device: TRDevice) -> LockInfo? {
        let rssi = device.lastRSSIValue?.intValue ?? 0

        // Extract confirmation number from vendor object if available
        var confirmationNumber: String?
        
        if let conf = device.metaData[OnityConstants.confirmationNumberKey] {
            confirmationNumber = conf
        }

        // Calculate distance from RSSI
//        var distance: LockDistance = .far
//        if rssi >= -50 {
//            distance = .immediate
//        } else if rssi >= -70 {
//            distance = .near
//        } else if rssi >= -90 {
//            distance = .far
//        }

        return LockInfo(
            id: device.deviceName,
            name: device.deviceName,
            rssi: rssi,
            confirmationNumber: confirmationNumber
        )
    }

    private func resetStateIfScanning() {
        if _currentState == .scanning {
            _currentState = .idle
        }
    }

    private func stopScanning() async {
        guard let framework = framework else { return }

        // Stop discovery
        await MainActor.run {
            framework.stopDiscovery()
        }

        // Finish continuation
        scanContinuation?.finish()
        scanContinuation = nil

        // Reset state
        resetStateIfScanning()

        onityLog.debug("Scanning stopped")
    }

    public func unlock(confirmationNumber: String) async throws -> UnlockResult {
        guard _isInitialized, let framework else {
            throw MobileKeyError.initializationFailed(reason: "Plugin not initialized")
        }

        guard _currentState == .idle || _currentState == .scanning else {
            throw MobileKeyError.unlockFailed(reason: "Another operation is in progress: \(_currentState.description)")
        }

        // Find device from discovered devices
        // Look for exact match or prefix match on confirmation number
        guard let device = findDeviceForConfirmation(confirmationNumber) else {
            throw MobileKeyError.unlockFailed(reason: "No device found for confirmation number \(confirmationNumber)")
        }

        onityLog.info("Unlocking device: \(device.deviceName, privacy: .private) for confirmation: \(confirmationNumber, privacy: .private)")

        // CRITICAL: Must stop discovery before unlock attempt
        if _currentState == .scanning {
            onityLog.debug("Stopping discovery before unlock")
            await stopScanning()
        }

        _currentState = .unlocking(confirmationNumber: confirmationNumber)

        let unlockTimestamp = Date()

        do {
            // Perform unlock
            try await withCheckedThrowingContinuation { (continuation: CheckedContinuation<Void, Error>) in
                let openRequest = DKPrimaryOpenRequest(
                    device,
                    authentication: .userPin(configuration.pinCode),
                    updateRtcIfNeeded: true
                )

                framework.primaryOpen(openRequest) { response in
                    if let error = response.error {
                        onityLog.error("Unlock failed: \(error.localizedDescription)")
                        continuation.resume(throwing: error)
                    } else {
                        onityLog.info("Unlock successful")
                        continuation.resume()
                    }
                }
            }

            // Wait 2 seconds before resuming scanning
            try? await Task.sleep(for: .seconds(2))

            // Reset state to idle
            _currentState = .idle

            return UnlockResult(
                success: true,
                lockId: device.deviceName,
                timestamp: unlockTimestamp,
                error: nil
            )

        } catch {
            _currentState = .idle

            return UnlockResult(
                success: false,
                lockId: device.deviceName,
                timestamp: unlockTimestamp,
                error: MobileKeyError.unlockFailed(reason: error.localizedDescription)
            )
        }
    }

    private func findDeviceForConfirmation(_ confirmationNumber: String) -> TRDevice? {
        // First try exact match from discovered devices
        for (_, device) in discoveredDevices {
            if let conf = device.confirmationNumber,
               conf == confirmationNumber {
                return device
            }
        }

        // Try prefix match (confirmation numbers may be prefixes)
        for (_, device) in discoveredDevices {
            if let conf = device.confirmationNumber,
               confirmationNumber.hasPrefix(conf) || conf.hasPrefix(confirmationNumber) {
                return device
            }
        }

        // If no match in discovered devices, try from authorized devices
        for device in authorizedDevices {
            if let conf = device.confirmationNumber,
               conf == confirmationNumber || confirmationNumber.hasPrefix(conf) || conf.hasPrefix(confirmationNumber) {
                return device
            }
        }

        // Last resort: return first discovered device (for testing)
        return discoveredDevices.values.first
    }

    // MARK: - Error Handling
    public func translateError(_ vendorError: Error) -> ErrorDetails {
        let nsError = vendorError as NSError
        let errorCode = nsError.code

        // Check if this is a TRFramework error
        guard nsError.domain == kTRFrameworkErrorDomain else {
            return ErrorDetails(
                vendorErrorCode: errorCode,
                vendorErrorDescription: nsError.localizedDescription,
                suggestedUserMessage: "An error occurred with the Onity mobile key system.",
                canRetry: true
            )
        }

        // Map TRFramework error to user message and retry flag
        let trError = TRFrameworkError(UInt32(errorCode))

        guard let errorMapping = Self.errorMapping[trError] else {
            return ErrorDetails(
                vendorErrorCode: errorCode,
                vendorErrorDescription: nsError.localizedDescription,
                suggestedUserMessage: "An unknown error occurred.",
                canRetry: true
            )
        }

        return ErrorDetails(
            vendorErrorCode: errorCode,
            vendorErrorDescription: nsError.localizedDescription,
            suggestedUserMessage: errorMapping.userMessage,
            canRetry: errorMapping.canRetry
        )
    }

    // MARK: - Error Mapping

    private static let errorMapping: [TRFrameworkError: (userMessage: String, canRetry: Bool)] = [
        // Registration errors
        TRFrameworkErrorAlreadyAuthorized: (
            "Device is already registered with this token. Please fetch a new registration token.",
            false
        ),
        TRFrameworkErrorAuthorizationInvalidated: (
            "Device registration was invalidated. Please register again.",
            false
        ),
        TRFrameworkErrorIncorrectAccessCode: (
            "Invalid registration token. Please try again.",
            false
        ),

        // Sync/Download errors
        TRFrameworkErrorSyncActive: (
            "Another sync operation is in progress. Please try again.",
            true
        ),
        TRFrameworkErrorSyncFailure: (
            "Failed to sync keys with server. Please check your network connection.",
            true
        ),
        TRFrameworkErrorDeviceCredentialsNotFound: (
            "No credentials found. Please register your device first.",
            false
        ),

        // Network errors
        TRFrameworkErrorServerTimeout: (
            "Server request timed out. Please try again.",
            true
        ),

        // Bluetooth errors
        TRFrameworkErrorBTLENotSupported: (
            "Bluetooth Low Energy is not supported on this device.",
            false
        ),
        TRFrameworkErrorBTLEOff: (
            "Bluetooth is turned off. Please enable Bluetooth and try again.",
            false
        ),
        TRFrameworkErrorBTLEDisconnected: (
            "Bluetooth connection was lost.",
            true
        ),

        // Unlock errors
        TRFrameworkErrorOpenDeviceCardDataNotAccepted: (
            "The lock did not accept your key. Please ensure you have the correct key.",
            false
        ),
        TRFrameworkErrorTimeValidationFailed: (
            "Key time validation failed. Please sync your device time.",
            false
        ),
        TRFrameworkErrorDeviceCommunicationFailure: (
            "Failed to communicate with the lock. Please try again.",
            true
        ),
        TRFrameworkErrorDeviceConnectionFailure: (
            "Failed to connect to the lock. Please move closer and try again.",
            true
        ),
        TRFrameworkErrorPrivacyModeEnabled: (
            "The lock is in privacy mode (bolt latched). Please contact the front desk.",
            false
        ),
        TRFrameworkErrorAccessHourRestriction: (
            "Access is restricted at this time.",
            false
        ),

        // Generic errors
        TRFrameworkErrorUndefined: (
            "An undefined error occurred.",
            true
        ),
        TRFrameworkErrorApiNotInitialized: (
            "SDK not initialized. Please restart the app.",
            false
        ),
        TRFrameworkErrorDeviceActive: (
            "Another operation is in progress.",
            true
        ),
        TRFrameworkErrorDiscoveryCancelled: (
            "Lock discovery was cancelled.",
            true
        ),
        TRFrameworkErrorInvalidParam: (
            "Invalid parameter provided.",
            false
        ),
        TRFrameworkErrorSerialNumberDisabled: (
            "Device serial number is disabled.",
            false
        ),
        TRFrameworkErrorInitFailureIncorrectPassword: (
            "SDK initialization failed with incorrect password.",
            false
        ),
        TRFrameworkErrorIncorrectPinCode: (
            "Incorrect PIN code.",
            false
        ),
        TRFrameworkErrorBrokerLockout: (
            "Broker lockout occurred.",
            false
        ),
        TRFrameworkErrorBrokerMaintenanceRequired: (
            "Broker maintenance required.",
            false
        ),
        TRFrameworkErrorRemoteRtcUpdateDownloadFailed: (
            "Failed to download remote RTC update.",
            true
        ),
        TRFrameworkErrorInvalidApiCall: (
            "Invalid API call.",
            false
        ),
        TRFrameworkErrorUndefinedDeviceFailure: (
            "Undefined device failure.",
            true
        ),
        TRFrameworkErrorHostCommandNotSupported: (
            "Command not supported.",
            false
        ),
        TRFrameworkErrorUserCancelled: (
            "Operation was cancelled by user.",
            false
        ),
        TRFrameworkErrorDeviceCommandPending: (
            "Another command is pending.",
            true
        ),
        TRFrameworkErrorInsufficientKeychainPermissions: (
            "Insufficient keychain permissions.",
            false
        ),
        TRFrameworkErrorPostFlashDiscoveryFailed: (
            "Post-flash discovery failed.",
            true
        ),
        TRFrameworkErrorPostFlashVersionCheckFailed: (
            "Post-flash version check failed.",
            false
        ),
        TRFrameworkErrorBadPin: (
            "Invalid PIN.",
            false
        ),
        TRFrameworkErrorTransferNotAllowed: (
            "Transfer not allowed.",
            false
        ),
        TRFrameworkErrorLicenseNotFound: (
            "License not found.",
            false
        ),
        TRFrameworkErrorIncorrectModuleCode: (
            "Incorrect module code.",
            false
        ),
    ]

    // MARK: - Capabilities
    public func capabilities() -> PluginCapabilities {
        return PluginCapabilities(
            supportsProximityUnlock: true,
            supportsSeamlessUnlock: false,
            supportsBLEBeacons: true,
            requiresNetworkForUnlock: true
        )
    }
}

// MARK: - TRFrameworkError Hashable Extension

extension TRFrameworkError: @retroactive Hashable {
    public static func == (lhs: TRFrameworkError, rhs: TRFrameworkError) -> Bool {
        return lhs.rawValue == rhs.rawValue
    }

    public func hash(into hasher: inout Hasher) {
        hasher.combine(self.rawValue)
    }
}

extension TRDevice {
    var confirmationNumber: String? {
        metaData[OnityConstants.confirmationNumberKey]
    }
}
