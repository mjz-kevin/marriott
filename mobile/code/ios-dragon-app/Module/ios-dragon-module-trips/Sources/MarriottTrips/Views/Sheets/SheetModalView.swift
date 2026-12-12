//
//  File.swift
//  MarriottTrips
//
//  Created by Alan Downs on 3/27/25.
//

import SwiftUI
import CommonUI

extension SheetModalView {
    enum SheetType {
        case upcomingTripMissing
        case pastTripMissing
        case mobileKeyShowId
        case mobileKeyReady
        case mobileKeyPermissions
        case mobileKeyBluetoothOff
        case mobileKeySetPasscode
        case mobileKeySecureAccount
        case addReservationLogin
    }
}

struct SheetModalView: View {
    @Environment(DataStore.self) private var dataStore: DataStore
    @Environment(\.authEnvironment) private var authEnvironment
    @Environment(\.colorTheme) var theme: Theme
    @Environment(\.navControl) var navControl
    @Environment(\.hotelBrand) var hotelBrand
    
    var type: SheetType
    @Binding var isPresented: Bool
    
    var body: some View {
        VStack(alignment: .center) {
            VStack {
                /// needed because .sheetadaptable applies .sheetappearance for the drag bar but doesn't handle top padding
                Spacer(minLength: 20)
                
                switch type {
                case .upcomingTripMissing:
                    upcomingTripMissingView
                case .pastTripMissing:
                    pastTripMissingView
                case .mobileKeyShowId:
                    mobileKeyShowIdView
                case .mobileKeyReady:
                    mobileKeyReadyView
                case .mobileKeyPermissions:
                    mobileKeyPermissionsView
                case .mobileKeyBluetoothOff:
                    mobileKeyBluetoothOffView
                case .mobileKeySetPasscode:
                    mobileKeySetPasscodeView
                case .mobileKeySecureAccount:
                    mobileKeySecureAccountView
                case .addReservationLogin:
                    addReservationLoginView
                }
            }
        }
        .presentationCornerRadius(24)
    }
    
    var upcomingTripMissingView: some View {
        VStack {
            HStack {
                Spacer()
                    .frame(maxWidth: .infinity)
                
                Text(TripsMainScreen.Localizable.missingUpcomingStayLabel)
                    .textStyle(.subtitleMedium)
                    .foregroundColor(theme.textColor.defaultText.colorValue)
                    .fixedSize(horizontal: true, vertical: false)
                    .accessibilityIdentifier("tooltipSubtitle")
                
                HStack {
                    Spacer()
                    Icon.system(type: .clear).image
                        .resizable()
                        .frame(width: 24, height: 24)
                        .foregroundColor(theme.iconColor.iconDefault.colorValue)
                        .onTapGesture {
                            isPresented = false
                        }
                        .accessibilityIdentifier("dismissButton")
                }
                .frame(maxWidth: .infinity)

            }
            .frame(maxWidth: .infinity)
            .padding(.horizontal, 32)
            
            HorizontalDivider()
            
            VStack {
//                let upcomingTripText = """
//                When a trip isn't listed here, it's usually because:
//                    \u{2022} You were not signed in when you booked.
//                    \u{2022} It was booked on a third-party site. We’ll find your reservation, but it is ineligible to earn points.
//                """
                let upcomingTripText: LocalizedStringResource = """
                \(TripsMainScreen.Localizable.missingUpcomingSheetMessage)
                    \u{2022} \(TripsMainScreen.Localizable.missingUpcomingSheetMessageLine1)
                    \u{2022} \(TripsMainScreen.Localizable.missingUpcomingSheetMessageLine2)
                """
                Text(upcomingTripText)
                    .textStyle(.bodyMedium)
                    .foregroundColor(theme.textColor.defaultText.colorValue)
                    .multilineTextAlignment(.leading)
                    .accessibilityIdentifier("missingStayText")
                
                PrimaryButton(FindReservationScreen.Localizable.findReservationTitle) {
                    Task {
                        isPresented = false
                        navControl.push(TripsDestination.findReservation)
                    }
                }
                .padding(.vertical, .space.demiXLarge)
                .padding(.horizontal, 32)
                .accessibilityIdentifier("findReservationButton")
            }
            .padding(.horizontal, 32)
            .padding(.vertical, SpaceToken.spaceLarge.size)
        }
    }
    
