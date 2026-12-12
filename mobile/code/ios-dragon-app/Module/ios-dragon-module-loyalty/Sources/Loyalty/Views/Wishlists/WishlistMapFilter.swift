//
//  WishlistMapFilter.swift
//  Loyalty
//
//  Created by iwang632 on 2025/9/19.
//

import CommonUI
import SwiftUI

enum HotelTypeSection: String, CaseIterable {
    case hotelType
    
    var sectionTitle: String {
        switch self {
        case .hotelType:
            return WishlistScreen.WishlistLocalizable.wishlistMapFiltersHotelTypeTitleLabel.localizedString
        }
    }
}

enum PropertyTypeOption: String, CaseIterable {
    case resort
    case newHotel
    case extendedStay
    
    var title: String {
        switch self {
        case .resort:
            return WishlistScreen.WishlistLocalizable.wishlistMapFiltersHotelTypeResortTitleLabel.localizedString
        case .newHotel:
            return WishlistScreen.WishlistLocalizable.wishlistMapFiltersHotelTypeNewHotelTitleLabel.localizedString
        case .extendedStay:
            return WishlistScreen.WishlistLocalizable.wishlistMapFiltersHotelTypeExtendedStayTitleLabel.localizedString
        }
    }
    
    var icon: Icon {
        .system(type: .check)
    }
}

enum FilterSectionType: String, CaseIterable {
    case amenities
    case activities
    case transportation
    case businessEvents
    
    var sectionTitle: String {
        switch self {
        case .amenities:
            return WishlistScreen.WishlistLocalizable.wishlistMapFiltersAmenitiesSectionHeaderTitleLabel.localizedString
        case .activities:
            return WishlistScreen.WishlistLocalizable.wishlistMapFiltersActivitiesSectionHeaderTitleLabel.localizedString
        case .transportation:
            return WishlistScreen.WishlistLocalizable.wishlistMapFiltersTransportationSectionHeaderTitleLabel.localizedString
        case .businessEvents:
            return WishlistScreen.WishlistLocalizable.wishlistMapFiltersBusinessEventsSectionHeaderTitleLabel.localizedString
        }
    }
}

struct PropertyTypeButton {
    var type: PropertyTypeOption
    var isEnabled: Bool
}

// Amenities
struct MapFilterOptionList: Sendable {
    let hotelTypeSections: [HotelTypeSection] = [.hotelType]
    let filterSectionsOptions: [FilterSectionType] = [.amenities, .activities, .transportation, .businessEvents]
    var filterSectionsDictionary: [FilterSectionType: [PropertyAmenity]] {
        [.amenities: amenitiesGroup,
         .activities: activitiesGroup,
         .transportation: transportationGroup,
         .businessEvents: businessEventsGroup]
    }
    var filterSectionValuesDictionary: [FilterSectionType: Int] = {
        [.amenities: 0,
         .activities: 0,
         .transportation: 0,
         .businessEvents: 0]
    }()
    
    var filterSections: [[PropertyAmenity]] {
        filterSectionsOptions.compactMap { type in
            filterSectionsDictionary[type]
        }
    }
    
    var amenitiesGroup: [PropertyAmenity] {
        [.pool, .kitchen, .freeBreakfast, .hasRestaurant, .fitnessCenter, .roomService, .pets, .allInclusive]
    }
    
    var activitiesGroup: [PropertyAmenity] {
        [.spa, .golf, .tennis, .beach, .casino, .ski, .familyFriendly]
    }
    
    var transportationGroup: [PropertyAmenity] {
        [.evChargingStation, .airportShuttle, .parking]
    }
    
    var businessEventsGroup: [PropertyAmenity] {
        [.weddingPlanner, .internet, .businessCenter, .meetingPlanner]
    }
    
    func amenityHeaderSelectionCount(for filterSection: FilterSectionType) -> String {
        guard filterSectionsOptions.firstIndex(of: filterSection) != nil else { return "" }
        let count: Int = filterSectionValuesDictionary[filterSection] ?? 0
        return count >= 1 ? " (\(count))" : ""
    }
    
    func hotelItems(for section: HotelTypeSection) -> [PropertyTypeOption] {
        switch section {
        case .hotelType:
            return [.resort, .newHotel, .extendedStay]
        }
    }
    
    func filterItems(for section: FilterSectionType) -> [PropertyAmenity] {
        filterSectionsDictionary[section] ?? []
    }
    
    mutating func updateValueForFilterSections(with values: [Int]) {
        filterSectionsOptions.enumerated().forEach { index, sectionType in
            filterSectionValuesDictionary[sectionType] = values.isEmpty ? 0 : values[index]
        }
    }
}

enum FilterOptions: Int, CaseIterable, Identifiable {
    case resort
    case extendedStay
    case newHotel
    
    var id: Int { rawValue }
}

struct WishlistPropertyAmenity: Identifiable, Hashable, Sendable {
    var id: String
    var title: String
    var titleRawValue: String
    var iconImageName: String

    init(title: String = "", iconImageName: String = "", titleRawValue: String = "") {
        self.id = UUID().uuidString
        self.title = title
        self.iconImageName = iconImageName
        self.titleRawValue = titleRawValue
    }
}
