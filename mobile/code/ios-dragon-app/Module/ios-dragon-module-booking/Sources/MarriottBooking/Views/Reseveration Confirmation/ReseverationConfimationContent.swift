//
//  ReseverationConfimationContent.swift
//  MarriottBooking
//
//  Created by Nobel on 2025/7/8.
//

import SwiftUI
import CommonUI
import CommonData
import Common
import MBoxes

struct ReseverationConfirmationContent: View {
    @Environment(DataStore.self) var dataStore
    @Environment(BookingState.self) var state
    @Environment(\.snackbar) var snackbar
    @Environment(\.navControl) var navigation
    @State private var webURL: URL?

    @State var roomUpgrades: [RoomUpgrade] = []
    // wishlist favorite
    @State private var showWishlistModal: Bool = false
    @State private var isInWishlist: Bool = false
    @State private var isCheckingWishlist: Bool = false
    @State private var showAddToCalendarView: Bool = false
    @State private var cobrandModel: CobrandModel?
    @State private var awards: Awards?
    @State private var showAwardActionSheet: Bool = false
    @State private var confirmationPayment: PaymentMethodInfo?
    @State private var tracker = Tracker()
    
    private var ekHelper: EKHelper = EKHelper()
    
    let searchCriteria: SearchCriteria
    
    init(searchCriteria: SearchCriteria) {
        self.searchCriteria = searchCriteria
    }

    private func handleWishlistToggle() {
        showWishlistModal.toggle()
    }

    private func cancelAwardRequest() async {
        guard let confirmationNumber = dataStore.order?.items?.first?.confirmationId else { return }
        do {
            try await dataStore.configuration?.delegate.cancelAwardRequest(for: confirmationNumber)
            awards = try await dataStore.configuration?.delegate.fetchAwards(for: confirmationNumber, force: true)
            snackbar.show(message: String(localized: Localizable.cancelSuccessMessage))
        } catch {
            snackbar.show(message: String(localized: Localizable.cancelErrorMessage))
        }
    }
    
    var favoriteIcon: Icon {
        isInWishlist ? .system(type: .heart_filled) : .system(type: .heart_outline)
    }

    var nuaDisplayState: NUADisplayState {
        guard let awards else { return .hidden }
        let numberOfRooms = searchCriteria.roomsAndGuests.roomsCount
        guard numberOfRooms == 1 else { return .hidden }

        if awards.hasActiveRequest {
            return .pending
        }

        return awards.canRequestAwardUpgrades(numberOfRooms: numberOfRooms) ? .eligible : .hidden
    }

