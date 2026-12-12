//
//  SwiftUIView.swift
//  MarriottSearch
//
//  Created by Nobel on 2026/1/18.
//

import SwiftUI
import Common
import CommonUI
import CommonData

extension SearchResults.ListView.ListCard {
    struct RateView: View {
        let cash: Rate.Cash?
        let points: Rate.Points?
        let isDateFlexible: Bool
        let includeTaxAndFees: Bool
        
        var body: some View {
            if let points {
                view(for: points, monetary: includeTaxAndFees ? cash?.total : cash?.net)
            } else if let cash {
                view(for: includeTaxAndFees ? cash.total : cash.net)
            }
        }
        
        func view(for monetary: Rate.Cash.MonetaryAmount) -> some View {
            VStack(alignment: .trailing, spacing: .space.small) {
                HStack(alignment: .firstTextBaseline, spacing: .space.small) {
                    Text(ExchangeableCurrency(code: monetary.currency).symbol)
                        .textStyle(.priceActive)
                    Text(monetary.amount.roundedIntValue, format: .wanStyleRate)
                        .textStyle(.priceActive)
                }
                .foregroundStyle(.theme.text.default)
                
                HStack(spacing: .space.small) {
                    if isDateFlexible {
                        Image.icon(.system(type: .calendar), size: .extraSmall, color: .alternate)
                    }
                    Text(.searchResultsListCardCashPerNight(currency: monetary.currency))
                        .textStyle(.labelExtraSmall)
                        .foregroundStyle(.theme.text.default)
                }
                
                if includeTaxAndFees {
                    Text(.searchResultsCardIncludeTaxAndFees)
                        .textStyle(.bodyExtraSmall)
                        .foregroundStyle(.theme.text.alternate)
                }
            }
            .fixedSize(horizontal: true, vertical: true)
        }
        
        func view(for points: Rate.Points, monetary: Rate.Cash.MonetaryAmount?) -> some View {
            VStack(alignment: .trailing, spacing: .space.small) {
                Text(points.amount, format: .wanStyleRate)
                    .textStyle(.priceActive)
                    .foregroundStyle(.theme.text.default)
                
                HStack(spacing: .space.small) {
                    if isDateFlexible {
                        Image.icon(.system(type: .calendar), size: .extraSmall, color: .alternate)
                    }
                    Text(.searchResultsListCardPointsPerNight)
                        .textStyle(.labelExtraSmall)
                        .foregroundStyle(.theme.text.default)
                }
                
                if let monetary {
                    secondaryView(for: monetary)
                }
            }
            .fixedSize(horizontal: true, vertical: true)
        }
        
        func secondaryView(for monetary: Rate.Cash.MonetaryAmount) -> some View {
            VStack(alignment: .trailing, spacing: .space.small) {
                Text(.searchResultsCardCashAmountPerNight(amount: monetary.amount.roundedIntValue.formatted(.wanStyleRate), currency: monetary.currency))
                    .textStyle(.bodyExtraSmall)
                    .foregroundStyle(.theme.text.alternate)
                
                if includeTaxAndFees {
                    Text(.searchResultsCardIncludeTaxAndFees)
                        .textStyle(.bodyExtraSmall)
                        .foregroundStyle(.theme.text.alternate)
                }
            }
        }
        
        var rateUnavailableView: some View {
            Text(.searchResultsRateUnavailable)
        }
    }
}
