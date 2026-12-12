//
//  OnePageRateCard.swift
//  MarriottBooking
//

import Common
import CommonData
import CommonUI
import SwiftUI

struct OnePageRateCard: View {
    @Environment(BookingState.self) var state
    @Environment(\.navControl) var navigation
    @Environment(\.authEnvironment) var authEnvironment
    @Environment(\.snackbar) var snackbar
    @Environment(\.analytics) var analytics
    @Environment(DataStore.self) private var dataStore
    @Environment(\.featureFlags) var featureFlags
    @Environment(\.groupBookingEnvironment) private var groupBookingEnvironment
    @AppStorage(BookingStorageKey.shouldIncludeTaxesAndFees.rawValue) var isIncludeTaxAndFees: Bool = true

    let rate: Rate
    let room: Room
    let rateType: Rate.RateType
    let searchCriteria: SearchCriteria

    @State private var isPresentRateDetails = false
    @State private var isPresentMemberOnlyPopup: BookingAnalytics.JoinPopup?
    @State private var isQRVExploreSheetPresented: BookingAnalytics.QRVExploreSheet?
    @State private var isQRVCorporateSheetPresented: BookingAnalytics.QRVCorporateSheet?
    @State private var isQRVCorporateAuthSheetPresented = false
    @State private var corporateAuthResult: QRVCorporateWebScreen.Result?

    private var isOfferRate: Bool { rateType == .offers }

    private var needsQRVAuth: Bool {
        guard let qualifiedRateRestriction = rate.qualifiedRateRestriction else { return false }
        switch qualifiedRateRestriction.restrictedRateType {
        case .corporate:
            return featureFlags.mRTQRVCorporateRateFeature && qualifiedRateRestriction.needsQRVAuth
        case .explore:
            return featureFlags.mRTQRVAssociateRateFeature && qualifiedRateRestriction.needsQRVAuth
        }
    }

    var body: some View {
        VStack(alignment: .leading, spacing: .space.large) {
            rateContent
            priceAndBookRow
        }
        .preference(key: QRVCorporateAuthPreference.self, value: corporateAuthResult)
        .sheet(isPresented: $isPresentRateDetails) {
            RateDetailView(
                room: room,
                rate: rate,
                shouldDisplayFooter: true,
                isIncludeTaxAndFees: isIncludeTaxAndFees,
                searchCriteria: searchCriteria,
                selectAction: { selectRate(from: .rateDetail) }
            )
            .presentationCornerRadius(.borderRadius.xLarge)
        }
        .sheetAdaptable(item: $isPresentMemberOnlyPopup) { item in
            Group {
                if needsQRVAuth {
                    QRVMemberPopup()
                        .trackViewAnalytics(for: .onAppear) { item }
                } else {
                    MemberOnlyPopup()
                }
            }
            .interactiveDismissDisabled()
        }
        .sheetAdaptable(item: $isQRVExploreSheetPresented) { item in
            QRVSheetView {
                ExploreQRVView()
                    .padding(.horizontal, .space.xLarge)
            }
            .interactiveDismissDisabled()
            .trackViewAnalytics(for: .onAppear) { item }
        }
        .sheet(
            isPresented: $isQRVCorporateAuthSheetPresented,
            onDismiss: {
                if corporateAuthResult == nil {
                    corporateAuthResult = .error(nil)
                }
            },
            content: {
                QRVCorporateWebScreen(propertyId: state.currentProperty?.id ?? "") { authResult in
                    corporateAuthResult = authResult
                    isQRVCorporateAuthSheetPresented = false
                }
            }
        )
        .sheetAdaptable(item: $isQRVCorporateSheetPresented) { item in
            QRVSheetView {
                QRVCorporateView {
                    isQRVCorporateSheetPresented = nil
                    corporateAuthResult = nil
                    isQRVCorporateAuthSheetPresented = true
                }
                .padding(.horizontal, .space.xLarge)
            }
            .trackViewAnalytics(for: .onAppear) { item }
        }
    }

    @ViewBuilder
    private var rateContent: some View {
        VStack(alignment: .leading, spacing: .space.small) {
            if isOfferRate {
                OnePageOfferRateTag()
            }

            Button {
                analytics.track(event: BookingAnalytics.OnePageRoomList.viewRateDetailsCTA)
                isPresentRateDetails = true
            } label: {
                Text("\(rateTitle) ⓘ")
                    .textStyle(.subtitleSmall)
                    .foregroundStyle(.theme.text.default)
                    .multilineTextAlignment(.leading)
                    .frame(maxWidth: .infinity, alignment: .leading)
            }
            .buttonStyle(.plain)

            if let description = rate.description, !description.isEmpty {
                Text(description)
                    .textStyle(.bodyExtraSmall)
                    .foregroundStyle(.theme.text.alternate)
                    .lineLimit(2)
            }

            cancellationView
        }
    }

