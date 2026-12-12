//
//  ReviewReservationContent.swift
//  MarriottBooking
//
//  Created by Nobel on 2025/7/8.
//

import SwiftUI
import CommonUI
import CommonData
import UXL
import Common
import MBoxes

struct ReviewReservationContent: View {
    @Environment(DataStore.self) var dataStore
    @Environment(BookingState.self) var state
    @Environment(\.colorTheme) var colorTheme
    @Environment(\.navControl) var navigation
    @Environment(\.authEnvironment) var authEnvironment
    @State private var webURL: URL?
    @State var isShowRoomDetailModal = false
    @State var cobrandModel: CobrandModel?

    @Binding var showMissingConsentError: Bool
    let isCoreConsentHighlighted: Bool
    let searchCriteria: SearchCriteria
    var isModifyingOrder: Bool {
        state.modifyReservationParams != nil
    }
    
    var body: some View {
        VStack(spacing: 0) {
            VStack(spacing: .space.demiXLarge) {
                
                if state.modifyReservationParams != nil {
                    bookInfomationView
                    originalBookingInfoView
                } else {
                    if let checkinDate = searchCriteria.checkInDate,
                       let checkoutDate = searchCriteria.checkOutDate,
                       let checkinTime = state.currentProperty?.additionalInformation.policyInformation?.checkInTime,
                       let checkoutTime = state.currentProperty?.additionalInformation.policyInformation?.checkOutTime {
                        StaySummaryView(checkinTime: checkinTime,
                                        checkoutTime: checkoutTime,
                                        checkinDate: checkinDate,
                                        checkoutDate: checkoutDate
                        )
                    }

                    bookInfomationView
                }
                hotelMessageView
                
                if let cobrandModel {
                    cobrandView(cobrandModel)
                        .transition(.opacity)
                }

                if let currentRate = state.currentRate,
                   currentRate.isRedemptionRate {
                    LoyaltyInfoView(searchCriteria: searchCriteria)
                }

                HorizontalDivider()
                
                RateSummaryView(searchCriteria: searchCriteria)
                HorizontalDivider()
                
                if let propertyTransportations = dataStore.propertyTransportations,
                   let propertyPolicies = state.currentProperty?.additionalInformation.policyInformation {
                    AdditionalChargesView(
                        transportationCharges: propertyTransportations.additionalCharges,
                        petPolicy: propertyPolicies,
                        isOTA: state.isOnlineTravelAgent
                    )
                    HorizontalDivider()
                }
                
                paymentView
                HorizontalDivider()
                
                guestInfoView
                HorizontalDivider()

                if let addOns = dataStore.cart?.roomAddOns {
                    let transformedAddOns = dataStore.getTransformedRoomAddOns(
                        searchCriteria: searchCriteria,
                        property: state.currentProperty
                    )

                    RoomPreferencesSection(
                        addOns: transformedAddOns,
                        numberOfRooms: searchCriteria.roomsAndGuests.roomsCount,
                        searchCriteria: searchCriteria
                    )
                    HorizontalDivider()
                }

                policyView
                HorizontalDivider()

                if let property = state.currentProperty {
                    PlanYourStaySection(property: property)
                }
            }
            .padding(.space.xLarge)
            .background(.theme.background.content)
            consentView
        }
        .background(.theme.background.base)
        .task {
            if let roomId = state.currentRate?.id {
                do {
                    guard let propertyId = state.currentProperty?.id else { return }
                    let terms = try await dataStore.fetchRoomTerms(roomId: roomId)
                    state.currentRoom?.terms = terms
                } catch {
                    
                }
            }
        }
        .task {
            if let propertyId = state.currentProperty?.id {
                do {
                    try await dataStore.fetchTransportation()
                } catch {
                    
                }
            }
        }
        .task {
            if let propertyId = state.currentProperty?.id {
                do {
                    try await dataStore.additionalPropertyInformation(propertyId: propertyId, categories: [.policies, .messages, .facilities])
                } catch {
                    
                }
            }
        }
        .task {
            do {
                try await dataStore.fetchDefaultPaymentMethod(state: state)
            } catch {
                
            }
        }
        .task {
            guard cobrandModel == nil else { return }
            var params: [MBoxes.Mbox.Parameter : String] = [:]
            if let propertyCode = state.currentProperty?.id, !propertyCode.isEmpty {
                params[.propertycode] = propertyCode
            }
            if let currencyCode = state.currentProperty?.currency, !currencyCode.isEmpty {
                params[.currencyCode] = currencyCode
            }
            cobrandModel = try? await dataStore.configuration?.delegate.cobrand(Mbox.Name.CNAPP_ReviewResCreditCard, mboxParameters: params, prequalFilter: CobrandModel.PrequalFilter.respath)
        }
        .trackViewAnalytics(for: .onAppear) {
            BookingAnalytics.ReviewReservation.screenViewed
        }
        .sheet(item: $webURL) { url in
            WrappedWebView(url: url)
        }
    }
    
