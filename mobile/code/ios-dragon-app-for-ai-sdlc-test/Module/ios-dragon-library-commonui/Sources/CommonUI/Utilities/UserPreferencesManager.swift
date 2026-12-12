//
//  UserPreferencesManager.swift
//  CommonUI
//
//  Created by Paul Kim on 12/31/2025.
//

import Foundation

/// Manages the current user context for UserPreferences storage.
/// Set `currentUserId` when user logs in, clear it on logout.
public final class UserPreferencesManager: @unchecked Sendable {
    public static let shared = UserPreferencesManager()

    /// The current user's ID. Set this when user logs in, nil when logged out.
    public var currentUserId: String? {
        didSet {
            if currentUserId != oldValue {
                _cachedStorage = nil
            }
        }
    }

    private var _cachedStorage: UserDefaults?

    /// Returns the UserDefaults for the current user (or .standard if logged out)
    public var storage: UserDefaults {
        if let cached = _cachedStorage {
            return cached
        }
        let storage: UserDefaults
        if let id = currentUserId {
            storage = UserDefaults(suiteName: "userpreferences_\(id)") ?? .standard
        } else {
            storage = .standard
        }
        _cachedStorage = storage
        return storage
    }

    private init() {}
}
