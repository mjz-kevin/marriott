# Device Registration Analysis - Onity Mobile Key System

## Overview

This document provides a detailed analysis of the Onity (TRFramework) initialization and device registration sequences. Understanding these flows is critical for implementing the `MobileKeyPluginOnity` in the MarriottMobileKey package.

---

## 1. Onity TRFramework Architecture

### Core Components

- **TRFramework SDK**: Binary XCFramework providing BLE lock communication
- **Global Device PIN**: Hardcoded PIN `"1234"` required for framework initialization
- **Sync DNS URLs**:
  - Production: `key.directkey.net`
  - Development: `dkintekey.keytest.net`
- **Authorization Token**: Obtained from backend GraphQL service (`IOSChinaMobileKeyDeviceRegistrationTokenQuery`)

### Key Framework Classes

- `TRFramework`: Main singleton framework instance
- `TRSyncRequest`: Handles credential synchronization with cloud
- `TRDiscoveryRequest`: Manages BLE lock discovery/scanning
- `TRDevice`: Represents a discovered lock with permissions

---

## 2. Initialization Sequence

```
┌─────────────┐
│   App       │
│   Start     │
└──────┬──────┘
       │
       │ 1. Framework Init
       ▼
┌─────────────────────────────────────┐
│ TRFramework.initWithPassword()     │
│   - password: "1234"                │
│   - options: [:]                    │
│   - Returns: Error?                 │
└──────┬──────────────────────────────┘
       │
       │ 2. Check Init Result
       ▼
┌─────────────────────────────────────┐
│ If error == nil:                    │
│   ✓ Framework Ready                 │
│   ✓ Setup notification observers    │
│   ✓ State: DeviceReady             │
│ Else:                               │
│   ✗ State: FailedToInitialize      │
└──────┬──────────────────────────────┘
       │
       │ 3. Get Shared Instance
       ▼
┌─────────────────────────────────────┐
│ TRFramework.shared()                │
│   - Returns: TRFramework?           │
│   - Used for all subsequent ops     │
└─────────────────────────────────────┘
       │
       │ 4. Setup Notification Observer
       ▼
┌─────────────────────────────────────┐
│ NotificationCenter.addObserver(     │
│   name: TRFrameworkAutoSyncEnded    │
│ )                                   │
│   - Handles key sync completion     │
│   - Triggered after registration    │
└─────────────────────────────────────┘
```

### Code Reference

**File**: `Sources/MRTLockReference/LockManagement/VendorManagers/MMKVendorLockManagerOnity.swift`

```swift
// Lines 69-73: Lazy SDK initialization
private lazy var initalizedSDK: Error? = {
    var options = [AnyHashable: Any]()
    return TRFramework.initWithPassword(OnityConstants.kOnityGlobalDevicePin,
                                        options: options)
}()

// Lines 101-143: Start method
override func start() {
    guard !hasStarted else { return }

    let initializedSDKError = initalizedSDK
    var nextState: MHRVendorLockState = .MHRVendorLockStateDeviceFailedToInitialize

    if initalizedSDK == nil { // No error, continue setup
        hasStarted = true
        nextState = .MHRVendorLockStateDeviceReady

        // Setup notification observer for sync completion
        NotificationCenter.default.addObserver(
            forName: NSNotification.Name.TRFrameworkAutoSyncEnded,
            object: nil,
            queue: nil
        ) { [weak self] note in
            // Handle sync completion...
        }
    }

    vendorLockDelegate.vendorLockManager(self,
                                         changedTo: nextState,
                                         withInfo: nil,
                                         error: wrappedError)
}
```

### State Transitions

```
Initial State → [initWithPassword] → Ready / FailedToInitialize
```

---

## 3. Device Registration Sequence

### High-Level Flow

```
┌────────────────────┐
│  Get Device UUID   │
│  from Keychain     │
└─────────┬──────────┘
          │
          │ Device ID: e.g., "A1B2C3D4-..."
          ▼
┌────────────────────────────────────┐
│  Fetch Registration Token          │
│  (GraphQL Query)                   │
│                                    │
│  Query:                            │
│    IOSChinaMobileKey              │
│    DeviceRegistrationToken        │
│                                    │
│  Input:                            │
│    - deviceId: UUID                │
│    - vendors: [.onity]            │
│    - propertyCode: "WASSV"        │
│    - source: .mobile              │
└─────────┬──────────────────────────┘
          │
          │ Token: "eyJ0eXAiOiJKV1Q..."
          ▼
┌────────────────────────────────────┐
│  TRFramework.shared()              │
│    .setAuthorizationCode(          │
│      token,                        │
│      syncUrl: "dkintekey..."       │
│      pinCode: "1234"               │
│    ) { error in                    │
│      // Completion handler         │
│    }                               │
└─────────┬──────────────────────────┘
          │
          │ Async callback
          ▼
┌────────────────────────────────────┐
│  Check Registration Result         │
│                                    │
│  Success (error == nil):           │
│    → State: SuccessfullyRegistered │
│    → Auto-trigger credential sync  │
│                                    │
│  Failure (error != nil):           │
│    → State: FailedRegistration     │
│    → Handle specific errors        │
└────────────────────────────────────┘
```