    var bookInfomationView: some View {
        VStack(alignment: .leading, spacing: .space.large) {
            VStack(alignment: .leading, spacing: .space.small) {
                HStack(alignment: .top, spacing: .space.large) {
                    if let name = state.currentRoom?.name {
                        Text(name)
                            .textStyle(.subtitleMedium)
                            .foregroundStyle(.theme.text.default)
                            .frame(maxWidth: .infinity, alignment: .leading)
                    }
                    
                    if isModifyingOrder {
                        Spacer()
                    } else {
                        Image(icon: .system(type: .arrow_right))
                            .foregroundStyle(.theme.text.default)
                    }
                }
                
                if isModifyingOrder {
                    if let startDate = searchCriteria.checkInDate,
                       let endDate = searchCriteria.checkOutDate {
                        Text(localizedDateRangeString(startDate: startDate, endDate: endDate))
                            .textStyle(.bodySmall)
                            .foregroundStyle(.theme.text.default)

                    }
                    if let desc = state.currentRoom?.description {
                        Text(desc)
                            .textStyle(.bodySmall)
                            .foregroundStyle(.theme.text.default)
                    }
                }
                if let searchProductOptions = searchCriteria.toSearchProductOptions(),
                   let cart = dataStore.cart {
                    Text(.roomForGuest(cart.numOfItems, searchProductOptions.numberInParty))
                }
            }
            .textStyle(.bodySmall)
            .foregroundStyle(isModifyingOrder ? .theme.text.default : .theme.text.alternate)
            .contentShape(.rect)
            .onTapGesture {
                isShowRoomDetailModal.toggle()
            }
            .sheet(isPresented: $isShowRoomDetailModal) {
                if let room = state.currentRoom {
                    RoomDetailView(room: room)
                }
            }
            .trackInteractionAnalytics(for: .onTap) {
                BookingAnalytics.ReviewReservation.roomDetailsCTA
            }

            if let date = state.currentRate?.freeCancellationUntil {
                Text(.freeCancellationUntilOrOn(date.formatted(Date.FormatStyle(date: .abbreviated, time: .omitted, timeZone: .gmt))))
                    .textStyle(.bodySmall)
                    .foregroundStyle(.theme.text.default)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .padding(.horizontal, .space.large)
                    .padding(.vertical, .space.demiLarge)
                    .background {
                        RoundedRectangle(cornerRadius: .borderRadius.medium)
                            .fill(.theme.background.base)
                    }
            }
        }
    }
    
    var originalBookingInfoView: some View {
        VStack(alignment: .leading, spacing: .space.small) {
            if let modifyParams = state.modifyReservationParams,
               let startDate = modifyParams.originalTripInfo.checkInDate,
               let endDate = modifyParams.originalTripInfo.checkOutDate {
                Text(.originalBooking)
                    .textStyle(.subtitleMedium)
                Text(modifyParams.roomName)
                    .frame(maxWidth: .infinity, alignment: .leading)
                Text(localizedDateRangeString(startDate: startDate, endDate: endDate))
                if !modifyParams.roomDesc.isEmpty {
                    Text(modifyParams.roomDesc)
                }
                
                if let searchProductOptions = modifyParams.originalTripInfo.toSearchProductOptions() {
                    Text(.roomForGuest(searchProductOptions.quantity, searchProductOptions.numberInParty))
                }
            }
        }
        .textStyle(.bodySmall)
        .foregroundStyle(.theme.text.alternate)
    }
    
    func localizedDateString(from date: Date) -> String {
        let formatter = DateFormatter()
        formatter.locale = Locale.current
        formatter.setLocalizedDateFormatFromTemplate("MMMd")

        return formatter.string(from: date)
    }
    
