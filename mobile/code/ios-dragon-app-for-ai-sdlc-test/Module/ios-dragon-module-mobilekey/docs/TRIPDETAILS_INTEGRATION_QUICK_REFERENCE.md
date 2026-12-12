# TripDetails Mobile Key Integration - Quick Reference

## TL;DR - Minimum Changes for TripDetailsStaySection

### 1. Add Import
```swift
import MarriottMobileKey
```

### 2. Add Environment
```swift
@Environment(MobileKeyEnvironment.self) private var mobileKeyEnvironment
```

### 3. Create Trip Extension
```swift
// Trip+MobileKey.swift
extension Trip {
    var mobileKeyQuickAction: QuickAction? {
        guard stay.mobileKeyService.isEligible else { return nil }

        switch stay.mobileKeyService.keyStatus {
        case .ready:
            switch phase {
            case .dayOfArrival, .inStay, .checkOutEligible:
                return .unlockDoor
            default:
                return nil
            }
        default:
            return nil
        }
    }
}
```

### 4. Update Quick Actions List
```swift
var availableQuickActions: [QuickAction] {
    var actions: [QuickAction] = []

    // Add mobile key FIRST (highest priority)
    if let mobileKeyAction = trip.mobileKeyQuickAction {
        actions.append(mobileKeyAction)
    }

    // Add other actions...
    return actions
}
```

### 5. Handle Unlock Action
```swift
// In perform(_:) method - replace lines 382-385
case .unlockDoor:
    handleUnlockDoor()

// Add new method
private func handleUnlockDoor() {
    guard let module = mobileKeyEnvironment.mobileKeyModule else { return }

    let screen = module.mobileKeyScreen(
        for: trip.property.code,
        confirmationNumber: trip.confirmationNumber
    )
    navControl.push(TripDestination.mobileKeyScreen(view: AnyView(screen)))
}
```

### 6. Add Navigation Case
```swift
// TripDestination enum
case mobileKeyScreen(view: AnyView)
```

### 7. Inject Environment
```swift
TripDetailsScreen()
    .environment(trip)
    .environment(dataStore)
    .environment(mobileKeyModule.environment)  // ← Add this
```

---

## What You Get

✅ **"Unlock Door" Quick Action**: Appears when key is ready and in-stay
✅ **Automatic Priority**: Mobile key is always first in quick actions list
✅ **Auto-Unlock Flow**: Tapping button navigates to mobile key screen with auto-unlock
✅ **BLE Handling**: Mobile key module handles all Bluetooth logic
✅ **Permission Checks**: Automatic permission prompts for Bluetooth, location, device security
✅ **Error Handling**: Built-in error messages and retry logic

---

## Business Logic

| Key Status | Trip Phase | Quick Action Shown |
|-----------|------------|-------------------|
| `.ready` | Day of Arrival | ✅ "Unlock Door" |
| `.ready` | In Stay | ✅ "Unlock Door" |
| `.ready` | Check Out Eligible | ✅ "Unlock Door" |
| `.ready` | Pre-Arrival | ❌ (not in-stay yet) |
| `.requested` | Any | ❌ (downloading) |
| `.eligible` | Any | ❌ (handled in check-in) |
| `.notEligible` | Any | ❌ |

---

## Documents

| Document | Purpose |
|----------|---------|
| `TRIPDETAILS_MODULE_INTEGRATION_GUIDE.md` | Detailed step-by-step guide with full explanations |
| `EXAMPLE_TRIPDETAILS_INTEGRATION.swift` | Complete reference implementation (copy/paste friendly) |
| `ANDROID_MOBILE_KEY_IN_STAY_FLOW.md` | Business logic reference from Android |
| `INTEGRATION_QUICK_REFERENCE.md` | Quick reference for check-in integration |

---

## Key Differences from Check-In Integration

| Feature | Check-In | TripDetails |
|---------|----------|-------------|
| Purpose | Opt in to receive key | Use key to unlock door |
| UI Component | `MobileKeyOptInView` | Navigation to `MobileKeyScreen` |
| User Action | Toggle opt-in preference | Tap to unlock |
| Data Flow | Binding to availability model | Direct navigation |
| Phase | Before check-in | During stay |

---

## Testing

```swift
#Preview("Mobile Key Ready") {
    @Previewable @State var trip = TripBuilder.inStay
    trip.stay.mobileKeyService = .init(
        isEligible: true,
        keyStatus: .ready
    )

    return TripDetailsStaySection()
        .environment(trip)
        .environment(MobileKeyEnvironment.mock(
            isBluetoothEnabled: true,
            bluetoothAuthorized: true,
            hasPasscode: true
        ))
}
```

---

## Common Issues

| Issue | Solution |
|-------|----------|
| "Unlock Door" not showing | Check `keyStatus == .ready` AND `phase` is in-stay |
| "No environment" error | Add `.environment(mobileKeyModule.environment)` at TripDetails navigation |
| Tap does nothing | Verify `TripDestination.mobileKeyScreen` case exists |
| Module is nil | Ensure `MobileKeyModule` initialized at app launch |

---

## Integration Checklist

- [ ] Create `Trip+MobileKey.swift` extension
- [ ] Update `TripDetailsLayout.availableQuickActions`
- [ ] Add mobile key localizations to `QuickAction`
- [ ] Update `TripDetailsStaySection.perform(_:)`
- [ ] Add `handleUnlockDoor()` method
- [ ] Add `mobileKeyScreen` case to `TripDestination`
- [ ] Update destination view builder
- [ ] Inject environment at navigation level
- [ ] Test: "Unlock Door" appears when key ready and in-stay
- [ ] Test: Tapping navigates to mobile key screen
- [ ] Test: Mobile key screen auto-starts unlock

---

## Architecture Summary

```
TripDetailsStaySection
    ↓
User taps "Unlock Door"
    ↓
handleUnlockDoor()
    ↓
Get mobileKeyModule from environment
    ↓
Call module.mobileKeyScreen(for:confirmationNumber:)
    ↓
Navigate to MobileKeyScreen
    ↓
MobileKeyScreen handles:
    - Permission checks
    - BLE scanning
    - Lock discovery
    - Unlock command
    - Success/error display
```

---

## What's Next

After TripDetails integration:
1. Test on real devices with actual door locks
2. Add analytics for unlock success/failure rates
3. Add "Downloading..." status indicator when keyStatus == .requested
4. Add key re-download capability if unlock fails
5. Add watch app integration (Apple Watch unlock)
