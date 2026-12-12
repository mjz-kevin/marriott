//
//  AnalyticsViewEventTrigger.swift
//  Common
//
//  Created by Alan Downs on 10/28/25.
//


import SwiftUI

// MARK: Event Grouping

/// View lifecycle events to trigger tracking events
public enum AnalyticsViewEventTrigger: Equatable {
    case onAppear
    case onDisappear
}

/// View interaction events to trigger tracking events
public enum AnalyticsInteractionEventTrigger: Equatable {
    case onTap
    case onDrag
}

/// Logical grouping of view tracking events with an associated trigger
public struct AnalyticsViewEventGroup {
    public let trigger: AnalyticsViewEventTrigger
    public let events: [AnalyticsEvent]
    
    public init(trigger: AnalyticsViewEventTrigger, events: [AnalyticsEvent]) {
        self.trigger = trigger
        self.events = events
    }
}

/// Logical grouping of view interaction events with an associated trigger
public struct AnalyticsInteractionEventGroup {
    public let trigger: AnalyticsInteractionEventTrigger
    public let events: [AnalyticsEvent]
    
    public init(trigger: AnalyticsInteractionEventTrigger, events: [AnalyticsEvent]) {
        self.trigger = trigger
        self.events = events
    }
}

// MARK: - View Extensions for view lifecycles
extension View {
    func trackViewAnalytics(groups: [AnalyticsViewEventGroup]) -> some View {
        let modifier = AnalyticsViewEventTrackingModifier(groups: groups)
        return self.modifier(modifier)
    }
    
    func trackViewAnalytics(for trigger: AnalyticsViewEventTrigger, events: [AnalyticsEvent]) -> some View {
        let group = AnalyticsViewEventGroup(trigger: trigger, events: events)
        return self.trackViewAnalytics(groups: [group])
    }
    
    /// Analytics modifier view extension with analytics group builder support
    /// - Parameter groups: Analytics groups (builder)
    /// - Returns: View with modifier applied
    public func trackViewAnalytics(@AnalyticsViewEventGroupBuilder _ groups: () -> [AnalyticsViewEventGroup]) -> some View {
        let modifier = AnalyticsViewEventTrackingModifier(groups: groups())
        return self.modifier(modifier)
    }
    
    /// Analytics modifier view extension with analytics event builder support
    /// - Parameters:
    ///   - trigger: View lifecycle event to assoicate events with
    ///   - events: Analytics events (builder)
    /// - Returns: View with modifier applied
    public func trackViewAnalytics(for trigger: AnalyticsViewEventTrigger, @AnalyticsEventBuilder _ events: () -> [AnalyticsEvent]) -> some View {
        let group = AnalyticsViewEventGroup(trigger: trigger, events: events())
        return self.trackViewAnalytics(groups: [group])
    }
}

// MARK: - View Extensions for view interactions
extension View {
    func trackInteractionAnalytics(groups: [AnalyticsInteractionEventGroup]) -> some View {
        let modifier = AnalyticsInteractionEventTrackingModifier(groups: groups)
        return self.modifier(modifier)
    }
    
    func trackInteractionAnalytics(for trigger: AnalyticsInteractionEventTrigger, events: [AnalyticsEvent]) -> some View {
        let group = AnalyticsInteractionEventGroup(trigger: trigger, events: events)
        return self.trackInteractionAnalytics(groups: [group])
    }
    
    /// Analytics modifier view extension for interaction with group builder support
    /// - Parameter groups: Analytics groups (builder)
    /// - Returns: View with modifier applied
    public func trackInteractionAnalytics(@AnalyticsInteractionEventGroupBuilder _ groups: () -> [AnalyticsInteractionEventGroup]) -> some View {
        let modifier = AnalyticsInteractionEventTrackingModifier(groups: groups())
        return self.modifier(modifier)
    }
    
    /// Analytics modifier view extension for interaction with event builder support
    /// - Parameters:
    ///   - trigger: View interaction event to associate events with
    ///   - events: Analytics events (builder)
    /// - Returns: View with modifier applied
    public func trackInteractionAnalytics(for trigger: AnalyticsInteractionEventTrigger, @AnalyticsEventBuilder _ events: () -> [AnalyticsEvent]) -> some View {
        let group = AnalyticsInteractionEventGroup(trigger: trigger, events: events())
        return self.trackInteractionAnalytics(groups: [group])
    }
    
    /// Analytics modifier view extension for tracking only the first interaction
    /// - Parameters:
    ///   - trigger: View interaction event type
    ///   - event: Analytics event
    /// - Returns: View with modifier applied
    public func trackFirstInteractionAnalytics(for trigger: AnalyticsInteractionEventTrigger, event: AnalyticsEvent) -> some View {
        let modifier = AnalyticsFirstInteractionEventTrackingModifier(event: event, trigger: trigger)
        return self.modifier(modifier)
    }
}
