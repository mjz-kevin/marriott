# Trips Module Integration Guide - Mobile Key Opt-In

## Document Purpose

This document provides step-by-step instructions for integrating the `MarriottMobileKey` module into the Trips module's `CheckInScreen`. It includes code examples, best practices, and minimal changes required.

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

The `CheckInScreen` currently has:
- Simple boolean toggle (`formData.useMobileKey`)
- Basic modal for accepting terms (`MobileKeyModal`)
- Basic eligibility check (`trip.stay.mobileKeyService.isEligible`)
- No device setup requirements checking
- No UI states for setup incomplete, flagged, or already requested

### Target State (After Integration)

The `CheckInScreen` will have:
- Rich opt-in UI with multiple states (available, setup incomplete, flagged, requested)
- Automatic device setup requirements checking (Bluetooth, passcode, 2FA)
- Device setup sheet for guiding users through requirements
- "How it works" educational sheet
- Seamless integration with mobile key backend services

---

## Architecture

### Module Boundaries

```
┌─────────────────────────────────────────────┐
│         Trips Module (CheckInScreen)        │
│                                             │
│  • Owns Trip data model                     │
│  • Creates MobileKeyAvailability            │
│  • Manages opt-in state                     │
│  • Handles check-in submission              │
│                                             │
│  ┌───────────────────────────────────────┐ │
│  │   MobileKeyOptInView (from module)    │ │
│  │                                       │ │
│  │  • Renders UI based on state          │ │
│  │  • Checks system requirements         │ │
│  │  • Shows setup sheet when needed      │ │
│  │  • Manages internal sheets            │ │
│  └───────────────────────────────────────┘ │
│                    ↕                        │
│          MobileKeyEnvironment               │
│       (injected via .environment())         │
└─────────────────────────────────────────────┘
```

### Key Principles

1. **Loose Coupling**: Trips module doesn't depend on internal mobile key implementation details
2. **Single Responsibility**: Mobile key module handles all mobile key UI logic
3. **Data Flow**: Trips → MobileKeyAvailability → MobileKeyOptInView → Trips (callback)
4. **State Management**: Trips owns the availability model, mobile key module reads system state

---

## Step-by-Step Integration

### Step 1: Add Module Dependency

Add `MarriottMobileKey` to the Trips module's `Package.swift`:

```swift
// In ios-dragon-module-trips/Package.swift

dependencies: [
    // Existing dependencies...
    .package(
        url: "git.marriott.com:cnexperience/ios-dragon-module-mobilekey",
        from: "1.0.0"
    )
],
targets: [
    .target(
        name: "MarriottTrips",
        dependencies: [
            // Existing dependencies...
            .product(name: "MarriottMobileKey", package: "ios-dragon-module-mobilekey")
        ]
    )
]
```

---

### Step 2: Initialize MobileKeyModule in App

The app (or Trips module) should initialize `MobileKeyModule` once at app launch:

```swift
// In the app's main coordinator or Trips module initialization

import MarriottMobileKey
import UXL
import CommonData

@MainActor
class AppCoordinator: ObservableObject {
    // Existing properties...
    let mobileKeyModule: MobileKeyModule

    init() {
        // Initialize mobile key module with dependencies
        let config = MobileKeyModuleConfiguration(
            fetcher: uxlFetcher,  // Existing UXL fetcher
            credentialManager: credentialManager,  // Existing credential manager
            plugins: [
                MobileKeyPluginOnity(),
                MobileKeyPluginVing()
                // Add MobileKeyPluginSaflok() when available
            ]
        )

        self.mobileKeyModule = MobileKeyModule(configuration: config)

        // ... rest of initialization
    }
}
```

---

### Step 3: Inject Environment into CheckInScreen

The environment must be injected when navigating to `CheckInScreen`:

```swift
// In navigation coordinator or view that presents CheckInScreen

NavigationLink(destination:
    CheckInScreen()
        .environment(trip)
        .environment(dataStore)
        .environment(mobileKeyModule.environment)  // ← Add this
) {
    Text("Check In")
}
```

