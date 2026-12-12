//
//  SearchCriteria.swift
//  CommonData
//
//  Created by Bain Kennedy on 8/18/25.
//

import Foundation
import Observation

/// Portable search criteria for cross-module sharing
/// Contains only the essential search parameters without UI state
@Observable
public final class SearchCriteria: @unchecked Sendable {
    public var location: SearchLocationData
    public var checkInDate: Date?
    public var checkOutDate: Date?
    public var roomsAndGuests: RoomsAndGuestsData
    public var rateTypes: Set<RateTypeData>
    public var flexDateSearch: Bool
    
    @ObservationIgnored
    public var stayStartDate: Date?
    @ObservationIgnored
    public var stayEndDate: Date?
    @ObservationIgnored
    public var minimumStay: Int?
    
    public var currency: String?
    
    /// Coordinator for cross-module search editing
    /// Set by Shop module when creating SearchCriteria with ShopSearch
    public var editingCoordinator: SearchEditingCoordinator?
    
    public init(
        location: SearchLocationData = .shanghaiDefault,
        checkInDate: Date? = nil,
        checkOutDate: Date? = nil,
        roomsAndGuests: RoomsAndGuestsData = RoomsAndGuestsData(),
        rateTypes: Set<RateTypeData> = [.regularRate],
        flexDateSearch: Bool = false,
        currency: String? = nil
    ) {
        self.location = location
        self.checkInDate = checkInDate
        self.checkOutDate = checkOutDate
        self.roomsAndGuests = roomsAndGuests
        self.rateTypes = rateTypes
        self.flexDateSearch = flexDateSearch
        self.currency = currency
    }
    
    /// Check if dates have been explicitly set
    public var hasDatesSet: Bool {
        checkInDate != nil && checkOutDate != nil
    }
    
    /// Check if check-in date is explicitly set
    public var hasCheckInDate: Bool {
        checkInDate != nil
    }
    
    /// Check if check-out date is explicitly set
    public var hasCheckOutDate: Bool {
        checkOutDate != nil
    }
    
    /// Check if searching with points
    public var isSearchingWithPoints: Bool {
        rateTypes.contains { $0.category == .points && $0.isSelected == true }
    }
    
    /// Creates a copy of the current search criteria
    /// Note: The coordinator is shared, not copied
    public func copy() -> SearchCriteria {
        let copy = SearchCriteria(
            location: location,
            checkInDate: checkInDate,
            checkOutDate: checkOutDate,
            roomsAndGuests: roomsAndGuests,
            rateTypes: rateTypes,
            flexDateSearch: flexDateSearch,
            currency: currency
        )
        // Share the same coordinator
        copy.editingCoordinator = editingCoordinator
        return copy
    }
    
    /// Updates this instance with values from another SearchCriteria
    public func updateFrom(_ other: SearchCriteria) {
        self.location = other.location
        self.checkInDate = other.checkInDate
        self.checkOutDate = other.checkOutDate
        self.roomsAndGuests = other.roomsAndGuests
        self.rateTypes = other.rateTypes
        self.flexDateSearch = other.flexDateSearch
        self.stayStartDate = other.stayStartDate
        self.stayEndDate = other.stayEndDate
        self.minimumStay = other.minimumStay
        self.currency = other.currency
    }
    
    public func updateFrom(_ other: SearchCriteriaData) {
        if let checkInDate = other.checkInDate {
            self.checkInDate = checkInDate
        }
        if let checkOutDate = other.checkOutDate {
            self.checkOutDate = checkOutDate
        }
        if let rateType = other.rateType {
            addRateType(rateType: rateType)
        }
        if let flexDateSearch = other.flexDateSearch {
            self.flexDateSearch = flexDateSearch
        }
        if let roomsCount = other.roomsCount {
            self.roomsAndGuests.roomsCount = roomsCount
        }
        if let adultsCount = other.adultsCount {
            self.roomsAndGuests.adultsCount = adultsCount
        }
        // Overwrite both empty or have value
        self.currency = currency
    }
    
    public func addRateType(rateType: RateTypeData) {
        if let rateType = rateTypes.first(where: { $0.code == rateType.code }) {
            rateTypes.remove(rateType)
        }
        rateTypes.insert(rateType)
    }
}

