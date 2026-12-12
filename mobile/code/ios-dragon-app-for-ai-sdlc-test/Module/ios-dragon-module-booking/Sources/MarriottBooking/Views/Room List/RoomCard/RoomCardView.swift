//
//  RoomCardView.swift
//  MarriottBooking
//
//  Created by lyang008 on 2025/6/26.
//

import CommonUI
import SwiftUI
import CommonData
import Common

struct RoomCardView: View {
    @AppStorage(BookingStorageKey.shouldIncludeTaxesAndFees.rawValue) var shouldIncludeTaxesAndFees: Bool = true
    let room: Room
    let searchCriteria: SearchCriteria
    let filterMode: RoomListOfferScope
    let viewRateAction: () -> Void
    @State private var showRoomDetail: Bool = false
    @Environment(\.analytics) var analytics
    @Environment(\.mbopInfoEnvironment) var mbopInfoEnvironment
    
    @Environment(\.colorTheme) private var theme
    @Environment(DataStore.self) private var dataStore
    
    var body: some View {
        ZStack(alignment: .topLeading) {
            VStack(spacing: 0) {
                RoomCardImageCarouselView(
                    roomType: room.type,
                    onClick: {
                        analytics.track(event: BookingAnalytics.RoomList.checkRateCTA)
                        viewRateAction()
                    }
                )
                headerView
                    .overlay {
                            UnevenRoundedRectangle(
                                cornerRadii: .init(
                                    bottomLeading: BorderStyleModifier.BorderRadius.borderRadiusLarge.radius,
                                    bottomTrailing: BorderStyleModifier.BorderRadius.borderRadiusLarge.radius
                                )
                            )
                            .strokeBorder(
                                theme.borderColor.cardBorderDefault.colorValue,
                                lineWidth: BorderStyleModifier.BorderWidth.borderWidthThin.width
                            )
                        }
            }
        }
        .background(.theme.background.card)
        .clipShape(
            RoundedRectangle(
                cornerRadius: BorderStyleModifier.BorderRadius.borderRadiusLarge.radius
            )
        )
        .shadow(type: .shadow02)
        .sheet(isPresented: $showRoomDetail) {
            RoomDetailView(room: room)
        }
    }
}

extension RoomCardView {
    private var headerView: some View {
        VStack(alignment: .leading, spacing: .space.large) {
            infoView
            HorizontalDivider()
            priceView
            specialRateBannerView
        }
        .padding(.spaceRole.cardMarginDefault)
    }
}

extension RoomCardView {
    private var infoView: some View {
        VStack(alignment: .leading, spacing: .space.medium) {
            Text(room.displayedDescription)
                .textStyle(.subtitleMedium)
                .foregroundStyle(.theme.text.default)
            Button {
                showRoomDetail = true
            } label: {
                HStack(spacing: 0) {
                    Text(.roomDetails)
                        .textStyle(.buttonSmall)
                        .foregroundStyle(.theme.text.default)
                    Icon.system(type: .arrow_right).image
                        .foregroundStyle(.theme.icon.default)
                }
            }

        }
    }
}

extension RoomCardView {
    private var hasLowestPoints: Bool {
        guard (lowestPoints?.pointsPerStay.points) != nil else {
            return false
        }
        return true
    }
    
    private var hasLowestCash: Bool {
        lowestCash?.pricePerRoomNight.amount != nil
    }
    
    private var hasLowestMixed: Bool {
        lowestMixed?.pricePerRoomNight.amount != nil
    }

    private var entranceOfferClusterCode: String {
        mbopInfoEnvironment.mbopInfo?.clusterCode ?? ""
    }

    private var specialRateBanner: SpecialRateAvailabilityBanner? {
        room.specialRateAvailabilityBanner(searchCriteria: searchCriteria,
                                           filterMode: filterMode,
                                           mbopInfo: mbopInfoEnvironment.mbopInfo)
    }

    private var isMBOPRoomWithOffer: Bool {
        mbopInfoEnvironment.isMBOPFlow && room.hasOfferRate(matching: entranceOfferClusterCode)
    }

    private var mbopRates: [Rate] {
        room.displayRates(matchingOfferClusterCode: entranceOfferClusterCode)
    }

    private var displayRates: [Rate] {
        guard mbopInfoEnvironment.isMBOPFlow else { return room.rates }
        return filterMode == .validOffers ? mbopRates : room.rates
    }