    var pastTripMissingView: some View {
        VStack {
            HStack {
                Spacer()
                    .frame(maxWidth: .infinity)
                
                Text(TripsMainScreen.Localizable.missingPastStayLabel)
                    .textStyle(.subtitleMedium)
                    .foregroundColor(theme.textColor.defaultText.colorValue)
                    .fixedSize(horizontal: true, vertical: false)
                    .accessibilityIdentifier("tooltipSubtitle")
                
                HStack {
                    Spacer()
                    Icon.system(type: .clear).image
                        .resizable()
                        .frame(width: 24, height: 24)
                        .foregroundColor(theme.iconColor.iconDefault.colorValue)
                        .onTapGesture {
                            isPresented = false
                        }
                        .accessibilityIdentifier("dismissButton")
                }
                .frame(maxWidth: .infinity)

            }
            .frame(maxWidth: .infinity)
            .padding(.horizontal, 32)
            
            HorizontalDivider()
            
            VStack(space: .demiXLarge) {
                Text(TripsMainScreen.Localizable.missingPastSheetMessage)
                    .textStyle(.bodyMedium)
                    .foregroundColor(theme.textColor.defaultText.colorValue)
                    .multilineTextAlignment(.leading)
                    .accessibilityIdentifier("missingStayText")
                
                TertiaryButton(TripsMainScreen.Localizable.findAStayButtonLabel, type: .rightIcon(icon: .system(type: .arrow_forward))) {
                    isPresented = false
                    if let url = URL(string: "https://www.marriott.com/loyalty/myAccount/missingStayRequest.mi") {
                        navControl.push(TripsDestination.webView(url: url))
                    }
                }
                .frame(maxWidth: .infinity, alignment: .leading)
                .accessibilityIdentifier("findMissingStayButton")
            }
            .padding(.horizontal, 32)
            .padding(.vertical, SpaceToken.spaceLarge.size)
        }
        .trackViewAnalytics(for: .onAppear) {
            TripsAnalytics.TripsMissingStay.screenViewed
        }
    }
    
    var mobileKeyShowIdView: some View {
        VStack {
            HStack {
                Spacer()
                
                Icon.system(type: .clear).image
                    .resizable()
                    .frame(width: 24, height: 24)
                    .foregroundColor(theme.iconColor.iconDefault.colorValue)
                    .onTapGesture {
                        isPresented = false
                    }
            }
            .frame(maxWidth: .infinity)
            .padding(.horizontal, 32)
            
            VStack(space: .spaceLarge) {
                Icon.hospitality(type: .identification_card).image
                    .resizable()
                    .frame(width: 48, height: 48)
                    .foregroundColor(hotelBrand?.category(.brandIcon) ?? theme.iconColor.iconDefault.colorValue)
                
                Text(TripsMainScreen.Localizable.mobileKeyShowId)
                    .textStyle(.titleSmall)
                    .foregroundColor(theme.textColor.defaultText.colorValue)
                
                Text(TripsMainScreen.Localizable.mobileKeyShowIdBody)
                    .textStyle(.bodyMedium)
                    .foregroundColor(theme.textColor.defaultText.colorValue)
                
                PrimaryButton(TripsMainScreen.Localizable.mobileKeyGotItButtonLabel) {
                    isPresented = false
                }
                .padding(.vertical, SpaceToken.demiXLarge.size)
            }
            .multilineTextAlignment(.center)
            .padding(.horizontal, 32)
            .padding(.vertical, SpaceToken.spaceLarge.size)
        }
    }
    
    var mobileKeyReadyView: some View {
        VStack {
            HStack {
                Spacer()
                
                Icon.system(type: .clear).image
                    .resizable()
                    .frame(width: 24, height: 24)
                    .foregroundColor(theme.iconColor.iconDefault.colorValue)
                    .onTapGesture {
                        isPresented = false
                    }
            }
            .frame(maxWidth: .infinity)
            .padding(.horizontal, 32)
            
            VStack(space: .spaceLarge) {
                Icon.hospitality(type: .keyless_entry).image
                    .resizable()
                    .frame(width: 48, height: 48)
                    .foregroundColor(hotelBrand?.category(.brandIcon) ?? theme.iconColor.iconDefault.colorValue)
                
                Text(TripsMainScreen.Localizable.mobileKeyReadyTitle)
                    .textStyle(.titleSmall)
                    .foregroundColor(theme.textColor.defaultText.colorValue)
                
                Text(TripsMainScreen.Localizable.mobileKeyReadyBody)
                    .textStyle(.bodyMedium)
                    .foregroundColor(theme.textColor.defaultText.colorValue)
                
                PrimaryButton(TripsMainScreen.Localizable.viewMobileKeyButtonLabel) {
                    // TODO: present Mobile Key View
                }
                .padding(.vertical, SpaceToken.demiXLarge.size)
            }
            .multilineTextAlignment(.center)
            .padding(.horizontal, 32)
            .padding(.vertical, SpaceToken.spaceLarge.size)
        }
    }
    