### Registration Error Handling

```
┌──────────────────────────────────────────┐
│  Registration Error                      │
└──────────┬───────────────────────────────┘
           │
           ├─ TRFrameworkErrorAlreadyAuthorized (0x18)
           │    → Token already used, call unregisterDevice()
           │    → Re-fetch new token and retry
           │
           ├─ TRFrameworkErrorAuthorizationInvalidated (0x19)
           │    → Previous registration invalid, call unregisterDevice()
           │    → Re-fetch new token and retry
           │
           ├─ TRFrameworkErrorSyncActive (0x07)
           │    → Another sync in progress
           │    → Wait and retry
           │
           └─ Other errors (network, server, etc.)
                → Report error to delegate
                → State: FailedRegistration
```

### Code Reference

**File**: `Sources/MRTLockReference/LockManagement/VendorManagers/MMKVendorLockManagerOnity.swift`

```swift
// Lines 240-294: Device registration
override func registerDevice(_ deviceId: Any!,
                             passingUserInfo userInfo: [AnyHashable: Any]! = [:]) {
    super.registerDevice(deviceId, passingUserInfo: userInfo)

    TRFramework.shared()?.setAuthorizationCode(
        handshakeToken,  // From GraphQL token fetch
        syncUrl: OnityConstants.kOnitySyncDnsUrl,
        pinCode: OnityConstants.kOnityGlobalDevicePin
    ) { [weak self] vendorError in
        guard let self,
              let vendorLockDelegate = self.vendorLockDelegate
        else {
            return
        }

        var nextState: MHRVendorLockState = .MHRVendorLockStateDeviceSuccessfullyRegistered

        guard let vendorError = vendorError as? NSError
        else {
            // Successful registration
            isRegistered = true
            vendorLockDelegate.vendorLockManager(self,
                                                 changedTo: nextState,
                                                 withInfo: nil,
                                                 error: nil)
            return
        }

        // Handle registration errors
        nextState = .MHRVendorLockStateDeviceFailedRegistration

        // Special handling for "already authorized" errors
        if vendorError.domain == kTRFrameworkErrorDomain &&
            (vendorError.code == TRFrameworkErrorAlreadyAuthorized.rawValue ||
             vendorError.code == TRFrameworkErrorAuthorizationInvalidated.rawValue) {
            unregisterDevice()
        } else {
            vendorLockDelegate.vendorLockManager(self,
                                                 changedTo: nextState,
                                                 withInfo: nil,
                                                 error: self.wrap(vendorError: vendorError))
        }
    }
}
```

---

## 4. Key Population (Credential Sync) Sequence

After successful registration, the framework automatically syncs credentials:

```
┌────────────────────────────────────┐
│  Registration Complete             │
│  (setAuthorizationCode success)    │
└─────────┬──────────────────────────┘
          │
          │ Auto-triggered by framework
          ▼
┌────────────────────────────────────┐
│  TRFramework Auto-Sync             │
│  (Background Process)              │
│                                    │
│  1. Request sync with server       │
│  2. Download credentials/keys      │
│  3. Store in encrypted DB          │
└─────────┬──────────────────────────┘
          │
          │ Notification posted
          ▼
┌────────────────────────────────────┐
│  NotificationCenter:               │
│    TRFrameworkAutoSyncEnded        │
│                                    │
│  UserInfo:                         │
│    - TRSyncRequest                 │
│    - Triggered from                │
│                                    │
│  Object: NSError? (if failed)      │
└─────────┬──────────────────────────┘
          │
          ▼
┌────────────────────────────────────┐
│  Handle Sync Completion            │
│                                    │
│  Success:                          │
│    → Call listAuthorizedDevices()  │
│    → Parse TRDevice objects        │
│    → Extract confirmation numbers  │
│    → Extract room numbers          │
│    → Extract issued/expiry dates   │
│    → State: ReceivedKeyCard        │
│                                    │
│  Failure:                          │
│    → State: FailedToReceiveKeyCard │
│    → Report error to delegate      │
└────────────────────────────────────┘
```