---

### Step 4: Add Helper Extension to Map Trip Data

Create a helper extension to build `MobileKeyAvailability` from Trip data:

```swift
// In Trips module - Extensions/Trip+MobileKey.swift

import MarriottTrips
import MarriottMobileKey

extension Trip {
    /// Builds MobileKeyAvailability from Trip data for check-in opt-in
    func buildMobileKeyAvailability(currentOptIn: Bool = false) -> MobileKeyAvailability {
        MobileKeyAvailability(
            isAvailableAtProperty: stay.mobileKeyService.isEligible,
            isFlagged: false,  // TODO: Add fraud flag from backend if available
            flaggedMessage: "When you arrive, please stop by the front desk to enable Mobile Key.",
            hasRequested: stay.mobileKeyService.keyStatus == .requested ||
                         stay.mobileKeyService.keyStatus == .ready,
            isOptedIn: currentOptIn
        )
    }
}
```

**Note**: The `isFlagged` field should be populated from backend data if available. Check if Trip model has a fraud risk indicator field.

---

### Step 5: Update CheckInScreen

Replace the existing mobile key section in `CheckInScreen.swift`:

#### 5.1: Add import

```swift
import MarriottMobileKey  // Add this import at the top
```

#### 5.2: Add state for MobileKeyAvailability

```swift
struct CheckInScreen: View {
    // Existing properties...
    @State private var formData = CheckInFormData()

    // Add this:
    @State private var mobileKeyAvailability: MobileKeyAvailability?

    // Rest of the properties...
}
```

#### 5.3: Replace the mobile key section in body

Find the mobile key section (lines 449-495 in current code) and replace it with:

```swift
// Mobile key opt-in (lines 449-495)
if let availability = mobileKeyAvailability {
    MobileKeyOptInView(
        availability: Binding(
            get: { availability },
            set: { mobileKeyAvailability = $0 }
        ),
        onOptInChange: { isOptedIn in
            formData.useMobileKey = isOptedIn
        }
    )
}
```

#### 5.4: Initialize availability in setInitialFormData()

Update `setInitialFormData()` to create the availability model:

```swift
func setInitialFormData() {
    switch trip.phase {
    case .checkInEligible, .dayOfArrival:
        // Existing code...
        formData.useMobileKey = false

        // Add this:
        mobileKeyAvailability = trip.buildMobileKeyAvailability(
            currentOptIn: false
        )

    case .checkInModifiable:
        // Existing code...
        let isKeyRequestedOrReady = trip.stay.mobileKeyService.keyStatus == .requested ||
                                   trip.stay.mobileKeyService.keyStatus == .ready
        formData.useMobileKey = isKeyRequestedOrReady

        // Add this:
        mobileKeyAvailability = trip.buildMobileKeyAvailability(
            currentOptIn: isKeyRequestedOrReady
        )

    // ... rest of cases
    }
}
```

#### 5.5: Remove old mobile key UI code

You can now remove:
- The `MobileKeyModal` struct (lines 793-861) - replaced by mobile key module's UI
- `showMobileKeyToggle` computed property (lines 590-594)
- `mobileKeyStatus` computed property (lines 596-599)
- The `.sheetAdaptable(isPresented: $mobileKeySheetPresented)` modifier (lines 309-321)

---

### Step 6: Test Build

Build the project to ensure there are no compilation errors:

```bash
cd ~/dev/marriott/cn-ios/ios-dragon-module-trips
swift build
```

---

## Code Examples

### Complete CheckInScreen Integration (Key Sections)

