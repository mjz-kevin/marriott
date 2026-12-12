//
//  ReviewReservationView.swift
//  MarriottBooking
//
//  Created by Nobel on 2025/6/20.
//

import SwiftUI
import Common
import CommonUI
import CommonData
import UXL
import Apollo

struct ReviewReservationView: View {
    @Environment(DataStore.self) var dataStore
    @Environment(BookingState.self) var bookingState
    @Environment(\.navControl) var navigation
    @Environment(\.snackbar) var snackbar
    @Environment(\.authEnvironment) var authEnvironment
    
    @State var submitState: ViewSubmissionState = .none
    @State var isCoreConsentHighlighted: Bool = false
    @State var showMissingConsentError: Bool = false
    @State var tracker = Tracker()
    
    private let searchCriteria: SearchCriteria
    
    init(searchCriteria: SearchCriteria) {
        self.searchCriteria = searchCriteria
    }
    
    var isLoading: Bool {
        dataStore.cart == nil || submitState == .submitted
    }
    
    var isModifyReservation: Bool {
        bookingState.modifyReservationParams != nil
    }
    
    var body: some View {
        ScrollViewReader { proxy in
            CardOverlayScrollView {
                ReviewReservationHeroView {
                    goBack()
                }
            } content: {
                ReviewReservationContent(showMissingConsentError: $showMissingConsentError, isCoreConsentHighlighted: isCoreConsentHighlighted, searchCriteria: searchCriteria)
            } stickyHeader: {
                AppBar(
                    title: isModifyReservation ? LocalizedStringResource.confirmModification.toString() : LocalizedStringResource.reviewReservation.toString(),
                    leading: .back {
                        goBack()
                    },
                    isShowDivider: true
                )
            }
            .safeAreaInset(edge: .bottom) {
                footerView(scrollViewProxy: proxy)
            }
        }
        .toolbarVisibility(.hidden, for: .navigationBar)
        .onDisappear {
            snackbar.defaultBottomPadding = 0
        }
        .task {
            guard dataStore.cart == nil,
                  bookingState.currentRate != nil,
                  !dataStore.propertyId.isEmpty else { return }

            if bookingState.currentProperty == nil {
                bookingState.currentProperty = try? await dataStore.fetchPropertyInfo(propertyId: dataStore.propertyId)
            }

            do {
                if isModifyReservation {
                    try await dataStore.createCommerceCartToModifyTrip(state: bookingState, quantity: searchCriteria.roomsAndGuests.roomsCount)
                } else {
                    try await dataStore.createCommerceCart(state: bookingState, searchingCriteria: searchCriteria)
                }
            } catch CommerceCartError.createCartError(let code, let message) {
                if CommerceCartError.isUnauthorized(code: code) {
                    snackbar.show(
                        message: LocalizedStringResource.QRV.corporateUnauthReservationMessage.toString(),
                        style: .error,
                        actions: [
                            .button(
                                title: LocalizedStringResource.QRV.corporateSelectAnotherRateTitle.toString(),
                                action: {
                                    goBack()
                                }
                            ),
                            .dismiss
                        ]
                    )
                } else {
                    goBack()
                    snackbar.show(message: message, style: .error, actions: [.dismiss])
                }
            } catch let error as ResponseCodeInterceptor.ResponseCodeError {
                snackbar.show(message: LocalizedStringResource.requestTimeoutError.toString(), style: .error, actions: [.dismiss])
            } catch is CancellationError {
                return
            } catch {
                guard !Task.isCancelled else { return }
                snackbar.show(message: error.localizedDescription, style: .error, actions: [.dismiss])
            }
        }
        .environment(\.tracker, tracker)
        .onAppear {
            tracker.enterPage("review_reservation_page", channel: .um)
            tracker.track(event: "review_reservation_page", channel: .um, attributes: [
                "check-in_date": searchCriteria.checkInDate.map { date in
                    DateFormatter.string(date: date, format: .custom("yyyy/MM/dd"), timeZone: .gmt8)
                }
            ])
        }
        .onDisappear {
            tracker.exitPage("review_reservation_page", channel: .um)
        }
    }

