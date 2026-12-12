//
//  CalendarSelectionFooter.swift
//  MarriottShop
//
//  Created by Bain Kennedy on 2025-10-08.
//

import SwiftUI
import Common
import CommonUI
import CommonData

struct CalendarSelectionFooter: View {
    let dateRange: ClosedRange<Calendar.Day>
    let rate: Price?
    let isLoading: Bool
    let onSelect: () -> Void
    
    @Environment(SharedEnvironment.self) var sharedEnvironment
    @Environment(SearchCriteriaEnvironment.self) var searchCriteriaEnvironment

    private let calendar = Calendar.current
    
    var calculatedLowestRate: Price? {
        return if let currency = searchCriteriaEnvironment.searchCriteria.currency, let rate {
            sharedEnvironment.currencyExchanger.exchange(to: currency, with: rate)
        } else {
            rate
        }
    }

    var body: some View {
        VStack(spacing: .zero) {
            HorizontalDivider()

            HStack(spacing: .space.medium) {
                if isLoading {
                    loadingView
                } else {
                    priceInfoView
                }

                PrimaryButton(.CalendarDayRatePicker.select) {
                    onSelect()
                }
                .fixedSize()
            }
            .padding(.horizontal, .spaceRole.appMargin)
            .padding(.top, .space.large)
            .padding(.bottom, .spaceRole.cardMarginDefault)
        }
        .background(.theme.background.content)
    }

    // MARK: - Loading View
    private var loadingView: some View {
        VStack(alignment: .leading, spacing: .space.medium) {
            SkeletonText(size: .small, length: .eigth)
                .clipShape(Capsule())

            SkeletonText(size: .small, length: .full)
                .clipShape(Capsule())
        }
        .frame(maxWidth: .infinity, alignment: .leading)
    }

    // MARK: - Price Info View
    private var priceInfoView: some View {
        VStack(alignment: .leading, spacing: .space.medium) {
            Text(dateRangeText)
                .textStyle(.labelExtraSmall)
                .foregroundStyle(.theme.text.alternate)
                .lineLimit(1)

            if let calculatedLowestRate {
                VStack(alignment: .leading) {
                    HStack(alignment: .firstTextBaseline, spacing: .space.small) {
                        Text(calculatedLowestRate.rateText)
                            .textStyle(.priceActive)
                            .foregroundStyle(.theme.text.default)
                        Text(priceSubtitleText)
                            .textStyle(.priceCurrencyActive)
                            .foregroundStyle(.theme.text.default)
                    }
                    
                    if searchCriteriaEnvironment.searchCriteria.includeTaxAndFees && !searchCriteriaEnvironment.searchCriteria.isUsePoints {
                        Text(.CalendarDayRatePicker.includeTaxAndFees)
                            .textStyle(.labelExtraSmall)
                            .foregroundStyle(.theme.text.alternate)
                            .lineLimit(1)
                    }
                }
            } else {
                Text("--")
                    .textStyle(.priceCurrencyActive)
                    .foregroundStyle(.theme.text.default)
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
    }

    // MARK: - Helper Properties
    private var dateRangeText: String {
        let checkIn = dateRange.lowerBound.dateRange.lowerBound
        let checkOut = dateRange.upperBound.dateRange.lowerBound

        let stayDateRange: Range<Date> = checkIn..<checkOut
        
        let dateString = stayDateRange.formatted(.interval.month(.abbreviated).day())

        if let days = try? calendar.days(intersecting: dateRange.dateRange) {
            let nightCount = days.count - 1
            let nightsText = String(
                localized: LocalizedStringResource.CalendarDayRatePicker.multipleNights(numNights: nightCount)
            )
            return "\(dateString) (\(nightsText))"
        }

        return dateString
    }

    private var priceSubtitleText: String {
        guard let calculatedLowestRate else { return "" }

        switch calculatedLowestRate.valueType {
        case let .currency(code):
            return code + String(localized: .CalendarDayRatePicker.perNight)
        case .points:
            return String(localized: .CalendarDayRatePicker.perNightPoints)
        }
    }
}

fileprivate extension Price {
    
    var rateText: String {
        switch valueType {
        case let .currency(code):
            amount >= 100000 ?
            amount.formatted(
                .currency(code: code)
                .presentation(.narrow)
                .notation(.compactName)
                .locale(.zh_CN)
                .precision(.fractionLength(0...1))
                .rounded(rule: .down)) :
            amount.formatted(
                .currency(code: code)
                .presentation(.narrow)
                .locale(.zh_CN)
                .precision(.fractionLength(0))
                .rounded(rule: .down))
        case .points:
            amount >= 100000 ?
            amount.formatted(
                .number
                .notation(.compactName)
                .locale(.zh_CN)
                .precision(.fractionLength(0...1))
                .rounded(rule: .down)) :
            amount.formatted(
                .number
                .precision(.fractionLength(0))
                .rounded(rule: .down))
        }
    }
}

#Preview {
    VStack {
        Spacer()

        // Loading state
        CalendarSelectionFooter(
            dateRange: try! Calendar.current.currentDay()...Calendar.current.currentDay().advance(by: 3),
            rate: nil,
            isLoading: true,
            onSelect: {}
        )

        // Loaded state with cash
        CalendarSelectionFooter(
            dateRange: try! Calendar.current.currentDay()...Calendar.current.currentDay().advance(by: 12),
            rate: Price(amount: 5000, currencyCode: "USD"),
            isLoading: false,
            onSelect: {}
        )

        // Loaded state with points
        CalendarSelectionFooter(
            dateRange: try! Calendar.current.currentDay()...Calendar.current.currentDay().advance(by: 2),
            rate: Price(points: 30000),
            isLoading: false,
            onSelect: {}
        )
    }
}
