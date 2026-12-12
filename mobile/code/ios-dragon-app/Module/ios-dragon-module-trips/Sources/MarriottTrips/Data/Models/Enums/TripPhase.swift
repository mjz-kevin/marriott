//
//  TripPhase.swift
//  MarriottTrips
//
//  Created by Paul Kim on 6/30/25.
//

import Foundation

enum TripPhase: Comparable, CaseIterable, Hashable, Identifiable {

    var id: Self { self }

    /// future/pre-arrival
    case future
    /// no status match
    case preArrival
    /// check in eligible
    case checkInEligible
    /// checked in and modifiable
    case checkInModifiable
    /// on arrival day
    case dayOfArrival
    /// checked in & day 2+
    case inStay
    /// day of departure
    case checkOutEligible
    /// checked out
    case checkedOut
    /// past trip (after departure date or fulfilled status)
    case past
    /// cancelled trip
    case cancelled
    /// unknown
    case unknown

    var toString: String {
        switch self {
        case .future:
            "future"
        case .preArrival:
            "preArrival"
        case .checkInEligible:
            "checkInEligible"
        case .checkInModifiable:
            "checkInModifiable"
        case .dayOfArrival:
            "dayOfArrival"
        case .inStay:
            "inStay"
        case .checkOutEligible:
            "checkOutEligible"
        case .checkedOut:
            "checkedOut"
        case .past:
            "past"
        case .cancelled:
            "cancelled"
        case .unknown:
            "unknown"
        }
    }
}

extension Trip {

    var phase: TripPhase {
        // Handle special cases first
        if orderStatus == .cancelled || cancellationNumber != nil {
            return .cancelled
        }

        let propertyTimeZone = property.timeZone ?? .current
        let today = LocalDate.today(in: propertyTimeZone)

        if orderStatus == .fulfilled || today > departureDate {
            return .past
        }

        // Normal temporal flow
        switch (stay.checkInStatus, stay.checkOutStatus, today) {
        /// Future: 4+ days before arrival
        case (.none, .none, ..<arrivalDate.adding(days: -3)):
            return .future
        /// Pre-arrival: within 3 days but not eligible yet
        case (.none, .none, arrivalDate.adding(days: -3)..<arrivalDate):
            return .preArrival
        /// Check-in eligible
        case (.eligible, _, _):
            return .checkInEligible
        /// Check-in modifiable
        case (.checkedInMobile, _, _) where stay.rooms.isEmpty:
            return .checkInModifiable
        /// Day of arrival but already physically checked in → treat as inStay
        case (.checkedInHouse, let checkOutStatus, arrivalDate) where checkOutStatus != .checkedOut:
            return .inStay
        /// Day of arrival
        case (_, let checkOutStatus, arrivalDate) where checkOutStatus != .checkedOut:
            return .dayOfArrival
        /// In stay: day 2 through departure
        case (_, .none, arrivalDate.adding(days: 1)..<departureDate):
            return .inStay
        /// Check-out eligible: eligible status OR departure day (unless checked out)
        case (_, .eligible, _):
            return .checkOutEligible
        /// Checked out
        case (_, .checkedOut, _):
            return .checkedOut
        case (_, .none, departureDate):
            return .checkedOut
        /// Unknown
        default:
            return .unknown
        }
    }
    
//    var isWithinReservationWindow: Bool {
//        let propertyTimeZone = property.timeZone ?? .current
////        let today = LocalDate.today(in: propertyTimeZone)
//        return (arrivalDate...departureDate).contains(Date.now, in: propertyTimeZone)
//    }
    
}


extension Trip {
    
   
    
}
