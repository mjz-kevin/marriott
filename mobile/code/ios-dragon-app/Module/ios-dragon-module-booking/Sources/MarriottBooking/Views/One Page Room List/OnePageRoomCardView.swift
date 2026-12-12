//
//  OnePageRoomCardView.swift
//  MarriottBooking
//

import Common
import CommonData
import CommonUI
import SwiftUI

struct OnePageRoomCardView: View {
    @AppStorage(BookingStorageKey.shouldIncludeTaxesAndFees.rawValue) var shouldIncludeTaxesAndFees: Bool = true
    @Environment(\.colorTheme) private var theme
    @Environment(\.mbopInfoEnvironment) var mbopInfoEnvironment
    @Environment(\.analytics) private var analytics
    @Environment(DataStore.self) private var dataStore
    @Environment(\.groupBookingEnvironment) private var groupBookingEnvironment

    let room: Room
    let searchCriteria: SearchCriteria
    let filterMode: RoomListOfferScope
    let isExpanded: Bool
    let onToggleExpand: () -> Void

    @State private var showRoomDetail = false

    private var offerClusterCode: String {
        mbopInfoEnvironment.mbopInfo?.clusterCode ?? ""
    }

    private var groupedAvailableRates: [Rate.RateType: [Rate]] {
        let grouped = room.filterAvailableRates(
            with: offerClusterCode,
            isLoggedIn: dataStore.isLoggedIn,
            isGroupBooking: groupBookingEnvironment.isActiveGroupBooking
        )
        let scoped: [Rate.RateType: [Rate]]
        if filterMode == .validOffers {
            scoped = grouped.filter { $0.key == .offers }
        } else {
            scoped = grouped
        }
        return scoped.mapValues {
            $0.sortedByComparableCashAmount(includeTaxAndFees: shouldIncludeTaxesAndFees)
        }
    }

    private var availableRates: [Rate] {
        groupedAvailableRates.values.flatMap { $0 }
    }

    private enum RatePresentation {
        case single(rate: Rate, rateType: Rate.RateType)
        case multiple
    }

    private var ratePresentation: RatePresentation {
        let rates = availableRates
        if rates.count == 1, let rate = rates.first {
            return .single(
                rate: rate,
                rateType: rate.type(isGroupBooking: groupBookingEnvironment.isActiveGroupBooking, clusterCode: offerClusterCode)
            )
        }
        return .multiple
    }

    private var priceSummary: RoomCardPriceSummary {
        RoomCardPriceSummary.make(
            room: room,
            searchCriteria: searchCriteria,
            filterMode: filterMode,
            shouldIncludeTaxesAndFees: shouldIncludeTaxesAndFees,
            mbopInfo: mbopInfoEnvironment.mbopInfo,
            isMBOPFlow: mbopInfoEnvironment.isMBOPFlow,
            currencyExchanger: dataStore.configuration?.currencyExchanger
        )
    }

    var body: some View {
        VStack(spacing: 0) {
            OnePageRoomCardImageCarouselView(roomType: room.type)
            roomHeader
            switch ratePresentation {
            case let .single(rate, rateType):
                OnePageRateSection(
                    rateType: rateType,
                    rates: [rate],
                    room: room,
                    searchCriteria: searchCriteria
                )
                .padding(.bottom, .space.large)
            case .multiple:
                multiRateCollapsedFooter
                if isExpanded {
                    MultiRateExpandedRates(
                        groupedRates: groupedAvailableRates,
                        room: room,
                        searchCriteria: searchCriteria
                    )
                    .reportOnePageRateListBottomFrame(roomType: room.type)
                    .transition(.opacity)
                }
            }
        }
        .background(.theme.background.card)
        .clipShape(
            RoundedRectangle(cornerRadius: BorderStyleModifier.BorderRadius.borderRadiusLarge.radius)
        )
        .overlay {
            RoundedRectangle(cornerRadius: BorderStyleModifier.BorderRadius.borderRadiusLarge.radius)
                .strokeBorder(
                    theme.borderColor.cardBorderDefault.colorValue,
                    lineWidth: BorderStyleModifier.BorderWidth.borderWidthThin.width
                )
        }
        .shadow(type: .shadow02)
        .reportOnePageRoomCardFrame(roomType: room.type)
        .sheet(isPresented: $showRoomDetail) {
            RoomDetailView(room: room)
        }
    }

