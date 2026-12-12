//
//  SwiftUIView.swift
//  MarriottTrips
//
//  Created by Alan Downs on 2/24/25.
//

import SwiftUI
import CommonUI

struct YourReservationScreen: View {
    
    @Environment(DataStore.self) private var dataStore: DataStore
    @Environment(\.authEnvironment) private var authEnvironment
    @Environment(\.colorTheme) var theme
    @Environment(\.hotelBrand) private var brandColor
    @Environment(\.navControl) var navControl
    @Environment(\.tripsPresenter) private var presenter
    @Environment(\.snackbar) private var snackbar
    @Environment(Trip.self) var trip

    @State private var isLoading: Bool = false
    @State private var showAuthSheet: Bool = false
    @State private var errorMessage: String? = nil
    @State private var scrollOffset: CGFloat = 0
    @State private var hasShownAlreadySavedMessage: Bool = false
    
    var loggedIn: Bool {
        dataStore.authenticationState.guestData != nil
    }
    
    var addedToProfile: Bool {
        guard loggedIn,
              let userRewardsNumber = dataStore.loyaltyInfo?.memberNumber,
              let tripRewardsNumber = trip.guestInfo.rewardsNumber,
              !tripRewardsNumber.isEmpty
        else { return false }

        return userRewardsNumber == tripRewardsNumber
    }

    var body: some View {
        VStack {
            VStack {
                headerView
                
                ScrollView(showsIndicators: false) {
                    reservationView
                    quickActionView
                    summaryOfChargesView
                    paymentInformationView
                }
                .contentMargins(SpaceToken.appMargin.size, for: .automatic)
            }
            
            Spacer()
            
            footerView
                .overlay(errorToast)
        }
        .navigationBarBackButtonHidden()
        .toolbar {
            ToolbarItem(placement: .topBarLeading) {
                Button {
                    navControl.pop()
                } label: {
                    Icon.system(type: .arrow_left).image
                        .resizable()
                        .frame(width: 24, height: 24)
                        .foregroundColor(theme.iconColor.iconDefault.colorValue)
                        .padding(.horizontal, SpaceToken.spaceLarge.size)
                }
            }
        }
        .sheetAdaptable(isPresented: $showAuthSheet) {
            SheetModalView(type: .addReservationLogin, isPresented: $showAuthSheet)
        }
        .loadTask(id: trip.id) {
            try await dataStore.send(
                action: .updateTrip(trip, segments: [.room, .pricing, .paymentMethod, .guestInfo], force: true),
                requestId: "YourReservationScreen - fetch - \(trip.confirmationNumber)"
            )
        }
        .onChange(of: addedToProfile) { _, isAdded in
            if isAdded && !hasShownAlreadySavedMessage {
                hasShownAlreadySavedMessage = true
                snackbar.show(
                    message: String(localized: Localizable.invalidTripError),
                    style: .standard,
                    duration: .interactive,
                    actions: [.dismiss]
                )
            }
        }
    }
    
    var headerView: some View {
        VStack(alignment: .leading, spacing: SpaceToken.spaceLarge.size) {
            Text(Localizable.yourReservationTitle)
                .textStyle(.titleSmall)
                .foregroundColor(theme.textColor.defaultText.colorValue)
                .accessibilityIdentifier("yourReservationHeader")
            
            Text(Localizable.yourReservationSubtitle)
                .textStyle(.subtitleMedium)
                .multilineTextAlignment(.leading)
                .foregroundStyle(theme.textColor.defaultText.colorValue)
                .accessibilityIdentifier("yourReservationBody")
        }
    }
    
    var reservationView: some View {
        VStack {
            // Property information
            if let property = trip.property.data {
                YourReservationPropertyHeaderView(contentType: .contactInformation)
                    .environment(property)
                    .padding(.vertical, SpaceToken.spaceLarge.size)
            }

            // Stay Information
            VStack(alignment: .leading, space: .spaceLarge) {
                Text(CheckInScreen.Localizable.confirmationNumberLabel)
                    .textStyle(.overline)
                    .foregroundStyle(theme.textColor.alternateText.colorValue)
                Text(trip.confirmationNumber)
                    .textStyle(.subtitleLarge)
                    .foregroundStyle(theme.textColor.defaultText.colorValue)
                Divider()
            }
            .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .leading)

            VStack(alignment: .leading, space: .spaceLarge) {
                Text(Localizable.stayInformationLabel)
                    .textStyle(.overline)
                    .foregroundStyle(theme.textColor.alternateText.colorValue)

                TripsListItem(titleContent: {
                    trip.localizations.stayDatesAndLengthText
                })

                TripsListItem(titleContent: {
                    trip.localizations.roomAndGuestCountText
                })

                TripsListItem(titleContent: {
                    Text(trip.room.nameAndDescription ?? "")
                })
            }
            .textStyle(.subtitleSmall)
            .foregroundStyle(theme.textColor.defaultText.colorValue)
            .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .leading)
            .padding(.vertical, SpaceToken.spaceLarge.size)