### Manual Key Sync

Apps can also manually trigger key sync:

```swift
// Create sync request
let request = TRSyncRequest(syncType: .credentials)

// Setup callback
request.syncCompletedCallback = { request, completed, error in
    if completed {
        // Success: Keys downloaded
        self.retrieveKeys()
    } else {
        // Failure: Handle error
    }
}

// Trigger sync
TRFramework.shared()?.requestSync(withServer: request)
```

---

## 5. Complete Registration Flow Diagram

```
┌─────────────────────────────────────────────────────────────────────┐
│                    ONITY DEVICE REGISTRATION                        │
│                        Complete Flow                                 │
└─────────────────────────────────────────────────────────────────────┘

┌─────────────┐
│ App Launch  │
└──────┬──────┘
       │
       ▼
┌──────────────────────────────────────┐
│ 1. FRAMEWORK INITIALIZATION          │
│                                      │
│ TRFramework.initWithPassword("1234") │
│   ↓                                  │
│ TRFramework.shared()                 │
│   ↓                                  │
│ Setup Notification Observers         │
│   ↓                                  │
│ State: DeviceReady ✓                │
└──────┬───────────────────────────────┘
       │
       ▼
┌──────────────────────────────────────┐
│ 2. GET DEVICE UUID                   │
│                                      │
│ MRTKeyManager.deviceUUID()           │
│   → Keychain lookup                  │
│   → Generate if not exists           │
│   → Store in keychain                │
│                                      │
│ Result: "A1B2C3D4-E5F6-..."         │
└──────┬───────────────────────────────┘
       │
       ▼
┌──────────────────────────────────────┐
│ 3. FETCH REGISTRATION TOKEN          │
│    (GraphQL)                         │
│                                      │
│ Query: IOSChinaMobileKey             │
│        DeviceRegistrationToken       │
│                                      │
│ Variables:                           │
│   deviceId: UUID                     │
│   vendors: [ONITY]                  │
│   propertyCode: "WASSV"             │
│   source: MOBILE                    │
│                                      │
│ Response:                            │
│   token: "eyJ0eXAi..."              │
│   vendorName: "Onity"               │
│   issuedAt: timestamp               │
│   expiresAt: timestamp              │
└──────┬───────────────────────────────┘
       │
       ▼
┌──────────────────────────────────────┐
│ 4. REGISTER WITH ONITY               │
│                                      │
│ TRFramework.shared()                 │
│   .setAuthorizationCode(             │
│     token: "eyJ0eXAi...",           │
│     syncUrl: "dkintekey...",        │
│     pinCode: "1234"                 │
│   ) { error in                       │
│     if error == nil {                │
│       → SUCCESS                      │
│     } else {                         │
│       → ERROR HANDLING               │
│     }                                │
│   }                                  │
└──────┬───────────────────────────────┘
       │
       ├─────────────────────┐
       │                     │
       ▼                     ▼
  [Success]           [Error]
       │                     │
       │                     ├─ AlreadyAuthorized
       │                     │    → unregisterDevice()
       │                     │    → Retry with new token
       │                     │
       │                     ├─ AuthorizationInvalidated
       │                     │    → unregisterDevice()
       │                     │    → Retry with new token
       │                     │
       │                     └─ Other errors
       │                          → Report to delegate
       │                          → State: FailedRegistration
       │
       ▼
┌──────────────────────────────────────┐
│ 5. AUTO KEY SYNC (Background)        │
│                                      │
│ Framework automatically triggers:    │
│   → Connect to sync URL              │
│   → Authenticate with token          │
│   → Download key credentials         │
│   → Store in encrypted database      │
│                                      │
│ Duration: 2-5 seconds typically      │
└──────┬───────────────────────────────┘
       │
       ▼
┌──────────────────────────────────────┐
│ 6. SYNC NOTIFICATION                 │
│                                      │
│ NotificationCenter posts:            │
│   TRFrameworkAutoSyncEnded           │
│                                      │
│ Notification object: NSError?        │
│   → nil if success                   │
│   → error object if failed           │
└──────┬───────────────────────────────┘
       │
       ▼
┌──────────────────────────────────────┐
│ 7. RETRIEVE KEYS                     │
│                                      │
│ TRFramework.shared()                 │
│   .listAuthorizedDevices()           │
│                                      │
│ Returns: [TRDevice]                  │
│   Each TRDevice contains:            │
│     - confirmationNumber             │
│     - roomNumber                     │
│     - permissionName                 │
│     - credentialStartDate            │
│     - credentialEndDate              │
│     - systemCode                     │
└──────┬───────────────────────────────┘
       │
       ▼
┌──────────────────────────────────────┐
│ 8. REGISTRATION COMPLETE ✓          │
│                                      │
│ State: SuccessfullyRegistered        │
│ State: ReceivedKeyCard              │
│                                      │
│ Device is now ready to:              │
│   ✓ Scan for locks                   │
│   ✓ Unlock doors                     │
│   ✓ Sync keys on demand              │
└──────────────────────────────────────┘
```