    private var roomHeader: some View {
        Button {
            analytics.track(event: BookingAnalytics.OnePageRoomList.viewRoomDetailsCTA)
            showRoomDetail = true
        } label: {
            VStack(alignment: .leading, spacing: .space.medium) {
                Text(room.displayedDescription)
                    .textStyle(.subtitleMedium)
                    .foregroundStyle(.theme.text.default)
                    .multilineTextAlignment(.leading)
                HStack(spacing: 0) {
                    Text(.roomDetails)
                        .textStyle(.buttonSmall)
                        .foregroundStyle(.theme.text.default)
                    Icon.system(type: .arrow_right).image
                        .foregroundStyle(.theme.icon.default)
                }
                if case .multiple = ratePresentation, !isExpanded {
                    badgesRow
                }
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            .padding(.horizontal, .spaceRole.cardMarginDefault)
            .padding(.top, .spaceRole.cardMarginDefault)
            .padding(.bottom, ratePresentationHeaderBottomPadding)
        }
    }

    private var ratePresentationHeaderBottomPadding: CGFloat {
        switch ratePresentation {
        case .single:
            .space.large
        case .multiple:
            0
        }
    }

    @ViewBuilder
    private var badgesRow: some View {
        let hasOfferTag = priceSummary.isMBOPRoomWithOffer
        let specialRateBanner = priceSummary.specialRateBanner

        if hasOfferTag || specialRateBanner != nil {
            Group {
                if let specialRateBanner {
                    // Prefer full special-rate label + trailing separator; if that won't fit,
                    // truncate the label to one line and omit the separator (per design).
                    // `.fixedSize()` on the first option forces intrinsic chip widths so
                    // ViewThatFits rejects it when the special-rate text would need truncating.
                    ViewThatFits(in: .horizontal) {
                        HStack(alignment: .center, spacing: .space.small) {
                            if hasOfferTag {
                                OnePageOfferRateTag()
                                    .fixedSize()
                            }
                            SpecialRateAvailabilityTag(banner: specialRateBanner)
                                .fixedSize()
                            HorizontalDivider()
                        }

                        HStack(alignment: .center, spacing: .space.small) {
                            if hasOfferTag {
                                OnePageOfferRateTag()
                                    .fixedSize()
                            }
                            SpecialRateAvailabilityTag(banner: specialRateBanner)
                                .frame(minWidth: 0, maxWidth: .infinity, alignment: .leading)
                        }
                    }
                } else if hasOfferTag {
                    OnePageOfferRateTag()
                }
            }
            .padding(.top, .space.small)
        } else {
            HorizontalDivider()
                .padding(.top, .space.small)
        }
    }

    private var multiRateCollapsedFooter: some View {
        Button {
            onToggleExpand()
        } label: {
            HStack(
                alignment: collapsedPriceUsesSingleLine ? .center : .top,
                spacing: .space.medium
            ) {
                Spacer(minLength: 0)
                if !isExpanded {
                    collapsedPriceBlock
                }
                expandChevronIcon
            }
        }
        .padding(.spaceRole.cardMarginDefault)
    }

    /// One primary price line and no total/taxes caption → center chevron with that line.
    private var collapsedPriceUsesSingleLine: Bool {
        let summary = priceSummary
        let primaryLineCount: Int = {
            switch summary.primary {
            case .cash, .points:
                return 1
            case .pointsThenCash, .mixedCombined:
                return 2
            case .none:
                return 0
            }
        }()
        let hasSecondaryCaption =
            (summary.totalPrice != nil && !summary.totalPriceLabel.isEmpty)
            || summary.shouldShowTaxesIncludedCaption
        return primaryLineCount + (hasSecondaryCaption ? 1 : 0) <= 1
    }

    @ViewBuilder
    private var collapsedPriceBlock: some View {
        let summary = priceSummary
        VStack(alignment: .trailing, spacing: 0) {
            switch summary.primary {
            case .cash(let line):
                cashLineView(line)
            case .points(let line):
                pointsLineView(line)
            case .pointsThenCash(let points, let cash):
                VStack(alignment: .trailing, spacing: .space.medium) {
                    pointsLineView(points)
                    cashLineView(cash, textStyle: .priceCurrencyActive)
                }
            case .mixedCombined(let line):
                mixedCombinedPriceLine(line)
                Text(line.unitLabel)
                    .textStyle(.priceCurrencySmallCN)
                    .foregroundStyle(.theme.text.default)
            case .none:
                EmptyView()
            }

            secondaryPriceCaption(summary)
        }
    }

    @ViewBuilder
    private func secondaryPriceCaption(_ summary: RoomCardPriceSummary) -> some View {
        if let total = summary.totalPrice, !summary.totalPriceLabel.isEmpty {
            HStack(alignment: .lastTextBaseline, spacing: .space.small) {
                Text(summary.totalPriceLabel)
                    .textStyle(.priceCurrencySmallCN)
                Text("\(ExchangeableCurrency(code: total.currency).symbol)\(Int(total.amount).formatted(.number))")
                    .textStyle(.priceCurrencySmall)
            }
            .foregroundStyle(.theme.text.alternate)
        } else if summary.shouldShowTaxesIncludedCaption {
            Text(.taxesAndFeesIncluded)
                .textStyle(.priceCurrencySmall)
                .foregroundStyle(.theme.text.alternate)
        }
    }

    private func cashLineView(_ line: RoomCardPriceSummary.CashLine, textStyle: TextStyleModifier.Style = .priceActive) -> some View {
        HStack(alignment: .firstTextBaseline, spacing: .space.small) {
            HStack(spacing: 0) {
                Text(ExchangeableCurrency(code: line.price.currency).symbol)
                Text(Int(line.price.amount).formatted(.number))
            }
            .textStyle(textStyle)
            Text(line.unitLabel)
                .textStyle(.priceCurrencySmallCN)
        }
        .foregroundStyle(.theme.text.default)
    }

    private func pointsLineView(_ line: RoomCardPriceSummary.PointsLine) -> some View {
        HStack(alignment: .firstTextBaseline, spacing: .space.small) {
            Text(line.points.points.formatted(.number))
                .textStyle(.priceActive)
            HStack(spacing: 0) {
                Text(.pointsStay)
                if line.showsStartingFromSuffix {
                    Text(.fromPriceSuffix)
                }
            }
            .textStyle(.labelExtraSmall)
        }
        .foregroundStyle(.theme.text.default)
    }

    private func mixedCombinedPriceLine(_ line: RoomCardPriceSummary.MixedCombinedLine) -> some View {
        HStack(alignment: .firstTextBaseline, spacing: 0) {
            Text(ExchangeableCurrency(code: line.cash.currency).symbol)
            Text("\(Int(line.cash.amount).formatted(.number))+\(line.points.points.formatted(.number))")
        }
        .textStyle(.priceActive)
        .foregroundStyle(.theme.text.default)
    }

    private var expandChevronIcon: some View {
        OnePageRoomCollapseIcon(
            isExpanded: isExpanded
        )
        .reportOnePageRoomCollapseButtonFrame(roomType: room.type)
    }
}

#if DEBUG
#Preview("OnePage multi-rate cash") {
    @Previewable @State var dataStore = DataStore.mockStore()
    @Previewable @State var expanded = false
    let room = RoomCardPreviewDataHelper.room(rates: [
        RoomCardPreviewDataHelper.cashRate(),
        RoomCardPreviewDataHelper.cashRate(clusterCode: "MMF", amount: 1200, category: "special")
    ])
    OnePageRoomCardView(
        room: room,
        searchCriteria: SearchCriteria(),
        filterMode: .allRooms,
        isExpanded: expanded,
        onToggleExpand: { withAnimation { expanded.toggle() } }
    )
    .padding()
    .environment(dataStore)
    .previewLocale()
    .previewFontLoading()
}

private enum RoomCardPreviewDataHelper {
    static func room(rates: [Rate]) -> Room {
        Room(
            id: "preview-room",
            type: "king",
            description: "1张特大床，沙发床，天际线景观",
            name: "豪华套房",
            rates: rates
        )
    }

    static func cashRate(
        clusterCode: String = "",
        amount: Double = 1_545,
        category: String = "standard"
    ) -> Rate {
        Rate(
            id: clusterCode.isEmpty ? "cash-\(amount)" : clusterCode,
            name: clusterCode.isEmpty ? "Member Rate" : clusterCode,
            description: nil,
            payment: .cash(
                .init(
                    pricePerRoomNight: .init(amount: amount, currency: "CNY"),
                    totalPricePerRoomNight: .init(amount: amount, currency: "CNY")
                )
            ),
            freeCancellationUntil: nil,
            category: category,
            clusterCode: clusterCode.isEmpty ? nil : clusterCode,
            ratePlanCode: nil,
            isMememberOnly: false
        )
    }
}
#endif
