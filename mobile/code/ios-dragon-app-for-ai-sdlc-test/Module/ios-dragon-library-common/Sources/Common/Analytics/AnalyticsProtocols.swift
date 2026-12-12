//
//  AnalyticsEvent.swift
//  Common
//
//  Created by Alan Downs on 10/28/25.
//

import Foundation

// MARK: - Components
/// Analytics event type
public enum AnalyticsEventType: Equatable {
    case state
    case action(_ action: String?)
}

// MARK: - Base Protocol
/// Base tracking protocol
public protocol AnalyticsEvent {
    var type: AnalyticsEventType { get }
    var pageName: String { get }
    var properties: [AnalyticsIdentifier: any Codable]? { get }
}