---

## 6. State Machine

```
┌─────────────────────────────────────────────────────────────────────┐
│                    ONITY STATE TRANSITIONS                          │
└─────────────────────────────────────────────────────────────────────┘

       ┌──────────────┐
       │    Start     │
       └──────┬───────┘
              │
              ▼
       ┌──────────────┐
       │ Uninitialized│
       └──────┬───────┘
              │
              │ initWithPassword()
              │
              ├──────────────┐
              │              │
              ▼              ▼
       [Success]        [Failure]
              │              │
              ▼              ▼
       ┌──────────────┐   ┌─────────────────────┐
       │ Device Ready │   │ FailedToInitialize  │
       └──────┬───────┘   └─────────────────────┘
              │
              │ registerDevice()
              │
              ├──────────────┐
              │              │
              ▼              ▼
       [Success]        [Failure]
              │              │
              ▼              ▼
       ┌──────────────┐   ┌─────────────────────┐
       │ Registered   │   │ FailedRegistration  │
       └──────┬───────┘   └─────────────────────┘
              │
              │ Auto sync triggered
              │
              ├──────────────┐
              │              │
              ▼              ▼
       [Success]        [Failure]
              │              │
              ▼              ▼
       ┌──────────────┐   ┌─────────────────────┐
       │ ReceivedKeys │   │ FailedToReceiveKeys │
       └──────┬───────┘   └─────────────────────┘
              │
              │ Ready for operations
              │
              ▼
       ┌──────────────┐
       │ Operational  │
       │              │
       │ Can:         │
       │  - Scan      │
       │  - Unlock    │
       │  - Sync      │
       └──────────────┘
```

---

## 7. Error Codes Reference

### Common Registration Errors

| Error Code | Error Name | Meaning | Recovery |
|------------|------------|---------|----------|
| 0x02 | TRFrameworkErrorInvalidAuthCode | Authorization code format invalid | Fetch new token |
| 0x07 | TRFrameworkErrorSyncActive | Another sync in progress | Wait and retry |
| 0x09 | TRFrameworkErrorSyncFailure | Network failure during sync | Check connectivity, retry |
| 0x18 | TRFrameworkErrorAlreadyAuthorized | Token already used on this device | Unregister, fetch new token |
| 0x19 | TRFrameworkErrorAuthorizationInvalidated | Previous registration invalid | Unregister, fetch new token |
| 0x0D | TRFrameworkErrorInsufficientKeychainPermissions | Cannot access keychain | Check app permissions |

### Translation to Common Errors

**File**: `Sources/MRTLockReference/LockManagement/VendorManagers/MMKVendorLockManagerOnity.swift:615-665`

```swift
func translateFromVendorError(vendorCode: Int) -> MMKDigitalKeyOperationErrorCode {
    switch vendorCode {
    case TRFrameworkErrorInvalidAuthCode.rawValue,
         TRFrameworkErrorAlreadyAuthorized.rawValue,
         TRFrameworkErrorAuthorizationInvalidated.rawValue:
        return .FailedToRegisterWithKeyServer

    case TRFrameworkErrorSyncFailure.rawValue:
        return .FailedToPopulateKeys

    case TRFrameworkErrorBluetoothUnavailable.rawValue:
        return .BluetoothUnavailable

    // ... more mappings
    }
}
```

---

## 8. Implementation Recommendations

### For MobileKeyPluginOnity

1. **Initialization**:
   - Call `TRFramework.initWithPassword()` in `initialize()` method
   - Store init error for later inspection
   - Use lazy initialization pattern to ensure it only runs once

2. **Device ID Management**:
   - Generate/retrieve device UUID on first init
   - Store in keychain for persistence
   - Expose via `deviceIdentifier` property