    private var pointsDisplayRates: [Rate] {
        guard searchCriteria.isSearchingWithPoints else { return displayRates }
        let ratesForPoints = filterMode == .validOffers ? mbopRates : room.rates
        let pointsRates = ratesForPoints.filter { $0.isBookingWithPoints }
        return pointsRates.isEmpty ? displayRates : pointsRates
    }

    private var lowestCash: Rate.Payment.Cash? {
        displayRates.lowestCash
    }

    private var lowestPoints: Rate.Payment.Points? {
        pointsDisplayRates.lowestPoints
    }

    private var lowestMixed: Rate.Payment.Mixed? {
        pointsDisplayRates.lowestMixed
    }
    
    private var shouldShowRateLabels: Bool {
        isMBOPRoomWithOffer || shouldIncludeTaxesAndFees
    }

    private var shouldShowTotalPrice: Bool {
        (searchCriteria.roomsAndGuests.roomsCount > 1 || lengthOfStay > 1) &&
        (hasLowestCash && !hasLowestMixed)
    }

    private var roomsCount: Int {
        searchCriteria.roomsAndGuests.roomsCount
    }

    private var lengthOfStay: Int {
        guard let checkInDate = searchCriteria.checkInDate,
              let checkOutDate = searchCriteria.checkOutDate else {
            return 1
        }

        let calendar = Calendar.current
        let checkInStart = calendar.startOfDay(for: checkInDate)
        let checkOutStart = calendar.startOfDay(for: checkOutDate)
        return calendar.dateComponents([.day], from: checkInStart, to: checkOutStart).day ?? 1
    }
    
    private var priceView: some View {
        Group {
            if hasLowestPoints {
                amountsAndPointsView
            } else if hasLowestMixed {
                mixedRateView
            } else if hasLowestCash {
                amountsView
            }
        }
    }
    
    private var cashRatePrice: RatePrice? {
        if let lowestCash {
            let price = shouldIncludeTaxesAndFees ? lowestCash.totalPricePerRoomNight: lowestCash.pricePerRoomNight
            let priceAmount = price.amount
            let totalPrice = RatePrice(amount: priceAmount, currency: price.currency)
            if let currencyExchanger = dataStore.configuration?.currencyExchanger,
               let targetCurrency = searchCriteria.currency,
               let exchangedAmount = currencyExchanger.exchange(amount: totalPrice.amount, fromCode: totalPrice.currency, toCode: targetCurrency) {
                return .init(amount: floor(exchangedAmount), currency: targetCurrency)
            }
            return .init(amount: floor(totalPrice.amount), currency: totalPrice.currency)
        }
        return nil
    }

    private var cashRateTotalPrice: RatePrice? {
        guard shouldShowTotalPrice,
              let totalPrice = (shouldIncludeTaxesAndFees ? lowestCash?.totalPriceForStay : lowestCash?.subtotalPlusMandatoryFeesForStay) else {
            return nil
        }

        if let currencyExchanger = dataStore.configuration?.currencyExchanger,
           let targetCurrency = searchCriteria.currency,
           let exchangedAmount = currencyExchanger.exchange(amount: totalPrice.amount, fromCode: totalPrice.currency, toCode: targetCurrency) {
            return .init(amount: Double(Int(exchangedAmount)), currency: targetCurrency)
        }

        return .init(amount: Double(Int(totalPrice.amount)), currency: totalPrice.currency)
    }
    
    private var mixedCashRatePrice: RatePrice? {
        if let lowestMixed {
            let price = shouldIncludeTaxesAndFees ? lowestMixed.totalPricePerRoomNight: lowestMixed.pricePerRoomNight
            let totalPrice = RatePrice(amount: price.amount, currency: price.currency)
            if let currencyExchanger = dataStore.configuration?.currencyExchanger,
               let targetCurrency = searchCriteria.currency,
               let exchangedAmount = currencyExchanger.exchange(amount: totalPrice.amount, fromCode: totalPrice.currency, toCode: targetCurrency) {
                return .init(amount: exchangedAmount, currency: targetCurrency)
            }
            return totalPrice
        }
        return nil
    }
    