// MARK: - Codable
extension SearchCriteria: Codable {
    enum CodingKeys: String, CodingKey {
        case location
        case checkInDate
        case checkOutDate
        case roomsAndGuests
        case rateTypes
        case flexDateSearch
        case currency
    }
    
    public convenience init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        self.init(
            location: try container.decode(SearchLocationData.self, forKey: .location),
            checkInDate: try container.decodeIfPresent(Date.self, forKey: .checkInDate),
            checkOutDate: try container.decodeIfPresent(Date.self, forKey: .checkOutDate),
            roomsAndGuests: try container.decode(RoomsAndGuestsData.self, forKey: .roomsAndGuests),
            rateTypes: try container.decode(Set<RateTypeData>.self, forKey: .rateTypes),
            flexDateSearch: try container.decode(Bool.self, forKey: .flexDateSearch),
            currency: try container.decode(String?.self, forKey: .currency)
        )
    }
    
    public func encode(to encoder: Encoder) throws {
        var container = encoder.container(keyedBy: CodingKeys.self)
        try container.encode(location, forKey: .location)
        try container.encodeIfPresent(checkInDate, forKey: .checkInDate)
        try container.encodeIfPresent(checkOutDate, forKey: .checkOutDate)
        try container.encode(roomsAndGuests, forKey: .roomsAndGuests)
        try container.encode(rateTypes, forKey: .rateTypes)
        try container.encode(flexDateSearch, forKey: .flexDateSearch)
        try container.encode(currency, forKey: .currency)
    }
}

// MARK: - Equatable
extension SearchCriteria: Equatable {
    public static func == (lhs: SearchCriteria, rhs: SearchCriteria) -> Bool {
        lhs.location == rhs.location &&
        lhs.checkInDate == rhs.checkInDate &&
        lhs.checkOutDate == rhs.checkOutDate &&
        lhs.roomsAndGuests == rhs.roomsAndGuests &&
        lhs.rateTypes == rhs.rateTypes &&
        lhs.flexDateSearch == rhs.flexDateSearch &&
        lhs.currency == rhs.currency
    }
}

// MARK: - Hashable
extension SearchCriteria: Hashable {
    public func hash(into hasher: inout Hasher) {
        hasher.combine(location)
        hasher.combine(checkInDate)
        hasher.combine(checkOutDate)
        hasher.combine(roomsAndGuests)
        hasher.combine(rateTypes)
        hasher.combine(flexDateSearch)
        hasher.combine(currency)
    }
}

public struct SearchCriteriaData: Sendable {
    
    public let checkInDate: Date?
    public let checkOutDate: Date?
    public let rateType: RateTypeData?
    public let flexDateSearch: Bool?
    public let roomsCount: Int?
    public let adultsCount: Int?
    public let currency: String?
    
    public init(checkInDate: Date? = nil,
                checkOutDate: Date? = nil,
                rateType: RateTypeData? = nil,
                roomsCount: Int? = nil,
                adultsCount: Int? = nil,
                flexDateSearch: Bool? = nil,
                currency: String? = nil
    ) {
        self.checkInDate = checkInDate
        self.checkOutDate = checkOutDate
        self.rateType = rateType
        self.roomsCount = roomsCount
        self.adultsCount = adultsCount
        self.flexDateSearch = flexDateSearch
        self.currency = currency
    }
    
    public var isEmpty: Bool {
        checkInDate == nil && checkOutDate == nil && rateType == nil && flexDateSearch == nil
    }
}

public extension SearchCriteria {
    var hasSpecialRateFilter: Bool {
        self.rateTypes.contains { $0.isSpecialRate && $0.isSelected }
    }
}

// MARK: - Legacy bridge snapshot
public extension SearchCriteria {
    struct LegacyCriteriaSnapshot: Equatable, Sendable {
        public let location: SearchLocationData
        public let label: String
        public let checkIn: Date?
        public let checkOut: Date?
        public let isFlexible: Bool
        public let roomsAndGuests: RoomsAndGuestsData
        public let rateTypes: Set<RateTypeData>
        public let currency: String?
    }
    
    var legacyCriteriaSnapshot: LegacyCriteriaSnapshot {
        .init(
            location: location,
            label: location.label,
            checkIn: checkInDate,
            checkOut: checkOutDate,
            isFlexible: flexDateSearch,
            roomsAndGuests: roomsAndGuests,
            rateTypes: rateTypes,
            currency: currency
        )
    }
}
