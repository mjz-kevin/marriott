//
//  TripStorage.swift
//  MarriottTrips
//
//  Created by Paul Kim on 10/17/2025.
//

import SwiftUI

/// Property wrapper using UserDefaults.didChangeNotification for cross-view reactivity.
///
/// Uses @State to hold an @Observable observer that watches UserDefaults changes.
/// When any UserDefaults value changes, the observer checks if it's our key and reloads.
///
/// Example usage:
/// ```swift
/// @TripStorage(.notificationReadState) var readState
/// ```
@propertyWrapper
public struct TripStorage<Value: Codable & Sendable>: DynamicProperty, @unchecked Sendable {
    @Environment(Trip.self) private var trip
    @State private var observer: UserDefaultsObserver<Value>
    private let key: TripStorageKey<Value>

    public init(_ key: TripStorageKey<Value>) {
        self.key = key
        self._observer = State(initialValue: UserDefaultsObserver(
            key: "_temp_key",
            defaultValue: key.defaultValue
        ))
    }

    public mutating func update() {
        let storageKey = "trip_\(trip.id)_\(key.name)"
        observer.updateKey(storageKey, defaultValue: key.defaultValue)
    }

    public var wrappedValue: Value {
        get { observer.value }
        nonmutating set { observer.setValue(newValue) }
    }

    public var projectedValue: Binding<Value> {
        Binding(
            get: { wrappedValue },
            set: { wrappedValue = $0 }
        )
    }

    @Observable
    final class UserDefaultsObserver<T: Codable>: @unchecked Sendable {
        var value: T
        private var currentKey: String
        private var notificationToken: NSObjectProtocol?

        init(key: String, defaultValue: T) {
            self.currentKey = key
            self.value = defaultValue

            self.notificationToken = NotificationCenter.default.addObserver(
                forName: UserDefaults.didChangeNotification,
                object: nil,
                queue: .main
            ) { [weak self] _ in
                guard let self else { return }
                self.value = self.loadValue(key: self.currentKey, defaultValue: self.value)
            }

            self.value = loadValue(key: key, defaultValue: defaultValue)
        }

        func updateKey(_ newKey: String, defaultValue: T) {
            guard newKey != currentKey else { return }
            currentKey = newKey
            value = loadValue(key: newKey, defaultValue: defaultValue)
        }

        func setValue(_ newValue: T) {
            value = newValue

            do {
                let encoded = try JSONEncoder().encode(newValue)
                UserDefaults.standard.set(encoded, forKey: currentKey)
            } catch {
                
            }
        }

        private func loadValue(key: String, defaultValue: T) -> T {
            if let data = UserDefaults.standard.data(forKey: key) {
                do {
                    return try JSONDecoder().decode(T.self, from: data)
                } catch {
                    return defaultValue
                }
            } else {
                return defaultValue
            }
        }

        deinit {
            if let notificationToken {
                NotificationCenter.default.removeObserver(notificationToken)
            }
        }
    }
}

// MARK: - Trip Storage Keys

public struct TripStorageKey<Value: Codable & Sendable>: Sendable {
    let name: String
    let defaultValue: Value

    public init(name: String, defaultValue: Value) {
        self.name = name
        self.defaultValue = defaultValue
    }
}

extension TripStorageKey where Value == NotificationReadState {
    static let notificationReadState = TripStorageKey(
        name: "notificationReadState",
        defaultValue: NotificationReadState()
    )
}