            Divider()
        }
    }
    
    var quickActionView: some View {
        LazyVGrid(columns: Array(repeating: GridItem(.flexible(), spacing: SpaceToken.spaceLarge.size), count: 2), spacing: SpaceToken.spaceLarge.size) {
//            quickActionItemView(icon: .icon(.system(type: .add_to_wallet)), title: Localizable.quickActionAddToWallet)
            
            AddToCalendarButton() {
                quickActionItemView(icon: .icon(.system(type: .add_to_calendar)), title: QuickAction.Localizable.tripCardAddToCalendar)
            }
            
//            TripShareLink {
//                quickActionItemView(icon: .icon(.system(type: .share)), title: TripsMainScreen.Localizable.tripCardShare)
//            }
            
            WishlistWrapperView(propertyId: trip.property.id ?? "") { isInWishlist, $showModal in
                quickActionItemView(icon: .icon(isInWishlist ? .system(type: .heart_filled) : .system(type: .heart_outline)), title: Localizable.quickActionSave)
                    .onTapGesture {
                        showModal = true
                    }
            }
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .center)
        .padding(.vertical, SpaceToken.spaceLarge.size)
    }
    
    func quickActionItemView(icon: Image, title: LocalizedStringResource) -> some View {
        VStack(alignment: .leading) {
            icon
                .resizable()
                .frame(width: 24, height: 24)
                .foregroundStyle(brandColor?.category(.brandIcon) ?? theme.iconColor.iconDefault.colorValue)
            Spacer()
            Text(title)
                .textStyle(.subtitleLarge)
                .multilineTextAlignment(.leading)
                .foregroundStyle(theme.textColor.defaultText.colorValue)
        }
        .padding(SpaceToken.spaceLarge.size)
        .frame(maxWidth: .infinity, minHeight: 108, maxHeight: .infinity, alignment: .leading)
        .background(theme.backgroundColor.cardBackground.colorValue)
        .cornerRadius(BorderStyleModifier.BorderRadius.borderRadiusLarge.radius)
        .shadow(color: .black.opacity(0.07), radius: 10, x: 0, y: 4)
        .border(color: theme.borderColor.cardBorderDefault.colorValue, borderStyle: .borderStyleSolid, borderWidth: .borderWidthThin, borderRadius: .borderRadiusLarge)
    }
    
    var summaryOfChargesView: some View {
        VStack {
            VStack(alignment: .leading, space: .spaceLarge) {
                Text(Localizable.summaryOfChargesLabel)
                    .textStyle(.overline)
                    .foregroundStyle(theme.textColor.alternateText.colorValue)

                ChargeSummary.ItemizedList()
            }
            .textStyle(.subtitleSmall)
            .foregroundStyle(theme.textColor.defaultText.colorValue)
            .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .leading)
            .padding(.vertical, SpaceToken.spaceLarge.size)

            Divider()
        }
    }
    
    var paymentInformationView: some View {
        VStack {
            VStack(alignment: .leading, space: .spaceLarge) {
                Text(Localizable.paymentInformationLabel)
                    .textStyle(.overline)
                    .foregroundStyle(theme.textColor.alternateText.colorValue)

                HStack {
                    creditCardImage(trip.paymentMethod.paymentType?.description ?? "")
                        .frame(width: 34.5, height: 24)
                    Text("**** \(trip.paymentMethod.creditCard.lastFourDigits ?? "")")
                        .textStyle(.subtitleLarge)
                        .foregroundStyle(theme.textColor.defaultText.colorValue)
                    Spacer()
                }
            }
            .textStyle(.subtitleSmall)
            .foregroundStyle(theme.textColor.defaultText.colorValue)
            .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .leading)
            .padding(.vertical, SpaceToken.spaceLarge.size)
        }
    }
    
    var footerView: some View {
        VStack {
            theme.uiElementsColor.divider.colorValue
                .frame(height: 1)
            
            if addedToProfile {
                PrimaryButton(Localizable.viewTripsButton, type: .large, isLoading: isLoading) {
                    isLoading = true

                    Task {
                        do {
                            try await dataStore.send(
                                action: .fetchTrips(category: .current, segments: .currentTripCard, force: true),
                                requestId: "YourReservationScreen - refresh current trips \(trip.confirmationNumber)"
                            )
                            isLoading = false
                            navControl.popToRoot()
                            try? await Task.sleep(for: .milliseconds(300))
                            presenter.scrollToTripCard(trip)
                        } catch {
                            isLoading = false
                            errorMessage = resolvedErrorMessage(from: error, fallback: Localizable.unableToAddError)
                        }
                    }
                }
                .padding(.vertical, 16)
                .padding(.horizontal, SpaceToken.spaceXLarge.size)
                .accessibilityIdentifier("viewTripsButton")
            } else {
                PrimaryButton(Localizable.addToTripsButton, type: .large, isLoading: isLoading) {
                    if loggedIn == false {
                        showAuthSheet = true
                    } else {
                        isLoading = true

                        Task {
                            do {
                                try await dataStore.send(
                                    action: .attachTripToProfile(
                                        tripId: trip.id,
                                        itemId: trip.itemId,
                                        propertyId: trip.property.id ?? "",
                                        orderRevisionNumber: trip.orderRevisionNumber,
                                        reservationRevisionNumber: trip.reservation.revisionNumber,
                                        requestedBy: trip.requestedBy,
                                        givenName: trip.guestInfo.primaryGuest.givenName,
                                        surname: trip.guestInfo.primaryGuest.surname
                                    ),
                                    requestId: "YourReservationScreen - attachTripToProfile \(trip.confirmationNumber)"
                                )
                                isLoading = false
                                navControl.popToRoot()
                                try? await Task.sleep(for: .milliseconds(300))
                                presenter.scrollToTripCard(trip)
                            } catch {
                                isLoading = false
                                errorMessage = resolvedErrorMessage(from: error, fallback: Localizable.unableToAddError)
                            }
                        }
                    }
                }
                .padding(.vertical, 16)
                .padding(.horizontal, SpaceToken.spaceXLarge.size)
                .accessibilityIdentifier("addToTripsButton")
            }
        }
    }

    @ViewBuilder var errorToast: some View {
        if let errorMessage {
            VStack(alignment: .center) {
                HStack(alignment: .top, spacing: SpaceToken.spaceLarge.size) {
                    Icon.system(type: .alert)
                        .image
                        .resizable()
                        .frame(width: 24, height: 24)
                        .foregroundColor(theme.iconColor.iconActionInverse.colorValue)

                    Text(errorMessage)
                        .textStyle(.bodySmall)
                        .foregroundColor(theme.textColor.defaultTextInverse.colorValue)
                        .multilineTextAlignment(.leading)
                        .frame(maxWidth: .infinity)

                    Button {
                        self.errorMessage = nil
                    } label: {
                        Icon.system(type: .clear)
                            .image
                            .resizable()
                            .frame(width: 24, height: 24)
                            .foregroundColor(theme.iconColor.iconActionInverse.colorValue)
                    }
                }
                .padding(SpaceToken.spaceLarge.size)
            }
            .background(theme.backgroundColor.messageBackgroundError.colorValue)
            .cornerRadius(BorderStyleModifier.BorderRadius.borderRadiusMedium.radius)
            .frame(height: 72)
            .padding(.horizontal, SpaceToken.spaceXLarge.size)
            .padding(.bottom, 170)
            .shadow(color: .black.opacity(0.07), radius: 10, x: 0, y: 4)
            .accessibilityIdentifier("reservationErrorToast")
        } else {
            EmptyView()
        }
    }

    func creditCardImage(_ cardTypeCode: String) -> Image? {
        guard let url = Bundle.main.url(forResource: "CommonUI_CommonUI", withExtension: "bundle"),
              let bundle = Bundle(url: url) else {
            return nil
        }
        
        switch CommonUI.CardType(rawValue: cardTypeCode) {
        case .visa:
            return Image("card_visa", bundle: bundle)
        case .amex:
            return Image("card_american_express", bundle: bundle)
        case .carteBlanche:
            return Image("card_carte_blanche", bundle: bundle)
        case .dinersClub:
            return Image("card_diners_club", bundle: bundle)
        case .enroute:
            return Image("card_enroute", bundle: bundle)
        case .masterCard:
            return Image("card_mastercard", bundle: bundle)
        case .airPlus:
            return Image("card_air_plus", bundle: bundle)
        case .discover:
            return Image("card_discover", bundle: bundle)
        case .unionPay:
            return Image("card_union_pay", bundle: bundle)
        case .creditBureau:
            return Image("card_jcb", bundle: bundle)
        case .marriottRewardsVisa:
            return Image("card_unidentified", bundle: bundle)
        case .coBrand:
            return Image("card_visa_boundless", bundle: bundle)
        case .unknown:
            return Image("card_unidentified", bundle: bundle)
        default:
            return Image("card_unidentified", bundle: bundle)
        }
    }

    private func resolvedErrorMessage(from error: Error, fallback: LocalizedStringResource) -> String {
        switch error {
        case UXLServiceError.responseError(_, let message):
            if let message, !message.isEmpty {
                return message
            }
        case let dataStoreError as DataStoreError:
            return dataStoreError.description
        default:
            break
        }
        return String(localized: fallback)
    }
}

