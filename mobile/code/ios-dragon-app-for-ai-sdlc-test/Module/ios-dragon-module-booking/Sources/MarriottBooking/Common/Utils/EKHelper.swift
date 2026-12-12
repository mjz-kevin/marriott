//
//  EKHelper.swift
//  MarriottBooking
//
//  Created by mai092 on 2025/10/15.
//

import EventKit
import EventKitUI
import SwiftUI

struct EKHelper {

    struct ReservationCalenderItem {
        let title: String
        let location: String
        let startDate: Date
        let endDate: Date
    }

    private let eventStore = EKEventStore()

    @MainActor
    func requestCalenderAccess() async throws {
        let status = EKEventStore.authorizationStatus(for: .event)
        if status != .fullAccess {
            try await eventStore.requestFullAccessToEvents()
        }
    }

    @MainActor
    func eventEditView(item: ReservationCalenderItem, onComplete: @escaping ((Bool) -> Void)) -> some View {
        let event = EKEvent(eventStore: eventStore)
        event.title = item.title
        event.location = item.location
        event.startDate = item.startDate
        event.endDate = item.endDate
        event.calendar = eventStore.defaultCalendarForNewEvents
        let alarm = EKAlarm(relativeOffset: -60 * 60 * 2)
        event.addAlarm(alarm)
        
        return EventEditView(eventStore: eventStore, event: event, onComplete: onComplete)
    }
}

fileprivate struct EventEditView: UIViewControllerRepresentable {
    @Environment(\.dismiss) var dismiss

    let eventStore: EKEventStore
    let event: EKEvent?
    var onComplete: ((Bool) -> Void)?

    func makeUIViewController(context: Context) -> EKEventEditViewController {
        let eventEditVC = EKEventEditViewController()
        eventEditVC.eventStore = eventStore
        eventEditVC.event = event
        eventEditVC.editViewDelegate = context.coordinator

        return eventEditVC
    }

    func updateUIViewController(_ uiViewController: EKEventEditViewController, context: Context) {

    }

    func makeCoordinator() -> Coordinator {
        Coordinator(self)
    }

    class Coordinator: NSObject, EKEventEditViewDelegate {
        let parent: EventEditView

        init(_ parent: EventEditView) {
            self.parent = parent
        }

        func eventEditViewController(_ controller: EKEventEditViewController, didCompleteWith action: EKEventEditViewAction) {
            switch action {
            case .saved:
                parent.onComplete?(true)
            case .canceled:
                parent.onComplete?(false)
            case .deleted:
                parent.onComplete?(false)
            @unknown default:
                break
            }
            parent.dismiss()
        }
    }
}
