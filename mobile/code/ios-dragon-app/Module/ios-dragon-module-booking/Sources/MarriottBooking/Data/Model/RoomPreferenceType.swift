//
//  RoomPreferenceType.swift
//  MarriottBooking
//
//  Created by Sebastian Dombrowski on 2025/12/31.
//

import Foundation
import CommonUI

/// Common protocol for both hardcoded and dynamic room preferences
public protocol RoomPreferenceType: Sendable, Hashable, Identifiable {
    var id: String { get }
    var displayTitle: LocalizedStringResource { get }
    var category: RoomPreferenceCategory { get }
    var icon: Icon? { get }
}

/// Extension for common UI logic
public extension RoomPreferenceType {
    var displayType: PreferenceDisplayType {
        switch category {
        case .feather:
            return .toggle
        case .other, .extraTowels, .refrigerator:
            return .checkbox
        case .housekeeping:
            return .radio
        case .accessibility, .floor, .bed, .smoking, .pillow:
            return .picker
        }
    }
}
