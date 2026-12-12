//
//  AnalyticsViewEventTrackingModifier.swift
//  Common
//
//  Created by Alan Downs on 10/28/25.
//


import SwiftUI

// MARK: - View Modifiers
struct AnalyticsViewEventTrackingModifier: ViewModifier {
    @Environment(\.analytics) var tracker: AnalyticsProvider
    
    private let groups: [AnalyticsViewEventGroup]
    
    public init(groups: [AnalyticsViewEventGroup]) {
        self.groups = groups
    }
    
    func body(content: Content) -> some View {
        content
            .onAppear {
                trackEvents(for: .onAppear)
            }
            .onDisappear {
                trackEvents(for: .onDisappear)
            }
    }
    
    private func trackEvents(for trigger: AnalyticsViewEventTrigger) {
        groups.filter({ $0.trigger == trigger}).flatMap({ $0.events }).forEach { event in
            tracker.track(event: event)
        }
    }
}

struct AnalyticsInteractionEventTrackingModifier: ViewModifier {
    @Environment(\.analytics) var tracker: AnalyticsProvider

    private let groups: [AnalyticsInteractionEventGroup]
    
    public init(groups: [AnalyticsInteractionEventGroup]) {
        self.groups = groups
    }
    
    func body(content: Content) -> some View {
        content
            .gesture(
                SimultaneousGesture(
                    onBegan: {
                        trackEvents(for: .onTap)
                        trackEvents(for: .onDrag)
                    },
                    onChanged: { _ in },
                    onEnded: { }
                )
            )
    }
    
    private func trackEvents(for trigger: AnalyticsInteractionEventTrigger) {
        groups.filter({ $0.trigger == trigger}).flatMap({ $0.events }).forEach { event in
            tracker.track(event: event)
        }
    }
}

struct AnalyticsFirstInteractionEventTrackingModifier: ViewModifier {
    @Environment(\.analytics) private var tracker: AnalyticsProvider
    @State private var wasTracked: Bool = false
    let event: AnalyticsEvent
    let onTrigger: AnalyticsInteractionEventTrigger
    
    init(event: AnalyticsEvent, trigger: AnalyticsInteractionEventTrigger) {
        self.event = event
        self.onTrigger = trigger
    }
    
    func body(content: Content) -> some View {
        content
            .gesture(
                SimultaneousGesture(
                    onBegan: {
                        trackEvent(for: .onTap)
                        trackEvent(for: .onDrag)
                    },
                    onChanged: { _ in },
                    onEnded: { }
                )
            )
    }
    
    private func trackEvent(for trigger: AnalyticsInteractionEventTrigger) {
        guard wasTracked == false else { return }
        guard onTrigger == trigger else { return }
        
        tracker.track(event: event)
        wasTracked = true
    }
}

// MARK: - Resultbuilders
@resultBuilder public struct AnalyticsEventBuilder {
    public static func buildBlock(_ events: AnalyticsEvent...) -> [AnalyticsEvent] {
        events
    }
}

@resultBuilder public struct AnalyticsViewEventGroupBuilder {
    public static func buildBlock(_ eventGroups: AnalyticsViewEventGroup...) -> [AnalyticsViewEventGroup] {
        eventGroups
    }
}

@resultBuilder public struct AnalyticsInteractionEventGroupBuilder {
    public static func buildBlock(_ eventGroups: AnalyticsInteractionEventGroup...) -> [AnalyticsInteractionEventGroup] {
        eventGroups
    }
}

public extension AnalyticsViewEventGroup {
    init(trigger: AnalyticsViewEventTrigger, @AnalyticsViewEventGroupBuilder events: () -> [AnalyticsEvent]) {
        self.init(trigger: trigger, events: events())
    }
}

public extension AnalyticsInteractionEventGroup {
    init(trigger: AnalyticsInteractionEventTrigger, @AnalyticsInteractionEventGroupBuilder events: () -> [AnalyticsEvent]) {
        self.init(trigger: trigger, events: events())
    }
}


/// Custom gesture workaround due to iOS 18/26 gesture behavior inside a scroll view
struct SimultaneousGesture: UIGestureRecognizerRepresentable {
    let onBegan: () -> Void
    let onChanged: (UILongPressGestureRecognizer) -> Void
    let onEnded: () -> Void

    init(onBegan: @escaping () -> Void = {},
         onChanged: @escaping (UILongPressGestureRecognizer) -> Void,
         onEnded: @escaping () -> Void = {}) {
        self.onBegan = onBegan
        self.onChanged = onChanged
        self.onEnded = onEnded
    }
    
    func makeUIGestureRecognizer(context: Context) -> UILongPressGestureRecognizer {
        let gestureRecognizer = UILongPressGestureRecognizer()
        
        // Configure the long press gesture
        gestureRecognizer.minimumPressDuration = 0.0 // Immediate recognition
        gestureRecognizer.allowableMovement = CGFloat.greatestFiniteMagnitude // Allow movement
        gestureRecognizer.delegate = context.coordinator
        
        return gestureRecognizer
    }
    
    func handleUIGestureRecognizerAction(_ gestureRecognizer: UILongPressGestureRecognizer, context: Context) {
        switch gestureRecognizer.state {
        case .began:
            onBegan()
            onChanged(gestureRecognizer)
        case .changed:
            onChanged(gestureRecognizer)
        case .ended, .cancelled:
            onEnded()
        default:
            break
        }
    }
    
    func updateUIGestureRecognizer(_ gestureRecognizer: UILongPressGestureRecognizer, context: Context) {
        // No updates needed
    }
    
    func makeCoordinator(converter: CoordinateSpaceConverter) -> Coordinator {
        Coordinator()
    }
    
    class Coordinator: NSObject, UIGestureRecognizerDelegate {
        // Key method for simultaneous recognition with ScrollView
        func gestureRecognizer(_ gestureRecognizer: UIGestureRecognizer, shouldRecognizeSimultaneouslyWith otherGestureRecognizer: UIGestureRecognizer) -> Bool {
            return true
        }
        
        // Optional: Add conditions to fail early if needed
        func gestureRecognizerShouldBegin(_ gestureRecognizer: UIGestureRecognizer) -> Bool {
            // Add any conditions here to fail early if the gesture is invalid
            return true
        }
    }
}
