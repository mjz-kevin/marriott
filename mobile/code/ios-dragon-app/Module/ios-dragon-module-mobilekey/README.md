# MarriottMobileKey

A Swift Package for managing Bluetooth Low Energy (BLE) hotel door locks across multiple vendor platforms. MarriottMobileKey provides a unified plugin-based architecture for integrating with Onity, Ving (Assa Abloy), and Saflok (Kaba/Legic) mobile key systems.

## Status

✅ **Core Implementation Complete** - All three vendor plugins (Onity, Ving, Saflok) have full implementations including device registration, key sync, lock scanning, and unlock flows.

### Features
- ✅ Complete plugin protocol with Swift 6 async/await
- ✅ Core data models (MobileKey, LockInfo, UnlockResult, ErrorDetails)
- ✅ AsyncStream-based lock discovery pattern
- ✅ Mock plugin for testing
- ✅ HarnessApp test interface
- ✅ Onity plugin with full unlock flow
- 🧪 Ving plugin with SDK 10.0.0 async/await APIs (requires testing)
- 🧪 Saflok plugin with BLE scanning and 11-step unlock sequence (requires testing)

## Overview

MarriottMobileKey simplifies the integration of hotel mobile key functionality by abstracting vendor-specific SDK implementations behind a clean plugin architecture. The package handles:

- Device registration with vendor cloud services
- Mobile key download and synchronization
- BLE-based lock discovery and proximity detection
- Door unlocking operations
- Error handling and state management

## Supported Vendors

| Vendor | SDK | Version | Status |
|--------|-----|---------|--------|
| **Onity** | TRFramework | 4.5.1 | 🟢 Complete |
| **Ving** (Assa Abloy) | SeosMobileKeysSDK | 10.0.0 | 🧪 Requires Testing |
| **Saflok** (Kaba/Legic) | LegicMobileSdk | 4.x | 🧪 Requires Testing |

**Legend**: 🟢 Complete | 🧪 Requires Testing | 🟡 In Progress | 🔴 Not Started

## Requirements

- iOS 18.0+
- Swift 6.2+
- Xcode 16.0+

## Installation

### Swift Package Manager

Add MarriottMobileKey to your project using Swift Package Manager:

```swift
dependencies: [
    .package(url: "git@git.marriott.com:cnexperience/ios-dragon-module-mobilekey.git", branch: "main")
]
```

Then add it to your target dependencies:

```swift
.target(
    name: "YourTarget",
    dependencies: [
        .product(name: "MarriottMobileKey", package: "ios-dragon-module-mobilekey")
    ]
)
```

## Architecture

MarriottMobileKey uses a **plugin-based architecture** with Swift 6 concurrency where each vendor lock system is implemented as a separate Actor conforming to the `MobileKeyPlugin` protocol. This design provides:

- **Isolation**: Each vendor SDK is encapsulated within its plugin Actor
- **Concurrency Safety**: Actor isolation protects vendor state
- **Async/Await**: Modern Swift concurrency throughout
- **Flexibility**: Easy to add new vendors or update existing implementations
- **Testability**: Plugins can be mocked for testing without real hardware
- **Maintainability**: Vendor-specific logic is cleanly separated

### Core Components

```
MobileKeyModule              → Main coordinator (planned)
├── MobileKeyEnvironment     → Smart coordinator, determines vendor (planned)
└── MobileKeyPlugin (Actor)  → Protocol defining vendor plugin interface
    ├── MobileKeyPluginMock       → Mock for testing ✅
    ├── MobileKeyPluginOnity      → Onity TRFramework 4.5.1 ✅
    ├── MobileKeyPluginVing       → Ving SeosMobileKeysSDK 10.0.0 🧪
    └── MobileKeyPluginSaflok     → Saflok LegicMobileSdk 4.x 🧪
```

### Key Architectural Patterns

**Actor-Based Plugins**: All plugins are Actors with `nonisolated(unsafe)` for non-Sendable vendor SDKs:
```swift
public actor MobileKeyPluginVing: MobileKeyPlugin {
    nonisolated(unsafe) private var mobileKeysManager: MobileKeysManager?
    private var _isInitialized: Bool = false  // Actor-protected state
}
```

