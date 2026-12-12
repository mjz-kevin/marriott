# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Overview

This repository contains **MRTLockFramework**, a Swift framework for managing Bluetooth Low Energy (BLE) hotel door locks from three different vendors: **Onity**, **Ving**, and **Saflok**. The framework provides a unified protocol-based architecture to handle device registration, key management, lock scanning/discovery, and door unlocking across all vendors.

**Important Context**: The primary goal is to extract this vendor lock management functionality into a separate Swift Package for reuse. Understanding the initialization patterns, scanning/querying mechanisms, unlock flows, and error handling is critical for the extraction.

## Architecture

### Protocol-Based Design

The framework uses a protocol-driven approach to provide vendor-agnostic lock management:

- **`MMKVendorLockManagerProtocol`** (`MMKVendorLockManagerProtocol.swift:90-195`): Core protocol defining the interface that all vendor implementations must conform to
- **`MMKVendorLockDelegate`** (`MMKVendorLockDelegate.swift:34-37`): Delegate protocol for state change notifications
- **`MMKVendorLockManagerBase`** (`MMKVendorLockManagerBase.swift:50-413`): Abstract base class providing common functionality

### Vendor Implementations

Each vendor has its own manager class that conforms to the protocol:

1. **Onity** (`MMKVendorLockManagerOnity.swift`)
   - Uses **TRFramework** SDK
   - Framework initialization: `TRFramework.initWithPassword()` with a global device PIN
   - Requires authorization code setup: `setAuthorizationCode()`

2. **Ving** (`MMKVendorLockManagerVing.swift`)
   - Uses **SeosMobileKeysSDK** framework
   - SDK initialization: `MobileKeysManager(delegate:options:)` with application ID
   - Delegate-based callbacks for all operations

3. **Saflok** (`MMKVendorLockManagerSaflok.swift`)
   - Uses **LegicMobileSdk** framework
   - SDK initialization: `LegicMobileSdkManagerFactory.getInstance()`
   - Requires credentials: `start(lcMobileAppId:lcTechUsername:lcTechPassword:lcUrl:)`
   - Delegate registration for multiple event types

### Lock Vendor Types

Defined as enum in `MMKVendorLockManagerProtocol.swift:23-61`:
```swift
public enum MMKLockVendorType: Int {
    case none = 0
    case saflok = 2   // Kaba/Legic
    case ving = 4     // Assa Abloy
    case onity = 8
}
```

## Key Concepts

### 1. Initialization Pattern

Each vendor manager follows this lifecycle:

**Onity**:
1. Initialize SDK with password: `TRFramework.initWithPassword()` (`MMKVendorLockManagerOnity.swift:71-73`)
2. Call `start()` to setup and register notification observers (`MMKVendorLockManagerOnity.swift:101-143`)
3. Register device with authorization code and sync URL (`MMKVendorLockManagerOnity.swift:240-294`)

**Ving**:
1. Initialize `MobileKeysManager` with delegate and options (`MMKVendorLockManagerVing.swift:54-60`)
2. Set supported opening types (proximity, seamless) (`MMKVendorLockManagerVing.swift:58-59`)
3. Call `startup()` which triggers delegate callback (`MMKVendorLockManagerVing.swift:66-73`)
4. Setup endpoint with handshake token (`MMKVendorLockManagerVing.swift:140-167`)

**Saflok**:
1. Get SDK manager instance: `LegicMobileSdkManagerFactory.getInstance()` (`MMKVendorLockManagerSaflok.swift:78-85`)
2. Start SDK with credentials (`MMKVendorLockManagerSaflok.swift:928-957`)
3. Set LC project addressing mode (`MMKVendorLockManagerSaflok.swift:960-996`)
4. Register multiple delegates for events (`MMKVendorLockManagerSaflok.swift:97-121`)

### 2. Device Registration

Registration establishes the device with the vendor's cloud service:

**Protocol Method**: `registerDevice(deviceId:passingUserInfo:)` (`MMKVendorLockManagerProtocol.swift:116`)