    func nights(from start: Date, to end: Date) -> Int {
        Calendar.current.dateComponents([.day], from: start, to: end).day ?? 0
    }
    
    func localizedDateRangeString(
        startDate: Date,
        endDate: Date
    ) -> String {

        let start = localizedDateString(from: startDate)
        let end = localizedDateString(from: endDate)
        let nightCount = nights(from: startDate, to: endDate)
        
        return LocalizedStringResource.dateRangeNights(start, end, nightCount).toString()
    }
    
    @ViewBuilder
    var hotelMessageView: some View {
        if let hotelMessageText, !hotelMessageText.isEmpty {
            VStack(alignment: .leading, spacing: .space.small) {
                Group {
                    Text(.hotelMessages)
                        .textStyle(.overline)
                        .foregroundStyle(.theme.text.alternate)
                    Text(hotelMessageText)
                        .textStyle(.bodySmall)
                        .foregroundStyle(.theme.text.default)
                }
                .frame(maxWidth: .infinity, alignment: .leading)
            }
        }
    }
    
    @ViewBuilder
    func cobrandView(_ cobrand: CobrandModel) -> some View {
        CreditCardLargeView(
            imageURL: cobrand.imageURL,
            headlineTitle: cobrand.headlineText ?? "",
            caption: cobrand.bodyText,
            actionText: cobrand.callToActionText,
            action: {
                if let destination = cobrand.destinationURL.flatMap(URL.init(string:)) {
                    if destination.isWebURL {
                        webURL = destination
                    } else {
                        UIApplication.shared.open(destination)
                    }
                }
            }
        )
        .trackInteractionAnalytics(for: .onTap) {
            BookingAnalytics.ReviewReservation.cardOfferCTA
        }
    }

    var paymentView: some View {
        VStack(alignment: .leading, spacing: .space.large) {
            HStack(spacing: .space.large) {
                Text(.paymentMethod)
                    .textStyle(.subtitleLarge)
                    .foregroundStyle(.theme.text.default)
                    .frame(maxWidth: .infinity, alignment: .leading)
                Spacer()
                Image(icon: .system(type: .arrow_right))
                    .resizable()
                    .frame(width: 24, height: 24)
                    .foregroundStyle(.theme.icon.default)
            }
            
            if let payment = state.payment {
                PaymentCardInfoScreen(paymentInfo: payment)
                if !state.isCurrentPaymentAccepted {
                    HStack(spacing: .space.medium) {
                        Image(icon: Icon.system(type: .information))
                            .resizable()
                            .frame(width: 16, height: 16)
                            .padding(.leading, 48)
                        Text(.unsupportedCreditCardMessage)
                            .textStyle(.bodySmall)
                        Spacer()
                    }
                    .foregroundStyle(.theme.text.error)
                }
            } else {
                Text(.pleaseAddACard)
                    .textStyle(.bodySmall)
                    .fixedSize(horizontal: false, vertical: true)
                    .foregroundStyle(.theme.text.error)
            }
        }
        .id("paymentView")
        .contentShape(Rectangle())
        .onTapGesture {
            let propertyId = dataStore.propertyId
            guard !propertyId.isEmpty else { return }
            if dataStore.guestCustomerId != nil {
                if let payment = state.payment {
                    navigation.push(Destination.selectPaymentMethod)
                } else {
                    navigation.push(
                        Destination.addPaymentMethod(propertyId: propertyId, payment: state.payment)
                    )
                }
            } else {
                navigation.push(
                    Destination.addPaymentMethod(propertyId: propertyId, payment: nil)
                )
            }
        }
    }
    
