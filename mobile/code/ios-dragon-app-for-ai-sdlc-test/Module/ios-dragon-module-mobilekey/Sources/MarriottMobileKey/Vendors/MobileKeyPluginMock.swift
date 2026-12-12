//
//  MobileKeyPluginMock.swift
//  MarriottMobileKey
//
//  Created by Bain Kennedy on 12/3/25.
//

import Foundation
import OSLog

private let mockLog = Logger(subsystem: "com.marriott.mobilekey", category: "Mock")

/// Mock plugin for testing and development
/// Simulates vendor SDK behavior without real hardware
public actor MobileKeyPluginMock: MobileKeyPlugin {

    // MARK: - Identity
    public let vendorId: String
    public let deviceIdentifier: String?
    public let sdkVersion: String

    // MARK: - State
    private var _isInitialized: Bool = false
    private var _isRegistered: Bool = false
    private var _currentState: PluginState = .idle
    private var mockKeys: [MobileKey] = []
    private var scanContinuation: AsyncStream<LockInfo>.Continuation?

    // MARK: - State Management
    public func currentState() async -> PluginState {
        return _currentState
    }

    // MARK: - Initialization
    public init(
        vendorId: String = "Mock",
        deviceIdentifier: String? = "mock-device-123",
        sdkVersion: String = "1.0.0"
    ) {
        self.vendorId = vendorId
        self.deviceIdentifier = deviceIdentifier
        self.sdkVersion = sdkVersion
        // Plugin focuses on vendor SDK operations only
        // Backend communication is handled by MobileKeyEnvironment
    }

    // MARK: - Lifecycle
    public func initialize() async throws {
        guard !_isInitialized else { return }

        _currentState = .initializing

        // Simulate initialization delay
        try await Task.sleep(for: .milliseconds(500))
        _isInitialized = true
        _currentState = .idle
        mockLog.info("[\(self.vendorId)] Initialized")
    }

    public func isInitialized() async -> Bool {
        return _isInitialized
    }

    public func shutdown() async {
        _currentState = .idle
        _isInitialized = false
        _isRegistered = false
        scanContinuation?.finish()
        scanContinuation = nil
        mockLog.info("[\(self.vendorId)] Shutdown")
    }

    // MARK: - Device Registration
    public func registerDevice(token: String) async throws {
        guard _isInitialized else {
            throw MobileKeyError.initializationFailed(reason: "Plugin not initialized")
        }

        // Simulate registration delay
        try await Task.sleep(for: .milliseconds(800))
        _isRegistered = true
        mockLog.info("[\(self.vendorId)] Device registered with token: \(token, privacy: .private)")
    }

    public func isDeviceRegistered() async -> Bool {
        return _isRegistered
    }

    public func unregisterDevice() async throws {
        _isRegistered = false
        mockLog.info("[\(self.vendorId)] Device unregistered")
    }

    // MARK: - Key Management
    public func syncKeys() async throws {
        guard _isInitialized else {
            throw MobileKeyError.initializationFailed(reason: "Plugin not initialized")
        }

        guard _isRegistered else {
            throw MobileKeyError.registrationFailed(reason: "Device not registered")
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

        // Simulate network sync delay
        try await Task.sleep(for: .seconds(1))

        // Create some mock keys
        mockKeys = [
            MobileKey(
                id: "\(vendorId)-key-1",
                confirmationNumber: "12345678",
                vendorId: vendorId,
                issueDate: Date().addingTimeInterval(-86400),
                expirationDate: Date().addingTimeInterval(86400 * 2),
                roomNumber: "1234",
                propertyCode: "MOCK01"
            ),
            MobileKey(
                id: "\(vendorId)-key-2",
                confirmationNumber: "87654321",
                vendorId: vendorId,
                issueDate: Date().addingTimeInterval(-86400 * 2),
                expirationDate: Date().addingTimeInterval(86400),
                roomNumber: "5678",
                propertyCode: "MOCK02"
            )
        ]

        mockLog.info("[\(self.vendorId)] Synced \(self.mockKeys.count) keys")
    }

    public func getKeys() async throws -> [MobileKey] {
        return mockKeys
    }

    public func hasKey(for confirmationNumber: String) async -> Bool {
        return mockKeys.contains { $0.confirmationNumber == confirmationNumber }
    }

    // MARK: - Discovery & Unlock
    public func scanForLocks() async throws -> AsyncStream<LockInfo> {
        guard _isInitialized else {
            throw MobileKeyError.initializationFailed(reason: "Plugin not initialized")
        }

        guard _currentState == .idle else {
            throw MobileKeyError.scanningFailed(reason: "Another operation is in progress: \(_currentState.description)")
        }

        // Cancel any existing scan
        scanContinuation?.finish()

        _currentState = .scanning

        return AsyncStream { continuation in
            self.scanContinuation = continuation

            // Simulate discovering locks over time
            Task {
                await self.simulateLockDiscovery(continuation: continuation)
            }

            continuation.onTermination = { @Sendable [weak self] _ in
                Task { [weak self] in
                    await self?.resetStateIfScanning()
                    mockLog.debug("Scan terminated")
                }
            }
        }
    }

    private func resetStateIfScanning() {
        if _currentState == .scanning {
            _currentState = .idle
        }
    }

    private func simulateLockDiscovery(continuation: AsyncStream<LockInfo>.Continuation) async {
        // Simulate discovering 3 locks over 5 seconds
        let mockLocks = [
            LockInfo(id: "mock-lock-1", name: "Room 1234", rssi: -55, confirmationNumber: "12345678"),
            LockInfo(id: "mock-lock-2", name: "Room 1235", rssi: -72, confirmationNumber: "12345678"),
            LockInfo(id: "mock-lock-3", name: "Room 5678", rssi: -68, confirmationNumber: "87654321")
        ]

        for (index, lock) in mockLocks.enumerated() {
            do {
                try await Task.sleep(for: .seconds(Double(index) * 1.5))
                continuation.yield(lock)
                mockLog.debug("[\(self.vendorId)] Discovered lock: \(lock.name)")
            } catch {
                // Task was cancelled
                break
            }
        }

        continuation.finish()
    }

    public func unlock(confirmationNumber: String) async throws -> UnlockResult {
        guard _isInitialized else {
            throw MobileKeyError.initializationFailed(reason: "Plugin not initialized")
        }

        // Check if we have a key for this confirmation number
        guard await hasKey(for: confirmationNumber) else {
            throw MobileKeyError.noKeysAvailable
        }

        guard _currentState == .idle || _currentState == .scanning else {
            throw MobileKeyError.unlockFailed(reason: "Another operation is in progress: \(_currentState.description)")
        }

        // Stop any ongoing scan
        if _currentState == .scanning {
            scanContinuation?.finish()
            scanContinuation = nil
            mockLog.debug("[\(self.vendorId)] Stopping scan before unlock")
        }

        _currentState = .unlocking(confirmationNumber: confirmationNumber)
        defer {
            if case .unlocking = _currentState {
                _currentState = .idle
            }
        }

        // Simulate unlock attempt
        try await Task.sleep(for: .seconds(2))

        // 80% success rate for testing
        let success = Int.random(in: 0..<10) < 8

        let result = UnlockResult(
            success: success,
            lockId: "mock-lock-1",
            timestamp: Date(),
            error: success ? nil : .unlockFailed(reason: "Lock did not respond")
        )

        mockLog.info("[\(self.vendorId)] Unlock \(success ? "succeeded" : "failed") for confirmation: \(confirmationNumber, privacy: .private)")

        return result
    }

    // MARK: - Error Handling
    public func translateError(_ vendorError: Error) -> ErrorDetails {
        return ErrorDetails(
            vendorErrorCode: (vendorError as NSError).code,
            vendorErrorDescription: vendorError.localizedDescription,
            suggestedUserMessage: "A mock error occurred. This is for testing only.",
            canRetry: true
        )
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
}
