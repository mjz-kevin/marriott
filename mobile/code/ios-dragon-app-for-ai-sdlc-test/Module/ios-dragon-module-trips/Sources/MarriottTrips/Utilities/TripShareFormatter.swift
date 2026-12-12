//
//  TripShareFormatter.swift
//  MarriottTrips
//
//  Created by Paul Kim on 9/24/25.
//

import Foundation
import Common

enum TripShareFormatter {

    static func formatTrip(_ trip: Trip) -> String {
        var sections: [String] = []

        // Title
        sections.append("Here's a reservation I wanted to share.")

        // Guest section
        let primaryGuest = trip.guestInfo.primaryGuest
        if let givenName = primaryGuest.givenName,
           let surname = primaryGuest.surname {
            let fullName = "\(givenName.capitalized) \(surname.capitalized)"
            sections.append("""


                GUEST
                \(fullName)
                """)
        }

        // Dates section
        var dateSection = "\n\nDATES"

        // Date range with weekdays
        let startFormatted = trip.arrivalDate.formatted(TripsFormatStyle.LocalDate.weekdayMonthDay)
        let endFormatted = trip.departureDate.formatted(TripsFormatStyle.LocalDate.weekdayMonthDay)
        let yearFormatted = trip.departureDate.formatted(TripsFormatStyle.LocalDate.monthDayYear)
        // Extract just the year from the end of the formatted string
        let yearComponent = yearFormatted.split(separator: ",").last?.trimmingCharacters(in: .whitespaces) ?? ""
        let formattedRange = "\(startFormatted) - \(endFormatted), \(yearComponent)"
        dateSection += "\n\(formattedRange)"

        // Check-in time
        if let checkInTime = trip.property.checkInTime {
            let formattedTime = checkInTime.formatted(TripsFormatStyle.LocalTime.hourMinute)
            dateSection += "\nCheck-in: \(formattedTime)"
        }

        // Check-out time
        if let checkOutTime = trip.property.checkOutTime {
            let formattedTime = checkOutTime.formatted(TripsFormatStyle.LocalTime.hourMinute)
            dateSection += "\nCheck-out: \(formattedTime)"
        }

        sections.append(dateSection)

        // Hotel section
        var hotelSection = "\n\nHOTEL"
        if let propertyName = trip.property.name {
            hotelSection += "\n\(propertyName)"
        }

        if !trip.property.formattedAddress.isEmpty {
            hotelSection += "\n\(trip.property.formattedAddress)"
        }

        if let phoneNumber = trip.property.phoneNumber {
            hotelSection += "\n\(PhoneNumberFormatter.formatForDisplay(phoneNumber, countryCode: trip.property.phoneCountryCode))"
        }

        sections.append(hotelSection)

        // Property URL
        if let propertyURL = buildPropertyURL(for: trip.property) {
            sections.append("\n\n\(propertyURL)")
        }

        return sections.joined()
    }

    private static func buildPropertyURL(for property: Property) -> String? {
        guard let propertyId = property.id else { return nil }
        return "https://www.marriott.com/hotels/travel/\(propertyId.lowercased())"
    }
}