    private var amountsView: some View {
        HStack(alignment: cashRateTotalPrice != nil ? .top : .center) {
            if let price = cashRatePrice {
                VStack(alignment: .leading, spacing: .space.small) {
                    makeRatePriceView(price: price)
                    
                    if shouldShowRateLabels {
                        rateLabelsView
                    }
                    
                    if let totalPrice = cashRateTotalPrice {
                        totalPriceView(totalPrice)
                            .padding(.top, .space.medium)
                    }
                }
                Spacer()
                viewRatesCTA
            }
        }
    }
    
    private var amountsAndPointsView: some View {
        VStack(alignment: .leading, spacing: cashRateTotalPrice != nil ? 0 : .space.large) {
            if let points = lowestPoints?.pointsPerStay {
                HStack(alignment: cashRateTotalPrice != nil ? .top : .center) {
                    makeRatePointsView(points: points)
                    Spacer()
                    viewRatesCTA
                }
            }
            
            if let price = cashRatePrice {
                VStack(alignment: .leading, spacing: .space.small) {
                    makeRatePriceView(price: price)
                    
                    if shouldShowRateLabels {
                        rateLabelsView
                    }

                    if let totalPrice = cashRateTotalPrice {
                        totalPriceView(totalPrice)
                            .padding(.top, .space.medium)
                    }
                }
            } else {
                rateLabelsView
            }
        }
    }
    
    private var mixedRateView: some View {
        VStack(alignment: .leading, spacing: .space.large) {
            if let price = mixedCashRatePrice,
               let points = lowestMixed?.pointsPerStay {
                HStack(alignment: .center) {
                    makeRatePriceView(price: price, isMix: true)
                    Spacer()
                    viewRatesCTA
                }
                
                VStack(alignment: .leading, spacing: .space.medium) {
                    HStack(alignment: .firstTextBaseline, spacing: .space.small) {
                        Text("+")
                            .textStyle(.priceActive)
                            .foregroundStyle(.theme.text.default)
                        makeRatePointsView(points: points)
                    }
                    rateLabelsView
                }
            }
        }
    }
    
    private func makeRatePriceView(price: RatePrice, isMix: Bool = false) -> some View {
        HStack(alignment: .firstTextBaseline, spacing: .space.small) {
            HStack(spacing: 0) {
                Text(ExchangeableCurrency(code: price.currency).symbol)
                Text(String(Int(price.amount).formatted(.number)))
            }
            .textStyle(.priceActive)
            .foregroundStyle(.theme.text.default)
            if isMix {
                Text(.pricePerStay(price.currency))
                    .textStyle(.labelExtraSmall)
                    .foregroundStyle(.theme.text.default)
            } else {
                Text(averageRoomNightPriceLabel(for: price.currency))
                    .textStyle(.priceCurrencySmall)
                    .foregroundStyle(.theme.text.default)
            }
        }
    }

    private func averageRoomNightPriceLabel(for currency: String) -> String {
        if roomsCount > 1 {
            return LocalizedStringResource.pricePerRoomNight(currency).toString()
        }

        return LocalizedStringResource.pricePerNight(currency).toString()
    }
    
    private func makeRatePointsView(points: RatePoints) -> some View {
        HStack(alignment: .firstTextBaseline, spacing: .space.small) {
            Text(String(points.points.formatted(.number)))
                .textStyle(.priceActive)
                .foregroundStyle(.theme.text.default)
            Text(.pointsStay)
                .textStyle(.labelExtraSmall)
                .foregroundStyle(.theme.text.default)
        }
    }
    
    private var rateLabelsView: some View {
        HStack(spacing: .space.small) {
            if isMBOPRoomWithOffer {
                Text(.offerRate)
                    .textStyle(.bodyExtraSmall)
                    .foregroundStyle(.theme.errorAttentionSuccess.attentionText)
            }

            if shouldIncludeTaxesAndFees {
                Text(.taxesAndFeesIncluded)
                    .textStyle(.bodyExtraSmall)
                    .foregroundStyle(.theme.text.alternate)
            }
        }
    }

    @ViewBuilder
    private func totalPriceView(_ totalPrice: RatePrice) -> some View {
        HStack(spacing: .space.small) {
            Text(totalPriceLabel)
            Text("\(ExchangeableCurrency(code: totalPrice.currency).symbol)\(Int(totalPrice.amount).formatted(.number))")
        }
        .textStyle(.priceCurrencySmall)
        .foregroundStyle(.theme.text.default)
    }

