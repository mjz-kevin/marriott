//
//  SwiftUIView.swift
//  MarriottTrips
//
//  Created by Alan Downs on 3/4/25.
//

import SwiftUI
import CommonUI
import Common

struct CancelModifyInformationView: View {
    @Environment(DataStore.self) private var dataStore: DataStore
    @Environment(Trip.self) private var trip: Trip
    @Environment(\.navControl) private var navControl
    @Environment(\.viewFetcher) private var viewFetcher
    @Environment(\.snackbar) private var snackbar
    @Environment(\.openURL) private var openURL
    @Environment(\.analytics) private var analytics
    @State private var showCancellationPrompt: Bool = false
    @State private var showCancellationConfirmation: Bool = false
    @State private var showMultiroomWebLinkAlert: Bool = false
    @State private var showAllRoomsCancellationAlert: Bool = false
    @State private var showModifyReservationAlert: Bool = false
    @State private var isCancellationSuccess: Bool = false
    @State private var cancellationFee: MonetaryAmount? = nil

    var isMultiRoom: Bool {
        guard let quantity = trip.numberOfRooms else { return false }
        return quantity > 1
    }
    
    var body: some View {
        modifySection
        .onDisappear(perform: {
            Task {
                if isCancellationSuccess {
                    // The NUA could not sync while cancelling the trip with NUA
                    // and test on the device there is 3 seconds gap while cancelling success
                    try await Task.sleep(for: .seconds(3))
                    await refreshLoyaltyProfile()
                }
            }
        })
        .confirmationDialog("", isPresented: $showCancellationPrompt) {
            if isMultiRoom {
                Button(ReservationDetailsScreen.Localizable.cancelMultiroomSomeRoomsLabel, role: .destructive) {
                    showMultiroomWebLinkAlert = true
                    showCancellationPrompt = false
                }

                Button(ReservationDetailsScreen.Localizable.cancelMultiroomAllRoomsLabel, role: .destructive) {
                    showCancellationPrompt = false
                    showAllRoomsCancellationAlert = true
                }

                Button(ReservationDetailsScreen.Localizable.cancelButton, role: .cancel) {
                    showCancellationPrompt = false
                }
            } else {
                Button(ReservationDetailsScreen.Localizable.noButton, role: .cancel) {
                    showCancellationPrompt = false
                }

                Button(ReservationDetailsScreen.Localizable.yesButton, role: .destructive) {
                    requestCancellation()
                }
            }
        }
        .alert(ReservationDetailsScreen.Localizable.cancellationFeeAlertTitle, isPresented: $showCancellationConfirmation, presenting: cancellationFee) { fee in
            Button(role: .cancel) {
                showCancellationConfirmation = false
                cancellationFee = nil
            } label: {
                Text(ReservationDetailsScreen.Localizable.cancellationFeeDismissButton)
            }

            Button(role: .destructive) {
                confirmCancellation()
            } label: {
                Text(ReservationDetailsScreen.Localizable.cancellationFeeAcceptButton)
            }
        } message: { fee in
            Text(ReservationDetailsScreen.Localizable.cancellationFeeAlertMessage(fee.formatted(.monetaryAmount.standard)))
        }
        .alert("", isPresented: $showMultiroomWebLinkAlert) {
            Button(ReservationDetailsScreen.Localizable.cancelMultiroomCancelButton, role: .cancel) {
                showMultiroomWebLinkAlert = false
            }

            Button(ReservationDetailsScreen.Localizable.cancelMultiroomContinueButton) {
                if let url = URL(string: "https://www.uat02.marriott.com/loyalty/findReservationList.mi") {
                    openURL(url)
                }
                showMultiroomWebLinkAlert = false
            }
        } message: {
            Text(ReservationDetailsScreen.Localizable.cancelMultiroomWebTitle)
        }
        .alert("", isPresented: $showAllRoomsCancellationAlert) {
            Button(ReservationDetailsScreen.Localizable.noButton, role: .cancel) {
                showAllRoomsCancellationAlert = false
            }

            Button(ReservationDetailsScreen.Localizable.yesButton, role: .destructive) {
                requestCancellation()
            }
        } message: {
            Text(ReservationDetailsScreen.Localizable.cancelReservationConfirmationMessage)
        }
        .alert(
            Text(.modifyReservationAlertTitle),
            isPresented: $showModifyReservationAlert
        ) {
            Button(.modifyReservationAlertCancel, role: .cancel) { }
            Button(.modifyReservationAlertContinue) {
                navControl.push(ExternalDestination.roomListView(trip: trip))
            }
        } message: {
            Text(.modifyReservationAlertMessage)
        }
    }

