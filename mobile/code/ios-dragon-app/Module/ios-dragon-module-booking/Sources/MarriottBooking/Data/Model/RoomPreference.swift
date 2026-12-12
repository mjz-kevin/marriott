//
//  RoomPreference.swift
//  MarriottBooking
//
//  Created by Sebastian Dombrowski on 2025/12/29.
//

import Foundation
import SwiftUI
import CommonUI

/// Enum defining all supported room preferences that guests can select
/// Raw values are eAPI codes used by the China DTT GraphQL API
public enum RoomPreference: String, Sendable, Hashable, CaseIterable {
    // Toiletry/Amenity preferences
    case extraTowels = "E6"
    case refrigerator = "R4"

    // Bed/Room preferences
    case crib = "C2"
    case rollawayBed = "R1"

    // Feather preferences
    case featherFreeRoom = "B5"
    case extraFeatherPillow = "V9"
    case extraFoamPillow = "Y2"
    case foamPillowRequested = "F2"

    /// The category this preference belongs toO
    public var category: RoomPreferenceCategory {
        switch self {
        case .extraTowels, .refrigerator, .crib, .rollawayBed:
            return .other
        case .featherFreeRoom:
            return .feather
        case .extraFeatherPillow, .extraFoamPillow, .foamPillowRequested:
            return .pillow
        }
    }

    /// Returns the preference that is mutually exclusive with this one, if any
    public var exclusiveWith: RoomPreference? {
        switch self {
        case .crib:
            return .rollawayBed
        case .rollawayBed:
            return .crib
        case .featherFreeRoom:
            return .extraFeatherPillow
        case .extraFeatherPillow:
            return .featherFreeRoom
        default:
            return nil
        }
    }

    /// Icon for this preference
    public var icon: Icon? {
        switch self {
        case .extraTowels:
            return .hospitality(type: .extra_towels)
        case .refrigerator:
            return .hospitality(type: .kitchen)
        case .crib:
            return .hospitality(type: .rollaway_crib)
        case .rollawayBed:
            return .hospitality(type: .rollaway_bed_or_cot)
        case .featherFreeRoom:
            return .hospitality(type: .feather_free)
        case .extraFeatherPillow:
            return .hospitality(type: .feather_pillow)
        case .extraFoamPillow:
            return .hospitality(type: .foam_pillow)
        case .foamPillowRequested:
            return .hospitality(type: .foam_pillow)
        }
    }

    /// Localized title for this preference
    public var localizedTitle: LocalizedStringResource {
        switch self {
        case .extraTowels:
            return .extraTowels
        case .refrigerator:
            return .refrigerator
        case .crib:
            return .crib
        case .rollawayBed:
            return .rollawayBed
        case .featherFreeRoom:
            return .featherFreeRoom
        case .extraFeatherPillow:
            return .extraFeatherPillow
        case .extraFoamPillow:
            return .extraFoamPillow
        case .foamPillowRequested:
            return .foamPillow
        }
    }

    /// Initialize from a DTT room add-on ID
    public init?(fromAddOnId id: String) {
        // DTT codes match the enum raw values
        self.init(rawValue: id)
    }
}

// MARK: - RoomPreferenceType Conformance

extension RoomPreference: RoomPreferenceType {
    public var id: String { rawValue }

    public var displayTitle: LocalizedStringResource {
        localizedTitle
    }
}

/// Categories for organizing room preferences
public enum RoomPreferenceCategory: String, Sendable, Hashable, CaseIterable {
    case housekeeping
    case accessibility
    case floor
    case bed
    case smoking
    case pillow
    case feather
    case other
    case extraTowels
    case refrigerator

    /// Display order for categories (lower numbers appear first)
    public var displayOrder: Int {
        switch self {
        case .housekeeping:
            return 0
        case .feather:
            return 1
        case .accessibility:
            return 2
        case .floor:
            return 3
        case .other:
            return 4
        case .extraTowels:
            return 5
        case .refrigerator:
            return 6
        case .pillow:
            return 7
        case .bed:
            return 8
        case .smoking:
            return 9
        }
    }

    /// Localized title for this category
    public var localizedTitle: LocalizedStringResource {
        switch self {
        case .housekeeping:
            return .housekeeping
        case .accessibility:
            return .accessibility
        case .floor:
            return .floor
        case .bed:
            return .bed
        case .smoking:
            return .smoking
        case .pillow:
            return .pillow
        case .feather:
            return .preferencesRoomOptions
        case .other:
            return .other
        case .extraTowels:
            return .extraTowels
        case .refrigerator:
            return .refrigerator
        }
    }
    
    public var isTitleVisible: Bool {
        self == .feather || self == .housekeeping || self == .other
    }

    /// Initialize from category code (from API)
    public init?(fromCategoryCode code: String?) {
        guard let code = code else {
            self = .other
            return
        }

        switch code.lowercased() {
        case "housekeeping":
            self = .housekeeping
        case "accessibility":
            self = .accessibility
        case "floor":
            self = .floor
        case "bed":
            self = .bed
        case "smoking":
            self = .smoking
        case "pillow":
            self = .pillow
        case "feather":
            self = .feather
        case "toiletry":
            self = .extraTowels
        case "amenity":
            self = .refrigerator
        default:
            self = .other
        }
    }

    /// Categories that use dynamic API preferences (pickers with sub-screens)
    public var isDynamic: Bool {
        switch self {
        case .accessibility, .floor, .bed, .smoking, .pillow:
            return true
        case .housekeeping, .feather, .other, .extraTowels, .refrigerator:
            return false
        }
    }
    
    public var isVisible: Bool {
        self != .bed && self != .smoking
    }

    /// Categories that have hardcoded RoomPreference enum cases
    public var isHardcoded: Bool {
        return !isDynamic
    }
}

/// Display type for room preferences (determines which UI component to render)
public enum PreferenceDisplayType: Sendable {
    case toggle      // Toggle switch (ON/OFF) - used for Feather-Free Room
    case checkbox    // Checkbox (can select multiple) - used for Other, Extra Towels, Refrigerator
    case picker      // Picker with navigation → - used for Pillow, Floor, Accessibility
    case radio       // Radio buttons - used for Housekeeping
}