**AsyncStream for Discovery**: Lock scanning returns an AsyncStream for real-time updates:
```swift
let lockStream = try await plugin.scanForLocks()
for await lock in lockStream {
    // Handle discovered lock
}
```

**Hybrid Error Handling**: Common errors for UI, vendor details preserved for logging:
```swift
enum MobileKeyError: Error {
    case unlockFailed(reason: String)
}

func translateError(_ vendorError: Error) -> ErrorDetails
```

## Usage

> **Note**: Public APIs are currently being finalized. The examples below demonstrate the intended usage patterns.

### Basic Setup

```swift
import MarriottMobileKey

// Initialize the mobile key module
let mobileKeyModule = MobileKeyModule()

// Configure for a specific vendor
// (API under development)
```

### Device Registration

Register the device with the vendor's cloud service to enable mobile key functionality:

```swift
// Register device
// (API under development)
```

### Downloading Mobile Keys

Retrieve available mobile keys for the user's reservation:

```swift
// Download keys from vendor cloud
// (API under development)
```

### Unlocking a Door

Open a hotel door using a mobile key:

```swift
// Start door unlock operation
// (API under development)
```

## Plugin Architecture

### MobileKeyPlugin Protocol

Each vendor implements the `MobileKeyPlugin` Actor protocol:

```swift
public protocol MobileKeyPlugin: Actor {
    // MARK: - Identity
    var vendorId: String { get }
    var deviceIdentifier: String? { get }

    // MARK: - Lifecycle
    func initialize() async throws
    func isInitialized() async -> Bool
    func shutdown() async

    // MARK: - Device Registration
    func registerDevice(token: String) async throws
    func isDeviceRegistered() async -> Bool
    func unregisterDevice() async throws

    // MARK: - Key Management
    func syncKeys() async throws
    func getKeys() async throws -> [MobileKey]
    func hasKey(for confirmationNumber: String) async -> Bool

    // MARK: - Discovery & Unlock
    /// Returns AsyncStream of discovered locks
    /// Stream terminates on cancellation or when another operation starts
    func scanForLocks() async throws -> AsyncStream<LockInfo>
    func unlock(confirmationNumber: String) async throws -> UnlockResult

    // MARK: - Error Handling
    func translateError(_ vendorError: Error) -> ErrorDetails

    // MARK: - Capabilities
    func capabilities() -> PluginCapabilities
}
```

### Testing with Mock Plugin

A fully functional mock plugin is provided for testing:

```swift
let mockPlugin = MobileKeyPluginMock()
try await mockPlugin.initialize()
try await mockPlugin.registerDevice(token: "test-token")
try await mockPlugin.syncKeys()

let keys = try await mockPlugin.getKeys()
// Returns 2 mock keys

let lockStream = try await mockPlugin.scanForLocks()
for await lock in lockStream {
    print("Discovered: \(lock.name)")
}
// Discovers 3 mock locks over ~5 seconds
```

### Plugin Configuration

All vendor plugins are configured using a **chainable factory pattern** via `MobileKeyConfiguration`:

```swift
// Development configuration
let config = MobileKeyConfiguration.builder()
    .onity { $0.development() }
    .ving { $0.development() }
    .saflok { $0
        .techPassword(AppEnvironment.current.saflokKey)
        .backendUrl(AppEnvironment.current.legicBaseUrl)
    }
    .build()

// Production configuration
let config = MobileKeyConfiguration.builder()
    .onity { $0.production() }
    .ving { $0.production() }
    .saflok { $0
        .techPassword(AppEnvironment.current.saflokKey)
        .backendUrl(AppEnvironment.current.legicBaseUrl)
    }
    .build()

// Initialize environment with configuration
let environment = MobileKeyEnvironment(
    mobileKeyService: service,
    configuration: config
)
```

#### Convenience Initializers

```swift
// Quick development setup (requires Saflok credentials)
let config = MobileKeyConfiguration.development(
    saflokPassword: "password-from-vault",
    saflokUrl: "https://integration.legicconnect.com/public"
)

// Quick production setup
let config = MobileKeyConfiguration.production(
    saflokPassword: "password-from-vault",
    saflokUrl: "https://api.legicconnect.com/public"
)
```