    var body: some View {
        VStack(alignment: .leading, spacing: .space.xLarge) {
            VStack(spacing: .space.demiXLarge) {
                stayInfoView
//                upsellView  // CNAPP-3301 hide upsell entrance
                quickActionView
                HorizontalDivider()
                RateSummaryView(searchCriteria: searchCriteria)
                HorizontalDivider()
                if nuaDisplayState != .hidden {
                    roomUpgradeView
                    HorizontalDivider()
                }
                policyView
                
                if let cobrandModel {
                    cobrandView(cobrandModel)
                        .transition(.opacity)
                }
                paymentView
                HorizontalDivider()
                // commented for CNAPP-3502
                //bookAnotherRoomView
            }
            .padding(.spaceRole.appMargin)
            .background(.theme.background.content)
        }
        .background(.theme.background.base)
        .task {
            Task {
                guard let propertyId = state.currentProperty?.id else { return }
                try await dataStore.additionalPropertyInformation(propertyId: propertyId, categories: [.policies])
            }
        }
        .task {
            do {
                guard let orderId = dataStore.order?.id, let propertyId = state.currentProperty?.id else { return }
                roomUpgrades = try await dataStore.fetchRoomUpgrade(confirmationId: orderId)
            } catch {
                print(error)
            }
        }
        .task {
            var params: [MBoxes.Mbox.Parameter : String] = [:]
            if let propertyCode = state.currentProperty?.id, !propertyCode.isEmpty {
                params[.propertycode] = propertyCode
            }
            if let currencyCode = state.currentProperty?.currency, !currencyCode.isEmpty {
                params[.currencyCode] = currencyCode
            }
            
            guard cobrandModel == nil, let model = try? await dataStore.configuration?.delegate.cobrand(
                Mbox.Name.CNAPP_ResConfCreditCard,
                mboxParameters: params,
                prequalFilter: CobrandModel.PrequalFilter.nonrespath
            ) else { return }
            withAnimation {
                cobrandModel = model
            }
        }
        .task {
            if confirmationPayment == nil {
                confirmationPayment = state.payment
            }
        }
        .task {
            guard let confirmationNumber = dataStore.order?.items?.first?.confirmationId else { return }
            awards = try? await dataStore.configuration?.delegate.fetchAwards(for: confirmationNumber, force: true)
        }
        .wishlistFavorite(showWishlistModal: $showWishlistModal,
                          isInWishlist: $isInWishlist,
                          isCheckingWishlist: $isCheckingWishlist,
                          propertyId: state.currentProperty?.id ?? "")
        .sheet(isPresented: $showAddToCalendarView) {
            if let calendarItem = calendarItem {
                ekHelper.eventEditView(item: calendarItem) { completed in
                    if completed {
                        snackbar.show(message: LocalizedStringResource.successfullyAddedToCalendar.toString())
                    }
                }
            }
        }
        .confirmationDialog(
            "",
            isPresented: $showAwardActionSheet,
            titleVisibility: .visible
        ) {
            Button(Localizable.modifyAwardRequest) {
                if let confirmationNumber = dataStore.order?.items?.first?.confirmationId {
                    navigation.push(Destination.awards(confirmationNumber: confirmationNumber, propertyId: state.currentProperty?.id))
                }
            }
            Button(Localizable.cancelAwardRequest, role: .destructive) {
                Task { await cancelAwardRequest() }
            }
            Button(.cancel, role: .cancel) { }
        }
        .sheet(item: $webURL) { url in
            WrappedWebView(url: url)
        }
        .environment(\.tracker, tracker)
        .onAppear {
            tracker.enterPage("booking_success_page", channel: .um)
            tracker.track(event: "booking_success_page", channel: .um, attributes: [
                "booking_number": "\(searchCriteria.roomsAndGuests.roomsCount)",
                "booking_amount": dataStore.cart?.totalAmount.totalCash,
                "currency_code": searchCriteria.currency,
                "confirmation_code": dataStore.order?.items?.first?.confirmationId,
                "property_country": state.currentProperty?.contact?.country,
                "property_city": state.currentProperty?.contact?.city,
                "property_name": state.currentProperty?.name,
                "property_code": state.currentProperty?.id,
            ])
        }
        .onDisappear {
            tracker.exitPage("booking_success_page", channel: .um)
        }
    }
    
    var stayInfoView: some View {
        VStack(alignment: .leading, spacing: .space.large) {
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
            
            VStack(alignment: .leading, spacing: .space.small) {
                Group {
                    Text(state.currentRoom?.displayedDescription ?? "")
                        .textStyle(.subtitleMedium)
                        .foregroundStyle(.theme.text.default)
                        .fixedSize(horizontal: false, vertical: true)
                    if let searchProductOptions = searchCriteria.toSearchProductOptions() {
                        Text(.roomForGuest(searchProductOptions.quantity, searchProductOptions.numberInParty))
                    }
                }
                .textStyle(.bodySmall)
                .foregroundStyle(.theme.text.alternate)
                .frame(maxWidth: .infinity, alignment: .leading)
                .trackInteractionAnalytics(for: .onTap) {
                    BookingAnalytics.ReservationConfirmation.roomDetailsCTA
                }
            }
            
            if let order = dataStore.order,
               let item = order.items?.first,
               let confirmationNumber = item.confirmationId {
                Text(.confirmationNumber(confirmationNumber))
                    .textStyle(.bodySmall)
                    .foregroundStyle(.theme.text.default)
                    .frame(maxWidth: .infinity, alignment: .leading)
            }
        }
    }

    @ViewBuilder var upsellView: some View {
        if !roomUpgrades.isEmpty {
            VStack(alignment: .leading, spacing: .space.large) {
                Text(.upgradeYourStay)
                    .textStyle(.subtitleLarge)
                    .foregroundStyle(.theme.text.default)
                ScrollView(.horizontal, showsIndicators: false) {
                    HStack(spacing: .space.medium) {
                        ForEach(roomUpgrades, id: \.self) { roomUpgrade in
                            RoomUpgradeView(roomUpgrade: roomUpgrade, viewRateAction: {
                                
                            })
                            .containerRelativeFrame(.horizontal)
                            .aspectRatio(1, contentMode: .fit)
                            .trackInteractionAnalytics(for: .onTap) {
                                BookingAnalytics.ReservationConfirmation.applyUpgradeAwardCTA
                            }
                        }
                    }
                    .scrollTargetLayout()
                }
                .scrollTargetBehavior(.paging)
                .scrollClipDisabled()
                HorizontalDivider()
            }
        }
    }

