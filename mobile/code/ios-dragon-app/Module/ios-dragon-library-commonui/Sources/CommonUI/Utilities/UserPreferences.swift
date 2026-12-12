//
//  UserPreferences.swift
//  CommonUI
//
//  Created by Paul Kim on 8/13/2025.
//

import SwiftUI

// MARK: - UserPreferenceKey Protocol

/// Protocol for types that can be stored as user preferences
public protocol UserPreferenceKey: Codable {
    /// The default value to use when no value is stored
    static var defaultValue: Self { get }
}

// MARK: - UserPreferences Property Wrapper

/// Property wrapper for storing user preferences in UserDefaults.
/// Uses `UserDefaults.didChangeNotification` for cross-view reactivity.
///
/// Storage is determined by `UserPreferencesManager.shared.currentUserId`.
/// Set the userId when the user logs in, clear it on logout.
@propertyWrapper
public struct UserPreferences<Value: UserPreferenceKey>: DynamicProperty {
    @State private var observer: UserDefaultsObserver<Value>

    private let storageKey: String

    public init(_ type: Value.Type) {
        self.storageKey = String(describing: type)
        self._observer = State(initialValue: UserDefaultsObserver(
            key: storageKey,
            defaultValue: Value.defaultValue
        ))
    }

    public mutating func update() {
        observer.updateStorage(UserPreferencesManager.shared.storage, key: storageKey)
    }

    public var wrappedValue: Value {
        get { observer.value }
        nonmutating set { observer.setValue(newValue) }
    }

    /// Binding for SwiftUI views
    public var projectedValue: Binding<Value> {
        Binding(
            get: { wrappedValue },
            set: { wrappedValue = $0 }
        )
    }

    // MARK: - Observable Observer

    @Observable
    final class UserDefaultsObserver<T: Codable>: @unchecked Sendable {
        var value: T
        private var currentKey: String
        private var currentStorage: UserDefaults
        private let defaultValue: T
        private var notificationToken: NSObjectProtocol?

        init(key: String, defaultValue: T) {
            self.currentKey = key
            self.currentStorage = .standard
            self.defaultValue = defaultValue
            self.value = defaultValue

            self.notificationToken = NotificationCenter.default.addObserver(
                forName: UserDefaults.didChangeNotification,
                object: nil,
                queue: .main
            ) { [weak self] _ in
                guard let self else { return }
                self.value = self.loadValue()
            }
        }

        func updateStorage(_ newStorage: UserDefaults, key: String) {
            guard newStorage !== currentStorage || key != currentKey else { return }
            currentStorage = newStorage
            currentKey = key
            value = loadValue()
        }

        func setValue(_ newValue: T) {
            value = newValue

            do {
                let encoded = try JSONEncoder().encode(newValue)
                currentStorage.set(encoded, forKey: currentKey)
            } catch {
                // Encoding failed, value is still updated locally
            }
        }

        private func loadValue() -> T {
            if let data = currentStorage.data(forKey: currentKey) {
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
