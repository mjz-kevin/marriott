//
//  AccountActivityHeader.swift
//  Loyalty
//
//  Created by Bain Kennedy on 12/4/24.
//

import SwiftUI
import CommonUI
import Common

struct AccountActivityHeader: View {
    @Environment(\.colorTheme) var colorTheme
    @Environment(\.dismiss) var dismiss

    var tier: LoyaltyTier

    var points: Int?
    var nights: Int?
    var onSelectedDateFilterClicked: () -> Void
    var selectedDateFilter: AccountActivityDateFilterType

    var body: some View {
        VStack(alignment: .leading, space: .demiXLarge) {
            HStack(alignment: .center, spacing: 0) {
                Text(.Activity.accountActivityTitle)
                    .lineLimit(1)
                    .textStyle(.titleSmall)
                    .shadow(radius: 1.0)
                    .accessibilityIdentifier("accountActivityTitle")
                Spacer()
                Button(action: {
                    onSelectedDateFilterClicked()
                }) {
                    HStack(spacing: 0) {
                        Text(selectedDateFilter.localizedString())
                            .textStyle(.buttonSmall)
                        Image.icon(.system(type: .arrow_down))
                    }
                }
                .padding(.vertical, with: .spaceMedium)
                .padding(.horizontal, with: .spaceLarge)
                .foregroundStyle(.theme.text.defaultInverse)
                .background(colorTheme.solidOverlayColor.overlaySolidInverse.colorValue)
                .clipShape(RoundedRectangle(cornerRadius: BorderStyleModifier.BorderRadius.borderRadiusCircle(radius: 1000).radius))
                .accessibilityIdentifier("activityDateFilter")
            }

            HStack {
                trackingView(LocalizedStringResource("Total Points", bundle: .atURL(Bundle.module.bundleURL)), count: points)
                    .accessibilityElement(children: .contain)
                    .accessibilityIdentifier("activityTotalPoints")
                Spacer()
                trackingView(LocalizedStringResource("Nights This Year", bundle: .atURL(Bundle.module.bundleURL)), count: nights)
                    .accessibilityElement(children: .contain)
                    .accessibilityIdentifier("activityNights")
            }
        }
        .foregroundStyle(colorTheme.textColor.defaultTextInverse.colorValue)
        .frame(maxWidth: .infinity)
        .padding(.horizontal, with: .spaceXLarge)
    }

    @ViewBuilder
    func trackingView(_ label: LocalizedStringResource, count: Int?) -> some View {
        VStack(alignment: .leading) {
            Text(label)
                .textStyle(.overline)
                .textCase(.uppercase)
                .accessibilityIdentifier("activityTrackingLabel")

            Text(count?.string() ?? "-")
                .textStyle(.numericSmall)
                .accessibilityIdentifier("activityTrackingValue")

        }
        .shadow(radius: 1.0)

    }
}

#Preview("Account Activity Header", traits: .chinese, .loyalty) {
    NavigationStack {
        ScrollView {
            VStack {
                ForEach(LoyaltyTier.allCases, id: \.self) { tier in
                    AccountActivityHeader(tier: tier, points: 108840, nights: 21, onSelectedDateFilterClicked: {}, selectedDateFilter: .last24Months)
                }
            }
        }
        .background(.theme.background.contentInverse)
    }
}
 
