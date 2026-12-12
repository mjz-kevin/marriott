# Android Mobile Key Opt-In Flow - Business Use Case & Technical Documentation

## Document Purpose

This document explains the Mobile Key opt-in functionality during check-in as implemented in the Android app. It covers business requirements, UI states, eligibility checks, device setup requirements, and technical implementation details.

**Audience**: iOS developers implementing equivalent functionality in the `MarriottMobileKey` module.

---

## Table of Contents

1. [Business Use Case Overview](#business-use-case-overview)
2. [User Journey](#user-journey)
3. [Eligibility Requirements](#eligibility-requirements)
4. [Device Setup Requirements](#device-setup-requirements)
5. [UI States](#ui-states)
6. [Technical Implementation](#technical-implementation)
7. [Feature Flags](#feature-flags)
8. [Error Cases](#error-cases)
9. [Analytics & Tracking](#analytics--tracking)

---

## Business Use Case Overview

### What is Mobile Key Opt-In During Check-In?

During the online check-in process, eligible guests are offered the ability to **opt in to receive a mobile key** for their upcoming stay. This allows guests to use their mobile device as a room key instead of getting a traditional physical key card at the front desk.

### Business Goals

1. **Convenience**: Reduce friction for guests by eliminating the need to visit the front desk for key pickup
2. **Contactless Experience**: Support contactless check-in for enhanced guest safety
3. **Operational Efficiency**: Reduce front desk workload and wait times
4. **Technology Adoption**: Drive usage of mobile technology features

### When Does Opt-In Occur?

Mobile key opt-in is presented during the **Check-In Page One** flow when:
- The guest has a reservation at a mobile key-enabled property
- The device and guest meet all eligibility requirements
- The reservation has not already requested a mobile key

---

## User Journey

### Happy Path: Eligible Guest with Setup Complete

```
User starts Check-In
    ↓
Check-In Page One displays
    ↓
Mobile Key section appears with toggle
    ├─ Toggle label: "Add Mobile Key"
    ├─ Description: "Skip the front desk and unlock your door with your phone"
    └─ "How it works" link
    ↓
User toggles ON to opt in
    ↓
Continue to Check-In Page Two
    ↓
Review and Submit Check-In
    ↓
Backend processes:
    ├─ Device registration (if not registered)
    ├─ Reservation binding
    └─ Mobile key request created
    ↓
User receives confirmation
    ↓
[Later] Front desk assigns key → User downloads key → User unlocks room
```

### Path 2: Guest Needs to Complete Device Setup

```
User starts Check-In
    ↓
Check-In Page One displays
    ↓
Mobile Key section appears with "Setup" warning
    ├─ Toggle disabled
    ├─ Message: "Setup required" with icon
    └─ Tap opens device setup requirements
    ↓
MobileKeyDeviceSetupFragment opens
    ├─ Shows checklist of requirements:
    │   ├─ [ ] Allow Bluetooth Permissions
    │   ├─ [ ] Turn On Bluetooth
    │   ├─ [ ] Set Device Passcode
    │   └─ [ ] Setup Two-Factor Authentication (if required)
    │
    └─ User completes each requirement
        ↓
Setup complete, returns to Check-In Page One
    ↓
Mobile Key section refreshes, toggle now enabled
    ↓
User toggles ON and continues check-in
```

### Path 3: High Fraud Risk User

```
User starts Check-In
    ↓
Check-In Page One displays
    ↓
Mobile Key section appears with warning
    ├─ Toggle not visible
    ├─ Message: "Front desk required"
    └─ Description: "Please visit the front desk to receive your mobile key"
    ↓
User cannot opt in via app
    ↓
User must visit physical front desk to request key
```

### Path 4: Already Requested

```
User starts Check-In (already has mobile key from prior check-in)
    ↓
Check-In Page One displays
    ↓
Mobile Key section appears with checkmark
    ├─ Toggle disabled (checked ON)
    ├─ Message: "Mobile Key has been requested"
    └─ Description: Shows confirmed status
    ↓
Continue with check-in
```

---

## Eligibility Requirements

### Property & Device Eligibility

The mobile key opt-in section is **only visible** if ALL of the following are true:

#### 1. Property Supports Mobile Key

**Data Source**: `TripDetailsModel.mobileKeySupported`
- Backend determines if the property has mobile key capability
- Property must have lock vendor configured (Onity, Ving, or Saflok)
- Property must not be in the exclusion list

#### 2. Property Not in Exclusion List

**Configuration**: `ConfigModel.onityExclusionListForMobileKey`
- Some properties are temporarily excluded due to hardware/integration issues
- Exclusion list maintained in remote config
- Checked via `PropertyInfoModel.isPropertyExcludedForOnity()`

#### 3. Device Has Bluetooth Hardware

**Check**: `DeviceUtils.hasBluetooth()`
- Device must have Bluetooth hardware capability
- Most modern phones support this, but older devices or tablets might not

**File References**:
- `CheckInUtils.kt:248-256` - `isDeviceAndPropertyMobileKeyEligible()`

### Guest Eligibility

#### 4. Not Flagged as High Fraud Risk

**Data Source**: `isUserFraudRisk` boolean
- Backend fraud detection system flags high-risk users
- Flagged users cannot opt in via app, must visit front desk
- UI shows "Front desk required" message instead of toggle

**Business Reason**: Fraud prevention - requires physical ID verification at front desk.

#### 5. Has Not Already Requested Mobile Key

**Data Source**: `TripDetailsModel.roomDetails.mobileKeyStatus`
- If `mobileKeyStatus` is not null, key has already been requested for this reservation
- Users who previously opted in see "already requested" status
- Toggle is disabled but checked to show prior selection

**File References**:
- `CheckInPageOneNestedViewModel.kt:485-533` - `buildCheckInMobileKeyItem()`

---

## Device Setup Requirements

For the mobile key toggle to be **enabled**, the device must pass ALL setup checks:

### 1. Bluetooth Enabled ✓

**Check**: `DeviceUtils.isBluetoothEnabled()`
- Device Bluetooth radio must be turned ON
- Bluetooth LE (Low Energy) required for lock communication
- If OFF, user must enable via device settings or in-app shortcut

### 2. Device Passcode Set ✓

**Check**: `DeviceUtils.isDeviceSecure()`
- Device must have a PIN, pattern, password, or biometric lock configured
- Security requirement to protect digital keys
- If not set, user must configure via device security settings

**Business Reason**: Mobile keys are stored securely; device security prevents unauthorized access if phone is lost/stolen.

### 3. Bluetooth Permissions Granted ✓

**Check**: `DeviceUtils.hasPermissions(DeviceUtils.mobileKeyPermissions)`
- App must have Bluetooth location/nearby device permissions
- Android 12+: `BLUETOOTH_SCAN`, `BLUETOOTH_CONNECT`
- Older Android: `ACCESS_FINE_LOCATION`

**User Action**: Grant permissions via system permission dialog

### 4. Two-Factor Authentication Enabled (Conditional) ✓

**Check**: `UserInfoModel.mfaOptIn`
- **Only required** if feature flag `MFA_MOBILE_KEY_PROMPT` is enabled
- If `MFA_USA_AND_CANADA_ONLY_FEATURE` is ON, only USA/Canada users need MFA
- Users without MFA see additional setup card in requirements list

**Business Reason**: Additional security layer for high-value feature (mobile keys).

### Setup Status Calculation

```kotlin
// From CheckInUtils.kt:265-273
suspend fun isMobileKeyDeviceSetupComplete(
    featureFlagRepo: FeatureFlagRepository,
    userInfo: UserInfoModel
): Boolean {
    return DeviceUtils.isBluetoothEnabled() &&
        DeviceUtils.isDeviceSecure() &&
        DeviceUtils.hasPermissions(permissions = DeviceUtils.mobileKeyPermissions) &&
        (userInfo.mfaOptIn || !isMFARequiredForMobileKey(featureFlagRepo, userInfo))
}
```

**File References**:
- `CheckInUtils.kt:265-280` - `isMobileKeyDeviceSetupComplete()`, `isMFARequiredForMobileKey()`
- `MobileKeyDeviceSetupViewModel.kt:112-152` - `updateLatestSetupState()`

---

## UI States

The mobile key section in Check-In Page One has **4 distinct UI states**:

### State 1: Available (Toggle Enabled)

**When to Show**:
- ✅ Property supports mobile key
- ✅ Device has Bluetooth
- ✅ Device setup is complete
- ✅ User not flagged as high fraud risk
- ✅ Key not already requested

**UI Components**:
```
┌─────────────────────────────────────────┐
│ Add Mobile Key               [Toggle]   │
│                                          │
│ Skip the front desk and unlock your     │
│ door with your phone                     │
│                                          │
│ How it works →                           │
└─────────────────────────────────────────┘
```

**Interactive Elements**:
- Toggle: Can be turned ON/OFF by user
- "How it works": Opens educational sheet explaining mobile key benefits

**Data Model**:
```kotlin
CheckInMobileKeyItem(
    isToggleVisible = true,
    isToggleEnabled = true,
    toggleState = false,  // or true if user toggled
    messageInlineState = MessageInlineState.NONE
)
```

**File Reference**: `CheckInMobileKeyItem.kt`

---

### State 2: Setup Incomplete (Toggle Disabled)

**When to Show**:
- ✅ Property supports mobile key
- ❌ Device setup NOT complete (missing Bluetooth permission, passcode, 2FA, etc.)

**UI Components**:
```
┌─────────────────────────────────────────┐
│ Add Mobile Key         [⚠] [Toggle OFF] │
│                                          │
│ Setup required                           │
│ Complete the setup to enable mobile key  │
│                                          │
│ How it works →                           │
└─────────────────────────────────────────┘
```

**Interactive Elements**:
- Warning icon (⚠): Tappable - opens `MobileKeyDeviceSetupFragment`
- Toggle: Disabled, grayed out
- "How it works": Still accessible

**User Action**:
Tap warning icon → Opens setup checklist → Complete requirements → Returns to Check-In → Page refreshes with toggle enabled

**Data Model**:
```kotlin
CheckInMobileKeyItem(
    isToggleVisible = true,
    isToggleEnabled = false,
    toggleState = false,
    messageInlineState = MessageInlineState.SETUP_INCOMPLETE
)
```

**File Reference**: `CheckInMobileKeyItem.kt:MessageInlineState.SETUP_INCOMPLETE`

---

### State 3: Flagged (High Risk - Cannot Opt In)

**When to Show**:
- ✅ Property supports mobile key
- ❌ User flagged as high fraud risk

**UI Components**:
```
┌─────────────────────────────────────────┐
│ Add Mobile Key                           │
│                                          │
│ Front desk required                      │
│ Please visit the front desk to receive  │
│ your mobile key                          │
│                                          │
│ How it works →                           │
└─────────────────────────────────────────┘
```

**Interactive Elements**:
- Toggle: Not visible at all
- Message: Informational only, not tappable
- "How it works": Still accessible

**Data Model**:
```kotlin
CheckInMobileKeyItem(
    isToggleVisible = false,  // Key difference
    isToggleEnabled = false,
    toggleState = false,
    messageInlineState = MessageInlineState.FLAGGED_HIGH_RISK
)
```

**Business Note**: High fraud risk determination happens on the backend based on user behavior patterns, payment history, etc.

**File Reference**: `CheckInMobileKeyItem.kt:MessageInlineState.FLAGGED_HIGH_RISK`

---

### State 4: Already Requested (Toggle Disabled, Checked)

**When to Show**:
- ✅ Property supports mobile key
- ✅ Mobile key already requested for this reservation (`mobileKeyStatus != null`)

**UI Components**:
```
┌─────────────────────────────────────────┐
│ Add Mobile Key         [✓] [Toggle ON]  │
│                                          │
│ Mobile Key has been requested            │
│ Your key will be available when ready   │
│                                          │
│ How it works →                           │
└─────────────────────────────────────────┘
```

**Interactive Elements**:
- Checkmark icon (✓): Static, not tappable
- Toggle: Disabled but appears ON to show prior selection
- "How it works": Still accessible

**User Behavior**:
- User cannot change selection (already committed)
- If user needs to cancel, must contact front desk

**Data Model**:
```kotlin
CheckInMobileKeyItem(
    isToggleVisible = true,
    isToggleEnabled = false,
    toggleState = true,  // Shows as ON
    messageInlineState = MessageInlineState.MK_ALREADY_REQUESTED
)
```

**File Reference**: `CheckInMobileKeyItem.kt:MessageInlineState.MK_ALREADY_REQUESTED`

---

## Technical Implementation

### Architecture Components

```
CheckInFragment (View)
    ↓
CheckInViewModel (Coordinator)
    ↓
CheckInPageOneNestedViewModel (Page One Logic)
    ├─ buildCheckInMobileKeyItem()
    ├─ rebuildState() (after setup return)
    └─ toggleMobileKey()
    ↓
CheckInUtils.MobileKey (Utility Functions)
    ├─ isDeviceAndPropertyMobileKeyEligible()
    └─ isMobileKeyDeviceSetupComplete()
    ↓
DeviceUtils (System Checks)
    ├─ hasBluetooth()
    ├─ isBluetoothEnabled()
    ├─ isDeviceSecure()
    └─ hasPermissions()
```

### Key Files & Line References

#### CheckInFragment.kt
**Path**: `/Users/jsuar567/dev/marriott/android/android_trinity/app/src/main/java/com/marriott/mrt/v10/features/trips/sub_features/check_in/view/CheckInFragment.kt`

**Key Methods**:
- `onViewCreated()` (lines 140-141): Rebuilds page one on return from setup
- `navigateToMobileKeyDeviceSetup()` (lines 484-486): Navigation to setup fragment

```kotlin
// Lines 140-141
// Rebuild page one in case user has completed their mobile key device setup
viewModel.rebuildPageOne()

// Lines 484-486
private fun navigateToMobileKeyDeviceSetup() {
    findNavController().navigateSafe(R.id.mobileKeyDeviceSetupFragment)
}
```

**Event Handling** (lines 174-176):
```kotlin
is CheckInEvents.NavigateToMobileKeyDeviceSetup -> {
    navigateToMobileKeyDeviceSetup()
}
```

---

#### CheckInViewModel.kt
**Path**: `/Users/jsuar567/dev/marriott/android/android_trinity/app/src/main/java/com/marriott/mrt/v10/features/trips/sub_features/check_in/view_model/CheckInViewModel.kt`

**Key Methods**:
- `onPrimaryButtonClicked()` (lines 234-251): Determines if mobile key registration needed
- `attemptCheckInWithMobileKeyRegistration()` (lines 417-446): Handles device registration during check-in submission

```kotlin
// Lines 234-251
fun onPrimaryButtonClicked() {
    when (currentPage) {
        PAGE_ONE -> {
            checkInAnalytics.trackContinueClick()
            navigateToPageTwo()
        }

        PAGE_TWO -> {
            viewModelScope.launch {
                if (checkInPageOneNestedVM.checkInPageOneStaySelections.isMobileKeyAdded) {
                    attemptCheckInWithMobileKeyRegistration()
                } else {
                    submitCheckIn()
                }
            }
        }
    }
}
```

---

#### CheckInPageOneNestedViewModel.kt
**Path**: `/Users/jsuar567/dev/marriott/android/android_trinity/app/src/main/java/com/marriott/mrt/v10/features/trips/sub_features/check_in/view_model/nested_view_model/check_in_page_one/CheckInPageOneNestedViewModel.kt`

**Key Methods**:
- `buildCheckInMobileKeyItem()` (lines 485-533): Constructs mobile key UI item with proper state
- `rebuildState()`: Refreshes page one after returning from setup

```kotlin
// Lines 485-533 (simplified)
private suspend fun buildCheckInMobileKeyItem(
    tripDetails: TripDetailsModel,
    propertyInfo: PropertyInfoModel,
    userInfo: UserInfoModel,
    config: ConfigModel,
    isUserFraudRisk: Boolean
): CheckInMobileKeyItem {
    val isMobileKeyAvailable = CheckInUtils.MobileKey.isDeviceAndPropertyMobileKeyEligible(
        tripDetails = tripDetails,
        propertyInfo = propertyInfo,
        config = config
    )

    val isSetupComplete = CheckInUtils.MobileKey.isMobileKeyDeviceSetupComplete(
        featureFlagRepo = featureFlagRepo,
        userInfo = userInfo
    )

    val hasRequestedMobileKey = tripDetails.roomDetails.mobileKeyStatus != null

    val isToggleVisible = isMobileKeyAvailable && !isUserFraudRisk
    val isToggleEnabled = isSetupComplete && !hasRequestedMobileKey
    val initialToggleState = hasRequestedMobileKey || checkInPageOneStaySelections.isMobileKeyAdded

    val messageInlineState = when {
        !isMobileKeyAvailable -> CheckInMobileKeyItem.MessageInlineState.NONE
        !isSetupComplete -> CheckInMobileKeyItem.MessageInlineState.SETUP_INCOMPLETE
        isUserFraudRisk -> CheckInMobileKeyItem.MessageInlineState.FLAGGED_HIGH_RISK
        hasRequestedMobileKey -> CheckInMobileKeyItem.MessageInlineState.MK_ALREADY_REQUESTED
        else -> CheckInMobileKeyItem.MessageInlineState.NONE
    }

    return CheckInMobileKeyItem(
        isToggleVisible = isToggleVisible,
        isToggleEnabled = isToggleEnabled,
        toggleState = initialToggleState,
        messageInlineState = messageInlineState
    )
}
```

---

#### CheckInMobileKeyItem.kt
**Path**: `/Users/jsuar567/dev/marriott/android/android_trinity/app/src/main/java/com/marriott/mrt/v10/features/trips/sub_features/check_in/view_model/nested_view_model/check_in_page_one/adapter_model/CheckInMobileKeyItem.kt`

**Data Model**:
```kotlin
data class CheckInMobileKeyItem(
    val isToggleVisible: Boolean,
    val isToggleEnabled: Boolean,
    val toggleState: Boolean,
    val messageInlineState: MessageInlineState
) : CheckInItem

enum class MessageInlineState {
    SETUP_INCOMPLETE,       // Device setup requirements not met
    FLAGGED_HIGH_RISK,      // User cannot opt in, must visit front desk
    MK_ALREADY_REQUESTED,   // Mobile key already requested for this reservation
    NONE                    // No message to display
}
```

---

#### CheckInUtils.kt
**Path**: `/Users/jsuar567/dev/marriott/android/android_trinity/app/src/main/java/com/marriott/mrt/v10/features/trips/sub_features/check_in/CheckInUtils.kt`

**Key Methods**:

```kotlin
// Lines 248-256
fun isDeviceAndPropertyMobileKeyEligible(
    tripDetails: TripDetailsModel,
    propertyInfo: PropertyInfoModel,
    config: ConfigModel
): Boolean {
    return tripDetails.mobileKeySupported &&
        !propertyInfo.isPropertyExcludedForOnity(config.onityExclusionListForMobileKey) &&
        DeviceUtils.hasBluetooth()
}

// Lines 265-273
suspend fun isMobileKeyDeviceSetupComplete(
    featureFlagRepo: FeatureFlagRepository,
    userInfo: UserInfoModel
): Boolean {
    return DeviceUtils.isBluetoothEnabled() &&
        DeviceUtils.isDeviceSecure() &&
        DeviceUtils.hasPermissions(permissions = DeviceUtils.mobileKeyPermissions) &&
        (userInfo.mfaOptIn || !isMFARequiredForMobileKey(featureFlagRepo, userInfo))
}
```

---

### MobileKeyDeviceSetupFragment.kt
**Path**: `/Users/jsuar567/dev/marriott/android/android_trinity/app/src/main/java/com/marriott/mrt/v10/features/trips/sub_features/mobile_key/device_setup/view/MobileKeyDeviceSetupFragment.kt`

**Purpose**: Guides user through completing device setup requirements

**UI Components** (lines 98-127):
- Setup requirement cards (Bluetooth permissions, Bluetooth enable, Passcode, MFA)
- Each card shows status icon (pending/complete)
- Action buttons to complete each requirement
- "Done" button appears when all requirements met

**Key Methods**:
- `observeSetupState()`: Reactively updates UI based on setup state changes
- `navigateToBluetoothSettings()`: Opens system Bluetooth settings
- `navigateToSecuritySettings()`: Opens device security settings
- `navigateToMFASetup()`: Opens app's MFA setup flow

---

### MobileKeyDeviceSetupViewModel.kt
**Path**: `/Users/jsuar567/dev/marriott/android/android_trinity/app/src/main/java/com/marriott/mrt/v10/features/trips/sub_features/mobile_key/device_setup/view_model/MobileKeyDeviceSetupViewModel.kt`

**Key Methods**:
- `updateLatestSetupState()` (lines 112-152): Checks all requirements and updates UI state
- `onBluetoothPermissionGranted()`: Handles permission result
- `onBluetoothTurnedOn()`: Updates state when Bluetooth enabled
- `onDevicePasscodeSet()`: Updates state when passcode configured

**State Model** (MobileKeyDeviceSetupState.kt):
```kotlin
data class MobileKeyDeviceSetupState(
    val isLoading: Boolean = true,
    val isMFACardVisible: Boolean = false,
    val isDoneSectionVisible: Boolean = false,
    val isBluetoothTurnedOn: Boolean = false,
    val turnOnBluetoothButtonLabel: Int = R.string.TURN_ON_BUTTON_LABEL,
    val isBluetoothPermissionsComplete: Boolean = false,
    val isMFAEnabled: Boolean = false,
    val isDevicePasscodeSet: Boolean = false
)
```

---

## Feature Flags

### MFA_MOBILE_KEY_PROMPT

**Type**: Boolean
**Purpose**: Controls whether MFA (Multi-Factor Authentication) is required for mobile key opt-in

**Values**:
- `true`: MFA required - users without MFA must enable it before opting in
- `false`: MFA not required - users can opt in without MFA

**File Reference**: `CheckInUtils.kt:isMFARequiredForMobileKey()`

---

### MFA_USA_AND_CANADA_ONLY_FEATURE

**Type**: Boolean
**Purpose**: Restricts MFA requirement to USA/Canada users only

**Values**:
- `true`: Only USA/Canada users need MFA (if MFA_MOBILE_KEY_PROMPT is also ON)
- `false`: All users need MFA (if MFA_MOBILE_KEY_PROMPT is ON)

**Business Logic**:
```kotlin
// If MFA_MOBILE_KEY_PROMPT is OFF, MFA never required
// If MFA_MOBILE_KEY_PROMPT is ON:
//   - If MFA_USA_AND_CANADA_ONLY_FEATURE is ON: Only US/Canada users need MFA
//   - If MFA_USA_AND_CANADA_ONLY_FEATURE is OFF: All users need MFA
```

**File Reference**: `CheckInUtils.kt:274-280`

---

## Error Cases

### 1. Device Registration Fails During Check-In Submission

**Scenario**: User opts in, submits check-in, but device registration with vendor cloud fails

**Handling**:
- Error dialog appears: "Mobile Key Registration Failed"
- Options:
  - "Retry" - Attempts registration again
  - "Continue without Mobile Key" - Proceeds with check-in without mobile key
- User can skip mobile key and still complete check-in

**File Reference**: `CheckInViewModel.kt:attemptCheckInWithMobileKeyRegistration()`

---

### 2. Setup Requirements Change After Opt-In

**Scenario**: User opts in with setup complete, then disables Bluetooth before submitting

**Handling**:
- Check-in submission re-validates setup requirements
- If setup incomplete, shows error message
- User must re-enable setup requirements or uncheck mobile key toggle

---

### 3. Property Becomes Ineligible Mid-Check-In

**Scenario**: Property added to exclusion list after user starts check-in

**Handling**:
- Mobile key section disappears on page refresh
- If user already toggled ON, backend rejects mobile key request
- Check-in still succeeds, mobile key request fails silently

---

## Analytics & Tracking

### Events Tracked (Check-In Flow)

1. **Mobile Key Toggle Enabled**
   - When: User toggles mobile key ON in check-in page one
   - Properties: confirmationNumber, propertyCode, deviceType

2. **Mobile Key Setup Opened**
   - When: User taps "Setup" warning icon
   - Properties: incompleteRequirements (list of what's missing)

3. **Mobile Key Setup Completed**
   - When: All setup requirements met, user returns to check-in
   - Properties: requirementsCompleted (list of what was completed)

4. **Check-In with Mobile Key Submitted**
   - When: User submits check-in with mobile key opted in
   - Properties: confirmationNumber, vendor, registrationStatus

5. **Mobile Key Registration Failed**
   - When: Device registration fails during check-in
   - Properties: errorCode, errorMessage, userAction (retry/skip)

**File References**:
- `CheckInAnalytics.kt`: Analytics tracking methods
- `CheckInViewModel.kt`: Event triggers

---

## Summary: Key Takeaways for iOS Implementation

1. **Eligibility is Multi-Layered**:
   - Property support
   - Device hardware
   - Setup completion
   - Fraud risk status
   - Prior request status

2. **UI Must Reflect Exact State**:
   - Available: Toggle enabled
   - Setup incomplete: Warning with link to setup
   - Flagged: Front desk message, no toggle
   - Already requested: Disabled toggle, confirmed message

3. **Device Setup is Critical Gate**:
   - Bluetooth enabled
   - Passcode set
   - Permissions granted
   - MFA enabled (conditional)

4. **User Can Return from Setup**:
   - Page must refresh/rebuild state after returning
   - Check-In Page One calls `rebuildPageOne()` in `onViewCreated()`

5. **Feature Flags Control MFA**:
   - MFA requirement can be ON/OFF
   - Can be restricted to USA/Canada only

6. **Error Handling Allows Graceful Degradation**:
   - User can skip mobile key if registration fails
   - Check-in still succeeds without mobile key

---

## Appendix: File Path Summary

| Component | File Path |
|-----------|-----------|
| CheckInFragment | `/Users/jsuar567/dev/marriott/android/android_trinity/app/src/main/java/com/marriott/mrt/v10/features/trips/sub_features/check_in/view/CheckInFragment.kt` |
| CheckInViewModel | `/Users/jsuar567/dev/marriott/android/android_trinity/app/src/main/java/com/marriott/mrt/v10/features/trips/sub_features/check_in/view_model/CheckInViewModel.kt` |
| CheckInPageOneNestedViewModel | `/Users/jsuar567/dev/marriott/android/android_trinity/app/src/main/java/com/marriott/mrt/v10/features/trips/sub_features/check_in/view_model/nested_view_model/check_in_page_one/CheckInPageOneNestedViewModel.kt` |
| CheckInMobileKeyItem | `/Users/jsuar567/dev/marriott/android/android_trinity/app/src/main/java/com/marriott/mrt/v10/features/trips/sub_features/check_in/view_model/nested_view_model/check_in_page_one/adapter_model/CheckInMobileKeyItem.kt` |
| CheckInUtils | `/Users/jsuar567/dev/marriott/android/android_trinity/app/src/main/java/com/marriott/mrt/v10/features/trips/sub_features/check_in/CheckInUtils.kt` |
| MobileKeyDeviceSetupFragment | `/Users/jsuar567/dev/marriott/android/android_trinity/app/src/main/java/com/marriott/mrt/v10/features/trips/sub_features/mobile_key/device_setup/view/MobileKeyDeviceSetupFragment.kt` |
| MobileKeyDeviceSetupViewModel | `/Users/jsuar567/dev/marriott/android/android_trinity/app/src/main/java/com/marriott/mrt/v10/features/trips/sub_features/mobile_key/device_setup/view_model/MobileKeyDeviceSetupViewModel.kt` |
| MobileKeyDeviceSetupState | `/Users/jsuar567/dev/marriott/android/android_trinity/app/src/main/java/com/marriott/mrt/v10/features/trips/sub_features/mobile_key/device_setup/view_model/MobileKeyDeviceSetupState.kt` |

