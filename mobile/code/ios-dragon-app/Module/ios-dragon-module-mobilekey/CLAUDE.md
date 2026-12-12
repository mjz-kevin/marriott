# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

This repository contains the **MarriottMobileKey** Swift Package, designed to manage Bluetooth Low Energy (BLE) hotel door locks from three vendors: **Onity**, **Ving (Assa Abloy)**, and **Saflok (Kaba/Legic)**. The package provides a unified plugin-based architecture for device registration, key management, lock discovery, and door unlocking.

**Critical Context**: This repository contains two distinct codebases:

1. **`Sources/MRTLockReference/`** - Complete reference implementation with protocol-based vendor managers (see `Sources/MRTLockReference/CLAUDE.md` for detailed documentation)
2. **`Sources/MarriottMobileKey/`** - New plugin-based architecture currently under development, extracting and modernizing the reference implementation

**Primary Goal**: Build the vendor lock management functionality from MRTLockReference into MarriottMobileKey using a cleaner plugin architecture.

## Package Structure

```
MarriottMobileKey/
├── Package.swift                           # Swift Package Manager manifest
├── Sources/
│   ├── MRTLockReference/                  # Reference implementation (complete)
│   │   ├── CLAUDE.md                      # Detailed reference documentation
│   │   ├── LockManagement/
│   │   │   ├── Protocols/                 # MMKVendorLockManagerProtocol, MMKVendorLockDelegate
│   │   │   ├── VendorManagers/            # Onity, Ving, Saflok implementations
│   │   │   └── Supporting/                # Error codes, key models, utilities
│   │   └── ...
│   └── MarriottMobileKey/                 # New implementation (in progress)
│       ├── MobileKey.swift                # MobileKeyModule and MobileKeyPlugin protocol
│       ├── Services/
│       │   └── MobileKeySession.swift
│       ├── Vendors/
│       │   ├── MobileKeyPluginOnity.swift
│       │   └── MobileKeyPluginVing.swift
│       └── Views/                         # UI components
└── XCFrameworks/                          # Vendor SDKs as binary frameworks
    ├── Onity/TRFramework.xcframework
    ├── Kaba/LegicMobileSdk.xcframework
    └── AssaAbloy/SeosMobileKeysSDK.xcframework
```

## Architecture: MRTLockReference vs MarriottMobileKey

### MRTLockReference (Reference Implementation)

**Protocol-based design** with abstract base class:
- `MMKVendorLockManagerProtocol` - Core interface for all vendor operations
- `MMKVendorLockManagerBase` - Abstract base with common functionality (key archival, state management)
- Three vendor-specific managers: `MMKVendorLockManagerOnity`, `MMKVendorLockManagerVing`, `MMKVendorLockManagerSaflok`
- Delegate pattern via `MMKVendorLockDelegate` for state notifications

**Key characteristics**:
- Heavy inheritance model with shared base class
- State management through enum-based states (`MMKVendorLockDeviceState`)
- UserDefaults-based key persistence via `NSKeyedArchiver`
- Tightly coupled error translation layer
- Notification-based internal communication (especially Onity)

### MarriottMobileKey (New Implementation)

**Plugin-based design** for cleaner separation:
- `MobileKeyPlugin` protocol - Minimal interface defining vendor plugin contract
- `MobileKeyModule` - Main module coordinator (under development)
- `MobileKeySession` - Session management (under development)
- Vendor-specific plugins: `MobileKeyPluginOnity`, `MobileKeyPluginVing` (Saflok pending)

**Design goals**:
- Lightweight plugin protocol without heavy inheritance
- Each plugin encapsulates its vendor SDK entirely
- Cleaner dependency injection model
- Simplified initialization patterns

**Current state**: Basic plugin structure exists with partial Onity/Ving implementations. Core session management, key handling, and unlock flows need to be implemented.

## Vendor SDKs

Three binary frameworks included as XCFrameworks in Package.swift:

### 1. Onity - TRFramework
- **Location**: `XCFrameworks/Onity/TRFramework.xcframework`
- **Integration**: `import TRFramework`
- **Initialization**: `TRFramework.initialize()` then `TRFramework.shared()`
- **Authentication**: Requires global device PIN (`OnityConstants.kOnityGlobalDevicePin`)
- **Environment URLs**:
  - Production: `key.directkey.net`
  - Development: `dkintekey.keytest.net`

### 2. Ving (Assa Abloy) - SeosMobileKeysSDK
- **Location**: `XCFrameworks/AssaAbloy/SeosMobileKeysSDK.xcframework`
- **Dependencies**: BerTlv, CocoaLumberjack, JSONModel, Mixpanel (all in `ThirdParty/`)
- **Integration**: `import SeosMobileKeysSDK`
- **Initialization**: `MobileKeysManager(delegate:options:)` with application ID "AAH-MAR"
- **Lock Service Codes**: Vary by environment (dev=1, prod=11, starwood=5)

### 3. Saflok (Kaba) - LegicMobileSdk
- **Location**: `XCFrameworks/Kaba/LegicMobileSdk.xcframework`
- **Integration**: `import LegicMobileSdk`
- **Initialization**: `LegicMobileSdkManagerFactory.getInstance()`
- **Complexity**: Requires multiple delegate registrations (Backend, Reader, NeonFile, SDK, LcMessage)

## Key Implementation Patterns from Reference

When implementing features in MarriottMobileKey, preserve these patterns from MRTLockReference:

