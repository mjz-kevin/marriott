//
//  Room.swift
//  MarriottTrips
//
//  Created by Paul Kim on 7/7/25.
//

import Foundation
import Common
import CommonUI
import UXL

struct Room: Equatable, Hashable {
    
    /// Unique identifier for this room
    var id: String?
    
    /// Unique identifier for the order item
    var productId: String?
    
    /// Confirmation number for this specific room
//    let confirmationNumber: String
    
    /// Cancellation number if room is canceled
//    var cancellationNumber: String?
    
    /// Room type code (e.g., "KING", "2DBL")
    var type: String?
    
    /// Display name of the room (e.g., "King Guest Room")
    var name: String?
    
    /// Detailed description of the room and its amenities
    var description: String?
    
    var longDescription: String?
    
    // MARK: - Visual Assets
    /// Room-specific images from the booked product
    var images: [MarriottImageSource] = []
    
    // MARK: - Rate Information
    /// Information about the room's rate
//    var rate: Rate?
    
    var rate: Rate = Rate()

    // MARK: - Terms and Conditions
    var termsAndConditions: TermsAndConditions = .init()

//    var pricing: Pricing?
    
    var nameAndDescription: String? {
        let joined = [name, description]
            .compactMap { $0 }
            .joined(separator: ", ")
        
        return joined.isEmpty ? nil : joined
    }
    
    var fullDisplayText: String? {
        longDescription ?? nameAndDescription
    }

}

extension Room {
    func hash(into hasher: inout Hasher) {
        hasher.combine(id)
    }
}

// MARK: - Rate Types

extension Room {

    struct Rate: Equatable {
        /// HotelRoomRate.name
        /// e.g. "Stay for Breakfast rate"
        var name: String?
        /// HotelRoomRate.description
        /// e.g. "includes American breakfast for 2 adults daily at Dos Caminos"
        var description: String?

//        var type: Lookup<String>?
//        var fnaTopOffPoints: Int?
//        var averageNightly: RateAmount?
//        var firstNight: RateAmount?
//        var subtotal: RateAmount?

        var details: [RateDetail] = []
        var averageNightlyRate: MonetaryAmount?

        var mode: RateMode {
            guard let firstAmount = details.first?.amount else { return .unknown }
            switch firstAmount {
            case .cash:
                return .cash(CashRateMode(
                    averageNightlyRatePerUnit: averageNightlyRate.map(CashRate.init(amount:))
                ))
            case .points(let pointsRate):
                return .points(PointsRateMode(
                    pointsPerUnit: pointsRate
                ))
            case .cashAndPoints(let cashAndPointsRate):
                return .cashAndPoints(CashAndPointsRateMode(
                    cashAndPointsPerUnit: cashAndPointsRate
                ))
            case .pointsPlusCashUpgrade(let cashAndPointsRate):
                return .pointsPlusCashUpgrade(PointsPlusCashUpgradeMode(
                    pointsPlusCashUpgradePerUnit: cashAndPointsRate
                ))
            case .unknown:
                return .unknown
            }
        }

    }
    
    struct CashRateMode: Equatable {
        var averageNightlyRatePerUnit: CashRate?
        var firstNightPerUnit: CashRate?
        var subtotalPerUnit: CashRate?
    }
    
    struct PointsRateMode: Equatable {
        var pointsPerUnit: PointsRate?
        var totalGuestNonViewableRatePerUnit: CashRate?
    }
    
    struct CashAndPointsRateMode: Equatable {
        var cashAndPointsPerUnit: CashAndPointsRate?
    }
    
    struct PointsPlusCashUpgradeMode: Equatable {
        var pointsPlusCashUpgradePerUnit: CashAndPointsRate?
        var totalGuestNonViewableRatePerUnit: CashRate?
    }
    
    struct RateDetail: Equatable, Identifiable {
        // TODO: - id exists in schema HotelRoomRateDetails.id
        var id: String { rateId + date.formatted(.monthDayYearPadded) }
        var rateId: String
        var planType: Lookup<String>?

        var amount: RateAmount
        var date: LocalDate

        var isFreeNight: Bool
        var isRedemption: Bool
        var isFna: Bool
        var fnaTopOffPoints: Int?

        var totalPoints: Int? {
            guard case .points(let pointsRate) = amount else { return nil }
            return pointsRate.points
        }

        var fnaAwardUsedPoints: Int? {
            guard isFna, let totalPoints else { return nil }
            let topOff = fnaTopOffPoints ?? 0
            let awardUsed = totalPoints - topOff
            return awardUsed > 0 ? awardUsed : nil
        }
    }

    enum RateMode: Equatable {
        case cash(CashRateMode)
        case points(PointsRateMode)
        case cashAndPoints(CashAndPointsRateMode)
        case pointsPlusCashUpgrade(PointsPlusCashUpgradeMode)
        case unknown
    }

    enum RateAmount: Equatable {
        case cash(CashRate)
        case points(PointsRate)
        case cashAndPoints(CashAndPointsRate)
        case pointsPlusCashUpgrade(CashAndPointsRate)
        case unknown
    }

    struct CashRate: Equatable {
        var amount: MonetaryAmount
    }
    
    struct PointsRate: Equatable {
        var points: Int
        var freeNightsPoints: Int?
    }
    
    struct CashAndPointsRate: Equatable {
        var amount: MonetaryAmount
        var points: Int
        var freeNightsPoints: Int?
    }
    
}

struct CashAmount: Equatable {
    var amount: MonetaryAmount
}

struct CashAndPointsAmount: Equatable {
    var amount: MonetaryAmount
    var points: Int
    var freeNightsPoints: Int?
}

struct PointsAmount: Equatable {
    var points: Int
    var freeNightsPoints: Int?
}

