# Mobile Key Opt-In Component

A comprehensive SwiftUI component for handling Mobile Key opt-in during check-in flow. Built with CommonUI and supports multiple states based on system requirements, property availability, and user status.

## Components

### `MobileKeyOptInCard`
The main UI component that displays the opt-in toggle and status messages.

### `MobileKeyOptInView`
A convenience wrapper that integrates with `MobileKeyEnvironment` and automatically determines the appropriate state.

### `MobileKeyOptInState`
An enum representing all possible states:
- `.available(isOptedIn: Bool)` - User can opt in/out
- `.setupIncomplete` - System requirements not met
- `.flagged(message: String)` - Requires front desk intervention
- `.unavailable` - Not available at this property
- `.requested` - Already requested

### `MobileKeyAvailability`
A model representing property/reservation-level availability information.

## Usage

### Basic Usage with MobileKeyOptInCard

```swift
import MarriottMobileKey
import SwiftUI

struct CheckInView: View {
    @State private var isOptedIn = false
    let availability: MobileKeyAvailability

    var body: some View {
        MobileKeyOptInCard(
            state: determineState(),
            onOptInChange: { newValue in
                isOptedIn = newValue
                // Update backend
            },
            onSetupTapped: {
                // Navigate to MobileKeySetupView
            },
            onHowItWorksTapped: {
                // Show HowMobileKeyWorksSheet
            }
        )
    }

    private func determineState() -> MobileKeyOptInState {
        // Determine state based on your business logic
        if !availability.isAvailableAtProperty {
            return .unavailable
        }
        // ... other checks
        return .available(isOptedIn: isOptedIn)
    }
}
```

### Recommended Usage with MobileKeyOptInView

The convenience wrapper handles state determination automatically:

```swift
import MarriottMobileKey
import SwiftUI

struct CheckInView: View {
    @Environment(MobileKeyEnvironment.self) private var environment
    @State private var availability: MobileKeyAvailability

    var body: some View {
        MobileKeyOptInView(
            availability: availability,
            onOptInChange: { isOptedIn in
                // Update backend with opt-in preference
                Task {
                    await updateMobileKeyPreference(isOptedIn)
                }
            }
        )
    }
}
```

### Creating Availability Model

```swift
let availability = MobileKeyAvailability(
    isAvailableAtProperty: true,
    isFlagged: false,
    flaggedMessage: nil,
    hasRequested: false,
    isOptedIn: userPreference
)
```

## State Logic

The component determines which state to display based on:

1. **Property Availability** - Is Mobile Key available at this property?
2. **User Flags** - Is the user flagged for front desk verification?
3. **Request Status** - Has the user already requested a Mobile Key?
4. **System Requirements** - Are all device requirements met?
5. **User Preference** - What is the user's current opt-in choice?

### Priority Order
1. Unavailable (if not available at property)
2. Flagged (if user requires front desk)
3. Requested (if already requested)
4. Setup Incomplete (if requirements not met)
5. Available (default state with toggle)

## States

### Available
- **Display**: Toggle control with "Not now" and "Yes" options
- **When**: All requirements met, not flagged, not requested
- **Interaction**: User can toggle between options

### Setup Incomplete
- **Display**: Disabled toggle + orange warning banner
- **When**: System requirements (Bluetooth, passcode, etc.) not met
- **Interaction**: "Set Up Now" button opens setup flow
- **Note**: User can skip setup and request after check-in

### Flagged
- **Display**: Info banner with custom message
- **When**: User requires front desk verification
- **Interaction**: Informational only, no toggle
- **Default Message**: "When you arrive, please stop by the front desk to enable Mobile Key."

### Unavailable
- **Display**: Simple text message
- **When**: Mobile Key not available at property
- **Interaction**: Informational only

### Requested
- **Display**: Disabled toggle + success message with checkmark
- **When**: User has already requested a Mobile Key
- **Interaction**: Informational only, confirms request

## Integration with MobileKeyEnvironment

The component checks system requirements through `MobileKeyEnvironment`:
- Bluetooth enabled
- Bluetooth permissions granted
- Device passcode set
- Two-factor authentication (optional)

Use `allRequiredSystemRequirementsMet` to determine if setup is complete.

## Customization

### Custom Messages

```swift
MobileKeyOptInCard(
    state: .flagged(message: "Your custom message here"),
    // ...
)
```

### Custom Actions

```swift
MobileKeyOptInCard(
    state: state,
    onOptInChange: { isOptedIn in
        // Custom opt-in handling
        analytics.track("mobile_key_opted_in", ["value": isOptedIn])
        await updateBackend(isOptedIn)
    },
    onSetupTapped: {
        // Custom setup flow
        navigationPath.append(.mobileKeySetup)
    },
    onHowItWorksTapped: {
        // Custom info display
        showCustomInfoSheet = true
    }
)
```

## CommonUI Integration

The component uses CommonUI design tokens:
- `.textStyle()` for typography
- `.theme.background`, `.theme.text`, `.theme.icon` for colors
- `.space` for spacing
- `.borderRadius` for corner radius
- `.spaceRole.appMargin` for consistent margins

## Testing

Use the provided mock data for testing:

```swift
// Available state
let availability = MobileKeyAvailability.mockAvailable

// Unavailable state
let availability = MobileKeyAvailability.mockUnavailable

// Flagged state
let availability = MobileKeyAvailability.mockFlagged

// Requested state
let availability = MobileKeyAvailability.mockRequested

// Mock environment with different system states
let environment = MobileKeyEnvironment.mock(
    isBluetoothEnabled: false,
    bluetoothAuthorized: false,
    hasPasscode: false,
    has2FA: false
)
```

## Example View

See `MobileKeyOptInExampleView.swift` for a comprehensive example showing all states with interactive scenario selection.

## Design Reference

Based on Figma designs:
- Default View (655:14748)
- Setup Incomplete (655:14749)
- Flagged (655:14750)
- Unavailable (655:14751)
- Requested (2800:21306)
