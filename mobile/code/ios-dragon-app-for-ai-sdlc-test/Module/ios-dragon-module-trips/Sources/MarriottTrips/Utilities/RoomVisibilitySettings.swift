//
//  RoomVisibilitySettings.swift
//  MarriottTrips
//
//  Created by Paul Kim on 1/14/25.
//

import Foundation
import CommonUI

/// Settings for controlling room number visibility across the app
public struct RoomVisibilitySettings: UserPreferenceKey {
    /// Whether room numbers should be visible
    public var roomNumbersVisible: Bool = false

    public static var defaultValue: RoomVisibilitySettings {
        RoomVisibilitySettings()
    }
}