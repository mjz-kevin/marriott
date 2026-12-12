//
//  TripDataSegment.swift
//  MarriottTrips
//
//  Created by Paul Kim on 1/14/25.
//

import Foundation

enum TripDataSegment: Sendable {
    
    case hotel
    case guestInfo
    case awards
    case pricing
    case paymentMethod

    // Product Type
    case addOns
    case room
    
    // Hotel Operations
    /// digital key
    
    // Stay
    case stayStatus
    case checkIn
    case checkOut
    case housekeeping
    case parking
    case currency
    case digitalKey
    case digitalRoom
    case eligibilityInfo
    case services

    // Property Store - Additional Information
    case hotelMessages
    case hotelPolicies
    case transportation
    case restaurants

    // Loyalty
    case earnings
    
    // Upsells
    case upsells
}

extension Set where Element == TripDataSegment {

    private static let staySegments: Set<TripDataSegment> = [
        .stayStatus, .checkIn, .checkOut, .housekeeping, .parking, .currency, .digitalKey, .digitalRoom, .eligibilityInfo, .services
    ]

    private static let productTypeSegments: Set<TripDataSegment> = [
        .room
    ]

    static var tripDetailsScreen: Set<TripDataSegment> {
        [.room, .hotel, .stayStatus, .services, .guestInfo, .hotelPolicies, .restaurants, .awards, .upsells, .checkIn]
    }

    static var tripDetailByConfirmation: Set<TripDataSegment> {
        tripDetailsScreen.union(reservationDetailsScreen)
    }

    static var checkInScreen: Set<TripDataSegment> {
        [.stayStatus, .checkIn, .checkOut, .hotel, .paymentMethod, .guestInfo, .hotelPolicies, .currency, .parking, .housekeeping, .digitalKey, .eligibilityInfo]
    }

    static var checkOutScreen: Set<TripDataSegment> {
        [.stayStatus, .checkOut, .hotel, .guestInfo, .hotelPolicies, .currency]
    }

    static var reservationDetailsScreen: Set<TripDataSegment> {
        [.room, .hotel, .pricing, .paymentMethod, .awards, .addOns, .hotelMessages, .transportation, .upsells]
    }

    static var servicesScreen: Set<TripDataSegment> {
        [.services]
    }

    static var notificationsScreen: Set<TripDataSegment> {
        [.hotel, .hotelMessages, .awards]
    }

    static var currentTripCard: Set<TripDataSegment> {
        [.room, .stayStatus, .services, .hotel, .digitalRoom, .digitalKey, .awards, .checkIn]
    }

    static var pastTripCard: Set<TripDataSegment> {
        [.room, .hotel, .earnings]
    }

    static var cancelledTripCard: Set<TripDataSegment> {
        [.hotel]
    }
    
    static var chatScreen: Set<TripDataSegment> {
        [.stayStatus, .services, .hotel]
    }

    var requiresStay: Bool {
        !isDisjoint(with: Self.staySegments)
    }

    var requiresHotelOperations: Bool {
        requiresStay || contains(.digitalKey)
    }

    var requiresProductType: Bool {
        requiresHotelOperations || !isDisjoint(with: Self.productTypeSegments)
    }
    
}
