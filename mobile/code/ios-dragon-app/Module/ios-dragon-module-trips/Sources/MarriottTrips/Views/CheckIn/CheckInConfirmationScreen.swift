//
//  CheckInConfirmationScreen.swift
//  MarriottTrips
//
//  Created by Leo Yang on 4/25/25.
//

import CommonUI
import SwiftUI

/// https://www.figma.com/design/yqBK2HQexHrxhPx8ZNuA4H/Trips-CN-App?node-id=2073-67463&t=TBmZ5n2g0xTzOqaG-0
struct CheckInConfirmationScreen: View {
    @Environment(DataStore.self) private var dataStore: DataStore
    @Environment(Trip.self) private var trip: Trip
    @Environment(\.colorTheme) var theme
    @Environment(\.hotelBrand) private var hotelBrand
    @Environment(\.navControl) private var navControl
    @Environment(\.tripsPresenter) private var presenter
    @Environment(\.mobileConfig) private var mobileConfig
    @State private var scrollOffset: CGFloat = 0
    @State private var showCallUsDialog: Bool = false
    @State private var showGetDirectionsDialog: Bool = false

    let manifest: CheckInManifest
    
    var addressLine1: String {
        trip.property.address.line1 ?? ""
    }
    
    var addressLine2: String {
        var combinedAddress = ""
        combinedAddress += trip.property.address.city ?? ""
        combinedAddress += " "
        combinedAddress += trip.property.address.stateProvince?.description ?? ""
        combinedAddress += "\n"
        combinedAddress += trip.property.address.country?.description ?? ""
        
        return combinedAddress
    }
    
    var arrivalTimeFormatted: String? {
        return manifest.arrivalTime.formatted(.hourMinute)
    }
    
    var lateCheckoutFormatted: String? {
        guard let checkoutTime = manifest.checkoutTime else { return nil }
        return "\(String(localized: Localizable.confirmationRequested)) \(checkoutTime.formatted(.hourMinute))"
    }
    
    var mobileKeyFormatted: String {
        if manifest.useMobileKey {
            return String(localized: Localizable.confirmationRequested)
        } else {
            return String(localized: Localizable.confirmationNotRequested)
        }
    }
    
    var parkingFormatted: String {
        manifest.parking.description ?? "N/A"
    }
    
    var memberTierName: LocalizedStringResource {
        dataStore.memberTierName
    }
    
    var pointsBonusDesc: LocalizedStringResource? {
        let percent: String
        switch dataStore.loyaltyInfo?.tierLevel {
        case .silver: percent = "10%"
        case .gold: percent = "25%"
        case .platinum: percent = "50%"
        case .ambassador: percent = "75%"
        default: return nil
        }
        return .CheckInConfirmation.bonusPointsText(percent)
    }
    
    var benefitIconColor: Color {
        dataStore.loyaltyInfo?.tierLevel.tintColor() ?? theme.iconColor.iconDefault.colorValue
    }
    
    var isComplimentaryUpgradeEligible: Bool {
        dataStore.checkComplimentaryUpgradeEligible(for: trip)
    }
    
    var isPriorityLateCheckOutEligible: Bool {
        dataStore.isUserEligibleForPriorityLateCheckout && trip.isTripEligibleForLateCheckout
    }
    
    var currencyOptionFormatted: String {
        if manifest.currency == .local {
            if let currencyCode = trip.property.currency {
                return "\(String(localized: Localizable.currencyLocalLabel)) (\(currencyCode))"
            } else {
                return String(localized: Localizable.currencyLocalLabel)
            }
        } else {
            return String(localized: Localizable.currencyAlternateLabel)
        }
    }
    
