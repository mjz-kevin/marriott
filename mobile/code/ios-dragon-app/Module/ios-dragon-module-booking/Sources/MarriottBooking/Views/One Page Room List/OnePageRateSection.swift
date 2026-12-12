//
//  OnePageRateSection.swift
//  MarriottBooking
//

import Common
import CommonData
import CommonUI
import SwiftUI

struct OnePageRateSection: View {
    @Environment(\.mbopInfoEnvironment) var mbopInfoEnvironment
    @Environment(\.analytics) private var analytics
    @Environment(\.groupBookingEnvironment) private var groupBookingEnvironment
    @Environment(DataStore.self) private var dataStore
    @AppStorage(BookingStorageKey.shouldIncludeTaxesAndFees.rawValue) var isIncludeTaxAndFees: Bool = true

    let rateType: Rate.RateType
    let rates: [Rate]
    let room: Room
    let searchCriteria: SearchCriteria
    var isLastSection: Bool = false

    @State private var isShowMore = false
    @State private var showFreeNightAwardsSheet = false

    private var fixedRates: [Rate] {
        if rates.count >= 3 {
            return Array(rates.prefix(2))
        }
        return rates
    }

    private var extraRates: [Rate] {
        if rates.count >= 3 {
            return Array(rates.dropFirst(2))
        }
        return []
    }

    private var shouldShowMoreRates: Bool {
        rates.count >= 3
    }

    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            VStack(alignment: .leading, spacing: .space.large) {
                sectionHeader

                ForEach(Array(fixedRates.enumerated()), id: \.element.id) { index, rate in
                    if index > 0 {
                        HorizontalDivider()
                    }
                    OnePageRateCard(
                        rate: rate,
                        room: room,
                        rateType: rateType,
                        searchCriteria: searchCriteria
                    )
                }

                if !extraRates.isEmpty {
                    extraRatesContent
                        .frame(maxHeight: isShowMore ? .infinity : 0, alignment: .top)
                        .clipped()
                        .opacity(isShowMore ? 1 : 0)
                }
            }

            if shouldShowMoreRates && !isShowMore {
                showMoreButton
            }
        }
        .animation(.easeInOut(duration: 0.25), value: isShowMore)
        .padding(.horizontal, .spaceRole.cardMarginDefault)
        // When "show more" is visible it sits flush to the card edge; after expand, restore inset.
        .padding(.bottom, (shouldShowMoreRates && isShowMore) ? .space.large : 0)
        .sheetAdaptable(isPresented: $showFreeNightAwardsSheet) {
            if let delegate = dataStore.configuration?.delegate {
                AnyView(delegate.sharedFreeNightAwardsView())
                    .presentationCornerRadius(30)
            }
        }
    }

    @ViewBuilder
    private var sectionHeader: some View {
        if groupBookingEnvironment.isActiveGroupBooking {
            groupBookingSectionDivider
        } else if rateType == .pointsAndMore {
            pointsAndMoreHeader
        } else {
            rateCategoryTitleRow {
                Text(rateCategoryTitle)
            }
        }
    }

    /// Group booking RLM shows a divider only, without the category title.
    private var groupBookingSectionDivider: some View {
        HorizontalDivider()
    }

    @ViewBuilder
    private var pointsAndMoreHeader: some View {
        VStack(alignment: .leading, spacing: .space.large) {
            rateCategoryTitleRow {
                Text(rateCategoryTitle)
            }

            HStack(alignment: .top, spacing: .space.small) {
                Image.icon(.system(type: .star_filled), size: .small)
                    .foregroundStyle(.theme.text.attention)
                VStack(alignment: .leading, spacing: .space.medium) {
                    Text(
                        LocalizedStringResource.rateListPointsAndMoreRewardsPointsOnly(
                            (dataStore.loyaltyInfo?.currentPointsBalance ?? 0).toDisplayedText()
                        ).toString()
                    )
                    .textStyle(.bodyExtraSmall)
                    .foregroundStyle(.theme.text.default)

                    if showFreeNightAwardsIndicator {
                        let freeNightAwards = dataStore.loyaltyInfo?.freeNightAwardsCount ?? 0
                        Button {
                            showFreeNightAwardsSheet = true
                        } label: {
                            Text(.rateListFreeNightAwardsIndicator(freeNightAwards))
                                .textStyle(.bodyExtraSmall)
                                .foregroundStyle(.theme.text.default)
                        }
                        .buttonStyle(.plain)
                        .accessibilityLabel(
                            LocalizedStringResource.rateListPointsAndMoreFreeNightAwardsAccessibility
                        )
                    }
                }
            }
        }
    }

    private func rateCategoryTitleRow<Title: View>(@ViewBuilder title: () -> Title) -> some View {
        HStack(alignment: .center, spacing: .space.medium) {
            HorizontalDivider()
                .frame(width: 8)
            title()
                .textStyle(.overline)
                .foregroundStyle(.theme.text.alternate)
                .fixedSize(horizontal: true, vertical: false)
            HorizontalDivider()
        }
        .padding(.horizontal, -.spaceRole.cardMarginDefault)
    }

    private var showFreeNightAwardsIndicator: Bool {
        (dataStore.loyaltyInfo?.freeNightAwardsCount ?? 0) >= 1
    }

    @ViewBuilder
    private var extraRatesContent: some View {
        VStack(alignment: .leading, spacing: .space.large) {
            ForEach(Array(extraRates.enumerated()), id: \.element.id) { _, rate in
                HorizontalDivider()
                OnePageRateCard(
                    rate: rate,
                    room: room,
                    rateType: rateType,
                    searchCriteria: searchCriteria
                )
            }
        }
    }

    private var rateCategoryTitle: String {
        if rateType == .pointsAndMore {
            return LocalizedStringResource.pointsRateSectionTitle.toString()
        }
        if rateType == .offers, let mbopTitle = mbopInfoEnvironment.mbopInfo?.title {
            return mbopTitle
        }
        return rateType.localized
    }

    @ViewBuilder
    private var showMoreButton: some View {
        let moreRatesCount = rates.count - 2
        Button {
            analytics.track(event: BookingAnalytics.OnePageRoomList.expandMoreRatesCTA)
            withAnimation(.easeInOut(duration: 0.25)) {
                isShowMore = true
            }
        } label: {
            HStack(spacing: .space.small) {
                Text(LocalizedStringResource.showMoreRates(moreRatesCount, rateCategoryTitle))
                    .textStyle(.buttonSmall)
                Image.icon(.system(type: .arrow_down), size: .extraSmall)
            }
            .foregroundStyle(.theme.text.default)
            .frame(maxWidth: .infinity, maxHeight: .infinity)
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .frame(maxWidth: .infinity)
        .frame(height: 33)
        // Design updated, show more rates button (if exist) for last section has extra padding
        .padding(.bottom, isLastSection ? .space.medium : 0)
        .contentShape(Rectangle())
        .accessibilityAddTraits(.isButton)
    }
}