    var guestInfoView: some View {
        VStack(alignment: .leading, spacing: .space.large) {
            HStack(spacing: .space.large) {
                Text(.guestInformation)
                    .textStyle(.subtitleLarge)
                    .foregroundStyle(.theme.text.default)
                    .frame(maxWidth: .infinity, alignment: .leading)
                Spacer()
                Image(icon: .system(type: .arrow_right))
                    .resizable()
                    .frame(width: 24, height: 24)
                    .foregroundStyle(.theme.icon.default)
            }
            let effectiveProfile = state.effectiveGuestProfile
            if effectiveProfile.isEmpty {
                Text(.pleaseAddAGuest)
                    .textStyle(.bodySmall)
                    .fixedSize(horizontal: false, vertical: true)
                    .foregroundStyle(.theme.text.error)
            } else {
                VStack(alignment: .leading, spacing: .space.small) {
                    HStack(spacing: .space.large) {
                        Text("\(effectiveProfile.familyName) \(effectiveProfile.givenName)")
                            .textStyle(.labelSmall)
                            .foregroundStyle(.theme.text.default)
                        if let memberNo = effectiveProfile.memberNo {
                            Text("#\(memberNo)")
                                .textStyle(.labelSmall)
                                .foregroundStyle(.theme.text.default)
                        }
                    }
                    // PhoneInput stores CN national digits; "+" numbers still parse internationally.
                    PhoneNumberText(effectiveProfile.phoneNumber, countryCode: "CN")
                        .textStyle(.bodySmall)
                        .foregroundStyle(.theme.text.default)
                        .tint(Color.theme.text.default)
                        .allowsHitTesting(false)
                    Text(verbatim: effectiveProfile.email)
                        .textStyle(.bodySmall)
                        .foregroundStyle(.theme.text.default)
                }
            }
        }
        .id("guestInfoView")
        .contentShape(Rectangle())
        .onTapGesture {
            guard let cart = dataStore.cart else { return }
            // Initialize tempGuestProfile before entering edit view
            state.initializeTempGuestProfileIfNeeded()
            navigation.push(
                Destination.editGuestInformation(guestProfile: state.effectiveGuestProfile, commerceCart: cart)
            )
        }
        .trackInteractionAnalytics(for: .onTap) {
            BookingAnalytics.ReviewReservation.editGuestInfoCTA
        }
    }

    var policyView: some View {
        VStack(alignment: .leading, spacing: .space.large) {
            Text(.cancellationAndModificationPolicy)
                .textStyle(.subtitleLarge)
                .foregroundStyle(.theme.text.default)
                .frame(maxWidth: .infinity, alignment: .leading)
            VStack(alignment: .leading, spacing: .space.small) {
                Text(.modifyYourBooking)
                    .textStyle(.subtitleSmall)
                    .foregroundStyle(.theme.text.default)
                Text(.changingYourStayDatesOrDurationMayResultInAChangeInRoomRates)
                    .textStyle(.bodySmall)
                    .foregroundStyle(.theme.text.default)
            }
            VStack(alignment: .leading, spacing: .space.small) {
                Text(.cancellationPolicy)
                    .textStyle(.subtitleSmall)
                    .foregroundStyle(.theme.text.default)
                if let terms = state.currentRoom?.terms,
                   let description = terms.cancellationPolicyTailDescription {
                    Text(description)
                        .textStyle(.bodySmall)
                        .foregroundStyle(.theme.text.default)
                }
            }
        }
    }

    @ViewBuilder
    var consentView: some View {
        if !dataStore.isCoreRequiredConsentAgreed {
            ConsentView(
                showMissingConsentError: $showMissingConsentError,
                isHighlighted: isCoreConsentHighlighted
            )
        }
    }
}

struct RateSummaryView: View {
    @Environment(DataStore.self) private var dataStore
    @Environment(BookingState.self) private var bookingState
    @State private var isExpanded = false
    @State private var isPresentRateDetail = false
    var propertyTransportations: [PropertyTransportation]? = nil
    
    let searchCriteria: SearchCriteria

    var body: some View {
        VStack(alignment: .leading, spacing: .space.large) {
            if let cart = dataStore.cart {
                headerView
                Group {
                    if isExpanded {
                        makePriceView(commerceCart: cart)
                    }
                    makeTotalPriceView(commerceCart: cart)
                    messageView
                }
            } else {
                skeletonView
            }
        }
    }
    
    private var skeletonView: some View {
        VStack(spacing: .space.demiLarge) {
            SkeletonText(length: .eigth)
            SkeletonText(length: .half)
            SkeletonText(length: .half)
        }
    }

