//
//  LoyaltyAccountActivity.swift
//  MarriottTrips
//
//  Created by Alan Downs on 10/1/25.
//

import Foundation
import Common

/// Represents a loyalty account activity for matching to trips
struct LoyaltyAccountActivity {
    let startDate: LocalDate
    let endDate: LocalDate
    let propertyIds: [String]
    let earnings: Earnings
}

extension LoyaltyAccountActivity {

    init(from fragment: TripsUXLGraph.IOSChinaTripsAccountActivityFragment) throws {
        guard let startDateString = fragment.startDate else {
            throw TripMappingError.missingData(description: "accountActivity startDate is nil")
        }
        guard let endDateString = fragment.endDate else {
            throw TripMappingError.missingData(description: "accountActivity endDate is nil")
        }

        self.startDate = try startDateString.asLocalDate()
        self.endDate = try endDateString.asLocalDate()
        self.propertyIds = fragment.properties?.compactMap { $0?.id } ?? []
        self.earnings = Earnings(
            totalEarning: fragment.totalEarning,
            baseEarning: fragment.baseEarning,
            eliteEarning: fragment.eliteEarning,
            extraEarning: fragment.extraEarning,
            activityType: fragment.type?.code
        )
    }

}