    private var totalPriceLabel: String {
        switch (roomsCount > 1, lengthOfStay > 1, shouldIncludeTaxesAndFees) {
        case (true, true, true):
            return LocalizedStringResource.totalPriceRoomsNightsTaxInclusive(roomsCount, lengthOfStay).toString()
        case (true, true, false):
            return LocalizedStringResource.totalPriceRoomsNights(roomsCount, lengthOfStay).toString()
        case (true, false, true):
            return LocalizedStringResource.totalPriceRoomsTaxInclusive(roomsCount).toString()
        case (true, false, false):
            return LocalizedStringResource.totalPriceRooms(roomsCount).toString()
        case (false, true, true):
            return LocalizedStringResource.totalPriceNightsTaxInclusive(lengthOfStay).toString()
        case (false, true, false):
            return LocalizedStringResource.totalPriceNights(lengthOfStay).toString()
        case (false, false, _):
            return ""
        }
    }

    @ViewBuilder
    private var specialRateBannerView: some View {
        if let specialRateBanner {
            HStack(spacing: .space.small) {
                Image.icon(.hospitality(type: .tag), size: .extraSmall)
                    .foregroundStyle(.theme.icon.alternate)
                Text(specialRateBanner.localizedText)
                    .textStyle(.labelExtraSmall)
                    .foregroundStyle(.theme.text.alternate)
                    .lineLimit(1)
                    .truncationMode(.tail)
            }
            .padding(.horizontal, .space.medium)
            .padding(.vertical, .space.small)
            .background(.theme.background.bonvoyWhite)
            .clipShape(Capsule())
            .overlay {
                Capsule()
                    .strokeBorder(
                        Color.black.opacity(0.1),
                        lineWidth: BorderStyleModifier.BorderWidth.borderWidthThin.width
                    )
            }
        }
    }
    
    private var viewRatesCTA: some View {
        PrimaryButton(
            .viewRates,
            type: .small,
            action: viewRateAction
        )
    }
}

fileprivate struct IconText: View {
    var icon: Icon
    var text: String
    
    @Environment(\.hotelBrand) private var brand
    
    var body: some View {
        HStack(space: .spaceSmall) {
            Image.icon(icon, size: .small)
                .foregroundColor(brand?.category(.brandIcon))
            Text(text)
                .textStyle(.bodyExtraSmall)
                .foregroundStyle(.theme.text.default)
                .lineLimit(2)
                .multilineTextAlignment(.leading)
                .fixedSize(horizontal: false, vertical: true)
        }
    }
}

// MARK: - Previews

@MainActor
private enum RoomCardPreviewData {
    static func room(
        name: String = "行政楼层，开放式客房",
        description: String = "1张特大床，沙发床，天际线景观",
        rates: [Rate]
    ) -> Room {
        Room(
            id: "preview-room",
            type: "king",
            description: description,
            name: name,
            rates: rates
        )
    }

    static func cashRate(
        clusterCode: String = "",
        amount: Double = 1_000,
        category: String = "standard"
    ) -> Rate {
        Rate(
            id: clusterCode.isEmpty ? "cash" : clusterCode,
            name: clusterCode,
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

    static func pointsRate(points: Int = 40_000) -> Rate {
        Rate(
            id: "points",
            name: "Points",
            description: nil,
            payment: .points(.init(pointsPerStay: .init(freeNights: 0, points: points))),
            freeCancellationUntil: nil,
            category: "redemption",
            clusterCode: ClusterCode.mrw.rawValue,
            ratePlanCode: nil,
            isMememberOnly: false
        )
    }

    static func criteria(_ rateTypes: Set<RateTypeData>) -> SearchCriteria {
        var criteria = SearchCriteria()
        criteria.rateTypes = rateTypes
        return criteria
    }

    static func card(
        dataStore: DataStore,
        room: Room,
        searchCriteria: SearchCriteria = SearchCriteria(),
        filterMode: RoomListOfferScope,
        mbopInfoEnvironment: MbopInfoEnvironment = MbopInfoEnvironment()
    ) -> some View {
        RoomCardView(room: room, searchCriteria: searchCriteria, filterMode: filterMode) { }
            .padding(.horizontal, .spaceRole.appMargin)
            .previewLocale()
            .previewFontLoading()
            .environment(dataStore)
            .environment(\.mbopInfoEnvironment, mbopInfoEnvironment)
    }
}

#Preview("Standard Cash") {
    @Previewable @State var dataStore = DataStore.mockStore()
    
    RoomCardPreviewData.card(
        dataStore: dataStore,
        room: RoomCardPreviewData.room(rates: [RoomCardPreviewData.cashRate()]),
        filterMode: .allRooms
    )
}

#Preview("Single Special Rate") {
    @Previewable @State var dataStore = DataStore.mockStore()
    