extension YourReservationScreen {
    struct Localizable {
        
        static var yourReservationTitle: LocalizedStringResource {
            return .init(
                "your_reservation_title",
                defaultValue: "Your Reservation",
                table: "Your Reservation",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Your Reservation title"
            )
        }
        
        static var yourReservationSubtitle: LocalizedStringResource {
            return .init(
                "your_reservation_subtitle",
                defaultValue: "This stay can be added to Trips for easy access anytime.",
                table: "Your Reservation",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Your Reservation subtitle"
            )
        }
        
        static var stayInformationLabel: LocalizedStringResource {
            return .init(
                "stay_information_label",
                defaultValue: "STAY INFORMATION",
                table: "Your Reservation",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Stay Information label"
            )
        }
        
        static var summaryOfChargesLabel: LocalizedStringResource {
            return .init(
                "summary_of_charges_label",
                defaultValue: "SUMMARY OF CHARGES",
                table: "Your Reservation",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Summary of Charges label"
            )
        }
        
        static var quickActionAddToWallet: LocalizedStringResource {
            return .init(
                "quick_action_add_to_wallet",
                defaultValue: "Add to Wallet",
                table: "Your Reservation",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Your Reservation quick action add to wallet"
            )
        }
        
        static var quickActionSave: LocalizedStringResource {
            return .init(
                "quick_action_save",
                defaultValue: "Save",
                table: "Your Reservation",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Your Reservation quick action save"
            )
        }
        
