//
//  ReseverationConfirmationView.swift
//  MarriottBooking
//
//  Created by Nobel on 2025/6/26.
//

import SwiftUI
import CommonUI
import CommonData
import Common

struct ReserverationConfirmationView: View {
    @Environment(\.navControl) var navigation
    @Environment(\.authEnvironment) var authEnvironment
    @Environment(\.snackbar) var snackbar
    @Environment(BookingState.self) var bookingState
    @Environment(DataStore.self) var dataStore
    @Environment(\.mbopInfoEnvironment) var mbopInfoEnvironment
    @Environment(\.analytics) var aaTracker

    @State private var showGuestTripLoginSheet = false
    @State private var isAwaitingAuthenticatedTripAttach = false
    @State private var isCompletingGuestBooking = false
    @State private var didGuestTripAttachFail = false
    
    @State var tracker = Tracker()

    let searchCriteria: SearchCriteria

    var body: some View {
        CardOverlayScrollView {
            ReseverationConfimationHeroView(searchCriteria: searchCriteria) {
                navigation.pop()
            }
        } content: {
            ReseverationConfirmationContent(searchCriteria: searchCriteria)
        } stickyHeader: {
            AppBar(
                title: LocalizedStringResource.reservationConfirmed.toString(),
                isShowDivider: true
            )
        }
        .safeAreaInset(edge: .bottom) {
            footerView
        }
        .sheetAdaptable(isPresented: $showGuestTripLoginSheet) {
            GuestBookingLoginSheet(
                dismissAction: { showGuestTripLoginSheet = false },
                joinAction: startEnrollment,
                signInAction: startSignIn,
                continueAsGuestAction: completeGuestBookingWithoutLinking
            )
        }
        .task(id: isSignedIn) {
            await beginAuthenticatedTripAttachIfNeeded()
        }
        .toolbarVisibility(.hidden, for: .navigationBar)
        .onAppear {
            trackScreenViewed()
        }
    }
    
    private func trackScreenViewed() {
        let marsha = bookingState.currentProperty?.brandCode ?? ""
        guard let startDate = searchCriteria.checkInDate,
              let endDate = searchCriteria.checkOutDate else {
            return
        }
        
        let bookingLengthComponents = calendar.dateComponents([.day], from: startDate, to: endDate)
        let lengthOfStay = bookingLengthComponents.day ?? 0
        let numberOfNights = lengthOfStay > 0 ? lengthOfStay : 1
        
        var cashNights: Int
        let isCashOnly = dataStore.cart?.totalAmount.isCashOnly ?? false
        if isCashOnly {
            let freeNightCount = dataStore.cart?.itemGroups.first?.items.reduce(0) { total, item in
                total + item.rateDetails.reduce(0) { subtotal, detail in
                    subtotal + (detail.isFreeNight ? 1 : 0)
                }
            } ?? 0
            cashNights = numberOfNights - freeNightCount
        } else {
            cashNights = 0
        }
        
        let roomCount = searchCriteria.roomsAndGuests.roomsCount
        let currencyAmount = dataStore.cart?.subTotal?.amount ?? 0
        let currencyCode = bookingState.currentProperty?.currency ?? ""
        let taxesAndFees = [dataStore.cart?.taxes, dataStore.cart?.fees]
            .compacted()
            .map(\.amount)
            .reduce(0, +)
        let purchaseId = dataStore.order?.items?.first?.confirmationId ?? ""
        let isLoggedIn = dataStore.isLoggedIn
        let memberTier = dataStore.loyaltyInfo?.tierLevel
        let customerId = dataStore.guestCustomerId
        
        let data = BookingAnalytics.ReservationConfirmation.ReservationConfirmationData(marsha: marsha, lengthOfStay: lengthOfStay, cashNights: cashNights, roomCount: roomCount, currencyAmount: currencyAmount, currencyCode: currencyCode, taxesAndFees: taxesAndFees ,purchaseID: purchaseId, isLoggedIn: isLoggedIn, memberTier: memberTier, customerID: customerId)
        aaTracker.track(event: BookingAnalytics.ReservationConfirmation.screenViewed(data: data))
        trackQTReservationConfirmationScreenView()
    }
    
    var calendar: Calendar {
        var gregorian = Calendar(identifier: .gregorian)
        gregorian.locale = .current
        return gregorian
    }
    
