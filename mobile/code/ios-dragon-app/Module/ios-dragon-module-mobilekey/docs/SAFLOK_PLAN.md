# SAFLOK_PLAN.md
# Implementation Plan: MobileKeyPluginSaflok

**Created by Bain Kennedy on 2025-12-24**

This document outlines the plan for implementing `MobileKeyPluginSaflok` using Swift 6 concurrency, following the established patterns from `MobileKeyPluginOnity` and `MobileKeyPluginVing`.

---

## Table of Contents

1. [Overview](#overview)
2. [Architecture Decision](#architecture-decision)
3. [Implementation Phases](#implementation-phases)
4. [Phase 1: Core Structure & Initialization](#phase-1-core-structure--initialization)
5. [Phase 2: Device Registration](#phase-2-device-registration)
6. [Phase 3: Key Management](#phase-3-key-management)
7. [Phase 4: Lock Discovery & Unlock](#phase-4-lock-discovery--unlock)
8. [Phase 5: Error Translation](#phase-5-error-translation)
9. [Phase 6: Testing & Integration](#phase-6-testing--integration)
10. [File Structure](#file-structure)
11. [Key Technical Challenges](#key-technical-challenges)
12. [Success Criteria](#success-criteria)

---

## Overview

### Goal
Create `MobileKeyPluginSaflok.swift` that:
- Conforms to the `MobileKeyPlugin` actor protocol
- Wraps the `LegicMobileSdk` framework with Swift 6 async/await patterns
- Handles the five delegate protocols via a bridging delegate class
- Manages NeonFile lifecycle for digital keys
- Implements BLE lock discovery and LC message-based unlock

### Reference Materials
- **SAFLOK_DOCS.md** - Comprehensive SDK documentation
- **MMKVendorLockManagerSaflok.swift** - Reference implementation (to be deprecated)
- **MobileKeyPluginOnity.swift** - Pattern reference for actor structure
- **MobileKeyPluginVing.swift** - Pattern reference for delegate bridging

### Key Differences from Reference Implementation
| Aspect | Old (MMKVendorLockManagerSaflok) | New (MobileKeyPluginSaflok) |
|--------|-----------------------------------|------------------------------|
| Pattern | Class inheritance from Base | Actor conforming to Protocol |
| Concurrency | Callbacks & delegates | async/await with continuations |
| State | Enum via delegate callbacks | PluginState enum |
| Error Handling | NSError wrapping | MobileKeyError + ErrorDetails |
| Key Storage | UserDefaults + NSKeyedArchiver | SDK-managed (NeonFiles) |

---

## Architecture Decision

### Actor-Based Design

```swift
public actor MobileKeyPluginSaflok: MobileKeyPlugin {
    // SDK manager - not Sendable, use nonisolated(unsafe)
    nonisolated(unsafe) private var sdkManager: LegicMobileSdkManager?

    // Delegate bridge - retained for lifetime of plugin
    nonisolated(unsafe) private var delegate: SaflokDelegate?

    // State management
    private var _currentState: PluginState = .idle
    private var _isInitialized: Bool = false
    private var _isRegistered: Bool = false

    // Active operations
    nonisolated(unsafe) private var scanContinuation: AsyncStream<LockInfo>.Continuation?
    nonisolated(unsafe) private var activeNeonFile: NeonFile?
}
```

### Delegate Bridge Pattern

Create a separate `SaflokDelegate` class that:
1. Conforms to all five Legic delegate protocols
2. Exposes closure properties for event forwarding
3. Uses `CheckedContinuation` for one-shot async operations
4. Uses `AsyncStream.Continuation` for streaming events

```swift
private class SaflokDelegate: NSObject,
    LegicMobileSdk.BackendEventDelegate,
    LegicMobileSdk.LcMessageEventDelegate,
    LegicMobileSdk.NeonFileEventDelegate,
    LegicMobileSdk.ReaderEventDelegate,
    LegicMobileSdk.SdkEventDelegate
{
    // Registration continuations
    var onRegistrationInitialized: ((SdkStatus) -> Void)?
    var onRegistrationFinished: ((SdkStatus) -> Void)?

    // Sync continuation
    var onSyncComplete: ((SdkStatus) -> Void)?

    // Reader discovery
    var onReaderFound: ((ReaderFoundReport) -> Void)?
    var onReaderConnected: ((UUID, RfInterface) -> Void)?
    var onReaderDisconnected: ((UUID, RfInterface) -> Void)?

    // Unlock flow
    var onNeonFileRead: ((NeonFile, RfInterface) -> Void)?
    var onLcMessageReceived: ((Data, LcMessageMode, RfInterface) -> Void)?
}
```

---

## Implementation Phases

### Phase 1: Core Structure & Initialization

**Files to create:**
- `Sources/MarriottMobileKey/Vendors/MobileKeyPluginSaflok.swift`

**Tasks:**
1. Create `SaflokConstants` enum with all constants from reference
2. Create `SaflokDelegate` class with five delegate protocol conformances
3. Implement `MobileKeyPluginSaflok` actor structure
4. Implement `initialize()` with:
   - `LegicMobileSdkManagerFactory.getInstance()`
   - `start(lcMobileAppId:lcTechUsername:lcTechPassword:lcUrl:)`
   - `setLcProjectAddressingModeActive(active: true)`
   - Register all five delegates
5. Implement `isInitialized()` and `shutdown()`

**Key Code Pattern:**
```swift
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
        throw MobileKeyError.initializationFailed(reason: "Failed to get SDK instance: \(error.localizedDescription)")
    }

    // Step 2: Start SDK with credentials
    do {
        try manager.start(
            lcMobileAppId: SaflokConstants.appId,
            lcTechUsername: SaflokConstants.techUser,
            lcTechPassword: saflokTechPassword, // From secure config
            lcUrl: legicBaseUrl // From environment
        )
    } catch {
        _currentState = .idle
        throw MobileKeyError.initializationFailed(reason: "SDK start failed: \(error.localizedDescription)")
    }

    // Step 3: Enable LC Project addressing mode
    do {
        if !(try manager.isLcProjectAddressingModeActive()) {
            try manager.setLcProjectAddressingModeActive(active: true)
        }
    } catch {
        _currentState = .idle
        throw MobileKeyError.initializationFailed(reason: "LC Project addressing mode failed: \(error.localizedDescription)")
    }

    // Step 4: Create and register delegates
    let delegate = SaflokDelegate()
    try manager.registerForBackendEvents(delegate: delegate)
    try manager.registerForLcMessageEvents(delegate: delegate)
    try manager.registerForReaderEvents(delegate: delegate)
    try manager.registerForNeonFileEvents(delegate: delegate)
    try manager.registerForSdkEvents(delegate: delegate)

    // Step 5: Check registration status
    let isRegistered = try manager.isRegisteredToBackend()

    // Step 6: Activate BLE if registered
    if isRegistered {
        try manager.setRfInterfaceActive(rfInterface: .BLE_CENTRAL, active: true)
    }

    self.sdkManager = manager
    self.delegate = delegate
    _isInitialized = true
    _isRegistered = isRegistered
    _currentState = .idle
}
```

---

### Phase 2: Device Registration

**Tasks:**
1. Implement two-phase registration using continuations:
   - `initiateRegistrationWithBackend(publicRegistrationId:method:)`
   - Wait for `backendRegistrationInitializedEvent`
   - `registerWithBackendRegistrationCode(registrationCode:)`
   - Wait for `backendRegistrationFinishedEvent`
2. Implement `isDeviceRegistered()` using `isRegisteredToBackend()`
3. Implement `unregisterDevice()` (if SDK supports it)

**Key Code Pattern:**
```swift
public func registerDevice(token: String) async throws {
    guard _isInitialized, let manager = sdkManager, let delegate = delegate else {
        throw MobileKeyError.initializationFailed(reason: "Plugin not initialized")
    }

    guard let deviceId = deviceIdentifier else {
        throw MobileKeyError.registrationFailed(reason: "Device identifier not available")
    }

    // Store token for phase 2
    let registrationToken = token

    // Phase 1: Initiate registration
    let phase1Status = try await withCheckedThrowingContinuation { (continuation: CheckedContinuation<SdkStatus, Error>) in
        delegate.onRegistrationInitialized = { status in
            continuation.resume(returning: status)
        }

        let publicRegId = "\(SaflokConstants.appIdString)-\(deviceId)"
        manager.initiateRegistrationWithBackend(publicRegistrationId: publicRegId, method: .NONE)
    }

    guard phase1Status.isSuccess() else {
        let error = translateSdkStatus(phase1Status)
        throw MobileKeyError.registrationFailed(reason: error.suggestedUserMessage)
    }

    // Phase 2: Complete registration with token
    let phase2Status = try await withCheckedThrowingContinuation { (continuation: CheckedContinuation<SdkStatus, Error>) in
        delegate.onRegistrationFinished = { status in
            continuation.resume(returning: status)
        }

        manager.registerWithBackendRegistrationCode(registrationCode: registrationToken)
    }

    guard phase2Status.isSuccess() else {
        let error = translateSdkStatus(phase2Status)
        throw MobileKeyError.registrationFailed(reason: error.suggestedUserMessage)
    }

    // Activate BLE interface after registration
    try manager.setRfInterfaceActive(rfInterface: .BLE_CENTRAL, active: true)

    _isRegistered = true
    print("[Saflok] Device registered successfully")
}
```

---

### Phase 3: Key Management

**Tasks:**
1. Implement `syncKeys()` using:
   - `synchronizeWithBackend()`
   - Wait for `backendSynchronizeDoneEvent`
   - Retrieve keys via `getAllNeonFilesWithState(fileState: .DEPLOYED)`
2. Implement `getKeys()` converting NeonFiles to MobileKey
3. Implement `hasKey(for:)` for confirmation number matching

**Key Code Pattern - NeonFile to MobileKey Conversion:**
```swift
private func convertNeonFileToMobileKey(_ file: NeonFile) -> MobileKey? {
    guard let metadata = file.getMetaData(),
          let reservationMeta = metadata[SaflokConstants.metaDataKeyReservationNumber],
          let confirmationNumber = reservationMeta.getStringValue() else {
        return nil
    }

    let issueDate = parseTimestamp(from: metadata, key: SaflokConstants.metaDataKeyTimestamp)
    let expirationDate = parseTimestamp(from: metadata, key: SaflokConstants.metaDataKeyCheckoutDate)

    return MobileKey(
        id: file.getUniqueId() ?? UUID().uuidString,
        confirmationNumber: confirmationNumber,
        vendorId: vendorId,
        issueDate: issueDate ?? Date(),
        expirationDate: expirationDate ?? Date(),
        roomNumber: nil, // Extract from key label if available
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
```

---

### Phase 4: Lock Discovery & Unlock

**Tasks:**
1. Implement `scanForLocks()`:
   - Activate `BLE_CENTRAL` interface
   - Set up delegate callbacks for `readerReceivedReaderFoundReportEvent`
   - Filter by RSSI threshold (-65 dBm phone, -85 dBm watch)
   - Return `AsyncStream<LockInfo>`
2. Implement `unlock(confirmationNumber:)`:
   - Find matching NeonFile
   - Set file as default active: `setNeonFileDefaultActive(file:mode:active:)`
   - Set file active: `setNeonFileActive(file:active:)`
   - Wait for `readerReceivedReaderFoundReportEvent`
   - Connect to reader: `connectToReader(readerFoundReport:timeout:)`
   - Wait for `readerReadNeonFileEvent`
   - Send unlock message: `sendLcMessageToReader(message:mode:rfInterface:)`
   - Wait for `readerLcMessageEvent` response
   - Parse response with `BleDataHandler`
   - Return `UnlockResult`

**Key Code Pattern - Unlock Flow:**
```swift
public func unlock(confirmationNumber: String) async throws -> UnlockResult {
    guard _isInitialized, let manager = sdkManager, let delegate = delegate else {
        throw MobileKeyError.initializationFailed(reason: "Plugin not initialized")
    }

    // Find matching NeonFile
    guard let activeFile = try await findNeonFile(for: confirmationNumber) else {
        throw MobileKeyError.unlockFailed(reason: "No key found for confirmation \(confirmationNumber)")
    }

    _currentState = .unlocking(confirmationNumber: confirmationNumber)
    let unlockTimestamp = Date()

    defer {
        // Cleanup: deactivate file and RF interface
        try? manager.setNeonFileActive(file: activeFile, active: false)
        if case .unlocking = _currentState {
            _currentState = .idle
        }
    }

    // Step 1: Activate NeonFile
    try manager.setNeonFileDefaultActive(file: activeFile, mode: .LC_PROJECT_DEFAULT, active: true)
    try manager.setNeonFileActive(file: activeFile, active: true)

    // Step 2: Ensure BLE is active
    if !(try manager.isRfInterfaceActive(rfInterface: .BLE_CENTRAL)) {
        try manager.setRfInterfaceActive(rfInterface: .BLE_CENTRAL, active: true)
    }

    // Step 3: Wait for reader discovery and connect
    let readerResult = try await withCheckedThrowingContinuation { (continuation: CheckedContinuation<ReaderFoundReport, Error>) in
        delegate.onReaderFound = { report in
            let rssi = report.getRssi()
            if rssi >= SaflokConstants.minPhoneRSSI {
                continuation.resume(returning: report)
            }
        }

        // Timeout after 30 seconds
        Task {
            try? await Task.sleep(for: .seconds(30))
            continuation.resume(throwing: MobileKeyError.unlockFailed(reason: "No reader found within range"))
        }
    }

    // Step 4: Connect to reader
    manager.connectToReader(readerFoundReport: readerResult, timeout: 10_000)

    // Step 5: Wait for NeonFile read event (lock reads our key)
    let rfInterface = try await withCheckedThrowingContinuation { (continuation: CheckedContinuation<RfInterface, Error>) in
        delegate.onNeonFileRead = { file, interface in
            continuation.resume(returning: interface)
        }
    }

    // Step 6: Send unlock command (TLV: 0x00, 0x01, 0x01)
    let unlockMessage = Data([0x00, 0x01, 0x01])
    try manager.sendLcMessageToReader(message: unlockMessage, mode: .ENCRYPTED_MACED_FILE_KEYS, rfInterface: rfInterface)

    // Step 7: Wait for response and parse
    let responseData = try await withCheckedThrowingContinuation { (continuation: CheckedContinuation<Data, Error>) in
        delegate.onLcMessageReceived = { data, mode, interface in
            continuation.resume(returning: data)
        }
    }

    // Step 8: Parse response with BleDataHandler
    guard let handler = BleDataHandler(message: responseData) else {
        return UnlockResult(
            success: false,
            lockId: readerResult.getReaderDesignator() ?? "unknown",
            timestamp: unlockTimestamp,
            error: MobileKeyError.unlockFailed(reason: "Failed to parse lock response")
        )
    }

    let success = handler.isAccessGranted()
    let error = success ? nil : MobileKeyError.unlockFailed(
        reason: errorMessageFromAccessError(handler.getAccessError())
    )

    return UnlockResult(
        success: success,
        lockId: readerResult.getReaderDesignator() ?? "unknown",
        timestamp: unlockTimestamp,
        error: error
    )
}
```

---

### Phase 5: Error Translation

**Tasks:**
1. Implement `translateError(_ vendorError: Error) -> ErrorDetails`
2. Create error mapping tables for:
   - `SdkErrorCode` (SDK operation errors)
   - `SdkErrorReasonSdkError` (SDK internal errors)
   - `MMKDigitalKeySaflokErrorCode` (Lock access errors from BleDataHandler)
3. Provide user-friendly messages for each error category

**Key Code Pattern:**
```swift
public func translateError(_ vendorError: Error) -> ErrorDetails {
    let nsError = vendorError as NSError

    // Check if it's a Legic SDK error
    if let sdkError = vendorError as? LegicMobileSdk.SdkError {
        return translateSdkStatus(sdkError.getStatus())
    }

    // Check for lock access errors
    if let saflokCode = SaflokLockErrorCode(rawValue: nsError.code) {
        return ErrorDetails(
            vendorErrorCode: nsError.code,
            vendorErrorDescription: nsError.localizedDescription,
            suggestedUserMessage: saflokCode.userMessage,
            canRetry: saflokCode.canRetry
        )
    }

    // Generic fallback
    return ErrorDetails(
        vendorErrorCode: nsError.code,
        vendorErrorDescription: nsError.localizedDescription,
        suggestedUserMessage: "An error occurred with the Saflok mobile key system.",
        canRetry: true
    )
}

private enum SaflokLockErrorCode: Int {
    case keyExpired = 141
    case doorDeadBolted = 137
    case lockDeadBolted = 154
    case electronicLockout = 152
    case keyNotMastered = 123
    case lowBattery = 157
    // ... more codes from SAFLOK_DOCS.md

    var userMessage: String {
        switch self {
        case .keyExpired: return "Your mobile key has expired. Please request a new key."
        case .doorDeadBolted, .lockDeadBolted: return "The door is deadbolted from inside. Please contact the front desk."
        case .electronicLockout: return "The lock is in electronic lockout. Please contact the front desk."
        case .keyNotMastered: return "Your key is not configured for this lock."
        case .lowBattery: return "The lock battery is low. The door may not open."
        }
    }

    var canRetry: Bool {
        switch self {
        case .keyExpired, .doorDeadBolted, .lockDeadBolted, .electronicLockout, .keyNotMastered:
            return false
        case .lowBattery:
            return true
        }
    }
}
```

---

### Phase 6: Testing & Integration

**Tasks:**
1. Create `SaflokFrameworkView.swift` in HarnessApp for direct SDK testing
2. Update `MobileKeyModuleConfiguration` to support Saflok plugin
3. Write unit tests for:
   - Initialization flow
   - Registration two-phase flow
   - Key sync and conversion
   - Error translation
4. Integration testing with actual SDK (requires Legic credentials)

---

## File Structure

```
Sources/MarriottMobileKey/
├── Vendors/
│   ├── MobileKeyPlugin.swift           # Protocol (exists)
│   ├── MobileKeyPluginMock.swift       # Mock (exists)
│   ├── MobileKeyPluginOnity.swift      # Onity (exists)
│   ├── MobileKeyPluginVing.swift       # Ving (exists)
│   └── MobileKeyPluginSaflok.swift     # NEW - Main implementation
│
HarnessApp/MobileKeyHarnessApp/
├── OnityFrameworkView.swift            # Exists
├── VingFrameworkView.swift             # Exists
└── SaflokFrameworkView.swift           # NEW - Direct SDK testing
```

---

## Key Technical Challenges

### 1. Five Delegate Protocols
The Legic SDK requires implementing five separate delegate protocols. Solution:
- Create single `SaflokDelegate` class conforming to all five
- Use closure properties for event forwarding
- Actor handles continuation management

### 2. Two-Phase Registration
Unlike Onity (single step) or Ving (single endpoint setup), Saflok requires:
1. `initiateRegistrationWithBackend()` → wait for callback
2. `registerWithBackendRegistrationCode()` → wait for callback

Solution: Chain two `withCheckedThrowingContinuation` calls sequentially.

### 3. Non-Sendable SDK Objects
`LegicMobileSdkManager` and `NeonFile` are not Sendable. Solution:
- Mark with `nonisolated(unsafe)`
- Access only from actor-isolated context
- Do not pass across actor boundaries

### 4. Async Timeout Handling
Discovery and unlock operations need timeouts. Solution:
```swift
try await withThrowingTaskGroup(of: Void.self) { group in
    group.addTask {
        try await Task.sleep(for: .seconds(30))
        throw MobileKeyError.unlockFailed(reason: "Timeout")
    }
    group.addTask {
        // Actual operation
    }
    try await group.next()
    group.cancelAll()
}
```

### 5. LC Project Addressing Mode
Must be enabled before key operations work. Solution:
- Check and enable in `initialize()`
- Fail initialization if cannot be enabled

### 6. BleDataHandler Response Parsing
Lock response is TLV-encoded. The existing `BleDataHandler` from reference handles this.
- Need to either port this class or use it from SDK
- Provides `isAccessGranted()` and `getAccessError()`

---

## Success Criteria

### Functional Requirements
- [ ] Plugin initializes with Legic SDK without errors
- [ ] Device registration completes via two-phase flow
- [ ] Keys sync from backend and convert to MobileKey format
- [ ] Lock discovery finds readers within RSSI threshold
- [ ] Unlock flow sends LC message and receives response
- [ ] Error translation provides user-friendly messages
- [ ] Proper cleanup on shutdown and error conditions

### Technical Requirements
- [ ] Conforms to `MobileKeyPlugin` protocol
- [ ] Uses Swift 6 async/await throughout
- [ ] No race conditions or data races (actor isolation)
- [ ] Proper continuation cleanup (no leaks)
- [ ] Consistent with Onity/Ving plugin patterns

### Integration Requirements
- [ ] Works with `MobileKeyModule` configuration
- [ ] HarnessApp can test SDK directly via `SaflokFrameworkView`
- [ ] Error messages display correctly in UI

---

## Notes

### Environment Configuration
The Saflok SDK requires credentials from the environment:
- `SaflokKey` (tech password) - via `AppEnvironment.current.saflokKey`
- `LegicBaseUrl` (API endpoint) - via `AppEnvironment.current.legicBaseUrl`

These are already defined in the reference implementation and should be reused.

### BleDataHandler Dependency
The `BleDataHandler` class from the reference implementation parses lock responses. Two options:
1. Port to MarriottMobileKey package
2. Import from MRTLockReference if we keep it for utilities

Recommendation: Port the minimal parsing logic needed into the plugin.

---

*Plan prepared by analyzing existing plugins and reference implementation. Ready for review.*
