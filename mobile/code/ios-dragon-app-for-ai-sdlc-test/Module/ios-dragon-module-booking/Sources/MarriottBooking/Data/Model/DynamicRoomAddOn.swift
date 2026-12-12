//
//  DynamicRoomAddOn.swift
//  MarriottBooking
//
//  Created by Sebastian Dombrowski on 2025/12/31.
//

import Foundation
import CommonUI

/// Represents a room add-on preference loaded dynamically from the API
/// Used for categories like accessibility, floor, bed, smoking, pillow
public struct DynamicRoomAddOn: RoomPreferenceType {
    public let id: String
    public let description: String
    private let categoryCode: String?
    public let startDate: String?
    public let endDate: String?
    public let statusCode: String?

    public init(
        id: String,
        description: String,
        categoryCode: String?,
        startDate: String? = nil,
        endDate: String? = nil,
        statusCode: String? = nil
    ) {
        self.id = id
        self.description = description
        self.categoryCode = categoryCode
        self.startDate = startDate
        self.endDate = endDate
        self.statusCode = statusCode
    }

    public var displayTitle: LocalizedStringResource { description.localizedStringResource }

    public var category: RoomPreferenceCategory {
        RoomPreferenceCategory(fromCategoryCode: categoryCode) ?? .other
    }

    public var icon: Icon? {
        // Generic fallback based on category
        switch category {
        case .accessibility:
            return .hospitality(type: .accessibility)
        case .floor:
            return .hospitality(type: .high_floor)
        case .bed:
            return .hospitality(type: .bed)
        case .smoking:
            return .china(type: .smoking_rooms)
        case .pillow:
            return .hospitality(type: .foam_pillow)
        default:
            return nil
        }
    }
}
