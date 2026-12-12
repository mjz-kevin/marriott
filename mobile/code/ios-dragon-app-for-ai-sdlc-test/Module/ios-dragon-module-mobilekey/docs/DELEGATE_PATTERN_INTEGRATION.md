# Mobile Key Delegate Pattern Integration Guide

## Overview

This document explains how to integrate the MarriottMobileKey module using the **delegate pattern**, following the same architecture as the SearchCriteriaEditingDelegate pattern used between Shop and Booking modules.

### Why Use the Delegate Pattern?

1. **Loose Coupling**: Modules communicate through a protocol defined in CommonData
2. **No Direct Dependencies**: Trips module doesn't need to import MarriottMobileKey
3. **Consistent Architecture**: Follows established patterns in the codebase
4. **Testability**: Easy to mock the delegate for testing
5. **Flexibility**: Implementation can change without affecting consumers

---

## Architecture

```
┌─────────────────────────────────────────────────┐
│            CommonData (Shared Library)           │
│                                                  │
│  ┌────────────────────────────────────────────┐ │
│  │        MobileKeyDelegate Protocol          │ │
│  │  - mobileKeyOptInView()                    │ │
│  │  - mobileKeyScreen()                       │ │
│  │  - areSystemRequirementsMet()              │ │
│  └────────────────────────────────────────────┘ │
└─────────────────────────────────────────────────┘
                         ↑
                         │ implements
                         │
┌────────────────────────┴─────────────────────────┐
│        MarriottMobileKey Module                   │
│                                                   │
│  ┌─────────────────────────────────────────────┐ │
│  │      MobileKeyCoordinator                   │ │
│  │  (implements MobileKeyDelegate)             │ │
│  └─────────────────────────────────────────────┘ │
│                    │                              │
│                    │ uses                         │
│                    ▼                              │
│  ┌─────────────────────────────────────────────┐ │
│  │        MobileKeyModule                      │ │
│  │  - environment                               │ │
│  │  - plugins                                   │ │
│  │  - coordinator (lazy)                        │ │
│  └─────────────────────────────────────────────┘ │
└───────────────────────────────────────────────────┘
                         ↑
                         │ calls via delegate
                         │
┌────────────────────────┴─────────────────────────┐
│            Trips Module                          │
│                                                  │
│  CheckInScreen:                                  │
│  - Receives MobileKeyDelegate                    │
│  - Calls delegate.mobileKeyOptInView()           │
│  - Gets back AnyView to embed                    │
│                                                  │
│  TripDetailsStaySection:                         │
│  - Receives MobileKeyDelegate                    │
│  - Calls delegate.mobileKeyScreen()              │
│  - Gets back AnyView to present                  │
└──────────────────────────────────────────────────┘
```

---

## Components

### 1. MobileKeyDelegate Protocol (CommonData)

**File**: `ios-dragon-library-commondata/Sources/CommonData/Protocols/MobileKeyDelegate.swift`

```swift
@MainActor
public protocol MobileKeyDelegate: AnyObject {

    /// Get mobile key opt-in view for check-in
    func mobileKeyOptInView(
        availability: MobileKeyAvailabilityData,
        onOptInChange: @escaping (Bool) -> Void
    ) -> AnyView

    /// Get mobile key screen for unlocking
    func mobileKeyScreen(
        for propertyCode: String,
        confirmationNumber: String
    ) -> AnyView

    /// Check if system requirements are met
    func areSystemRequirementsMet() -> Bool

    /// Get detailed system requirements status
    func systemRequirementsStatus() -> [String: Bool]

    /// Refresh system state
    func refreshSystemState()
}
```

**Key Features**:
- Lives in CommonData (accessible to all modules)
- Returns `AnyView` for UI (type-erased views)
- Uses `MobileKeyAvailabilityData` (defined in CommonData)
- No dependency on MarriottMobileKey module

### 2. MobileKeyCoordinator (MobileKey Module)

**File**: `ios-dragon-module-mobilekey/Sources/MarriottMobileKey/MobileKeyCoordinator.swift`

```swift
@Observable
@MainActor
public final class MobileKeyCoordinator: MobileKeyDelegate {
    private let mobileKeyModule: MobileKeyModule

    public init(mobileKeyModule: MobileKeyModule) {
        self.mobileKeyModule = mobileKeyModule
    }

    public func mobileKeyOptInView(
        availability: MobileKeyAvailabilityData,
        onOptInChange: @escaping (Bool) -> Void
    ) -> AnyView {
        // Convert CommonData model to module model
        // Create and return view
    }

    public func mobileKeyScreen(
        for propertyCode: String,
        confirmationNumber: String
    ) -> AnyView {
        // Create and return mobile key screen
    }

    // ... other delegate methods
}
```

