//
//  PaymentMethodSelectScreen.swift
//  MarriottTrips
//
//  Created by jjin477 on 2026/1/12.
//

import SwiftUI
import CommonUI
import CommonData
import MBoxes

struct PaymentMethodSelectScreen: View {
    @Environment(DataStore.self) private var dataStore: DataStore
    @Environment(Trip.self) private var trip: Trip
    @Environment(\.colorTheme) var colorTheme
    @Environment(\.navControl) var navControl
    @Environment(\.snackbar) var snackbar
    @State private var webURL: URL?

    @State var error: Error?
    @State var showAlert: Bool = false
    @State var cobrandModel: CobrandModel?
    @State var paymentMethods: [PaymentMethodInfo] = []
    @State var selectedPaymentMethod: PaymentMethodInfo?
    @State var isLoading = false
        
    var body: some View {
        TrackableScrollView(title: LocalizedStringResource.PaymentMethodSelection.paymentMethodSelect) {
            VStack(alignment: .leading, spacing: .space.demiLarge) {
                if !paymentMethods.isEmpty {
                    ListStack {
                        ForEach(paymentMethods, id: \.id) { card in
                            Button {
                                selectedPaymentMethod = card
                            } label: {
                                ListBillingInformation(
                                    type: .selectPayment(
                                        paymentMethod: card,
                                        selected: selectedPaymentMethod == card,
                                        onSelect: {
                                            navControl.push(TripDestination.paymentEdit(paymentMethod: card, totalCount: paymentMethods.count))
                                }))
                                .padding(.vertical, with: .spaceLarge)
                            }
                            .accessibilityIdentifier("creditCard")
                        }
                    }
                    .listStackStyle(.separatedList)
                } else {
                    paymentMethodSkeleton
                    HorizontalDivider()
                    paymentMethodSkeleton
                    HorizontalDivider()
                    paymentMethodSkeleton
                }
                
                NavigationLink(value: TripDestination.paymentEdit(paymentMethod: nil, totalCount: paymentMethods.count)) {
                    addPaymentView
                }
                .padding(.bottom, .space.demiXLarge)
                .accessibilityIdentifier("addButton")
                                
                if let cobrandModel {
                    CreditCardLargeView(
                        imageURL: cobrandModel.imageURL,
                        headlineTitle: cobrandModel.headlineText ?? "",
                        caption: cobrandModel.bodyText,
                        actionText: cobrandModel.callToActionText,
                        action: {
                            if let destination = cobrandModel.destinationURL.flatMap(URL.init(string:)) {
                                if destination.isWebURL {
                                    webURL = destination
                                } else {
                                    UIApplication.shared.open(destination)
                                }
                            }
                        }
                    )
                    .transition(.opacity)
                }
            }
        }
        .backgroundStyle(.theme.background.content)
        .contentMargins(.horizontal, SpaceToken.appMargin.size)
        .safeAreaInset(edge: .bottom) {
            VStack {
                HorizontalDivider()
                PrimaryButton(LocalizedStringResource.PaymentMethodSelection.saveSelectedPaymentMethod, isLoading: isLoading) {
                    isLoading = true
                    updateSelectedPaymentMethod()
                }
                .safeAreaPadding(.horizontal, SpaceToken.appMargin.size)
            }
            .background(colorTheme.backgroundColor.contentBackground.colorValue)
        }
        .snackbarContainer()
        .task {
            self.paymentMethods = (try? await dataStore.fetchPaymentMethods()) ?? []
            guard self.selectedPaymentMethod == nil else {
                return
            }
            let selectedPayment = trip.paymentMethod
            self.selectedPaymentMethod = paymentMethods.filter {
                selectedPayment.creditCard.lastFourDigits == $0.cardNumber &&
                selectedPayment.creditCard.expirationDate.month == $0.expirationMonth &&
                selectedPayment.creditCard.expirationDate.year == $0.expirationYear &&
                selectedPayment.creditCard.type?.code == $0.cardType.rawValue
            }.first
        }
        .task {
            guard cobrandModel == nil else {
                return
            }
            let model = try? await dataStore.configuration?.delegate?.cobrand(Mbox.Name.CNAPP_ManagePaymentCreditCard, mboxParameters: [:], prequalFilter: CobrandModel.PrequalFilter.respath)
            withAnimation {
                cobrandModel = model
            }
        }
        .sheet(item: $webURL) { url in
            WrappedWebView(url: url)
        }
    }
    
    @ViewBuilder
    var addPaymentView: some View {
        VStack {
            HStack {
                Image.icon(.system(type: .plus))
                Text(LocalizedStringResource.PaymentMethodSelection.addNewCard)
                Spacer()
            }
            .padding()
        }
        .foregroundStyle(.theme.text.default)
        .background(colorTheme.backgroundColor.cardBackground.colorValue)
        .frame(maxWidth: .infinity)
        .clipShape(RoundedRectangle(cornerRadius: .borderRadius.medium))
        .shadow(type: .shadow02)
    }
    
    @ViewBuilder
    var paymentMethodSkeleton: some View {
        HStack(alignment: .top, space: .spaceSmall) {
            SkeletonImage()
                .frame(width: 36, height: 24)
            VStack(space: .spaceMedium) {
                SkeletonText(length: .half)
                SkeletonText(length: .threeQuarters)
                SkeletonText(length: .eigth)
            }
        }
        .padding(.vertical, with: .spaceLarge)
    }
    
    private func updateSelectedPaymentMethod() {
        guard let propertyId = trip.property.id,
              let paymentId = selectedPaymentMethod?.encodedPaymentMethod else {
            isLoading = false
            return
        }
        let orderRevisionNumber = trip.orderRevisionNumber
        let reservationRevisionNumber = trip.reservation.revisionNumber
        let confirmationNumber = trip.confirmationNumber
        Task {
            do {
                try await dataStore.configuration?.delegate?.updatePaymentMethod(
                    confirmationNumber: confirmationNumber,
                    paymentMethodId: paymentId,
                    propertyId: propertyId,
                    orderRevisionNumber: orderRevisionNumber,
                    reservationRevisionNumber: reservationRevisionNumber)

                try await dataStore.send(
                    action: .updateTrip(
                        trip,
                        segments: .reservationDetailsScreen,
                        force: true
                    ),
                    requestId: "PaymentMethodSelectScreen - refresh - \(confirmationNumber)"
                )
                isLoading = false
                navControl.pop()
            } catch {
                isLoading = false
                snackbar.show(message: error.localizedDescription, style: .error)
            }
        }
    }
}