    var footerView: some View {
        VStack(spacing: 0) {
            HorizontalDivider()
            PrimaryButton(.done, isLoading: isCompletingGuestBooking) {
                handleDoneTapped()
            }
            .padding(.horizontal, .spaceRole.appMargin)
            .padding(.vertical, .spaceRole.cardMarginDefault)
        }
        .background(.theme.background.content)
    }

    private var completedBookingContext: CompletedBookingContext? {
        guard let order = dataStore.order,
              let item = order.items?.first,
              let confirmationNumber = item.confirmationId
        else { return nil }

        return CompletedBookingContext(
            orderId: order.id,
            itemId: item.id,
            confirmationNumber: confirmationNumber,
            propertyId: bookingState.currentProperty?.id ?? "",
            orderRevisionNumber: order.orderRevisionNumber ?? 1,
            reservationRevisionNumber: item.reservationRevisionNumber ?? 1,
            requestedBy: item.requestedBy,
            guestProfile: bookingState.effectiveGuestProfile.copy()
        )
    }

    private var completedGuestProfile: GuestProfile {
        bookingState.effectiveGuestProfile
    }

    var isSignedIn: Bool {
        authEnvironment.guestDataState.guestData != nil
    }

    private func handleDoneTapped() {
        guard completedBookingContext != nil else { return }
        
        trackQTReservationConfirmationDoneClick()

        if isSignedIn {
            if didGuestTripAttachFail {
                completeSignedInBookingWithoutTripDetail()
            } else {
                completeSignedInBooking()
            }
        } else {
            showGuestTripLoginSheet = true
        }
    }
    
    private func prepareNavigateToTripDetail() {
        mbopInfoEnvironment.offer = nil
        let dismissedDeeplink = dataStore.configuration?.delegate.dismissDeeplinkViewIfPresented() ?? false
        if !dismissedDeeplink {
            navigation.popToRoot()
        }
    }

    private func completeSignedInBooking() {
        guard let confirmationNumber = completedBookingContext?.confirmationNumber else { return }

        prepareNavigateToTripDetail()
        dataStore.configuration?.delegate.navigateToTripDetail(confirmationNumber: confirmationNumber)

        resetBookingFlowState()
        dataStore.configuration?.delegate.bookingCompleted(guestProfile: completedGuestProfile, nav: navigation)
    }

    private func completeSignedInBookingWithoutTripDetail() {
        prepareNavigateToTripDetail()

        dataStore.configuration?.delegate.navigateToTrips()
        resetBookingFlowState()
    }

    private func completeGuestBookingWithoutLinking() {
        guard let confirmationNumber = completedBookingContext?.confirmationNumber else { return }

        showGuestTripLoginSheet = false
        isAwaitingAuthenticatedTripAttach = false
        prepareNavigateToTripDetail()
        dataStore.configuration?.delegate.navigateToTripDetail(confirmationNumber: confirmationNumber)
        resetBookingFlowState()
    }

    private func startEnrollment() {
        showGuestTripLoginSheet = false
        isAwaitingAuthenticatedTripAttach = true
        didGuestTripAttachFail = false
        authEnvironment.launchEnrollment(guestProfile: completedGuestProfile)
    }

    private func startSignIn() {
        showGuestTripLoginSheet = false
        isAwaitingAuthenticatedTripAttach = true
        didGuestTripAttachFail = false
        authEnvironment.launchSignIn()
    }

    private func resetBookingFlowState() {
        bookingState.reset(clearTempGuestProfile: true)
        dataStore.resetStore()
    }

    @MainActor
    private func beginAuthenticatedTripAttachIfNeeded() async {
        guard isAwaitingAuthenticatedTripAttach, isSignedIn else { return }
        isAwaitingAuthenticatedTripAttach = false
        await attachGuestBookingAfterAuthentication()
    }

    @MainActor
    private func attachGuestBookingAfterAuthentication() async {
        guard let context = completedBookingContext,
              let delegate = dataStore.configuration?.delegate
        else { return }

        isCompletingGuestBooking = true
        defer { isCompletingGuestBooking = false }

        do {
            try await delegate.attachGuestBookingToTrips(
                orderId: context.orderId,
                itemId: context.itemId,
                confirmationNumber: context.confirmationNumber,
                propertyId: context.propertyId,
                orderRevisionNumber: context.orderRevisionNumber,
                reservationRevisionNumber: context.reservationRevisionNumber,
                requestedBy: context.requestedBy,
                guestProfile: context.guestProfile
            )
            didGuestTripAttachFail = false
            prepareNavigateToTripDetail()
            resetBookingFlowState()
        } catch {
            didGuestTripAttachFail = true
            snackbar.show(
                message: error.localizedDescription,
                style: .error,
                actions: [.dismiss]
            )
        }
    }
}

