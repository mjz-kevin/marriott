//
//  MobileKeyPluginSaflok.swift
//  MarriottMobileKey
//
//  Created by Bain Kennedy on 2025-12-24.
//

import Foundation
@preconcurrency import LegicMobileSdk

// MARK: - Thread-safe Continuation Handler

/// A thread-safe wrapper for CheckedContinuation that ensures single resumption.
/// Used to bridge callback-based SDK APIs to async/await with timeout support.
private final class ContinuationHandler<T: Sendable>: @unchecked Sendable {
    private var continuation: CheckedContinuation<T, Never>?
    private let lock = NSLock()

    init(_ continuation: CheckedContinuation<T, Never>) {
        self.continuation = continuation
    }

    /// Resume with a value. Returns true if resumed, false if already resumed.
    @discardableResult
    func resume(returning value: T) -> Bool {
        lock.lock()
        defer { lock.unlock() }
        guard let cont = continuation else { return false }
        continuation = nil
        cont.resume(returning: value)
        return true
    }
}

// MARK: - MobileKeyPluginSaflok

public actor MobileKeyPluginSaflok: MobileKeyPlugin {

    // MARK: - Configuration

    private let configuration: SaflokConfiguration

    // MARK: - Identity

    public let vendorId: String = "Saflok"

    public var sdkVersion: String {
        sdkManager?.getVersion() ?? "Unknown"
    }

    public var deviceIdentifier: String? {
        return _deviceUUID
    }

    // MARK: - SDK Manager

    /// SDK manager - not Sendable, use nonisolated(unsafe)
    nonisolated(unsafe) private var sdkManager: LegicMobileSdkManager?

    // MARK: - Long-lived Delegates

    /// SDK delegate is kept alive for error monitoring
    nonisolated(unsafe) private var sdkDelegate: SaflokSdkDelegate?

    // MARK: - State

    private var _currentState: PluginState = .idle
    private var _isInitialized: Bool = false
    private var _isRegistered: Bool = false
    private var _deviceUUID: String?

    // MARK: - Active Operations

    nonisolated(unsafe) private var scanContinuation: AsyncStream<LockInfo>.Continuation?
    nonisolated(unsafe) private var activeNeonFile: NeonFile?

    /// Currently active reader delegate (used during scan/unlock)
    nonisolated(unsafe) private var activeReaderDelegate: SaflokReaderDelegate?

    /// Active NeonFile delegate for unlock operations
    nonisolated(unsafe) private var activeNeonFileDelegate: SaflokNeonFileDelegate?

    /// Active LC message delegate for unlock operations
    nonisolated(unsafe) private var activeLcMessageDelegate: SaflokLcMessageDelegate?

    /// Track if we're connected to a reader during unlock
    private var isReaderConnected: Bool = false

    /// RSSI threshold for current unlock operation - uses configuration value
    private var minOpeningRssi: Int {
        configuration.minPhoneRSSI
    }

    // MARK: - Initialization

    /// Initialize with configuration
    /// - Parameters:
    ///   - configuration: Saflok-specific configuration (requires techPassword and backendUrl)
    ///   - deviceUUID: Optional device UUID for registration
    public init(configuration: SaflokConfiguration, deviceUUID: String? = nil) {
        self.configuration = configuration
        self._deviceUUID = deviceUUID
    }

    /// Convenience initializer for cases where configuration will be provided later
    /// Note: initialize() will fail if techPassword or backendUrl are empty
    public init() {
        // Create empty configuration - will need to be replaced before use
        self.configuration = SaflokConfiguration.Builder().build()
    }

    // MARK: - State Management

    public func currentState() async -> PluginState {
        return _currentState
    }

    // MARK: - Lifecycle

    public func initialize() async throws {
        guard sdkManager == nil else {
            _isInitialized = true
            return
        }

        _currentState = .initializing

        // Step 1: Get SDK instance
        let manager: LegicMobileSdkManager
        do {
            manager = try LegicMobileSdkManagerFactory.getInstance()
        } catch {
            _currentState = .idle
            saflokLog.error("Failed to get SDK instance: \(error.localizedDescription)")
            throw MobileKeyError.initializationFailed(reason: "Failed to get SDK instance: \(error.localizedDescription)")
        }

        // Step 2: Start SDK if not already started
        do {
            let isStarted = try manager.isStarted()
            if !isStarted {
                saflokLog.info("Starting SDK...")
                try manager.start(
                    lcMobileAppId: configuration.appId,
                    lcTechUsername: configuration.techUser,
                    lcTechPassword: configuration.techPassword,
                    lcUrl: configuration.backendUrl
                )
                saflokLog.info("SDK started successfully")
            }
        } catch {
            _currentState = .idle
            saflokLog.error("SDK start failed: \(error.localizedDescription)")
            throw MobileKeyError.initializationFailed(reason: "SDK start failed: \(error.localizedDescription)")
        }

        // Step 3: Enable LC Project addressing mode
        do {
            let isActive = try manager.isLcProjectAddressingModeActive()
            if !isActive {
                try manager.setLcProjectAddressingModeActive(active: true)
                saflokLog.info("LC Project addressing mode enabled")
            }
        } catch {
            _currentState = .idle
            saflokLog.error("LC Project addressing mode failed: \(error.localizedDescription)")
            throw MobileKeyError.initializationFailed(reason: "LC Project addressing mode failed: \(error.localizedDescription)")
        }

        // Step 4: Register SDK delegate for error monitoring (kept alive)
        let sdkDelegate = SaflokSdkDelegate()
        do {
            try manager.registerForSdkEvents(delegate: sdkDelegate)
            saflokLog.debug("SDK delegate registered")
        } catch {
            _currentState = .idle
            saflokLog.error("SDK delegate registration failed: \(error.localizedDescription)")
            throw MobileKeyError.initializationFailed(reason: "Delegate registration failed: \(error.localizedDescription)")
        }

        // Step 5: Check registration status
        let isRegistered: Bool
        do {
            isRegistered = try manager.isRegisteredToBackend()
        } catch {
            isRegistered = false
            saflokLog.warning("Registration check failed: \(error.localizedDescription)")
        }

        // Step 6: Activate BLE if registered
        if isRegistered {
            do {
                try manager.setRfInterfaceActive(rfInterface: .BLE_CENTRAL, active: true)
                saflokLog.info("BLE interface activated")
            } catch {
                saflokLog.warning("BLE activation failed: \(error.localizedDescription)")
            }
        }

        self.sdkManager = manager
        self.sdkDelegate = sdkDelegate
        _isInitialized = true
        _isRegistered = isRegistered
        _currentState = .idle

        saflokLog.info("Plugin initialized - registered: \(isRegistered)")
    }

    public func isInitialized() async -> Bool {
        return _isInitialized
    }

    public func shutdown() async {
        // Cleanup active operations
        cleanupScanOperation()
        cleanupUnlockOperation()

        // Invalidate SDK delegate
        sdkDelegate?.invalidate()

        if let manager = sdkManager {
            manager.unregisterAnyEvents(delegate: sdkDelegate as Any)

            do {
                try manager.setRfInterfaceActive(rfInterface: .BLE_CENTRAL, active: false)
            } catch {
                saflokLog.warning("BLE deactivation failed: \(error.localizedDescription)")
            }
        }

        sdkManager = nil
        sdkDelegate = nil
        activeNeonFile = nil
        activeReaderDelegate = nil
        activeNeonFileDelegate = nil
        activeLcMessageDelegate = nil

        _currentState = .idle
        _isInitialized = false
        _isRegistered = false
        isReaderConnected = false

        saflokLog.info("Shutdown complete")
    }

    // MARK: - Device Registration

    public func registerDevice(token: String) async throws {
        guard _isInitialized, let manager = sdkManager else {
            throw MobileKeyError.initializationFailed(reason: "Plugin not initialized")
        }

        guard let deviceId = _deviceUUID else {
            throw MobileKeyError.registrationFailed(reason: "Device identifier not available")
        }

        saflokLog.info("Starting two-phase registration...")

        // Create backend delegate for this operation
        let backendDelegate = SaflokBackendDelegate()
        defer { backendDelegate.invalidate() }

        do {
            try manager.registerForBackendEvents(delegate: backendDelegate)
        } catch {
            throw MobileKeyError.registrationFailed(reason: "Failed to register backend delegate: \(error.localizedDescription)")
        }

        // Phase 1: Initiate registration
        let phase1Status = try await withCheckedThrowingContinuation { (continuation: CheckedContinuation<SdkStatus, Error>) in
            backendDelegate.onRegistrationInitialized = { status in
                continuation.resume(returning: status)
            }

            let publicRegId = "\(configuration.appIdString)-\(deviceId)"
            saflokLog.info("Phase 1: Initiating registration with ID: \(publicRegId, privacy: .private)")
            manager.initiateRegistrationWithBackend(publicRegistrationId: publicRegId, method: .NONE)
        }

        guard phase1Status.isSuccess() else {
            let errorDetails = translateSdkStatus(phase1Status)
            saflokLog.error("Phase 1 failed: \(errorDetails.suggestedUserMessage)")
            throw MobileKeyError.registrationFailed(reason: errorDetails.suggestedUserMessage)
        }

        saflokLog.info("Phase 1 complete, starting phase 2...")

        // Phase 2: Complete registration with token
        let phase2Status = try await withCheckedThrowingContinuation { (continuation: CheckedContinuation<SdkStatus, Error>) in
            backendDelegate.onRegistrationFinished = { status in
                continuation.resume(returning: status)
            }

            manager.registerWithBackendRegistrationCode(registrationCode: token)
        }

        // Unregister backend delegate
        manager.unregisterAnyEvents(delegate: backendDelegate)

        guard phase2Status.isSuccess() else {
            let errorDetails = translateSdkStatus(phase2Status)
            saflokLog.error("Phase 2 failed: \(errorDetails.suggestedUserMessage)")
            throw MobileKeyError.registrationFailed(reason: errorDetails.suggestedUserMessage)
        }

        // Activate BLE interface after registration
        do {
            try manager.setRfInterfaceActive(rfInterface: .BLE_CENTRAL, active: true)
        } catch {
            saflokLog.warning("BLE activation after registration failed: \(error.localizedDescription)")
        }

        _isRegistered = true
        saflokLog.info("Device registered successfully")
    }

    public func isDeviceRegistered() async -> Bool {
        guard let manager = sdkManager else { return false }

        do {
            return try manager.isRegisteredToBackend()
        } catch {
            saflokLog.warning("Registration check failed: \(error.localizedDescription)")
            return false
        }
    }

    public func unregisterDevice() async throws {
        _isRegistered = false
        saflokLog.info("Device unregistration - local state cleared")
    }

    // MARK: - Key Management

    public func syncKeys() async throws {
        guard _isInitialized, let manager = sdkManager else {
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

        saflokLog.info("Syncing keys from backend...")

        // Create backend delegate for this operation
        let backendDelegate = SaflokBackendDelegate()
        defer {
            backendDelegate.invalidate()
            manager.unregisterAnyEvents(delegate: backendDelegate)
        }

        do {
            try manager.registerForBackendEvents(delegate: backendDelegate)
        } catch {
            throw MobileKeyError.keysSyncFailed(reason: "Failed to register backend delegate: \(error.localizedDescription)")
        }

        let syncStatus = try await withCheckedThrowingContinuation { (continuation: CheckedContinuation<SdkStatus, Error>) in
            backendDelegate.onSyncComplete = { status in
                continuation.resume(returning: status)
            }

            manager.synchronizeWithBackend()
        }

        if syncStatus.isSuccess() {
            saflokLog.info("Key sync completed successfully")
        } else {
            let errorDetails = translateSdkStatus(syncStatus)
            saflokLog.error("Key sync failed: \(errorDetails.suggestedUserMessage)")

            let reasonCode = syncStatus.getReason().getErrorCode()
            if reasonCode == SaflokLockErrorCode.registrationOutOfSync.rawValue {
                _isRegistered = false
                throw MobileKeyError.keysSyncFailed(reason: "Device registration is out of sync. Re-registration required.")
            }

            throw MobileKeyError.keysSyncFailed(reason: errorDetails.suggestedUserMessage)
        }
    }

    public func getKeys() async throws -> [MobileKey] {
        guard _isInitialized, let manager = sdkManager else {
            throw MobileKeyError.initializationFailed(reason: "Plugin not initialized")
        }

        let deployedFiles: [NeonFile]
        do {
            deployedFiles = try manager.getAllNeonFilesWithState(fileState: .DEPLOYED)
        } catch {
            saflokLog.error("Failed to get deployed files: \(error.localizedDescription)")
            throw MobileKeyError.keysSyncFailed(reason: "Failed to retrieve keys: \(error.localizedDescription)")
        }

        saflokLog.info("Found \(deployedFiles.count) deployed keys")

        return deployedFiles.compactMap { file in
            convertNeonFileToMobileKey(file)
        }
    }

    public func hasKey(for confirmationNumber: String) async -> Bool {
        guard let keys = try? await getKeys() else { return false }
        return keys.contains {
            $0.confirmationNumber.hasPrefix(confirmationNumber) ||
            confirmationNumber.hasPrefix($0.confirmationNumber)
        }
    }

    // MARK: - Discovery & Unlock

    public func scanForLocks() async throws -> AsyncStream<LockInfo> {
        guard _isInitialized, let manager = sdkManager else {
            throw MobileKeyError.initializationFailed(reason: "Plugin not initialized")
        }

        guard _currentState == .idle else {
            throw MobileKeyError.unlockFailed(reason: "Another operation is in progress: \(_currentState.description)")
        }

        saflokLog.info("Starting lock scan...")

        // Ensure BLE interface is active
        do {
            let isActive = try manager.isRfInterfaceActive(rfInterface: .BLE_CENTRAL)
            if !isActive {
                try manager.setRfInterfaceActive(rfInterface: .BLE_CENTRAL, active: true)
                saflokLog.info("BLE interface activated for scanning")
            }
        } catch {
            throw MobileKeyError.scanningFailed(reason: "Failed to activate BLE: \(error.localizedDescription)")
        }

        _currentState = .scanning

        // Create reader delegate for this scan operation
        let readerDelegate = SaflokReaderDelegate()
        activeReaderDelegate = readerDelegate

        do {
            try manager.registerForReaderEvents(delegate: readerDelegate)
        } catch {
            cleanupScanOperation()
            throw MobileKeyError.unlockFailed(reason: "Failed to register reader delegate: \(error.localizedDescription)")
        }

        return AsyncStream { continuation in
            self.scanContinuation = continuation

            // Set up reader found callback
            readerDelegate.onReaderFound = { report in
                let rssi = report.getRssi()
                guard let uuid = report.getReaderUuid() else { return }
                let designatorData = report.getReaderDesignator()
                let designatorName = designatorData.flatMap { String(data: $0, encoding: .utf8) } ?? "Saflok Lock"

                let lockInfo = LockInfo(
                    id: uuid.uuidString,
                    name: designatorName,
                    rssi: rssi,
                    confirmationNumber: nil  // Saflok doesn't expose confirmation during scan
                )

                saflokLog.debug("Yielding lock: \(designatorName), RSSI: \(rssi)")
                continuation.yield(lockInfo)
            }

            // Handle stream termination
            continuation.onTermination = { @Sendable _ in
                Task {
                    await self.stopScanning()
                }
            }
        }
    }

    private func cleanupScanOperation() {
        // Cleanup reader delegate
        if let readerDelegate = activeReaderDelegate {
            readerDelegate.invalidate()
            sdkManager?.unregisterAnyEvents(delegate: readerDelegate)
            activeReaderDelegate = nil
        }

        // Finish the stream
        scanContinuation?.finish()
        scanContinuation = nil

        if _currentState == .scanning {
            _currentState = .idle
        }
    }

    public func stopScanning() async {
        cleanupScanOperation()
        saflokLog.info("Scan stopped")
    }

    public func unlock(confirmationNumber: String) async throws -> UnlockResult {
        guard _isInitialized, let manager = sdkManager else {
            throw MobileKeyError.initializationFailed(reason: "Plugin not initialized")
        }

        guard _currentState == .idle else {
            throw MobileKeyError.unlockFailed(reason: "Another operation is in progress: \(_currentState.description)")
        }

        saflokLog.info("Starting unlock for confirmation: \(confirmationNumber, privacy: .private)")

        // Step 1: Find matching NeonFile
        guard let neonFile = try await findNeonFile(for: confirmationNumber) else {
            throw MobileKeyError.noKeysAvailable
        }

        activeNeonFile = neonFile
        _currentState = .unlocking(confirmationNumber: confirmationNumber)
        isReaderConnected = false

        let unlockTimestamp = Date()
        var lockId = "unknown"

        // Cleanup on scope exit
        defer {
            cleanupUnlockOperation()
        }

        // Step 2: Ensure BLE interface is active
        do {
            let isActive = try manager.isRfInterfaceActive(rfInterface: .BLE_CENTRAL)
            if !isActive {
                try manager.setRfInterfaceActive(rfInterface: .BLE_CENTRAL, active: true)
                saflokLog.info("BLE interface activated for unlock")
            }
        } catch {
            return UnlockResult(
                success: false,
                lockId: lockId,
                timestamp: unlockTimestamp,
                error: MobileKeyError.bluetoothUnavailable
            )
        }

        // Step 3: Set NeonFile as LC Project Default and activate
        do {
            try manager.setNeonFileDefaultActive(file: neonFile, mode: .LC_PROJECT_DEFAULT, active: true)
            try manager.setNeonFileActive(file: neonFile, active: true)
            saflokLog.info("NeonFile activated for unlock")
        } catch {
            return UnlockResult(
                success: false,
                lockId: lockId,
                timestamp: unlockTimestamp,
                error: MobileKeyError.unlockFailed(reason: "Failed to activate key: \(error.localizedDescription)")
            )
        }

        // Step 4: Create and register delegates for unlock operation
        let readerDelegate = SaflokReaderDelegate()
        let neonFileDelegate = SaflokNeonFileDelegate()
        let lcMessageDelegate = SaflokLcMessageDelegate()

        activeReaderDelegate = readerDelegate
        activeNeonFileDelegate = neonFileDelegate
        activeLcMessageDelegate = lcMessageDelegate

        do {
            try manager.registerForReaderEvents(delegate: readerDelegate)
            try manager.registerForNeonFileEvents(delegate: neonFileDelegate)
            try manager.registerForLcMessageEvents(delegate: lcMessageDelegate)
        } catch {
            return UnlockResult(
                success: false,
                lockId: lockId,
                timestamp: unlockTimestamp,
                error: MobileKeyError.unlockFailed(reason: "Failed to register delegates: \(error.localizedDescription)")
            )
        }

        // Step 5: Wait for reader discovery with timeout
        saflokLog.info("Waiting for reader discovery...")

        // Capture RSSI threshold before entering non-isolated closure
        let rssiThreshold = minOpeningRssi

        let readerResult: Result<ReaderFoundReport, MobileKeyError> = await withCheckedContinuation { continuation in
            let handler = ContinuationHandler(continuation)

            readerDelegate.onReaderFound = { report in
                let rssi = report.getRssi()
                // Only connect if RSSI is above threshold
                if rssi >= rssiThreshold {
                    handler.resume(returning: .success(report))
                }
            }

            // Timeout after configured seconds
            Task.detached { @Sendable in
                try? await Task.sleep(for: .seconds(SaflokConstants.unlockTimeoutSeconds))
                handler.resume(returning: .failure(MobileKeyError.unlockFailed(reason: "No reader found within range")))
            }
        }

        let readerReport: ReaderFoundReport
        switch readerResult {
        case .success(let report):
            readerReport = report
            lockId = report.getReaderUuid().uuidString
            saflokLog.info("Reader found, connecting...")
        case .failure(let error):
            return UnlockResult(
                success: false,
                lockId: lockId,
                timestamp: unlockTimestamp,
                error: error
            )
        }

        // Step 6: Connect to reader
        manager.connectToReader(readerFoundReport: readerReport, timeout: UInt(SaflokConstants.readerConnectTimeoutMs))

        // Step 7: Wait for connection confirmation
        let connectResult: Result<RfInterface, MobileKeyError> = await withCheckedContinuation { continuation in
            let handler = ContinuationHandler(continuation)

            readerDelegate.onReaderConnected = { _, rfInterface in
                saflokLog.info("Connected to reader")
                handler.resume(returning: .success(rfInterface))
            }

            readerDelegate.onReaderConnectFailed = { status, _, _ in
                saflokLog.error("Connection failed with status: \(status)")
                handler.resume(returning: .failure(MobileKeyError.unlockFailed(reason: "Connection failed")))
            }

            // Connection timeout
            Task.detached { @Sendable in
                try? await Task.sleep(for: .seconds(15))
                handler.resume(returning: .failure(MobileKeyError.unlockFailed(reason: "Connection timeout")))
            }
        }

        // Update state after continuation resumes
        if case .success = connectResult {
            isReaderConnected = true
        }

        guard case .success = connectResult else {
            if case .failure(let error) = connectResult {
                return UnlockResult(
                    success: false,
                    lockId: lockId,
                    timestamp: unlockTimestamp,
                    error: error
                )
            }
            return UnlockResult(
                success: false,
                lockId: lockId,
                timestamp: unlockTimestamp,
                error: MobileKeyError.unlockFailed(reason: "Connection failed")
            )
        }

        // Step 8: Wait for NeonFile read event (lock reads our key)
        saflokLog.info("Waiting for lock to read key...")

        let fileReadResult: Result<RfInterface, MobileKeyError> = await withCheckedContinuation { continuation in
            let handler = ContinuationHandler(continuation)

            neonFileDelegate.onNeonFileRead = { _, rfInterface in
                saflokLog.info("Lock read key file")
                handler.resume(returning: .success(rfInterface))
            }

            readerDelegate.onReaderDisconnected = { _, _ in
                handler.resume(returning: .failure(MobileKeyError.unlockFailed(reason: "Reader disconnected")))
            }

            // Timeout
            Task.detached { @Sendable in
                try? await Task.sleep(for: .seconds(15))
                handler.resume(returning: .failure(MobileKeyError.unlockFailed(reason: "Key read timeout")))
            }
        }

        let rfInterface: RfInterface
        switch fileReadResult {
        case .success(let interface):
            rfInterface = interface
        case .failure(let error):
            isReaderConnected = false
            return UnlockResult(
                success: false,
                lockId: lockId,
                timestamp: unlockTimestamp,
                error: error
            )
        }

        // Step 9: Send unlock command (TLV: 0x00, 0x01, 0x01)
        saflokLog.info("Sending unlock command...")
        let unlockMessage = Data([0x00, 0x01, 0x01])

        do {
            try manager.sendLcMessageToReader(message: unlockMessage, mode: .ENCRYPTED_MACED_FILE_KEYS, rfInterface: rfInterface)
        } catch {
            return UnlockResult(
                success: false,
                lockId: lockId,
                timestamp: unlockTimestamp,
                error: MobileKeyError.unlockFailed(reason: "Failed to send unlock command: \(error.localizedDescription)")
            )
        }

        // Step 10: Wait for response
        let responseResult: Result<Data, MobileKeyError> = await withCheckedContinuation { continuation in
            let handler = ContinuationHandler(continuation)

            lcMessageDelegate.onLcMessageReceived = { data, _, _ in
                saflokLog.info("Received lock response: \(data.count) bytes")
                handler.resume(returning: .success(data))
            }

            readerDelegate.onReaderDisconnected = { _, _ in
                handler.resume(returning: .failure(MobileKeyError.unlockFailed(reason: "Reader disconnected")))
            }

            // Timeout
            Task.detached { @Sendable in
                try? await Task.sleep(for: .seconds(10))
                handler.resume(returning: .failure(MobileKeyError.unlockFailed(reason: "Response timeout")))
            }
        }

        let responseData: Data
        switch responseResult {
        case .success(let data):
            responseData = data
        case .failure(let error):
            isReaderConnected = false
            return UnlockResult(
                success: false,
                lockId: lockId,
                timestamp: unlockTimestamp,
                error: error
            )
        }

        // Step 11: Parse response with BleDataHandler
        guard let handler = BleDataHandler(message: responseData) else {
            return UnlockResult(
                success: false,
                lockId: lockId,
                timestamp: unlockTimestamp,
                error: MobileKeyError.unlockFailed(reason: "Failed to parse lock response")
            )
        }

        if handler.isAccessGranted() {
            saflokLog.info("Unlock successful!")
            return UnlockResult(
                success: true,
                lockId: lockId,
                timestamp: unlockTimestamp,
                error: nil
            )
        } else {
            let accessError = handler.getAccessError()
            let errorMessage = errorMessageFromAccessError(accessError)
            saflokLog.error("Access denied: \(errorMessage)")
            return UnlockResult(
                success: false,
                lockId: lockId,
                timestamp: unlockTimestamp,
                error: MobileKeyError.unlockFailed(reason: errorMessage)
            )
        }
    }

    private func cleanupUnlockOperation() {
        // Cleanup delegates
        if let readerDelegate = activeReaderDelegate {
            readerDelegate.invalidate()
            sdkManager?.unregisterAnyEvents(delegate: readerDelegate)
            activeReaderDelegate = nil
        }

        if let neonFileDelegate = activeNeonFileDelegate {
            neonFileDelegate.invalidate()
            sdkManager?.unregisterAnyEvents(delegate: neonFileDelegate)
            activeNeonFileDelegate = nil
        }

        if let lcMessageDelegate = activeLcMessageDelegate {
            lcMessageDelegate.invalidate()
            sdkManager?.unregisterAnyEvents(delegate: lcMessageDelegate)
            activeLcMessageDelegate = nil
        }

        // Deactivate NeonFile
        if let neonFile = activeNeonFile {
            do {
                try sdkManager?.setNeonFileActive(file: neonFile, active: false)
            } catch {
                saflokLog.warning("Failed to deactivate NeonFile: \(error.localizedDescription)")
            }
            activeNeonFile = nil
        }

        isReaderConnected = false

        if case .unlocking = _currentState {
            _currentState = .idle
        }

        saflokLog.info("Unlock operation cleanup complete")
    }

    // MARK: - Error Handling

    public func translateError(_ vendorError: Error) -> ErrorDetails {
        let nsError = vendorError as NSError

        if let sdkError = vendorError as? LegicMobileSdk.SdkError {
            return translateSdkStatus(sdkError.getStatus())
        }

        if let saflokCode = SaflokLockErrorCode(rawValue: nsError.code) {
            return ErrorDetails(
                vendorErrorCode: nsError.code,
                vendorErrorDescription: nsError.localizedDescription,
                suggestedUserMessage: saflokCode.userMessage,
                canRetry: saflokCode.canRetry
            )
        }

        return ErrorDetails(
            vendorErrorCode: nsError.code,
            vendorErrorDescription: nsError.localizedDescription,
            suggestedUserMessage: "An error occurred with the Saflok mobile key system.",
            canRetry: true
        )
    }

    // MARK: - Capabilities

    public func capabilities() -> PluginCapabilities {
        return PluginCapabilities(
            supportsProximityUnlock: true,
            supportsSeamlessUnlock: false,
            supportsBLEBeacons: false,
            requiresNetworkForUnlock: false
        )
    }

    // MARK: - Private Helpers

    private func convertNeonFileToMobileKey(_ file: NeonFile) -> MobileKey? {
        let metadata = file.getMetaData()
        guard let reservationMeta = metadata[SaflokConstants.metaDataKeyReservationNumber],
              let confirmationNumber = reservationMeta.getStringValue() else {
            saflokLog.warning("NeonFile missing reservation number metadata")
            return nil
        }

        let issueDate = parseTimestamp(from: metadata, key: SaflokConstants.metaDataKeyTimestamp)
        let expirationDate = parseTimestamp(from: metadata, key: SaflokConstants.metaDataKeyCheckoutDate)

        
        
        return MobileKey(
            id: file.getFileId().base64EncodedString(),
            confirmationNumber: confirmationNumber,
            vendorId: vendorId,
            issueDate: issueDate ?? Date(),
            expirationDate: expirationDate ?? Date(),
            roomNumber: nil,
            propertyCode: nil
        )
    }

    private func parseTimestamp(from metadata: [String: NeonFileMetaValue], key: String) -> Date? {
        guard let metaValue = metadata[key],
              let timestampString = metaValue.getStringValue() else {
            return nil
        }

        let formatter = DateFormatter()
        formatter.dateFormat = "yyyy-MM-dd HH:mm:ss"
        formatter.timeZone = TimeZone(abbreviation: "UTC")
        return formatter.date(from: timestampString)
    }

    private func findNeonFile(for confirmationNumber: String) async throws -> NeonFile? {
        guard let manager = sdkManager else { return nil }

        let deployedFiles: [NeonFile]
        do {
            deployedFiles = try manager.getAllNeonFilesWithState(fileState: .DEPLOYED)
        } catch {
            return nil
        }

        let matchingFiles = deployedFiles.filter { file in
            let metadata = file.getMetaData()
            guard let reservationMeta = metadata[SaflokConstants.metaDataKeyReservationNumber],
                  let fileConfirmation = reservationMeta.getStringValue() else {
                return false
            }
            return fileConfirmation.hasPrefix(confirmationNumber) || confirmationNumber.hasPrefix(fileConfirmation)
        }

        guard !matchingFiles.isEmpty else { return nil }

        if matchingFiles.count == 1 {
            return matchingFiles.first
        }

        return matchingFiles.max { file1, file2 in
            let date1 = parseTimestamp(from: file1.getMetaData(), key: SaflokConstants.metaDataKeyTimestamp) ?? .distantPast
            let date2 = parseTimestamp(from: file2.getMetaData(), key: SaflokConstants.metaDataKeyTimestamp) ?? .distantPast
            return date1 < date2
        }
    }

    nonisolated private func translateSdkStatus(_ status: SdkStatus) -> ErrorDetails {
        let reason = status.getReason()
        let errorCode = reason.getErrorCode()
        let errorDescription = reason.getErrorDescription()

        var userMessage = "An error occurred with the mobile key system."

        switch reason.getReasonType() {
        case .SDK_ERROR:
            userMessage = "A system error occurred. Please try again."
        case .BACKEND_ERROR:
            userMessage = "Server error. Please check your connection and try again."
        case .HTTP_ERROR:
            userMessage = "Network error. Please check your connection and try again."
        default:
            break
        }

        if let saflokCode = SaflokLockErrorCode(rawValue: errorCode) {
            userMessage = saflokCode.userMessage
        }

        return ErrorDetails(
            vendorErrorCode: errorCode,
            vendorErrorDescription: errorDescription,
            suggestedUserMessage: userMessage,
            canRetry: true
        )
    }

    nonisolated private func errorMessageFromAccessError(_ errorCode: Int32) -> String {
        guard let saflokCode = SaflokLockErrorCode(rawValue: Int(errorCode)) else {
            return "Access denied (error code: \(errorCode))"
        }
        return saflokCode.userMessage
    }
}
