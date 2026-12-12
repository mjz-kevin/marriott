# SAFLOK_DOCS.md
# Legic Mobile SDK Integration Guide for Saflok

**Created by Bain Kennedy on 2025-12-24**

This document provides comprehensive guidance for integrating the Legic Mobile SDK (Saflok) into the MarriottMobileKey framework. It covers SDK lifecycle management, device registration, key management, lock discovery, and door unlocking operations.

---

## Table of Contents

1. [Overview](#overview)
2. [Architecture](#architecture)
3. [SDK Initialization](#sdk-initialization)
4. [Device Registration](#device-registration)
5. [Key Management (NeonFiles)](#key-management-neonfiles)
6. [Lock Discovery & Unlock](#lock-discovery--unlock)
7. [Error Handling](#error-handling)
8. [Comparison with Onity](#comparison-with-onity)
9. [Implementation Patterns](#implementation-patterns)
10. [Constants Reference](#constants-reference)
11. [Troubleshooting](#troubleshooting)

---

## Overview

### What is the Legic Mobile SDK?

The Legic Mobile SDK enables mobile applications to:
- Communicate with the **LEGIC Connect** backend system
- Interact with **LEGIC reader chips** (hotel door locks)
- Manage **NeonFiles** (digital keys) on the device
- Perform BLE-based door unlock operations

### Vendor Context

| Vendor Name | SDK | Framework Import | Marriott Internal Name |
|-------------|-----|------------------|----------------------|
| Saflok/Kaba | Legic Mobile SDK | `import LegicMobileSdk` | `.kaba` or `.saflok` |

### Key Differences from Other Vendors

| Aspect | Saflok (Legic) | Onity (TRFramework) |
|--------|----------------|---------------------|
| SDK Pattern | Delegate-based with 5 delegate types | Callback/closure-based |
| Registration | Two-phase (initiate + confirm) | Single-step with auth code |
| Key Format | NeonFile objects with metadata | TRDevice objects |
| Discovery | Manual `connectToReader()` | Automatic via discovery request |
| Unlock | Send LC message to reader | `primaryOpen()` call |
| RF Interface | Must be manually activated/deactivated | Managed by framework |

---

## Architecture

### Delegate Pattern

The Legic SDK uses an extensive delegate pattern. The implementing class must conform to **five delegate protocols**:

```swift
final class MMKVendorLockManagerSaflok: MMKVendorLockManagerBase,
    LegicMobileSdk.BackendEventDelegate,      // Registration & sync events
    LegicMobileSdk.LcMessageEventDelegate,    // Lock communication events
    LegicMobileSdk.NeonFileEventDelegate,     // Key file events
    LegicMobileSdk.ReaderEventDelegate,       // BLE reader discovery events
    LegicMobileSdk.SdkEventDelegate           // General SDK events
```

### Delegate Responsibilities

| Delegate | Purpose | Key Callbacks |
|----------|---------|---------------|
| `BackendEventDelegate` | Backend communication | `backendRegistrationInitializedEvent`, `backendRegistrationFinishedEvent`, `backendSynchronizeDoneEvent` |
| `LcMessageEventDelegate` | Lock message handling | `readerLcMessageEvent` (unlock response) |
| `NeonFileEventDelegate` | Key file operations | `readerReadNeonFileEvent` (lock read key) |
| `ReaderEventDelegate` | BLE reader discovery | `readerReceivedReaderFoundReportEvent`, `readerConnectEvent`, `readerDisconnectEvent` |
| `SdkEventDelegate` | General SDK events | RF interface state changes |

### Core Components

```
┌─────────────────────────────────────────────────────────────────┐
│                    LegicMobileSdkManager                         │
├─────────────────────────────────────────────────────────────────┤
│  Acquisition: LegicMobileSdkManagerFactory.getInstance()        │
│  Lifecycle:   start() / isStarted()                             │
│  Registration: initiateRegistrationWithBackend() + registerWith │
│  RF Control:  setRfInterfaceActive()                            │
│  Key Mgmt:    getAllNeonFilesWithState() / setNeonFileActive()  │
│  Reader:      connectToReader() / sendLcMessageToReader()       │
└─────────────────────────────────────────────────────────────────┘
           │
           │ Delegates
           ▼
┌──────────────────────┐  ┌──────────────────────┐
│ BackendEventDelegate │  │ ReaderEventDelegate  │
├──────────────────────┤  ├──────────────────────┤
│ Registration flow    │  │ Lock discovery       │
│ Sync completion      │  │ Connection events    │
└──────────────────────┘  └──────────────────────┘
           │
           ▼
┌──────────────────────┐  ┌──────────────────────┐
│ NeonFileEventDelegate│  │LcMessageEventDelegate│
├──────────────────────┤  ├──────────────────────┤
│ Key read by lock     │  │ Unlock response      │
│ File state changes   │  │ Password requests    │
└──────────────────────┘  └──────────────────────┘
```

---

## SDK Initialization

### Initialization Sequence

The Saflok SDK requires a **four-step initialization sequence**:

```
1. Acquire SDK Manager Instance
         │
         ▼
2. Start SDK with Credentials
         │
         ▼
3. Set LC Project Addressing Mode
         │
         ▼
4. Register All Delegates
         │
         ▼
5. Activate RF Interface (if registered)
```

### Step 1: Acquire SDK Manager

```swift
class func getSdkManager() -> Result<LegicMobileSdkManager, Error> {
    do {
        let instance = try LegicMobileSdkManagerFactory.getInstance()
        return .success(instance)
    } catch {
        return .failure(error)
    }
}
```

**Critical Notes:**
- The factory returns a singleton instance
- Throws if SDK initialization fails (rare)
- Must be called before any other SDK operations

### Step 2: Start SDK with Credentials

```swift
private func startSDKifNotStarted() -> Result<Bool, Error> {
    guard let currentManager else {
        return .failure(/* error */)
    }

    var isStarted = false
    do {
        isStarted = try currentManager.isStarted()
        if !isStarted {
            try currentManager.start(
                lcMobileAppId: SaflokConstants.SaflokAppId,      // UInt: 10007
                lcTechUsername: SaflokConstants.SaflokTechUser,  // String: "WalletMarriottTechUser"
                lcTechPassword: AppEnvironment.current.saflokKey, // From vault
                lcUrl: AppEnvironment.current.legicBaseUrl       // Environment-specific
            )
        }
        return .success(true)
    } catch {
        return .failure(error)
    }
}
```

**Credentials Required:**

| Parameter | Source | Description |
|-----------|--------|-------------|
| `lcMobileAppId` | Hardcoded | Marriott's app ID: `10007` |
| `lcTechUsername` | Hardcoded | Tech user: `"WalletMarriottTechUser"` |
| `lcTechPassword` | AppEnvironment Vault | Secret key (environment-specific) |
| `lcUrl` | AppEnvironment | Backend URL (environment-specific) |

### Step 3: Set LC Project Addressing Mode

```swift
private func setLcProjectAdressingModeIfNotSet() -> Result<Bool, Error> {
    guard let currentManager else {
        return .failure(/* error */)
    }

    var isActive = false
    do {
        isActive = try currentManager.isLcProjectAddressingModeActive()

        if !isActive {
            try currentManager.setLcProjectAddressingModeActive(active: true)
        }

        // Verify it was set
        isActive = try currentManager.isLcProjectAddressingModeActive()
        return .success(isActive)
    } catch {
        return .failure(error)
    }
}
```

**What is LC Project Addressing Mode?**
- Enables addressing by LC Project ID (not just file ID)
- **Required** for Saflok hotel lock operations
- Must be enabled after SDK start, before operations

### Step 4: Register All Delegates

```swift
func registerDelegates() -> Result<Bool, Error> {
    guard let currentManager else {
        return .failure(/* error */)
    }

    do {
        try currentManager.registerForBackendEvents(delegate: self)
        try currentManager.registerForLcMessageEvents(delegate: self)
        try currentManager.registerForReaderEvents(delegate: self)
        try currentManager.registerForNeonFileEvents(delegate: self)
        try currentManager.registerForSdkEvents(delegate: self)
        return .success(true)
    } catch {
        return .failure(error)
    }
}
```

**Delegate Registration Order:**
Order doesn't matter, but all five must be registered for full functionality.

### Step 5: Activate RF Interface (Conditional)

```swift
// Only if already registered to backend
do {
    if let isRegistered = try currentManager?.isRegisteredToBackend(), isRegistered {
        try currentManager?.setRfInterfaceActive(rfInterface: .BLE_CENTRAL, active: true)
    }
} catch {
    // Handle error
}
```

**RF Interface Notes:**
- Only `.BLE_CENTRAL` is used for hotel locks
- Must be activated for BLE scanning/communication
- Can only be activated after backend registration
- Should be deactivated when not in use to save battery

### Complete Initialization (start() method)

```swift
override func start() {
    // Step 1: Acquire manager if needed
    if currentManager == nil {
        let result = MMKVendorLockManagerSaflok.getSdkManager()
        switch result {
        case .success(let manager):
            currentManager = manager
        case .failure(let error):
            // Handle error - notify delegate of failure
            vendorLockDelegate?.vendorLockManager(self,
                changedTo: .MHRVendorLockStateDeviceFailedToInitialize,
                withInfo: nil, error: error as NSError)
            return
        }
    }

    // Step 2: Start SDK
    var result = startSDKifNotStarted()
    guard case .success = result else {
        // Handle failure
        return
    }

    // Step 3: Set LC Project Addressing Mode
    result = setLcProjectAdressingModeIfNotSet()
    guard case .success = result else {
        // Handle failure
        return
    }

    // Step 4: Register delegates
    result = registerDelegates()
    guard case .success = result else {
        // Handle failure
        return
    }

    hasStarted = true
    vendorLockDelegate?.vendorLockManager(self,
        changedTo: .MHRVendorLockStateDeviceReady,
        withInfo: nil, error: nil)

    // Step 5: Activate RF interface if registered
    do {
        if let isRegistered = try currentManager?.isRegisteredToBackend(), isRegistered {
            try currentManager?.setRfInterfaceActive(rfInterface: .BLE_CENTRAL, active: true)
        }
    } catch {
        // Log but don't fail - RF activation can happen later
    }

    // Populate keys from local storage
    retrieveDeployedKeys()
}
```

### Shutdown

```swift
override func stop() {
    currentManager?.unregisterAnyEvents(delegate: self)
    hasStarted = false
}
```

**Cleanup Notes:**
- `unregisterAnyEvents()` removes all delegate registrations at once
- SDK instance persists (singleton) but is no longer receiving events
- RF interface should ideally be deactivated before stop

---

## Device Registration

### Registration Flow Overview

```
┌──────────────────────────────────────────────────────────────────┐
│                    Device Registration Flow                       │
├──────────────────────────────────────────────────────────────────┤
│                                                                   │
│  1. Check RF Interface Support                                    │
│            │                                                      │
│            ▼                                                      │
│  2. Extract Registration Token from userInfo                      │
│            │                                                      │
│            ▼                                                      │
│  3. Create Public Registration ID                                 │
│     Format: "{AppIdString}-{deviceId}"                           │
│     Example: "10007-A1B2C3D4-E5F6..."                            │
│            │                                                      │
│            ▼                                                      │
│  4. initiateRegistrationWithBackend(publicRegistrationId, .NONE)  │
│            │                                                      │
│            ▼                                                      │
│  5. [ASYNC] backendRegistrationInitializedEvent(sdkStatus)        │
│            │                                                      │
│            ▼                                                      │
│  6. registerWithBackendRegistrationCode(registrationToken)        │
│            │                                                      │
│            ▼                                                      │
│  7. [ASYNC] backendRegistrationFinishedEvent(sdkStatus)           │
│            │                                                      │
│            ▼                                                      │
│  8. Activate RF Interface                                         │
│                                                                   │
└──────────────────────────────────────────────────────────────────┘
```

### Registration Implementation

#### Step 1-4: Initiate Registration

```swift
override func registerDevice(_ deviceId: Any!, passingUserInfo userInfo: [AnyHashable: Any]! = [:]) {
    guard let currentManager else {
        // Handle nil manager error
        return
    }

    // Check BLE support
    var interfaces: [RfInterface] = []
    do {
        if try currentManager.isRfInterfaceHardwareSupported(rfInterface: .BLE_CENTRAL) {
            interfaces.append(.BLE_CENTRAL)
        }
    } catch {
        vendorLockDelegate?.vendorLockManager(self,
            changedTo: .MHRVendorLockStateDeviceFailedRegistration,
            withInfo: nil, error: error as NSError)
        return
    }

    // Extract registration token from userInfo
    guard let regToken = userInfo[SaflokConstants.RegistrationSystemTokenKey] as? String else {
        let error = NSError.operationError(.kaba,
            errorCode: MMKErrorCodex.asInt(.registrationFailedVendorSetup),
            additionalData: nil)
        vendorLockDelegate?.vendorLockManager(self,
            changedTo: .MHRVendorLockStateDeviceFailedRegistration,
            withInfo: nil, error: error)
        return
    }

    // Store token for use in callback
    registrationToken = regToken

    // Create public registration ID
    let publicRegistrationId = String(format: "%@-%@",
        SaflokConstants.SaflokAppIdString,
        deviceId as? String ?? "")

    // Initiate registration (async - result comes via delegate)
    currentManager.initiateRegistrationWithBackend(
        publicRegistrationId: publicRegistrationId,
        method: .NONE  // No confirmation method - token provided externally
    )
}
```

#### Step 5: Handle Registration Initialized

```swift
func backendRegistrationInitializedEvent(sdkStatus: LegicMobileSdk.SdkStatus) {
    guard let currentManager,
          let registrationToken,
          sdkStatus.isSuccess() else {
        let error = wrapVendorError(from: sdkStatus)
        vendorLockDelegate?.vendorLockManager(self,
            changedTo: .MHRVendorLockStateDeviceFailedRegistration,
            withInfo: nil, error: error)
        return
    }

    // Complete registration with token
    currentManager.registerWithBackendRegistrationCode(registrationCode: registrationToken)
}
```

#### Step 6-8: Handle Registration Finished

```swift
func backendRegistrationFinishedEvent(sdkStatus: LegicMobileSdk.SdkStatus) {
    guard sdkStatus.isSuccess() else {
        let error = wrapVendorError(from: sdkStatus)
        vendorLockDelegate?.vendorLockManager(self,
            changedTo: .MHRVendorLockStateDeviceFailedRegistration,
            withInfo: nil, error: error)
        return
    }

    // Registration successful
    vendorLockDelegate?.vendorLockManager(self,
        changedTo: .MHRVendorLockStateDeviceSuccessfullyRegistered,
        withInfo: nil, error: nil)

    // Activate RF interface for BLE operations
    do {
        try currentManager?.setRfInterfaceActive(rfInterface: .BLE_CENTRAL, active: true)
    } catch {
        // Log but don't fail
    }
}
```

### Registration Status Check

```swift
override func isEndpointSetupComplete() -> Bool {
    guard let currentManager else {
        return false
    }

    guard let deviceRegisteredId = deviceRegisteredId() else {
        return false
    }

    var isVendorRegistered = false
    do {
        isVendorRegistered = try currentManager.isRegisteredToBackend()
    } catch {
        return false
    }

    if !isVendorRegistered {
        return false
    }

    // Verify device ID matches
    do {
        guard let deviceId = try MRTKeyManager.deviceUUID() else {
            return false
        }
        return isVendorRegistered && deviceRegisteredId.isEqual(deviceId)
    } catch {
        return false
    }
}
```

### Registration Edge Cases

#### Out-of-Sync Registration

The SDK can get into an "out of sync" state where the local registration status doesn't match the backend. This is detected by error code `49001`:

```swift
// In backendSynchronizeDoneEvent
if sdkStatus.getReason().getErrorCode() == MMKDigitalKeySaflokErrorCode.registrationOutOfSync.rawValue {
    // Need to re-register
    vendorLockDelegate?.vendorLockManager(self,
        changedTo: .MHRVendorLockStateDeviceFailedVerificationToReceiveKeyCard,
        withInfo: nil, error: error)
}
```

**Recovery:** Request a new registration token and re-register the device.

---

## Key Management (NeonFiles)

### What are NeonFiles?

NeonFiles are the Legic SDK's representation of digital keys. Each NeonFile:
- Contains encrypted key data for accessing a specific lock/door
- Has associated metadata (confirmation number, timestamps, etc.)
- Has a lifecycle state (AVAILABLE, DEPLOYED, etc.)
- Must be in DEPLOYED state to be usable

### NeonFile States

```
┌─────────────┐     requestAdd     ┌─────────────────────┐
│  AVAILABLE  │──────────────────▶│ DEPLOY_IN_PROGRESS  │
└─────────────┘                    └─────────────────────┘
                                             │
                                             ▼
┌─────────────┐     requestRemove  ┌─────────────────────┐
│   REMOVED   │◀──────────────────│      DEPLOYED       │
└─────────────┘                    └─────────────────────┘
       ▲                                    │
       │                                    │
       │                           ┌────────▼────────────┐
       └───────────────────────────│ REMOVE_IN_PROGRESS  │
                                   └─────────────────────┘

┌─────────────┐
│  REJECTED   │  (if REQUEST_ADD denied by backend)
└─────────────┘
```

| State | Value | Description |
|-------|-------|-------------|
| `AVAILABLE` | 0 | Key definition available for deployment |
| `DEPLOY_IN_PROGRESS` | 1 | Key being deployed |
| `DEPLOYED` | 2 | **Usable state** - key is ready for lock operations |
| `REMOVE_IN_PROGRESS` | 3 | Key being removed |
| `REMOVED` | 4 | Key has been removed |
| `REQUEST_ADD` | 5 | Add request sent, awaiting server trigger |
| `REQUEST_REMOVE` | 6 | Remove request sent, awaiting server |
| `REJECTED` | 7 | Add request was denied |

### Key Download (Sync)

#### Trigger Sync

```swift
override func populateMobileKeys(completion: ((Bool) -> Void)!) {
    currentManager?.synchronizeWithBackend()
    DispatchQueue.main.async {
        completion(false)  // Indicates async operation started
    }
}
```

#### Handle Sync Completion

```swift
func backendSynchronizeDoneEvent(sdkStatus: LegicMobileSdk.SdkStatus) {
    if sdkStatus.isSuccess() {
        fetchKeysAfterVendorSync()
        return
    }

    // Handle errors...
}
```

#### Retrieve Deployed Keys

```swift
func fetchKeysAfterVendorSync() {
    var foundKeyForRequestedReservation: Bool = false
    let deployedKeys: [LegicMobileSdk.NeonFile]

    do {
        // CRITICAL: Only get DEPLOYED keys
        deployedKeys = try currentManager?.getAllNeonFilesWithState(fileState: .DEPLOYED) ?? []
    } catch {
        // Handle error
        return
    }

    if deployedKeys.isEmpty {
        let error = NSError.operationError(.kaba,
            errorCode: MMKErrorCodex.asInt(.downloadFailedNoKeyFound),
            additionalData: ["Download failure reason": "No DEPLOYED keys found"])
        vendorLockDelegate?.vendorLockManager(self,
            changedTo: .MHRVendorLockStateDeviceFailedToReceiveKeyCard,
            withInfo: nil, error: error)
        return
    }

    var tempKeys: [MHRKey] = []
    for file in deployedKeys {
        if let key = createKey(from: file) {
            tempKeys.append(key)
            // Check if this key matches the requested reservation
            if key.name.hasPrefix(hostConfirmationCode) {
                activeKey = file
                foundKeyForRequestedReservation = true
            }
        }
    }
    mobileKeys = tempKeys

    if !foundKeyForRequestedReservation {
        // Key not found for confirmation number
        let error = // ...
        vendorLockDelegate?.vendorLockManager(self,
            changedTo: .MHRVendorLockStateDeviceFailedToReceiveKeyCard,
            withInfo: nil, error: error)
        return
    }

    vendorLockDelegate?.vendorLockManager(self,
        changedTo: .MHRVendorLockStateDeviceReceivedKeyCard,
        withInfo: nil, error: nil)
}
```

### NeonFile Metadata

Each NeonFile contains metadata with reservation information:

```swift
private func createKey(from file: LegicMobileSdk.NeonFile) -> MHRKey? {
    let fileMetaData: [String: LegicMobileSdk.NeonFileMetaValue]? = file.getMetaData()

    guard let fileMetaData,
          let metaValue = fileMetaData[SaflokConstants.MetaDataKeyReservationNumberKey],
          let confirmationNumber = metaValue.getStringValue()
    else {
        return nil
    }

    // Extract timestamps
    let timeIssued: Date? = file.mrt_timestamp()
    let timeExpirationDate: Date? = file.mrt_checkoutTimestamp()

    return MHRKey(
        vendorKeyObject: file,
        keyName: confirmationNumber,
        keyIssued: timeIssued,
        keyExpiration: timeExpirationDate
    )
}
```

**Metadata Keys:**

| Key | Constant | Description |
|-----|----------|-------------|
| Reservation Number | `MetaDataKeyReservationNumberKey` | Confirmation number |
| Timestamp | `MetaDataKeyTimeStampKey` | Key issue time (UTC) |
| Checkout Date | `MetaDataKeyCheckoutDateKey` | Key expiration time (UTC) |

**Date Format:** `"yyyy-MM-dd HH:mm:ss"` in UTC

---

## Lock Discovery & Unlock

### Unlock Flow Overview

```
┌──────────────────────────────────────────────────────────────────┐
│                         Unlock Flow                               │
├──────────────────────────────────────────────────────────────────┤
│                                                                   │
│  1. Activate RF Interface (BLE_CENTRAL)                          │
│            │                                                      │
│            ▼                                                      │
│  2. Find matching key for confirmation number                     │
│            │                                                      │
│            ▼                                                      │
│  3. Set NeonFile as LC Project Default                           │
│     setNeonFileDefaultActive(file, .LC_PROJECT_DEFAULT, true)    │
│            │                                                      │
│            ▼                                                      │
│  4. Activate NeonFile                                            │
│     setNeonFileActive(file, true)                                │
│            │                                                      │
│            ▼                                                      │
│  5. Wait for Reader Discovery                                     │
│     [DELEGATE] readerReceivedReaderFoundReportEvent              │
│            │                                                      │
│            ▼                                                      │
│  6. Check RSSI & Connect to Reader                               │
│     connectToReader(readerFoundReport, timeout: 10000)           │
│            │                                                      │
│            ▼                                                      │
│  7. [DELEGATE] readerConnectEvent - Connected to lock            │
│            │                                                      │
│            ▼                                                      │
│  8. [DELEGATE] readerReadNeonFileEvent - Lock read key           │
│            │                                                      │
│            ▼                                                      │
│  9. Send Unlock Message                                          │
│     sendLcMessageToReader([0x00, 0x01, 0x01], .ENCRYPTED_MACED)  │
│            │                                                      │
│            ▼                                                      │
│ 10. [DELEGATE] readerLcMessageEvent - Unlock Response            │
│            │                                                      │
│            ▼                                                      │
│ 11. Parse BleDataHandler for result                              │
│                                                                   │
└──────────────────────────────────────────────────────────────────┘
```

### Step 1-4: Prepare for Unlock

```swift
override func openDoor(
    withReservationNumber confirmationNumber: String!,
    issuedDate: Date!,
    openingDevice: MHROpeningDevice = .phone,
    withCompletionBlock completionBlock: MHRVendorOpenDoorCompletionHandler!
) {
    openDoorCompletionHandler = completionBlock
    minOpeningRssi = (openingDevice == .phone) ? SaflokConstants.MinPhoneRSSI : SaflokConstants.MinWatchRSSI

    guard let currentManager else {
        completionBlock(false, /* error */, [:])
        return
    }

    // Step 1: Activate RF Interface
    var isActivated = false
    do {
        isActivated = try currentManager.isRfInterfaceActive(rfInterface: .BLE_CENTRAL)
        if !isActivated {
            try currentManager.setRfInterfaceActive(rfInterface: .BLE_CENTRAL, active: true)
        }
    } catch {
        completionBlock(false, wrap(vendorError: error as NSError), [:])
        return
    }

    // Step 2: Find matching key
    retrieveDeployedKeys()
    let result = mostRecentKeyMatching(confirmationNumber: confirmationNumber, issuedDate: issuedDate)
    switch result {
    case .success(let key):
        if let actKey = key.vendorKeyObject as? LegicMobileSdk.NeonFile {
            activeKey = actKey
        }
    case .failure(let error):
        completionBlock(false, wrap(vendorError: error as NSError), [:])
        return
    }

    guard let activeKey else {
        completionBlock(false, /* error */, [:])
        return
    }

    // Step 3: Set as LC Project Default
    do {
        try currentManager.setNeonFileDefaultActive(
            file: activeKey,
            mode: .LC_PROJECT_DEFAULT,
            active: true
        )
    } catch {
        completionBlock(false, wrap(vendorError: error as NSError), [:])
        return
    }

    // Step 4: Activate the file
    do {
        try currentManager.setNeonFileActive(file: activeKey, active: true)
    } catch {
        completionBlock(false, wrap(vendorError: error as NSError), [:])
        return
    }

    // Now waiting for delegate callbacks...
}
```

### Step 5-6: Reader Discovery & Connection

```swift
func readerReceivedReaderFoundReportEvent(readerFoundReport: ReaderFoundReport) {
    let rssi = readerFoundReport.getRssi()

    // Check RSSI threshold
    if !isReaderConnected && rssi >= minOpeningRssi {
        self.currentManager?.connectToReader(
            readerFoundReport: readerFoundReport,
            timeout: 10_000  // 10 second timeout
        )
    }
}

func readerConnectEvent(
    identifier: UInt,
    mode: AddressingMode,
    readerType: UInt,
    readerUuid: UUID,
    rfInterface: RfInterface
) {
    isReaderConnected = true
    // Now wait for readerReadNeonFileEvent
}

func readerConnectFailedEvent(
    sdkStatus: SdkStatus,
    readerUuid: UUID,
    rfInterface: RfInterface
) {
    isReaderConnected = false
    // Handle failure - may retry
}
```

### Step 8-9: Key Read & Unlock Message

```swift
func readerReadNeonFileEvent(
    file: LegicMobileSdk.NeonFile,
    rfInterface: RfInterface
) {
    guard let currentManager else {
        return
    }

    // Lock has read the key file, now send unlock command
    // Unlock payload: TLV encoded 0x000101 triggers unlock
    let messageData = NSData(bytes: [0x00, 0x01, 0x01] as [UInt8], length: 3) as Data

    do {
        try currentManager.sendLcMessageToReader(
            message: messageData,
            mode: .ENCRYPTED_MACED_FILE_KEYS,  // Encrypted communication
            rfInterface: rfInterface
        )
    } catch {
        // Handle error
    }
}
```

### Step 10-11: Handle Unlock Response

```swift
func readerLcMessageEvent(
    data: Data,
    mode: LcMessageMode,
    rfInterface: RfInterface
) {
    guard currentManager != nil else {
        openDoorCompletionHandler?(false, nil, nil)
        return
    }

    // Parse response using BleDataHandler
    guard let handler = BleDataHandler(message: data) else {
        openDoorCompletionHandler?(false, nil, nil)
        return
    }

    let lockHandlerDetails = information(for: handler)

    if handler.isAccessGranted() == false {
        // Access denied - extract error code
        var vendorDetails = lockHandlerDetails
        guard let code = vendorDetails[MMKLockDeviceInfoKey.accessErrorCodeKey.rawValue] as? Int,
              let accessErrorCode = MMKDigitalKeySaflokErrorCode(rawValue: code)
        else {
            openDoorCompletionHandler?(false, nil, nil)
            return
        }

        vendorDetails[NSLocalizedDescriptionKey] = errorMessageFromVendorWithErrorCode(errorCode: accessErrorCode)
        let vendorError = NSError.vendorError(/* ... */)
        let error = wrap(vendorError: vendorError)

        vendorLockDelegate?.vendorLockManager(self,
            changedTo: .MRHVendorLockStateDeviceKeyCardFailedToReleaseLock,
            withInfo: vendorDetails, error: error)

        openDoorCompletionHandler?(false, error, lockHandlerDetails)
        return
    }

    // Success!
    vendorLockDelegate?.vendorLockManager(self,
        changedTo: .MHRVendorLockStateDeviceKeyCardReleasedLock,
        withInfo: nil, error: nil)

    openDoorCompletionHandler?(true, nil, lockHandlerDetails)
}
```

### Lock Response Information

```swift
private func information(for lock: BleDataHandler?) -> [String: Any] {
    guard let lock else { return [:] }
    return [
        MMKLockDeviceInfoKey.accessErrorCodeKey.rawValue: lock.getAccessError(),
        MMKLockDeviceInfoKey.accessFlagsKey.rawValue: lock.getFlags(),
        MMKLockDeviceInfoKey.batteryStatusKey.rawValue: lock.getBatteryStatus() == BleBatteryStatus_OK ? "OK" : "LOW",
        MMKLockDeviceInfoKey.batteryVoltageKey.rawValue: lock.getBatteryVoltage() ?? "N/A"
    ]
}
```

### Stop Unlock Operation

```swift
override func stopOpenDoor() {
    guard let currentManager, let activeKey else {
        return
    }

    do {
        // Deactivate the file
        try currentManager.setNeonFileActive(file: activeKey, active: false)
        // Deactivate RF interface
        try currentManager.setRfInterfaceActive(rfInterface: .BLE_CENTRAL, active: false)
    } catch {
        // Don't report error - just log
    }

    vendorLockDelegate?.vendorLockManager(self,
        changedTo: .MHRVendorLockStateDeviceReady,
        withInfo: nil, error: nil)
}
```

### RSSI Thresholds

| Device Type | Threshold | Constant |
|-------------|-----------|----------|
| Phone | -65 dBm | `SaflokConstants.MinPhoneRSSI` |
| Watch | -85 dBm | `SaflokConstants.MinWatchRSSI` |

**Why different thresholds?**
- Watch apps have weaker BLE signals
- Lower threshold allows longer range for watch
- Phone threshold ensures user is close to door

---

## Error Handling

### Error Structure

The Legic SDK uses a multi-layered error system:

```
LegicMobileSdk.SdkStatus
         │
         ├── isSuccess() -> Bool
         │
         └── getReason() -> SdkErrorReason
                    │
                    ├── getReasonType() -> SdkErrorReasonType
                    │       ├── OK
                    │       ├── SDK_ERROR
                    │       ├── HTTP_ERROR
                    │       └── BACKEND_ERROR
                    │
                    ├── getErrorCode() -> Int
                    │
                    └── getErrorDescription() -> String
```

### Error Categories

#### 1. SDK Error Codes (SdkErrorCode)

| Code | Name | Description |
|------|------|-------------|
| 0 | `OK` | Success |
| 1 | `GENERAL_ERROR` | Generic error |
| 10 | `REGISTRATION_WITH_BACKEND_FAILED` | Registration failed |
| 11 | `UNREGISTER_WITH_BACKEND_FAILED` | Unregister failed |
| 31 | `REQUEST_ADD_NEON_FILE_FAILED` | Key add request failed |
| 32 | `REQUEST_REMOVE_NEON_FILE_FAILED` | Key remove request failed |
| 33 | `SYNCHRONIZE_WITH_BACKEND_FAILED` | Sync failed |
| 34 | `SET_NEON_FILE_ACTIVE_FAILED` | File activation failed |
| 50 | `SET_RF_INTERFACE_ACTIVE_FAILED` | BLE activation failed |
| 60 | `CONNECT_TO_READER_FAILED` | Lock connection failed |
| 70 | `LC_MESSAGE_SEND_FAILED` | Unlock message failed |
| 71 | `PASSWORD_SEND_FAILED` | Password send failed |
| 72 | `LC_MESSAGE_TO_BACKEND_FAILED` | Backend message failed |

#### 2. SDK Error Reason Codes (SdkErrorReasonSdkError)

| Code | Name | Description |
|------|------|-------------|
| 0 | `OK` | Success |
| 1 | `GENERAL_ERROR` | Generic error |
| 2 | `WRONG_PARAMETER` | Invalid parameter |
| 5 | `NOT_STARTED` | SDK not started |
| 10 | `NEON_FILE_NOT_FOUND` | Key not found |
| 11 | `NEON_FILE_IN_WRONG_STATE` | Key state invalid |
| 20 | `RF_INTERFACE_NOT_REGISTERED` | BLE not registered |
| 21 | `RF_INTERFACE_NOT_ACTIVE` | BLE not active |
| 22 | `RF_INTERFACE_OVERLOAD` | BLE overloaded |
| 23 | `RF_INTERFACE_NOT_HW_ENABLED` | BLE disabled by user |
| 30 | `BACKEND_CONFIGURATION_ERROR` | Config error |
| 31 | `BACKEND_COMMUNICATION_ERROR` | Network error |
| 40 | `SDK_NOT_REGISTERED` | Device not registered |
| 50 | `LC_MESSAGE_QUEUE_FULL` | Message queue full |
| 60 | `PASSWORD_QUEUE_FULL` | Password queue full |
| 70 | `DEVICE_STORAGE_FULL` | Storage full |
| 80 | `CONNECTION_FAILED_TIMEOUT` | Connection timeout |
| 81 | `CONNECTION_FAILED_ABORTED_BY_APP` | App cancelled |
| 90 | `READER_FOUND_REPORT_INVALID` | Invalid reader report |

#### 3. Saflok Lock Error Codes (MMKDigitalKeySaflokErrorCode)

These are returned by the lock in the unlock response:

| Code | Name | User-Facing Message |
|------|------|---------------------|
| 117 | `keyShutdown` | Lock in shutdown cycle due to invalid key attempts |
| 120 | `expirationInvalidValues` | Invalid expiration date/time values |
| 122 | `lockLevelNonOperating` | Key doesn't belong to this lock |
| 123 | `keyNotMastered` | Key not mastered into lock |
| 127 | `noPassNumber` | Missing pass number |
| 128 | `keyDateEarlierThanLock` | Old key - date earlier than lock |
| 129 | `keyTimeEarlierThanLock` | Old key - time earlier than lock |
| 130 | `sequenceNumberInvalid` | Invalid sequence number |
| 131 | `sequenceNumberUsed` | Sequence number already used |
| 132 | `keyDateTimeEarlierThanLock` | Old key - date/time earlier |
| 133 | `keySequenceNumberOlderThanLock` | Old sequence number |
| 134 | `keyLimitedSequence` | Limited sequence range exceeded |
| 137 | `doorDeadBolted` | Door is deadbolted (new key) |
| 141 | `keyExpired` | Key has expired |
| 149 | `keyInhibited` | Key level inhibited |
| 148 | `lockNotOperational` | Lock restricted hours |
| 152 | `electronicLockout` | Electronic lockout active |
| 154 | `lockDeadBolted` | Lock is deadbolted |
| 157 | `lowBatteryNoSpecialFunction` | Low battery lockout |
| 158 | `lowBatterySpecialFunction` | Low battery (special function done) |
| 161 | `lowBatteryHassleNoSpecialFunction` | Low battery hassle |
| 162 | `lowBatteryHassleSpecialFunction` | Low battery hassle (special function) |
| 165 | `mainFunctionInvalid` | Invalid main function |
| 49001 | `registrationOutOfSync` | Registration out of sync with backend |

### Error Translation

```swift
override func translateFromVendorError(vendorCode: Int) -> MMKErrorCodex.MMKDigitalKeyOperationErrorCode {
    // First check Saflok-specific codes
    if let error = translate(from: vendorCode) {
        return error
    }

    var errorCode: MMKErrorCodex.MMKDigitalKeyOperationErrorCode = .genericUnknown

    // Then check SDK error codes
    guard let code = LegicMobileSdk.SdkErrorCode(rawValue: vendorCode) else {
        return errorCode
    }

    switch code {
    case .REQUEST_ADD_NEON_FILE_FAILED,
         .SYNCHRONIZE_WITH_BACKEND_FAILED:
        errorCode = .downloadFailedSyncFailed

    case .SET_RF_INTERFACE_ACTIVE_FAILED:
        errorCode = .bleNotAvailable

    case .REGISTRATION_WITH_BACKEND_FAILED:
        errorCode = .registrationFailedVendorRequest

    case .SET_NEON_FILE_ACTIVE_FAILED,
         .LC_MESSAGE_SEND_FAILED:
        errorCode = .unlockRequestLockPairing

    case .GENERAL_ERROR,
         .LC_MESSAGE_TO_BACKEND_FAILED,
         .PASSWORD_SEND_FAILED,
         .REQUEST_REMOVE_NEON_FILE_FAILED,
         .UNREGISTER_WITH_BACKEND_FAILED:
        errorCode = .generic

    default:
        break
    }

    return errorCode
}

private func translate(from vendorCode: Int) -> MMKErrorCodex.MMKDigitalKeyOperationErrorCode? {
    guard let code = MMKDigitalKeySaflokErrorCode(rawValue: vendorCode) else {
        return nil
    }

    switch code {
    case .electronicLockout, .keyShutdown:
        return .unlockRequestLockIsOffline

    case .lowBatteryNoSpecialFunction, .lowBatterySpecialFunction,
         .lowBatteryHassleNoSpecialFunction, .lowBatteryHassleSpecialFunction:
        return .unlockRequestLowBattery

    case .lockNotOperational:
        return .unlockRequestLockHasRestrictedHours

    case .doorDeadBolted, .lockDeadBolted:
        return .unlockRequestBoltLatched

    case .keyDateEarlierThanLock, .keyDateTimeEarlierThanLock, .keyExpired,
         .keyLimitedSequence, .keySequenceNumberOlderThanLock,
         .keyTimeEarlierThanLock, .sequenceNumberUsed:
        return .unlockRequestKeyExpired

    case .keyNotMastered, .lockLevelNonOperating:
        return .unlockRequestIncorrectLock

    case .expirationInvalidValues, .mainFunctionInvalid, .sequenceNumberInvalid:
        return .unlockRequestContactVendor

    case .keyInhibited, .noPassNumber:
        return .unlockRequestInvalidKey

    case .registrationOutOfSync:
        return .downloadFailedSyncFailed
    }
}
```

### Error Wrapping

```swift
private func wrapVendorError(from sdkStatus: LegicMobileSdk.SdkStatus) -> NSError? {
    guard let vendorError = errorFromSdkStatus(status: sdkStatus) else {
        return nil
    }
    return wrap(vendorError: vendorError)
}

private func errorFromSdkStatus(status: LegicMobileSdk.SdkStatus) -> NSError? {
    guard status.isSuccess() == false else {
        return nil
    }

    let reason = status.getReason()
    var vendorError: NSError?

    switch reason.getReasonType() {
    case .SDK_ERROR:
        let sdkErrorString = "SDK internal error: \(reasonErrorToString(errorCode: reason.getSdkErrorCode()))"
        vendorError = NSError.vendorError(MMKLockErrorOperationalDomain,
            code: reason.getErrorCode(),
            userInfo: [NSLocalizedDescriptionKey: sdkErrorString])

    case .BACKEND_ERROR:
        let backendErrorString = "Backend Error (LEGIC Connect): \(reason.getErrorDescription())"
        vendorError = NSError.vendorError(MMKLockErrorOperationalDomain,
            code: reason.getErrorCode(),
            userInfo: [NSLocalizedDescriptionKey: backendErrorString])

    case .HTTP_ERROR:
        let httpErrorString = "HTTP error: \(reason.getErrorDescription())"
        vendorError = NSError.vendorError(MMKLockErrorOperationalDomain,
            code: reason.getErrorCode(),
            userInfo: [NSLocalizedDescriptionKey: httpErrorString])

    default:
        let invalidReason = "Unknown error: \(reason.getErrorDescription())"
        vendorError = NSError.vendorError(MMKLockErrorOperationalDomain,
            code: reason.getErrorCode(),
            userInfo: [NSLocalizedDescriptionKey: invalidReason])
    }

    return vendorError
}
```

---

## Comparison with Onity

### Feature Comparison

| Feature | Saflok (Legic) | Onity (TRFramework) |
|---------|----------------|---------------------|
| **SDK Pattern** | 5 delegate protocols | Callbacks/closures |
| **Initialization** | Factory singleton + credentials | Password + options dict |
| **Registration** | 2-phase (initiate + confirm) | Single-step auth code |
| **Key Format** | NeonFile with metadata | TRDevice with metaData |
| **Key Storage** | SDK manages locally | UserDefaults archival |
| **Discovery** | Manual connect after RSSI check | Discovery request auto-manages |
| **Unlock Trigger** | LC message (0x00, 0x01, 0x01) | `primaryOpen()` call |
| **BLE Control** | Manual RF interface toggle | Framework managed |
| **Stop Discovery** | RF interface deactivation | `stopDiscovery()` |

### Initialization Comparison

**Onity:**
```swift
let error = TRFramework.initWithPassword("1234", options: [:])
let framework = TRFramework.shared()
```

**Saflok:**
```swift
let manager = try LegicMobileSdkManagerFactory.getInstance()
try manager.start(lcMobileAppId: 10007,
                  lcTechUsername: "...",
                  lcTechPassword: "...",
                  lcUrl: "...")
try manager.setLcProjectAddressingModeActive(active: true)
try manager.registerForBackendEvents(delegate: self)
// ... register 4 more delegates
```

### Registration Comparison

**Onity:**
```swift
framework.setAuthorizationCode(token,
                               syncUrl: "dkintekey.keytest.net",
                               pinCode: "1234") { error in
    // Handle result
}
```

**Saflok:**
```swift
// Step 1
currentManager.initiateRegistrationWithBackend(
    publicRegistrationId: "10007-\(deviceId)",
    method: .NONE)

// Step 2 (in delegate callback)
func backendRegistrationInitializedEvent(sdkStatus: SdkStatus) {
    currentManager.registerWithBackendRegistrationCode(registrationCode: token)
}

// Step 3 (in delegate callback)
func backendRegistrationFinishedEvent(sdkStatus: SdkStatus) {
    // Registration complete
}
```

### Unlock Comparison

**Onity:**
```swift
// Discovery handles device finding
let request = TRDiscoveryRequest()
request.nearbyDevicesChangedCallback = { devices in
    // Find matching device, then:
    framework.stopDiscovery()
    framework.primaryOpen(DKPrimaryOpenRequest(device, ...)) { response in
        // Handle result
    }
}
framework.startDiscovery(request)
```

**Saflok:**
```swift
// 1. Activate RF
try manager.setRfInterfaceActive(rfInterface: .BLE_CENTRAL, active: true)

// 2. Activate file
try manager.setNeonFileDefaultActive(file: activeKey, mode: .LC_PROJECT_DEFAULT, active: true)
try manager.setNeonFileActive(file: activeKey, active: true)

// 3. Wait for discovery (delegate)
func readerReceivedReaderFoundReportEvent(report: ReaderFoundReport) {
    manager.connectToReader(readerFoundReport: report, timeout: 10000)
}

// 4. Wait for connection (delegate)
func readerConnectEvent(...) { }

// 5. Wait for file read (delegate)
func readerReadNeonFileEvent(file: NeonFile, rfInterface: RfInterface) {
    try manager.sendLcMessageToReader(
        message: Data([0x00, 0x01, 0x01]),
        mode: .ENCRYPTED_MACED_FILE_KEYS,
        rfInterface: rfInterface)
}

// 6. Wait for response (delegate)
func readerLcMessageEvent(data: Data, ...) {
    let handler = BleDataHandler(message: data)
    if handler.isAccessGranted() {
        // Success!
    }
}
```

---

## Implementation Patterns

### Plugin Protocol Implementation

When implementing `MobileKeyPlugin` for Saflok:

```swift
public actor MobileKeyPluginSaflok: MobileKeyPlugin {
    // MARK: - Identity
    public let vendorId: String = "Saflok"

    public var sdkVersion: String {
        currentManager?.getVersion() ?? "Unknown"
    }

    public var deviceIdentifier: String? {
        // Saflok uses a different device ID pattern
        return try? MRTKeyManager.deviceUUID()
    }

    // MARK: - State
    nonisolated(unsafe) private var currentManager: LegicMobileSdkManager?
    private var _isInitialized: Bool = false
    private var _isRegistered: Bool = false
    private var _currentState: PluginState = .idle

    // MARK: - Delegate Storage
    // Need to bridge async/await to delegate callbacks
    nonisolated(unsafe) private var registrationContinuation: CheckedContinuation<Void, Error>?
    nonisolated(unsafe) private var syncContinuation: CheckedContinuation<Void, Error>?
    nonisolated(unsafe) private var unlockContinuation: CheckedContinuation<UnlockResult, Error>?

    // ... implement protocol methods
}
```

### Bridging Delegates to Async/Await

Since the Legic SDK uses delegates, you'll need to bridge to async/await:

```swift
// Registration example
public func registerDevice(token: String) async throws {
    guard _isInitialized, let currentManager else {
        throw MobileKeyError.initializationFailed(reason: "Not initialized")
    }

    // Store token for delegate callback
    self.registrationToken = token

    try await withCheckedThrowingContinuation { continuation in
        self.registrationContinuation = continuation

        let publicId = "\(SaflokConstants.SaflokAppIdString)-\(deviceIdentifier ?? "")"
        currentManager.initiateRegistrationWithBackend(
            publicRegistrationId: publicId,
            method: .NONE
        )
    }
}

// In delegate extension
extension MobileKeyPluginSaflok: BackendEventDelegate {
    nonisolated func backendRegistrationInitializedEvent(sdkStatus: SdkStatus) {
        guard sdkStatus.isSuccess() else {
            registrationContinuation?.resume(throwing: /* error */)
            registrationContinuation = nil
            return
        }
        // Continue to next phase
        currentManager?.registerWithBackendRegistrationCode(registrationCode: registrationToken!)
    }

    nonisolated func backendRegistrationFinishedEvent(sdkStatus: SdkStatus) {
        if sdkStatus.isSuccess() {
            _isRegistered = true
            registrationContinuation?.resume()
        } else {
            registrationContinuation?.resume(throwing: /* error */)
        }
        registrationContinuation = nil
    }
}
```

### Scanning Implementation

```swift
public func scanForLocks() async throws -> AsyncStream<LockInfo> {
    guard _isInitialized, let currentManager else {
        throw MobileKeyError.initializationFailed(reason: "Not initialized")
    }

    // Activate RF interface
    try currentManager.setRfInterfaceActive(rfInterface: .BLE_CENTRAL, active: true)

    _currentState = .scanning

    return AsyncStream { continuation in
        self.scanContinuation = continuation

        continuation.onTermination = { @Sendable [weak self] _ in
            Task { [weak self] in
                await self?.stopScanning()
            }
        }

        // Scanning happens via delegate callbacks
        // readerReceivedReaderFoundReportEvent will yield to continuation
    }
}

// In delegate
nonisolated func readerReceivedReaderFoundReportEvent(readerFoundReport: ReaderFoundReport) {
    let rssi = readerFoundReport.getRssi()

    let lockInfo = LockInfo(
        id: readerFoundReport.getReaderUuid().uuidString,
        name: "Saflok Lock",
        rssi: rssi,
        confirmationNumber: nil  // Saflok doesn't expose this during scan
    )

    scanContinuation?.yield(lockInfo)
}
```

---

## Constants Reference

### SaflokConstants

```swift
enum SaflokConstants {
    // App Identity
    static let SaflokAppIdString = "10007"
    static let SaflokTechUser = "WalletMarriottTechUser"
    static let SaflokAppId: UInt = 10_007

    // UserInfo Keys
    static let RegistrationSystemTokenKey = "MHRLockVendorSystemTokenConstant"

    // NeonFile Metadata Keys
    static let MetaDataKeyCheckoutDateKey = "CheckoutDateUTC"
    static let MetaDataKeyReservationNumberKey = "ReservationNumber"
    static let MetaDataKeyTimeStampKey = "TimeStampUTC"

    // Operational Limits
    static let MaxDownloadRegistrationAttempts: UInt = 3

    // RSSI Thresholds
    static let MinPhoneRSSI: Int = -65
    static let MinWatchRSSI: Int = -85
}
```

### Environment Keys

```swift
// AppEnvironment extensions for secrets
public struct SaflokKey: AppEnvironmentKey {
    public static var defaultValue: String = ""
    public static var storageKey: String = "SAFLOK_KEY"
}

public struct LegicBaseUrl: AppEnvironmentKey {
    public static var defaultValue: String = ""
    public static var storageKey: String = "LEGIC_BASE_URL"
}

// Usage
let password = AppEnvironment.current.saflokKey
let url = AppEnvironment.current.legicBaseUrl
```

### Unlock Message

```swift
// The unlock command is a TLV-encoded payload
let unlockMessage = Data([0x00, 0x01, 0x01])
// 0x00 - Tag
// 0x01 - Length
// 0x01 - Value (unlock command)
```

---

## Troubleshooting

### Common Issues

#### 1. SDK Not Starting

**Symptom:** `start()` throws error or `isStarted()` returns false

**Causes:**
- Invalid credentials (wrong password, username, or URL)
- Network connectivity issues
- SDK already started

**Solution:**
```swift
// Always check if started first
if try currentManager.isStarted() == false {
    try currentManager.start(...)
}
```

#### 2. Registration Fails

**Symptom:** `backendRegistrationFinishedEvent` returns failure

**Causes:**
- Invalid registration token
- Token already used
- Device already registered with different ID
- Network issues

**Solution:**
- Request a new token from backend
- Check `registrationOutOfSync` error code (49001)

#### 3. No Keys After Sync

**Symptom:** `getAllNeonFilesWithState(.DEPLOYED)` returns empty

**Causes:**
- Keys not yet provisioned on backend
- Keys in wrong state (AVAILABLE, not DEPLOYED)
- Sync failed silently

**Solution:**
```swift
// Check all states, not just DEPLOYED
let allFiles = try currentManager.getAllNeonFiles()
print("All files: \(allFiles.map { "\($0.getDescription()): \($0.getState())" })")
```

#### 4. Reader Not Detected

**Symptom:** `readerReceivedReaderFoundReportEvent` never called

**Causes:**
- RF interface not activated
- BLE disabled on device
- Lock not advertising
- Too far from lock

**Solution:**
```swift
// Verify RF is active
let isActive = try currentManager.isRfInterfaceActive(rfInterface: .BLE_CENTRAL)
let isHwEnabled = try currentManager.isRfInterfaceHardwareEnabled(rfInterface: .BLE_CENTRAL)

if !isHwEnabled {
    // Prompt user to enable Bluetooth
}

if !isActive {
    try currentManager.setRfInterfaceActive(rfInterface: .BLE_CENTRAL, active: true)
}
```

#### 5. Unlock Fails

**Symptom:** `readerLcMessageEvent` shows access denied

**Causes:**
- Key expired
- Wrong lock (key not mastered)
- Lock in restricted state (deadbolt, shutdown, etc.)
- Key out of sync

**Solution:**
- Check the access error code from `BleDataHandler.getAccessError()`
- Map to `MMKDigitalKeySaflokErrorCode` for user-facing message
- Consider re-sync if error is sequence-related

#### 6. Out of Sync Registration

**Symptom:** Error code 49001 during sync

**Causes:**
- Backend invalidated registration
- Registration was done on another device
- Time sync issues

**Solution:**
```swift
if sdkStatus.getReason().getErrorCode() == 49001 {
    // Request new registration token and re-register
    downloadRegistrationCount += 1
    if downloadRegistrationCount < SaflokConstants.MaxDownloadRegistrationAttempts {
        // Notify delegate to trigger re-registration
    }
}
```

### Debugging Tips

1. **Enable SDK Logging:**
   The Legic SDK has internal logging that can help diagnose issues.

2. **Check Status Objects:**
   Always check `SdkStatus.isSuccess()` and examine `getReason()` on failure.

3. **Monitor Delegate Order:**
   Ensure delegates are being called in expected order. Missing callbacks indicate SDK state issues.

4. **Verify File State:**
   Before unlock, verify the NeonFile is in DEPLOYED state and activated.

5. **Test RSSI Thresholds:**
   Lower thresholds temporarily to verify detection, then tune for production.

---

## Official SDK Patterns

Based on the official **LEGIC Mobile SDK Quickstart for iOS Swift V3.3.0.0**, here are additional patterns and best practices:

### Push Notification Integration

The SDK supports push notifications to trigger automatic sync operations:

```swift
// AppDelegate.swift
func application(_ application: UIApplication,
                 didRegisterForRemoteNotificationsWithDeviceToken deviceToken: Data) {
    do {
        try getSdkManager()?.setPushToken(pushToken: deviceToken, pushType: .APNS)
    } catch {
        print("Error while setting push token: \(error)")
    }
}

func application(_ application: UIApplication,
                 didReceiveRemoteNotification userInfo: [AnyHashable : Any],
                 fetchCompletionHandler completionHandler: @escaping (UIBackgroundFetchResult) -> Void) {
    do {
        // This will trigger a sync if the push contains a LC sync request
        try getSdkManager()?.handlePushMessage(userInfo: userInfo)
    } catch {
        print("Error while handling push message: \(error)")
    }
    completionHandler(.newData)
}
```

**Push Token Setup:**
- Call `setPushToken()` after registration with backend
- Use `.APNS` for Apple Push Notification Service
- Push messages from LEGIC Connect trigger automatic `synchronizeWithBackend()`

### RF Interface Types

The SDK supports two BLE interface modes:

| Interface | Mode | Description | Use Case |
|-----------|------|-------------|----------|
| `BLE_PERIPHERAL` | Phone acts as BLE peripheral | Readers scan for and connect to phone | Legacy readers, beacons |
| `BLE_CENTRAL` | Phone acts as BLE central | Phone scans for and connects to readers | **Hotel locks (Saflok)** |

**For Saflok hotel locks, always use `BLE_CENTRAL`.**

### Delegate Registration Best Practices

From the official sample:

```swift
// Register in viewWillAppear or equivalent
func registerDelegates() {
    do {
        try mManager.registerForBackendEvents(delegate: self)
        try mManager.registerForReaderEvents(delegate: self)
        try mManager.registerForNeonFileEvents(delegate: self)
        try mManager.registerForLcMessageEvents(delegate: self)
        try mManager.registerForSdkEvents(delegate: self)
    } catch {
        log("Could not register delegate: \(error)")
    }
}

// Unregister in viewDidDisappear or equivalent
func unregisterDelegates() {
    mManager.unregisterAnyEvents(delegate: self)
}
```

**Key insight:** Delegates should be registered/unregistered based on view lifecycle when appropriate.

### Auto-Connect Based on RSSI

The official sample shows automatic connection when RSSI exceeds threshold:

```swift
func readerReceivedReaderFoundReportEvent(readerFoundReport: ReaderFoundReport) {
    let readerRSSI = readerFoundReport.getRssi()

    // Connect when reader is close enough
    if readerRSSI > Settings.rssiConnectionThreshold {
        mManager.connectToReader(
            readerFoundReport: readerFoundReport,
            timeout: Settings.connectionTimeout  // 5000ms recommended
        )
    }
}
```

**Official recommended values:**
- RSSI threshold: `-41 dBm` (very close, for testing)
- Connection timeout: `5000 ms`
- **Marriott implementation uses:** `-65 dBm` (phone), `-85 dBm` (watch)

### Reader Designator Filtering

For debugging, you can filter reader reports by designator:

```swift
let readerDesignator = readerFoundReport.getReaderDesignator()

// Only process reports from specific reader
if readerDesignator.elementsEqual(expectedDesignator) || expectedDesignator.isEmpty {
    // Process this reader
}
```

### Activate All Deployed Files

Official pattern for activating files:

```swift
func activateAllDeployedFiles() throws {
    let files = try mManager.getAllNeonFilesWithState(fileState: .DEPLOYED)

    if files.isEmpty {
        print("No deployed files found")
        return
    }

    for file in files {
        do {
            try mManager.setNeonFileActive(file: file, active: true)
            print("Activated file: \(file.description)")
        } catch {
            print("Failed to activate: \(error)")
        }
    }
}
```

### BLE Interface Activation Flow

Official pattern for safely activating BLE interface:

```swift
func activateBlePeripheralInterface() throws {
    // 1. Check registration
    let isRegistered = try mManager.isRegisteredToBackend()
    if !isRegistered { return }

    // 2. Check hardware enabled (user hasn't disabled BLE)
    let isEnabled = try mManager.isRfInterfaceHardwareEnabled(rfInterface: .BLE_PERIPHERAL)
    if !isEnabled { return }

    // 3. Check hardware supported
    let isSupported = try mManager.isRfInterfaceHardwareSupported(rfInterface: .BLE_PERIPHERAL)
    if !isSupported { return }

    // 4. Check if already active
    let isActive = try mManager.isRfInterfaceActive(rfInterface: .BLE_PERIPHERAL)
    if isActive { return }

    // 5. Activate
    try mManager.setRfInterfaceActive(rfInterface: .BLE_PERIPHERAL, active: true)
}
```

**For Saflok, replace `BLE_PERIPHERAL` with `BLE_CENTRAL`.**

### SdkEventDelegate for RF Interface Changes

Monitor RF interface state changes:

```swift
func rfInterfaceActivatedEvent(identifier: UInt, mode: AddressingMode, rfInterface: RfInterface) {
    print("Interface activated: \(rfInterface)")
    updateInterfaceStatus()
}

func rfInterfaceDeactivatedEvent(identifier: UInt, mode: AddressingMode, rfInterface: RfInterface) {
    print("Interface deactivated: \(rfInterface)")
    updateInterfaceStatus()
}

func rfInterfaceChangeEvent(rfInterface: RfInterface, state: RfInterfaceState) {
    print("Interface \(rfInterface) changed to state: \(state)")

    // Auto-reactivate if hardware becomes enabled
    if rfInterface == .BLE_CENTRAL && state == .HARDWARE_ENABLED {
        do {
            try activateBleCentralInterface()
        } catch {
            print("Error reactivating: \(error)")
        }
    }
}
```

### RF Interface States

| State | Value | Description |
|-------|-------|-------------|
| `UNKNOWN` | - | State unknown |
| `NOT_SUPPORTED` | - | Hardware doesn't support this interface |
| `NOT_HARDWARE_ENABLED` | - | User has disabled BLE |
| `HARDWARE_ENABLED` | - | BLE enabled but interface not active |
| `ACTIVATED` | - | Interface is active and ready |
| `DEACTIVATED` | - | Interface was active but is now off |

### Sending Messages to Backend

For logging or tracking:

```swift
func sendMessageToBackend(_ message: String) throws {
    guard let data = message.data(using: .utf8) else { return }

    try mManager.sendLcMessageToBackendMobileApp(message: data)

    let pendingCount = try mManager.getNumberOfLcMessagesToBackend()
    print("Pending messages for backend: \(pendingCount)")
}
```

**Note:** Messages are queued and sent during the next `synchronizeWithBackend()` call.

### Error Handling Pattern

Official error logging pattern:

```swift
func handleSdkErrors(_ status: SdkStatus) {
    guard !status.isSuccess() else { return }

    let reason = status.getReason()

    print("Action failed with error: \(errorCodeToString(status.getError()))")

    switch reason.getReasonType() {
    case .SDK_ERROR:
        print("SDK internal error - likely invalid operation")
        print("SDK error code: \(reasonErrorToString(reason.getSdkErrorCode()))")

    case .BACKEND_ERROR:
        print("Backend error - check configuration or network")
        print("Backend error code (LEGIC Connect): \(reason.getErrorCode())")

    case .HTTP_ERROR:
        print("HTTP error - check network connectivity")
        print("HTTP error code: \(reason.getErrorCode())")

    default:
        print("Unknown error reason: \(reason)")
    }

    print("Full error description: \(reason.getErrorDescription())")
}
```

---

## References

- `Sources/MRTLockReference/LockManagement/VendorManagers/MMKVendorLockManagerSaflok.swift` - Reference implementation
- `Sources/MRTLockReference/LockManagement/VendorManagers/MMKVendorLockManagerBase.swift` - Base class
- `XCFrameworks/Kaba/LegicMobileSdk.xcframework/` - SDK headers
- `Sources/MRTLockReference/CLAUDE.md` - Architecture overview
- **LEGIC Mobile SDK Quickstart for iOS Swift V3.3.0.0** - Official sample application

---

*This document was generated by analyzing the existing Saflok implementation in `MMKVendorLockManagerSaflok.swift`, the Legic Mobile SDK headers, and the official LEGIC SDK Quickstart sample application.*
