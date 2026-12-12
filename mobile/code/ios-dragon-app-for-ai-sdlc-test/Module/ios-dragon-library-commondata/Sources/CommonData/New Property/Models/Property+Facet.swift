//
//  HotelAmenity.swift
//  MarriottSearch
//
//  Created by Nobel on 2026/1/21.
//

import CommonUI
import SwiftUI

public extension Property {
    enum Facet: String, CaseIterable, Hashable, Identifiable {
        // 酒店类型 (Hotel Types)
        case resortHotel = "resort"
        case extendedStay = "extended-stay"
        
        // 设施服务 (Facilities & Services)
        case petFriendly = "pet-friendly"
        case familyFriendly = "family"
        case swimmingPool = "pool"
        case freeBreakfast = "breakfast"
        case airportShuttle = "airport-shuttle"
        case kitchen
        case mobileRoomKey = "mobile-key"
        case evChargingStation = "ev-charging"
        
        // 活动 (Activities)
        case fitnessCenter = "fitness-center"
        case spaCenter = "spa"
        case tennis
        case beachAccess = "beach"
        case casino
        case golf
        
        // 食品饮料 (Food & Beverage)
        case hotelRestaurant = "restaurant-on-site"
        case roomService = "room-service"
        
        // 商务活动 (Business Activities)
        case businessCenter = "business-center"
        case highSpeedInternet = "internet"
        case parking
        case greenConcierge = "marriott-certified-wedding-planner"
        case meetingPlanner = "certified-meeting-planner"
        case meetingSpace = "meeting-space"
        
        public var id: String { rawValue }
    }
}
