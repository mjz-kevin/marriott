//
//  AccountActivityService.swift
//  Loyalty
//
//  Created by Bain Kennedy on 5/5/25.
//


import Foundation
import UXL

enum AccountActivityServiceError: Error {
    case failed
}

// MARK: - Account Activity Service

protocol AccountActivityService {
    func fetchAccountActivity(for customerId: String, refreshOnly: Bool) -> any AsyncSequence<CustomerAccountActivity, Error>
}

extension AccountActivityService {
    func fetchAccountActivity(for customerId: String) -> any AsyncSequence<CustomerAccountActivity, Error> {
        fetchAccountActivity(for: customerId, refreshOnly: false)
    }
}


struct CustomerAccountActivity: Sendable {
    var currentPointBalance: Int = 0
    var totalNights: Int = 0
    var activity: [LoyaltyAccountActivity] = []
    var monthlyRewards: [MonthlyRewardSummary] = []
}
