//
//  Trip+Localization.swift
//  MarriottTrips
//
//  Created by Paul Kim on 9/22/25.
//

import Foundation
import SwiftUI

extension Trip {
    
    var localizations: Localizations { .init(trip: self) }
    
    struct Localizations {
        var trip: Trip
    }
}

extension Trip.Localizations {
    
    /// 1 Room, 2 Rooms
    var roomCount: LocalizedStringResource? {
        guard let roomCount = trip.numberOfRooms else { return nil }
        return Self.numberOfRoomsLabel(roomCount)
    }
    
    /// 1 Guest, 2 Guests
    var guestCount: LocalizedStringResource? {
        guard let guestCount = trip.guestInfo.numberInParty else { return nil }
        return Self.numberOfGuestsLabel(guestCount)
    }
    
    /// 1 Night, 2 Nights
    var lengthOfStay: LocalizedStringResource {
        Self.lengthOfStayLabel(trip.lengthOfStay)
    }
    
    /// Room 123
    var roomNumbers: [LocalizedStringResource] {
        trip.stay.rooms
            .map { Self.roomNumberLabel($0.number) }
    }
    
    var pointsEarned: LocalizedStringResource {
        let points = trip.earnings.totalEarning ?? 0
        let formattedPoints = Int(points).formatted(.number.grouping(.automatic))
        return Self.pointsEarnedLabel(formattedPoints)
    }

    var stayDatesAndLengthText: Text {
        Text(trip.stayLocalDateRange, format: .localDate.interval.monthDay)
        + Text("(\(lengthOfStay))")
    }

    var roomAndGuestCountText: Text? {
        switch (roomCount, guestCount) {
        case let (.some(roomCount), .some(guestCount)):
            return Text(roomCount) + Text(", ") + Text(guestCount)
        case let (.some(roomCount), .none):
            return Text(roomCount)
        case let (.none, .some(guestCount)):
            return Text(guestCount)
        case (.none, .none):
            return nil
        }
    }

}

extension Trip.Localizations {
    
    static func numberOfGuestsLabel(_ count: Int) -> LocalizedStringResource {
        return .init(
            "trip_number_of_guests_label",
            defaultValue: "^[\(count) Guest](inflect: true)",
            table: "Trip",
            bundle: .atURL(Bundle.module.bundleURL),
            comment: "Number of guests with pluralization"
        )
    }
    
    static func lengthOfStayLabel(_ nights: Int) -> LocalizedStringResource {
        return .init(
            "trip_length_of_stay_label",
            defaultValue: "^[\(nights) Night](inflect: true)",
            table: "Trip",
            bundle: .atURL(Bundle.module.bundleURL),
            comment: "Length of stay with pluralization"
        )
    }
    
    static func numberOfRoomsLabel(_ rooms: Int) -> LocalizedStringResource {
        return .init(
            "trip_number_of_rooms",
            defaultValue: "^[\(rooms) Room](inflect: true)",
            table: "Trip",
            bundle: .atURL(Bundle.module.bundleURL),
            comment: "Number of rooms with pluralization"
        )
    }
    
    static func roomNumberLabel(_ number: String) -> LocalizedStringResource {
        return .init(
            "trip_room_number_label",
            defaultValue: "Room \(number)",
            table: "Trip",
            bundle: .atURL(Bundle.module.bundleURL),
            comment: "Room number label"
        )
    }
    
    static func pointsEarnedLabel(_ points: String) -> LocalizedStringResource {
        return .init(
            "trip_points_earned_label",
            defaultValue: "^[\(points) point](inflect: true) Earned",
            table: "Trip",
            bundle: .atURL(Bundle.module.bundleURL),
            comment: "Points earned label with number"
        )
    }
    
}