**Key Features**:
- Implements `MobileKeyDelegate`
- Wraps `MobileKeyModule`
- Converts between CommonData models and module models
- Returns type-erased views (`AnyView`)

### 3. MobileKeyModule (MobileKey Module)

**File**: `ios-dragon-module-mobilekey/Sources/MarriottMobileKey/MobileKeyModule.swift`

```swift
public class MobileKeyModule {
    public let configuration: MobileKeyModuleConfiguration
    let environment: MobileKeyEnvironment

    /// Coordinator for cross-module communication
    @MainActor
    public private(set) lazy var coordinator: MobileKeyCoordinator = {
        MobileKeyCoordinator(mobileKeyModule: self)
    }()

    // ... rest of module
}
```

**Key Features**:
- Exposes `coordinator` property
- Lazy initialization (only created when needed)
- Public read, private write (`private(set)`)

---

## Integration Steps

### Step 1: Pass Delegate to Trips Module

At app level, pass the coordinator to the trips module:

```swift
// App Coordinator or Root View
@MainActor
class AppCoordinator: ObservableObject {
    let mobileKeyModule: MobileKeyModule
    let tripsModule: TripsModule

    init() {
        // Initialize mobile key module
        let mobileKeyConfig = MobileKeyModuleConfiguration(...)
        self.mobileKeyModule = MobileKeyModule(configuration: mobileKeyConfig)

        // Pass coordinator to trips module
        self.tripsModule = TripsModule(
            mobileKeyDelegate: mobileKeyModule.coordinator
        )
    }
}
```

### Step 2: Store Delegate in Trips Module

```swift
// In Trips Module
public class TripsModule {
    private let mobileKeyDelegate: MobileKeyDelegate?

    public init(mobileKeyDelegate: MobileKeyDelegate? = nil) {
        self.mobileKeyDelegate = mobileKeyDelegate
    }

    // Provide delegate to views
    @ViewBuilder
    public func checkInScreen() -> some View {
        CheckInScreen(mobileKeyDelegate: mobileKeyDelegate)
    }

    @ViewBuilder
    public func tripDetailsScreen() -> some View {
        TripDetailsScreen(mobileKeyDelegate: mobileKeyDelegate)
    }
}
```

### Step 3: Use Delegate in CheckInScreen

```swift
// CheckInScreen.swift (Trips Module)
struct CheckInScreen: View {
    let mobileKeyDelegate: MobileKeyDelegate?

    @State private var mobileKeyAvailability: MobileKeyAvailabilityData?

    var body: some View {
        ScrollView {
            VStack {
                // ... other check-in fields

                // Mobile key opt-in section
                if let availability = mobileKeyAvailability,
                   let delegate = mobileKeyDelegate {

                    // Get view from delegate
                    delegate.mobileKeyOptInView(
                        availability: availability,
                        onOptInChange: { isOptedIn in
                            formData.useMobileKey = isOptedIn
                        }
                    )
                }
            }
        }
    }

    func setInitialFormData() {
        // Create availability data
        mobileKeyAvailability = MobileKeyAvailabilityData(
            isAvailableAtProperty: trip.stay.mobileKeyService.isEligible,
            isFlagged: false,
            hasRequested: false,
            isOptedIn: false
        )
    }
}
```

### Step 4: Use Delegate in TripDetailsStaySection

```swift
// TripDetailsStaySection.swift (Trips Module)
struct TripDetailsStaySection: View {
    let mobileKeyDelegate: MobileKeyDelegate?

    @Environment(Trip.self) private var trip: Trip
    @Environment(\.navControl) private var navControl

    func perform(_ action: QuickAction) {
        switch action {
        case .unlockDoor:
            handleUnlockDoor()
        // ... other cases
        }
    }

    private func handleUnlockDoor() {
        guard let delegate = mobileKeyDelegate else {
            print("Mobile key delegate not available")
            return
        }

        // Get mobile key screen from delegate
        let mobileKeyScreen = delegate.mobileKeyScreen(
            for: trip.property.code,
            confirmationNumber: trip.confirmationNumber
        )

        // Navigate to the screen
        navControl.push(TripDestination.mobileKeyScreen(view: mobileKeyScreen))
    }
}
```

---

## Comparison: Environment vs Delegate Pattern

### Previous Approach (Environment-Based)

```swift
// ❌ Old: Direct environment injection
struct CheckInScreen: View {
    @Environment(MobileKeyEnvironment.self) private var mobileKeyEnvironment

    var body: some View {
        MobileKeyOptInView(...)
            .environment(mobileKeyEnvironment)  // Direct dependency
    }
}
```

**Drawbacks**:
- Trips module must import MarriottMobileKey
- Direct dependency on mobile key module
- Harder to test (must provide full environment)
- Environment must be injected at every level