    var mobileKeyPermissionsView: some View {
        VStack {
            HStack {
                Spacer()
                
                Icon.system(type: .clear).image
                    .resizable()
                    .frame(width: 24, height: 24)
                    .foregroundColor(theme.iconColor.iconDefault.colorValue)
                    .onTapGesture {
                        isPresented = false
                    }
            }
            .frame(maxWidth: .infinity)
            .padding(.horizontal, 32)
            
            VStack(space: .spaceLarge) {
                Icon.hospitality(type: .keyless_entry).image
                    .resizable()
                    .frame(width: 48, height: 48)
                    .foregroundColor(hotelBrand?.category(.brandIcon) ?? theme.iconColor.iconDefault.colorValue)
                
                Text(TripsMainScreen.Localizable.mobileKeyPermissionsTitle)
                    .textStyle(.titleSmall)
                    .foregroundColor(theme.textColor.defaultText.colorValue)
                
                Text(TripsMainScreen.Localizable.mobileKeyPermissionsBody)
                    .textStyle(.bodyMedium)
                    .foregroundColor(theme.textColor.defaultText.colorValue)
                
                PrimaryButton(TripsMainScreen.Localizable.goToSettingsButtonLabel) {
                    if let url = URL(string: UIApplication.openSettingsURLString), UIApplication.shared.canOpenURL(url) {
                        UIApplication.shared.open(url, options: [:], completionHandler: nil)
                    }
                }
                .padding(.vertical, SpaceToken.demiXLarge.size)
            }
            .multilineTextAlignment(.center)
            .padding(.horizontal, 32)
            .padding(.vertical, SpaceToken.spaceLarge.size)
        }
    }
    
    var mobileKeyBluetoothOffView: some View {
        VStack {
            HStack {
                Spacer()
                
                Icon.system(type: .clear).image
                    .resizable()
                    .frame(width: 24, height: 24)
                    .foregroundColor(theme.iconColor.iconDefault.colorValue)
                    .onTapGesture {
                        isPresented = false
                    }
            }
            .frame(maxWidth: .infinity)
            .padding(.horizontal, 32)
            
            VStack(space: .spaceLarge) {
                Icon.system(type: .bluetooth).image
                    .resizable()
                    .frame(width: 48, height: 48)
                    .foregroundColor(hotelBrand?.category(.brandIcon) ?? theme.iconColor.iconDefault.colorValue)
                
                Text(TripsMainScreen.Localizable.enableBlueToothTitle)
                    .textStyle(.titleSmall)
                    .foregroundColor(theme.textColor.defaultText.colorValue)
                
                Text(TripsMainScreen.Localizable.enableBluetoothBody)
                    .textStyle(.bodyMedium)
                    .foregroundColor(theme.textColor.defaultText.colorValue)
                
                PrimaryButton(TripsMainScreen.Localizable.mobileKeyGotItButtonLabel) {
                    isPresented = false
                }
                .padding(.vertical, SpaceToken.demiXLarge.size)
            }
            .multilineTextAlignment(.center)
            .padding(.horizontal, 32)
            .padding(.vertical, SpaceToken.spaceLarge.size)
        }
    }
    
    var mobileKeySetPasscodeView: some View {
        VStack {
            HStack {
                Spacer()
                
                Icon.hospitality(type: .shield).image
                    .resizable()
                    .frame(width: 24, height: 24)
                    .foregroundColor(theme.iconColor.iconDefault.colorValue)
                    .onTapGesture {
                        isPresented = false
                    }
            }
            .frame(maxWidth: .infinity)
            .padding(.horizontal, 32)
            
            VStack(space: .spaceLarge) {
                Icon.system(type: .bluetooth).image
                    .resizable()
                    .frame(width: 48, height: 48)
                    .foregroundColor(hotelBrand?.category(.brandIcon) ?? theme.iconColor.iconDefault.colorValue)
                
                Text(TripsMainScreen.Localizable.mobileKeySetPasscodeTitle)
                    .textStyle(.titleSmall)
                    .foregroundColor(theme.textColor.defaultText.colorValue)
                
                Text(TripsMainScreen.Localizable.mobileKeySetPasscodeBody)
                    .textStyle(.bodyMedium)
                    .foregroundColor(theme.textColor.defaultText.colorValue)
                
                PrimaryButton(TripsMainScreen.Localizable.mobileKeyGotItButtonLabel) {
                    isPresented = false
                }
                .padding(.vertical, SpaceToken.demiXLarge.size)
            }
            .multilineTextAlignment(.center)
            .padding(.horizontal, 32)
            .padding(.vertical, SpaceToken.spaceLarge.size)
        }
    }
    
