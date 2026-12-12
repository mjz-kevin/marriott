# iOS ↔ Android Mobile Key Implementation Mapping

## Document Purpose

This document maps the Android mobile key opt-in functionality (analyzed in `ANDROID_MOBILE_KEY_OPT_IN_FLOW.md`) to the iOS `MarriottMobileKey` module implementation. It identifies:
- What's already implemented in iOS
- What's missing or incomplete
- Differences in architecture/approach
- Recommendations for completing iOS implementation

**Important Context**:
- **iOS app is China-only**: Any Android logic specific to US/Canada markets is not applicable
- **No feature flags needed**: iOS is an initial build with single-mode functionality; feature flag system not required

---

## Table of Contents

1. [Architecture Comparison](#architecture-comparison)
2. [Eligibility Checks Mapping](#eligibility-checks-mapping)
3. [Device Setup Requirements Mapping](#device-setup-requirements-mapping)
4. [UI Components Mapping](#ui-components-mapping)
5. [ViewModels & State Management](#viewmodels--state-management)
6. [Service Layer Mapping](#service-layer-mapping)
7. [Data Models Mapping](#data-models-mapping)
8. [Implementation Status Matrix](#implementation-status-matrix)
9. [Critical Gaps](#critical-gaps)
10. [Architectural Differences](#architectural-differences)

---

## Architecture Comparison

### Android Architecture

```
CheckInFragment
    ↓
CheckInViewModel
    ↓
CheckInPageOneNestedViewModel
    ├─ buildCheckInMobileKeyItem()
    ├─ CheckInMobileKeyItem (data model with UI state)
    └─ CheckInUtils.MobileKey (eligibility checks)
    ↓
MobileKeyDeviceSetupFragment
    ↓
MobileKeyDeviceSetupViewModel
    └─ MobileKeyDeviceSetupState (setup requirements state)
    ↓
MobileKeyRepository (in app module)
    ↓
KeyManager (in lockframework module)
    └─ Vendor Managers (Onity, Ving, Saflok)
```

### iOS Architecture

```
[External CheckIn Module - not in this repo]
    ↓
MarriottMobileKey Module
    ├─ MobileKeyModule (main coordinator)
    ├─ MobileKeyEnvironment (observable state)
    │   ├─ SystemRequirement checks
    │   ├─ Plugin management
    │   └─ BluetoothStateManager
    │
    ├─ Views
    │   ├─ MobileKeyOptInView/Card (opt-in UI)
    │   ├─ MobileKeySetupView (setup sheet)
    │   └─ System requirement sheets
    │
    ├─ MobileKeyAvailability (eligibility model)
    ├─ MobileKeyService (GraphQL integration)
    │
    └─ Vendor Plugins (protocol-based)
        ├─ MobileKeyPluginOnity (90% complete)
        ├─ MobileKeyPluginVing (30% complete)
        └─ MobileKeyPluginSaflok (missing)
```

**Key Architectural Difference**:
- **Android**: Nested ViewModels pattern - `CheckInViewModel` → `CheckInPageOneNestedViewModel`
- **iOS**: Plugin-based module - External CheckIn module integrates with `MobileKeyModule` as a dependency

---

## Eligibility Checks Mapping

### Android: CheckInUtils.MobileKey

| Android Method | iOS Equivalent | Status | Location |
|----------------|----------------|--------|----------|
| `isDeviceAndPropertyMobileKeyEligible()` | `MobileKeyAvailability.determineOptInState()` | ✅ Implemented | `Models/MobileKeyAvailability.swift:81-95` |
| `isMobileKeyDeviceSetupComplete()` | `MobileKeyEnvironment.hasAllRequirements` | ✅ Implemented | `MobileKeyEnvironment.swift:141-147` |
| `isMFARequiredForMobileKey()` | N/A | N/A | Not applicable - Android uses feature flags for conditional MFA; iOS China app has fixed MFA requirement |

### iOS Implementation Details

**MobileKeyAvailability.swift** (lines 81-95):
```swift
func determineOptInState() -> MobileKeyOptInState {
    guard isAvailableAtProperty else { return .unavailable }

    if isFlagged {
        return .flagged(message: flaggedMessage)
    }

    if hasRequested {
        return .requested
    }

    return .available(isOptedIn: isOptedIn)
}
```

**MobileKeyEnvironment.swift** (lines 141-147):
```swift
var hasAllRequirements: Bool {
    bluetoothState.bluetoothState == .poweredOn &&
    bluetoothState.authorizationStatus == .allowedAlways &&
    hasPasscode &&
    hasTwoFactorAuth
}
```

**✅ What Works**:
- Property eligibility check (isAvailableAtProperty)
- Fraud flag check (isFlagged)
- Prior request check (hasRequested)
- Bluetooth state monitoring
- Passcode detection
- 2FA detection

**🔴 Missing**:
- Property exclusion list check (Onity exclusion list) - if needed for China properties

**Note**: Device Bluetooth hardware check not needed - all iOS devices have Bluetooth capability

---

## Device Setup Requirements Mapping

| Requirement | Android Check | iOS Equivalent | Status | Notes |
|-------------|---------------|----------------|--------|-------|
| **Bluetooth Enabled** | `DeviceUtils.isBluetoothEnabled()` | `MobileKeyEnvironment.bluetoothState.bluetoothState == .poweredOn` | ✅ Complete | iOS: `BluetoothStateManager` monitors `CBCentralManager` |
| **Bluetooth Permissions** | `DeviceUtils.hasPermissions(mobileKeyPermissions)` | `MobileKeyEnvironment.bluetoothState.authorizationStatus == .allowedAlways` | ✅ Complete | iOS: `CBManagerAuthorization` enum |
| **Device Passcode** | `DeviceUtils.isDeviceSecure()` | `MobileKeyEnvironment.hasPasscode` (via `LAContext`) | ✅ Complete | iOS: Uses `LocalAuthentication` framework |
| **Two-Factor Auth** | `userInfo.mfaOptIn` | `MobileKeyEnvironment.hasTwoFactorAuth` | ⚠️ Stub | iOS: Currently returns `true` - needs backend integration to check actual user MFA status |

### iOS Implementation Details

**MobileKeyEnvironment.swift** (lines 103-137):

```swift
// Lines 103-115: Bluetooth Monitoring
@ObservationIgnored private var bluetoothStateManager = BluetoothStateManager()
var bluetoothState: BluetoothStateManager.BluetoothStateInfo {
    bluetoothStateManager.stateInfo
}

// Lines 117-130: Passcode Check
var hasPasscode: Bool {
    let context = LAContext()
    var error: NSError?
    return context.canEvaluatePolicy(.deviceOwnerAuthentication, error: &error)
}

// Lines 132-135: 2FA Check (STUB)
var hasTwoFactorAuth: Bool {
    // TODO: Integrate with actual 2FA status from backend UserInfo
    // For China users, check if MFA/2FA is enabled on their account
    return true
}
```

**BluetoothStateManager** (reference implementation in iOS common libraries):
```swift
class BluetoothStateManager: NSObject, ObservableObject {
    private var centralManager: CBCentralManager?

    var stateInfo: BluetoothStateInfo {
        BluetoothStateInfo(
            bluetoothState: centralManager?.state ?? .unknown,
            authorizationStatus: CBCentralManager.authorization
        )
    }
}
```

**✅ What Works**:
- Real-time Bluetooth state monitoring via CoreBluetooth
- Bluetooth permission status detection
- Device passcode/biometric check via LocalAuthentication

**🔴 Missing**:
- 2FA status from backend (UserInfoModel integration) - needs to check actual user MFA enrollment status

---

## UI Components Mapping

### Opt-In Card

| Android Component | iOS Equivalent | Status | Location |
|-------------------|----------------|--------|----------|
| **CheckInMobileKeyItem** (data model) | `MobileKeyOptInState` enum | ✅ Implemented | `Views/RequestKey/MobileKeyOptInCard.swift:16-22` |
| Mobile key toggle with label | `MobileKeyOptInCard.available` case | ✅ Implemented | `MobileKeyOptInCard.swift:40-66` |
| "Setup required" warning | `MobileKeyOptInCard.setupIncomplete` case | ✅ Implemented | `MobileKeyOptInCard.swift:68-90` |
| "Front desk required" message | `MobileKeyOptInCard.flagged` case | ✅ Implemented | `MobileKeyOptInCard.swift:92-114` |
| "Already requested" state | `MobileKeyOptInCard.requested` case | ✅ Implemented | `MobileKeyOptInCard.swift:126-148` |
| "How it works" link | `HowMobileKeyWorks` component | ✅ Implemented | `Views/RequestKey/MobileKeyOptInCard.swift:150-161` |

### Device Setup Sheet

| Android Component | iOS Equivalent | Status | Location |
|-------------------|----------------|--------|----------|
| **MobileKeyDeviceSetupFragment** | `MobileKeySetupView` | ✅ Implemented | `Views/RequestKey/MobileKeySetupView.swift` |
| Bluetooth permission card | `SystemRequirement.bluetoothPermission` | ✅ Implemented | `MobileKeySetupView.swift:95-107` |
| Turn on Bluetooth card | `SystemRequirement.bluetoothDisabled` | ✅ Implemented | `MobileKeySetupView.swift:109-121` |
| Device passcode card | `SystemRequirement.passcodeRequired` | ✅ Implemented | `MobileKeySetupView.swift:123-135` |
| Two-factor auth card | `SystemRequirement.twoFactorAuthRecommended` | ✅ Implemented | `MobileKeySetupView.swift:137-149` |
| "Done" button (when complete) | Success state with dismiss button | ✅ Implemented | `MobileKeySetupView.swift:73-93` |

### System Requirement Detail Sheets

| Android Component | iOS Equivalent | Status | Location |
|-------------------|----------------|--------|----------|
| Bluetooth rationale dialog | `BluetoothRequiredSheet` | ✅ Implemented | `Views/RequestKey/BluetoothRequiredSheet.swift` |
| Passcode rationale | `PasscodeRequiredSheet` | ✅ Implemented | `Views/RequestKey/PasscodeRequiredSheet.swift` |
| Generic requirement sheet | `SystemRequirementSheet` | ✅ Implemented | `Views/RequestKey/SystemRequirementSheet.swift` |

**✅ All UI Components Implemented**:
- iOS has complete UI parity with Android for opt-in and setup flows
- All 4 opt-in states supported: available, setupIncomplete, flagged, requested
- Setup sheet with dynamic requirement cards
- Detail sheets for each requirement type

---

## ViewModels & State Management

### Android ViewModels

| Android ViewModel | iOS Equivalent | Status | Notes |
|-------------------|----------------|--------|-------|
| **CheckInViewModel** | N/A (in external CheckIn module) | N/A | iOS: CheckIn module would have equivalent |
| **CheckInPageOneNestedViewModel** | N/A (in external CheckIn module) | N/A | iOS: Would create `MobileKeyAvailability` model |
| `buildCheckInMobileKeyItem()` | `MobileKeyAvailability.determineOptInState()` | ✅ Implemented | iOS: SwiftUI pattern with computed state |
| **MobileKeyDeviceSetupViewModel** | `MobileKeyEnvironment` (system requirement logic) | ✅ Implemented | iOS: Observable environment object |
| `updateLatestSetupState()` | `MobileKeyEnvironment.priorityRequirement` | ✅ Implemented | iOS: Computed property with priority order |

### iOS State Management Pattern

**iOS uses SwiftUI @Observable pattern instead of Android's ViewModel pattern**:

```swift
// MobileKeyEnvironment.swift (lines 141-153)
var hasAllRequirements: Bool {
    bluetoothState.bluetoothState == .poweredOn &&
    bluetoothState.authorizationStatus == .allowedAlways &&
    hasPasscode &&
    hasTwoFactorAuth
}

var priorityRequirement: SystemRequirement? {
    if bluetoothState.authorizationStatus != .allowedAlways {
        return .bluetoothPermission
    }
    if bluetoothState.bluetoothState != .poweredOn {
        return .bluetoothDisabled
    }
    if !hasPasscode {
        return .passcodeRequired
    }
    if !hasTwoFactorAuth {
        return .twoFactorAuthRecommended
    }
    return nil
}
```

**Architectural Difference**:
- **Android**: ViewModel holds mutable state, emits state updates via StateFlow/LiveData
- **iOS**: Environment is @Observable, SwiftUI views automatically react to state changes

**✅ Equivalent Functionality**:
- Both track system requirements dynamically
- Both determine priority order (Bluetooth permission → Bluetooth enabled → Passcode → 2FA)
- Both provide computed "all requirements met" state

---

## Service Layer Mapping

### Android Services

| Android Service | iOS Equivalent | Status | Notes |
|-----------------|----------------|--------|-------|
| **MobileKeyRepository** | `MobileKeyService` protocol | ⚠️ Partial | iOS: Protocol defined, implementation partial |
| `provisionMobileKeyIfNeeded()` | ❌ Missing | 🔴 Not Implemented | iOS: No equivalent orchestration method |
| `registerDevice()` | `MobileKeyService.fetchRegistrationToken()` | ✅ Implemented | iOS: Token fetch only, registration in plugin |
| `downloadKeys()` | `MobileKeyPlugin.syncKeys()` | ✅ Implemented | iOS: In plugin, not service |
| `unlockDoor()` | `MobileKeyPlugin.unlock()` | ✅ Implemented | iOS: In plugin, not service |
| Backend reporting methods | `MobileKeyService` mutations | 🔴 TODOs | iOS: Stubs with TODO comments |

### iOS Service Implementation

**MobileKeyService.swift** (lines 11-30):

```swift
protocol MobileKeyService: Sendable {
    func fetchRegistrationToken(
        propertyCode: String,
        vendor: DigitalKeyVendorType
    ) async throws -> String

    func confirmDeviceRegistration(
        // TODO: Define proper input parameters
    ) async throws -> Bool

    func createDigitalKey(
        // TODO: Define proper input parameters
    ) async throws -> Bool

    func updateDigitalKeyDownload(
        // TODO: Define proper input parameters
    ) async throws -> Bool

    func updateDigitalKeyUsed(
        // TODO: Define proper input parameters
    ) async throws -> Bool
}
```

**UXLMobileKeyService Implementation** (lines 66-90):

```swift
// ✅ IMPLEMENTED
func fetchRegistrationToken(
    propertyCode: String,
    vendor: DigitalKeyVendorType
) async throws -> String {
    let query = IOSChinaMobileKeyDeviceRegistrationTokenQuery(
        deviceId: credentialManager.deviceId,
        vendors: [vendor],
        propertyCode: propertyCode.graphQLID,
        source: .mobile
    )

    let result = try await fetcher.fetch(query: query)
    return result.data?.hotelOpsDeviceRegistrationToken?.token ?? ""
}

// 🔴 TODO
func confirmDeviceRegistration() async throws -> Bool {
    // TODO: Implement confirmDeviceRegistration mutation
    // Challenge: Nested input types require complex GraphQL setup
    throw MobileKeyError.notImplemented
}
```

**✅ What Works**:
- Token fetching for device registration (GraphQL query)
- Plugin-based operations (sync, unlock) via vendor plugins

**🔴 Missing**:
- `confirmDeviceRegistration()` mutation (complex nested input structure)
- `createDigitalKey()` mutation
- `updateDigitalKeyDownload()` mutation
- `updateDigitalKeyUsed()` mutation
- Orchestration method like Android's `provisionMobileKeyIfNeeded()`

---

## Data Models Mapping

### Trip/Reservation Data

| Android Model | iOS Equivalent | Status | Notes |
|---------------|----------------|--------|-------|
| **TripDetailsModel** | N/A (in external module) | N/A | iOS: CheckIn module would provide this |
| `mobileKeySupported: Boolean` | `MobileKeyAvailability.isAvailableAtProperty` | ✅ Implemented | iOS: Field in MobileKeyAvailability model |
| `roomDetails.mobileKeyStatus` | `MobileKeyAvailability.hasRequested` | ✅ Implemented | iOS: Boolean flag |
| `roomDetails.lockVendor` | Plugin selection in `MobileKeyEnvironment` | ✅ Implemented | iOS: Environment determines vendor |
| `isUserFraudRisk` | `MobileKeyAvailability.isFlagged` | ✅ Implemented | iOS: Boolean with message |

### Mobile Key Models

| Android Model | iOS Equivalent | Status | Location |
|---------------|----------------|--------|----------|
| **RoomKey** (in KeyManager) | `MobileKey` | ✅ Implemented | `Models/MobileKey.swift` |
| `id`, `confirmationNumber`, `roomNumber` | ✅ All fields present | ✅ Implemented | `MobileKey.swift:12-24` |
| `vendor`, `dateIssued`, `expirationDate` | ✅ All fields present | ✅ Implemented | `MobileKey.swift:12-24` |
| `propertyCode` | ✅ Present | ✅ Implemented | `MobileKey.swift:19` |

### UI State Models

| Android Model | iOS Equivalent | Status | Location |
|---------------|----------------|--------|----------|
| **CheckInMobileKeyItem** | `MobileKeyOptInState` | ✅ Implemented | `MobileKeyOptInCard.swift:16-22` |
| `isToggleVisible`, `isToggleEnabled` | Handled by enum cases | ✅ Implemented | State determines visibility/interaction |
| `toggleState` | `.available(isOptedIn: Bool)` | ✅ Implemented | Associated value in enum |
| **MessageInlineState** enum | Enum cases in `MobileKeyOptInState` | ✅ Implemented | `.setupIncomplete`, `.flagged`, `.requested` |

### Setup State Models

| Android Model | iOS Equivalent | Status | Notes |
|---------------|----------------|--------|-------|
| **MobileKeyDeviceSetupState** | `MobileKeyEnvironment` properties | ✅ Implemented | iOS: Properties on environment object |
| `isBluetoothTurnedOn` | `bluetoothState.bluetoothState == .poweredOn` | ✅ Implemented | |
| `isBluetoothPermissionsComplete` | `bluetoothState.authorizationStatus == .allowedAlways` | ✅ Implemented | |
| `isDevicePasscodeSet` | `hasPasscode` | ✅ Implemented | |
| `isMFAEnabled` | `hasTwoFactorAuth` | ⚠️ Stub | Returns `true`, needs backend |
| `isDoneSectionVisible` | Computed from `hasAllRequirements` | ✅ Implemented | |

**✅ Model Parity**:
- iOS has equivalent data models for all Android state
- iOS uses SwiftUI enum patterns instead of data classes with boolean flags
- iOS computed properties replace Android's explicit state updates

---

## Feature Flags - Not Applicable for iOS

**Android Implementation**:
- Android uses feature flags (`MFA_MOBILE_KEY_PROMPT`, `MFA_USA_AND_CANADA_ONLY_FEATURE`) to conditionally enable MFA requirements
- Property exclusion lists managed via remote config

**iOS Implementation**:
- **Not needed for initial build**: iOS China app has fixed behavior without configurable modes
- **MFA Requirement**: Fixed business rule - check if user has MFA enabled (from backend UserInfo)
- **Property Exclusion**: If needed for specific China properties, can be hard-coded or fetched from backend property details

**Note**: If future requirements demand dynamic configuration, feature flags can be added at that time. Current implementation assumes consistent behavior for all China users.

---

## Implementation Status Matrix

### Core Functionality

| Feature | Android Status | iOS Status | Gap Analysis |
|---------|----------------|------------|--------------|
| **Property Eligibility Check** | ✅ Complete | ✅ Complete | None |
| **Device Hardware Check** | ✅ Complete | ✅ Complete | iOS: All iOS devices have Bluetooth - explicit check not needed |
| **Property Exclusion List** | ✅ Complete | ⚠️ If Needed | iOS: Can be implemented if China properties need exclusion |
| **Bluetooth State Monitoring** | ✅ Complete | ✅ Complete | None |
| **Bluetooth Permission Check** | ✅ Complete | ✅ Complete | None |
| **Device Passcode Check** | ✅ Complete | ✅ Complete | None |
| **2FA Status Check** | ✅ Complete | ⚠️ Stub | iOS: Returns hardcoded `true` - needs backend UserInfo integration |
| **Fraud Risk Check** | ✅ Complete | ✅ Complete | None |
| **Prior Request Check** | ✅ Complete | ✅ Complete | None |

### UI Components

| Component | Android Status | iOS Status | Gap Analysis |
|-----------|----------------|------------|--------------|
| **Opt-In Card - Available** | ✅ Complete | ✅ Complete | None |
| **Opt-In Card - Setup Incomplete** | ✅ Complete | ✅ Complete | None |
| **Opt-In Card - Flagged** | ✅ Complete | ✅ Complete | None |
| **Opt-In Card - Already Requested** | ✅ Complete | ✅ Complete | None |
| **Device Setup Sheet** | ✅ Complete | ✅ Complete | None |
| **Requirement Detail Sheets** | ✅ Complete | ✅ Complete | None |
| **How It Works Sheet** | ✅ Complete | ✅ Complete | None |

### Services

| Service | Android Status | iOS Status | Gap Analysis |
|---------|----------------|------------|--------------|
| **Token Fetch** | ✅ Complete | ✅ Complete | None |
| **Device Registration** | ✅ Complete | ⚠️ Partial | iOS: In plugin, token-based registration works |
| **Registration Confirmation** | ✅ Complete | 🔴 Missing | iOS: TODO in service |
| **Key Creation Request** | ✅ Complete | 🔴 Missing | iOS: TODO in service |
| **Download Reporting** | ✅ Complete | 🔴 Missing | iOS: TODO in service |
| **Usage Reporting** | ✅ Complete | 🔴 Missing | iOS: TODO in service |
| **Key Sync** | ✅ Complete | ✅ Complete | None (in plugin) |
| **Unlock** | ✅ Complete | ✅ Complete | None (in plugin) |

### Vendor Plugins

| Vendor | Android Status | iOS Status | Gap Analysis |
|--------|----------------|------------|--------------|
| **Onity** | ✅ Complete | ✅ 90% Complete | iOS: Missing `getKeys()`, `hasKey()` |
| **Ving** | ✅ Complete | ⚠️ 30% Complete | iOS: Initialization only, missing sync/unlock |
| **Saflok** | ✅ Complete | 🔴 Missing | iOS: No implementation |

---

## Critical Gaps

### 1. Backend Service Mutations (HIGH PRIORITY)

**Missing in iOS**:
- `confirmDeviceRegistration()` - Called after successful device registration with vendor
- `createDigitalKey()` - Called during check-in to request key creation
- `updateDigitalKeyDownload()` - Reports successful/failed key download
- `updateDigitalKeyUsed()` - Reports successful/failed unlock attempts

**Why Critical**:
- Backend needs confirmation that device is registered
- Backend needs to know when to trigger front desk key assignment flow
- Analytics and diagnostics depend on download/usage reporting

**Blocking Issue**:
- GraphQL mutations require complex nested input types
- Apollo codegen generates complex structures that are hard to construct
- See `MobileKeyService.swift:76-90` for TODO comments

**Recommendation**:
- Review generated GraphQL types in `Sources/MarriottMobileKey/GraphQL/`
- Build input structures for mutations
- Implement each mutation method in `UXLMobileKeyService`

---

### 2. 2FA Status from Backend (HIGH PRIORITY)

**Current State**:
- `MobileKeyEnvironment.hasTwoFactorAuth` returns hardcoded `true`
- No integration with UserInfo model to check actual MFA status

**Missing**:
- UserInfo model integration
- Backend API to fetch user's actual MFA enrollment status
- Real-time MFA status updates

**Why Important**:
- MFA requirement is a security feature for mobile key access
- Should reflect actual user MFA enrollment, not assume all users have it

**Recommendation**:
- Add `UserInfoService` protocol to `MobileKeyModuleConfiguration`
- Fetch user's MFA enrollment status from backend UserInfo
- Update `hasTwoFactorAuth` computed property to return actual status
- For China users, check if MFA/2FA is enabled on their account

---

### 3. Property Exclusion List (LOW PRIORITY - If Needed)

**Current State**:
- iOS has no exclusion list check
- `MobileKeyAvailability.isAvailableAtProperty` only checks if property supports mobile key
- Android maintains exclusion list for problematic properties

**Applicability for China**:
- Only needed if specific China properties need to be excluded from mobile key
- May not be necessary for initial rollout if all China properties are compatible

**Recommendation** (if needed):
- Maintain exclusion list in backend property details response
- Or hard-code list of excluded property codes if small number
- Check property code against exclusion list in `MobileKeyAvailability`
- Defer implementation until specific exclusion need arises

---

### 4. Ving Plugin Completion (MEDIUM PRIORITY)

**Current State**:
- Ving plugin has initialization only (~30% complete)
- Missing: key sync, key retrieval, scanning, unlock

**Impact**:
- Cannot test Ving properties
- Onity-only support limits rollout

**Recommendation**:
- Refer to `MRTLockReference/VendorManagers/MMKVendorLockManagerVing.swift`
- Implement async/await wrappers around Ving SDK delegate callbacks
- Mirror Onity plugin structure

---

### 5. Saflok Plugin Implementation (LOW PRIORITY)

**Current State**:
- No Saflok plugin exists
- Saflok is the most complex vendor (5 delegate registrations)

**Impact**:
- Cannot support Saflok properties
- Limits property coverage

**Recommendation**:
- Defer until Onity and Ving are stable
- Refer to `MRTLockReference/VendorManagers/MMKVendorLockManagerSaflok.swift`
- Plan for extended development time due to complexity

---

## Architectural Differences

### 1. ViewModel vs. Environment Pattern

**Android**: ViewModel + StateFlow
```kotlin
class CheckInPageOneNestedViewModel {
    private val _state = MutableStateFlow<State>(State.Initial)
    val state: StateFlow<State> = _state.asStateFlow()

    fun buildCheckInMobileKeyItem() {
        // Compute state, emit via _state.value = ...
    }
}
```

**iOS**: @Observable Environment
```swift
@Observable
class MobileKeyEnvironment {
    var bluetoothState: BluetoothStateInfo
    var hasPasscode: Bool { /* computed */ }

    // SwiftUI views automatically react to changes
}
```

**Implication**: iOS uses reactive property observation instead of explicit state emissions

---

### 2. Nested ViewModels vs. Module Dependency

**Android**: Check-in owns nested mobile key ViewModel
```kotlin
CheckInViewModel
    ├─ CheckInPageOneNestedViewModel (nested)
        ├─ Builds CheckInMobileKeyItem
        └─ Interacts with MobileKeyRepository
```

**iOS**: Check-in module depends on MobileKeyModule
```swift
CheckInModule (external)
    ├─ Imports MarriottMobileKey
    ├─ Creates MobileKeyAvailability model
    └─ Embeds MobileKeyOptInView
```

**Implication**: iOS has cleaner separation - mobile key is a fully independent module

---

### 3. Service Layer Responsibility

**Android**: MobileKeyRepository handles orchestration
- Registration
- Binding
- Key download
- Unlock
- All backend reporting

**iOS**: Split responsibility
- MobileKeyService: Backend communication (GraphQL)
- MobileKeyPlugin: Vendor SDK operations
- MobileKeyEnvironment: System requirement checks
- External module: Orchestration (check-in flow)

**Implication**: iOS distributes responsibility, Android centralizes in repository

---

### 4. State Management Location

**Android**: State in ViewModel
```kotlin
data class MobileKeyDeviceSetupState(
    val isBluetoothTurnedOn: Boolean,
    val isDevicePasscodeSet: Boolean,
    // ... explicit fields
)
```

**iOS**: State in Environment
```swift
@Observable
class MobileKeyEnvironment {
    var bluetoothState: BluetoothStateInfo  // Live from manager
    var hasPasscode: Bool { /* computed */ }  // Computed property
}
```

**Implication**: iOS uses reactive live data, Android uses snapshot state objects

---

## Recommendations for Completing iOS Implementation

### Phase 1: Complete Backend Service Integration (HIGH)

1. **Implement GraphQL Mutations**:
   - `confirmDeviceRegistration()`
   - `createDigitalKey()`
   - `updateDigitalKeyDownload()`
   - `updateDigitalKeyUsed()`

2. **Build Input Structures**:
   - Review generated GraphQL types
   - Create helper methods to build nested input objects
   - Test mutations in isolation

**Files to Modify**:
- `Services/MobileKeyService.swift` (remove TODOs)
- `Services/UXLMobileKeyService.swift` (implement methods)

---

### Phase 2: Integrate Real 2FA Status (HIGH)

1. **Add UserInfoService Protocol**:
```swift
protocol UserInfoService: Sendable {
    func getMFAStatus() async throws -> Bool
}
```

2. **Update MobileKeyModuleConfiguration**:
```swift
struct MobileKeyModuleConfiguration {
    let userInfoService: UserInfoService
    // ... existing fields
}
```

3. **Update MobileKeyEnvironment**:
```swift
var hasTwoFactorAuth: Bool {
    get async {
        // Fetch actual user MFA enrollment status from backend
        try? await userInfoService.getMFAStatus() ?? false
    }
}
```

**Files to Modify**:
- `MobileKeyModule.swift` (add UserInfoService to configuration)
- `MobileKeyEnvironment.swift` (update hasTwoFactorAuth)

---

### Phase 3: Complete Ving Plugin (MEDIUM)

1. **Implement Key Sync**:
   - Refer to `MMKVendorLockManagerVing.swift:populateKeys()`
   - Use `MobileKeysManager.updateEndpoint()` with async/await

2. **Implement Scanning**:
   - Set up `MobileKeysReaderDelegate`
   - Convert delegate callbacks to AsyncStream
   - Filter by RSSI

3. **Implement Unlock**:
   - Use `MobileKeysReader.openReader()`
   - Handle success/failure callbacks

**Files to Modify**:
- `Vendors/MobileKeyPluginVing.swift`

---

### Phase 4: Implement Property Exclusion Check (LOW - If Needed)

**Note**: Only implement if specific China properties need to be excluded from mobile key.

1. **Determine Exclusion Strategy**:
   - Option A: Hard-code exclusion list if small number of properties
   - Option B: Fetch from backend property details
   - Option C: Add to remote config (only if feature flags added later)

2. **Update MobileKeyAvailability Check**:
```swift
func isAvailableAtProperty(propertyCode: String, exclusionList: [String]) -> Bool {
    guard isAvailableAtProperty else { return false }
    return !exclusionList.contains(propertyCode)
}
```

**Defer until specific exclusion need arises**

---

### Phase 5: Implement Saflok Plugin (LOW)

**Defer until Phases 1-4 complete and Onity/Ving are stable in production.**

1. **Create MobileKeyPluginSaflok**:
   - Refer to `MRTLockReference/VendorManagers/MMKVendorLockManagerSaflok.swift`
   - Implement all 5 delegate registrations
   - Handle complex state management

2. **Key Considerations**:
   - Most complex vendor (5 different delegate types)
   - Requires LC project addressing mode
   - Keys must be in DEPLOYED state
   - RF interface activation/deactivation

**Files to Create**:
- `Vendors/MobileKeyPluginSaflok.swift`

---

## Summary: Key Differences

| Aspect | Android | iOS | Notes |
|--------|---------|-----|-------|
| **Architecture** | Nested ViewModels | Module dependency | iOS: Cleaner separation |
| **State Management** | StateFlow emissions | @Observable reactive | iOS: Automatic updates |
| **Service Layer** | Centralized repository | Distributed (service + plugins) | iOS: More modular |
| **UI Pattern** | XML + RecyclerView | SwiftUI + enum states | iOS: More declarative |
| **Backend Reporting** | Complete | **Partial (TODOs)** | iOS: High priority gap |
| **Vendor Plugins** | All 3 complete | 1 complete, 1 partial, 1 missing | iOS: In progress |
| **2FA Check** | Real status | **Stub (hardcoded)** | iOS: High priority gap |
| **Exclusion List** | Implemented | **If needed** | iOS: Low priority, defer |
| **Feature Flags** | Integrated | N/A | iOS China-only app, fixed behavior |

---

## Appendix: Quick Reference

### iOS Files Needing Completion

**HIGH PRIORITY**:
- `Services/MobileKeyService.swift` - Implement mutation TODOs (confirmDeviceRegistration, createDigitalKey, etc.)
- `Services/UXLMobileKeyService.swift` - Build complex GraphQL input structures
- `MobileKeyModule.swift` - Add UserInfoService to configuration
- `MobileKeyEnvironment.swift` - Integrate real 2FA status from backend UserInfo

**MEDIUM PRIORITY**:
- `Vendors/MobileKeyPluginVing.swift` - Complete sync, scan, unlock implementation

**LOW PRIORITY** (Defer):
- `Models/MobileKeyAvailability.swift` - Add exclusion list check (only if China properties need it)
- `Vendors/MobileKeyPluginSaflok.swift` - Create Saflok plugin

### Android Files for Reference

**Eligibility Logic**:
- `CheckInUtils.kt:248-280`

**Setup State Management**:
- `MobileKeyDeviceSetupViewModel.kt:112-152`

**UI State Construction**:
- `CheckInPageOneNestedViewModel.kt:485-533`

**Vendor Implementations**:
- `MRTLockReference/VendorManagers/MMKVendorLockManagerOnity.swift`
- `MRTLockReference/VendorManagers/MMKVendorLockManagerVing.swift`
- `MRTLockReference/VendorManagers/MMKVendorLockManagerSaflok.swift`