    private func makeTotalPriceView(commerceCart: CommerceCart) -> some View {
        VStack(spacing: .space.demiLarge) {
            if commerceCart.numOfItems > 0, let totalAmountPerRoom = commerceCart.totalPerRoom?.displayedAmount() {
                SideBySideText(
                    text1: LocalizedStringResource.totalPricePerRoom.toString() + " × \(commerceCart.numOfItems)",
                    text2: totalAmountPerRoom,
                    textSize: .small,
                    color: .alternate
                )
            }

            if let pointsBeforeDiscount = commerceCart.pointsBeforeDiscount {
                SideBySideText(
                    text2: pointsBeforeDiscount.toDisplayedText(),
                    textSize: .xsmall,
                    color: .alternate,
                    strikeThroughText2: true
                )
            }

            HStack {
                Text(.total)
                Spacer()
                switch commerceCart.totalAmount {
                case .cash, .points:
                    Text(commerceCart.totalAmount.displayedAmount(withCurrencySymbol: true) ?? "")
                case .mixed:
                    VStack(alignment: .trailing) {
                        Text(
                            commerceCart.totalAmount.displayedCashOfMixedRate ?? ""
                        )
                        Text("+ \(commerceCart.totalAmount.displayedPointsOfMixedRate ?? "")")
                    }
                }
            }
            .foregroundStyle(.theme.text.default)
            .textStyle(.subtitleMedium)
        }
    }

    var headerView: some View {
        VStack(alignment: .leading, spacing: .space.large) {
            VStack(alignment: .leading, spacing: .space.large) {
                Group {
                    Text(.costSummary)
                        .textCase(.uppercase)
                        .textStyle(.overline)
                        .foregroundStyle(.theme.text.alternate)
                    HStack(spacing: .space.small) {
                        Button {
                            isPresentRateDetail = true
                        } label: {
                            Text("\(bookingState.currentRate?.name ?? "") ⓘ")
                                .textStyle(.subtitleSmall)
                                .foregroundStyle(.theme.text.default)
                                .frame(maxWidth: .infinity, alignment: .leading)
                        }
                        .trackInteractionAnalytics(for: .onTap) {
                            BookingAnalytics.ReviewReservation.rateDetailsCTA
                        }
                        
                        Button {
                            withAnimation {
                                isExpanded.toggle()
                            }
                        } label: {
                            HStack(spacing: 0) {
                                Text(.details)
                                    .textStyle(.buttonSmall)
                                Image(icon: .system(type: .arrow_up))
                                    .frame(width: 16, height: 16)
                                    .rotationEffect(.degrees(isExpanded ? 0 : 180))
                            }
                            .foregroundStyle(.brand.textLink)
                        }
                        .trackInteractionAnalytics(for: .onTap) {
                            BookingAnalytics.ReviewReservation.expandRatesCTA
                        }
                    }
                }
                .frame(maxWidth: .infinity, alignment: .leading)
            }
        }
        .sheet(isPresented: $isPresentRateDetail) {
            if let room = bookingState.currentRoom, let rate = bookingState.currentRate {
                RateDetailView(
                    room: room,
                    rate: rate,
                    shouldDisplayFooter: false,
                    isIncludeTaxAndFees: false, // isIncludeTaxAndFees is not important, as footer view of rate detail won't be displayed in this reservation screen
                    searchCriteria: searchCriteria,
                    selectAction: { },
                )
                .presentationCornerRadius(.borderRadius.xLarge)
            }
        }
    }

