//
//  PaymentMethodsScreen.swift
//  MarriottLoyalty
//
//  Created by Bain Kennedy on 3/21/25.
//

import SwiftUI
import CommonData
import CommonUI
import MBoxes

enum PaymentMethodDestinations: Hashable {
    case listMethods
    case addOrEditCard(paymentMethodInfo: PaymentMethodInfo?, totalCardCount: Int)
}

extension PaymentMethodDestinations: NavigationDestination {
    var view: some View {
        switch self {
        case .listMethods:
            PaymentMethodListScreen()
        case let .addOrEditCard(paymentMethodInfo, totalCardCount):
            PaymentMethodEditScreen(paymentMethodInfo: paymentMethodInfo, totalCardCount: totalCardCount)
        }
    }
}

struct PaymentMethodScreen: View {
    @Environment(LoyaltyEnvironment.self) var environment
    @State var showEditScreen: Bool?
    
    var body: some View {
        Group {
            if showEditScreen == true {
                PaymentMethodEditScreen(paymentMethodInfo: nil, totalCardCount: 0)
            } else {
                PaymentMethodListScreen()
                    .trackViewAnalytics(for: .onAppear, {
                        LoyaltyAnalytics.AccountProfile.paymentMethodScreenViewed
                    })
            }
        }
        .task {
            if showEditScreen == nil {
                showEditScreen = (environment.paymentMethods?.count ?? 0) == 0
            }
        }
    }
}


struct PaymentMethodListScreen: View {
    @Environment(\.colorTheme) var colorTheme
    @Environment(LoyaltyEnvironment.self) var environment
    @Environment(\.openURL) var openURL
    
    
    @State var error: Error?
    @State var showAlert: Bool = false
    @State var cobrandModel: CobrandModel?
    @State private var webURL: URL?
    
    var paymentMethods: [UXLPaymentMethodResponse]? {
        environment.paymentMethods
    }
    
