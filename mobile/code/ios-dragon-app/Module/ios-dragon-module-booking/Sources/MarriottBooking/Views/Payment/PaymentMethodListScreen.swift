//
//  PaymentMethodListScreen.swift
//  MarriottBooking
//
//  Created by Sebastian Dombrowski on 10/8/25.
//

import SwiftUI
import CommonUI
import CommonData
import MBoxes

struct PaymentMethodListScreen: View {
    @Environment(\.dismiss) var dismiss
    @State private var webURL: URL?
    @Environment(DataStore.self) var dataStore
    @Environment(BookingState.self) var state
    @Environment(\.navControl) var navigation
    
    @State var cobrandModel: CobrandModel?
    
    private func checkIsSupportedCreditCard(_ paymentMethod: PaymentMethodInfo) -> Bool {
        state.isPaymentMethodAccepted(paymentMethod)
    }
    
    var body: some View {
        TrackableScrollView(title: LocalizedStringResource.reviewReservationPaymentMethodListTitle) {
            VStack(spacing: .space.demiXLarge) {
                ForEach(Array(dataStore.paymentMethods.enumerated()), id: \.offset) { index, paymentMethod in
                    Button(action: {
                        if checkIsSupportedCreditCard(paymentMethod) {
                            state.payment = paymentMethod
                            dismiss()
                        }
                    }, label: {
                        ListBillingInformation(type: .selectPayment(paymentMethod: paymentMethod, selected: state.payment?.id == paymentMethod.id) {
                            navigation.push(Destination.addPaymentMethod(propertyId: state.currentProperty?.id ?? "", payment: paymentMethod))
                        })
                    })
                    
                    if !checkIsSupportedCreditCard(paymentMethod) {
                        HStack(spacing: .space.medium) {
                            Image(icon: Icon.system(type: .information))
                                .resizable()
                                .frame(width: 16, height: 16)
                                .padding(.leading, 40)
                            Text(.unsupportedCreditCardMessage)
                                .textStyle(.bodySmall)
                            Spacer()
                        }
                        .foregroundStyle(.theme.text.error)
                    }
                    
                    if index < dataStore.paymentMethods.count - 1 {
                        Divider()
                    }
                }
                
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
            VStack(spacing: 0) {
                HorizontalDivider()
                VStack(spacing: .space.large) {
                    PrimaryButton(.reviewReservationPaymentMethodListCta) {
                        navigation.push(Destination.addPaymentMethod(propertyId: "", payment: nil))
                    }
                    .padding(.horizontal, .spaceRole.appMargin)
                    .padding(.vertical, .spaceRole.cardMarginDefault)
                }
                .background(.theme.background.content)
            }
        }
        .snackbarContainer()
        .task {
            guard cobrandModel == nil, let model = try? await dataStore.configuration?.delegate.cobrand(
                Mbox.Name.CNAPP_ManagePaymentCreditCard,
                mboxParameters: [:],
                prequalFilter: CobrandModel.PrequalFilter.respath
            ) else { return }
            withAnimation {
                cobrandModel = model
            }
        }
        .sheet(item: $webURL) { url in
            WrappedWebView(url: url)
        }
    }
}

#Preview {
    @Previewable @State var state = BookingState()
    @Previewable @State var dataStore = DataStore.mockStore(
        paymentMethods: [
            PaymentMethodInfo(id: "1", cardNumber: "4242", encodedPaymentMethod: UUID().uuidString,  cardType: .visa, expirationMonth: 12, expirationYear: 28, cardNickname: nil, primaryCard: false, revisionToken: "1", cardPurposeCode: nil),

            PaymentMethodInfo(id: "2", cardNumber: "4444", encodedPaymentMethod: UUID().uuidString, cardType: .masterCard, expirationMonth: 12, expirationYear: 27, cardNickname: nil, primaryCard: true, revisionToken: "1", cardPurposeCode: nil)
        ]
    )
    
    PaymentMethodListScreen()
    .previewLocale()
    .previewFontLoading()
    .environment(state)
    .environment(dataStore)
}