    RoomCardPreviewData.card(
        dataStore: dataStore,
        room: RoomCardPreviewData.room(
            rates: [RoomCardPreviewData.cashRate(clusterCode: "MMF", category: "special")]
        ),
        searchCriteria: RoomCardPreviewData.criteria([
            RateTypeData(category: .regularRate, isSelected: true),
            RateTypeData(
                category: .userInput,
                code: "MMF",
                isSelected: true,
                rateDescription: "EXPLORE FRIENDS RATE"
            )
        ]),
        filterMode: .allRooms
    )
}

#Preview("Multiple Special Rates") {
    @Previewable @State var dataStore = DataStore.mockStore()
    
    RoomCardPreviewData.card(
        dataStore: dataStore,
        room: RoomCardPreviewData.room(
            rates: [
                RoomCardPreviewData.cashRate(clusterCode: "MMP", category: "special"),
                RoomCardPreviewData.cashRate(clusterCode: "MMF", category: "special")
            ]
        ),
        searchCriteria: RoomCardPreviewData.criteria([
            RateTypeData(category: .regularRate, isSelected: true),
            RateTypeData(
                category: .userInput,
                code: "MMP",
                isSelected: true,
                rateDescription: "EXPLORE RATE"
            ),
            RateTypeData(
                category: .userInput,
                code: "MMF",
                isSelected: true,
                rateDescription: "EXPLORE FRIENDS RATE"
            )
        ]),
        filterMode: .allRooms
    )
}

#Preview("Points And Cash") {
    @Previewable @State var dataStore = DataStore.mockStore()
    
    RoomCardPreviewData.card(
        dataStore: dataStore,
        room: RoomCardPreviewData.room(
            rates: [
                RoomCardPreviewData.cashRate(),
                RoomCardPreviewData.pointsRate()
            ]
        ),
        searchCriteria: RoomCardPreviewData.criteria([
            RateTypeData(category: .regularRate, isSelected: true),
            RateTypeData(category: .points, isSelected: true)
        ]),
        filterMode: .allRooms
    )
}

#Preview("All Variants") {
    @Previewable @State var dataStore = DataStore.mockStore()
    
    ScrollView {
        VStack(spacing: .space.demiLarge) {
            RoomCardPreviewData.card(
                dataStore: dataStore,
                room: RoomCardPreviewData.room(rates: [RoomCardPreviewData.cashRate()]),
                filterMode: .allRooms
            )
            RoomCardPreviewData.card(
                dataStore: dataStore,
                room: RoomCardPreviewData.room(
                    rates: [RoomCardPreviewData.cashRate(clusterCode: "MMF", category: "special")]
                ),
                searchCriteria: RoomCardPreviewData.criteria([
                    RateTypeData(category: .regularRate, isSelected: true),
                    RateTypeData(
                        category: .userInput,
                        code: "MMF",
                        isSelected: true,
                        rateDescription: "EXPLORE FRIENDS RATE"
                    )
                ]),
                filterMode: .allRooms
            )
            RoomCardPreviewData.card(
                dataStore: dataStore,
                room: RoomCardPreviewData.room(
                    rates: [
                        RoomCardPreviewData.cashRate(clusterCode: "MMP", category: "special"),
                        RoomCardPreviewData.cashRate(clusterCode: "MMF", category: "special")
                    ]
                ),
                searchCriteria: RoomCardPreviewData.criteria([
                    RateTypeData(category: .regularRate, isSelected: true),
                    RateTypeData(
                        category: .userInput,
                        code: "MMP",
                        isSelected: true,
                        rateDescription: "EXPLORE RATE"
                    ),
                    RateTypeData(
                        category: .userInput,
                        code: "MMF",
                        isSelected: true,
                        rateDescription: "EXPLORE FRIENDS RATE"
                    )
                ]),
                filterMode: .allRooms
            )
        }
        .padding(.vertical, .space.large)
    }
    .background(.theme.background.base)
}
