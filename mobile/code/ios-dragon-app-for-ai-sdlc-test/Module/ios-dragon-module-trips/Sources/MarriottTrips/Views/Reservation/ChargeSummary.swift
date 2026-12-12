//
//  ChargeSummary.swift
//  MarriottTrips
//
//  Created by Paul Kim on 8/5/25.
//

import SwiftUI
import Common
import CommonUI

struct ChargeSummary: View {
    
    @Environment(Trip.self) var trip
    @Environment(\.dismiss) var dismiss
    
    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            VStack(spacing: .space.demiXLarge) {
                HStack {
                    Spacer()
                    Button {
                        dismiss()
                    } label: {
                        Image.icon(.system(type: .clear), size: .medium)
                            .foregroundStyle(.theme.icon.default)
                    }
                }
                Text(ReservationDetailsScreen.Localizable.summaryOfChargesLabel)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .textStyle(.titleSmall)
                    .padding(.bottom, .space.large)
            }
            .padding(.top, .space.demiXLarge)
            .padding(.bottom, .space.large)
            
            VStack(alignment: .leading, spacing: .space.demiXLarge) {
                ItemizedList()
                
                Text(ReservationDetailsScreen.Localizable.additionalFeesNotice)
                    .textStyle(.bodyExtraSmall)
                    .foregroundStyle(.theme.text.alternate)
            }
            .padding(.top, .space.large)
            .padding(.bottom, .space.xLarge)
        }
        .textStyle(.labelSmall)
        .foregroundStyle(.theme.text.default)
        .padding(.horizontal, .spaceRole.appMargin)
    }
    
}


extension ChargeSummary {
    
    struct ItemizedList: View {
        
        @Environment(Trip.self) var trip
        
        var body: some View {
            VStack(spacing: 0) {
                
                VStack(alignment: .leading, spacing: .space.medium) {
                    // Daily rates section
                    VStack(alignment: .leading, spacing: 8) {
                        ForEach(trip.room.rate.details, id: \.id) { rate in
                            dailyRateRow(for: rate)
                        }
                    }
                    
                    VStack(alignment: .leading, spacing: 8) {
                        if trip.pricing.fees.isEmpty && trip.pricing.taxes.isEmpty {
                            // Show "Taxes & Fees" with "Included" when both are empty
                            taxesAndFeesIncludedRow()
                        } else {
                            ForEach(trip.pricing.fees, id: \.costType.code) { fee in
                                additionalChargeRow(
                                    title: fee.costType.description ?? fee.costType.code,
                                    amount: fee.amount
                                )
                            }

                            ForEach(trip.pricing.taxes, id: \.costType.code) { tax in
                                additionalChargeRow(
                                    title: tax.costType.description ?? tax.costType.code,
                                    amount: tax.amount
                                )
                            }
                        }
                    }
                }
                .padding(.bottom, .space.large)
                
                HorizontalDivider()
                    .foregroundStyle(.theme.uiElement.separator)

                HStack(spacing: 0){
                    Text(ReservationDetailsScreen.Localizable.totalChargeLabel)
                    Spacer()
                    TotalSummaryChargeView()
                }
                .textStyle(.subtitleMedium)
                .padding(.top, .space.medium)
            }
        }

        @ViewBuilder
        private func dailyRateRow(for rate: Room.RateDetail) -> some View {
            let numberOfRooms = trip.numberOfRooms ?? 1

            VStack(alignment: .leading, spacing: .space.small) {
                HStack {
                    Text(rate.date, format: .localDate.weekdayMonthDay)
                    Spacer()
                    rateAmountView(for: rate, numberOfRooms: numberOfRooms, strikeThrough: rate.isFna)
                }

                if let awardUsedPoints = rate.fnaAwardUsedPoints {
                    fnaSubRow(
                        label: .ReservationDetails.reservationDetailFnaAwardUsed,
                        points: awardUsedPoints * numberOfRooms,
                        isNegative: true
                    )
                }

                if rate.isFna, let topOffPoints = rate.fnaTopOffPoints, topOffPoints > 0 {
                    fnaSubRow(
                        points: topOffPoints * numberOfRooms,
                        isNegative: false
                    )
                }
            }
        }

        @ViewBuilder
        private func rateAmountView(
            for rate: Room.RateDetail,
            numberOfRooms: Int,
            strikeThrough: Bool
        ) -> some View {
            switch rate.amount {
            case .cash(let cashRate):
                Text(cashRate.amount.majorUnits * Decimal(numberOfRooms), format: .number.precision(.fractionLength(2)))
                + Text(" ")
                + Text(cashRate.amount.currencyCode)
            case .points(let pointsRate):
                pointsText(points: pointsRate.points * numberOfRooms, strikeThrough: strikeThrough)
            case .cashAndPoints(let cashAndPointsRate):
                Text(cashAndPointsRate.amount.majorUnits * Decimal(numberOfRooms), format: .number.precision(.fractionLength(2)))
                + Text(" ")
                + Text(cashAndPointsRate.amount.currencyCode)
                + Text(" + ")
                + pointsText(points: cashAndPointsRate.points * numberOfRooms, strikeThrough: strikeThrough)
            case .pointsPlusCashUpgrade(let cashAndPointsRate):
                Text(cashAndPointsRate.amount.majorUnits * Decimal(numberOfRooms), format: .number.precision(.fractionLength(2)))
                + Text(" ")
                + Text(cashAndPointsRate.amount.currencyCode)
            case .unknown:
                Text("")
            }
        }

        private func pointsText(points: Int, strikeThrough: Bool) -> Text {
            (Text(points.formatted(.number.grouping(.automatic)))
            + Text(" ")
            + Text(ReservationDetailsScreen.Localizable.points))
                .strikethrough(strikeThrough)
        }

        @ViewBuilder
        private func fnaSubRow(
            label: LocalizedStringResource? = nil,
            points: Int,
            isNegative: Bool
        ) -> some View {
            HStack {
                if let label {
                    Text(label)
                }
                Spacer()
                if isNegative {
                    Text("-\(points.formatted(.number.grouping(.automatic)))")
                    + Text(" ")
                    + Text(ReservationDetailsScreen.Localizable.points)
                } else {
                    Text(points.formatted(.number.grouping(.automatic)))
                    + Text(" ")
                    + Text(ReservationDetailsScreen.Localizable.points)
                }
            }
            .textStyle(.labelExtraSmall)
            .foregroundStyle(.theme.text.alternate)
        }

        @ViewBuilder
        private func additionalChargeRow(title: String, amount: MonetaryAmount) -> some View {
            HStack {
                Text(title)
                Spacer()
                Text(amount.majorUnits, format: .number.precision(.fractionLength(2)))
                + Text(" ")
                + Text(amount.currencyCode)
            }
        }

        @ViewBuilder
        private func taxesAndFeesIncludedRow() -> some View {
            HStack {
                Text(ReservationDetailsScreen.Localizable.taxesAndFeesLabel)
                Spacer()
                Text(ReservationDetailsScreen.Localizable.taxesAndFeesIncluded)
            }
        }
    }
}

// MARK: - Preview

#Preview("Charge Summary") {
    ChargeSummary()
        .trip(TripBuilder.fnaRedemption)
//    VStack {
//        
//    }
//    .sheetAdaptable(isPresented: .constant(true)) {
//        ChargeSummary(trip: TripBuilder.dayOfArrival)
//    }
    .previewLocale(Locale.current.identifier, showControl: true)
}
