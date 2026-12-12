//
//  GuestRewardsYearlySummary.swift
//  MarriottLoyalty
//
//  Created by Bain Kennedy on 2/19/25.
//

import Foundation

struct GuestRewardsYearlySummary: Sendable, Codable {
    let year: Int
    let nonStayNights: Int
    let paidNights: Int
    let stayNights: Int
    let totalNights: Int
    let totalRevenue: Int
    let redemptionNights: Int
    let promotionNights: Int
    let creditCardNights: Int
    let rewardsEventsNights: Int
    let nonStayNightsDetails: [GuestRewardYearlyNonStayNightDetail]
}

struct GuestRewardYearlyNonStayNightDetail: Sendable, Codable {
    let code: String
    let description: String
    let subTotal: Int
}


// MARK: - Sample Data
extension GuestRewardsYearlySummary: Samplable {
    static var sample: Self {
        .init(
            year: 0,
            nonStayNights: 0,
            paidNights: 0,
            stayNights: 0,
            totalNights: 0,
            totalRevenue: 0,
            redemptionNights: 0,
            promotionNights: 0,
            creditCardNights: 0,
            rewardsEventsNights: 0,
            nonStayNightsDetails: [ .sample ]
        )
    }
}

extension GuestRewardYearlyNonStayNightDetail: Samplable {
    static var sample: Self {
        .init(
            code: "",
            description: "",
            subTotal: 0
        )
    }
    
}
