//
//  SpecialRateAvailability.swift
//  MarriottBooking
//

import CommonData
import Foundation
import SwiftUI

enum SpecialRateAvailabilityBanner: Equatable {
    case single(displayName: String)
    case multiple(count: Int)
}

extension Room {
    func specialRateAvailabilityBanner(
        searchCriteria: SearchCriteria,
        filterMode: RoomListOfferScope,
        mbopInfo: (title: String, clusterCode: String)?) -> SpecialRateAvailabilityBanner? {
        let matchingFilters = selectedSpecialRateFilters(
            from: searchCriteria
        ).filter { filter in
            rates.contains { $0.matchesSpecialRateFilter(filter) }
        }

        switch matchingFilters.count {
        case 0:
            return nil
        case 1:
            var specialRateDisplayName = matchingFilters[0].specialRateDisplayName
            let specialRateCode = matchingFilters[0].code
            if let mbopClusterCode = mbopInfo?.clusterCode,
                specialRateCode.caseInsensitiveCompare(mbopClusterCode) == .orderedSame {
                specialRateDisplayName = mbopInfo?.title ?? specialRateCode
            }
            return .single(displayName: specialRateDisplayName)
        default:
            let specialRateCodes = matchingFilters.compactMap{ $0.code }
            if filterMode == .validOffers,
               let mbopClusterCode = mbopInfo?.clusterCode,
               specialRateCodes.contains(where: {
                   $0.localizedCaseInsensitiveCompare(mbopClusterCode) == .orderedSame }) {
                return .single(displayName: mbopInfo?.title ?? mbopClusterCode)
            }
            return .multiple(count: matchingFilters.count)
        }
    }

    private func selectedSpecialRateFilters(
        from searchCriteria: SearchCriteria) -> [RateTypeData] {
        searchCriteria.rateTypes
            .filter { rateType in
                guard rateType.isSelected, rateType.isSpecialRate else { return false }
                return true
            }
            .sorted { $0.id < $1.id }
    }
}

extension Rate {
    func matchesSpecialRateFilter(_ filter: RateTypeData) -> Bool {
        guard let clusterCode = clusterCode, !clusterCode.isEmpty else { return false }

        switch filter.category {
        case .userInput:
            guard !filter.code.isEmpty else { return false }
            return clusterCode.caseInsensitiveCompare(filter.code) == .orderedSame
        case .aaa:
            return clusterCode.caseInsensitiveCompare(ClusterCode.aaa.rawValue) == .orderedSame
        case .seniorDiscount:
            if !filter.code.isEmpty {
                return clusterCode.caseInsensitiveCompare(filter.code) == .orderedSame
            }
            return clusterCode.caseInsensitiveCompare(ClusterCode.senior.rawValue) == .orderedSame
        case .governmentMilitary:
            if !filter.code.isEmpty {
                return clusterCode.caseInsensitiveCompare(filter.code) == .orderedSame
            }
            return clusterCode.caseInsensitiveCompare(ClusterCode.gov.rawValue) == .orderedSame
        case .regularRate, .points:
            return false
        }
    }
}

extension RateTypeData {
    var specialRateDisplayName: String {
        // remove the code value from description, like IBM CORPORATE RATES (IBM)
        if let rateDescription = rateDescription?.replacingOccurrences(of: "(\(code))", with: ""),
            !rateDescription.isEmpty, category != .aaa && category != .regularRate && category != .points {
            return rateDescription
        }
        
        switch category {
        case .userInput:
            return code
        case .aaa:
            return ClusterCode.aaa.rawValue
        case .seniorDiscount:
            return !code.isEmpty ? code : ClusterCode.senior.rawValue
        case .governmentMilitary:
            return !code.isEmpty ? code : ClusterCode.gov.rawValue
        case .regularRate, .points:
            return ""
        }
    }
}

extension SpecialRateAvailabilityBanner {
    var localizedText: LocalizedStringResource {
        switch self {
        case let .single(displayName):
            LocalizedStringResource.roomCardSpecialRateAvailable(displayName)
        case let .multiple(count):
            LocalizedStringResource.roomCardMultipleSpecialRatesAvailable(count)
        }
    }
}
