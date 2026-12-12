# MobileKey Module - Key Design Decisions

This document records the architectural decisions made for the MarriottMobileKey module.

**Date**: 2025-12-03
**Swift Version**: 6.2
**iOS Target**: 18+
**Pattern**: Dragon Module with Plugin Architecture

---

## Design Decisions

### 1. Core MobileKeyPlugin Protocol Interface

**Decision**: Comprehensive protocol with all key operations

**Methods included**:
- ✅ Basic operations: `initialize()`, `syncKeys()`, `unlock()`
- ✅ Device registration: `registerDevice(token:)`, `isDeviceRegistered()`
- ✅ Discovery/scanning: `scanForLocks()` returns AsyncStream of discovered locks
- ✅ Device info/state queries: device ID, initialization state, vendor capabilities

**Rationale**: Full control over vendor operations needed for debugging and proper lifecycle management.

---

### 2. BLE Discovery Pattern

**Decision**: Function returning AsyncStream for active scanning

```swift
func scanForLocks() async throws -> AsyncStream<LockInfo>
```

**Rationale**:
- Explicit lifecycle: stream created when scan starts, finishes when cancelled
- Natural cancellation: cancel the Task, stream ends automatically
- No orphaned streams: one scan call = one stream instance
- Clear that scanning is an active operation, not passive observation
- Stream terminates when another operation starts (unlock) or on error

**Usage Pattern**:
```swift
let lockStream = try await plugin.scanForLocks()
for await lock in lockStream {
    // Handle discovered lock
    // Stream ends on cancellation or when plugin stops scanning
}
```

**Alternatives Considered**:
- Property-based stream (unclear lifecycle, when does it start/end?)
- Delegate callbacks (too traditional, callback hell)
- All-in-one async method (loses ongoing discovery flexibility)

---

### 3. MobileKeyEnvironment Responsibility

**Decision**: Smart coordinator

**Responsibilities**:
- Hold all vendor plugins
- Determine which vendor to use based on reservation/confirmation data
- Coordinate cross-cutting concerns (logging, analytics)
- Delegate actual operations to plugins
- Provide high-level API to views

**Not responsible for**:
- Direct vendor SDK calls (plugins handle this)
- Key persistence (vendor SDKs manage storage)
- Vendor-specific state management

**Rationale**: Balance between simplicity and functionality. Environment knows the business logic (which vendor for which reservation), but plugins own the technical implementation.

**Alternatives Considered**:
- Coordinator only (too lightweight, business logic scattered)
- Wrapper with business logic (environment does too much, plugins become dumb)
- Full manager (too heavy, loses plugin architecture benefits)

---

### 4. ViewModel Architecture

**Decision**: Screen-level @Observable ViewModels

**Pattern**:
```swift
@MainActor
@Observable
class UnlockDoorViewModel {
    let plugin: any MobileKeyPlugin
    let confirmationNumber: String

    var discoveryState: DiscoveryState = .idle
    var discoveredLocks: [LockInfo] = []
    var error: MobileKeyError?
    private var scanTask: Task<Void, Never>?

    func startScanning() async {
        scanTask?.cancel()
        discoveryState = .scanning

        scanTask = Task {
            do {
                let lockStream = try await plugin.scanForLocks()
                for await lock in lockStream {
                    discoveredLocks.append(lock)
                }
            } catch {
                self.error = error as? MobileKeyError
            }
        }
    }

    func stopScanning() {
        scanTask?.cancel()
        discoveryState = .idle
    }
}
```

**Rationale**:
- Each unlock attempt gets its own ViewModel instance
- Clean lifecycle: created when screen appears, destroyed when dismissed
- Matches Dragon module patterns (see Discover module)
- Clear state ownership per screen

**Alternatives Considered**:
- Environment handles all state (too monolithic, state lives too long)
- Shared UnlockSession object (confusing lifecycle, shared mutable state)
- Per-vendor ViewModels (unnecessary complexity)

---

### 5. Error Handling Strategy