        static var totalStayLabel: LocalizedStringResource {
            return .init(
                "total_stay_label",
                defaultValue: "Total Stay",
                table: "Your Reservation",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Your Reservation total stay label"
            )
        }
        
        static var paymentInformationLabel: LocalizedStringResource {
            return .init(
                "payment_information_label",
                defaultValue: "PAYMENT INFORMATION",
                table: "Your Reservation",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Payment Information label"
            )
        }
        
        static var viewTripsButton: LocalizedStringResource {
            return .init(
                "view_trips_button",
                defaultValue: "View Trips",
                table: "Your Reservation",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "View Trips button"
            )
        }
        
        static var addToTripsButton: LocalizedStringResource {
            return .init(
                "add_to_trips_button",
                defaultValue: "Add to Trips",
                table: "Your Reservation",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Add to Trips button"
            )
        }
        
        static var invalidTripError: LocalizedStringResource {
            return .init(
                "invalid_trip_error_message",
                defaultValue: "This reservation is already saved to your profile.",
                table: "Your Reservation",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Invalid Trip Error message"
            )
        }
        
        static var unableToAddError: LocalizedStringResource {
            return .init(
                "unable_to_add_error_message",
                defaultValue: "Unable to add reservation.",
                table: "Your Reservation",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Unable to add Error message"
            )
        }
        
        static var signedOutSheetTitle: LocalizedStringResource {
            return .init(
                "signed_out_sheet_title",
                defaultValue: "Before we continue...",
                table: "Your Reservation",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Signed out sheet title"
            )
        }
        
        static var signedOutSheetBody: LocalizedStringResource {
            return .init(
                "signed_out_sheet_body",
                defaultValue: "Sign in or join to add this reservation to your profile",
                table: "Your Reservation",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Signed out sheet body"
            )
        }
        
        static var signedOutSheetJoinButton: LocalizedStringResource {
            return .init(
                "signed_out_sheet_join_button",
                defaultValue: "Join",
                table: "Your Reservation",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Signed out sheet join button"
            )
        }
        
        static var signedOutSheetSignInButton: LocalizedStringResource {
            return .init(
                "signed_out_sheet_sign_in_button",
                defaultValue: "Sign In",
                table: "Your Reservation",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Signed out sheet Sign In button"
            )
        }
        
        static var signedOutSheetGuestButton: LocalizedStringResource {
            return .init(
                "signed_out_sheet_guest_button",
                defaultValue: "Continue as guest",
                table: "Your Reservation",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Signed out sheet Guest button"
            )
        }
    }
}

#Preview(traits: .chinese) {
    BonvoyNavigationStack {
        YourReservationScreen()
            .previewFontLoading()
            .environment(DataStore.mockStore())
            .trip(TripBuilder.dayOfArrival)
            .environment(\.hotelBrand, .cityExpress)
    }
}
