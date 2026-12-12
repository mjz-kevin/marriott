//
//  SwiftUIView.swift
//  MarriottTrips
//
//  Created by Alan Downs on 5/8/25.
//

import SwiftUI
import CommonUI

struct CheckOutScreen: View {
    @Environment(DataStore.self) private var dataStore: DataStore
    @Environment(Trip.self) private var trip: Trip
    @Environment(\.authEnvironment) private var authEnvironment
    @Environment(\.hotelBrand) private var brandColor
    @Environment(\.navControl) var navControl
    
    @State private var email: String = ""
    @State private var emailErrorMessage: String? = nil
    @State private var useLocalCurrency: Bool = false
    @State private var currencySelection: Stay.CurrencyInfo.Option?
    @State private var showError: Bool = false
    @UserPreferences(CurrencyPreferences.self) private var currencyPreferences
    @State private var scrollOffset: CGFloat = 0
    
    var hotelCurrency: String {
        return trip.property.currency ?? "USD"
    }

    var checkoutTime: LocalTime {
        trip.stay.checkOut.estimatedDepartureTime ?? trip.property.checkOutTime ?? (try! LocalTime(hour: 12, minute: 0))
    }
    
    var emailIsValid: Bool {
        email.isEmpty == false && emailErrorMessage == nil
    }
    
    var phone: String {
        trip.guestInfo.primaryGuest.phoneNumber ?? ""
    }
    
    var body: some View {
        ScrollView(showsIndicators: false) {
            VStack {
                checkoutView
                    .padding(.horizontal, .spaceRole.appMargin)
                    .padding(.top, .space.demiXLarge)
                
                CurrencySelectionView(currencyOption: $currencySelection)
            }
        }
        .background(.theme.background.base)
        .footerButton(Localizable.checkOutTitle, isDisabled: .constant(emailIsValid == false)) {
            await checkOut()
        }
        .overlay(errorToast)
        .task {
            email = trip.guestInfo.primaryGuest.email ?? dataStore.loyaltyInfo?.contactInfo?.email ?? ""

            // Pre-select currency based on user's saved preference
            if let preferred = currencyPreferences.preferredCurrencyCode {
                if let alternate = trip.stay.currency.alternate, preferred == alternate.code {
                    currencySelection = alternate
                } else if preferred == Stay.CurrencyInfo.Option.local.code {
                    currencySelection = .local
                }
            }
        }
        .loadTask(id: trip.id) {
            try await dataStore.send(
                action: .updateTrip(
                    trip,
                    segments: .checkOutScreen
                ),
                requestId: "CheckOutScreen - fetch - \(trip.confirmationNumber)"
            )
        }
        .onScrollOffsetChange { scrollOffset = $0 }
        .collapsibleHeaderSimple(title: String(localized: Localizable.checkOutTitle), scrollOffset: $scrollOffset)
        .trackViewAnalytics(for: .onAppear) {
            TripsAnalytics.TripsCheckOut.screenViewed
        }
    }
    