```swift
import SwiftUI
import CommonUI
import MarriottMobileKey  // ← Add this

struct CheckInScreen: View {
    @Environment(DataStore.self) private var dataStore: DataStore
    @Environment(Trip.self) private var trip: Trip
    @Environment(MobileKeyEnvironment.self) private var mobileKeyEnvironment  // ← Add this

    @State private var formData = CheckInFormData()
    @State private var mobileKeyAvailability: MobileKeyAvailability?  // ← Add this

    // ... other state properties

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 0) {
                headerView
                bodyView
            }
        }
        .footerButton(Localizable.checkInTitle) {
            await checkIn()
        }
        // ... other modifiers
    }

    var bodyView: some View {
        VStack(spacing: .space.demiLarge) {
            Group {
                // Arrival time
                // ... existing code

                // Check out time
                // ... existing code

                // Mobile key - REPLACE THIS SECTION
                if let availability = mobileKeyAvailability {
                    MobileKeyOptInView(
                        availability: Binding(
                            get: { availability },
                            set: { mobileKeyAvailability = $0 }
                        ),
                        onOptInChange: { isOptedIn in
                            formData.useMobileKey = isOptedIn
                        }
                    )
                }

                // Housekeeping
                // ... existing code
            }
        }
    }

    func setInitialFormData() {
        switch trip.phase {
        case .checkInEligible, .dayOfArrival:
            formData.arrivalTime = nil
            formData.requestedCheckoutTime = nil
            formData.parking = trip.stay.parking.options.isEmpty ? .noParking : nil
            formData.housekeeping = .accepted
            formData.useMobileKey = false

            // Initialize mobile key availability
            mobileKeyAvailability = trip.buildMobileKeyAvailability(
                currentOptIn: false
            )

            // Currency setup...

        case .checkInModifiable:
            // Load existing values...
            let isKeyRequestedOrReady = trip.stay.mobileKeyService.keyStatus == .requested ||
                                       trip.stay.mobileKeyService.keyStatus == .ready
            formData.useMobileKey = isKeyRequestedOrReady

            // Initialize mobile key availability with current state
            mobileKeyAvailability = trip.buildMobileKeyAvailability(
                currentOptIn: isKeyRequestedOrReady
            )

        case .past, .cancelled:
            errorMessage = String(localized: Localizable.checkInIneligibleError)
            return
        default:
            return
        }
    }

    func checkIn() async {
        do {
            let manifest = try formData.toCheckInManifest(trip: trip)
            preferredCurrencyCode = formData.currency?.code

            let _ = try await dataStore.checkIn(trip: trip, manifest: manifest)

            navControl.push(TripDestination.checkInConfirmation(manifest: manifest))
        } catch {
            // Error handling...
        }
    }
}
```

---

## Testing

### Test Cases

1. **Happy Path - All Requirements Met**
   - Property supports mobile key
   - Bluetooth enabled and authorized
   - Device has passcode
   - 2FA enabled (if required)
   - **Expected**: Toggle visible and enabled

2. **Setup Incomplete**
   - Property supports mobile key
   - Bluetooth disabled OR not authorized
   - **Expected**: Warning icon with "Setup required" message, tap opens setup sheet

3. **Already Requested**
   - Property supports mobile key
   - `trip.stay.mobileKeyService.keyStatus == .requested`
   - **Expected**: Checkmark with "Mobile Key has been requested" message, toggle disabled

4. **Unavailable at Property**
   - `trip.stay.mobileKeyService.isEligible == false`
   - **Expected**: Mobile key section hidden

5. **Flagged User** (if applicable)
   - Property supports mobile key
   - User flagged as high fraud risk
   - **Expected**: "Front desk required" message, no toggle

### Preview Testing

Use Xcode previews to test different states:

```swift
#Preview("Check In - Mobile Key Available") {
    CheckInScreen()
        .environment(DataStore.mockStore())
        .environment(Trip.mockWithMobileKeyEligible)  // Create this mock
        .environment(MobileKeyEnvironment.mock(
            isBluetoothEnabled: true,
            bluetoothAuthorized: true,
            hasPasscode: true,
            has2FA: true
        ))
}

#Preview("Check In - Setup Incomplete") {
    CheckInScreen()
        .environment(DataStore.mockStore())
        .environment(Trip.mockWithMobileKeyEligible)
        .environment(MobileKeyEnvironment.mock(
            isBluetoothEnabled: false,
            bluetoothAuthorized: false,
            hasPasscode: false,
            has2FA: false
        ))
}
```

