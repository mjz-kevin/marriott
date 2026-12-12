//
//  SwiftUIView.swift
//  MarriottTrips
//
//  Created by Alan Downs on 5/8/25.
//

import SwiftUI
import CommonUI

struct CheckOutConfirmationScreen: View {
    @Environment(\.colorTheme) var theme
    @Environment(\.navControl) var navControl
    @Environment(\.tripsPresenter) private var presenter
    @Environment(Trip.self) private var trip: Trip

    var email: String
    @State private var scrollOffset: CGFloat = 0
    
    var body: some View {
        ScrollView(showsIndicators: false) {
            VStack {
                checkoutConfirmationView
                    .padding(.horizontal, SpaceToken.appMargin.size)
                    .padding(.top, SpaceToken.demiXLarge.size)
            }
        }
        .background(theme.backgroundColor.baseBackground.colorValue)
        .onScrollOffsetChange { scrollOffset = $0 }
        .collapsibleHeaderSimple(title: String(localized: Localizable.confirmationTitle), scrollOffset: $scrollOffset)
        .safeAreaInset(edge: .bottom) {
            footerView
        }
    }
    
    var checkoutConfirmationView: some View {
        VStack {
            Text(Localizable.confirmationSubtitle)
                .textStyle(.subtitleMedium)
                .frame(maxWidth: .infinity, alignment: .leading)
            
            Divider()
                .padding(.top, SpaceToken.spaceLarge.size)
                .padding(.bottom, SpaceToken.demiXLarge.size)
            
            VStack(alignment: .leading, spacing: 9) {
                Text(CheckOutScreen.Localizable.emailPlaceholder)
                    .textStyle(.overline)
                    .foregroundStyle(theme.textColor.alternateText.colorValue)
                Text(email)
                    .textStyle(.formInputLarge)
            }
            .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .leading)
            .padding(.bottom, SpaceToken.spaceLarge.size)
            
            Text(Localizable.confirmationDescription)
                .textStyle(.bodySmall)
        }
        .foregroundStyle(theme.textColor.defaultText.colorValue)
    }
    
    var footerView: some View {
        VStack {
            Divider()

            PrimaryButton(CheckInConfirmationScreen.Localizable.doneButtonText, type: .large) {
                Task {
                    navControl.popToRoot()
                    try? await Task.sleep(for: .milliseconds(300))
                    presenter.scrollToTripCard(trip)
                }
            }
            .padding(.vertical, 16)
            .padding(.horizontal, SpaceToken.spaceXLarge.size)
            .accessibilityIdentifier("checkOutButton")
        }
    }
}

extension CheckOutConfirmationScreen {
    struct Localizable {
        
        static var confirmationTitle: LocalizedStringResource {
            return .init(
                "confirmation_title",
                defaultValue: "You're All Set",
                table: "Check Out Confirmation",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Check Out Confirmation page title"
            )
        }
        
        static var confirmationSubtitle: LocalizedStringResource {
            return .init(
                "confirmation_subtitle",
                defaultValue: "We hope you enjoyed your stay. Points and nights earned with this stay will be posted to your account within 72 hours.",
                table: "Check Out Confirmation",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Check Out Confirmation page subtitle"
            )
        }
        
        static var confirmationDescription: LocalizedStringResource {
            return .init(
                "confirmation_description",
                defaultValue: "It will take 3 to 7 business days to receive your hotel bill. To get it now, stop by the front desk.",
                table: "Check Out Confirmation",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Check Out Confirmation page description"
            )
        }
    }
}

#Preview("Check Out Confirmation") {
    BonvoyNavigationStack {
        CheckOutConfirmationScreen(email: "test@test.com")
            .previewLocale(Locale.current.identifier, showControl: true)
            .hotelBrand(.sheraton)        
    }
}
