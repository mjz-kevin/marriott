//
//  AddTripAction.swift
//  MarriottTrips
//
//  Created by Paul Kim on 12/22/2025.
//

import Foundation
import CommonData
import UXL

/// Fetches trip data from server and adds the `Trip` to `TripsDataState`.
struct AddTripAction: DataStoreAction {
    let orderId: String
    let itemId: String
    let confirmationNumber: String
    let arrivalDate: Date
    let departureDate: Date
    let propertyData: PropertyData?
    let orderRevisionNumber: Int

    var description: String { "Add Trip" }

    @MainActor
    @discardableResult
    func execute(on state: TripsDataState, service: UXLService, requestId: String) async throws -> Trip {
        let timeZone = propertyData?.timezone ?? .current
        let trip = Trip(
            id: orderId,
            itemId: itemId,
            confirmationNumber: confirmationNumber,
            cancellationNumber: nil,
            arrivalDate: LocalDate(from: arrivalDate, timeZone: timeZone),
            departureDate: LocalDate(from: departureDate, timeZone: timeZone)
        )

        trip.orderRevisionNumber = orderRevisionNumber

        if let propertyData {
            trip.property.id = propertyData.id
            trip.property.data = propertyData
        }

        // Fetch trip data from server before adding to state
        let stream = await wrapPropertyCode(propertyData?.id) {
            await service.trip(
                confirmationNumber: confirmationNumber,
                segments: .currentTripCard,
                force: true,
                stayRequestedBy: nil
            )
        }

        for try await orderFragment in stream {
            try Task.checkCancellation()
            trip.update(from: orderFragment)
        }

        // Only add to state after successful fetch
        state.addTrip(trip)

        return trip
    }
}

// MARK: - Static Factory Method

extension DataStoreAction where Self == AddTripAction {
    static func addTrip(
        orderId: String,
        itemId: String,
        confirmationNumber: String,
        arrivalDate: Date,
        departureDate: Date,
        propertyData: PropertyData?,
        orderRevisionNumber: Int
    ) -> Self {
        AddTripAction(
            orderId: orderId,
            itemId: itemId,
            confirmationNumber: confirmationNumber,
            arrivalDate: arrivalDate,
            departureDate: departureDate,
            propertyData: propertyData,
            orderRevisionNumber: orderRevisionNumber
        )
    }
}
