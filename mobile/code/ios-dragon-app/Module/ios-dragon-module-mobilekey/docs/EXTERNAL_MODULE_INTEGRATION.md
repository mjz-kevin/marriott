# External Module Integration Guide - MarriottMobileKey

## Document Purpose

This document explains how external modules (such as a CheckIn module) integrate with the `MarriottMobileKey` module to display mobile key opt-in UI and access mobile key functionality.

**Target Audience**: iOS developers building features that need to incorporate mobile key functionality (check-in, trip details, key management, etc.)

---

## Table of Contents

1. [Module Overview](#module-overview)
2. [Integration Points](#integration-points)
3. [Module Initialization](#module-initialization)
4. [Check-In Integration Example](#check-in-integration-example)
5. [Available Views & Components](#available-views--components)
6. [Environment Access Patterns](#environment-access-patterns)
7. [Data Flow](#data-flow)
8. [Error Handling](#error-handling)
9. [Testing Integration](#testing-integration)
10. [Code Examples](#code-examples)

---

## Module Overview

### What is MarriottMobileKey?

`MarriottMobileKey` is a Swift Package Module that provides:
- Mobile key opt-in UI (cards, sheets, device setup flows)
- Mobile key management screens (key display, unlock, share)
- Device setup requirement checks (Bluetooth, passcode, 2FA)
- Vendor plugin architecture (Onity, Ving, Saflok)
- GraphQL service integration for backend communication

### Module Architecture

```
MarriottMobileKey (Swift Package)
├── MobileKeyModule (main entry point)
│   ├── Configuration (dependencies injection)
│   ├── mainView() → ContentView
│   ├── mobileKeyScreen() → MobileKeyScreen
│   └── viewModel() → MobileKeyVendorViewModel
│
├── MobileKeyEnvironment (observable state)
│   ├── System requirement checks
│   ├── Bluetooth monitoring
│   ├── Plugin management
│   └── Device ID tracking
│
├── Models
│   ├── MobileKey
│   ├── MobileKeyAvailability (eligibility + opt-in state)
│   ├── MobileKeyError
│   └── MobileKeyStatus enums
│
├── Services
│   └── MobileKeyService (GraphQL integration)
│
├── Views
│   ├── RequestKey (opt-in card, setup sheet)
│   ├── KeyManager (key screen, unlock UI)
│   └── ShareKey (sharing flows)
│
└── Vendors (plugins)
    ├── MobileKeyPlugin (protocol)
    ├── MobileKeyPluginOnity
    ├── MobileKeyPluginVing
    └── MobileKeyPluginMock
```

---

## Integration Points

External modules interact with `MarriottMobileKey` at these integration points:

### 1. Check-In Flow Integration

**Use Case**: Display mobile key opt-in card during online check-in

**Integration Points**:
- Embed `MobileKeyOptInView` in check-in page one
- Create `MobileKeyAvailability` model from trip data
- Handle opt-in toggle changes
- Open device setup sheet if requirements incomplete

**File Reference**: `Views/RequestKey/MobileKeyOptInView.swift`

---

### 2. Trip Details Integration

**Use Case**: Show mobile key status and download buttons in trip details

**Integration Points**:
- Display `MobileKeyScreen` for active keys
- Check `MobileKeyStatus` to determine UI state
- Trigger key sync when status changes to `.ready`

**File Reference**: `Views/KeyManager/MobileKeyScreen.swift`

---

### 3. Settings/Profile Integration

**Use Case**: Device setup management in settings

**Integration Points**:
- Embed `MobileKeySetupView` in settings
- Monitor `MobileKeyEnvironment.hasAllRequirements`
- Show setup completion status

**File Reference**: `Views/RequestKey/MobileKeySetupView.swift`

---

### 4. Deep Link Integration

**Use Case**: Navigate to mobile key setup from push notification

**Integration Points**:
- Use `MobileKeyModule.mobileKeyScreen()`
- Pass property code and confirmation number
- Handle navigation from notification

---

## Module Initialization

### Step 1: Add Dependency

Add `MarriottMobileKey` to your module's `Package.swift`:

```swift
dependencies: [
    .package(url: "git.marriott.com:cnexperience/ios-dragon-module-mobilekey", from: "1.0.0")
],
targets: [
    .target(
        name: "YourModule",
        dependencies: [
            .product(name: "MarriottMobileKey", package: "ios-dragon-module-mobilekey")
        ]
    )
]
```

---

### Step 2: Create Module Configuration

Initialize `MobileKeyModule` with required dependencies:

```swift
import MarriottMobileKey
import UXL  // For GraphQL fetcher
import CommonData  // For credential manager

// 1. Create plugins
let onityPlugin = MobileKeyPluginOnity()
let vingPlugin = MobileKeyPluginVing()
let mockPlugin = MobileKeyPluginMock()  // For testing

// 2. Configure module
let config = MobileKeyModuleConfiguration(
    fetcher: uxlFetcher,               // UXLFetcher for GraphQL
    credentialManager: credentialManager,  // CredentialManager for device ID
    plugins: [onityPlugin, vingPlugin]
)

// 3. Initialize module
let mobileKeyModule = MobileKeyModule(configuration: config)
```

**File Reference**: `MobileKeyModule.swift:20-36`

---

### Step 3: Store Module Instance

Store the module instance for later use:

```swift
@MainActor
class AppCoordinator {
    let mobileKeyModule: MobileKeyModule

    init() {
        self.mobileKeyModule = MobileKeyModule(configuration: config)
    }
}
```

---

### Step 4: Inject Environment

Inject `MobileKeyEnvironment` into your SwiftUI views:

```swift
struct MyView: View {
    let mobileKeyModule: MobileKeyModule

    var body: some View {
        SomeView()
            .environment(mobileKeyModule.configuration.environment)
    }
}
```

---

## Check-In Integration Example

### Complete Check-In Flow with Mobile Key

```swift
import SwiftUI
import MarriottMobileKey

struct CheckInPageOne: View {
    let tripDetails: TripDetailsModel
    let mobileKeyModule: MobileKeyModule

    @State private var mobileKeyAvailability: MobileKeyAvailability
    @State private var showSetupSheet = false

    var body: some View {
        ScrollView {
            VStack(spacing: 16) {
                // Other check-in fields (room preferences, arrival time, etc.)
                RoomPreferencesCard()
                ArrivalTimeCard()

                // Mobile key opt-in card
                MobileKeyOptInView(
                    availability: $mobileKeyAvailability,
                    showSetupSheet: $showSetupSheet
                )
            }
            .sheet(isPresented: $showSetupSheet) {
                MobileKeySetupView()
                    .environment(mobileKeyModule.configuration.environment)
            }
        }
        .toolbar {
            ToolbarItem(placement: .primaryAction) {
                Button("Continue") {
                    continueToPageTwo()
                }
            }
        }
    }

    private func continueToPageTwo() {
        // If user opted in, save selection
        if mobileKeyAvailability.isOptedIn {
            // Store opt-in selection
            checkInSelections.mobileKeyRequested = true
        }

        // Navigate to page two
        navigationCoordinator.push(.checkInPageTwo)
    }
}
```

**Key Points**:
1. Create `MobileKeyAvailability` model from trip data
2. Pass as `@Binding` to `MobileKeyOptInView`
3. Inject environment for device setup sheet
4. Read `isOptedIn` state when user continues

---

### Building MobileKeyAvailability from Trip Data

```swift
import MarriottMobileKey

extension TripDetailsModel {
    func buildMobileKeyAvailability(
        environment: MobileKeyEnvironment
    ) -> MobileKeyAvailability {
        MobileKeyAvailability(
            isAvailableAtProperty: self.mobileKeySupported,
            isFlagged: self.isUserFraudRisk,
            flaggedMessage: "Please visit the front desk to receive your mobile key",
            hasRequested: self.roomDetails.mobileKeyStatus != nil,
            isOptedIn: false  // Initial state
        )
    }
}

// Usage in CheckInPageOne
init(tripDetails: TripDetailsModel, mobileKeyModule: MobileKeyModule) {
    self.tripDetails = tripDetails
    self.mobileKeyModule = mobileKeyModule

    // Build availability model
    self._mobileKeyAvailability = State(
        initialValue: tripDetails.buildMobileKeyAvailability(
            environment: mobileKeyModule.configuration.environment
        )
    )
}
```

**File Reference**: `Models/MobileKeyAvailability.swift`

---

### Handling Device Setup Return

When user returns from device setup, refresh the availability state:

```swift
struct CheckInPageOne: View {
    @State private var mobileKeyAvailability: MobileKeyAvailability
    @State private var showSetupSheet = false

    var body: some View {
        // ... UI code

        .sheet(isPresented: $showSetupSheet) {
            MobileKeySetupView()
                .environment(mobileKeyModule.configuration.environment)
                .onDisappear {
                    // Refresh availability when setup sheet closes
                    refreshMobileKeyAvailability()
                }
        }
    }

    private func refreshMobileKeyAvailability() {
        // Rebuild availability model to reflect updated setup status
        mobileKeyAvailability = tripDetails.buildMobileKeyAvailability(
            environment: mobileKeyModule.configuration.environment
        )
    }
}
```

---

## Available Views & Components

### 1. MobileKeyOptInView

**Purpose**: Mobile key opt-in card for check-in flow

**Usage**:
```swift
MobileKeyOptInView(
    availability: $mobileKeyAvailability,
    showSetupSheet: $showSetupSheet
)
```

**Parameters**:
- `availability: Binding<MobileKeyAvailability>` - Availability model (read/write)
- `showSetupSheet: Binding<Bool>` - Controls device setup sheet presentation

**Displayed States**:
- Available: Toggle to opt in
- Setup Incomplete: Warning with tap to open setup
- Flagged: "Front desk required" message
- Already Requested: Checkmark with confirmation message
- Unavailable: Hidden

**File Reference**: `Views/RequestKey/MobileKeyOptInView.swift`

---

### 2. MobileKeySetupView

**Purpose**: Device setup requirements sheet

**Usage**:
```swift
.sheet(isPresented: $showSetupSheet) {
    MobileKeySetupView()
        .environment(mobileKeyModule.configuration.environment)
}
```

**Environment Required**: Yes - needs `MobileKeyEnvironment` for requirement checks

**Features**:
- Shows checklist of requirements
- Links to system settings for Bluetooth/passcode
- Displays success state when all requirements met
- "Done" button to dismiss

**File Reference**: `Views/RequestKey/MobileKeySetupView.swift`

---

### 3. MobileKeyScreen

**Purpose**: Display active mobile key with unlock functionality

**Usage**:
```swift
let view = mobileKeyModule.mobileKeyScreen(
    for: propertyCode,
    confirmationNumber: confirmationNumber
)

NavigationLink(destination: view) {
    Text("View Mobile Key")
}
```

**Parameters**:
- `propertyCode: String` - Property code for key
- `confirmationNumber: String` - Reservation confirmation number

**Features**:
- Displays room number and key status
- Unlock button with animation
- Share key functionality
- Room directions link

**File Reference**: `Views/KeyManager/MobileKeyScreen.swift`

---

### 4. HowMobileKeyWorksSheet

**Purpose**: Educational content about mobile key

**Usage**:
```swift
.sheet(isPresented: $showHowItWorks) {
    HowMobileKeyWorksSheet()
}
```

**Features**:
- Explains mobile key benefits
- Step-by-step usage instructions
- Where mobile key works
- Dismiss button

**File Reference**: `Views/RequestKey/HowMobileKeyWorks.swift`

---

## Environment Access Patterns

### Accessing MobileKeyEnvironment

```swift
import SwiftUI
import MarriottMobileKey

struct MyView: View {
    @Environment(MobileKeyEnvironment.self) private var mobileKeyEnvironment

    var body: some View {
        VStack {
            // Check Bluetooth state
            if mobileKeyEnvironment.bluetoothState.bluetoothState != .poweredOn {
                Text("Bluetooth is off")
            }

            // Check passcode
            if !mobileKeyEnvironment.hasPasscode {
                Text("Device passcode required")
            }

            // Check all requirements
            if mobileKeyEnvironment.hasAllRequirements {
                Text("Device setup complete")
            }
        }
    }
}
```

**File Reference**: `MobileKeyEnvironment.swift`

---

### Available Environment Properties

| Property | Type | Description |
|----------|------|-------------|
| `bluetoothState` | `BluetoothStateInfo` | Bluetooth state and permission status |
| `hasPasscode` | `Bool` | Device has passcode/biometric configured |
| `hasTwoFactorAuth` | `Bool` | User has 2FA enabled (stub) |
| `hasAllRequirements` | `Bool` | All setup requirements met |
| `priorityRequirement` | `SystemRequirement?` | Next requirement to complete (priority order) |
| `deviceId` | `String` | Device UUID for registration |

**File Reference**: `MobileKeyEnvironment.swift:103-153`

---

### Monitoring Bluetooth State

```swift
struct BluetoothMonitorView: View {
    @Environment(MobileKeyEnvironment.self) private var environment

    var body: some View {
        VStack {
            switch environment.bluetoothState.bluetoothState {
            case .poweredOn:
                Text("Bluetooth is on")
            case .poweredOff:
                Text("Turn on Bluetooth")
                Button("Open Settings") {
                    openBluetoothSettings()
                }
            case .unauthorized:
                Text("Grant Bluetooth permission")
                Button("Grant Permission") {
                    requestBluetoothPermission()
                }
            default:
                Text("Bluetooth unavailable")
            }
        }
    }
}
```

---

## Data Flow

### Check-In Opt-In Flow

```
1. External CheckIn Module
    ↓
2. Fetch trip details from backend
   TripDetailsModel {
       mobileKeySupported: true
       roomDetails.mobileKeyStatus: null
       isUserFraudRisk: false
   }
    ↓
3. Build MobileKeyAvailability
   MobileKeyAvailability {
       isAvailableAtProperty: true
       isFlagged: false
       hasRequested: false
       isOptedIn: false
   }
    ↓
4. Pass to MobileKeyOptInView
   View displays: Available (toggle enabled)
    ↓
5. User toggles ON
   availability.isOptedIn = true
    ↓
6. Check setup requirements
   If !environment.hasAllRequirements:
       Show setup sheet
   Else:
       Allow continue
    ↓
7. User completes setup (if needed)
   Returns to check-in
   View refreshes: Toggle now enabled
    ↓
8. User continues check-in
   CheckIn module reads: availability.isOptedIn == true
    ↓
9. Submit check-in with mobile key request
   Call backend mutation: createDigitalKey()
    ↓
10. Backend processes request
    Frontend receives confirmation
    ↓
11. [Later] Front desk assigns key
    Trip status updates: mobileKeyStatus = "KEY_READY"
    ↓
12. User downloads key
    Call: mobileKeyModule.viewModel(for: vendor).syncKeys()
```

---

### Key Download Flow

```
1. Backend updates trip
   roomDetails.mobileKeyStatus = "KEY_READY"
    ↓
2. Push notification sent to device
   "Your mobile key is ready"
    ↓
3. User taps notification
   Navigate to trip details
    ↓
4. Trip details screen checks status
   if mobileKeyStatus == .ready:
       Show "Download Key" button
    ↓
5. User taps "Download Key"
   Call: viewModel.syncKeys()
    ↓
6. Plugin syncs with vendor cloud
   Keys downloaded to device
    ↓
7. Report download success
   Call: service.updateDigitalKeyDownload()
    ↓
8. Update UI
   Show "View Key" button
   Navigate to MobileKeyScreen
```

---

### Unlock Flow

```
1. User on MobileKeyScreen
   Taps "Unlock Door"
    ↓
2. Call: plugin.unlock(confirmationNumber)
    ↓
3. Plugin starts BLE scanning
   Searching for nearby locks
    ↓
4. Lock discovered
   RSSI: -60 dBm (in range)
    ↓
5. Plugin sends unlock command
   Lock validates key, unlocks
    ↓
6. Success result returned
   UI shows "Door Unlocked" animation
    ↓
7. Report unlock success
   Call: service.updateDigitalKeyUsed()
```

---

## Error Handling

### Common Error Scenarios

#### 1. Setup Requirements Not Met

```swift
struct CheckInPageOne: View {
    @Environment(MobileKeyEnvironment.self) private var environment

    func handleContinue() {
        // Check if user opted in but setup incomplete
        if mobileKeyAvailability.isOptedIn && !environment.hasAllRequirements {
            // Show setup sheet
            showSetupSheet = true
            return
        }

        // Continue with check-in
        submitCheckIn()
    }
}
```

---

#### 2. Device Registration Fails

```swift
do {
    let token = try await service.fetchRegistrationToken(
        propertyCode: propertyCode,
        vendor: .onity
    )

    try await plugin.registerDevice(token: token)

} catch let error as MobileKeyError {
    // Show user-friendly error
    showError(message: "Unable to register device. Please try again.")

} catch {
    // Unknown error
    showError(message: "An error occurred. Please contact support.")
}
```

---

#### 3. Key Download Fails

```swift
func downloadKey() async {
    do {
        let result = try await viewModel.syncKeys()

        if case .success(let keys) = result {
            // Keys downloaded
            showKeyScreen()
        } else {
            // No keys found
            showError(message: "No mobile key available yet. Please try again later.")
        }

    } catch {
        // Download failed
        showError(message: "Unable to download key. Check your internet connection.")
    }
}
```

---

#### 4. Unlock Fails

```swift
func unlockDoor() async {
    do {
        let result = try await plugin.unlock(confirmationNumber: confirmationNumber)

        switch result {
        case .success:
            showSuccess(message: "Door unlocked")

        case .timeout:
            showError(message: "No lock found nearby. Move closer to the door.")

        case .keyExpired:
            showError(message: "Your key has expired. Please request a new key.")

        case .unauthorized:
            showError(message: "Key does not match this lock.")
        }

    } catch {
        showError(message: "Unable to unlock door. Please try again.")
    }
}
```

**File Reference**: `Models/MobileKeyError.swift`

---

## Testing Integration

### Using MockMobileKeyService

```swift
import MarriottMobileKey

// Create mock service for testing
let mockService = MockMobileKeyService()

let config = MobileKeyModuleConfiguration(
    fetcher: mockFetcher,
    credentialManager: mockCredentialManager,
    plugins: [MobileKeyPluginMock()]
)

let mobileKeyModule = MobileKeyModule(configuration: config)
```

---

### Testing Opt-In UI States

```swift
import XCTest
import MarriottMobileKey

class MobileKeyOptInTests: XCTestCase {
    func testAvailableState() {
        let availability = MobileKeyAvailability(
            isAvailableAtProperty: true,
            isFlagged: false,
            flaggedMessage: "",
            hasRequested: false,
            isOptedIn: false
        )

        let state = availability.determineOptInState()
        XCTAssertEqual(state, .available(isOptedIn: false))
    }

    func testFlaggedState() {
        let availability = MobileKeyAvailability(
            isAvailableAtProperty: true,
            isFlagged: true,
            flaggedMessage: "Front desk required",
            hasRequested: false,
            isOptedIn: false
        )

        let state = availability.determineOptInState()
        if case .flagged(let message) = state {
            XCTAssertEqual(message, "Front desk required")
        } else {
            XCTFail("Expected flagged state")
        }
    }
}
```

---

### UI Testing with SwiftUI Previews

```swift
import SwiftUI
import MarriottMobileKey

#Preview("Available State") {
    let availability = MobileKeyAvailability(
        isAvailableAtProperty: true,
        isFlagged: false,
        flaggedMessage: "",
        hasRequested: false,
        isOptedIn: false
    )

    MobileKeyOptInCard(
        state: .available(isOptedIn: false),
        onToggle: { _ in },
        onSetupTapped: {},
        onHowItWorksTapped: {}
    )
    .padding()
}

#Preview("Setup Incomplete") {
    MobileKeyOptInCard(
        state: .setupIncomplete,
        onToggle: { _ in },
        onSetupTapped: {},
        onHowItWorksTapped: {}
    )
    .padding()
}
```

**File Reference**: `Views/RequestKey/MobileKeyOptInCard.swift`

---

## Code Examples

### Complete Check-In Module Integration

```swift
import SwiftUI
import MarriottMobileKey

// MARK: - CheckIn Module

struct CheckInModule {
    let mobileKeyModule: MobileKeyModule

    func checkInView(for trip: TripDetailsModel) -> some View {
        CheckInCoordinator(
            trip: trip,
            mobileKeyModule: mobileKeyModule
        )
    }
}

// MARK: - CheckIn Coordinator

struct CheckInCoordinator: View {
    let trip: TripDetailsModel
    let mobileKeyModule: MobileKeyModule

    @State private var currentPage: CheckInPage = .pageOne
    @State private var selections = CheckInSelections()

    var body: some View {
        NavigationStack {
            switch currentPage {
            case .pageOne:
                CheckInPageOne(
                    trip: trip,
                    selections: $selections,
                    mobileKeyModule: mobileKeyModule,
                    onContinue: { currentPage = .pageTwo }
                )

            case .pageTwo:
                CheckInPageTwo(
                    trip: trip,
                    selections: selections,
                    onSubmit: submitCheckIn
                )
            }
        }
        .environment(mobileKeyModule.configuration.environment)
    }

    private func submitCheckIn() async {
        // Submit check-in with mobile key selection
        if selections.mobileKeyRequested {
            await requestMobileKey()
        }

        // Continue with check-in submission...
    }

    private func requestMobileKey() async {
        do {
            // 1. Fetch registration token
            let token = try await mobileKeyModule.configuration.service.fetchRegistrationToken(
                propertyCode: trip.propertyCode,
                vendor: trip.lockVendor.toDigitalKeyVendorType()
            )

            // 2. Register device with vendor
            let plugin = mobileKeyModule.configuration.environment.plugin(for: trip.lockVendor)
            try await plugin?.registerDevice(token: token)

            // 3. Confirm registration with backend
            try await mobileKeyModule.configuration.service.confirmDeviceRegistration(
                // TODO: Pass proper parameters
            )

            // 4. Create digital key request
            try await mobileKeyModule.configuration.service.createDigitalKey(
                // TODO: Pass proper parameters
            )

        } catch {
            // Handle error - show retry dialog
            showMobileKeyError(error)
        }
    }
}

// MARK: - CheckIn Page One

struct CheckInPageOne: View {
    let trip: TripDetailsModel
    @Binding var selections: CheckInSelections
    let mobileKeyModule: MobileKeyModule
    let onContinue: () -> Void

    @State private var mobileKeyAvailability: MobileKeyAvailability
    @State private var showSetupSheet = false

    init(
        trip: TripDetailsModel,
        selections: Binding<CheckInSelections>,
        mobileKeyModule: MobileKeyModule,
        onContinue: @escaping () -> Void
    ) {
        self.trip = trip
        self._selections = selections
        self.mobileKeyModule = mobileKeyModule
        self.onContinue = onContinue

        // Build initial availability
        self._mobileKeyAvailability = State(
            initialValue: trip.buildMobileKeyAvailability(
                environment: mobileKeyModule.configuration.environment
            )
        )
    }

    var body: some View {
        ScrollView {
            VStack(spacing: 20) {
                // Room preferences, arrival time, etc.
                RoomPreferencesSection()
                ArrivalTimeSection()

                // Mobile key opt-in
                MobileKeyOptInView(
                    availability: $mobileKeyAvailability,
                    showSetupSheet: $showSetupSheet
                )
                .onChange(of: mobileKeyAvailability.isOptedIn) { _, isOptedIn in
                    selections.mobileKeyRequested = isOptedIn
                }
            }
            .padding()
        }
        .navigationTitle("Check In")
        .toolbar {
            ToolbarItem(placement: .primaryAction) {
                Button("Continue") {
                    handleContinue()
                }
            }
        }
        .sheet(isPresented: $showSetupSheet) {
            MobileKeySetupView()
                .environment(mobileKeyModule.configuration.environment)
                .onDisappear {
                    refreshAvailability()
                }
        }
    }

    @Environment(MobileKeyEnvironment.self) private var environment

    private func handleContinue() {
        // Check if opted in but setup incomplete
        if mobileKeyAvailability.isOptedIn && !environment.hasAllRequirements {
            showSetupSheet = true
            return
        }

        onContinue()
    }

    private func refreshAvailability() {
        mobileKeyAvailability = trip.buildMobileKeyAvailability(
            environment: mobileKeyModule.configuration.environment
        )
    }
}

// MARK: - Data Models

struct CheckInSelections {
    var roomPreferences: [String] = []
    var arrivalTime: Date?
    var mobileKeyRequested: Bool = false
}

enum CheckInPage {
    case pageOne
    case pageTwo
}

// MARK: - Extensions

extension TripDetailsModel {
    func buildMobileKeyAvailability(
        environment: MobileKeyEnvironment
    ) -> MobileKeyAvailability {
        MobileKeyAvailability(
            isAvailableAtProperty: self.mobileKeySupported,
            isFlagged: self.isUserFraudRisk,
            flaggedMessage: "Please visit the front desk to receive your mobile key",
            hasRequested: self.roomDetails.mobileKeyStatus != nil,
            isOptedIn: false
        )
    }

    var lockVendor: MobileKeyVendor {
        switch self.roomDetails.lockVendorName {
        case "Onity": return .onity
        case "Ving": return .ving
        case "Saflok": return .saflok
        default: return .onity
        }
    }
}

extension MobileKeyVendor {
    func toDigitalKeyVendorType() -> DigitalKeyVendorType {
        switch self {
        case .onity: return .onity
        case .ving: return .ving
        case .saflok: return .saflok
        }
    }
}
```

---

## Summary: Integration Checklist

### For Check-In Module

- [ ] Add `MarriottMobileKey` dependency to Package.swift
- [ ] Initialize `MobileKeyModule` with configuration
- [ ] Build `MobileKeyAvailability` from trip details
- [ ] Embed `MobileKeyOptInView` in check-in page one
- [ ] Inject `MobileKeyEnvironment` for device setup sheet
- [ ] Handle opt-in toggle changes
- [ ] Refresh availability after setup sheet dismissal
- [ ] Submit mobile key request with check-in
- [ ] Handle device registration errors
- [ ] Report analytics events

### For Trip Details Module

- [ ] Check `mobileKeyStatus` for key availability
- [ ] Show "Download Key" button when status is `.ready`
- [ ] Call `viewModel.syncKeys()` to download keys
- [ ] Navigate to `MobileKeyScreen` to display key
- [ ] Handle download errors with retry

### For Settings Module

- [ ] Embed `MobileKeySetupView` in settings
- [ ] Monitor `environment.hasAllRequirements`
- [ ] Show setup completion status
- [ ] Link to detailed requirement sheets

---

## Additional Resources

### Related Documentation

- `KEY_DESIGN.md` - Architecture and design decisions
- `MOBILE_KEY_FLOW.md` - Complete mobile key flow (Android reference)
- `ANDROID_MOBILE_KEY_OPT_IN_FLOW.md` - Android business use cases
- `IOS_ANDROID_MAPPING.md` - Implementation mapping between platforms

### File References

**Key Files for Integration**:
- `MobileKeyModule.swift` - Main module entry point
- `MobileKeyEnvironment.swift` - Observable environment
- `Models/MobileKeyAvailability.swift` - Availability model
- `Views/RequestKey/MobileKeyOptInView.swift` - Opt-in card
- `Views/RequestKey/MobileKeySetupView.swift` - Setup sheet
- `Views/KeyManager/MobileKeyScreen.swift` - Key display screen

**Service Integration**:
- `Services/MobileKeyService.swift` - Backend service protocol
- `Services/UXLMobileKeyService.swift` - GraphQL implementation

**Vendor Operations**:
- `Vendors/MobileKeyPlugin.swift` - Plugin protocol
- `Vendors/MobileKeyPluginOnity.swift` - Onity implementation

