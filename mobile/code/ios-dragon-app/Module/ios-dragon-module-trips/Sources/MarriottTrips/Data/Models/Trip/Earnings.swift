//
//  Earnings.swift
//  MarriottTrips
//
//  Created by Alan Downs on 10/1/25.
//

import Foundation

/// Represents loyalty points earned for a trip/stay
struct Earnings: Equatable {
    /// Total points earned (base + elite + extra)
    var totalEarning: Double?

    /// Base points earned from stay
    var baseEarning: Double?

    /// Elite tier bonus points
    var eliteEarning: Double?

    /// Additional promotional/bonus points
    var extraEarning: Double?

    // /// Whether this activity counts toward elite status qualification
    // var isQualifyingActivity: Bool?

    /// Activity type code for reference (e.g., "STAY", "REDEMPTION")
    var activityType: String?
}
