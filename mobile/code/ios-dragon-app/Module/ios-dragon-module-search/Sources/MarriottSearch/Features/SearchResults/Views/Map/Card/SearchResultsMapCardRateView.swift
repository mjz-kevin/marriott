//
//  SwiftUIView.swift
//  MarriottSearch
//
//  Created by Nobel on 2026/1/19.
//

import SwiftUI
import Common
import CommonUI
import CommonData

extension SearchResults.MapView.CardStack.Card {
    struct RateView: View {
        let cash: Rate.Cash?
        let points: Rate.Points?
        let isDateFlexible: Bool
        let includeTaxAndFees: Bool
        
        var body: some View {
            if let points {
                view(for: points)
            } else if let cash {
                view(for: includeTaxAndFees ? cash.total : cash.net)
            }
        }
        
        func view(for monetary: Rate.Cash.MonetaryAmount) -> some View {
            HStack(spacing: .space.small) {
                if isDateFlexible {
                    Image.icon(.system(type: .calendar), size: .extraSmall, color: .alternate)
                }
                HStack(spacing: .space.small) {
                    Text(ExchangeableCurrency(code: monetary.currency).symbol)
                        .textStyle(.labelExtraSmall)
                    Text(.searchResultsMapCardCashPerNight(value: monetary.amount.roundedIntValue.formatted(.wanStyleRate), currency: monetary.currency))
                        .textStyle(.labelExtraSmall)
                }
            }
            .fixedSize(horizontal: true, vertical: true)
        }
        
        func view(for points: Rate.Points) -> some View {
            Text(.searchResultsMapCardPointsPerNight(value: points.amount.formatted(.wanStyleRate)))
                .textStyle(.labelExtraSmall)
                .fixedSize(horizontal: true, vertical: true)
        }
    }
}