    var mobileKeySecureAccountView: some View {
        VStack {
            HStack {
                Spacer()
                
                Icon.hospitality(type: .shield).image
                    .resizable()
                    .frame(width: 24, height: 24)
                    .foregroundColor(theme.iconColor.iconDefault.colorValue)
                    .onTapGesture {
                        isPresented = false
                    }
            }
            .frame(maxWidth: .infinity)
            .padding(.horizontal, 32)
            
            VStack(space: .spaceLarge) {
                Icon.system(type: .bluetooth).image
                    .resizable()
                    .frame(width: 48, height: 48)
                    .foregroundColor(hotelBrand?.category(.brandIcon) ?? theme.iconColor.iconDefault.colorValue)
                
                Text(TripsMainScreen.Localizable.mobileKeySecureAccountTitle)
                    .textStyle(.titleSmall)
                    .foregroundColor(theme.textColor.defaultText.colorValue)
                
                Text(TripsMainScreen.Localizable.mobileKeySecureAccountBody)
                    .textStyle(.bodyMedium)
                    .foregroundColor(theme.textColor.defaultText.colorValue)
                
                PrimaryButton(TripsMainScreen.Localizable.turnOnButtonLabel) {
                    // TODO: link out to account/uxl?
                }
                .padding(.top, SpaceToken.demiXLarge.size)
                
                TertiaryButton(TripsMainScreen.Localizable.skipButtonLabel, type: .rightIcon(icon: .system(type: .arrow_forward))) {
                    isPresented = false
                }
            }
            .multilineTextAlignment(.center)
            .padding(.horizontal, 32)
            .padding(.vertical, SpaceToken.spaceLarge.size)
        }
    }
    
    var addReservationLoginView: some View {
        VStack {
            HStack {
                Spacer()
                
                Icon.system(type: .clear).image
                    .resizable()
                    .frame(width: 24, height: 24)
                    .foregroundColor(theme.iconColor.iconDefault.colorValue)
                    .onTapGesture {
                        isPresented = false
                    }
            }
            .frame(maxWidth: .infinity)
            .padding(.horizontal, 32)
            
            VStack(space: .spaceLarge) {
                Text(YourReservationScreen.Localizable.signedOutSheetTitle)
                    .textStyle(.titleSmall)
                    .foregroundColor(theme.textColor.defaultText.colorValue)
                
                Text(YourReservationScreen.Localizable.signedOutSheetBody)
                    .textStyle(.bodyMedium)
                    .foregroundColor(theme.textColor.defaultText.colorValue)
                
                HStack {
                    PrimaryButton(YourReservationScreen.Localizable.signedOutSheetJoinButton, type: .small) {
                        isPresented = false
                        authEnvironment.launchEnrollment()
                    }
                    
                    PrimaryButton(YourReservationScreen.Localizable.signedOutSheetSignInButton, type: .small, inverse: true) {
                        isPresented = false
                        authEnvironment.launchSignIn()
                    }
                }
                .padding(.vertical, SpaceToken.demiXLarge.size)
                
                TertiaryButton(YourReservationScreen.Localizable.signedOutSheetGuestButton) {
                    isPresented = false
                }
            }
            .multilineTextAlignment(.center)
            .padding(.horizontal, 32)
            .padding(.vertical, SpaceToken.spaceLarge.size)
        }
    }
    
}

#Preview {
    @Previewable @State var isPresented: Bool = false
    @Previewable @State var sheetType: SheetModalView.SheetType = .upcomingTripMissing
    @Previewable @State var environment = DataStore.mockStore()
    
    BonvoyNavigationStack {
        ZStack {
            Color.black.opacity(0.1)
            
            VStack {
                Picker(selection: $sheetType, label: Text("Sheet Type")) {
                    Text("Upcoming Trip Missing")
                        .tag(SheetModalView.SheetType.upcomingTripMissing)
                    Text("Past Trip Missing")
                        .tag(SheetModalView.SheetType.pastTripMissing)
                    Text("Mobile Key Show ID")
                        .tag(SheetModalView.SheetType.mobileKeyShowId)
                    Text("Mobile Key Ready")
                        .tag(SheetModalView.SheetType.mobileKeyReady)
                    Text("Mobile Key Permissions")
                        .tag(SheetModalView.SheetType.mobileKeyPermissions)
                    Text("Mobile Key Bluetooth Off")
                        .tag(SheetModalView.SheetType.mobileKeyBluetoothOff)
                    Text("Mobile Key Set Passcode")
                        .tag(SheetModalView.SheetType.mobileKeySetPasscode)
                    Text("Mobile Key Secure Account")
                        .tag(SheetModalView.SheetType.mobileKeySecureAccount)
                }
                .pickerStyle(.menu)
                
                Button {
                    isPresented = true
                } label: {
                    Text("Show")
                }
            }
            .ignoresSafeArea(.all)
            .sheetAdaptable(isPresented: $isPresented) {
                SheetModalView(type: sheetType, isPresented: $isPresented)
            }
            .previewFontLoading()
        }
    }
    .environment(environment)
}