    @ViewBuilder
    private var modifySection: some View {
        switch trip.reservationDetailsLayout.modifySectionMode {
        case .actions:
            GroupBox {
                VStack(spacing: .space.demiXLarge) {
                    CancelModifyPolicyDisclosureGroup()
                        .accessibilityElement(children: .contain)
                        .accessibilityIdentifier("cancelModifyNote")

                    ListStack {
                        if trip.isModifiable {
                            TripsLinkListItem(icon: .system(type: .edit), text: ReservationDetailsScreen.Localizable.modifyDatesLabel) {
                                analytics.track(event: TripsAnalytics.TripReservationDetailPage.modifyDates(trip))
                                showModifyReservationAlert = true
                            }
                            .accessibilityElement(children: .contain)
                            .accessibilityIdentifier("modifyDates")
                        }

                        TripsLinkListItem(icon: .system(type: .delete), text: ReservationDetailsScreen.Localizable.cancelReservationLabel) {
                            analytics.track(event: TripsAnalytics.TripReservationDetailPage.cancelReservation(trip))
                            showCancellationPrompt = true
                        }
                        .accessibilityElement(children: .contain)
                        .accessibilityIdentifier("cancelReservation")
                    }
                    .listStackStyle(.separatedList)
                }
            }
            .groupBoxStyle(.boxShadow)
        case .platformNotice:
            GroupBox(ReservationDetailsScreen.Localizable.cancelModifyTitle) {
                VStack(alignment: .leading, spacing: .space.large) {
                    if let freeCancellationDeadlineText = trip.reservationDetailsLayout.freeCancellationDeadlineText {
                        Text(freeCancellationDeadlineText)
                    }
                    if let platformRestrictionText = trip.reservationDetailsLayout.platformRestrictionText {
                        Text(platformRestrictionText)
                    }
                }
                .textStyle(.bodySmall)
                .foregroundStyle(.theme.text.default)
                .frame(maxWidth: .infinity, alignment: .leading)
            }
            .groupBoxStyle(.boxShadow)
        }
    }

    func requestCancellation() {
        Task {
            do {
                isCancellationSuccess = false
                let result = try await dataStore.send(
                    action: .cancelOrder(trip),
                    requestId: "CancelModifyInformationView - cancelOrder \(trip.confirmationNumber)"
                )
                switch result {
                case .confirmationRequired(let cost):
                    self.cancellationFee = cost
                    showCancellationConfirmation = true
                case .confirmed:
                    showCancellationPrompt = false
                    isCancellationSuccess = true
                    // Navigate back after a delay
                    // TODO: needs to switch to cancelled tab after pop
                    Task {
                        try await Task.sleep(for: .seconds(2))
                        navControl.popToRoot()
                    }
                }
            } catch {
                snackbar.show(
                    message: String(localized: ReservationDetailsScreen.Localizable.cancelReservationErrorMessage),
                    style: .error,
                    actions: [.dismiss]
                )
            }
        }
    }
    
    // only the trip contains FNA/NUA, the loyalty profile will refresh
    private func refreshLoyaltyProfile() async {
        try? await dataStore.configuration?.delegate?.requestLoyaltyRefresh()
    }

    func confirmCancellation() {
        Task {
            do {
                _ = try await dataStore.send(
                    action: .confirmCancelOrder(trip),
                    requestId: "CancelModifyInformationView - confirmCancelOrder \(trip.confirmationNumber)"
                )
                
                showCancellationConfirmation = false
                isCancellationSuccess = true
                // Navigate back after a delay
                // TODO: needs to switch to cancelled tab after pop
                Task {
                    try await Task.sleep(for: .seconds(2))
                    navControl.popToRoot()
                }
            } catch {
                snackbar.show(
                    message: String(localized: ReservationDetailsScreen.Localizable.cancelReservationErrorMessage),
                    style: .error,
                    actions: [.dismiss]
                )
            }
        }
    }
}

#Preview("Cancel/Modify Information") {
    CancelModifyInformationView()
        .previewLocale(Locale.current.identifier, showControl: true)
        .environment(DataStore.mockStore())
        .environment(TripBuilder.future)
        .hotelBrand(.sheraton)
}