    private func makePriceView(commerceCart: CommerceCart) -> some View {
        let numOfItemsWithMultiplicationSign: String = " x " + String(commerceCart.numOfItems)
        return VStack(alignment: .leading, spacing: .space.demiLarge) {
            ForEach(commerceCart.rateDetailsPerItem.indices, id: \.self) {
                let rateDetail = commerceCart.rateDetailsPerItem[$0]
                VStack(spacing: .space.small) {
                    SideBySideText(
                        text1: rateDetail.startDate?.toRateDate(),
                        text2: rateDetail.displayedNightlyAmount(numOfItems: commerceCart.numOfItems),
                        textSize: .small,
                        color: .standard,
                        strikeThroughText2: rateDetail.isFNA || rateDetail.fifthNightFreeOriginalPoints != nil
                    )
                    if rateDetail.isFNA,
                       let discount = rateDetail.discount,
                       let pointsToPay = rateDetail.fnaTopOffPoints
                    {
                        SideBySideText(
                            text1: LocalizedStringResource.ReviewReservation.freeNightAwardRateTitle.toString(),
                            text2: "-\(discount.toDisplayedText())",
                            textSize: .xsmall,
                            color: .alternate,
                        )
                        SideBySideText(
                            text1: LocalizedStringResource.ReviewReservation.freeNightAwardTopoffTitle.toString(),
                            text2: pointsToPay.toDisplayedText(),
                            textSize: .xsmall,
                            color: .alternate,
                        )
                    } else if rateDetail.isFifthNightFree,
                              let discount = rateDetail.fifthNightFreeOriginalPoints
                    {
                        SideBySideText(
                            text1: LocalizedStringResource.ReviewReservation.fifthNightFreeRateTitle.toString(),
                            text2: "-\(discount.toDisplayedText())",
                            textSize: .xsmall,
                            color: .alternate,
                        )
                    }
                }
            }

            ForEach(commerceCart.feeDetailsPerItem.indices, id: \.self) {
                let feeDetail = commerceCart.feeDetailsPerItem[$0]
                SideBySideText(
                    text1: feeDetail.description ?? "",
                    text2: feeDetail.amount.toDisplayedText()
                        .appendOnCondition(
                            str: numOfItemsWithMultiplicationSign,
                            condition: commerceCart.numOfItems > 1
                        ),
                    textSize: .small,
                    color: .standard
                )
            }
            
            SideBySideText(
                text1: LocalizedStringResource.estimatedTaxes.toString(),
                text2: estimatedTaxesValue(for: commerceCart.taxes),
                textSize: .small,
                color: .standard
            )
            HorizontalDivider()
        }
        
        func estimatedTaxesValue(for taxes: RatePrice?) -> String {
            var estimatedTaxesValue = LocalizedStringResource.included.toString()
            if let taxes, taxes.amount > 0 {
                estimatedTaxesValue = taxes.toDisplayedText()
            }
            return estimatedTaxesValue
        }
    }

    @ViewBuilder
    var messageView: some View {
        if let propertyTransportations {
            VStack(alignment: .leading, spacing: .space.medium) {
                Group {
                    LocalizedStringResource.additionalCharges.toString()
                        .textStyle(.overline)
                        .foregroundStyle(.theme.text.alternate)
                    Text(verbatim: propertyTransportations.parkingFee)
                        .textStyle(.bodySmall)
                        .foregroundStyle(.theme.text.default)
                }
                .frame(maxWidth: .infinity, alignment: .leading)
            }
            .padding(.space.large)
            .background {
                RoundedRectangle(cornerRadius: .borderRadius.cardDefault)
                    .fill(.theme.background.card)
                    .stroke(.theme.border.default, lineWidth: 1)
            }
        }
    }
}

extension ReviewReservationContent {
    var hotelMessageText: String? {
        return state.currentProperty?.additionalInformation.messages
            .filter { item in
                item.categoryTypes.lazy
                    .map(\.code)
                    .map { $0.lowercased() }
                    .contains("alerts")
            }
            .compactMap(\.text)
            .joined(separator: "\n\n")
    }
}

extension String {
    private static let inputFormatter: DateFormatter = {
        let formatter = DateFormatter()
        formatter.dateFormat = "yyyy-MM-dd"
        return formatter
    }()

    private static let outputFormatter: DateFormatter = {
        let formatter = DateFormatter()
        formatter.dateFormat = "M月d日，EEEE"
        return formatter
    }()

    func toRateDate() -> String? {
        guard let date = Self.inputFormatter.date(from: self) else {
            return nil
        }
        return Self.outputFormatter.string(from: date)
    }
}

#Preview {
    @Previewable @State var state = BookingState()
    @Previewable @State var dataStore = DataStore.mockStore()
    
    let rate: Rate = .init(
        id: "",
        name: "灵活退改",
        description: "",
        payment: nil,
        freeCancellationUntil: nil,
        category: "",
        clusterCode: "",
        ratePlanCode: nil,
        isMememberOnly: false
    )

    ScrollViewReader { proxy in
        ScrollView {
            ReviewReservationContent(showMissingConsentError: .constant(true), isCoreConsentHighlighted: false, searchCriteria: SearchCriteria())
        }
    }
    .previewLocale()
    .previewFontLoading()
    .environment(state)
    .environment(dataStore)
    .task {
        state.currentRate = rate
    }
}
