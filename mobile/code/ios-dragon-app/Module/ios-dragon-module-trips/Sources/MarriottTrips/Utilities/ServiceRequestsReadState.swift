//
//  ServiceRequestsReadState.swift
//  MarriottTrips
//
//  Created by Paul Kim on 1/21/25.
//

import Foundation
import CommonUI

struct ServiceRequestsReadState: UserPreferenceKey {

    var lastSeenRequests: [String: GuestServiceRequest] = [:]

    static var defaultValue: ServiceRequestsReadState { .init() }

    static func loadStoredValue() -> ServiceRequestsReadState {
        let storage = UserPreferencesManager.shared.storage
        let key = String(describing: Self.self)

        guard let data = storage.data(forKey: key),
              let value = try? JSONDecoder().decode(Self.self, from: data) else {
            return defaultValue
        }
        return value
    }

    func hasUnread(trip: String, request: GuestServiceRequest) -> Bool {
        let key = "\(trip):\(request.id)"
        guard let lastSeen = lastSeenRequests[key] else { return true }
        return lastSeen.status.code != request.status.code
    }

    mutating func markAsRead(trip: String, request: GuestServiceRequest) {
        let key = "\(trip):\(request.id)"
        lastSeenRequests[key] = request
    }
}