### Vendor-Specific Configuration

#### Onity (TRFramework 4.5.1)

| Setting | Development | Production |
|---------|-------------|------------|
| Sync URL | `dkintekey.keytest.net` | `key.directkey.net` |
| PIN Code | `1234` | `1234` |

```swift
// Custom Onity configuration
.onity { $0
    .syncUrl("custom.directkey.net")
    .pinCode("1234")
}
```

- Authorization code required for device registration
- **Note**: Must stop discovery before unlock attempt

#### Ving (SeosMobileKeysSDK 10.0.0)

| Setting | Development | Production | Starwood |
|---------|-------------|------------|----------|
| Application ID | `AAH-MAR` | `AAH-MAR` | `AAH-MAR` |
| Lock Service Code | `1` | `11` | `5` |

```swift
// Custom Ving configuration
.ving { $0
    .applicationId("AAH-MAR")
    .lockServiceCode(.marriottProduction)  // or .marriottDevelopment, .starwood
}
```

- Invitation code for endpoint setup (format: `XXXX-XXXX-XXXX-XXXX`)
- **SDK 10.0.0**: All operations use async/await

#### Saflok (LegicMobileSdk 4.x)

| Setting | Value | Source |
|---------|-------|--------|
| App ID | `10007` | Hardcoded |
| Tech Username | `WalletMarriottTechUser` | Hardcoded |
| Tech Password | `SAFLOK_KEY` | Vault (`bonvoy-ios-dev` / `bonvoy-ios`) |
| Min Phone RSSI | `-65` dBm | Configurable |
| Min Watch RSSI | `-85` dBm | Configurable |

**Environment URLs:**

| Environment | Backend URL |
|-------------|-------------|
| Development | `https://integration.legicconnect.com/public` |
| QA | `https://api.legicconnect.com/public` |
| Production | `https://api.legicconnect.com/public` |

```swift
// Custom Saflok configuration
.saflok { $0
    .appId(10_007, string: "10007")
    .techUser("WalletMarriottTechUser")
    .techPassword("password-from-vault")
    .backendUrl("https://integration.legicconnect.com/public")
    .rssiThresholds(phone: -65, watch: -85)
}
```

**SDK Requirements:**
- Public registration ID format: `custom#10007-{DeviceId}`
- LC Project Addressing Mode must be enabled
- Files must be in `DEPLOYED` state to be usable

**Delegate Registrations** (5 required):
- `BackendEventDelegate` - Registration and sync callbacks
- `ReaderEventDelegate` - BLE reader discovery and connection
- `NeonFileEventDelegate` - File read events (triggers unlock message)
- `LcMessageEventDelegate` - Lock response handling
- `SdkEventDelegate` - SDK lifecycle events

**Unlock Flow** (11 steps):
1. Activate BLE RF interface
2. Find matching NeonFile for confirmation number
3. Set file as LC project default
4. Activate the NeonFile
5. Wait for reader discovery via `readerReceivedReaderFoundReportEvent`
6. Filter by RSSI threshold
7. Connect to reader with timeout
8. Wait for `readerReadNeonFileEvent` callback
9. Send TLV unlock message: `Data([0x00, 0x01, 0x01])`
10. Receive response via `readerLcMessageEvent`
11. Parse response with `BleDataHandler` to determine access granted

**Known Quirks:**
- Registration can get "out of sync" requiring re-registration (error code 49001)
- Max 3 download registration retry attempts

## Binary Frameworks

MarriottMobileKey includes three vendor SDKs as XCFrameworks:

- `TRFramework.xcframework` (Onity)
- `SeosMobileKeysSDK.xcframework` (Ving/Assa Abloy)
- `LegicMobileSdk.xcframework` (Saflok/Kaba)

These frameworks are automatically linked when you add the package dependency.

## Build Configuration

### Using Binary Dependencies

Set the `USE_BINARY_FRAMEWORKS` environment variable to build with binary dependencies:

```bash
export USE_BINARY_FRAMEWORKS=true
swift build
```

### Enabling Mocks

Mocks are enabled by default for testing. To disable:

```bash
export MOCKS=NO
swift build
```

## Development

### Project Structure

```
Sources/
├── MarriottMobileKey/                    # Main package source
│   ├── MobileKey.swift                   # MobileKeyPlugin protocol ✅
│   ├── Models/                           # Core data models ✅
│   │   ├── MobileKey.swift               # Mobile key model
│   │   ├── LockInfo.swift                # Discovered lock info
│   │   ├── UnlockResult.swift            # Unlock operation result
│   │   ├── MobileKeyError.swift          # Common error types
│   │   └── PluginCapabilities.swift      # Vendor capabilities
│   ├── Services/                         # Core services (planned)
│   │   └── MobileKeySession.swift
│   ├── Vendors/                          # Vendor plugin implementations
│   │   ├── MobileKeyPluginMock.swift     # Mock for testing ✅
│   │   ├── MobileKeyPluginOnity.swift    # Onity TRFramework ✅
│   │   ├── MobileKeyPluginVing.swift     # Ving SDK 10.0.0 🧪
│   │   └── MobileKeyPluginSaflok.swift   # Saflok LegicMobileSdk 🧪
│   └── Views/                            # SwiftUI components
│       ├── ContentView.swift
│       ├── MobileKeyView.swift
│       └── ShareYourKeyView.swift
├── MRTLockReference/                     # Reference implementation (internal)
└── HarnessApp/                           # Test application ✅
    ├── MobileKeyHarnessApp/
    │   ├── ContentView.swift             # Tab-based navigation
    │   └── PluginTestView.swift          # Interactive plugin tester

XCFrameworks/                             # Vendor SDKs
├── Onity/TRFramework.xcframework
├── AssaAbloy/SeosMobileKeysSDK.xcframework
└── Kaba/LegicMobileSdk.xcframework
```

### Testing

**Unit Tests** (planned):
```bash
swift test
```

**HarnessApp**: Interactive testing interface for plugin development:
1. Open `MobileKeyHarnessApp.xcodeproj` in Xcode
2. Run the HarnessApp target
3. Use the "Plugin Test" tab to:
   - Initialize mock plugin
   - Register device
   - Sync keys
   - Scan for locks (real-time AsyncStream updates)
   - Unlock doors

The HarnessApp provides visual feedback for all plugin operations and demonstrates the AsyncStream pattern for lock discovery.

### Building

```bash
swift build
```

## Key Concepts

### RSSI Thresholds

For proximity-based unlocking, the package uses signal strength thresholds:

- **iPhone**: -65 dBm
- **Apple Watch**: -85 dBm

These values ensure the device is close enough to reliably unlock the door.

### Confirmation Number Matching

Mobile keys are matched using confirmation numbers from reservations. The system:
- Supports prefix matching (allowing multiple keys per reservation)
- Automatically selects the most recent key by issue date
- Validates keys against expected issue timestamps

### Error Handling

Errors are categorized into common types across all vendors:
- **BLE Availability** (code 1): Bluetooth is disabled or unavailable
- **Network/Server** (codes 2-9): Connection or server errors
- **Registration** (codes 100-110): Device registration failures
- **Key Download** (codes 200-210): Key synchronization issues
- **Unlock Operations** (codes 300+): Door unlock failures

## Dependencies

- **CommonData**: Marriott's common data models and utilities
- **Apollo iOS**: GraphQL client (2.0+)
- **Vendor SDKs**: Onity, Ving, and Saflok frameworks (included)

### Ving Third-Party Dependencies

The Ving/Assa Abloy SDK includes:
- BerTlv
- CocoaLumberjack
- JSONModel
- Mixpanel

## License

Proprietary - Marriott International, Inc.

## Support

For issues, questions, or contributions, please contact the China Experience team.

## Documentation

- **`CLAUDE.md`**: Detailed developer documentation and architecture guidance for the MRTLockReference implementation
- **`KEY_DESIGN.md`**: Architectural design decisions for the new plugin-based implementation