    private var rateTitle: String {
        if rateType == .group {
            return LocalizedStringResource.groupBookingRateTitle.toString()
        }
        if rateType == .pointsAndMore {
            switch rate.payment {
            case .mixed:
                return rate.name.isEmpty ? LocalizedStringResource.redeem.toString() : rate.name
            default:
                return LocalizedStringResource.redeem.toString()
            }
        }
        return rate.name
    }

    @ViewBuilder
    private var cancellationView: some View {
        // Group booking events do not include a cancellation policy.
        if !groupBookingEnvironment.isActiveGroupBooking,
           let freeCancellationUntil = rate.freeCancellationUntil,
           freeCancellationUntil.startOfDay >= Date().startOfDay {
            HStack(spacing: .space.medium) {
                Image(icon: .system(type: .check))
                    .resizable()
                    .frame(width: .spaceRole.iconSmall, height: .spaceRole.iconSmall)
                    .foregroundStyle(.theme.errorAttentionSuccess.successText)
                Text(.freeCancellationUntilOrOn(
                    freeCancellationUntil.formatted(
                        Date.FormatStyle(date: .abbreviated, time: .omitted, timeZone: .gmt)
                    )
                ))
                .textStyle(.bodyExtraSmall)
                .foregroundStyle(.theme.text.alternate)
            }
        }
    }

    private var priceAndBookRow: some View {
        Button {
            analytics.track(event: BookingAnalytics.OnePageRoomList.bookCTA)
            selectRate(from: .rateCard)
        } label: {
            HStack(
                alignment: priceAndBookRowUsesSingleLine ? .center : .top,
                spacing: .space.medium
            ) {
                Spacer(minLength: 0)
                VStack(alignment: .trailing, spacing: 0) {
                    ratePriceView
                    if let total = totalPriceDetail() {
                        HStack(spacing: .space.small) {
                            Text(total.label)
                            Text("\(ExchangeableCurrency(code: total.currency).symbol)\(Int(total.amount).formatted(.number))")
                        }
                        .textStyle(.priceCurrencySmall)
                        .foregroundStyle(.theme.text.alternate)
                    } else if shouldShowTaxesIncludedCaption {
                        Text(.taxesAndFeesIncluded)
                            .textStyle(.priceCurrencySmall)
                            .foregroundStyle(.theme.text.alternate)
                    }
                }
                PrimaryButton(.bookingText, type: .small){}
                    .allowsHitTesting(false)
            }
        }
    }

    /// One primary price line and no total/taxes caption → center book CTA with that line.
    private var priceAndBookRowUsesSingleLine: Bool {
        let primaryLineCount: Int = {
            switch rate.payment {
            case .mixed:
                return 2
            case .points, .cash, .none:
                return 1
            }
        }()
        let hasSecondaryCaption = totalPriceDetail() != nil || shouldShowTaxesIncludedCaption
        return primaryLineCount + (hasSecondaryCaption ? 1 : 0) <= 1
    }

    private var shouldShowTaxesIncludedCaption: Bool {
        guard isIncludeTaxAndFees, totalPriceDetail() == nil else { return false }
        if case .points = rate.payment { return false }
        return true
    }

    @ViewBuilder
    private var ratePriceView: some View {
        let detail = priceDetail()
        VStack(alignment: .trailing, spacing: 0) {
            switch rate.payment {
            case .mixed:
                if let cash = detail.cash, let currency = detail.currency, let points = detail.points {
                    HStack(alignment: .firstTextBaseline, spacing: 0) {
                        Text(ExchangeableCurrency(code: currency).symbol)
                        Text("\(Int(cash).formatted(.number))+\(points.formatted(.number))")
                    }
                    .textStyle(.priceCurrencyActive)
                    .foregroundStyle(.theme.text.default)
                    Text(LocalizedStringResource.cashAndPointsPerStay(currency).toString())
                        .textStyle(.priceCurrencySmall)
                        .foregroundStyle(.theme.text.default)
                }
            case .points:
                if let points = detail.points {
                    HStack(alignment: .firstTextBaseline, spacing: .space.small) {
                        Text(points.formatted(.number))
                            .textStyle(.priceCurrencyActive)
                        Text(.pointsStay)
                            .textStyle(.priceCurrencySmall)
                    }
                    .foregroundStyle(.theme.text.default)
                }
            case .cash, .none:
                if let cash = detail.cash, let currency = detail.currency {
                    HStack(alignment: .firstTextBaseline, spacing: .space.small) {
                        HStack(spacing: 0) {
                            Text(ExchangeableCurrency(code: currency).symbol)
                            Text(Int(cash).formatted(.number))
                        }
                        .textStyle(.priceCurrencyActive)
                        Text(averageRoomNightPriceLabel(for: currency))
                            .textStyle(.priceCurrencySmall)
                    }
                    .foregroundStyle(.theme.text.default)
                }
            }
        }
    }

