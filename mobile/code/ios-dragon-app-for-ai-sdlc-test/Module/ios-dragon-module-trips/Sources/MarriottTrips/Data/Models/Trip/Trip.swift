//
//  Trip.swift
//  MarriottTrips
//
//  Created by Paul Kim on 6/28/25.
//

import Foundation
import SwiftUI
import Common
import CommonData
import CommonUI
import UXL

// MARK: - Trip

@Observable
final class Trip: @unchecked Sendable {

    // order id
    let id: String
    // order line item id
    var itemId: String
    
    var orderStatus: OrderStatus = .unknown

    var reservation: Reservation
    var property = Property()
    var room = Room()
    var stay = Stay()
    var guestInfo = GuestInfo()
    
    var services = GuestServices()
    var pricing = Pricing()
    var paymentMethod = PaymentMethod()
    var awards = Awards()
    var upsells = Upsells()
    var earnings = Earnings()
    
    var addOns: [AddOn] = []
    
    var orderRevisionNumber: Int = 1
    var numberOfRooms: Int?
    var requestedBy: String?

//    var redemption: Redemption = Redemption()

    init(
        id: String,
        itemId: String,
        confirmationNumber: String,
        cancellationNumber: String?,
        arrivalDate: LocalDate,
        departureDate: LocalDate
    ) {
        self.id = id
        self.itemId = itemId
        self.reservation = Reservation(
            confirmationNumber: confirmationNumber,
            cancellationNumber: cancellationNumber,
            arrivalDate: arrivalDate,
            departureDate: departureDate
        )
    }

}

// MARK: - Identifiable

extension Trip: Identifiable {}

// MARK: - Equatable

extension Trip: Equatable {
    static func == (lhs: Trip, rhs: Trip) -> Bool {
        lhs === rhs
    }
}

// MARK: - Hashable

extension Trip: Hashable {
    func hash(into hasher: inout Hasher) {
        hasher.combine(id)
    }
}

// MARK: - Computed Properties

extension Trip {

    var confirmationNumber: String { reservation.confirmationNumber }
    var cancellationNumber: String? { reservation.cancellationNumber }
    var arrivalDate: LocalDate { reservation.arrivalDate }
    var departureDate: LocalDate { reservation.departureDate }
    var lengthOfStay: Int { reservation.lengthOfStay }

    var category: TripCategory {
        // Check cancellation status first
        if orderStatus == .cancelled {
            return .cancelled
        }

        // Check if trip is past based on fulfilled status OR departure date
        let propertyTimeZone = property.timeZone ?? .current
        let today = LocalDate.today(in: propertyTimeZone)

        if orderStatus == .fulfilled || today > departureDate {
            return .past
        }

        // Otherwise it's current
        return .current
    }

    /// Returns the stay dates as a LocalDate range for timezone-agnostic display
    var stayLocalDateRange: Range<LocalDate> {
        arrivalDate..<departureDate
    }

    var isShortStay: Bool {
        // Eligible if NOT (1-night stay OR 2-night stay with non-daily frequency)
        lengthOfStay == 2 && stay.housekeeping.frequency?.code == .everyOtherDay
    }

    var isModifiable: Bool {
        return reservation.isModifiable &&
        !reservation.blocksReservationChanges &&
        !reservation.isRedemption &&
        !reservation.isOnlineTravelAgent &&
        numberOfRooms ?? 0 == 1 &&
        phase < .dayOfArrival
    }

    var isPointsOnlyRedemption: Bool {
        reservation.isRedemption &&
        (pricing.subTotal?.minorUnits ?? 0) <= 0 &&
        (pricing.points ?? 0) > 0
    }
}
