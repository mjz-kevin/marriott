//
//  NewSearchCriteria.swift
//  CommonData
//
//  Created by Nobel on 2026/1/14.
//

import Foundation
import CoreLocation

public struct NewSearchCriteria: Codable, Hashable, Sendable, Equatable {
    public var id: UUID
    
    public var label: String
    public var searchFactor: SearchFactor
    public var isNearbySearch: Bool {
        if case .nearby = searchFactor {
            return true
        } else {
            return false
        }
    }
    public var isMapAreaSearch: Bool {
        if case .mapArea = searchFactor {
            true
        } else {
            false
        }
    }

    public var dates: Dates
    public var roomsAndGuests: RoomsAndGuests
    public var rateCategories: [Rate.Category]
    public var sortOption: SortOption
    public var includeTaxAndFees: Bool
    public var roomAvaliableHotelOnly: Bool
    public var currency: String?
    public var selectedBrandIds: Set<String> = []
    
    public enum PreferedDisplayMode: Codable, Sendable {
        case map
        case list
    }
    public var preferedDisplayMode: PreferedDisplayMode = .list
    
    public init(
        id: UUID = UUID(),
        label: String,
        searchFactor: SearchFactor,
        dates: Dates,
        roomsAndGuests: RoomsAndGuests = .init(),
        rateCategories: [Rate.Category] = [.standard],
        sortOption: SortOption = .distance,
        includeTaxAndFees: Bool = true,
        roomAvaliableHotelOnly: Bool = true,
        currency: String? = "CNY"
    ) {
        self.id = id
        self.label = label
        self.searchFactor = searchFactor
        self.dates = dates
        self.roomsAndGuests = roomsAndGuests
        self.rateCategories = rateCategories
        self.sortOption = sortOption
        self.includeTaxAndFees = includeTaxAndFees
        self.roomAvaliableHotelOnly = roomAvaliableHotelOnly
        self.currency = currency
    }
    
    public mutating func addRateCategory(_ category: Rate.Category) {
        guard !rateCategories.contains(category) else { return }
        rateCategories.append(category)
    }
}

extension NewSearchCriteria {
    public var isUsePoints: Bool {
        get {
            rateCategories.contains { $0 == .points }
        }
        set {
            if newValue {
                if !isUsePoints {
                    rateCategories.append(.points)
                }
            } else {
                rateCategories = rateCategories.filter { $0 != .points }
            }
        }
    }
    public var hasSpecialRates: Bool {
        !rateCategories.filter { ![.standard, .points].contains($0) }.isEmpty
    }
}

extension NewSearchCriteria {
    public enum SearchFactor: Codable, Sendable, Hashable {
        /// ~ 50 miles
        public static let defaultDistance: Double = 80467.2
        /// ~ 200 miles
        public static let expandedDistance: Double = 321868.8
        
        case location(country: String, state: String? = nil)
        case coordinate(center: CLLocationCoordinate2D, distance: Double = SearchFactor.defaultDistance)
        case nearby(distance: Double = SearchFactor.defaultDistance)
        case properties(codes: [String])
        case mapArea(center: CLLocationCoordinate2D)
    }
}

extension NewSearchCriteria.SearchFactor {
    public var coordinate: CLLocationCoordinate2D? {
        switch self {
        case .coordinate(let center, _): return center
        default: return nil
        }
    }
    
    public var distance: Double? {
        switch self {
        case .coordinate(_, let distance): return distance
        case .nearby(let distance): return distance
        default: return nil
        }
    }
    
    public var countryCode: String? {
        switch self {
        case .location(let country, let state): return country
        default: return nil
        }
    }
}


extension NewSearchCriteria {
    public struct Dates: Codable, Sendable, Hashable {
        public var checkIn: Date
        public var checkOut: Date
        public var isFlexible: Bool
        public var avaliableStart: Date?
        public var avaliableEnd: Date?
        public var minimalStay: Int?
        
        public init(
            checkIn: Date,
            checkOut: Date,
            isFlexible: Bool = false,
            avaliableStart: Date? = nil,
            avaliableEnd: Date? = nil,
            minimalStay: Int? = nil
        ) {
            self.checkIn = checkIn
            self.checkOut = checkOut
            self.isFlexible = isFlexible
            self.avaliableStart = avaliableStart
            self.avaliableEnd = avaliableEnd
            self.minimalStay = minimalStay
        }
        
        public mutating func fixDatesToTodayIfNeeded() {
            let today = Date.now.startOfDay
            switch today {
            case ..<checkIn: return
            case checkIn..<checkOut:
                checkIn = today
                return
            case checkOut...:
                let defaultDates = NewSearchCriteria.default.dates
                checkIn = defaultDates.checkIn
                checkOut = defaultDates.checkOut
                return
            default: return
            }
        }
    }
}

extension NewSearchCriteria {
    public struct RoomsAndGuests: Codable, Sendable, Hashable {
        
        /// `0` stands for 0~12 monthes
        public typealias Age = Int
        
        public var roomsCount: Int
        public var adultsCount: Int
        public var childrenAges: [Age]
        public var childrenCount: Int {
            childrenAges.count
        }
        public var hasPets: Bool
        public var totalGuestsCount: Int {
            adultsCount + childrenCount
        }
        
        public init(
            roomsCount: Int = 1,
            adultsCount: Int = 1,
            childrenAges: [Age] = [],
            hasPets: Bool = false
        ) {
            self.roomsCount = roomsCount
            self.adultsCount = adultsCount
            self.childrenAges = childrenAges
            self.hasPets = hasPets
        }
    }
}

extension NewSearchCriteria {
    public enum SortOption: Codable, Sendable, Hashable, CaseIterable {
        case distance
        case lowestPrice
        case highestPrice
        case city
        case guestRating
    }
}

extension NewSearchCriteria {
    public static var `default`: Self {
        let today = Date.now.startOfDay
        let tomorrow = Calendar.current.date(byAdding: .day, value: 1, to: today) ?? Date.distantFuture
        return .init(
            label: "无论何处",
            searchFactor: .nearby(),
            dates: .init(checkIn: today, checkOut: tomorrow)
        )
    }

    public static var shanghai: Self {
        let today = Date.now.startOfDay
        let tomorrow = Calendar.current.date(byAdding: .day, value: 1, to: today) ?? Date.distantFuture
        return .init(
            label: "上海",
            searchFactor: .coordinate(center: .shanghaiCenter, distance: SearchFactor.defaultDistance),
            dates: .init(checkIn: today, checkOut: tomorrow)
        )
    }
}