    var body: some View {
        ScrollView(showsIndicators: false) {
            VStack(alignment: .leading, spacing: .space.demiXLarge) {
                Text(Localizable.benefitsText(memberTierName.toString()))
                    .textStyle(.bodySmall)
                    .foregroundStyle(.theme.text.default)
                
                benefitsSection
                HorizontalDivider()
                
                VStack(alignment: .leading, spacing: .space.large) {
                    descriptionSection
                    HorizontalDivider()
                    confirmationNumberSection
                    HorizontalDivider()
                    yourStaySection
                }
                
                Spacer(minLength: 20)
            }
        }
        .padding(.horizontal, .spaceRole.appMargin)
        .background(.theme.background.content)
        .onScrollOffsetChange { scrollOffset = $0 }
        .collapsibleHeaderSimple(title: String(localized: Localizable.confirmationTitle), scrollOffset: $scrollOffset)
        .navigationBarBackButtonHidden()
        .safeAreaInset(edge: .bottom) {
            VStack(alignment: .leading, spacing: 0) {
                HorizontalDivider()
                PrimaryButton(Localizable.doneButtonText) {
                    Task {
                        navControl.popToSubpath(tag: "TripDetailsWillCheckin")
                    }
                }
                .padding(.vertical, .spaceRole.cardMarginDefault)
                .padding(.horizontal, .spaceRole.appMargin)
            }
            .background(.theme.background.content)
        }
        .confirmationDialog(
            Text(QuickAction.callUs.title),
            isPresented: $showCallUsDialog,
            titleVisibility: .visible
        ) {
            if let phoneNumber = trip.property.phoneNumber {
                Button("\(phoneNumber)") {
                    callPhone(phoneNumber)
                }
            }
        }
        .openInMaps(isPresent: $showGetDirectionsDialog, location: trip.property.mapLocationInfo)
    }
    
    var benefitsSection: some View {
        VStack(alignment: .leading, spacing: .space.medium) {
            HStack(alignment: .center, spacing: .space.large) {
                Image(icon: .hospitality(type: .wifi))
                    .constrain(width: 24, height: 24)
                    .foregroundStyle(benefitIconColor)
                Text(Localizable.wifiText)
                Spacer()
            }
            
            if let pointsBonusDesc {
                HStack(alignment: .center, spacing: .space.large) {
                    Image(icon: .loyalty(type: .more_points_on_stays))
                        .constrain(width: 24, height: 24)
                        .foregroundStyle(benefitIconColor)
                    Text(pointsBonusDesc)
                    Spacer()
                }
            }
            
            if isComplimentaryUpgradeEligible {
                HStack(alignment: .top, spacing: .space.large) {
                    Image(icon: .loyalty(type: .all_suite_room))
                        .constrain(width: 24, height: 24)
                        .foregroundStyle(benefitIconColor)
                    Text(.CheckIn.checkInBenefitComplimentaryUpgradeBody)
                    Spacer()
                }
            }
            
            if isPriorityLateCheckOutEligible {
                HStack(alignment: .center, spacing: .space.large) {
                    Image(icon: .loyalty(type: .priority_late_checkout))
                        .constrain(width: 24, height: 24)
                        .foregroundStyle(benefitIconColor)
                    Text(.CheckInConfirmation.priorityLateCheckout)
                    Spacer()
                }
            }
        }
        .textStyle(.subtitleSmall)
        .foregroundStyle(.theme.text.default)
    }
    
    var descriptionSection: some View {
        makeSectionView(
            header: String(localized: Localizable.directionsLabel),
            body: TripsListInlineAddress(address1: addressLine1, address2: addressLine2, phoneNumber: trip.property.phoneNumber ?? "", showCallUsDialog: $showCallUsDialog, showGetDirectionsDialog: $showGetDirectionsDialog)
        )
    }
    
    var confirmationNumberSection: some View {
        makeSectionView(
            header: String(localized: Localizable.confirmationNumberLabel),
            body: confirmationNumberSectionBody,
            space: .spaceSmall
        )
    }
    
    var yourStaySection: some View {
        makeSectionView(
            header: String(localized: Localizable.aboutYourStayLabel),
            body: yourStaySectionBody
        )
    }
    
    func makeSectionView(header: String, body: some View, space: SpaceToken = .spaceLarge) -> some View {
        VStack(alignment: .leading, spacing: space.size) {
            Text(header)
                .textCase(.uppercase)
                .textStyle(.overline)
                .foregroundStyle(.theme.text.alternate)
            
            body
        }
    }
    
    var confirmationNumberSectionBody: some View {
        Text(trip.confirmationNumber)
            .textStyle(.subtitleMedium)
            .padding(.top, .space.small)
    }
    
