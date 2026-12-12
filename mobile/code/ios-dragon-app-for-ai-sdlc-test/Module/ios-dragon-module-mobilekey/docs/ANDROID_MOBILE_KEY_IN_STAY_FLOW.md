# Android Mobile Key In-Stay Flow Documentation

## Document Purpose

This document explains how the Android Trinity app displays and handles mobile keys during a guest's stay (after check-in). This serves as the business logic reference for implementing the equivalent functionality in iOS.

---

## Table of Contents

1. [Overview](#overview)
2. [Guest Experience Screen Structure](#guest-experience-screen-structure)
3. [Mobile Key Quick Actions](#mobile-key-quick-actions)
4. [Mobile Key States and Display Logic](#mobile-key-states-and-display-logic)
5. [Unlock Flow](#unlock-flow)
6. [Device Registration and Permissions](#device-registration-and-permissions)
7. [Key Download Flow](#key-download-flow)
8. [Error Handling](#error-handling)

---

## Overview

### Purpose

After a guest checks in to their hotel, the Android app provides quick access to their mobile key through the **GuestExperienceFragment** (Trip Details screen). The key is displayed as a quick action button labeled **"Unlock Door"** when available.

### Key Business Rules

1. **Mobile Key Status Determines Visibility**: The "Unlock Door" quick action only appears when `mobileKeyStatus == KEY_READY`
2. **In-Stay Only**: Mobile key is visible during check-in states and while in-stay
3. **Priority Action**: When available, "Unlock Door" is a primary quick action (first in list)
4. **Auto-Download**: Keys are automatically downloaded after check-in if opted in
5. **Permission Checks**: Before displaying/using key, system checks Bluetooth, location, and device security permissions

---

## Guest Experience Screen Structure

### File Structure

```
GuestExperienceFragment.kt
├── GuestExperienceViewModel.kt
│   └── Handles mobile key registration, permissions, navigation
└── nested_view_model/
    └── stay_info/
        ├── GuestExperienceStayInfoNestedViewModel.kt (Quick actions logic)
        ├── GuestExperienceStayInfoState.kt (UI state)
        └── GuestExperienceQuickActions.kt (Action definitions)
```

### Screen Sections

GuestExperienceFragment is organized into sections:

1. **Stay Info Section** (includes quick actions)
   - Dates and CTA
   - Room numbers
   - Quick actions (includes mobile key)
2. **Travel Info Section**
3. **Dining & Activities Section**
4. **Ancillary Section**

---

## Mobile Key Quick Actions

### QuickAction Definition

**File**: `GuestExperienceQuickActions.kt`

```kotlin
UNLOCK_DOOR(
    textResId = R.string.GUEST_EXPERIENCE_UNLOCK_DOOR_TITLE,  // "Unlock Door"
    iconResId = R.drawable.ic_mobile_key_10,
)
```

### Quick Action Priority by Trip Phase

Mobile key appears in these trip phases (when eligible):

#### Day of Arrival
```kotlin
dayOfArrivalQuickActions = listOf(
    UNLOCK_DOOR,  // ← First priority when available
    GET_DIRECTIONS,
    REQUEST_SERVICES,
    MESSAGE,
    ORDER_FOOD,
    // ... more actions
)
```

#### In Stay
```kotlin
inStayQuickActions = listOf(
    UNLOCK_DOOR,  // ← First priority when available
    REQUEST_SERVICES,
    MESSAGE,
    ORDER_FOOD,
    // ... more actions
)
```

#### Check-Out Eligible / Checked Out
```kotlin
checkoutEligibleQuickActions = listOf(
    UNLOCK_DOOR,  // ← First priority when available
    TRACK_SHUTTLE,
    RESERVE_RIDE,
    // ... more actions
)
```

**Note**: `UNLOCK_DOOR` does NOT appear in:
- `checkInEligibleQuickActions` (before check-in)
- `checkInModifiableQuickActions` (if editing check-in but not yet room assigned)
- `preArrivalQuickActions` (future trips)

---

## Mobile Key States and Display Logic

### MobileKeyStatus Enum

**File**: `core/persistence/models/mobile_key/MobileKeyStatus.kt`

```kotlin
enum class MobileKeyStatus {
    NOT_ELIGIBLE,       // Property doesn't support mobile key
    ELIGIBLE,           // Can request mobile key (shows "Request Mobile Key" in check-in)
    REQUESTED,          // Requested, but not yet downloaded
    KEY_READY,          // Downloaded and ready to use (shows "Unlock Door")
    UNKNOWN             // Default/error state
}
```

### Visibility Logic

**File**: `GuestExperienceStayInfoNestedViewModel.kt:777-778`

```kotlin
private fun isUnlockDoorSupported(tripDetails: TripDetailsModel): Boolean =
    tripDetails.roomDetails.mobileKeyStatus == MobileKeyStatus.KEY_READY
```

The quick action is only displayed when:
- `mobileKeyStatus == KEY_READY`
- Trip is in an in-stay phase (day of arrival, in stay, check-out eligible)

### Display States

| Mobile Key Status | Quick Action Displayed | Action Text |
|------------------|------------------------|-------------|
| `NOT_ELIGIBLE` | None | N/A |
| `ELIGIBLE` | None (shown in check-in) | N/A |
| `REQUESTED` | None (downloading) | N/A |
| `KEY_READY` | "Unlock Door" | Opens mobile key screen |

---

## Unlock Flow

### 1. User Taps "Unlock Door"

**File**: `GuestExperienceStayInfoNestedViewModel.kt:947-952`

```kotlin
private fun onUnlockDoorClicked() = actions.sendEvent(
    GuestExperienceNavEvents.NavigateToMobileKey(
        tripId = tripId,
        shouldTriggerUnlock = true  // ← Automatically starts unlock
    )
)
```

### 2. Navigation to MobileKeyBottomSheet

**File**: `GuestExperienceFragment.kt:1254-1260`

```kotlin
private fun navigateToMobileKey(
    confirmationNumber: String,
    shouldTriggerUnlock: Boolean
) {
    setMobileKeyBottomSheetFragmentListener()
    val args = MobileKeyBottomSheetFragmentArgs(
        confirmationNumber = confirmationNumber,
        shouldTriggerUnlock = shouldTriggerUnlock,
        // ... other args
    )
    // Navigate to MobileKeyBottomSheetFragment
}
```

### 3. MobileKeyBottomSheetFragment Displays

**File**: `mobile_key/card/key_card/view/MobileKeyBottomSheetFragment.kt`

When opened with `shouldTriggerUnlock = true`:
- Displays the mobile key card UI
- Shows hotel name, room number, confirmation number
- Automatically initiates BLE unlock sequence
- Shows "Unlocking..." animation
- Displays success/failure result

### 4. Unlock Process

1. **Check Permissions**: Bluetooth, location, device security
2. **Find Key**: Match confirmation number to downloaded keys
3. **Start BLE Scan**: Search for nearby lock devices
4. **RSSI Filter**: Only attempt unlock if lock is close enough (RSSI > -65 dBm for phone)
5. **Send Unlock Command**: Use vendor SDK (Onity, Ving, or Saflok)
6. **Show Result**: Success animation or error message

---

## Device Registration and Permissions

### Permission Flow

Before mobile key can be used, the app checks required permissions:

**File**: `mobile_key/permissions/MobileKeyPermissionsViewModel.kt`

#### Required Permissions

1. **Bluetooth Permissions** (Android 12+)
   - `BLUETOOTH_SCAN`
   - `BLUETOOTH_CONNECT`

2. **Location Permissions** (required for BLE scanning)
   - `ACCESS_FINE_LOCATION` or `ACCESS_COARSE_LOCATION`

3. **Device Security**
   - Device must have PIN, pattern, or biometric lock enabled

### Permission Check Flow

**File**: `GuestExperienceViewModel.kt`

```kotlin
fun onUnlockDoorClicked() {
    if (!hasRequiredPermissions()) {
        sendEvent(ShowMobileKeyAccessPrompts)
        return
    }

    if (!isDeviceRegistered()) {
        attemptMobileKeyRegistration()
        return
    }

    // Navigate to mobile key screen
    sendEvent(NavigateToMobileKey(tripId, shouldTriggerUnlock = true))
}
```

### Device Registration

**File**: `GuestExperienceViewModel.kt`

Mobile keys require device registration with the vendor backend:

```kotlin
suspend fun attemptMobileKeyRegistration() {
    val result = mobileKeyRepository.registerDevice(
        vendor = propertyVendor,
        registrationType = MobileKeyRegistrationType.IN_STAY
    )

    when (result) {
        is Success -> {
            // Download keys
            downloadMobileKeys()
        }
        is Failure -> {
            sendEvent(DisplayMobileKeyDownloadError(phoneNumber))
        }
    }
}
```

---

## Key Download Flow

### Automatic Download After Check-In

When a user checks in with mobile key opted in:

1. **Check-In Completes**: `trip.status` becomes `CHECK_IN_MODIFIABLE` or `PHYSICAL_CHECKED_IN`
2. **Auto-Trigger**: If mobile key was requested, auto-download is triggered
3. **Device Registration**: Register device with vendor (if not already registered)
4. **Key Population**: Call vendor SDK to download keys from cloud
5. **Status Update**: `mobileKeyStatus` becomes `KEY_READY`
6. **UI Update**: "Unlock Door" quick action appears

### Manual Download

If automatic download fails, user can manually trigger:

**File**: `GuestExperienceViewModel.kt`

```kotlin
fun downloadMobileKeys() {
    scope.launch {
        val result = mobileKeyRepository.populateKeys(
            confirmationNumber = trip.confirmationNumber,
            propertyCode = trip.propertyCode,
            vendor = trip.property.mobileKeyVendor
        )

        when (result) {
            is Success -> {
                // Keys downloaded
                refreshTripData()  // Update mobileKeyStatus to KEY_READY
            }
            is Failure -> {
                sendEvent(DisplayMobileKeyDownloadError(phoneNumber))
            }
        }
    }
}
```

---

## Error Handling

### Permission Errors

**File**: `GuestExperienceFragment.kt:1141-1159`

```kotlin
when (event) {
    is MobileKeyPermissionsEvent.PermissionError -> {
        displayPermissionError(event.message)
    }
    is MobileKeyPermissionsEvent.ShowActionDialog -> {
        navigateToActionDialog(event.title, event.message, event.action)
    }
    is MobileKeyPermissionsEvent.NavigateToSecuritySettings -> {
        requireContext().openSecuritySettings()
    }
}
```

### Download Errors

**File**: `GuestExperienceFragment.kt:1196-1206`

```kotlin
private fun displayMobileKeyDownloadError(hotelPhone: String) {
    showErrorDialog(
        title = "Unable to Download Mobile Key",
        message = "Please contact the hotel at $hotelPhone for assistance.",
        primaryButtonText = "Call Hotel"
    )
}
```

### Unlock Errors

Handled in `MobileKeyBottomSheetFragment`:

| Error | User Message | Recovery Action |
|-------|-------------|-----------------|
| No BLE connection | "Unable to connect. Move closer to door." | Retry button |
| Key not found | "Key not available. Contact front desk." | Close, call hotel |
| Permission denied | "Bluetooth permission required." | Open settings |
| Lock timeout | "Door lock didn't respond. Try again." | Retry button |

---

## Key Implementation Details

### GuestExperienceUtils.MobileKey

**File**: `GuestExperienceUtils.kt:67-88`

```kotlin
object MobileKey {
    /**
     * Determines if mobile key should be shown as a quick action
     *
     * @param tripDetails - Current trip details
     * @param tripStatus - Current trip status
     * @param stayStatus - Current stay status
     * @param isEditMobileKeyFlagEnabled - Feature flag for edit mobile key
     * @return true if mobile key quick action should be displayed
     */
    fun shouldShowMobileKey(
        tripDetails: TripDetailsModel,
        tripStatus: Status,
        stayStatus: StayStatus,
        isEditMobileKeyFlagEnabled: Boolean,
    ): Boolean {
        return tripDetails.isInStayMobileKeyEligible &&
               tripDetails.roomDetails.mobileKeyStatus == MobileKeyStatus.KEY_READY &&
               (
                   (!isEditMobileKeyFlagEnabled && (
                       stayStatus == StayStatus.PHYSICAL_CHECKED_IN ||
                       tripStatus == Status.CHECK_IN_MODIFIABLE
                   )) ||
                   (isEditMobileKeyFlagEnabled &&
                       stayStatus == StayStatus.PHYSICAL_CHECKED_IN &&
                       tripStatus != Status.CHECK_IN_MODIFIABLE
                   )
               )
    }
}
```

### Key Matching Logic

When unlocking, the app must find the correct key:

1. **Match Confirmation Number**: Filter keys by reservation confirmation number
2. **Match Property Code**: Verify property code matches
3. **Check Expiration**: Ensure key is not expired
4. **Select Most Recent**: If multiple keys exist, use the one with latest issue date

### Vendor SDK Integration

The mobile key module uses three vendor SDKs:

| Vendor | SDK | Key Actions |
|--------|-----|-------------|
| Onity | TRFramework | `openLock(confirmationNumber)` |
| Ving (Assa Abloy) | SeosMobileKeysSDK | `unlock(endpointId)` |
| Saflok (Kaba) | LegicMobileSdk | `openReader()` |

Each vendor requires:
- Device registration (one-time per device)
- Key download/sync (per reservation)
- Active BLE scanning for unlock

---

## Summary: Android In-Stay Mobile Key Flow

```
┌─────────────────────────────────────────────────────────┐
│   GuestExperienceFragment (Trip Details)                 │
│                                                          │
│   [Stay Info Section]                                    │
│   ┌────────────────────────────────────────────────┐   │
│   │ Quick Actions:                                  │   │
│   │ [Unlock Door] [Request Services] [Message] ... │   │
│   └────────────────────────────────────────────────┘   │
│          │                                               │
│          │ (User taps "Unlock Door")                    │
│          ▼                                               │
│   onUnlockDoorClicked()                                 │
│          │                                               │
│          ├─► Check Permissions                          │
│          │   (Bluetooth, Location, Device Security)     │
│          │                                               │
│          ├─► Check Device Registration                  │
│          │   (Register if needed)                       │
│          │                                               │
│          ├─► Check Key Downloaded                       │
│          │   (Download if needed)                       │
│          │                                               │
│          ▼                                               │
│   Navigate to MobileKeyBottomSheetFragment             │
│   (shouldTriggerUnlock = true)                          │
│                                                          │
└─────────────────────────────────────────────────────────┘
                         │
                         ▼
┌─────────────────────────────────────────────────────────┐
│   MobileKeyBottomSheetFragment                          │
│                                                          │
│   • Display key card UI                                  │
│   • Start BLE scan                                       │
│   • Find nearby locks                                    │
│   • RSSI filter                                          │
│   • Send unlock command                                  │
│   • Show result (success/error)                          │
│                                                          │
└─────────────────────────────────────────────────────────┘
```

---

## Related Documentation

- **Check-In Flow**: See `ANDROID_MOBILE_KEY_OPT_IN_FLOW.md` for how users request mobile keys
- **iOS Mapping**: See `IOS_ANDROID_MAPPING.md` for iOS implementation comparison
- **Vendor SDKs**: See `CLAUDE.md` in repository root for vendor SDK details
