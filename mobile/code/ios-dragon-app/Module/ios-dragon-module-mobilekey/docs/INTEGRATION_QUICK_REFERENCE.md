# Mobile Key Module - Integration Quick Reference

## TL;DR - Minimum Changes for Trips CheckInScreen

### 1. Add Dependency
```swift
// Package.swift
.product(name: "MarriottMobileKey", package: "ios-dragon-module-mobilekey")
```

### 2. Add Import
```swift
import MarriottMobileKey
```

### 3. Add State
```swift
@State private var mobileKeyAvailability: MobileKeyAvailability?
```

### 4. Replace Mobile Key Section
```swift
// Replace lines 450-495 with:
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

### 5. Initialize in setInitialFormData()
```swift
mobileKeyAvailability = MobileKeyAvailability(
    isAvailableAtProperty: trip.stay.mobileKeyService.isEligible,
    isFlagged: false,
    flaggedMessage: "When you arrive, please stop by the front desk to enable Mobile Key.",
    hasRequested: trip.stay.mobileKeyService.keyStatus == .requested ||
                 trip.stay.mobileKeyService.keyStatus == .ready,
    isOptedIn: formData.useMobileKey
)
```

### 6. Inject Environment at Navigation
```swift
CheckInScreen()
    .environment(trip)
    .environment(dataStore)
    .environment(mobileKeyModule.environment)  // ← Add this
```

---

## What You Get

✅ **Multi-State UI**: Available, setup incomplete, flagged, requested
✅ **Automatic Device Checks**: Bluetooth, passcode, 2FA
✅ **Setup Guidance**: Built-in sheet for completing requirements
✅ **Educational Content**: "How it works" sheet
✅ **Minimal Integration**: ~10 lines of code in CheckInScreen

---

## What to Remove

❌ `MobileKeyModal` struct (lines 793-861)
❌ `mobileKeySheetPresented` state
❌ `.sheetAdaptable(isPresented: $mobileKeySheetPresented)` modifier
❌ `showMobileKeyToggle` computed property
❌ `mobileKeyStatus` computed property

---

## Documents

| Document | Purpose |
|----------|---------|
| `TRIPS_MODULE_INTEGRATION_GUIDE.md` | Detailed step-by-step guide with full code examples |
| `EXAMPLE_TRIPS_INTEGRATION.swift` | Complete reference implementation (copy/paste friendly) |
| `EXTERNAL_MODULE_INTEGRATION.md` | General integration patterns for any module |
| `ANDROID_MOBILE_KEY_OPT_IN_FLOW.md` | Business logic reference from Android |
| `IOS_ANDROID_MAPPING.md` | iOS/Android implementation comparison |

---

## Key Architecture Points

1. **Module Boundaries**: Trips owns Trip data, MobileKey owns UI logic
2. **Loose Coupling**: No cross-module dependencies (except public API)
3. **State Management**: Trips creates `MobileKeyAvailability`, MobileKey reads `MobileKeyEnvironment`
4. **Data Flow**: Trip → Availability → OptInView → Callback → Trips

---

## Testing

```swift
#Preview("Check In - Setup Incomplete") {
    CheckInScreen()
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

## Common Issues

| Issue | Solution |
|-------|----------|
| "No environment" error | Add `.environment(mobileKeyModule.environment)` at navigation |
| Section not showing | Check `trip.stay.mobileKeyService.isEligible` is `true` |
| Setup sheet not working | Ensure environment is injected |

---

## What's Next

After CheckInScreen integration:
1. Add backend service calls for mobile key registration
2. Add key download UI to Trip Details
3. Implement unlock functionality
4. Add analytics tracking
