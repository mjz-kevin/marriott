//
//  AddToCalendarButton.swift
//  MarriottTrips
//
//  Created by Paul Kim on 9/25/25.
//

import SwiftUI

struct AddToCalendarButton<Content: View>: View {

    @Environment(Trip.self) var trip: Trip

    @ViewBuilder let content: () -> Content
    @State private var showCalendarSheet = false
    @State private var showSettingsAlert = false
    @State private var calendarEvent: CalendarEvent?

    var body: some View {
        Button {
            Task {
                await handleCalendarAction()
            }
        } label: {
            content()
        }
        .sheet(item: $calendarEvent) { event in
            CalendarEventEditView(event: event) { result in
                // Handle the result if needed
                switch result {
                case .saved:
                    print("Trip added to calendar")
                case .cancelled:
                    print("Calendar add cancelled")
                case .deleted:
                    print("Calendar event deleted")
                }
            }
            .ignoresSafeArea()
        }
        .alert(Localizable.allowCalendarAccessTitle, isPresented: $showSettingsAlert) {
            Button(Localizable.allowCalendarGoToSettingsLabel) {
                if let url = URL(string: UIApplication.openSettingsURLString) {
                    UIApplication.shared.open(url)
                }
            }
            Button(Localizable.allowCalendarDismissLabel, role: .cancel) { }
        } message: {
            Text(Localizable.allowCalendarAccessMessage)
        }
    }

    @MainActor
    private func handleCalendarAction() async {
        do {
            let event = try await CalendarEventService.shared.requestCalendarEvent(
                title: eventTitle,
                startDate: eventStartDate,
                endDate: eventEndDate,
                location: eventLocation,
                notes: eventNotes,
                url: calendarEventURL
            )

            calendarEvent = event
            showCalendarSheet = true
        } catch {
            print(error)
            showSettingsAlert = true
        }
    }

    // MARK: - Calendar Event Helpers

    /// Generate the calendar event title
    private var eventTitle: String {
        if let propertyName = trip.property.name {
            return "Reservation at \(propertyName)"
        }
        return "Hotel Reservation"
    }

    /// Generate the calendar event location
    private var eventLocation: String? {
        trip.property.formattedAddress
    }
    // TODO: should offset for property timezone
    // TODO: use property checkin time or estimated arrival time?
    /// Calculate the start date for the calendar event (arrival with check-in time)
    private var eventStartDate: Date {
        let calendar = Calendar.current
        var arrivalComponents = calendar.dateComponents([.year, .month, .day], from: trip.arrivalDate.startDate())

        if let checkInTime = trip.stay.checkIn.estimatedArrivalTime {
            arrivalComponents.hour = checkInTime.hour
            arrivalComponents.minute = checkInTime.minute
        } else if let propertyCheckIn = trip.property.checkInTime {
            arrivalComponents.hour = propertyCheckIn.hour
            arrivalComponents.minute = propertyCheckIn.minute
        } else {
            arrivalComponents.hour = 15
            arrivalComponents.minute = 0
        }

        return calendar.date(from: arrivalComponents) ?? trip.arrivalDate.startDate()
    }

    // TODO: should offset for property timezone
    // TODO: use property checkout time or estimated departure time?
    /// Calculate the end date for the calendar event (departure with check-out time)
    private var eventEndDate: Date {
        let calendar = Calendar.current
        var departureComponents = calendar.dateComponents([.year, .month, .day], from: trip.departureDate.startDate())

        if let checkOutTime = trip.stay.checkOut.estimatedDepartureTime {
            departureComponents.hour = checkOutTime.hour
            departureComponents.minute = checkOutTime.minute
        } else if let propertyCheckOut = trip.property.checkOutTime {
            departureComponents.hour = propertyCheckOut.hour
            departureComponents.minute = propertyCheckOut.minute
        } else {
            departureComponents.hour = 12
            departureComponents.minute = 0
        }

        return calendar.date(from: departureComponents) ?? trip.departureDate.startDate()
    }

    private var eventNotes: String {
        return "Confirmation Number: \(trip.confirmationNumber)"
    }

    // TODO: update with dragon's deeplink url scheme
    /// Generate the deep link URL for the calendar event
    private var calendarEventURL: URL? {
//        return nil
        
        guard let propertyCode = trip.property.id else {
            return nil
        }

        let urlString = "marriott://mobile?fid=rd&confirmationno=\(trip.confirmationNumber)&m=\(propertyCode)"
        return URL(string: urlString)
    }
}

extension AddToCalendarButton {
    
    struct Localizable {
        static var allowCalendarAccessTitle: LocalizedStringResource {
            .init(
                "allow_calendar_access_alert_title",
                defaultValue: "Allow Calendar Access",
                table: "Add to Calendar",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Allow Calendar Access alert title"
            )
        }

        static var allowCalendarAccessMessage: LocalizedStringResource {
            .init(
                "allow_calendar_access_alert_message",
                defaultValue: "To add to this stay, please allow access to your calendars.",
                table: "Add to Calendar",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Allow Calendar Access alert message"
            )
        }
        
        static var allowCalendarDismissLabel: LocalizedStringResource {
            .init(
                "allow_calendar_access_dismiss_label",
                defaultValue: "Dismiss",
                table: "Add to Calendar",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Allow Calendar Access dismiss label"
            )
        }
        
        static var allowCalendarGoToSettingsLabel: LocalizedStringResource {
            .init(
                "allow_calendar_access_go_to_settings_label",
                defaultValue: "Go to Settings",
                table: "Add to Calendar",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Allow Calendar Access Go to Settings label"
            )
        }
    }
    
}