- **Onity**: Uses `setAuthorizationCode()` with token, sync URL, and PIN code
- **Ving**: Calls `setupEndpoint()` with handshake token
- **Saflok**: Calls `initiateRegistrationWithBackend()` followed by `registerWithBackendRegistrationCode()`

### 3. Key Population (Scanning/Querying)

Retrieving available keys from the vendor:

**Protocol Method**: `populateMobileKeys(with:)` (`MMKVendorLockManagerProtocol.swift:146`)

**Onity** (`MMKVendorLockManagerOnity.swift:150-170`):
- Creates `TRSyncRequest` for credentials sync type
- Calls `requestSync(withServer:)`
- Completion handled via notification: `TRFrameworkAutoSyncEnded`
- Keys retrieved via `listAuthorizedDevices()` callback

**Ving** (`MMKVendorLockManagerVing.swift:91-100`):
- Checks endpoint setup: `isEndpointSetup()`
- Calls `updateEndpoint()` to download keys
- Delegate callback: `mobileKeysDidUpdateEndpoint()`
- Retrieves keys: `listMobileKeys()`

**Saflok** (`MMKVendorLockManagerSaflok.swift:331-337`):
- Calls `synchronizeWithBackend()`
- Delegate callback: `backendSynchronizeDoneEvent()`
- Retrieves keys: `getAllNeonFilesWithState(fileState: .DEPLOYED)`

### 4. Opening Locks

The unlock flow has vendor-specific discovery and pairing mechanisms:

**Protocol Method**: `openDoor(with:issuedDate:openingDevice:completionBlock:)` (`MMKVendorLockManagerProtocol.swift:158-161`)

**Onity** (`MMKVendorLockManagerOnity.swift:176-197`):
1. Verify key exists: `mostRecentKeyMatching()`
2. Setup discovery request with callbacks
3. Start discovery: `startDiscovery()`
4. Filter nearby devices by confirmation number, RSSI, and verification
5. Stop discovery and execute `primaryOpen()` when lock found

**Ving** (`MMKVendorLockManagerVing.swift:105-125`):
1. Start reader scan: `startReaderScan(in:supportedOpeningTypes:lockServiceCodes:)`
2. SDK handles discovery and connection automatically
3. Delegate callbacks: `mobileKeysShouldAttemptToOpen()`, `mobileKeysDidConnect()`, `mobileKeysDidDisconnect()`
4. Result determined from status payload

**Saflok** (`MMKVendorLockManagerSaflok.swift:496-567`):
1. Activate BLE interface: `setRfInterfaceActive()`
2. Verify key: `mostRecentKeyMatching()`
3. Set active file: `setNeonFileDefaultActive()` and `setNeonFileActive()`
4. Wait for reader events via delegates
5. Send unlock message when reader detected: `sendLcMessageToReader()`

### 5. Cancelling Unlock

**Protocol Method**: `stopOpenDoor()` (`MMKVendorLockManagerProtocol.swift:164`)

- **Onity**: Calls `stopDiscovery()` and resets context
- **Ving**: Calls `stopReaderScan()` if scanning
- **Saflok**: Deactivates file and RF interface

### 6. Error Handling

**Error Translation**: Each vendor implements `translateFromVendorError(vendorCode:)` to map vendor-specific error codes to common error codes defined in `MMKErrorCodex.swift`.

**Common Error Categories** (`MMKErrorCodex.swift:12-61`):
- BLE availability (1)
- Server/Network (2-9)
- Registration (100-110)
- Download/Key population (200-210)
- Unlock/Open door (300+)

**Vendor Error Mappings**:
- **Onity**: `TRFrameworkError` → `MMKDigitalKeyOperationErrorCode` (`MMKVendorLockManagerOnity.swift:615-665`)
- **Ving**: `MobileKeysErrorCode` and `DidNotUnlockReason` → `MMKDigitalKeyOperationErrorCode` (`MMKVendorLockManagerVing.swift:534-588`)
- **Saflok**: `MMKDigitalKeySaflokErrorCode` and `SdkErrorCode` → `MMKDigitalKeyOperationErrorCode` (`MMKVendorLockManagerSaflok.swift:998-1095`)

