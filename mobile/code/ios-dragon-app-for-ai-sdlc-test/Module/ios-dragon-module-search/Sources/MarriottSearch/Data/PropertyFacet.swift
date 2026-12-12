//
//  HotelAmenity.swift
//  MarriottSearch
//
//  Created by Nobel on 2026/1/21.
//

import CommonData
import CommonUI
import SwiftUI

extension Property.Facet {
    enum Category: String, CaseIterable, Identifiable {
        case hotelType
        case facilities
        case activities
        case foodBeverage
        case business
        
        var id: String { rawValue }
        
        var localized: LocalizedStringResource {
            switch self {
            case .hotelType:
                .propertyFacetCategoryHotelType
            case .facilities:
                .propertyFacetCategoryFacilities
            case .activities:
                .propertyFacetCategoryActivities
            case .foodBeverage:
                .propertyFacetCategoryFoodBeverage
            case .business:
                .propertyFacetCategoryBusiness
            }
        }
    }
    
    var category: Category {
        switch self {
        case .resortHotel, .extendedStay:
            return .hotelType
        case .petFriendly, .familyFriendly, .swimmingPool, .freeBreakfast,
             .airportShuttle, .kitchen, .mobileRoomKey, .evChargingStation:
            return .facilities
        case .fitnessCenter, .spaCenter, .tennis, .beachAccess, .casino, .golf:
            return .activities
        case .hotelRestaurant, .roomService:
            return .foodBeverage
        case .businessCenter, .highSpeedInternet, .parking, .greenConcierge,
             .meetingPlanner, .meetingSpace:
            return .business
        }
    }
    
    var icon: Icon? {
        switch self {
        // 酒店类型
        case .resortHotel, .extendedStay:
            return nil
        // 设施服务
        case .petFriendly:
            return .hospitality(type: .pet_friendly)
        case .familyFriendly:
            return .hospitality(type: .family_travel)
        case .swimmingPool:
            return .hospitality(type: .pool)
        case .freeBreakfast:
            return .hospitality(type: .breakfast)
        case .airportShuttle:
            return .hospitality(type: .shuttle)
        case .kitchen:
            return .hospitality(type: .kitchen)
        case .mobileRoomKey:
            return .hospitality(type: .keyless_entry)
        case .evChargingStation:
            return .hospitality(type: .ev_charging_station)
        // 活动
        case .fitnessCenter:
            return .hospitality(type: .fitness_center)
        case .spaCenter:
            return .hospitality(type: .spa)
        case .tennis:
            return .hospitality(type: .tennis)
        case .beachAccess:
            return .hospitality(type: .beach)
        case .casino:
            return .hospitality(type: .casino)
        case .golf:
            return .hospitality(type: .golf)
        // 食品饮料
        case .hotelRestaurant:
            return .hospitality(type: .dining)
        case .roomService:
            return .hospitality(type: .requests)
        // 商务活动
        case .businessCenter:
            return .hospitality(type: .business_center)
        case .highSpeedInternet:
            return .hospitality(type: .wifi)
        case .parking:
            return .hospitality(type: .parking)
        case .greenConcierge:
            return .hospitality(type: .wedding_planner)
        case .meetingPlanner:
            return .hospitality(type: .events)
        case .meetingSpace:
            return .hospitality(type: .meeting_space)
        }
    }
    
    var localized: LocalizedStringResource {
        switch self {
        // 酒店类型
        case .resortHotel:
            .propertyFacetResortHotel
        case .extendedStay:
            .propertyFacetExtendedStay
        // 设施服务
        case .petFriendly:
            .propertyFacetPetFriendly
        case .familyFriendly:
            .propertyFacetFamilyFriendly
        case .swimmingPool:
            .propertyFacetSwimmingPool
        case .freeBreakfast:
            .propertyFacetFreeBreakfast
        case .airportShuttle:
            .propertyFacetAirportShuttle
        case .kitchen:
            .propertyFacetKitchen
        case .mobileRoomKey:
            .propertyFacetMobileRoomKey
        case .evChargingStation:
            .propertyFacetEvChargingStation
        // 活动
        case .fitnessCenter:
            .propertyFacetFitnessCenter
        case .spaCenter:
            .propertyFacetSpaCenter
        case .tennis:
            .propertyFacetTennis
        case .beachAccess:
            .propertyFacetBeachAccess
        case .casino:
            .propertyFacetCasino
        case .golf:
            .propertyFacetGolf
        // 食品饮料
        case .hotelRestaurant:
            .propertyFacetHotelRestaurant
        case .roomService:
            .propertyFacetRoomService
        // 商务活动
        case .businessCenter:
            .propertyFacetBusinessCenter
        case .highSpeedInternet:
            .propertyFacetHighSpeedInternet
        case .parking:
            .propertyFacetParking
        case .greenConcierge:
            .propertyFacetGreenConcierge
        case .meetingPlanner:
            .propertyFacetMeetingPlanner
        case .meetingSpace:
            .propertyFacetMeetingSpace
        }
    }
}