### New Approach (Delegate-Based)

```swift
// ✅ New: Delegate pattern
struct CheckInScreen: View {
    let mobileKeyDelegate: MobileKeyDelegate?  // Protocol from CommonData

    var body: some View {
        if let delegate = mobileKeyDelegate {
            delegate.mobileKeyOptInView(...)  // Get view via delegate
        }
    }
}
```

**Benefits**:
- Trips module only imports CommonData (already a dependency)
- No direct dependency on mobile key module
- Easy to test (just mock the delegate)
- Single injection point at module level

---

## Testing

### Mock Delegate for Tests

```swift
// TestMobileKeyDelegate.swift (in Trips module tests)
@MainActor
class MockMobileKeyDelegate: MobileKeyDelegate {

    var optInViewCallCount = 0
    var mobileKeyScreenCallCount = 0

    func mobileKeyOptInView(
        availability: MobileKeyAvailabilityData,
        onOptInChange: @escaping (Bool) -> Void
    ) -> AnyView {
        optInViewCallCount += 1
        return AnyView(Text("Mock Opt-In View"))
    }

    func mobileKeyScreen(
        for propertyCode: String,
        confirmationNumber: String
    ) -> AnyView {
        mobileKeyScreenCallCount += 1
        return AnyView(Text("Mock Mobile Key Screen"))
    }

    func areSystemRequirementsMet() -> Bool {
        return true
    }

    func systemRequirementsStatus() -> [String: Bool] {
        return ["bluetooth": true, "passcode": true]
    }

    func refreshSystemState() {}
}

// In tests
func testCheckInWithMobileKey() {
    let mockDelegate = MockMobileKeyDelegate()
    let checkInScreen = CheckInScreen(mobileKeyDelegate: mockDelegate)

    // Test interactions...
    XCTAssertEqual(mockDelegate.optInViewCallCount, 1)
}
```

---

## Migration Guide

### From Environment-Based to Delegate-Based

1. **Remove Environment Imports**:
   ```swift
   // Remove this:
   @Environment(MobileKeyEnvironment.self) private var mobileKeyEnvironment
   ```

2. **Add Delegate Parameter**:
   ```swift
   // Add this:
   let mobileKeyDelegate: MobileKeyDelegate?
   ```

3. **Update View Creation**:
   ```swift
   // Old:
   MobileKeyOptInView(availability: $availability, onOptInChange: { ... })
       .environment(mobileKeyEnvironment)

   // New:
   delegate?.mobileKeyOptInView(availability: availability, onOptInChange: { ... })
   ```

4. **Update Module Initialization**:
   ```swift
   // Old:
   CheckInScreen()
       .environment(mobileKeyModule.environment)

   // New:
   CheckInScreen(mobileKeyDelegate: mobileKeyModule.coordinator)
   ```

---

## Best Practices

### 1. Always Check for Nil Delegate

```swift
// ✅ Good: Check for nil
if let delegate = mobileKeyDelegate {
    let view = delegate.mobileKeyOptInView(...)
}

// ❌ Bad: Force unwrap
let view = mobileKeyDelegate!.mobileKeyOptInView(...)
```

### 2. Pass Delegate at Module Level

```swift
// ✅ Good: Pass at module level
TripsModule(mobileKeyDelegate: coordinator)

// ❌ Bad: Pass to every view individually
CheckInScreen(delegate: coordinator)
TripDetailsScreen(delegate: coordinator)
// ... many views
```

### 3. Use AnyView for Type Erasure

```swift
// ✅ Good: Return AnyView
func mobileKeyOptInView(...) -> AnyView {
    return AnyView(MobileKeyOptInView(...))
}

// ❌ Bad: Expose concrete type
func mobileKeyOptInView(...) -> MobileKeyOptInView {
    // This creates a direct dependency
}
```

---

## Summary

### Key Points

- **Protocol in CommonData**: `MobileKeyDelegate` defines the interface
- **Coordinator in MobileKey Module**: `MobileKeyCoordinator` implements the protocol
- **Delegate in Trips Module**: Views receive the delegate and call its methods
- **No Direct Dependencies**: Trips only depends on CommonData, not MarriottMobileKey

### Files Changed

- `CommonData/Protocols/MobileKeyDelegate.swift` (new)
- `MarriottMobileKey/MobileKeyCoordinator.swift` (new)
- `MarriottMobileKey/MobileKeyModule.swift` (add coordinator property)
- Trips module views (receive and use delegate)

### Benefits

✅ Loose coupling between modules
✅ Easy to test with mock delegates
✅ Follows established architectural patterns
✅ No circular dependencies
✅ Implementation details hidden from consumers
