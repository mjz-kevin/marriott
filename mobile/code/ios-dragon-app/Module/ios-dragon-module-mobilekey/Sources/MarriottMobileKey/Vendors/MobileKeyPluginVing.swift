//
//  MobileKeyPluginVing.swift
//  MarriottMobileKey
//
//  Created by Bain Kennedy on 12/2/25.
//

import Foundation
import OSLog
@preconcurrency import SeosMobileKeysSDK

private let vingLog = Logger(subsystem: "com.marriott.mobilekey", category: "Ving")

private enum VingConstants {
    static let keyIssuedDateFormat = "yyyy-MM-dd'T'HH:mm:ss"
}

public actor MobileKeyPluginVing: MobileKeyPlugin {

    // MARK: - Configuration
    private let configuration: VingConfiguration

    // MARK: - Identity
    public let vendorId: String = "Ving"

    public var sdkVersion: String {
        MobileKeysManager.sdkVersion
    }

    // MobileKeysManager is not Sendable, so we mark it nonisolated to use from actor
    nonisolated(unsafe) private var mobileKeysManager: MobileKeysManager?

    public var deviceIdentifier: String? {
        // Ving SDK doesn't expose device ID directly
        return nil
    }

    // MARK: - State
    private var _isInitialized: Bool = false
    private var _isRegistered: Bool = false
    private var _currentState: PluginState = .idle
    nonisolated(unsafe) private var scanContinuation: AsyncStream<LockInfo>.Continuation?

    // Delegate must be retained and typed as VingDelegate for callback access
    nonisolated(unsafe) private var vingDelegate: VingDelegate?

    // MARK: - Discovery State
    /// Track discovered readers for unlock matching
    nonisolated(unsafe) private var discoveredReaders: [String: MobileKeysReader] = [:]

    // MARK: - Unlock State
    /// Continuation for waiting on unlock result
    nonisolated(unsafe) private var unlockContinuation: CheckedContinuation<UnlockResult, Never>?
    /// The confirmation number we're currently trying to unlock
    nonisolated(unsafe) private var unlockingConfirmationNumber: String?

    /// Service codes for scanning - includes configured code plus common codes for compatibility
    private var lockServiceCodes: [Int] {
        // Include configured code and common fallbacks
        let codes = Set([
            configuration.lockServiceCode,
            VingConfiguration.LockServiceCode.starwood.rawValue  // Always include starwood for compatibility
        ])
        return Array(codes).sorted()
    }

    /// Supported opening types for BLE scanning
    private var supportedOpeningTypes: [MobileKeysOpeningType] {
        [.proximity, .seamless]
    }

    // MARK: - Initialization

    /// Initialize with configuration
    /// - Parameter configuration: Ving-specific configuration (defaults to development)
    public init(configuration: VingConfiguration = .development) {
        self.configuration = configuration
    }

    // MARK: - State Management
    public func currentState() async -> PluginState {
        return _currentState
    }

    // MARK: - Lifecycle
    /// Initialize the Ving SDK following official integration steps:
    /// 1. Create MobileKeysManager with delegate and options
    /// 2. Call startup() to initialize secure storage
    /// 3. Check isEndpointSetup() to determine registration state
    /// Note: If endpoint is not setup, that's expected on first install - user must call registerDevice()
    public func initialize() async throws {
        guard mobileKeysManager == nil else {
            _isInitialized = true
            return
        }

        _currentState = .initializing

        // Step 1: Build configuration options
        let shortVersion = Bundle.main.infoDictionary?["CFBundleShortVersionString"] as? String ?? "1.0"
        let appVersion = Bundle.main.infoDictionary?["CFBundleVersion"] as? String ?? "1"
        let version = "\(configuration.applicationId)-\(shortVersion) (\(appVersion))"

        let options: [MobileKeysOption: Any] = [
            .applicationId: configuration.applicationId,
            .version: version,
            .enableAnalytics: true
        ]

        // Create and retain the delegate
        let vingDelegate = VingDelegate()

        // Step 1: Create MobileKeysManager instance
        let manager: MobileKeysManager
        do {
            manager = try MobileKeysManager(delegate: vingDelegate, options: options)
        } catch {
            _currentState = .idle
            vingLog.error("Failed to create MobileKeysManager: \(error.localizedDescription)")
            throw MobileKeyError.initializationFailed(reason: "Failed to create SDK manager: \(error.localizedDescription)")
        }

        // Step 2: Startup the SDK
        let status: MobileKeysStatus
        do {
            status = try await manager.startup()
        } catch {
            _currentState = .idle
            vingLog.error("Startup failed: \(error.localizedDescription)")
            throw MobileKeyError.initializationFailed(reason: "SDK startup failed: \(error.localizedDescription)")
        }

        guard status == .success else {
            _currentState = .idle
            vingLog.warning("Startup returned non-success status: \(String(describing: status))")
            throw MobileKeyError.initializationFailed(reason: "Startup returned status: \(status)")
        }

        vingLog.info("SDK startup successful")

        // Step 3: Check if endpoint is setup (key storage personalized)
        let isEndpointReady = await manager.isEndpointSetup()

        // Store manager regardless of endpoint state - user can register later
        self.mobileKeysManager = manager
        self.vingDelegate = vingDelegate
        _isInitialized = true
        _isRegistered = isEndpointReady
        _currentState = .idle

        if isEndpointReady {
            vingLog.info("Endpoint is setup - ready for key operations")
        } else {
            vingLog.info("Endpoint not setup - device registration required via registerDevice()")
        }
    }

    public func isInitialized() async -> Bool {
        return _isInitialized
    }

    public func shutdown() async {
        _currentState = .idle
        _isInitialized = false
        _isRegistered = false
        mobileKeysManager = nil
        scanContinuation?.finish()
        scanContinuation = nil
        vingLog.info("Shutdown")
    }

    // MARK: - Device Registration
    /// Step 4 from SDK docs: Setup endpoint with invitation code
    /// Token format: "XXXX-XXXX-XXXX-XXXX"
    /// On failure with RetryError, the same code can be retried
    public func registerDevice(token: String) async throws {
        guard _isInitialized, let manager = mobileKeysManager else {
            throw MobileKeyError.initializationFailed(reason: "Plugin not initialized")
        }

        vingLog.info("Registering device with invitation code...")

        do {
            // SDK 10.0.0: setupEndpoint() is async and returns Bool
            let success = try await manager.setupEndpoint(token)

            if success {
                _isRegistered = true
                vingLog.info("Device registered successfully")
            } else {
                vingLog.warning("Registration returned false")
                throw MobileKeyError.registrationFailed(reason: "setupEndpoint returned false")
            }
        } catch let error as MobileKeyError {
            // Re-throw our own errors
            throw error
        } catch {
            // Handle SDK errors - check for retryable errors
            let nsError = error as NSError
            vingLog.error("Registration failed: \(error.localizedDescription) (code: \(nsError.code))")

            // Per SDK docs: errors ending with "RetryError" can be retried with same code
            let errorDetails = translateError(error)
            throw MobileKeyError.registrationFailed(reason: errorDetails.suggestedUserMessage)
        }
    }

    public func isDeviceRegistered() async -> Bool {
        guard let manager = mobileKeysManager else { return false }

        // SDK 10.0.0: isEndpointSetup() is now async
        return await manager.isEndpointSetup()
    }

    /// Unregister the endpoint from the TSM server
    /// Per SDK docs: This contacts TSM to request removal. If successful, endpoint is no longer personalized.
    public func unregisterDevice() async throws {
        guard let manager = mobileKeysManager else {
            // If no manager, just reset state
            _isRegistered = false
            vingLog.warning("No manager - resetting registration state")
            return
        }

        vingLog.info("Unregistering device...")

        do {
            // SDK 10.0.0: unregisterEndpoint() is async and returns summary
            let summary = try await manager.unregisterEndpoint()
            _isRegistered = false
            vingLog.info("Device unregistered successfully. Summary: \(String(describing: summary))")
        } catch {
            vingLog.error("Unregistration failed: \(error.localizedDescription)")
            // Still reset local state even if server call failed
            _isRegistered = false
            throw MobileKeyError.registrationFailed(reason: "Unregistration failed: \(error.localizedDescription)")
        }
    }

    // MARK: - Key Management
    /// Update keys from the Mobile Keys Seos TSM Server
    /// Per SDK docs: Should be called on startup, on push notification, or manual refresh
    /// Note: Can return .successWithEndpointTerminated if endpoint was uninstalled remotely
    public func syncKeys() async throws {
        guard _isInitialized, let manager = mobileKeysManager else {
            throw MobileKeyError.initializationFailed(reason: "Plugin not initialized")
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

        vingLog.info("Syncing keys from TSM server...")

        do {
            // SDK 10.0.0: updateEndpoint() is async and returns (status, summary)
            let (status, summary) = try await manager.updateEndpoint()

            switch status {
            case .success:
                vingLog.info("Keys synced successfully. Summary: \(String(describing: summary))")

            case .successWithEndpointTerminated:
                // Per SDK docs: endpoint was uninstalled remotely
                vingLog.warning("Endpoint was terminated during sync. Summary: \(String(describing: summary))")
                _isRegistered = false
                throw MobileKeyError.keysSyncFailed(reason: "Endpoint was terminated. Re-registration required.")

            @unknown default:
                vingLog.warning("Unknown sync status: \(String(describing: status))")
                throw MobileKeyError.keysSyncFailed(reason: "Unexpected sync status: \(status)")
            }
        } catch let error as MobileKeyError {
            throw error
        } catch {
            vingLog.error("Sync failed: \(error.localizedDescription)")
            throw MobileKeyError.keysSyncFailed(reason: error.localizedDescription)
        }
    }

    public func getKeys() async throws -> [MobileKey] {
        guard _isInitialized, let manager = mobileKeysManager else {
            throw MobileKeyError.initializationFailed(reason: "Plugin not initialized")
        }

        // SDK 10.0.0: listMobileKeys() is now async
        let apiKeys = try await manager.listMobileKeys()

        // Convert Ving keys to MobileKey format
        return apiKeys.compactMap { apiKey in
            convertVingKeyToMobileKey(apiKey)
        }
    }

    public func hasKey(for confirmationNumber: String) async -> Bool {
        guard let keys = try? await getKeys() else { return false }
        return keys.contains { $0.confirmationNumber == confirmationNumber }
    }

    // MARK: - Discovery & Unlock

    /// Start scanning for nearby Ving locks
    /// Returns an AsyncStream that yields LockInfo objects as readers are discovered
    /// The scan continues until the stream is cancelled or stopScanning() is called
    public func scanForLocks() async throws -> AsyncStream<LockInfo> {
        guard _isInitialized, let manager = mobileKeysManager else {
            throw MobileKeyError.initializationFailed(reason: "Plugin not initialized")
        }

        guard _currentState == .idle else {
            throw MobileKeyError.scanningFailed(reason: "Another operation is in progress: \(_currentState.description)")
        }

        // Stop any existing scan first
        await stopScanning()

        _currentState = .scanning
        discoveredReaders.removeAll()

        vingLog.info("Starting lock discovery...")

        // Capture values before entering synchronous closure
        let openingTypes = supportedOpeningTypes
        let serviceCodes = lockServiceCodes

        // Set up delegate callback before starting scan
        vingDelegate?.onReaderDiscovered = { [weak self] reader in
            guard let self else { return }

            // Track reader for unlock matching (use uuid as key)
            if let uuid = reader.uuid {
                self.discoveredReaders[uuid] = reader
            }

            // Convert to LockInfo and yield to stream
            if let lockInfo = self.convertReaderToLockInfo(reader) {
                self.scanContinuation?.yield(lockInfo)
            }
        }

        // Start BLE scanning with service codes for all Marriott environments
        // SDK 10.0: startReaderScan is synchronous, discoveries come via delegate
        do {
            try manager.startReaderScan(
                in: .optimizePowerConsumption,
                supportedOpeningTypes: openingTypes,
                lockServiceCodes: serviceCodes
            )
            vingLog.info("BLE scan started with service codes: \(serviceCodes)")
        } catch {
            vingLog.error("Failed to start BLE scan: \(error.localizedDescription)")
            _currentState = .idle
            throw MobileKeyError.scanningFailed(reason: error.localizedDescription)
        }

        // Create the AsyncStream for discovered locks
        return AsyncStream { [weak self] continuation in
            guard let self else {
                continuation.finish()
                return
            }

            // Store continuation for yielding discovered locks
            self.scanContinuation = continuation

            // Handle stream termination (user cancelled or consumer stopped)
            continuation.onTermination = { @Sendable [weak self] _ in
                Task { [weak self] in
                    await self?.stopScanning()
                }
            }
        }
    }

    /// Stop any active BLE scanning
    public func stopScanning() async {
        guard let manager = mobileKeysManager else { return }

        // Stop the SDK's BLE scan
        if manager.isScanning() {
            manager.stopReaderScan()
            vingLog.debug("BLE scan stopped")
        }

        // Clear delegate callback
        vingDelegate?.onReaderDiscovered = nil

        // Finish the stream
        scanContinuation?.finish()
        scanContinuation = nil

        // Clear discovered readers
        discoveredReaders.removeAll()

        // Reset state if we were scanning
        if _currentState == .scanning {
            _currentState = .idle
        }
    }

    /// Convert a Ving reader to our LockInfo model
    /// Note: Ving SDK doesn't expose RSSI directly - the SDK handles proximity internally
    /// via closestReader(withinRangeOf:) for opening decisions
    /// This is nonisolated because it only transforms data without accessing actor state
    nonisolated private func convertReaderToLockInfo(_ reader: MobileKeysReader) -> LockInfo? {
        // MobileKeysReader properties are implicitly unwrapped optionals from ObjC
        guard let uuid = reader.uuid, let name = reader.name else {
            vingLog.warning("Reader missing uuid or name - skipping")
            return nil
        }

        // Ving SDK doesn't expose RSSI directly; use a default "near" value
        // The SDK's closestReader(withinRangeOf:) handles proximity for unlock decisions
        let defaultRssi = -70 // "near" range

        return LockInfo(
            id: uuid,
            name: name,
            rssi: defaultRssi,
            confirmationNumber: nil // Reader doesn't know confirmation number
        )
    }

    public func unlock(confirmationNumber: String) async throws -> UnlockResult {
        guard _isInitialized, let manager = mobileKeysManager else {
            throw MobileKeyError.initializationFailed(reason: "Plugin not initialized")
        }

        guard _currentState == .idle || _currentState == .scanning else {
            throw MobileKeyError.unlockFailed(reason: "Another operation is in progress: \(_currentState.description)")
        }

        // Verify we have a key for this confirmation number
        guard let key = await findKey(for: confirmationNumber) else {
            vingLog.warning("No key found for confirmation: \(confirmationNumber, privacy: .private)")
            throw MobileKeyError.unlockFailed(reason: "No key found for confirmation number")
        }

        // Check key expiration
        if key.isExpired {
            vingLog.warning("Key expired: \(confirmationNumber, privacy: .private)")
            throw MobileKeyError.unlockFailed(reason: "Key has expired")
        }

        vingLog.info("Starting unlock for confirmation: \(confirmationNumber, privacy: .private)")

        // Stop any ongoing scan first
        if _currentState == .scanning {
            await stopScanning()
            vingLog.debug("Stopped existing scan before unlock")
        }

        _currentState = .unlocking(confirmationNumber: confirmationNumber)
        unlockingConfirmationNumber = confirmationNumber
        discoveredReaders.removeAll()

        // Capture values before entering synchronous closure
        let openingTypes = supportedOpeningTypes
        let serviceCodes = lockServiceCodes

        // Set up delegate callbacks for unlock flow
        setupUnlockCallbacks()

        // Start BLE scanning - the SDK will automatically attempt unlock when it finds a reader
        do {
            try manager.startReaderScan(
                in: .optimizePowerConsumption,
                supportedOpeningTypes: openingTypes,
                lockServiceCodes: serviceCodes
            )
            vingLog.info("BLE scan started for unlock")
        } catch {
            cleanupUnlockState()
            vingLog.error("Failed to start BLE scan for unlock: \(error.localizedDescription)")
            throw MobileKeyError.unlockFailed(reason: error.localizedDescription)
        }

        // Wait for unlock result via continuation
        // The result will come through the delegate callbacks
        let result = await withCheckedContinuation { (continuation: CheckedContinuation<UnlockResult, Never>) in
            self.unlockContinuation = continuation
        }

        // Clean up after unlock attempt
        cleanupUnlockState()

        vingLog.info("Unlock completed: success=\(result.success)")
        return result
    }

    /// Set up delegate callbacks for the unlock flow
    private func setupUnlockCallbacks() {
        // Track discovered readers
        vingDelegate?.onReaderDiscovered = { [weak self] reader in
            guard let self else { return }
            if let uuid = reader.uuid {
                self.discoveredReaders[uuid] = reader
            }
            let readerName = reader.name ?? "Unknown"
            vingLog.debug("Reader discovered during unlock: \(readerName, privacy: .private)")
        }

        // Allow unlock attempt when SDK asks
        // Note: Return true to allow unlock attempts - the SDK handles the actual unlock
        vingDelegate?.onShouldAttemptOpen = { reader in
            let readerName = reader.name ?? "Unknown"
            vingLog.info("Allowing unlock attempt on reader: \(readerName, privacy: .private)")
            return true
        }

        // Handle unlock result
        vingDelegate?.onUnlockResult = { [weak self] reader, result in
            guard let self else { return }

            let readerName = reader.name ?? "Unknown"

            // Parse the result - check the opening status
            let unlockResult = self.parseUnlockResult(reader: reader, openingResult: result)

            vingLog.info("Unlock result from \(readerName, privacy: .private): success=\(unlockResult.success)")

            // Resume the continuation with the result
            self.unlockContinuation?.resume(returning: unlockResult)
            self.unlockContinuation = nil
        }

        // Handle connection failure
        vingDelegate?.onConnectionFailed = { [weak self] reader, status in
            guard let self else { return }

            let readerName = reader.name ?? "Unknown"
            let readerId = reader.uuid ?? "Unknown"
            vingLog.error("Connection failed to reader: \(readerName, privacy: .private), status: \(status.rawValue)")

            // Resume with failure
            let failureResult = UnlockResult(
                success: false,
                lockId: readerId,
                error: .unlockFailed(reason: "Failed to connect to lock (status: \(status.rawValue))")
            )

            self.unlockContinuation?.resume(returning: failureResult)
            self.unlockContinuation = nil
        }
    }

    /// Parse the unlock result from the SDK's MobileKeysOpeningResult
    /// The SDK provides the status directly - we use the opening status to determine success
    nonisolated private func parseUnlockResult(reader: MobileKeysReader, openingResult: MobileKeysOpeningResult) -> UnlockResult {
        let readerId = reader.uuid ?? "Unknown"

        // Check the opening status from the SDK
        let status = openingResult.status

        // MobileKeysOpeningStatusType values:
        // .success = 0 means the door was unlocked successfully
        // Other values indicate various failures
        let isSuccess = (status == .success)

        if isSuccess {
            vingLog.info("Unlock successful for lock: \(readerId, privacy: .private)")
            return UnlockResult(
                success: true,
                lockId: readerId
            )
        } else {
            // Determine error message based on status
            let errorMessage = describeOpeningStatus(status)
            vingLog.warning("Unlock failed for lock \(readerId, privacy: .private): \(errorMessage)")

            return UnlockResult(
                success: false,
                lockId: readerId,
                error: .unlockFailed(reason: errorMessage)
            )
        }
    }

    /// Describe the opening status for error messages
    /// Uses raw values since SDK enum members may vary between versions
    nonisolated private func describeOpeningStatus(_ status: MobileKeysOpeningStatusType) -> String {
        // Check for success first
        if status == .success {
            return "Success"
        }

        // For other statuses, provide a generic message with the raw value
        // Common status codes: 0=success, 1=failed, 2=timeout, etc.
        let rawValue = status.rawValue
        switch rawValue {
        case 0:
            return "Success"
        case 1:
            return "Unlock failed"
        case 2:
            return "Connection timed out"
        case 3:
            return "Unlock was aborted"
        case 4:
            return "Bluetooth is disabled"
        case 5:
            return "No key available for this lock"
        case 6:
            return "Communication error with lock"
        default:
            return "Unlock failed (status code: \(rawValue))"
        }
    }

    /// Clean up state after unlock attempt
    private func cleanupUnlockState() {
        // Stop scanning
        mobileKeysManager?.stopReaderScan()

        // Clear delegate callbacks
        vingDelegate?.onReaderDiscovered = nil
        vingDelegate?.onShouldAttemptOpen = nil
        vingDelegate?.onUnlockResult = nil
        vingDelegate?.onConnectionFailed = nil

        // Clear unlock state
        unlockingConfirmationNumber = nil
        discoveredReaders.removeAll()

        // Reset state
        if case .unlocking = _currentState {
            _currentState = .idle
        }
    }

    // MARK: - Error Handling
    public func translateError(_ vendorError: Error) -> ErrorDetails {
        // Check if this is actually an NSError - Ving SDK sometimes returns non-error objects
        guard isActualError(vendorError) else {
            return ErrorDetails(
                vendorErrorCode: -1,
                vendorErrorDescription: "Unknown error type: \(type(of: vendorError))",
                suggestedUserMessage: "An unexpected error occurred.",
                canRetry: true
            )
        }

        let nsError = vendorError as NSError
        let code = nsError.code

        // Map Ving SDK error codes to user-friendly messages
        let (userMessage, canRetry) = translateVingErrorCode(code)

        return ErrorDetails(
            vendorErrorCode: code,
            vendorErrorDescription: nsError.localizedDescription,
            suggestedUserMessage: userMessage,
            canRetry: canRetry
        )
    }

    /// Check if the error is actually an NSError
    /// Ving SDK sometimes returns objects that aren't real errors
    /// Note: SDK returns an obfuscated class that doesn't respond to domain/code
    private func isActualError(_ possibleError: Any) -> Bool {
        guard let error = possibleError as? NSError else {
            return false
        }

        return error.responds(to: NSSelectorFromString("domain")) &&
               error.responds(to: NSSelectorFromString("code"))
    }

    /// Translate Ving error codes to user-friendly messages
    /// Based on MobileKeysErrorCode and DidNotUnlockReason enums
    /// Uses raw Int values to avoid SDK type exposure issues
    private func translateVingErrorCode(_ code: Int) -> (message: String, canRetry: Bool) {
        // MobileKeysErrorCode raw values from SDK
        // serverUnreachable = 100, invalidInvitationCode = 901, deviceSetupFailed = 703
        // deviceNotEligible = 700, endpointNotSetup = 701, bluetoothLENotAvailable = 600
        // sdkBusy = 400, sdkIncompatible = 401, openingTypeNotPermitted = 500
        // corruptedStorage = 702, internal = 0
        switch code {
        case 100: // serverUnreachable
            return ("Unable to reach the server. Please check your internet connection.", true)

        case 901: // invalidInvitationCode
            return ("The invitation code is invalid. Please request a new code.", false)

        case 703: // deviceSetupFailed
            return ("Device setup failed. Please try again.", true)

        case 700: // deviceNotEligible
            return ("This device is not eligible for mobile keys.", false)

        case 701: // endpointNotSetup
            return ("Device registration required. Please register your device first.", false)

        case 600: // bluetoothLENotAvailable
            return ("Bluetooth is not available. Please enable Bluetooth and try again.", false)

        case 400: // sdkBusy
            return ("The system is busy. Please wait a moment and try again.", true)

        case 401: // sdkIncompatible
            return ("This version of the app is not compatible with the mobile key system.", false)

        case 500: // openingTypeNotPermitted
            return ("This type of unlock is not permitted.", false)

        case 702: // corruptedStorage
            return ("Mobile key storage is corrupted. Please re-register your device.", false)

        case 0: // internal
            return ("An internal error occurred. Please try again.", true)

        default:
            // Check DidNotUnlockReason values
            return translateUnlockReasonCode(code)
        }
    }

    /// Translate DidNotUnlockReason codes
    /// Uses raw Int values to avoid SDK type exposure issues
    private func translateUnlockReasonCode(_ code: Int) -> (message: String, canRetry: Bool) {
        // DidNotUnlockReason raw values from SDK
        switch code {
        case 1: // keyHasExpired
            return ("Your key has expired.", false)

        case 2: // keyIsCancelled
            return ("Your key has been cancelled.", false)

        case 3: // keyIsOverridden
            return ("Your key has been overridden by a newer key.", false)

        case 4: // keyIsNotValidYet
            return ("Your key is not valid yet. Please check your check-in time.", false)

        case 5: // keyHasNoAccessToThisRoom
            return ("Your key does not have access to this room.", false)

        case 6: // keyHasNoAccessToThisFacility
            return ("Your key does not have access to this facility.", false)

        case 7: // keyNotValidAtThisTimeOfDay
            return ("Your key is not valid at this time of day.", false)

        case 8: // keyBlockedBecauseOfDeadbolt
            return ("The door is deadbolted from inside.", false)

        case 9: // keyBlockedBecauseOfRoomPrivacySetting
            return ("Room privacy mode is enabled.", false)

        case 10: // keyBlockedBecauseOfDoorBatteryLevel
            return ("The door lock battery is critically low. Please contact the front desk.", false)

        default:
            return ("An error occurred with the mobile key system.", true)
        }
    }

    // MARK: - Capabilities
    public func capabilities() -> PluginCapabilities {
        return PluginCapabilities(
            supportsProximityUnlock: true,
            supportsSeamlessUnlock: true,
            supportsBLEBeacons: false,
            requiresNetworkForUnlock: false
        )
    }

    // MARK: - Private Helpers

    /// Convert a Ving MobileKeysKey to our MobileKey model
    /// Ving key format:
    /// - cardNumber: "2024-12-15T10:30:00#..." (issued date as first component)
    /// - label: "MXYZ12345#..." (confirmation number as first component)
    /// - endDate: expiration Date
    private func convertVingKeyToMobileKey(_ apiKey: MobileKeysKey) -> MobileKey? {
        let separator = "#"

        // Extract confirmation number from label (first component before #)
        // Note: apiKey.label is implicitly unwrapped optional from ObjC
        guard let label = apiKey.label as String? else {
            vingLog.warning("Key label is nil - skipping")
            return nil
        }

        let labelComponents = label.components(separatedBy: separator)
        guard !labelComponents.isEmpty else {
            vingLog.warning("Key label is empty - skipping")
            return nil
        }
        let confirmationNumber = labelComponents[0]

        guard !confirmationNumber.isEmpty else {
            vingLog.warning("Key confirmation number is empty - skipping")
            return nil
        }

        // Extract issued date from cardNumber (first component before #)
        // Default to now if parsing fails
        var issueDate = Date()
        if let cardNumber = apiKey.cardNumber as String? {
            let numberComponents = cardNumber.components(separatedBy: separator)
            if !numberComponents.isEmpty {
                let dateString = numberComponents[0]
                if let parsed = parseVingDate(dateString) {
                    issueDate = parsed
                }
            }
        }

        // Get expiration date directly from the key
        // Default to 24 hours from issue if not available
        let expirationDate = apiKey.endDate ?? issueDate.addingTimeInterval(86400)

        // Generate a unique ID for this key
        let keyId = "\(vendorId)-\(confirmationNumber)-\(Int(issueDate.timeIntervalSince1970))"

        vingLog.debug("Parsed key: confirmation=\(confirmationNumber, privacy: .private), issued=\(issueDate), expires=\(expirationDate)")

        return MobileKey(
            id: keyId,
            confirmationNumber: confirmationNumber,
            vendorId: vendorId,
            issueDate: issueDate,
            expirationDate: expirationDate
        )
    }

    /// Parse a Ving date string in ISO 8601 format
    /// Format: "yyyy-MM-dd'T'HH:mm:ss"
    private func parseVingDate(_ dateString: String) -> Date? {
        let formatter = DateFormatter()
        formatter.dateFormat = VingConstants.keyIssuedDateFormat
        formatter.timeZone = TimeZone(identifier: "UTC")
        formatter.locale = Locale(identifier: "en_US_POSIX")
        return formatter.date(from: dateString)
    }

    /// Find the most recent key matching a confirmation number
    /// Per SDK pattern: confirmation numbers may be prefixes, select most recent by issue date
    private func findKey(for confirmationNumber: String) async -> MobileKey? {
        guard let keys = try? await getKeys() else { return nil }

        // Find keys matching confirmation number (exact or prefix match)
        let matchingKeys = keys.filter { key in
            key.confirmationNumber == confirmationNumber ||
            key.confirmationNumber.hasPrefix(confirmationNumber) ||
            confirmationNumber.hasPrefix(key.confirmationNumber)
        }

        // Return the most recent by issue date
        return matchingKeys.max { $0.issueDate < $1.issueDate }
    }
}

// MARK: - Delegate for Reader Callbacks
// Ving SDK 10.0 uses delegate pattern for BLE reader events
// Callbacks connect delegate to the actor's AsyncStream and unlock continuations
private class VingDelegate: NSObject, MobileKeysManagerDelegate {

    // MARK: - Callback Closures
    // These closures are set by the actor to receive delegate events

    /// Called when a new reader is discovered during scanning
    var onReaderDiscovered: ((MobileKeysReader) -> Void)?

    /// Called to determine if we should attempt to open a reader
    /// Return true to proceed with unlock, false to skip
    var onShouldAttemptOpen: ((MobileKeysReader) -> Bool)?

    /// Called when unlock succeeds or fails with the result
    var onUnlockResult: ((MobileKeysReader, MobileKeysOpeningResult) -> Void)?

    /// Called when connection to reader fails
    var onConnectionFailed: ((MobileKeysReader, MobileKeysOpeningStatusType) -> Void)?

    // MARK: - MobileKeysManagerDelegate

    func mobileKeysDidConnect(to reader: MobileKeysReader, openingType: MobileKeysOpeningType) {
        let readerName = reader.name ?? "Unknown"
        vingLog.info("Connected to reader: \(readerName, privacy: .private), openingType: \(openingType.rawValue)")
    }

    func mobileKeysDidFailToConnect(to reader: MobileKeysReader, openingType: MobileKeysOpeningType, openingStatus: MobileKeysOpeningStatusType) {
        let readerName = reader.name ?? "Unknown"
        vingLog.error("Failed to connect to reader: \(readerName, privacy: .private), status: \(openingStatus.rawValue)")
        onConnectionFailed?(reader, openingStatus)
    }

    func mobileKeysDidDisconnect(from reader: MobileKeysReader, openingType: MobileKeysOpeningType, openingResult: MobileKeysOpeningResult) {
        let readerName = reader.name ?? "Unknown"
        vingLog.info("Disconnected from reader: \(readerName, privacy: .private), result status: \(openingResult.status.rawValue)")
        onUnlockResult?(reader, openingResult)
    }

    func mobileKeysShouldAttempt(toOpen reader: MobileKeysReader, openingType: MobileKeysOpeningType) -> Bool {
        let readerName = reader.name ?? "Unknown"
        vingLog.debug("Should attempt to open reader: \(readerName, privacy: .private)")
        // Ask the actor if we should proceed with this reader
        return onShouldAttemptOpen?(reader) ?? false
    }

    /// Called by SDK when readers are scanned - this is our discovery callback
    func mobileKeysShouldInteract(withScannedReader reader: MobileKeysReader) -> Bool {
        let readerName = reader.name ?? "Unknown"
        let readerId = reader.uuid ?? "Unknown"
        vingLog.debug("Reader discovered: \(readerName, privacy: .private) (id: \(readerId, privacy: .private))")
        onReaderDiscovered?(reader)
        // Return true to allow SDK to track this reader for potential unlock
        return true
    }
}
