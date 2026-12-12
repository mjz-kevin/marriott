//
//  DataStoreAction.swift
//  MarriottTrips
//
//  Created by Paul Kim on 12/30/25.
//

// MARK: - DataStoreAction Protocol

/// Typed actions that operate on trip state with compile-time return type safety.
///
/// Actions encapsulate a single operation and execute against the shared `TripsDataState`.
///
/// The `execute()` method is `@MainActor`-isolated since it accesses Trip objects which live
/// on the main thread. The protocol itself is `Sendable` so actions can be passed to TaskGroup.
protocol DataStoreAction<Success>: Sendable {
    associatedtype Success

    /// Human-readable description of the action for logging/debugging.
    var description: String { get }

    /// Execute action with state container and UXL service.
    @MainActor
    func execute(on state: TripsDataState, service: UXLService, requestId: String) async throws -> Success
}