---

## Migration from Current Implementation

### What Changes

| Current Implementation | New Implementation |
|----------------------|-------------------|
| Simple boolean toggle | Rich multi-state UI (available, setup incomplete, flagged, requested) |
| `MobileKeyModal` for terms | Integrated setup sheet with device requirements |
| No device checks | Automatic Bluetooth, passcode, 2FA checking |
| Manual state management | Automatic state determination from environment |

### What Stays the Same

| Unchanged | Notes |
|-----------|-------|
| `formData.useMobileKey` | Still used to track user's opt-in choice |
| Check-in submission logic | No changes to `checkIn()` function |
| Data model (`CheckInManifest`) | No changes to data structures |

### Removed Code

You can safely remove:
- `MobileKeyModal` struct (lines 793-861)
- `mobileKeySheetPresented` state property (line 152)
- Sheet modifier for mobile key modal (lines 309-321)
- `showMobileKeyToggle` computed property (lines 590-594)
- `mobileKeyStatus` computed property (lines 596-599)

---

## Best Practices

### 1. Environment Injection

Always inject `MobileKeyEnvironment` at the navigation level, not at the app root. This ensures the environment is only available where needed and reduces memory footprint.

```swift
// ✅ Good - Inject at navigation
NavigationLink(destination: CheckInScreen().environment(mobileKeyModule.environment))

// ❌ Bad - Inject at app root (unnecessary overhead)
WindowGroup {
    AppRootView()
        .environment(mobileKeyModule.environment)  // Available everywhere
}
```

### 2. Availability Model Lifecycle

Create `MobileKeyAvailability` when:
- Check-in screen appears (in `setInitialFormData()`)
- Trip data is refreshed (in `.loadTask`)

Update `MobileKeyAvailability` when:
- User toggles opt-in (via callback)
- Setup sheet closes (user may have completed requirements)

### 3. Error Handling

The mobile key module handles UI errors internally (e.g., setup sheet, requirements). The Trips module should only handle check-in submission errors.

### 4. Testing Without Real Devices

Use `MobileKeyEnvironment.mock()` for testing different system states without needing physical Bluetooth devices or passcodes.

---

## Troubleshooting

### Issue: "No environment for MobileKeyEnvironment"

**Cause**: Environment not injected at navigation level

**Solution**: Ensure `mobileKeyModule.environment` is passed via `.environment()` modifier

### Issue: Mobile key section not showing

**Cause**: `mobileKeyAvailability` is nil or `isAvailableAtProperty` is false

**Solution**: Check that `trip.stay.mobileKeyService.isEligible` is true and `buildMobileKeyAvailability()` is called

### Issue: Setup sheet doesn't update state after closing

**Cause**: Parent view not refreshing availability after setup

**Solution**: Add logic to refresh `mobileKeyAvailability` when setup sheet closes (mobile key module already handles this internally)

---

## Next Steps

After integrating mobile key opt-in into CheckInScreen:

1. **Test on Real Devices**: Verify Bluetooth, passcode, and 2FA detection work correctly
2. **Add Backend Integration**: Implement mobile key registration during check-in submission (call `MobileKeyService` mutations)
3. **Add to Trip Details**: Show mobile key status and download buttons after check-in completes
4. **Add Analytics**: Track mobile key opt-in rates and setup completion

---

## References

- **Mobile Key Module Documentation**: See `docs/EXTERNAL_MODULE_INTEGRATION.md` for detailed API reference
- **Android Implementation**: See `docs/ANDROID_MOBILE_KEY_OPT_IN_FLOW.md` for business logic reference
- **iOS/Android Mapping**: See `docs/IOS_ANDROID_MAPPING.md` for implementation details