    private var convertedPayment: Rate.Payment? {
        if let targetCurrency = searchCriteria.currency,
           let currencyExchanger = dataStore.configuration?.currencyExchanger {
            return rate.payment?.exchange(to: targetCurrency, with: currencyExchanger)
        }
        return rate.payment
    }

    private var roomsCount: Int { searchCriteria.roomsAndGuests.roomsCount }

    private var lengthOfStay: Int {
        guard let checkInDate = searchCriteria.checkInDate,
              let checkOutDate = searchCriteria.checkOutDate else { return 1 }
        let calendar = Calendar.current
        return calendar.dateComponents(
            [.day],
            from: calendar.startOfDay(for: checkInDate),
            to: calendar.startOfDay(for: checkOutDate)
        ).day ?? 1
    }

    private var shouldShowTotalPrice: Bool { roomsCount > 1 || lengthOfStay > 1 }

    private func priceDetail() -> (cash: Double?, currency: String?, points: Int?) {
        var cashValue: Double?
        var currencyValue: String?
        var pointsValue: Int?
        switch convertedPayment {
        case .cash(let cash):
            let price = isIncludeTaxAndFees ? cash.totalPricePerRoomNight : cash.pricePerRoomNight
            cashValue = floor(price.amount)
            currencyValue = price.currency
        case .points(let points):
            pointsValue = points.pointsPerStay.points
        case .mixed(let mixed):
            let price = isIncludeTaxAndFees ? mixed.totalPricePerRoomNight : mixed.pricePerRoomNight
            cashValue = floor(price.amount)
            currencyValue = price.currency
            pointsValue = mixed.pointsPerStay.points
        case .none:
            break
        }
        return (cashValue, currencyValue, pointsValue)
    }

    private func totalPriceDetail() -> (label: String, amount: Double, currency: String)? {
        guard shouldShowTotalPrice,
              case .cash(let cash)? = convertedPayment,
              let totalPrice = (isIncludeTaxAndFees ? cash.totalPriceForStay : cash.subtotalPlusMandatoryFeesForStay)
        else { return nil }

        let label: String = {
            switch (roomsCount > 1, lengthOfStay > 1, isIncludeTaxAndFees) {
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
        }()
        return (label, Double(Int(totalPrice.amount)), totalPrice.currency)
    }

    private func averageRoomNightPriceLabel(for currency: String) -> String {
        if roomsCount > 1 {
            return LocalizedStringResource.pricePerRoomNight(currency).toString()
        }
        return LocalizedStringResource.pricePerNight(currency).toString()
    }

    private var pointsNeeded: Int {
        switch rate.payment {
        case .points(let points): return points.pointsPerStay.points
        case .mixed(let mixed): return mixed.pointsPerStay.points
        default: return 0
        }
    }

    func selectRate(from track: BookingAnalytics.JoinPopup) {
        state.currentRoom = room

        if rate.isMememberOnly || rate.needPoints || needsQRVAuth {
            guard case .signedIn = authEnvironment.guestDataState else {
                isPresentMemberOnlyPopup = track
                return
            }
        }

        if needsQRVAuth, let type = rate.qualifiedRateRestriction?.restrictedRateType {
            switch type {
            case .corporate:
                isQRVCorporateSheetPresented = {
                    switch track {
                    case .rateCard: return .rateCard
                    case .rateDetail: return .rateDetail
                    }
                }()
            case .explore:
                isQRVExploreSheetPresented = {
                    switch track {
                    case .rateCard: return .rateCard
                    case .rateDetail: return .rateDetail
                    }
                }()
            }
            return
        }

        if pointsNeeded > state.effectiveGuestProfile.currentPointsBalance
            && dataStore.loyaltyInfo?.freeNightAwardsCount ?? 0 == 0 {
            snackbar.show(message: LocalizedStringResource.pointsInsufficientTips.toString(), actions: [
                .button(title: LocalizedStringResource.cancel.toString(), action: {}),
                .button(title: LocalizedStringResource.continue.toString(), action: {
                    guard let propertyCode = state.currentProperty?.id,
                          let url = URL(string: "https://www.marriott.com.cn/reservation/availability.mi?propertyCode=\(propertyCode)")
                    else { return }
                    guard UIApplication.shared.canOpenURL(url) else { return }
                    UIApplication.shared.open(url)
                })
            ])
            return
        }

        state.currentRate = rate
        navigation.push(Destination.reviewReseveration(rate: rate, searchCriteria: searchCriteria))
    }
}