    var body: some View {
        FormView(PaymentMethodScreen.Localizable.paymentMethodTitle) {
            VStack(alignment: .leading) {
                if let paymentMethods {
                    ListStack {
                        ForEach(paymentMethods, id: \.id) { card in
                            let paymentMethodInfo = card.toPaymentMethodInfo()
                            NavigationLink(value: PaymentMethodDestinations.addOrEditCard(paymentMethodInfo: paymentMethodInfo, totalCardCount: paymentMethods.count)) {
                                ListBillingInformation(type: .manageCard(paymentMethodInfo))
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
                
                if let cobrandModel {
                    CreditCardLargeView(
                        imageURL: cobrandModel.imageURL,
                        headlineTitle: cobrandModel.headlineText ?? "",
                        caption: cobrandModel.bodyText,
                        actionText: cobrandModel.callToActionText,
                        action: {
                            if let destination = cobrandModel.destinationURL.flatMap(URL.init(string:)) {
                                openLink(destination)
                            }
                        }
                    )
                    .transition(.opacity)
                }
            }
        }
        .refreshable {
            await refreshPaymentMethods()
        }
        .safeAreaInset(edge: .bottom) {
            VStack {
                HorizontalDivider()
                NavigationLink(value: PaymentMethodDestinations.addOrEditCard(paymentMethodInfo: nil, totalCardCount: paymentMethods?.count ?? 0)) {
                    Text(String(localized: PaymentMethodScreen.Localizable.addACardButtonLabel))
                }
                .buttonStyle(PrimaryButtonStyleImpl())
                .safeAreaPadding(.horizontal, SpaceToken.appMargin.size)
                .accessibilityIdentifier("addOrEditButton")
            }
            .background(colorTheme.backgroundColor.contentBackground.colorValue)
        }
        .alert(isPresented: $showAlert) {
            Alert(
                title: Text("Error"),
                message: Text(error?.localizedDescription ?? "No Error"),
                dismissButton: .default(Text("Continue"))
            )
        }
        .task {
            await refreshPaymentMethods()
        }
        .task {
            guard cobrandModel == nil else { return }
            let model = try? await environment.delegate?.cobrand(Mbox.Name.CNAPP_ManagePaymentCreditCardAccount, mboxParameters: [:], prequalFilter: CobrandModel.PrequalFilter.respath)
            withAnimation {
                cobrandModel = model
            }
        }
        .navigationDestination(for: PaymentMethodDestinations.self) { $0.view }
        .hideBonvoyTabBar()
        .sheet(item: $webURL) { url in
            WrappedWebView(url: url)
        }
    }
    
    private func openLink(_ url: URL) {
        if url.isWebURL {
            webURL = url
        } else {
            openURL(url)
        }
    }
    
    func refreshPaymentMethods() async {
        Task {
            do {
                try await environment.refreshPaymentMethods()
            } catch let error as PaymentMethodServiceError {
                self.error = error
            } catch {
                self.error = error
            }
        }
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
}


extension PaymentMethodScreen {
    
    struct Localizable {
        
        static var paymentMethodTitle: LocalizedStringResource {
            .init(
                "payment_method_title",
                defaultValue: "Payment Method",
                table: "Settings",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Payment Method title"
            )
        }
        
        static var addACardButtonLabel: LocalizedStringResource {
            .init(
                "payment_method_add_a_card",
                defaultValue: "Add a Card",
                table: "Settings",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Payment Method title"
            )
        }
        
        static var editCardTitle: LocalizedStringResource {
            .init(
                "edit_card_title",
                defaultValue: "Edit Card",
                table: "Settings",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Edit Card title"
            )
        }
        
        static var addEditCardText: LocalizedStringResource {
            .init(
                "edit_card_text",
                defaultValue: "All fields required unless otherwise noted.",
                table: "Settings",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Edit Card text"
            )
        }
        
        static var cardNumberInput: LocalizedStringResource {
            .init(
                "card_number_input",
                defaultValue: "Credit Card Number",
                table: "Settings",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Card Number input"
            )
        }
        
        static var cardTypeInput: LocalizedStringResource {
            .init(
                "card_type_input",
                defaultValue: "Card Type",
                table: "Settings",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Card Type input"
            )
        }
        
        static var expirationInput: LocalizedStringResource {
            .init(
                "expiration_input",
                defaultValue: "Expiration",
                table: "Settings",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Expiration input"
            )
        }
        
        static var expirationPlaceholder: LocalizedStringResource {
            .init(
                "expiration_placeholder",
                defaultValue: "MM/YY",
                table: "Settings",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Expiration Placeholder"
            )
        }
        
        static var zipCodeInput: LocalizedStringResource {
            .init(
                "zip_code_input",
                defaultValue: "Zip/Postal code",
                table: "Settings",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Zip/Postal code input"
            )
        }
        
        static var cardNicknameInput: LocalizedStringResource {
            .init(
                "card_nickname_input",
                defaultValue: "Card Nickname (Optional)",
                table: "Settings",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Card Nickname (Optional) Input"
            )
        }
        
        static var primaryCardToggleLabel: LocalizedStringResource {
            .init(
                "primary_card_toggle_label",
                defaultValue: "Primary Card",
                table: "Settings",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Primary Card toggle label"
            )
        }
        
        static var addEditSummaryText: LocalizedStringResource {
            .init(
                "edit_summary_text",
                defaultValue: "You may choose to save your payment card information for the purpose of expediting future reservations. Please note that saving your payment card information is optional. By choosing to save your payment card information, you understand and agree that Marriott will collect, handle, and protect your information in accordance with our Privacy Statement. Our information protection measures include displaying only the last 4 digits of your payment card number, card type, and expiration date. For more information, please refer to our Privacy Statement.",
                table: "Settings",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Edit Summary Text"
            )
        }
        
        static var paymentDoneButtonLabel: LocalizedStringResource {
            .init(
                "payment_done_button_label",
                defaultValue: "Done",
                table: "Settings",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Payment Done button label"
            )
        }
    }
}


#Preview(traits: .english, .loyalty) {
    
    NavigationStack {
        PaymentMethodListScreen()
    }
}



