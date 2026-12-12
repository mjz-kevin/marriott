//
//  DataStore+TypedActions.swift
//  MarriottTrips
//
//  Created by Paul Kim on 12/18/25.
//

// NOTE: Contents moved to DataStore.swift for private access control

/*
import Foundation

// MARK: - TypedAction Protocol

/// Protocol for typed DataStore actions with compile-time return type safety.
///
/// Each action implements its own `execute(on:)` method, ensuring compile-time
/// exhaustiveness - you cannot define an action without implementing how it executes.
///
/// Actions are nested inside DataStore, giving them access to internal members
/// while maintaining a single public `send` interface.
protocol TypedAction<Success>: Sendable {
    associatedtype Success: Sendable

    /// Execute this action on the given DataStore.
    func execute(on dataStore: DataStore) async throws -> Success
}

// MARK: - DataStore Send Interface

extension DataStore {

    /// Send a typed action with compile-time return type inference.
    ///
    /// Usage:
    /// ```swift
    /// // Compiler infers return type from action
    /// let trip = try await dataStore.send(DataStore.FindTripAction(...))
    /// ```
    func send<A: TypedAction>(_ action: A) async throws -> A.Success {
        try Task.checkCancellation()
        return try await action.execute(on: self)
    }
}

// MARK: - Query Actions

extension DataStore {

    /// Action to find a trip by confirmation details.
    struct FindTripAction: TypedAction {
        typealias Success = Trip

        let confirmationNumber: String
        let firstName: String
        let lastName: String
        let startDate: Date

        func execute(on dataStore: DataStore) async throws -> Trip {
            let fragment = try await dataStore.uxl.findTrip(
                confirmationNumber: confirmationNumber,
                firstName: firstName,
                lastName: lastName,
                startDate: startDate
            )

            let trip = try Trip(fromV2: fragment)

            if let propertyId = trip.property.id,
               let property = try? await dataStore.propertyStore?.property(for: propertyId) {
                trip.property.data = property
            }

            return trip
        }
    }
}

// MARK: - Trip Fetch Actions

extension DataStore {

    /// Action to fetch trips by category.
    struct FetchTripsAction: TypedAction {
        typealias Success = Void

        let category: TripCategory
        let segments: Set<TripDataSegment>
        let force: Bool

        init(category: TripCategory, segments: Set<TripDataSegment>, force: Bool = false) {
            self.category = category
            self.segments = segments
            self.force = force
        }

        func execute(on dataStore: DataStore) async throws {
            try await dataStore.fetchAllTrips(category: category, segments: segments, force: force)
        }
    }

    /// Action to update/refresh a single trip.
    struct UpdateTripAction: TypedAction {
        typealias Success = Void

        let trip: Trip
        let segments: Set<TripDataSegment>
        let force: Bool

        init(trip: Trip, segments: Set<TripDataSegment>, force: Bool = false) {
            self.trip = trip
            self.segments = segments
            self.force = force
        }

        func execute(on dataStore: DataStore) async throws {
            try await dataStore.send(
                action: .updateTrip(trip: trip, segments: segments, force: force),
                requestId: "UpdateTripAction"
            )
        }
    }
}

// MARK: - Static Factory Methods

extension TypedAction where Self == DataStore.FindTripAction {
    static func findTrip(
        confirmationNumber: String,
        firstName: String,
        lastName: String,
        startDate: Date
    ) -> Self {
        DataStore.FindTripAction(
            confirmationNumber: confirmationNumber,
            firstName: firstName,
            lastName: lastName,
            startDate: startDate
        )
    }
}

extension TypedAction where Self == DataStore.FetchTripsAction {
    static func fetchTrips(
        category: TripCategory,
        segments: Set<TripDataSegment>,
        force: Bool = false
    ) -> Self {
        DataStore.FetchTripsAction(category: category, segments: segments, force: force)
    }
}

extension TypedAction where Self == DataStore.UpdateTripAction {
    static func updateTrip(
        trip: Trip,
        segments: Set<TripDataSegment>,
        force: Bool = false
    ) -> Self {
        DataStore.UpdateTripAction(trip: trip, segments: segments, force: force)
    }
}
*/
