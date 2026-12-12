//
//  RateCardView.swift
//  MarriottBooking
//
//  Created by Nobel on 2025/7/8.
//

import CommonUI
import SwiftUI
import Common
import CommonData
import WebKit

struct RateCardView: View {
    @Environment(BookingState.self) var state
    @Environment(\.navControl) var navigation
    @Environment(\.authEnvironment) var authEnvironment
    @Environment(\.snackbar) var snackbar
    @Environment(\.analytics) var analytics
    @Environment(\.redactionReasons) var redactionReasons
    @Environment(DataStore.self) private var dataStore
    @Environment(\.featureFlags) var featureFlags
    
    @State private var isPresentRateDetails = false
    @State private var isPresentMemberOnlyPopup: BookingAnalytics.JoinPopup?
    @State private var isQRVExploreSheetPresented: BookingAnalytics.QRVExploreSheet?
    @State private var isQRVCorporateSheetPresented: BookingAnalytics.QRVCorporateSheet?
    @State private var isQRVCorporateAuthSheetPresented: Bool = false
    @State private var corporateAuthResult: QRVCorporateWebScreen.Result? = nil
    
    let rate: Rate
    let room: Room
    let isIncludeTaxAndFees: Bool
    let isOfferRate: Bool
    let searchCriteria: SearchCriteria
    
    var needsQRVAuth: Bool {
        guard let qualifiedRateRestriction = rate.qualifiedRateRestriction else { return false }
        switch qualifiedRateRestriction.restrictedRateType {
        case .corporate:
            return featureFlags.mRTQRVCorporateRateFeature && qualifiedRateRestriction.needsQRVAuth
        case .explore:
            return featureFlags.mRTQRVAssociateRateFeature && qualifiedRateRestriction.needsQRVAuth
        }
    }
    