3. **Registration**:
   - Accept `token` parameter in `registerDevice(token:)` method
   - Call `setAuthorizationCode()` with token, sync URL, and PIN
   - Handle async callback with proper error translation
   - Update `_isRegistered` state on success

4. **Token Service Integration**:
   - Use `DeviceRegistrationTokenService` to fetch tokens
   - Call `fetchRegistrationToken(propertyCode:)` before registration
   - Pass device UUID and vendor ID to token service

5. **Key Sync**:
   - Observe `TRFrameworkAutoSyncEnded` notification
   - Parse notification for sync completion status
   - Call `listAuthorizedDevices()` on success
   - Convert `TRDevice` objects to `MobileKey` models

6. **Error Handling**:
   - Wrap TRFramework errors with `translateError()`
   - Handle "already authorized" by calling unregister first
   - Retry registration with new token if needed

7. **Threading**:
   - TRFramework initialization must be on main thread
   - All other operations can be called from actor context
   - Notification callbacks may be on any thread

---

## 9. Testing Considerations

### Unit Tests

- Mock `TRFramework` interactions
- Test error code translations
- Verify state transitions
- Test notification handling

### Integration Tests

- Use development environment (`dkintekey.keytest.net`)
- Test with property code `WASSV` (Courtyard Silver Spring Downtown)
- Verify token fetch and registration flow
- Test key sync and retrieval

### Edge Cases to Test

1. **Token expiration**: Token expires before registration
2. **Already registered**: Attempt to register twice with same token
3. **Invalid token format**: Malformed JWT token
4. **Network failure**: Server unreachable during registration
5. **Concurrent sync**: Multiple sync requests at once
6. **Keychain locked**: Device locked, keychain unavailable

---

## 10. Dependencies and Constants

### Required Constants

```swift
enum OnityConstants {
    static let kOnityGlobalDevicePin = "1234"

    #if PROD
    static let kOnitySyncDnsUrl = "key.directkey.net"
    #else
    static let kOnitySyncDnsUrl = "dkintekey.keytest.net"
    #endif

    static let generationDateKey = "KeyGenerationDate"
    static let expirationDateKey = "KeyExpirationDate"
    static let confirmationNumberKey = "ConfirmationNumber"
    static let notificationSyncKey = "TRSyncNotificationKeySyncRequest"
}
```

### Required Imports

```swift
import Foundation
import TRFramework  // Onity SDK
```

### Info.plist Requirements

```xml
<key>NSBluetoothAlwaysUsageDescription</key>
<string>MobileKey uses Bluetooth to communicate with hotel door locks</string>

<key>NSLocationWhenInUseUsageDescription</key>
<string>MobileKey uses location to improve lock discovery</string>
```

---

## 11. Sequence Timing

Typical timing for operations:

| Operation | Expected Duration | Notes |
|-----------|-------------------|-------|
| Framework init | 50-200ms | Synchronous, main thread |
| Device UUID generation | 10-50ms | First time only |
| Token fetch (GraphQL) | 500-2000ms | Network dependent |
| Registration | 1000-3000ms | Network dependent |
| Auto key sync | 2000-5000ms | Happens automatically |
| Manual key sync | 2000-5000ms | On-demand |

### User Experience Recommendations

- Show loading indicator during registration (3-8 seconds total)
- Cache device UUID to avoid regeneration
- Implement retry logic with exponential backoff
- Provide clear error messages for common failures

---

## 12. Security Considerations

1. **Token Handling**:
   - Tokens are JWTs with expiration
   - Do not store tokens long-term
   - Fetch fresh token for each registration

2. **Encrypted Storage**:
   - TRFramework uses SQLCipher for key storage
   - Keychain used for device UUID
   - Global PIN is hardcoded (not configurable)

3. **Network Security**:
   - All sync requests use HTTPS
   - Certificate pinning recommended
   - Token sent as authorization header

---

## Conclusion

The Onity device registration flow requires careful orchestration of initialization, token fetching, registration, and key synchronization. The key insight is that **registration is not complete until the auto-sync notification fires** - at that point, keys are available and the device is fully operational.

When implementing `MobileKeyPluginOnity`, follow these core principles:

1. ✅ Initialize framework exactly once per app session
2. ✅ Fetch token before every registration attempt
3. ✅ Handle "already authorized" errors by unregistering first
4. ✅ Observe auto-sync notifications for completion
5. ✅ Translate all TRFramework errors to common error codes
6. ✅ Maintain proper state transitions throughout the flow

This document should be updated as the implementation progresses and new edge cases are discovered.
