//
//  SearchCriteria+Booking.swift
//  MarriottBooking
//
//  Created by Assistant on 2025/8/20.
//

import Foundation
import CommonData

extension SearchCriteria {
    /// Convert SearchCriteria to booking-specific SearchProductOptions for GraphQL queries
    func toSearchProductOptions(
        isLoggedIn: Bool = false,
        groupBookingCodes: [String]? = nil
    ) -> SearchProductOptions? {
        // Require dates for booking search
        guard let checkIn = checkInDate,
              let checkOut = checkOutDate else { return nil }
        
        return SearchProductOptions(
            startDate: checkIn,
            endDate: checkOut,
            quantity: roomsAndGuests.roomsCount,
            productRoomType: getProductRoomTypes(),
            rateRequestTypes: getRateRequestTypes(
                isLoggedIn: isLoggedIn,
                groupBookingCodes: groupBookingCodes
            ),
            numberInParty: roomsAndGuests.adultsCount + roomsAndGuests.childrenCount,
            hasPet: roomsAndGuests.hasPets
        )
    }

    /// Maps reslink booking codes to GROUP rate request types (Android `getGroupRateTypeOptions`).
    static func groupRateRequestTypes(from bookingCodes: [String]) -> [BookingUXLGraph.RateRequestTypeOption] {
        bookingCodes
            .filter { !$0.isEmpty }
            .map { .init(type: .init(.group), value: .init(stringLiteral: $0)) }
    }
    
    /// Map rate types to booking GraphQL rate request types
    private func getRateRequestTypes(
        isLoggedIn: Bool = false,
        groupBookingCodes: [String]? = nil
    ) -> [BookingUXLGraph.RateRequestTypeOption] {
        if let groupBookingCodes, !groupBookingCodes.isEmpty {
            return Self.groupRateRequestTypes(from: groupBookingCodes)
        }

        var requestTypes: [BookingUXLGraph.RateRequestTypeOption] = []
        
        for rateType in rateTypes {
            guard rateType.isSelected else { continue }
            switch rateType.category {
            case .regularRate:
                requestTypes.append(.init(type: .init(.standard)))
                requestTypes.append(.init(type: .init(.packages)))
            case .points:
                requestTypes.append(.init(type: .init(.redemption)))
                requestTypes.append(.init(type: .init(.points)))
            case .aaa:
                requestTypes.append(.init(type: .init(.aaa)))
            case .governmentMilitary:
                requestTypes.append(.init(type: .init(.gov)))
            case .seniorDiscount:
                requestTypes.append(.init(type: .init(.senior)))
            case .userInput:
                // For user input, use the code as a cluster or exclusive rate
                if !rateType.code.isEmpty {
                    requestTypes.append(.init(type: .init(.packages)))
                    requestTypes.append(.init(type: .init(.cluster), value: .init(stringLiteral: rateType.code)))
                }
            }
        }
        
        let standardRate: BookingUXLGraph.RateRequestTypeOption = .init(type: .init(.standard))
        let packagesRate: BookingUXLGraph.RateRequestTypeOption = .init(type: .init(.packages))
        if !requestTypes.contains(standardRate) {
            requestTypes.append(standardRate)
            requestTypes.append(packagesRate)
            requestTypes = requestTypes.uniqued()
        }
        
        // Add MRM member rate when logged in
        if isLoggedIn {
            requestTypes.append(.init(type: .init(.cluster), value: .init(stringLiteral: ClusterCode.mrm.rawValue)))
        }
        
        return requestTypes
    }
    
    /// Get default product room types for search
    private func getProductRoomTypes() -> [BookingUXLGraph.ProductRoomType] {
        // Default to showing all available rooms
        return [.all]
    }
}

// MARK: - Extension for creating SearchProductOptions from SearchCriteria
extension SearchProductOptions {
    /// Create SearchProductOptions from CommonData SearchCriteria
    /// Returns nil if required dates are not set
    static func from(_ criteria: SearchCriteria) -> SearchProductOptions? {
        return criteria.toSearchProductOptions()
    }
}