    var body: some View {
        let cardShape = RoundedRectangle(cornerRadius: .borderRadius.large)
        VStack(alignment: .leading, spacing: 0) {
            VStack(alignment: .leading, spacing: .space.medium) {
                HStack(alignment: .top, spacing: .space.medium) {
                    VStack(alignment: .leading, spacing: .space.small) {
                        HStack(alignment: .top, spacing: .space.medium) {
                            if isOfferRate {
                                HStack(spacing: .space.small) {
                                    Image(icon: .hospitality(type: .tag))
                                        .resizable()
                                        .aspectRatio(contentMode: .fit)
                                        .frame(width: 12, height: 12)
                                        .frame(height: 20)
                                    Text(.event)
                                        .textStyle(.bodyExtraSmall)
                                }
                                .foregroundStyle(.theme.text.attention)
                                .padding(.horizontal, .space.medium)
                                .background {
                                    Capsule()
                                        .fill(.theme.background.bonvoyWhite)
                                        .stroke(.black.opacity(0.1), lineWidth: 1)
                                }
                            }
                            Text(rate.name)
                                .textStyle(.subtitleMedium)
                                .lineLimit(2)
                                .multilineTextAlignment(.leading)
                                .foregroundStyle(.theme.text.default)
                                .skeletonLoader(isLoading: redactionReasons == .placeholder)
                        }
                        if let description = rate.description {
                            Text(description)
                                .textStyle(.bodyExtraSmall)
                                .foregroundStyle(.theme.text.alternate)
                                .skeletonLoader(isLoading: redactionReasons == .placeholder)
                        }
                    }
                    .frame(maxWidth: .infinity, alignment: .leading)
                    
                    priceView
                }
                VStack(alignment: .leading, spacing: .space.demiLarge) {
                    if let totalPriceDetail = totalPriceDetail() {
                        HStack(spacing: .space.small) {
                            Text(totalPriceDetail.label)
                            Text("\(ExchangeableCurrency(code: totalPriceDetail.currency).symbol)\(Int(totalPriceDetail.amount).formatted(.number))")
                        }
                        .textStyle(.priceCurrencySmall)
                        .foregroundStyle(.theme.text.default)
                        .skeletonLoader(isLoading: redactionReasons == .placeholder)
                    }
                    
                    VStack(alignment: .leading, spacing: .space.small) {
                        taxAndFeeLabel
                            .skeletonLoader(isLoading: redactionReasons == .placeholder)
                        cancellationView
                            .skeletonLoader(isLoading: redactionReasons == .placeholder)
                    }
                }
            }
            .padding(.spaceRole.cardMarginDefault)
            HorizontalDivider()
            HStack(spacing: .space.medium) {
                Button(LocalizedStringResource.rateDetails.toString() + " ⓘ") {
                    isPresentRateDetails.toggle()
                }
                .textStyle(.bodyExtraSmall)
                .foregroundStyle(.theme.text.default)
                .skeletonLoader(isLoading: redactionReasons == .placeholder)
                .frame(maxWidth: .infinity, alignment: .leading)
                .sheet(isPresented: $isPresentRateDetails) {
                    RateDetailView(
                        room: room,
                        rate: rate,
                        shouldDisplayFooter: true,
                        isIncludeTaxAndFees: isIncludeTaxAndFees,
                        searchCriteria: searchCriteria,
                        selectAction: {
                            selectRate(from: .rateDetail)
                        }
                    )
                    .presentationCornerRadius(.borderRadius.xLarge)
                }
                
                PrimaryButton(.select, type: .small, action: { selectRate(from: .rateCard) })
                    .skeletonLoader(isLoading: redactionReasons == .placeholder)
                    .trackInteractionAnalytics(for: .onTap) {
                        BookingAnalytics.RateList.selectRateCTA
                    }
            }
            .padding(.horizontal, .spaceRole.cardMarginDefault)
            .padding(.vertical, 12)
        }
        .background {
            cardShape
                .fill(.theme.background.card)
        }
        .overlay {
            cardShape
                .stroke(isOfferRate ? .theme.border.messageAttention : .theme.border.default, lineWidth: 1)
        }
        .preference(key: QRVCorporateAuthPreference.self, value: corporateAuthResult)
        .sheetAdaptable(item: $isPresentMemberOnlyPopup) { item in
            Group {
                if needsQRVAuth {
                    QRVMemberPopup()
                        .trackViewAnalytics(for: .onAppear) { item }
                } else {
                    MemberOnlyPopup()
                }
            }
            // Avoid nesting `.authEnvironment` here: it adds another sign-in sheet on this
            // sheet’s subtree; dismissing the member sheet then cancels that presentation.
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
    
    func selectRate(from track: BookingAnalytics.JoinPopup) {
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
            
        if pointsNeeded > state.effectiveGuestProfile.currentPointsBalance && dataStore.loyaltyInfo?.freeNightAwardsCount ?? 0 == 0 {
            snackbar.show(message: LocalizedStringResource.pointsInsufficientTips.toString(), actions: [
                .button(title: LocalizedStringResource.cancel.toString(), action: {

                }), .button(title: LocalizedStringResource.continue.toString(), action: {
                guard let propertyCode = state.currentProperty?.id,
                      let url = URL(string: "https://www.marriott.com.cn/reservation/availability.mi?propertyCode=\(propertyCode)") else { return }
                guard UIApplication.shared.canOpenURL(url) else { return }
                UIApplication.shared.open(url)
            })])
            return
        }

        state.currentRate = rate
        navigation.push(Destination.reviewReseveration(rate: rate, searchCriteria: searchCriteria))
    }

    private var pointsNeeded: Int {
        switch rate.payment {
        case .points(let points):
            return points.pointsPerStay.points
        case .mixed(let mixed):
            return mixed.pointsPerStay.points
        default:
            return 0
        }
    }

    @ViewBuilder
    var taxAndFeeLabel: some View {
        if isIncludeTaxAndFees {
            HStack(spacing: .space.medium) {
                Image(icon: .system(type: .check))
                    .resizable()
                    .frame(width: .spaceRole.iconSmall, height: .spaceRole.iconSmall)
                    .foregroundStyle(.theme.icon.default)
                    .skeletonLoader(shimmerType: .image, isLoading: redactionReasons == .placeholder)
                LocalizedStringResource.taxesAndFeesIncludedInPrice.toString()
                    .textStyle(.bodyExtraSmall)
                    .foregroundStyle(.theme.text.alternate)
            }
            .skeletonLoader(isLoading: redactionReasons == .placeholder)
        }
    }
    
    @ViewBuilder
    var priceView: some View {
        let priceDetail = priceDetail()
        VStack(alignment: .trailing, spacing: .space.small) {
            if let cash = priceDetail.cash, let currency = priceDetail.currency {
                HStack(spacing: 0) {
                    Text(ExchangeableCurrency(code: currency).symbol)
                    Text(Int(cash.rounded(.down)), format: .number)
                }
                .textStyle(.subtitleMedium)
                .foregroundStyle(.theme.text.default)
                .skeletonLoader(isLoading: redactionReasons == .placeholder)
            }
            if let points = priceDetail.points {
                Text("\(priceDetail.cash != nil ? "+" : "")\(points.formatted(.number))")
                    .textStyle(.subtitleMedium)
                    .foregroundStyle(.theme.text.default)
                    .skeletonLoader(isLoading: redactionReasons == .placeholder)
            }
            if let label = priceDetail.label {
                Text(localized: label)
                    .textStyle(.bodyExtraSmall)
                    .foregroundStyle(.theme.text.default)
                    .skeletonLoader(isLoading: redactionReasons == .placeholder)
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

    private var roomsCount: Int {
        searchCriteria.roomsAndGuests.roomsCount
    }

    private var shouldShowTotalPrice: Bool {
        roomsCount > 1 || lengthOfStay > 1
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
    
    func priceDetail() -> (cash: Double?, currency: String?, points: Int?, label: String?) {
        var cashValue: Double?
        var currencyValue: String?
        var pointsValue: Int?
        switch convertedPayment {
        case .cash(let cash):
            let price = isIncludeTaxAndFees ? cash.totalPricePerRoomNight : cash.pricePerRoomNight
            cashValue = floor(price.amount)
            currencyValue = price.currency
        case .points(let points):
            let ratePoints = points.pointsPerStay
            pointsValue = ratePoints.points
        case .mixed(let mixed):
            let price = isIncludeTaxAndFees ? mixed.totalPricePerRoomNight : mixed.pricePerRoomNight
            cashValue = floor(price.amount)
            currencyValue = price.currency
            let ratePoints = mixed.pointsPerStay
            pointsValue = ratePoints.points
        case .none:
            break
        }
        var labelValue: String?
        if let _ = cashValue,
           let currency = currencyValue,
           let _ = pointsValue
        {
            labelValue = currency + " + " + LocalizedStringResource.pointsStay.toString()
        } else if let currency = currencyValue {
            labelValue = averageRoomNightPriceLabel(for: currency)
        } else if let _ = pointsValue {
            labelValue = LocalizedStringResource.pointsStay.toString()
        }
        return (cashValue, currencyValue, pointsValue, labelValue)
    }

    private func totalPriceDetail() -> (label: String, amount: Double, currency: String)? {
        guard shouldShowTotalPrice,
              case .cash(let cash)? = convertedPayment,
              let totalPrice = (isIncludeTaxAndFees ? cash.totalPriceForStay : cash.subtotalPlusMandatoryFeesForStay) else {
            return nil
        }

        return (totalPriceLabel, Double(Int(totalPrice.amount)), totalPrice.currency)
    }

    private func averageRoomNightPriceLabel(for currency: String) -> String {
        if roomsCount > 1 {
            return LocalizedStringResource.pricePerRoomNight(currency).toString()
        }

        return LocalizedStringResource.pricePerNight(currency).toString()
    }

    private var totalPriceLabel: String {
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
    }

    @ViewBuilder
    var cancellationView: some View {
        if let freeCancellationUntil = rate.freeCancellationUntil, freeCancellationUntil.startOfDay >= Date().startOfDay {
            HStack(spacing: .space.medium) {
                Image(icon: .system(type: .check))
                    .resizable()
                    .frame(width: .spaceRole.iconSmall, height: .spaceRole.iconSmall)
                    .foregroundStyle(.theme.icon.default)
                    .skeletonLoader(shimmerType: .image, isLoading: redactionReasons == .placeholder)
                Text(.freeCancellationUntilOrOn(freeCancellationUntil.formatted(Date.FormatStyle(date: .abbreviated, time: .omitted, timeZone: .gmt))))
                    .textStyle(.bodyExtraSmall)
                    .foregroundStyle(.theme.text.alternate)
            }
        }
    }
}
