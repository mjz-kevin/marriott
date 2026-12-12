//
//  SwiftUIView.swift
//  Loyalty
//
//  Created by Sebastian Dombrowski on 5/14/25.
//

import SwiftUI

struct MonthlyRewardSummaryView: View {
    var summary: MonthlyRewardSummary
    
    var body: some View {
        VStack(alignment: .leading, space: .spaceMedium) {
            Text("\(summary.startDate.formatted(.dateTime.month(.wide))) \(summary.startDate.formatted(.dateTime.year()))")
                .textStyle(.overline)
                .foregroundStyle(.theme.text.alternate)
                .accessibilityIdentifier("summaryDate")
            HStack {
                Text(LocalizedStringResource("Starting Balance", bundle: .atURL(Bundle.module.bundleURL)))
                    .accessibilityIdentifier("startingBalanceLabel")
                Spacer()
                Text("\(summary.previousPointsBalance)")
                    .accessibilityIdentifier("startingBalanceValue")
            }
            .textStyle(.bodySmall)
            
            if summary.pointsEarned > 0 {
                HStack {
                    Text(LocalizedStringResource("Points Earned", bundle: .atURL(Bundle.module.bundleURL)))
                        .accessibilityIdentifier("pointsEarnedLabel")
                    Spacer()
                    Text("\(summary.pointsEarned)")
                        .accessibilityIdentifier("pointsEarnedValue")
                }
                .textStyle(.bodySmall)
                .foregroundStyle(.theme.text.alternate)
            }
            HStack {
                Text(LocalizedStringResource("Ending Balance", bundle: .atURL(Bundle.module.bundleURL)))
                    .accessibilityIdentifier("endingBalanceLabel")
                Spacer()
                Text("\(summary.endingPointsBalance)")
                    .accessibilityIdentifier("endingBalanceValue")
            }
            .textStyle(.bodySmall)
        }
        .foregroundStyle(.theme.text.default)
        .padding(.horizontal, with: .appMargin)
        .padding(.top, with: .spaceLarge)
        .padding(.bottom, with: .demiXLarge)
        
    }
}

#Preview(traits: .chinese) {
    let startOfMonth = Calendar.current.date(from: Calendar.current.dateComponents([.year, .month, .day], from: Date()))!
    MonthlyRewardSummaryView(
        summary: MonthlyRewardSummary(
            startDate: startOfMonth,
            endDate: Calendar.current.date(byAdding: DateComponents(month: 1, day: -1), to: startOfMonth)!,
            pointsEarned: 29710,
            previousPointsBalance: 79130,
            endingPointsBalance: 108840)
    )
}
