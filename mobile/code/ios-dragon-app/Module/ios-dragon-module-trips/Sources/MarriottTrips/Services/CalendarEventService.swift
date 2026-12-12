//
//  CalendarEventService.swift
//  MarriottTrips
//
//  Created by Paul Kim on 9/24/25.
//

import EventKit
import EventKitUI
import Foundation
import SwiftUI

/// Service for managing calendar permissions and EKEventStore
/// Uses a singleton pattern to maintain a single EKEventStore instance
@MainActor
final class CalendarEventService: Sendable {
    static let shared = CalendarEventService()
    fileprivate let eventStore = EKEventStore()

    private init() {}

    /// Request a calendar event with proper authorization
    /// Throws CalendarServiceError if authorization is needed or denied
    func requestCalendarEvent(
        title: String,
        startDate: Date,
        endDate: Date,
        location: String? = nil,
        notes: String? = nil,
        url: URL? = nil
    ) async throws(CalendarServiceError) -> CalendarEvent {
        let status = EKEventStore.authorizationStatus(for: .event)

        switch status {
        case .authorized, .fullAccess, .writeOnly:
            return CalendarEvent(
                title: title,
                location: location,
                startDate: startDate,
                endDate: endDate,
                notes: notes,
                url: url
            )

        case .notDetermined:
            do {
                let granted = try await eventStore.requestWriteOnlyAccessToEvents()
                if granted {
                    return CalendarEvent(
                        title: title,
                        location: location,
                        startDate: startDate,
                        endDate: endDate,
                        notes: notes,
                        url: url
                    )
                } else {
                    throw CalendarServiceError.accessDenied
                }
            } catch {
                throw CalendarServiceError.needsAuthorization
            }

        case .denied:
            throw CalendarServiceError.accessDenied

        case .restricted:
            throw CalendarServiceError.accessRestricted

        @unknown default:
            throw CalendarServiceError.accessDenied
        }
    }
}

enum CalendarServiceError: Error {
    case needsAuthorization
    case accessDenied
    case accessRestricted
}

/// Data required to create a CalendarEventEditView
struct CalendarEvent: Sendable, Identifiable, Hashable {
    var id: Self { self }

    let title: String
    let location: String?
    let startDate: Date
    let endDate: Date
    let notes: String?
    let url: URL?

    fileprivate init(title: String, location: String?, startDate: Date, endDate: Date, notes: String?, url: URL?) {
        self.title = title
        self.location = location
        self.startDate = startDate
        self.endDate = endDate
        self.notes = notes
        self.url = url
    }
}


/// SwiftUI wrapper for EKEventEditViewController
struct CalendarEventEditView: UIViewControllerRepresentable {
    
    let event: CalendarEvent
    let onCompletion: ((EditResult) -> Void)?
    @Environment(\.dismiss) private var dismiss
    
    /// Result of editing a calendar event
    enum EditResult {
        case saved
        case cancelled
        case deleted
    }

    init(event: CalendarEvent, onCompletion: ((EditResult) -> Void)? = nil) {
        self.event = event
        self.onCompletion = onCompletion
    }

    func makeUIViewController(context: Context) -> EKEventEditViewController {
        let eventStore = CalendarEventService.shared.eventStore

        let event = EKEvent(eventStore: eventStore)
        event.title = self.event.title
        event.location = self.event.location
        event.startDate = self.event.startDate
        event.endDate = self.event.endDate
        event.notes = self.event.notes
        event.url = self.event.url
        event.calendar = eventStore.defaultCalendarForNewEvents

        let controller = EKEventEditViewController()
        controller.event = event
        controller.eventStore = eventStore
        controller.modalPresentationStyle = .formSheet
        controller.editViewDelegate = context.coordinator

        return controller
    }

    func updateUIViewController(_ uiViewController: EKEventEditViewController, context: Context) {
        // No updates
    }

    func makeCoordinator() -> Coordinator {
        Coordinator(dismiss: dismiss, onCompletion: onCompletion)
    }

    @MainActor
    class Coordinator: NSObject, @preconcurrency EKEventEditViewDelegate {
        let dismiss: DismissAction
        let onCompletion: ((EditResult) -> Void)?

        init(dismiss: DismissAction, onCompletion: ((EditResult) -> Void)?) {
            self.dismiss = dismiss
            self.onCompletion = onCompletion
        }

        func eventEditViewController(_ controller: EKEventEditViewController, didCompleteWith action: EKEventEditViewAction) {
            let result: EditResult

            switch action {
            case .canceled:
                result = .cancelled
            case .saved:
                result = .saved
            case .deleted:
                result = .deleted
            @unknown default:
                result = .cancelled
            }

            onCompletion?(result)
            dismiss()
        }
    }
}