    var quickActionView: some View {
        HStack(spacing: .space.medium) {
            Group {
                QuickActionCardButton(
                    title: LocalizedStringResource.saveHotel.toString(),
                    icon: favoriteIcon
                ) {
                    self.handleWishlistToggle()
                }
                QuickActionCardButton(
                    title: LocalizedStringResource.addToCalendar.toString(),
                    icon: .system(type: .add_to_calendar)
                ) {
                    Task {
                        try? await ekHelper.requestCalenderAccess()
                        showAddToCalendarView.toggle()
                    }
                }
            }
            .trackInteractionAnalytics(for: .onTap) {
                BookingAnalytics.ReservationConfirmation.dynamicBannerCTA
            }
        }
    }
    
    @ViewBuilder
    var roomUpgradeView: some View {
        switch nuaDisplayState {
        case .eligible:
            BookingMessageInLine(
                leadingIcon: .loyalty(type: .elite_status),
                title: .youHaveMetTheUpgradeRequirements,
                message: .snaEligibleDescription,
                actionText: .applyForRoomUpgradeBonus) {
                if let confirmationNumber = dataStore.order?.items?.first?.confirmationId {
                    navigation.push(Destination.awards(confirmationNumber: confirmationNumber, propertyId: state.currentProperty?.id))
                }
            }
        case .pending:
            BookingMessageInLine(
                leadingIcon: .loyalty(type: .elite_status),
                title: .nuaPendingTitle,
                message: .nuaPendingMessage,
                actionText: .nuaPendingButton) {
                if let checkInDate = searchCriteria.checkInDate,
                   Awards.isPastAwardRequestDeadline(
                       arrivalDate: checkInDate,
                       propertyTimeZone: state.currentProperty?.timezone ?? .current
                   ) {
                    snackbar.show(
                        message: String(localized: Localizable.pastDeadlineMessage),
                        style: .error,
                        actions: [.dismiss]
                    )
                } else {
                    showAwardActionSheet = true
                }
            }
        case .hidden:
            EmptyView()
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
            BookingAnalytics.ReservationConfirmation.cardOfferCTA
        }
    }

    @MainActor
    var calendarItem: EKHelper.ReservationCalenderItem? {
        guard let currentProperty = state.currentProperty,
              let startDate = searchCriteria.checkInDate,
              let endDate = searchCriteria.checkOutDate else { return nil }
        return .init(
            title: LocalizedStringResource.reservationFor(currentProperty.name).toString(),
            location: state.currentProperty?.contact?.address ?? "",
            startDate: startDate,
            endDate: endDate)
    }

    var paymentView: some View {
        ListBillingInformation(type: .paymentInformation(confirmationPayment, showExpirationDate: false))
    }

    var bookAnotherRoomView: some View {
        HStack {
            Text(.bookAnotherRoom)
                .textStyle(.subtitleMedium)
                .foregroundStyle(.theme.text.default)
            Spacer()
            TertiaryButton(.bookingText, type: .rightIcon(icon: .system(type: .arrow_right))) {
                state.reset()
                dataStore.resetStore()
                navigation.popToRoot()
            }
            .foregroundStyle(.brand.textLink)
        }
    }
}

extension RoomsAndGuestsData {
    var guestCount: Int {
        adultsCount + childrenCount
    }
}

#Preview {
    @Previewable @State var state = BookingState()
    @Previewable @State var dataStore = DataStore.mockStore()

    ReseverationConfirmationContent(searchCriteria: SearchCriteria())
        .previewLocale()
        .previewFontLoading()
        .environment(state)
        .environment(dataStore)
}

// MARK: - Localizable

extension ReseverationConfirmationContent {
    struct Localizable {

        // Action sheet buttons
        static var modifyAwardRequest: LocalizedStringResource {
            .init(
                "modify_award_request",
                defaultValue: "修改申请",
                table: "ReservationConfirmation",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Modify award request button in action sheet"
            )
        }

        static var cancelAwardRequest: LocalizedStringResource {
            .init(
                "cancel_award_request",
                defaultValue: "取消申请",
                table: "ReservationConfirmation",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Cancel award request button in action sheet"
            )
        }

        static var cancelSuccessMessage: LocalizedStringResource {
            .init(
                "cancel_success_message",
                defaultValue: "取消成功",
                table: "ReservationConfirmation",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Success message after canceling award request"
            )
        }

        static var cancelErrorMessage: LocalizedStringResource {
            .init(
                "cancel_error_message",
                defaultValue: "取消失败，请稍后重试",
                table: "ReservationConfirmation",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Error message when canceling award request fails"
            )
        }

        static var pastDeadlineMessage: LocalizedStringResource {
            .init(
                "past_deadline_message",
                defaultValue: "正在处理您的房晚升级奖励，暂时无法修改或取消。请稍后重试。",
                table: "ReservationConfirmation",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Message when past NUA deadline"
            )
        }
    }
}