    var roomLabel: String? {
        trip.room.fullDisplayText
    }
    
    
    var roomLineText: Text {
        Text(trip.room.fullDisplayText ?? "")
    }
    
    
    var yourStaySectionBody: some View {
        VStack(alignment: .leading, spacing: .space.medium) {
            Group {
                trip.localizations.stayDatesAndLengthText
                trip.localizations.roomAndGuestCountText
                roomLineText
            }
            .textStyle(.subtitleSmall)
            .foregroundStyle(.theme.text.alternate)
            
            if let arrivalTimeFormatted {
                HStack(space: .spaceLarge) {
                    Text(CheckInScreen.Localizable.arrivalTimeHeader)
                        .textStyle(.labelSmall)
                        .foregroundStyle(theme.textColor.alternateText.colorValue)
                        .frame(maxWidth: .infinity, alignment: .leading)
                    Spacer()
                    Text(arrivalTimeFormatted)
                        .textStyle(.labelSmall)
                        .foregroundStyle(theme.textColor.defaultText.colorValue)
                        .frame(alignment: .trailing)
                }
            }
            
            if let lateCheckoutFormatted {
                HStack(space: .spaceLarge) {
                    Text(CheckInScreen.Localizable.checkOutHeader)
                        .textStyle(.labelSmall)
                        .foregroundStyle(theme.textColor.alternateText.colorValue)
                        .frame(maxWidth: .infinity, alignment: .leading)
                    Spacer()
                    Text(lateCheckoutFormatted)
                        .textStyle(.labelSmall)
                        .foregroundStyle(theme.textColor.defaultText.colorValue)
                        .frame(alignment: .trailing)
                }
            }
            
            // CNAPP-4744 comment out mobile key related text for future usage
//            HStack(space: .spaceLarge) {
//                Text(CheckInScreen.Localizable.mobileKeyHeader)
//                    .textStyle(.labelSmall)
//                    .foregroundStyle(theme.textColor.alternateText.colorValue)
//                    .frame(maxWidth: .infinity, alignment: .leading)
//                Spacer()
//                Text(mobileKeyFormatted)
//                    .textStyle(.labelSmall)
//                    .foregroundStyle(theme.textColor.defaultText.colorValue)
//                    .frame(alignment: .trailing)
//            }
            
            HStack(space: .spaceLarge) {
                Text(Localizable.parkingLabel)
                    .textStyle(.labelSmall)
                    .foregroundStyle(theme.textColor.alternateText.colorValue)
                    .frame(maxWidth: .infinity, alignment: .leading)
                Spacer()
                Text(parkingFormatted)
                    .textStyle(.labelSmall)
                    .foregroundStyle(theme.textColor.defaultText.colorValue)
                    .frame(alignment: .trailing)
            }
            
            HStack(space: .spaceLarge) {
                Text(CheckInScreen.Localizable.currencySectionTitle)
                    .textStyle(.labelSmall)
                    .foregroundStyle(theme.textColor.alternateText.colorValue)
                    .frame(maxWidth: .infinity, alignment: .leading)
                Spacer()
                Text(currencyOptionFormatted)
                    .textStyle(.labelSmall)
                    .foregroundStyle(theme.textColor.defaultText.colorValue)
                    .frame(alignment: .trailing)
            }
        }
    }
    
    private func callPhone(_ phoneNumber: String) {
        guard let url = URL(string: "tel://\(phoneNumber)"),
              UIApplication.shared.canOpenURL(url) else { return }
        UIApplication.shared.open(url)
    }


}

extension CheckInConfirmationScreen {
    struct Localizable {
        
        static var confirmationTitle: LocalizedStringResource {
            return .init(
                "confirmation_title",
                defaultValue: "You're Checked In",
                table: "Check In Confirmation",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Check In Confirmation title"
            )
        }
        
        static var confirmationRequested: LocalizedStringResource {
            return .init(
                "confirmation_requested_status",
                defaultValue: "Requested",
                table: "Check In Confirmation",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Check In Confirmation Requested status"
            )
        }
        
        static var confirmationNotRequested: LocalizedStringResource {
            return .init(
                "confirmation_not_requested_status",
                defaultValue: "Not Requested",
                table: "Check In Confirmation",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Check In Confirmation Not Requested status"
            )
        }
        
        static var parkingInfoNone: LocalizedStringResource {
            return .init(
                "parking_info_none",
                defaultValue: "None",
                table: "Check In Confirmation",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Check In Confirmation Parking - None"
            )
        }
        
