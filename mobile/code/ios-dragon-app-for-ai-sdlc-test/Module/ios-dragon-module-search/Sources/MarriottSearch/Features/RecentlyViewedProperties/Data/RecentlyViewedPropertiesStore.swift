//
//  RecentProperty.swift
//  MarriottShop
//
//  Created by John Suarez on 11/12/25.
//

import Foundation
import SwiftUI
import Synchronization

extension RecentlyViewedProperties {
    @Observable
    final class Store {
        static let _default = Mutex(Store(altCustomerId: nil))
        static var `default`: RecentlyViewedProperties.Store {
            return _default.withLock(\.self)
        }
        
        struct Property : Codable, Equatable, Identifiable {
            let id: String
            let lastViewed: Date
        }
        
        private(set) var properties: [Property] = [] {
            didSet {
                if let data = try? JSONEncoder().encode(properties), let string = String(data: data, encoding: .utf8) {
                    userDefaults.setValue(string, forKey: key)
                }
            }
        }
        
        private let key = "RecentlyViewedPropertiesKey"
        private let maxCount = 5
        private let expiration: TimeInterval = 30 * 24 * 60 * 60
        
        let altCustomerId: String?
        let userDefaults: UserDefaults
        
        init(altCustomerId: String?) {
            self.altCustomerId = altCustomerId
            self.userDefaults = UserDefaults.forUser(altCustomerId: altCustomerId)
            self.properties = {
                guard let string = userDefaults.string(forKey: key),
                      let data = string.data(using: .utf8),
                      let decoded = try? JSONDecoder().decode([Property].self, from: data)
                else {
                    return []
                }
                
                let now = Date()
                return decoded.filter { now.timeIntervalSince($0.lastViewed) < expiration }
            }()
        }
        
        func addProperty(id: String) {
            let now = Date()
            var updated = properties.filter { $0.id != id }
            updated.insert(Property(id: id, lastViewed: now), at: 0)
            
            if updated.count > maxCount {
                updated = Array(updated.prefix(maxCount))
            }
            
            properties = updated
        }
        
        func containsProperty(id: String) -> Bool {
            properties.map(\.id).contains(id)
        }
        
        func clearAll() {
            properties = []
        }
    }

}