**Error Wrapping**: Base class provides `wrap(vendorError:)` to wrap vendor errors with additional context (`MMKVendorLockManagerBase.swift:343-362`)

### 7. Key Management

**Key Model** (`MMKKey.swift`):
- Stores vendor-specific key object, name (confirmation number), issued date, expiration date
- Supports `NSSecureCoding` for persistence
- Vendor key objects: `TRDevice` (Onity), `NSString` with confirmation (Ving), `NeonFile` (Saflok)

**Key Archival**: Base class handles archiving/retrieving keys to UserDefaults using `NSKeyedArchiver` (`MMKVendorLockManagerBase.swift:187-247`)

**Key Verification**: `mostRecentKeyMatching(confirmationNumber:issuedDate:)` validates that downloaded keys match expected confirmation number and timestamp (`MMKVendorLockManagerBase.swift:276-314`)

### 8. State Management

**Vendor Lock Device States** (`MMKVendorLockDelegate.swift:12-32`):
```swift
public enum MMKVendorLockDeviceState: Int {
    case ready
    case failedToInitialize
    case requiresRegistration
    case successfullyRegistered
    case failedRegistration
    case requestingKeyCard
    case receivedKeyCard
    case failedToReceiveKeyCard
    case presentingKeyCard
    case keyCardReleasedLock
    case keyCardFailedToReleaseLock
    // ... and more
}
```

State changes are communicated via delegate: `vendorLockManager(_:changedTo:_:_:)`

## Vendor SDK Frameworks

The framework depends on three vendor SDKs:

1. **TRFramework** (Onity) - Binary framework for BLE lock communication
2. **SeosMobileKeysSDK** (Ving/Assa Abloy) - Mobile keys SDK
3. **LegicMobileSdk** (Saflok/Kaba) - Legic Connect SDK for hotel access

These frameworks are embedded and code-signed with the main framework.

## Important Implementation Details

### RSSI Thresholds for Opening

Distance filtering for automatic unlock:
- **Phone**: -65 dBm (Onity, Saflok)
- **Watch**: -85 dBm (Onity, Saflok)

### Confirmation Number Matching

Keys are matched by confirmation number prefix, allowing multiple keys per reservation. Most recent key by issue date is selected.

### Vendor-Specific Quirks

**Onity**:
- Discovery must be stopped before unlock request
- Keys stored with room number as vendor object
- Requires property-specific sync DNS URL

**Ving**:
- Returns "errors" that aren't actually NSError objects (requires special handling: `isActualError()`)
- Lock service codes vary by environment (development/production)
- Key label parsing required for confirmation number extraction

**Saflok**:
- Multiple delegate registrations required (Backend, Reader, NeonFile, SDK, LcMessage)
- Files must be in DEPLOYED state
- Requires LC project addressing mode enabled
- Registration can get "out of sync" requiring re-registration

### Device UUID

All vendors require a device UUID for registration. Generated via `MRTKeyManager.deviceUUID()`.

## Testing Notes

- Only one vendor framework should be active per property
- Vendor selection determined by property configuration
- Each vendor requires different backend configuration (URLs, credentials, application IDs)

## Extraction Considerations for Swift Package

When extracting to a separate Swift Package:

1. **Dependencies**: Need to vendor or link the three SDKs (TRFramework, SeosMobileKeysSDK, LegicMobileSdk)
2. **Protocol Stability**: The `MMKVendorLockManagerProtocol` defines the public API surface
3. **Error Translation**: Preserve error mapping logic for each vendor
4. **Key Archival**: Consider alternative to UserDefaults for key persistence
5. **State Management**: Delegate pattern should remain for state updates
6. **Configuration**: Environment-specific URLs and credentials need injection
7. **Logging**: Current implementation uses `MRTMKDebugMessageHub` - may need abstraction
8. **Threading**: Ving requires main thread for some operations, Saflok uses delegates on background threads
