//
//  Trip+CalendarEvent.swift
//  MarriottTrips
//
//  Created by Paul Kim on 9/24/25.
//

import Foundation

extension Trip {
    /// Generate a full address string for the property
    var propertyFullAddress: String? {
        property.formattedAddress
    }

    /// Check if this trip should show the "Add to Calendar" action
    var canAddToCalendar: Bool {
        // Must have required data
        guard property.name != nil else {
            return false
        }

        // Don't show for past trips
        return departureDate > LocalDate.today(in: property.timeZone ?? .current)
    }

    /// Generate the calendar event title
    var calendarEventTitle: String {
        if let propertyName = property.name {
            return "Reservation at \(propertyName)"
        }
        return "Hotel Reservation"
    }

    /// Generate the deep link URL for the calendar event
    var calendarEventURL: URL? {
        guard let propertyCode = property.id else {
            return nil
        }

        let urlString = "marriott://mobile?fid=rd&confirmationno=\(confirmationNumber)&m=\(propertyCode)"
        return URL(string: urlString)
    }

    /// Calculate the start date for the calendar event (arrival with check-in time)
    var calendarEventStartDate: Date {
        let calendar = Calendar.current
        var arrivalComponents = calendar.dateComponents([.year, .month, .day], from: arrivalDate.startDate())

        if let checkInTime = stay.checkIn.estimatedArrivalTime {
            arrivalComponents.hour = checkInTime.hour
            arrivalComponents.minute = checkInTime.minute
        } else if let propertyCheckIn = property.checkInTime {
            arrivalComponents.hour = propertyCheckIn.hour
            arrivalComponents.minute = propertyCheckIn.minute
        } else {
            arrivalComponents.hour = 15
            arrivalComponents.minute = 0
        }

        return calendar.date(from: arrivalComponents) ?? arrivalDate.startDate()
    }

    /// Calculate the end date for the calendar event (departure with check-out time)
    var calendarEventEndDate: Date {
        let calendar = Calendar.current
        var departureComponents = calendar.dateComponents([.year, .month, .day], from: departureDate.startDate())

        if let checkOutTime = stay.checkOut.estimatedDepartureTime {
            departureComponents.hour = checkOutTime.hour
            departureComponents.minute = checkOutTime.minute
        } else if let propertyCheckOut = property.checkOutTime {
            departureComponents.hour = propertyCheckOut.hour
            departureComponents.minute = propertyCheckOut.minute
        } else {
            departureComponents.hour = 12
            departureComponents.minute = 0
        }

        return calendar.date(from: departureComponents) ?? departureDate.startDate()
    }

    /// Generate notes for the calendar event
    var calendarEventNotes: String {
        var notes = "Confirmation Number: \(confirmationNumber)"
        if !stay.rooms.isEmpty {
            let roomNumbers = stay.rooms.compactMap { $0.number }.joined(separator: ", ")
            if !roomNumbers.isEmpty {
                notes += "\nRoom(s): \(roomNumbers)"
            }
        }
        return notes
    }
}