        static var parkingInfoSelf: LocalizedStringResource {
            return .init(
                "parking_info_self",
                defaultValue: "Self Parking (Free)",
                table: "Check In Confirmation",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Check In Confirmation Parking - Self Parking"
            )
        }
        
        static var parkingInfoValet: LocalizedStringResource {
            return .init(
                "parking_info_valet",
                defaultValue: "7 USD/Day",
                table: "Check In Confirmation",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Check In Confirmation Parking - Valet"
            )
        }
        
        static var currencyLocalLabel: LocalizedStringResource {
            return .init(
                "currency_local_label",
                defaultValue: "LOCAL",
                table: "Check In Confirmation",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Currency Local label"
            )
        }
        
        static var currencyAlternateLabel: LocalizedStringResource {
            return .init(
                "currency_alternate_label",
                defaultValue: "ALTERNATE",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Currency Alternate label"
            )
        }
        
        static func benefitsText(_ tier: String) -> LocalizedStringResource {
            return .init(
                "enjoy_benefits_text",
                defaultValue: "Enjoy your \(tier) benefits during your stay.",
                table: "Check In Confirmation",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Check In Confirmation Parking - Valet"
            )
        }
        
        static var doneButtonText: LocalizedStringResource {
            return .init(
                "done_button_text",
                defaultValue: "Done",
                table: "Check In Confirmation",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Done button text"
            )
        }
        
        static var wifiText: LocalizedStringResource {
            return .init(
                "wifi_text",
                defaultValue: "Complimentary high-speed in-room WiFi",
                table: "Check In Confirmation",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Wifi text"
            )
        }
        
        static var directionsLabel: LocalizedStringResource {
            return .init(
                "directions_label",
                defaultValue: "Directions",
                table: "Check In Confirmation",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Directions Label"
            )
        }
        
        static var confirmationNumberLabel: LocalizedStringResource {
            return .init(
                "confirmation_number_label",
                defaultValue: "Confirmation Number",
                table: "Check In Confirmation",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Confirmation Number Label"
            )
        }
        
        static var aboutYourStayLabel: LocalizedStringResource {
            return .init(
                "about_your_stay_label",
                defaultValue: "About Your Stay",
                table: "Check In Confirmation",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "About Your Stay Label"
            )
        }
        
        static var parkingLabel: LocalizedStringResource {
            return .init(
                "parking_label",
                defaultValue: "Parking",
                table: "Check In Confirmation",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Parking Label"
            )
        }

//        static func lengthOfStayLabel(_ nights: Int) -> LocalizedStringResource {
//            return .init(
//                "check_in_confirmation_length_of_stay",
//                defaultValue: "^[\(nights) Night](inflect: true)",
//                table: "Check In Confirmation",
//                bundle: .atURL(Bundle.module.bundleURL),
//                comment: "Length of stay with pluralization"
//            )
//        }
//
//        static func numberOfRoomsLabel(_ rooms: Int) -> LocalizedStringResource {
//            return .init(
//                "check_in_confirmation_number_of_rooms",
//                defaultValue: "^[\(rooms) Room](inflect: true)",
//                table: "Check In Confirmation",
//                bundle: .atURL(Bundle.module.bundleURL),
//                comment: "Number of rooms with pluralization"
//            )
//        }
//
//        static func numberOfGuestsLabel(_ guests: Int) -> LocalizedStringResource {
//            return .init(
//                "check_in_confirmation_number_of_guests",
//                defaultValue: "^[\(guests) Guest](inflect: true) Per Room",
//                table: "Check In Confirmation",
//                bundle: .atURL(Bundle.module.bundleURL),
//                comment: "Number of guests per room with pluralization"
//            )
//        }
    }
}

#Preview("Check In Confirmation") {
    BonvoyNavigationStack {
        CheckInConfirmationScreen(manifest: .init(arrivalTime: try! LocalTime(hour: 10, minute: 0), checkoutTime: try! LocalTime(hour: 11, minute: 0), useMobileKey: false, housekeeping: .accepted, parking: .noParking, currency: .local))
            .environment(DataStore.mockStore())
            .previewLocale(Locale.current.identifier, showControl: true)
            .trip(TripBuilder.checkInModifiable)
    }
}
