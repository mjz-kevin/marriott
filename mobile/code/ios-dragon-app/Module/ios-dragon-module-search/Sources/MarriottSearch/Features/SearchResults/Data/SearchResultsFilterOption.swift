//
//  File.swift
//  MarriottSearch
//
//  Created by Nobel on 2026/1/20.
//

import Foundation
import os
import Common
import CommonUI
import CommonData

private let logger = Logger(subsystem: "SearchResults", category: "Filter")

extension SearchResults {
    struct FilterOption: Equatable {
        var selectedPointsRange: ClosedRange<CGFloat>? = nil
        var selectedCashRange: ClosedRange<CGFloat>? = nil
        var selectedDistanceRange: CGFloat? = nil
        var selectedFacetIds: Set<String> = []
        var selectedNewProperty: Bool = false
        
        /// Applies `hasPets` ↔ pet-friendly facet rule without mutating the stored filter option.
        func applyingPetsRule(from searchCriteria: NewSearchCriteria) -> Self {
            var option = self
            if searchCriteria.roomsAndGuests.hasPets {
                option.selectedFacetIds.insert(Property.Facet.petFriendly.rawValue)
            } else {
                option.selectedFacetIds.remove(Property.Facet.petFriendly.rawValue)
            }
            return option
        }
        
        mutating func resetSelectedRanges() {
            selectedCashRange = nil
            selectedPointsRange = nil
            selectedDistanceRange = nil
        }
    }
}

extension [SearchResults.Item] {
    @MainActor
    func filtered(
        by filterOption: SearchResults.FilterOption,
        and searchCriteria: NewSearchCriteria,
        with properties: [Property]
    ) -> Self {
        let result = filter { item in
            guard let property = (properties.first { $0.persistentModelID == item.propertyPersistentId }) else {
                logger.info("\(item.propertyId) filtered out: not in given properties")
                return false
            }
            
            if !filterOption.selectedFacetIds.isEmpty {
                guard let facets = property.facets else {
                    logger.info("\(property.id) filtered out: no facets")
                    return false
                }
                guard filterOption.selectedFacetIds.isSubset(of: facets) else {
                    logger.info("\(property.id) filtered out: selectedFacetIds \(filterOption.selectedFacetIds) not subset of \(facets)")
                    return false
                }
            }
            
            if filterOption.selectedNewProperty {
                guard property.isNewProperty == true else {
                    logger.info("\(property.id) filtered out: not a new property")
                    return false
                }
            }
            
            if searchCriteria.isUsePoints {
                if let selectedPointsRange = filterOption.selectedPointsRange {
                    if let lowestPoints = item.lowestRates.lowestPoints?.amount {
                        guard selectedPointsRange.contains(CGFloat(lowestPoints)) else {
                            logger.info("\(property.id) filtered out: points \(lowestPoints) out of range \(selectedPointsRange)")
                            return false
                        }
                    } else if searchCriteria.roomAvaliableHotelOnly {
                        logger.info("\(property.id) filtered out: no points available and roomAvaliableHotelOnly is true")
                        return false
                    }
                }
            } else {
                if let lowestCash = item.lowestRates.lowestCash {
                    if let selectedCashRange = filterOption.selectedCashRange {
                        if searchCriteria.includeTaxAndFees {
                            guard selectedCashRange.contains(lowestCash.total.amount.cgFloatValue) else {
                                logger.info("\(property.id) filtered out: cash total \(lowestCash.total.amount.cgFloatValue) out of range \(selectedCashRange)")
                                return false
                            }
                        } else {
                            guard selectedCashRange.contains(lowestCash.net.amount.cgFloatValue) else {
                                logger.info("\(property.id) filtered out: cash net \(lowestCash.net.amount.cgFloatValue) out of range \(selectedCashRange)")
                                return false
                            }
                        }
                    }
                } else {
                    guard !searchCriteria.roomAvaliableHotelOnly else {
                        logger.info("\(property.id) filtered out: no cash available and roomAvaliableHotelOnly is true")
                        return false
                    }
                }
            }
            
            if let selectedDistanceRange = filterOption.selectedDistanceRange {
                guard let distance = item.distance else {
                    logger.info("\(property.id) filtered out: no distance available")
                    return false
                }
                guard selectedDistanceRange > distance else {
                    logger.info("\(property.id) filtered out: distance \(distance) exceeds selected range \(selectedDistanceRange)")
                    return false
                }
            }
            return true
        }
        logger.info("Result: \(count) -> \(result.count)(\((result.count - count).formatted(.number)))")
        return result
    }
    
    func sorted(
        by searchCriteria: NewSearchCriteria,
        with properties: [Property]
    ) -> Self {
        if searchCriteria.sortOption == .city {
            sorted { lhs, rhs in
                let lCity = properties.first { $0.persistentModelID == lhs.propertyPersistentId }?.contact?.address?.city
                let rCity = properties.first { $0.persistentModelID == rhs.propertyPersistentId }?.contact?.address?.city
                return switch (lCity, rCity) {
                case (_?, nil):
                    true
                case (let lValue?, let rValue?):
                    lValue.compare(rValue, locale: .currentAppLocale) == .orderedAscending
                default:
                    false
                }
            }
        } else {
            self
        }
    }
}
