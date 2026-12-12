//
//  TotalSummaryChargeView.swift
//  MarriottTrips
//
//  Created by mhou516 on 2025/11/19.
//

import SwiftUI

struct TotalSummaryChargeView: View {

    @Environment(Trip.self) var trip

    var body: some View {
        let onlyCash = trip.reservation.isRedemption == false && (trip.pricing.grandTotal?.majorUnits ?? 0) > 0
        if let grandTotal = trip.pricing.grandTotal, onlyCash {
            Text(grandTotal.majorUnits, format: .number.precision(.fractionLength(2)))
                .accessibilityIdentifier("totalDescription")
            Text(" ")
            Text(grandTotal.currencyCode)
                .accessibilityIdentifier("currencyCode")
        } else {
            if let grandPointsTotal = trip.pricing.points {
                Text("\(grandPointsTotal)")
                Text(" ")
                Text(ReservationDetailsScreen.Localizable.points)
            }
            if let grandTotal = trip.pricing.grandTotal, grandTotal.majorUnits > 0{
                Text(" + ")
                Text(grandTotal.majorUnits, format: .number.precision(.fractionLength(2)))
                    .accessibilityIdentifier("totalDescription")
                Text(" ")
                Text(grandTotal.currencyCode)
                    .accessibilityIdentifier("currencyCode")
            }
        }
    }
}