**Decision**: Hybrid approach - common errors with vendor details

**Pattern**:
```swift
// Common error enum for UI
enum MobileKeyError: Error {
    case initializationFailed(reason: String)
    case registrationFailed(reason: String)
    case keysSyncFailed(reason: String)
    case unlockFailed(reason: String)
    case bluetoothUnavailable
    case noKeysAvailable
}

// Plugin protocol includes error translation
protocol MobileKeyPlugin {
    func translateError(_ vendorError: Error) -> ErrorDetails
}

struct ErrorDetails {
    let vendorErrorCode: Int
    let vendorErrorDescription: String
    let suggestedUserMessage: String
    let canRetry: Bool
}
```

**Rationale**:
- UI only deals with MobileKeyError (simple, vendor-agnostic)
- Vendor error details preserved for logging via `translateError()`
- Support teams can communicate with vendors using original error codes
- Clean separation of concerns

**Alternatives Considered**:
- Common error enum only (loses vendor details for debugging)
- Vendor errors bubble up (UI needs vendor knowledge, leaky abstraction)
- Wrapped vendor errors in enum (error carries too much at all times)

---

### 6. Key Storage Responsibility

**Decision**: Vendor SDKs own storage, plugins provide ephemeral wrappers

**Pattern**:
```swift
// Common key model for UI (ephemeral)
struct MobileKey {
    let id: String
    let confirmationNumber: String
    let vendorId: String
    let issueDate: Date
    let expirationDate: Date
    let roomNumber: String?
}

// Plugin queries vendor SDK and wraps
protocol MobileKeyPlugin {
    func getKeys() async throws -> [MobileKey]
}
```

**Rationale**:
- Vendor SDKs already have persistence (Onity, Ving, Saflok all manage their own key storage)
- No need to duplicate persistence logic
- MobileKey wrapper is derived data for display only
- Simplifies implementation and reduces bugs

**Alternatives Considered**:
- Environment owns keys (duplicate persistence, sync issues)
- Shared key repository (unnecessary layer, vendor SDKs already persist)

---

## Architecture Summary

```
MobileKeyModule
├── Configuration (struct) - Dependencies (fetcher, auth, credentials)
├── Module (class) - Main coordinator
├── Environment (@Observable) - Smart coordinator, determines vendor
├── Plugins (Actor) - Vendor SDK wrappers (Onity, Ving, Saflok)
├── ViewModels (@Observable) - Screen-level state management
└── Views - SwiftUI screens
```

---

## Key Principles

1. **Plugin isolation**: Each vendor plugin encapsulates its SDK entirely
2. **Async/await first**: Leverage Swift 6 concurrency throughout
3. **Function-based AsyncStream**: `scanForLocks()` returns stream with explicit lifecycle
4. **Smart coordination**: Environment knows business logic, plugins know vendor details
5. **Screen-level ViewModels**: Clean lifecycle per unlock attempt, manage scan Task
6. **Hybrid errors**: Common errors for UI, vendor details for logging
7. **Vendor owns storage**: Don't duplicate SDK persistence

---

## Critical SDK Notes

### Ving SDK 10.0.0 Changes
- All long-running operations now async/await
- Reader delegates still synchronous (adapt to AsyncStream)

### Onity TRFramework
- Must stop discovery before unlock
- NotificationCenter callbacks (convert to async/await)

### Saflok LegicMobileSdk
- Most complex: 5 delegate registrations
- Delegates fire on background threads
- Keys must be in DEPLOYED state

---

## Open Questions

1. **Vendor determination**: How to map confirmation number to vendor?
2. **Plugin initialization timing**: When to initialize (app launch vs lazy)?
3. **Key sync strategy**: When to sync keys from vendor SDKs?
4. **Error recovery**: Auto-retry vs user-initiated?

---

## References

- Full Plan: `/Users/jmken093/.claude/plans/starry-dreaming-frost.md`
- Reference Implementation: `Sources/MRTLockReference/`
- Dragon Module Pattern: Global `CLAUDE.md`
