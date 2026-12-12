# TripDetails Module Integration Guide - Mobile Key Display and Unlock

## Document Purpose

This document provides step-by-step instructions for integrating the `MarriottMobileKey` module into the Trips module's `TripDetailsScreen` to display and use mobile keys during a guest's stay.

---

## Table of Contents

1. [Overview](#overview)
2. [Architecture](#architecture)
3. [Step-by-Step Integration](#step-by-step-integration)
4. [Code Examples](#code-examples)
5. [Testing](#testing)
6. [Migration from Current Implementation](#migration-from-current-implementation)

---

## Overview

### Current State (Trips Module)

The `TripDetailsStaySection` currently has:
- Quick actions for various trip operations
- Placeholder cases for `.unlockDoor` and `.requestMobileKey` (lines 382-385)
- No actual mobile key integration

### Target State (After Integration)

The `TripDetailsStaySection` will have:
- "Unlock Door" quick action when mobile key is ready
- Automatic navigation to mobile key screen
- Device permission checking
- Key download status handling
- Error handling for unlock failures

---

## Architecture

### Module Boundaries

```
┌──────────────────────────────────────────────────────────┐
│         Trips Module (TripDetailsStaySection)            │
│                                                          │
│  • Owns Trip data model                                  │
│  • Determines quick action visibility                    │
│  • Handles navigation to mobile key screen               │
│                                                          │
│  ┌────────────────────────────────────────────────────┐ │
│  │   Mobile Key Screen (from MobileKeyModule)         │ │
│  │                                                     │ │
│  │  • Displays mobile key card                         │ │
│  │  • Handles BLE unlock flow                          │ │
│  │  • Manages vendor SDK interactions                  │ │
│  │  • Shows success/error states                       │ │
│  └────────────────────────────────────────────────────┘ │
│                    ↕                                     │
│          MobileKeyEnvironment                            │
│       (injected via .environment())                      │
└──────────────────────────────────────────────────────────┘
```

### Key Principles

1. **Loose Coupling**: Trips module calls mobile key module's public API only
2. **Single Responsibility**: Mobile key module handles all unlock logic
3. **Data Flow**: Trip → QuickAction visibility → MobileKeyScreen (via navigation)
4. **State Management**: Trip owns key status, mobile key module manages unlock state

---

## Step-by-Step Integration

### Step 1: Ensure Mobile Key Module Dependency

The Trips module should already have `MarriottMobileKey` as a dependency. Verify in `Package.swift`:

```swift
// In ios-dragon-module-trips/Package.swift

dependencies: [
    // Existing dependencies...
    .package(
        url: "git.marriott.com:cnexperience/ios-dragon-module-mobilekey",
        from: "1.0.0"
    )
]
```

---

### Step 2: Add Mobile Key to QuickAction Enum

The `QuickAction` enum already has `.unlockDoor` and `.requestMobileKey` cases. Ensure they're properly defined:

**File**: `Sources/MarriottTrips/Models/QuickAction.swift` (or wherever it's defined)

```swift
extension QuickAction {
    var icon: Icon {
        switch self {
        // ... existing cases
        case .unlockDoor:
            return .system(type: .mobile_key)  // or appropriate icon
        case .requestMobileKey:
            return .system(type: .mobile_key)
        // ... other cases
        }
    }

    var title: LocalizedStringResource {
        switch self {
        // ... existing cases
        case .unlockDoor:
            return QuickAction.Localizable.unlockDoor
        case .requestMobileKey:
            return QuickAction.Localizable.requestMobileKey
        // ... other cases
        }
    }
}

// Add localizations
extension QuickAction.Localizable {
    static var unlockDoor: LocalizedStringResource {
        .init(
            "quick_action_unlock_door",
            defaultValue: "Unlock Door",
            table: "QuickActions",
            bundle: .atURL(Bundle.module.bundleURL)
        )
    }

    static var requestMobileKey: LocalizedStringResource {
        .init(
            "quick_action_request_mobile_key",
            defaultValue: "Request Mobile Key",
            table: "QuickActions",
            bundle: .atURL(Bundle.module.bundleURL)
        )
    }
}
```

---

### Step 3: Update Trip Model with Mobile Key Logic

Create an extension to determine mobile key quick action visibility:

**File**: Create `Sources/MarriottTrips/Extensions/Trip+MobileKey.swift`

```swift
import Foundation

extension Trip {
    /// Determines which mobile key quick action should be shown (if any)
    var mobileKeyQuickAction: QuickAction? {
        // Not eligible at property
        guard stay.mobileKeyService.isEligible else {
            return nil
        }

        switch stay.mobileKeyService.keyStatus {
        case .ready:
            // Key is downloaded and ready to use
            // Only show during in-stay phases
            switch phase {
            case .dayOfArrival, .inStay, .checkOutEligible:
                return .unlockDoor
            default:
                return nil
            }

        case .requested:
            // Key requested but not yet ready (downloading)
            // Don't show quick action - key is being prepared
            return nil

        case .eligible:
            // Can request mobile key
            // This should be handled in check-in flow, not trip details
            return nil

        case .notEligible, .none:
            return nil
        }
    }

    /// Whether the user can currently unlock their door with mobile key
    var canUnlockDoor: Bool {
        mobileKeyQuickAction == .unlockDoor
    }
}
```

---

### Step 4: Update TripDetailsLayout to Include Mobile Key

Update the `availableQuickActions` logic to include mobile key:

**File**: `Sources/MarriottTrips/Models/TripDetailsLayout.swift` (or wherever quick actions are computed)

```swift
extension TripDetailsLayout {
    var availableQuickActions: [QuickAction] {
        var actions: [QuickAction] = []

        // Add mobile key action first (highest priority)
        if let mobileKeyAction = trip.mobileKeyQuickAction {
            actions.append(mobileKeyAction)
        }

        // Add other quick actions based on trip phase
        // ... existing quick action logic

        return actions
    }
}
```

---

### Step 5: Update TripDetailsStaySection to Handle Mobile Key

Replace the placeholder cases in the `perform(_:)` method:

**File**: `Sources/MarriottTrips/Views/TripDetails/Sections/TripDetailsStaySection.swift`

#### 5.1: Add import

```swift
import MarriottMobileKey  // Add this import at the top
```

#### 5.2: Add environment

```swift
struct TripDetailsStaySection: View {
    @Environment(Trip.self) private var trip: Trip
    @Environment(\.navControl) private var navControl
    @Environment(MobileKeyEnvironment.self) private var mobileKeyEnvironment  // ← Add this

    // ... existing properties
}
```

#### 5.3: Replace placeholder cases

Find lines 382-385 and replace with:

```swift
case .unlockDoor:
    handleUnlockDoor()
case .requestMobileKey:
    // This should only be shown in check-in, not trip details
    // If somehow reached, navigate to check-in
    navControl.push(TripDestination.checkIn)
```

#### 5.4: Add unlock handler

Add this new method to the extension:

```swift
extension TripDetailsStaySection {
    /// Handles "Unlock Door" quick action tap
    /// Navigates to mobile key screen which will handle unlock flow
    private func handleUnlockDoor() {
        // Navigate to mobile key screen with auto-unlock
        let mobileKeyScreen = mobileKeyEnvironment.mobileKeyModule?.mobileKeyScreen(
            for: trip.property.code,
            confirmationNumber: trip.confirmationNumber
        )

        if let mobileKeyScreen {
            navControl.push(TripDestination.mobileKeyScreen(view: mobileKeyScreen))
        } else {
            // Fallback: Mobile key module not initialized
            print("Mobile key module not available")
        }
    }
}
```

---

### Step 6: Add Mobile Key Destination to Navigation

**File**: `Sources/MarriottTrips/Navigation/TripDestination.swift`

```swift
public enum TripDestination: Hashable, Identifiable {
    // ... existing cases
    case mobileKeyScreen(view: AnyView)

    public var id: String {
        switch self {
        // ... existing cases
        case .mobileKeyScreen:
            return "mobileKeyScreen"
        }
    }
}
```

**File**: Navigation view builder where destinations are defined

```swift
extension TripDestination {
    @ViewBuilder
    func view() -> some View {
        switch self {
        // ... existing cases
        case .mobileKeyScreen(let view):
            view
        }
    }
}
```

---

### Step 7: Inject Mobile Key Environment at Navigation Level

When navigating to TripDetailsScreen, inject the environment:

```swift
NavigationLink(destination:
    TripDetailsScreen()
        .environment(trip)
        .environment(dataStore)
        .environment(mobileKeyModule.environment)  // ← Add this
) {
    // Link content
}
```

---

## Code Examples

### Complete TripDetailsStaySection Integration

```swift
import SwiftUI
import CommonUI
import MarriottMobileKey  // ← Add this

struct TripDetailsStaySection: View {
    @Environment(Trip.self) private var trip: Trip
    @Environment(\.navControl) private var navControl
    @Environment(MobileKeyEnvironment.self) private var mobileKeyEnvironment  // ← Add this

    // ... existing properties and body

    func perform(_ action: QuickAction) {
        switch action {
        case .callUs:
            showCallUsDialog = true
        case .addToCalendar:
            return
        case .getDirections:
            showGetDirectionsDialog = true
        case .reserveAnUberRide:
            return
        case .addToWishlist:
            return
        case .share:
            return
        case .requestServices:
            navControl.push(TripDestination.serviceRequests)
        case .message:
            showChat = true
        case .orderFood:
            openMobileDining()
        case .unlockDoor:
            handleUnlockDoor()  // ← Implement this
        case .requestMobileKey:
            // Navigate to check-in (shouldn't happen in trip details)
            navControl.push(TripDestination.checkIn)
        case .modifyReservation:
            navControl.push(ExternalDestination.roomListView(trip: trip))
        default:
            return
        }
    }

    /// Handles "Unlock Door" quick action
    private func handleUnlockDoor() {
        // Option 1: Use module's convenience method (recommended)
        if let mobileKeyModule = mobileKeyEnvironment.mobileKeyModule {
            let screen = mobileKeyModule.mobileKeyScreen(
                for: trip.property.code,
                confirmationNumber: trip.confirmationNumber
            )
            navControl.push(TripDestination.mobileKeyScreen(view: AnyView(screen)))
        } else {
            print("Mobile key module not initialized")
        }
    }

    // ... rest of TripDetailsStaySection
}
```

### Trip Extension for Mobile Key

```swift
// Sources/MarriottTrips/Extensions/Trip+MobileKey.swift

import Foundation

extension Trip {
    /// Determines which mobile key quick action should be shown
    var mobileKeyQuickAction: QuickAction? {
        guard stay.mobileKeyService.isEligible else { return nil }

        switch stay.mobileKeyService.keyStatus {
        case .ready:
            // Show unlock action during in-stay phases only
            switch phase {
            case .dayOfArrival, .inStay, .checkOutEligible:
                return .unlockDoor
            default:
                return nil
            }
        case .requested:
            // Downloading - don't show action yet
            return nil
        case .eligible, .notEligible, .none:
            return nil
        }
    }

    var canUnlockDoor: Bool {
        mobileKeyQuickAction == .unlockDoor
    }
}
```

---

## Testing

### Test Cases

1. **Mobile Key Ready - In Stay**
   - `trip.stay.mobileKeyService.keyStatus == .ready`
   - `trip.phase == .inStay`
   - **Expected**: "Unlock Door" quick action visible as first action

2. **Mobile Key Ready - Day of Arrival**
   - `trip.stay.mobileKeyService.keyStatus == .ready`
   - `trip.phase == .dayOfArrival`
   - **Expected**: "Unlock Door" quick action visible

3. **Mobile Key Requested - Not Yet Ready**
   - `trip.stay.mobileKeyService.keyStatus == .requested`
   - **Expected**: No mobile key quick action (key downloading)

4. **Not Eligible**
   - `trip.stay.mobileKeyService.isEligible == false`
   - **Expected**: No mobile key quick action

5. **Pre-Arrival**
   - `trip.stay.mobileKeyService.keyStatus == .ready`
   - `trip.phase == .preArrival`
   - **Expected**: No mobile key quick action (not in-stay yet)

6. **Unlock Tap Behavior**
   - User taps "Unlock Door"
   - **Expected**: Navigates to mobile key screen
   - **Expected**: Mobile key screen auto-starts unlock sequence

### Preview Testing

```swift
#Preview("In Stay - Mobile Key Ready") {
    @Previewable @State var trip = TripBuilder.inStay
    trip.stay.mobileKeyService = Stay.MobileKeyService(
        isEligible: true,
        keyStatus: .ready
    )

    return TripDetailsStaySection()
        .environment(trip)
        .environment(DataStore.mockStore())
        .environment(MobileKeyEnvironment.mock(
            isBluetoothEnabled: true,
            bluetoothAuthorized: true,
            hasPasscode: true
        ))
        .hotelBrand(.sheraton)
}

#Preview("In Stay - Key Requested") {
    @Previewable @State var trip = TripBuilder.inStay
    trip.stay.mobileKeyService = Stay.MobileKeyService(
        isEligible: true,
        keyStatus: .requested
    )

    return TripDetailsStaySection()
        .environment(trip)
        .environment(DataStore.mockStore())
        .environment(MobileKeyEnvironment.mock())
        .hotelBrand(.sheraton)
}
```

---

## Migration from Current Implementation

### What Changes

| Current Implementation | New Implementation |
|----------------------|-------------------|
| Placeholder `.unlockDoor` case | Functional unlock with navigation |
| No mobile key visibility logic | Automatic quick action based on key status |
| No mobile key screen | Full mobile key screen with BLE unlock |

### What Stays the Same

| Unchanged | Notes |
|-----------|-------|
| QuickAction enum | Already has `.unlockDoor` and `.requestMobileKey` |
| Quick actions UI | Circular cards with icons remain the same |
| Navigation pattern | Uses existing `navControl.push()` |

### New Code

- `Trip+MobileKey.swift` extension (mobile key quick action logic)
- `handleUnlockDoor()` method in TripDetailsStaySection
- Mobile key screen navigation case
- Environment injection for MobileKeyEnvironment

---

## Best Practices

### 1. Environment Injection

Inject `MobileKeyEnvironment` at the TripDetails navigation level:

```swift
// ✅ Good - Inject at navigation
NavigationLink(destination: TripDetailsScreen().environment(mobileKeyModule.environment))

// ❌ Bad - Don't inject at every view
TripDetailsStaySection()
    .environment(mobileKeyEnvironment)  // Already inherited from parent
```

### 2. Quick Action Priority

Mobile key should be first in the quick actions list when available:

```swift
var availableQuickActions: [QuickAction] {
    var actions: [QuickAction] = []

    // Add mobile key FIRST (highest priority)
    if let mobileKeyAction = trip.mobileKeyQuickAction {
        actions.append(mobileKeyAction)
    }

    // Add other actions after
    actions.append(contentsOf: otherQuickActions)

    return actions
}
```

### 3. Error Handling

Let the mobile key module handle errors internally. The TripDetails screen should only:
- Check if module is initialized
- Navigate to mobile key screen
- Trust module to handle unlock flow

---

## Troubleshooting

### Issue: "Unlock Door" not showing even though key is ready

**Cause**: Mobile key quick action visibility logic incorrect

**Solution**:
1. Check `trip.stay.mobileKeyService.keyStatus == .ready`
2. Check `trip.phase` is in-stay (dayOfArrival, inStay, checkOutEligible)
3. Verify `trip.stay.mobileKeyService.isEligible == true`

### Issue: "No environment for MobileKeyEnvironment"

**Cause**: Environment not injected at navigation level

**Solution**: Add `.environment(mobileKeyModule.environment)` when pushing to TripDetailsScreen

### Issue: Tapping "Unlock Door" does nothing

**Cause**: Navigation not set up correctly

**Solution**:
1. Ensure `TripDestination.mobileKeyScreen` case exists
2. Verify destination view builder handles the case
3. Check that `mobileKeyModule` is initialized

### Issue: Mobile key module is nil

**Cause**: Module not initialized in app coordinator

**Solution**: Ensure `MobileKeyModule` is created at app launch and passed to navigation

---

## Next Steps

After integrating mobile key display into TripDetailsScreen:

1. **Test on Real Devices**: Verify BLE unlock works with actual door locks
2. **Add Analytics**: Track "Unlock Door" taps and success/failure rates
3. **Add Download Status**: Show progress indicator when key is `.requested`
4. **Add Error Recovery**: Provide "Retry" option for failed unlocks
5. **Add Key Management**: Allow users to re-download keys if needed

---

## References

- **Android Implementation**: See `ANDROID_MOBILE_KEY_IN_STAY_FLOW.md` for business logic reference
- **Check-In Integration**: See `TRIPS_MODULE_INTEGRATION_GUIDE.md` for opt-in flow
- **Mobile Key Module API**: See `EXTERNAL_MODULE_INTEGRATION.md` for public API reference
