//
//  StayStatus.swift
//  MarriottTrips
//
//  Created by Paul Kim on 8/13/2025.
//


import UXL

// MARK: Stay Status

/// Guest stay status
enum StayStatus: CaseIterable, Sendable {
    case checkInEligible
    case checkInModifiable
    case checkOutEligible
    case notEligible // renamed from `none` to `notEligible` due to conflict with the Optional `none` case.
}

// MARK: Mapping

extension StayStatus: GraphQLEnumMappable {
    
    typealias Source = TripsUXLGraph.HotelOpsStayStatusType
    
    init(from source: Source) {
        switch source {
        case .checkInEligible: self = .checkInEligible
        case .checkInModifiable: self = .checkInModifiable
        case .checkOutEligible: self = .checkOutEligible
        case .none: self = .notEligible
        }
    }
    
}