    var checkoutView: some View {
        VStack {
            Text(Localizable.checkOutContent)
                .textStyle(.subtitleMedium)
                .foregroundStyle(.theme.text.default)
                .frame(maxWidth: .infinity, alignment: .leading)
//                .padding(.top, SpaceToken.demiXLarge.size)
            
            VStack(alignment: .leading, spacing: 9) {
                Text(Localizable.checkOutTimeLabel)
                    .textStyle(.overline)
                    .foregroundStyle(.theme.text.alternate)
                Group {
                    Text(checkoutTime, format: .localTime.hourMinute)
                }
                .textStyle(.subtitleLarge)
                .foregroundStyle(.theme.text.default)
            }
            .padding(.top, .space.large)
            .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .leading)
            
            TextInput(Localizable.emailPlaceholder, text: $email, errorMessage: emailErrorMessage)
                .onChange(of: email) {
                    validateEmailInput()
                }
                .padding(.top, .space.demiXLarge)
                .padding(.bottom, .space.large)
                .accessibilityIdentifier("emailField")
        }
    }
    
    @ViewBuilder var errorToast: some View {
        if showError {
            VStack(alignment: .center) {
                HStack(alignment: .top, spacing: .space.large) {
                    Image.icon(.system(type: .alert))
                        .resizable()
                        .frame(width: 24, height: 24)
                        .foregroundStyle(.theme.icon.actionInverse)
                    
                    Text(Localizable.errorToastText)
                        .textStyle(.bodySmall)
                        .foregroundStyle(.theme.text.defaultInverse)
                        .multilineTextAlignment(.leading)
                        .frame(maxWidth: .infinity)
                    
                    Button {
                        showError = false
                    } label: {
                        Image.icon(.system(type: .clear))
                            .resizable()
                            .frame(width: 24, height: 24)
                            .foregroundStyle(.theme.icon.actionInverse)
                    }
                }
                .padding(.space.large)
            }
            .background(.theme.errorAttentionSuccess.messageBackgroundError)
            .cornerRadius(.borderRadius.medium)
            .frame(height: 72)
            .padding(.horizontal, .space.xLarge)
            .padding(.bottom, 170)
            .shadow(color: .black.opacity(0.07), radius: 10, x: 0, y: 4)
            .accessibilityIdentifier("checkoutErrorToast")
        } else {
            EmptyView()
        }
    }
    
    func checkOut() async {
        guard emailErrorMessage == nil else { return }
        
        do {
            // Update the user's currency preference if a selection was made
            if let currencySelection {
                currencyPreferences.preferredCurrencyCode = currencySelection.code
            }
            
            let selectedCurrencyCode = trip.stay.currency.isChangeAllowed ? currencySelection?.code ?? Stay.CurrencyInfo.Option.local.code : nil
            try await dataStore.send(
                action: .checkOut(trip, departureTime: checkoutTime, currencyOption: selectedCurrencyCode, email: email, phone: phone),
                requestId: "CheckOutScreen - check out - \(trip.confirmationNumber)"
            )
            navControl.push(TripDestination.checkOutConfirmation(email: email))
        } catch {
            showError = true
        }
    }
    
    func validateEmailInput() {
        guard email.isEmpty == false else {
            emailErrorMessage = nil
            return
        }
        
        if email.range(of: "^.+@([A-Za-z0-9-]+\\.)+[A-Za-z]{2}[A-Za-z]*$", options: .regularExpression) == nil {
            emailErrorMessage = String(localized: Localizable.emailErrorText)
        } else {
            emailErrorMessage = nil
        }
    }
}

extension CheckOutScreen {
    struct Localizable {
        
        static var checkOutTitle: LocalizedStringResource {
            return .init(
                "check_out_title",
                defaultValue: "Check Out",
                table: "Check Out",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Check Out page title"
            )
        }
        
        static var checkOutContent: LocalizedStringResource {
            return .init(
                "check_out_content",
                defaultValue: "A copy of your bill will be sent to the email address shown below.",
                table: "Check Out",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Check Out page content"
            )
        }
        
        static var checkOutTimeLabel: LocalizedStringResource {
            return .init(
                "check_out_time_label",
                defaultValue: "CHECKOUT TIME",
                table: "Check Out",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Check Out Time label"
            )
        }
        
        static var emailPlaceholder: LocalizedStringResource {
            return .init(
                "check_out_email_placeholder",
                defaultValue: "EMAIL",
                table: "Check Out",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Check Out email placeholder"
            )
        }
        
        static var errorToastText: LocalizedStringResource {
            return .init(
                "check_out_error_text",
                defaultValue: "Unable to check out.",
                table: "Check Out",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Check Out Error Message"
            )
        }
        
        static var emailErrorText: LocalizedStringResource {
            return .init(
                "check_out_email_error_text",
                defaultValue: "Hmm, that's not quite right",
                table: "Check Out",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Check Out Email error text"
            )
        }
    }
}

#Preview("Check Out") {
    BonvoyNavigationStack {
        CheckOutScreen()
            .environment(DataStore.mockStore())
            .previewLocale(Locale.current.identifier, showControl: true)
            .trip(TripBuilder.checkOutEligible)
    }
}