    @ViewBuilder private func footerView(scrollViewProxy: ScrollViewProxy) -> some View {
        VStack(spacing: 0) {
            HorizontalDivider()
            VStack(spacing: .space.large) {
                PrimaryButton(primaryButtonText.localizedStringResource, isLoading: isLoading) {
                    // Prevent user from booking rooms with insufficient inventory.
                    guard let cart = dataStore.cart else { return }
                    if cart.numOfItems < searchCriteria.roomsAndGuests.roomsCount {
                        snackbar.show(message: LocalizedStringResource.insufficientRoomCountError.toString(), style: .error, actions: [.dismiss])
                        return
                    }
                    
                    isCoreConsentHighlighted = true
                    
                    if !bookingState.isCurrentPaymentAccepted {
                        withAnimation(.easeInOut(duration: 0.5)) {
                            scrollViewProxy.scrollTo("paymentView", anchor: .center)
                        }
                    } else if bookingRequirementsFulfilled {
                        submitState = .submitted
                        Task {
                            do {
                                if case .signedIn = authEnvironment.guestDataState, !dataStore.isCoreRequiredConsentAgreed {
                                    // TODO: Should use the country code of guest info after this app supports customizing region
                                    let contryCode = "CN"
                                    try await dataStore.configuration?.delegate.guestUpdateCoreConsentsAgreement(
                                        bookingRequirementsFulfilled,
                                        country: contryCode
                                    )
                                }
                                
                                if let firstCopyModel = try await registerFirstCopy(), firstCopyModel.isSuccess {
                                    try await dataStore.proceedOrder(state: bookingState, searchCriteria: searchCriteria)
                                    guard dataStore.order != nil else { return }
                                    navigation.push(Destination.reseverationConfimation(searchCriteria: searchCriteria))
                                } else {
                                    dealFirstCopyErrorSubmit()
                                }
                            } catch CommerceCartError.createOrderError(let code, let message) {
                                submitState = .error
                                if CommerceCartError.isUnauthorized(code: code) {
                                    snackbar.show(
                                        message: LocalizedStringResource.QRV.corporateUnauthReservationMessage.toString(),
                                        style: .error,
                                        actions: [
                                            .button(
                                                title: LocalizedStringResource.QRV.corporateSelectAnotherRateTitle.toString(),
                                                action: {
                                                    goBack()
                                                }
                                            ),
                                            .dismiss
                                        ]
                                    )
                                } else {
                                    goBack()
                                    snackbar.show(message: message, style: .error, actions: [.dismiss])
                                }
                            } catch {
                                submitState = .error
                                if error is EAPIError || error is ReservationFirstCopyError {
                                    dealFirstCopyErrorSubmit()
                                }
                            }
                        }
                    } else {
                        withAnimation(.easeInOut(duration: 0.5)) {
                            scrollViewProxy.scrollTo(missingField, anchor: .center)
                        }
                        
                        let isCoreConsentMissing = missingField == "consentView"
                        
                        if isCoreConsentMissing {
                            showMissingConsentError = true
                        }
                        
                        snackbar.defaultBottomPadding = 100
                        snackbar.show(
                            message:
                                (isCoreConsentMissing ? LocalizedStringResource.Consent.coreConsentUnfullfilledAlert.toString() : LocalizedStringResource.ReviewReservation.requiredFieldsUnfullfilledMessage.toString()),
                            icon: isCoreConsentMissing ? .system(type: .information) : nil,
                            style: isCoreConsentMissing ? .error : .standard,
                            actions: [.dismiss]
                        )
                    }
                }
                .padding(.horizontal, .spaceRole.appMargin)
                .padding(.vertical, .spaceRole.cardMarginDefault)
            }
            .background(.theme.background.content)
        }
    }
    
    private func registerFirstCopy() async throws -> FirstCopyResponseModel? {
        var userInfo: CachedGuestData? = await dataStore.getAltCustomerId(from: authEnvironment)
        var guestProfile: GuestProfile = bookingState.effectiveGuestProfile
        if userInfo == nil  {
            userInfo = guestProfile.toCachedUserInfo
        } else {
            userInfo?.update(from: guestProfile)
        }
        if  let userInfo: CachedGuestData,
            let registeredFirstCopy = dataStore.registerFirstCopy(with: bookingState,
                                                                  searchCritea: searchCriteria,
                                                                  and: userInfo) {
            var firstCopyModel: FirstCopyResponseModel?
            for try await copyModel in registeredFirstCopy {
                firstCopyModel = copyModel
            }
            return firstCopyModel
        }
        return nil
    }

    private var bookingRequirementsFulfilled: Bool {
        let informationFilled = bookingState.payment != nil && !bookingState.effectiveGuestProfile.isEmpty

        if dataStore.isCoreRequiredConsentAgreed {
            return informationFilled
        }

        return bookingState.consent.termsAccepted && informationFilled
    }

    private var missingField: String {
        if bookingState.payment == nil {
            return "paymentView"
        }
        
        if bookingState.effectiveGuestProfile.isEmpty {
            return "guestInfoView"
        }

        if !dataStore.isCoreRequiredConsentAgreed && !bookingState.consent.termsAccepted {
            return "consentView"
        }

        return ""
    }

    private func goBack() {
        Task {
            try? await dataStore.deleteCart()
            bookingState.redeemedFNAs = []
        }
        navigation.pop()
    }
    
    private func showError(_ message: String) {
        snackbar.show(message: message,
                      icon: Icon.system(type: .alert),
                      style: .error,
                      duration: .interactive,
                      actions: [.dismiss])
    }
    
    private func dealFirstCopyErrorSubmit() {
        submitState = .error
        showError(LocalizedStringResource.ReviewReservation.chinaFirstCopyReservationError.toString())
    }
}

extension ReviewReservationView {
    var primaryButtonText: String {
        switch missingField {
        case "paymentView":
            return LocalizedStringResource.addPayment.toString()
        case "guestInfoView":
            return LocalizedStringResource.addGuest.toString()
        default:
            let total = dataStore.cart?.totalAmount
            let targetText = isModifyReservation ? LocalizedStringResource.updateReservation.toString() : LocalizedStringResource.bookNow.toString()
            guard let total, !total.isMixed, let displayedAmount = total.displayedAmount() else {
                return targetText
            }

            return targetText + " " + displayedAmount
        }
    }
}

extension GuestProfile {
    var toCachedUserInfo: CachedGuestData {
        .init(
            firstName: givenName,
            lastName: familyName,
            phone: phoneNumber,
            email: email,
            postalCode: postalCode ?? "",
            country: "CN",
            city: city ?? "",
            addressLine1: address1 ?? "",
            addressLine2: address2 ?? "",
            stateProvince: state ?? "",
            altCustomerId: "",
            customerId: "")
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
        isMememberOnly: false,
        details: []
    )

    ReviewReservationView(searchCriteria: SearchCriteria())
        .snackbarContainer()
        .previewLocale()
        .previewFontLoading()
        .environment(state)
        .environment(dataStore)
        .task {
            state.currentRate = rate
        }
}
