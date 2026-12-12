//
//  SearchProductService.swift
//  MarriottBooking
//
//  Created by lyang008 on 2025/7/9.
//

import Foundation
import UXL

fileprivate typealias UXLAsHotelRoom = BookingUXLGraph.IOSChinaProductSearchByPropertyConnectionFragment.Edge.Node.AsHotelRoom

final class SearchProductService: Sendable {
    private let offset: Int = 0
    private let uxl: GraphQLProvider
    
    public init(uxl: GraphQLProvider) {
        self.uxl = uxl
    }
    
    /// Retrieves room data from local cache or from uxl.
    /// Can force property data update from uxl
    /// Affects local cached data for properties
    /// - Parameters:
    ///   - propertyId: Property id to retrieve
    ///   - forceRefresh: Force property data update from uxl regardless of local cache
    /// - Returns: a list of rooms of the property
    func getRooms(by propertyId: String, options: BookingUXLGraph.ProductSearchOptionsInput, forceRefresh: Bool = false) async throws -> [Room] {
        try Task.checkCancellation()
        let query = BookingUXLGraph.IOSChinaSearchProductsByPropertyQuery(
            offset: .init(integerLiteral: Int32(offset)),
            limit: nil,
            search: .init(propertyId: propertyId, options: options)
        )
        let response = try await uxl.fetch(
            query: query,
            cachePolicy: .networkOnly
        )
        
        let rooms = response.data?.mapToRooms() ?? []
        
        let hasSpecialRateFilter: Bool = {
            guard case let .some(rateRequestTypes) = options.rateRequestTypes else { return false }

            let specialTypes: Set<BookingUXLGraph.RateRequestType> = [
                .aaa,
                .gov,
                .senior,
                .cluster,
                .discount,
                .exclusive,
                .specialRates,
            ]

            return rateRequestTypes
                .compactMap { $0 }
                .contains { option in
                    guard case let .some(typeEnum) = option.type else { return false }
                    guard let value = typeEnum.value else { return false }
                    return specialTypes.contains(value)
                }
        }()

        return rooms.sorted { lhs, rhs in
            if hasSpecialRateFilter, lhs.hasSpecialRate != rhs.hasSpecialRate {
                return lhs.hasSpecialRate && !rhs.hasSpecialRate
            }

            let lhsPoints = lhs.lowestPoints?.pointsPerStay.points ?? .max
            let rhsPoints = rhs.lowestPoints?.pointsPerStay.points ?? .max
            let lhsPrice = lhs.lowestCash?.pricePerRoomNight.amount ?? .infinity
            let rhsPrice = rhs.lowestCash?.pricePerRoomNight.amount ?? .infinity
            let lhsPriceOfMixed = lhs.lowestMixed?.pricePerRoomNight.amount ?? .infinity
            let rhsPriceOfMixed = rhs.lowestMixed?.pricePerRoomNight.amount ?? .infinity
            
            if lhsPoints != rhsPoints {
                return lhsPoints < rhsPoints
            }
            
            if lhsPriceOfMixed != rhsPriceOfMixed {
                return lhsPriceOfMixed < rhsPriceOfMixed
            }
            
            return lhsPrice < rhsPrice
        }
    }
    
    func getRoomTermsAndConditions(by productId: String) async throws -> Room.Terms? {
        let query = BookingUXLGraph.IOSChinaProductByIdTermsAndConditionsQuery(
            productId: productId
        )
        let response = try await uxl.fetch(
            query: query,
            cachePolicy: .cacheFirst
        )
        
        if let termsAndConditions = response.data?.commerce.product.productById?.asHotelRoom?.termsAndConditions {
            var rules: [Room.Terms.Rule] {
                if let rules = termsAndConditions.rules {
                    return rules.compactMap { rule in
                        if let rule,
                           let lookup = rule.type,
                           let code = Room.Terms.Rule.Code(rawValue: lookup.code)
                        {
                            return Room.Terms.Rule(
                                code: code,
                                title: lookup.description ?? "",
                                descriptions: rule.descriptions?.compactMap { $0 } ?? [],
                                isRefundable: !(rule.nonRefundable ?? true),
                                isMustAccept: termsAndConditions.mustAcceptTermsAndConditions ?? false,
                                dateTime: rule.dateTime?.date
                            )
                        }
                        return nil
                    }
                }
                return []
            }
            var reward: Room.Reward? {
                if let rewardBenefit = termsAndConditions.rewardBenefit {
                    return .init(
                        isApplied: rewardBenefit.invoked ?? false,
                        description: rewardBenefit.descriptions?.compactMap { $0 } ?? []
                    )
                }
                return nil
            }
            return .init(
                roomId: productId,
                isMustAccept: termsAndConditions.mustAcceptTermsAndConditions ?? false,
                isVerificationRequired: termsAndConditions.verificationRequired ?? false,
                productRules: rules,
                reward: reward,
                freeCancellationDate: termsAndConditions.freeCancellationUntil?.date
            )
        }
        return nil
    }

    func getRoomUpgrade(orderId: String, isLogin: Bool) async throws -> [RoomUpgrade] {
        let query = BookingUXLGraph.IOSChinaGetRoomUpgradeQuery(orderId: orderId,
                                                              membersOnly: .init(booleanLiteral: isLogin),
                                                              limit: 5,
                                                              offset: 0,
                                                              sort: .some(.init(rateAmountMode: .case(.averageNightlyRatePerUnit), direction: .case(.asc))))
        let response = try await uxl.fetch(
            query: query,
            cachePolicy: .networkOnly
        )

        guard let order = response.data?.order?.items?.first else { return [] }

        return order?.mapToRoomUpgrade() ?? []
    }

}

