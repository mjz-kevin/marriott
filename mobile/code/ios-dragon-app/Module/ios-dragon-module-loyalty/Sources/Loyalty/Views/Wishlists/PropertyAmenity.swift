//
//  PropertyAmenity.swift
//  Loyalty
//
//  Created by iwang632 on 2025/9/21.
//
import CommonData
import CommonUI

public enum PropertyAmenity: String, CaseIterable, Sendable {
    case freeBreakfast = "breakfast"
    case hasRestaurant = "restaurant-on-site"
    case beach = "beach"
    case golf = "golf"
    case tennis = "tennis"
    case casino = "casino"
    case ski = "ski"
    case spa = "spa"
    case evChargingStation = "ev-charging"
    case pool = "whirlpool-on-site"
    case kitchen = "kitchen"
    case pets = "pet-friendly"
    case airportShuttle = "airport-shuttle"
    case familyFriendly = "family-friendly"
    case fitnessCenter = "fitness-center"
    case mobileKey = "mobile-key"
    case roomService = "room-service"
    case businessCenter = "business-center"
    case meetingPlanner = "certified-meeting-planner"
    case weddingPlanner = "marriott-certified-wedding-planner"
    case parking = "parking"
    case internet = "internet"
    case allInclusive = "all-inclusive"

    var icon: Icon {
        switch self {
        case .pool: .hospitality(type: .pool)
        case .kitchen: .hospitality(type: .kitchen)
        case .freeBreakfast: .hospitality(type: .breakfast)
        case .hasRestaurant: .hospitality(type: .dining)
        case .fitnessCenter: .hospitality(type: .fitness_center)
        case .roomService: .hospitality(type: .requests)
        case .pets: .hospitality(type: .pet_friendly)
        case .spa: .hospitality(type: .spa)
        case .golf: .hospitality(type: .golf)
        case .tennis: .hospitality(type: .tennis)
        case .beach: .hospitality(type: .beach)
        case .casino: .hospitality(type: .casino)
        case .ski: .hospitality(type: .skiing)
        case .familyFriendly: .hospitality(type: .ritz_kids)
        case .evChargingStation: .hospitality(type: .ev_charging_station)
        case .airportShuttle: .hospitality(type: .shuttle)
        case .parking: .hospitality(type: .parking)
        case .weddingPlanner: .hospitality(type: .wedding_planner)
        case .internet: .hospitality(type: .wifi)
        case .businessCenter: .hospitality(type: .business_center)
        case .meetingPlanner: .hospitality(type: .meeting_space)
        case .allInclusive: .hospitality(type: .all_inclusive)
        case .mobileKey: .hospitality(type: .keyless_entry)
        }
    }