### 1. Initialization Sequence
Each vendor requires specific initialization steps (see `Sources/MRTLockReference/CLAUDE.md` sections on initialization). Key steps:
- SDK framework initialization
- Delegate/callback registration
- Feature capability checks
- Device registration with cloud backend

### 2. Device Registration Flow
All vendors require device registration before key operations:
- Generate/retrieve device UUID
- Provide vendor-specific tokens/credentials
- Handle registration success/failure states
- Store registration status

### 3. Key Population (Download)
Keys must be retrieved from vendor cloud services:
- Trigger sync/update endpoint call
- Handle async completion via delegates/notifications
- Parse vendor-specific key formats
- Store keys with confirmation number, issue date, expiration

### 4. Lock Opening Flow
Multi-step process for each vendor:
1. Verify key exists and matches confirmation number
2. Start BLE discovery/scanning
3. Filter nearby devices by RSSI thresholds (phone: -65 dBm, watch: -85 dBm)
4. Verify lock matches confirmation number
5. Execute unlock command
6. Handle success/failure results
7. Cleanup scanning state

### 5. Error Translation
Each vendor has unique error codes that must be translated to common error categories:
- BLE availability (code 1)
- Server/Network (codes 2-9)
- Registration (codes 100-110)
- Download/Key population (codes 200-210)
- Unlock/Open door (codes 300+)

Reference implementation provides complete error mapping in each vendor manager's `translateFromVendorError()` method.

### 6. Key Matching Logic
Confirmation numbers may be prefixes - multiple keys can exist per reservation. Always select the **most recent key by issue date** when multiple matches exist.

### 7. Threading Considerations
- **Ving**: Requires main thread for some operations
- **Saflok**: Delegates fire on background threads
- **Onity**: Uses NotificationCenter callbacks on posting thread

## Vendor-Specific Quirks

### Onity
- Discovery must be **stopped** before sending unlock request (or unlock fails)
- Requires property-specific sync DNS URL
- Uses notification-based callbacks extensively
- Keys stored with room number as vendor object

### Ving
- Error objects may not be actual NSError instances (need `isActualError()` check)
- Lock service codes differ between environments
- Confirmation number extracted from key label parsing
- Delegate-based async operation flow

### Saflok
- Most complex: requires 5 different delegate registrations
- Keys must be in DEPLOYED state to be usable
- LC project addressing mode must be enabled
- Registration can get "out of sync" and require full re-registration
- RF interface must be manually activated/deactivated

## Development Notes

### Package Configuration

**Swift Package Manager**: This is a SPM package defined in `Package.swift`
- Supports iOS 18+
- Uses Swift 6.2 tooling

**Binary vs Source Dependencies**:
- Environment variable `USE_BINARY_FRAMEWORKS=true` switches to dynamic library with binary dependencies
- Default is source-based dependencies

**Mocks Support**:
- `MOCKS=NO` environment variable disables mock code
- Default includes mocks in compilation (useful for testing without real hardware)

**Dependencies**:
- `ios-dragon-library-commondata` (internal Marriott package)
- `apollo-ios` 2.0+ (GraphQL client)

### Migration Strategy

When building new features in MarriottMobileKey from MRTLockReference:

1. **Start with protocol definition**: Define plugin methods needed
2. **Reference the vendor manager**: Look at corresponding `MMKVendorLockManager[Vendor].swift` implementation
3. **Extract core logic**: Pull out vendor SDK calls and business logic
4. **Simplify state management**: Replace heavy delegate states with simpler callbacks
5. **Remove UserDefaults coupling**: Consider alternative key storage if needed
6. **Test thoroughly**: Each vendor has subtle quirks that must be preserved

### Important Constants

**Onity Global Device PIN**: `"1234"` (hardcoded, required for TRFramework initialization)

**Ving Application ID**: `"AAH-MAR"` (Marriott's assigned application identifier)

**RSSI Thresholds for Proximity Unlock**:
- Phone: -65 dBm
- Watch: -85 dBm

### State Management Approach

The reference implementation uses `MMKVendorLockDeviceState` enum with 15+ states. For the new plugin architecture, consider:
- Simpler state model focused on key operations (idle, discovering, unlocking, syncing)
- Completion handlers instead of delegate state transitions
- Async/await patterns where appropriate (iOS 18+ target allows this)

## Documentation Resources

- **MRTLockReference Details**: See `Sources/MRTLockReference/CLAUDE.md` for comprehensive reference documentation including:
  - Complete initialization sequences for each vendor
  - Detailed opening lock flows
  - Error code mappings
  - Key management patterns

- **Onity SDK Documentation**: `Documentation/onity_docs/` contains API diffs and reference materials for TRFramework versions 1.4 through 4.3.1

## Common Pitfalls

1. **Don't skip vendor initialization steps**: Each SDK has multi-step init that must complete in order
2. **Handle async operations correctly**: All vendors use callbacks/delegates - operations are never synchronous
3. **Stop scanning before unlocking**: Especially critical for Onity, but good practice for all
4. **Verify key state**: Keys may exist but be expired, wrong confirmation number, or wrong issue date
5. **RSSI filtering is critical**: Without proper RSSI checks, locks may attempt unlock from too far away
6. **Error codes matter**: Vendor error codes provide critical debugging info - always translate accurately
7. **Thread safety**: Ving and Saflok have specific threading requirements for SDK calls