#Preview {
    ReserverationConfirmationView(searchCriteria: SearchCriteria())
        .environment(BonvoyNavigationControl())
        .environment(BookingState())
        .environment(DataStore.mockStore())
        .previewLocale()
        .previewFontLoading()
}

private struct CompletedBookingContext {
    let orderId: String
    let itemId: String
    let confirmationNumber: String
    let propertyId: String
    let orderRevisionNumber: Int
    let reservationRevisionNumber: Int
    let requestedBy: String?
    let guestProfile: GuestProfile
}

private struct GuestBookingLoginSheet: View {
    let dismissAction: () -> Void
    let joinAction: () -> Void
    let signInAction: () -> Void
    let continueAsGuestAction: () -> Void

    var body: some View {
        VStack {
            HStack {
                Spacer()
                Button {
                    dismissAction()
                } label: {
                    Image(icon: .system(type: .clear))
                }
            }
            .padding(.top, .space.demiXLarge)
            .padding(.bottom, .space.large)

            HorizontalDivider()
                .padding(.horizontal, -.spaceRole.appMargin)

            VStack(spacing: .space.large) {
                Text(ReserverationConfirmationView.Localizable.signedOutSheetTitle)
                    .textStyle(.titleSmall)
                    .foregroundStyle(.theme.text.default)

                Text(ReserverationConfirmationView.Localizable.signedOutSheetBody)
                    .textStyle(.bodyMedium)
                    .foregroundStyle(.theme.text.default)
                    .multilineTextAlignment(.center)

                HStack {
                    PrimaryButton(ReserverationConfirmationView.Localizable.signedOutSheetJoinButton, type: .small) {
                        joinAction()
                    }

                    PrimaryButton(ReserverationConfirmationView.Localizable.signedOutSheetSignInButton, type: .small, inverse: true) {
                        signInAction()
                    }
                }
                .padding(.vertical, .space.demiXLarge)

                TertiaryButton(ReserverationConfirmationView.Localizable.signedOutSheetGuestButton) {
                    continueAsGuestAction()
                }
            }
        }
        .padding(.horizontal, .spaceRole.appMargin)
        .foregroundStyle(.theme.text.default)
        .background(.theme.background.content)
    }
}

private extension ReserverationConfirmationView {
    struct Localizable {
        static var signedOutSheetTitle: LocalizedStringResource {
            .init(
                "booking_confirmation_signed_out_sheet_title",
                defaultValue: "在继续下一步之前...",
                table: "ReservationConfirmation",
                bundle: .atURL(Bundle.module.bundleURL)
            )
        }

        static var signedOutSheetBody: LocalizedStringResource {
            .init(
                "booking_confirmation_signed_out_sheet_body",
                defaultValue: "登录或注册，以便将此预订添加至您的个人资料。",
                table: "ReservationConfirmation",
                bundle: .atURL(Bundle.module.bundleURL)
            )
        }

        static var signedOutSheetJoinButton: LocalizedStringResource {
            .init(
                "booking_confirmation_signed_out_sheet_join",
                defaultValue: "加入",
                table: "ReservationConfirmation",
                bundle: .atURL(Bundle.module.bundleURL)
            )
        }

        static var signedOutSheetSignInButton: LocalizedStringResource {
            .init(
                "booking_confirmation_signed_out_sheet_sign_in",
                defaultValue: "登录",
                table: "ReservationConfirmation",
                bundle: .atURL(Bundle.module.bundleURL)
            )
        }

        static var signedOutSheetGuestButton: LocalizedStringResource {
            .init(
                "booking_confirmation_signed_out_sheet_continue_guest",
                defaultValue: "以访客身份继续使用",
                table: "ReservationConfirmation",
                bundle: .atURL(Bundle.module.bundleURL)
            )
        }

        static var attachTripAfterSignInFailed: LocalizedStringResource {
            .init(
                "booking_confirmation_attach_trip_after_sign_in_failed",
                defaultValue: "登录成功，但暂时无法将预订加入行程。请稍后到行程中下拉刷新。",
                table: "ReservationConfirmation",
                bundle: .atURL(Bundle.module.bundleURL)
            )
        }
    }
}