    var title: String {
        switch self {
        case .pool:
            WishlistScreen.WishlistLocalizable.wishlistAmenityPoolLabel.localizedString
        case .kitchen:
            WishlistScreen.WishlistLocalizable.wishlistAmenityKitchenLabel.localizedString
        case .freeBreakfast:
            WishlistScreen.WishlistLocalizable.wishlistAmenityBreakfastLabel.localizedString
        case .hasRestaurant:
            WishlistScreen.WishlistLocalizable.wishlistAmenityDiningLabel.localizedString
        case .fitnessCenter:
            WishlistScreen.WishlistLocalizable.wishlistAmenityFitnessLabel.localizedString
        case .roomService:
            WishlistScreen.WishlistLocalizable.wishlistAmenityRoomServiceLabel.localizedString
        case .pets:
            WishlistScreen.WishlistLocalizable.wishlistAmenityPetsLabel.localizedString
        case .spa:
            WishlistScreen.WishlistLocalizable.wishlistAmenitySpaLabel.localizedString
        case .golf:
            WishlistScreen.WishlistLocalizable.wishlistAmenityGolfLabel.localizedString
        case .tennis:
            WishlistScreen.WishlistLocalizable.wishlistAmenityTennisLabel.localizedString
        case .beach:
            WishlistScreen.WishlistLocalizable.wishlistAmenityBeachLabel.localizedString
        case .casino:
            WishlistScreen.WishlistLocalizable.wishlistAmenityCasinoLabel.localizedString
        case .ski:
            WishlistScreen.WishlistLocalizable.wishlistAmenitySkiLabel.localizedString
        case .familyFriendly:
            WishlistScreen.WishlistLocalizable.wishlistAmenityFamilyLabel.localizedString
        case .evChargingStation:
            WishlistScreen.WishlistLocalizable.wishlistAmenityEVChargingLabel.localizedString
        case .airportShuttle:
            WishlistScreen.WishlistLocalizable.wishlistAmenityAirportShuttleLabel.localizedString
        case .parking:
            WishlistScreen.WishlistLocalizable.wishlistAmenityParkingLabel.localizedString
        case .weddingPlanner:
            WishlistScreen.WishlistLocalizable.wishlistAmenityWeddingPlannerLabel.localizedString
        case .internet:
            WishlistScreen.WishlistLocalizable.wishlistAmenityInternetLabel.localizedString
        case .businessCenter:
            WishlistScreen.WishlistLocalizable.wishlistAmenityBusinessCenterLabel.localizedString
        case .meetingPlanner:
            WishlistScreen.WishlistLocalizable.wishlistAmenityMeetingPlannerLabel.localizedString
        case .allInclusive:
            WishlistScreen.WishlistLocalizable.wishlistAmenityAllInclusiveLabel.localizedString
        case .mobileKey:
            WishlistScreen.WishlistLocalizable.wishlistAmenityMobileKeyLabel.localizedString
        }
    }
}

extension PropertyAmenity {
    static func hasAmenityFor(amenityKey: PropertyAmenity, property: PropertyData) -> Bool {
        let multipleOptions : [PropertyAmenity] = [.evChargingStation, .golf, .fitnessCenter, .mobileKey, .spa]
        var result: Bool = false
        if multipleOptions.contains(amenityKey) {
            if amenityKey == .evChargingStation {
                result =  property.additionalInformation
                    .transportationInformation.filter { $0.attribute == "HAC.316" }.count > 0
            } else if amenityKey == .golf {
                result = property.hasGolf
            } else if amenityKey == .spa {
                result = property.hasSpa
            } else if amenityKey == .fitnessCenter {
                result = property.hasFitness
            } else if amenityKey == .mobileKey {
                result = property.mobileKeyEnabled
            }
        }
        result = property.matchingSearchFacets.contains(amenityKey.rawValue) || result
        return result
    }

    static func topAmenities(startIndex: Int, itemCount: Int, property: PropertyData) -> [WishlistPropertyAmenity] {
        let array = allCases.filter {
            hasAmenityFor(amenityKey: $0, property: property)
        }
        
        guard !array.isEmpty else { return [] }
        
        if array.count == 1 {
            return [WishlistPropertyAmenity(
                title: array[0].title,
                titleRawValue: array[0].rawValue)]
        }
        
        let amenitiesSlice = Array(array[startIndex..<startIndex + itemCount])
        let wlpa = amenitiesSlice.map { amenity in
            WishlistPropertyAmenity(
                title: amenity.title,
                titleRawValue: amenity.rawValue
            )
        }
        return Array(wlpa)
    }
    
    static func allPropertyAmenities(property: PropertyData) -> [WishlistPropertyAmenity] {
        let array = allCases.filter {
            hasAmenityFor(amenityKey: $0, property: property)
        }
        
        guard !array.isEmpty else { return [] }
        
        if array.count == 1 {
            return [WishlistPropertyAmenity(
                title: array[0].title,
                titleRawValue: array[0].rawValue)]
        }

        let wlpa = array.map { amenity in
            WishlistPropertyAmenity(
                title: amenity.title,
                titleRawValue: amenity.rawValue
            )
        }
        return Array(wlpa)
    }
}
