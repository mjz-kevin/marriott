//
//  NotificationReadState.swift
//  MarriottTrips
//
//  Created by Paul Kim on 10/3/2025.
//

import Foundation

struct NotificationReadState: Codable, Sendable, Equatable {
    var readTimestamps: [String: Date] = [:]

    init() {}

    func isRead(_ notificationId: String) -> Bool {
        readTimestamps[notificationId] != nil
    }

    mutating func markAsRead(_ notificationId: String) {
        readTimestamps[notificationId] = Date()
    }

    mutating func markAllAsRead(_ notificationIds: [String]) {
        notificationIds.forEach { readTimestamps[$0] = .now }
    }

    func hasUnread(in notifications: [any TripNotification]) -> Bool {
        notifications.contains { !isRead($0.id) }
    }
}
