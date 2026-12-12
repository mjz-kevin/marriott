//
//  TripDetailsStaySection.swift
//  MarriottTrips
//
//  Created by Paul Kim on 9/15/25.
//

import SwiftUI
import CommonUI
import UIKit
import EventKit

struct TripDetailsStaySection: View {

    @Environment(Trip.self) private var trip: Trip
    @Environment(\.navControl) private var navControl
    @Environment(\.hotelBrand) var brandColor
    @Environment(\.viewFetcher) var viewFetcher
    @Environment(\.colorTheme) var theme

    @UserPreferences(RoomVisibilitySettings.self) private var roomVisibility
    @State private var showCallUsDialog = false
    @State private var showGetDirectionsDialog = false
    @State private var showMobileDining = false
    @State private var showChat = false
    @State var modifyReservationAlert = false
    
    var arrivalDay: LocalDate {
        trip.arrivalDate
    }

    var arrivalTime: LocalTime {
        trip.stay.checkIn.estimatedArrivalTime ?? (try! LocalTime(hour: 15, minute: 0))
    }

    var departureDay: LocalDate {
        trip.departureDate
    }

    var departureTime: LocalTime {
        trip.stay.checkOut.estimatedDepartureTime ?? trip.property.checkOutTime ?? (try! LocalTime(hour: 12, minute: 0))
    }

    var lengthOfStay: LocalizedStringResource {
//        TripDetailsScreen.Localizable.lengthOfStayLabel(trip.lengthOfStay)
        trip.localizations.lengthOfStay
    }

    var roomNumberLabel: LocalizedStringResource? {
//        guard let roomNumber = trip.stay.rooms.first?.number else { return nil }
//        return TripDetailsScreen.Localizable.roomNumberLabel(roomNumber)
        trip.localizations.roomNumbers.first
    }

    var stayMessage: LocalizedStringResource? {
        guard let message = trip.detailsLayout.stayMessage else { return nil }
        switch message {
        case .lookingForward:
            return TripDetailsScreen.Localizable.stayMessageLookingForward
        case .timeToCheckIn:
            return TripDetailsScreen.Localizable.stayMessageTimeToCheckIn
        case .seeYouSoon:
            return TripDetailsScreen.Localizable.stayMessageSeeYouSoon
        case .enjoyYourStay:
            return TripDetailsScreen.Localizable.stayMessageEnjoyYourStay
        case .weMissYou:
            return TripDetailsScreen.Localizable.stayMessageWeMissYou
        case .visitUsAgain:
            return TripDetailsScreen.Localizable.stayMessageVisitAgain
        }
    }

    var showCheckButton: Bool {
        switch trip.phase {
        case .checkInEligible:
            return true
        case .checkInModifiable:
            // Show Edit Check In button only if no room assigned yet
            return trip.stay.rooms.isEmpty
        case .dayOfArrival:
            if trip.stay.checkInStatus == .eligible {
                return true
            } else if trip.stay.checkInStatus == .checkedInMobile {
                return trip.stay.rooms.isEmpty
            } else {
                return false
            }
        case .checkOutEligible:
            return true
        default:
            return false
        }
    }

    var checkButtonTitle: LocalizedStringResource? {
        guard showCheckButton else { return nil }

        switch trip.phase {
        case .checkInEligible:
            return TripDetailsScreen.Localizable.checkButtonTitleCheckInEligible
        case .checkInModifiable:
            return TripDetailsScreen.Localizable.checkButtonTitleCheckInModifiable
        case .dayOfArrival:
            // On arrival day, show correct title based on actual check-in status
            if trip.stay.checkInStatus == .eligible {
                return TripDetailsScreen.Localizable.checkButtonTitleCheckInEligible
            } else {
                return TripDetailsScreen.Localizable.checkButtonTitleCheckInModifiable
            }
        case .checkOutEligible:
            return TripDetailsScreen.Localizable.checkButtonTitleCheckOutEligible
        default:
            return nil
        }
    }

    var body: some View {
        GroupBox {
            VStack(spacing: 0) {
                ForEach(trip.detailsLayout.staySectionItems, id: \.self) { item in
                    switch item {
                    case .message:
                        stayMessageView
                    case .checkInOutButton:
                        checkButton
                    case .dates:
                        datesRow
                    case .roomNumbers:
                        roomNumbersList
                    case .quickActions:
                        quickActionsScrollView
                    }
                }
            }
        }
//        .sectionStyle(.boxShadow)
        .groupBoxStyle(.boxShadow)
        .confirmationDialog(
            Text(QuickAction.callUs.title),
            isPresented: $showCallUsDialog,
            titleVisibility: .visible
        ) {
            ForEach(trip.property.phoneNumbers, id: \.self) { phoneNumber in
                Button("呼叫 \(phoneNumber)") {
                    callPhone(phoneNumber)
                }
            }
        }
        .openInMaps(isPresent: $showGetDirectionsDialog, location: trip.property.mapLocationInfo)
        .sheet(isPresented: $showMobileDining) {
            MobileDiningSheet()
        }
        .sheet(isPresented: $showChat) {
            ChatScreenContainerView()
        }
        .alert(
            Text(.modifyReservationAlertTitle),
            isPresented: $modifyReservationAlert
        ) {
            Button(.modifyReservationAlertCancel, role: .cancel) { }
            Button(.modifyReservationAlertContinue) {
                perform(.modifyReservation)
            }
        } message: {
            Text(.modifyReservationAlertMessage)
        }
    }

    @ViewBuilder
    private var stayMessageView: some View {
        if let stayMessage {
            Text(stayMessage)
                .textStyle(.subtitleLarge)
                .foregroundStyle(.theme.text.default)
                .accessibilityIdentifier("stayMessage")

            Spacer()
                .frame(height: .space.large)
        }
    }

    @ViewBuilder
    private var quickActionsScrollView: some View {
        ScrollView(.horizontal, showsIndicators: false) {
            HStack(alignment: .top, spacing: .space.large) {
                if trip.isModifiable {
                    Button {
                        modifyReservationAlert = true
                    } label: {
                        CircularQuickActionCardView(
                            icon: .system(type: .edit),
                            title: QuickAction.Localizable.tripCardModifyReservation,
                            type: brandColor != nil ? .hotelBranded(brandColor!) : .defaultTint,
                            size: 76
                        )
                    }
                    .trackInteractionAnalytics(for: .onTap) {
                        TripsAnalytics.TripsDetailPage.QuickAction.modifyReservation(trip)
                    }
                }
                ForEach(trip.detailsLayout.availableQuickActions) { action in
                    Group {
                        if action == .share {
                            TripShareLink {
                                CircularQuickActionCardView(
                                    icon: action.icon,
                                    title: action.title,
                                    type: brandColor != nil ? .hotelBranded(brandColor!) : .defaultTint,
                                    size: 76
                                )
                            }
                            .accessibilityIdentifier("shareButton")
                        } else if action == .addToCalendar {
                            AddToCalendarButton() {
                                CircularQuickActionCardView(
                                    icon: action.icon,
                                    title: action.title,
                                    type: brandColor != nil ? .hotelBranded(brandColor!) : .defaultTint,
                                    size: 76
                                )
                            }
                            .accessibilityIdentifier("addToCalendarButton")
                        } else if action == .addToWishlist {
                            WishlistWrapperView(propertyId: trip.property.id ?? "") { isInWishlist, $showingModal in
                                Button {
                                    showingModal = true
                                } label: {
                                    CircularQuickActionCardView(
                                        icon: isInWishlist ? .system(type: .heart_filled) : .system(type: .heart_outline),
                                        title: action.title,
                                        type: brandColor != nil ? .hotelBranded(brandColor!) : .defaultTint,
                                        size: 76
                                    )
                                }
                                .accessibilityIdentifier("addToWishlistActionButton")
                            }
                        } else {
                            Button {
                                perform(action)
                            } label: {
                                CircularQuickActionCardView(
                                    icon: action.icon,
                                    title: action.title,
                                    type: brandColor != nil ? .hotelBranded(brandColor!) : .defaultTint,
                                    size: 76
                                )
                            }
                            .accessibilityIdentifier("\(action)ActionButton")
                        }
                    }
                    .trackInteractionAnalytics(for: .onTap) {
                        action.toEventWith(trip)
                    }
                }
            }
            .padding(.top, .space.demiXLarge)
        }
    }
    
    @ViewBuilder
    private var roomNumbersList: some View {
        if let roomNumberLabel {
            ListToggle(
                text: String(localized: roomNumberLabel),
                isVisible: $roomVisibility.roomNumbersVisible,
                type: .medium,
                textMask: .allNumbers
            )
            .padding(.vertical, .space.large)
            .accessibilityIdentifier("roomNumberLabel")
            
            Rectangle()
                .frame(height: 1)
                .foregroundStyle(.theme.uiElement.divider)
        }
    }

    @ViewBuilder
    private var datesRow: some View {
        HStack(alignment: .top) {
            // Arrival date
            VStack(alignment: .leading) {
                Text(arrivalDay, format: .localDate.weekdayMonthDay)
                    .textStyle(.bodySmall)
                    .foregroundStyle(.theme.text.default)
                    .frame(height: 20)
                    .accessibilityIdentifier("arrivalDay")
                Text(arrivalTime, format: .localTime.hourMinute)
                    .textStyle(.bodyExtraSmall)
                    .foregroundStyle(.theme.text.alternate)
                    .accessibilityIdentifier("arrivalTime")
            }

            DotSpacer()
                .frame(height: 20)

            // Stay length
            VStack {
                Image.icon(.hospitality(type: .bed), size: .small)
                    .foregroundStyle(brandColor?.category(.brandIcon) ?? theme.iconColor.iconDefault.colorValue)
                    .frame(height: 20)
                    .accessibilityIdentifier("lengthOfStayIcon")
                Text(lengthOfStay)
                    .textStyle(.bodyExtraSmall)
                    .foregroundStyle(.theme.text.alternate)
                    .accessibilityIdentifier("lengthOfStay")
            }

            DotSpacer()
                .frame(height: 20)

            // Departure date
            VStack(alignment: .trailing) {
                Text(departureDay, format: .localDate.weekdayMonthDay)
                    .textStyle(.bodySmall)
                    .foregroundStyle(.theme.text.default)
                    .frame(height: 20)
                    .accessibilityIdentifier("departureDay")
                Text(departureTime, format: .localTime.hourMinute)
                    .textStyle(.bodyExtraSmall)
                    .foregroundStyle(.theme.text.alternate)
                    .accessibilityIdentifier("departureTime")
            }
        }
        
        Spacer().frame(height: .space.medium)
        Spacer().frame(height: .space.medium)
    }

    @ViewBuilder private var checkButton: some View {
        if let checkButtonTitle {
            PrimaryButton(checkButtonTitle, type: .mediumFlex) {
                checkButtonAction()
            }
            .accessibilityIdentifier("checkButton")

            Spacer()
                .frame(height: .space.xLarge)
        }
    }

    func checkButtonAction() {
        switch trip.phase {
        case .checkInEligible, .checkInModifiable, .dayOfArrival:
            navControl.startSubpath(tag: "TripDetailsWillCheckin")
            navControl.push(TripDestination.checkIn)
        case .checkOutEligible:
            navControl.push(TripDestination.checkOut)
        default:
            return
        }
    }

}

extension TripDetailsStaySection {
    
    struct DotSpacer: View {
        var count: Int = 5
        var spacing: CGFloat = 4
        var body: some View {
            HStack(spacing: spacing) {
                ForEach(0..<count, id: \.self) { _ in
                    Text("•")
                        .textStyle(.bodyExtraSmall)
                        .foregroundColor(.gray)
                }
            }
        }
    }
    
}

extension TripDetailsStaySection {

//    var keyAction: QuickAction? {
//        switch trip.stay.mobileKeyService.keyStatus {
//        case .eligible: .requestMobileKey
//        case .ready: .unlockDoor
//        default: nil
//        }
//    }

    func perform(_ action: QuickAction) {
        switch action {
        case .callUs:
            let phones = trip.property.phoneNumbers
            if phones.count == 1, let phone = phones.first {
                callPhone(phone)
            } else {
                showCallUsDialog = true
            }
        case .addToCalendar:
            // Handled directly by AddToCalendarButton in quickActionsScrollView
            return
        case .getDirections:
            showGetDirectionsDialog = true
        case .reserveAnUberRide:
            return
        case .addToWishlist:
            // handled in wrapper
            return
        case .share:
            // Handled directly by TripShareLink in quickActionsScrollView
            return
        case .requestServices:
            navControl.push(TripDestination.serviceRequests)
        case .message:
            showChat = true
        case .orderFood:
            openMobileDining()
//            navigation.pushTo(StayDestination.orderFood)
        case .unlockDoor:
            return
        case .requestMobileKey:
            return
        case .modifyReservation:
            navControl.push(ExternalDestination.roomListView(trip: trip))
        default:
            // Handle other QuickAction cases not used in TripDetailsScreen
            return
        }
    }

    private func callPhone(_ phoneNumber: String) {
        let cleanedNumber = phoneNumber.replacingOccurrences(of: " ", with: "")
            .replacingOccurrences(of: "-", with: "")
            .replacingOccurrences(of: "(", with: "")
            .replacingOccurrences(of: ")", with: "")

        if let url = URL(string: "tel://\(cleanedNumber)") {
            UIApplication.shared.open(url)
        }
    }

    private func openMobileDining() {
        showMobileDining = true
    }

    enum ConfirmationAction {

    }

}


extension TripDetailsScreen.Localizable {

    static var stayMessageLookingForward: LocalizedStringResource {
        .init(
            "stay_message_looking_forward",
            defaultValue: "We look forward to welcoming you.",
            table: "Trip Details",
            bundle: .atURL(Bundle.module.bundleURL),
            comment: "Stay Message Looking Forward"
        )
    }
    
    static var stayMessageTimeToCheckIn: LocalizedStringResource {
        .init(
            "stay_message_time_to_check_in",
            defaultValue: "Time to check in!",
            table: "Trip Details",
            bundle: .atURL(Bundle.module.bundleURL),
            comment: "Stay Message Time to Check In"
        )
    }

    static var stayMessageSeeYouSoon: LocalizedStringResource {
        .init(
            "stay_message_see_you_soon",
            defaultValue: "See you soon!",
            table: "Trip Details",
            bundle: .atURL(Bundle.module.bundleURL),
            comment: "Stay Message See You Soon"
        )
    }

    static var stayMessageEnjoyYourStay: LocalizedStringResource {
        .init(
            "stay_message_enjoy_your_stay",
            defaultValue: "Enjoy your stay!",
            table: "Trip Details",
            bundle: .atURL(Bundle.module.bundleURL),
            comment: "Stay Message Enjoy Your Stay"
        )
    }

    static var stayMessageWeMissYou: LocalizedStringResource {
        .init(
            "stay_message_we_miss_you",
            defaultValue: "We miss you already!",
            table: "Trip Details",
            bundle: .atURL(Bundle.module.bundleURL),
            comment: "Stay Message We Miss You"
        )
    }
    
    static var stayMessageVisitAgain: LocalizedStringResource {
        .init(
            "stay_message_visit_again",
            defaultValue: "Visit us again soon!",
            table: "Trip Details",
            bundle: .atURL(Bundle.module.bundleURL),
            comment: "Stay Message Visit us again"
        )
    }
    
    static var checkButtonTitleCheckInEligible: LocalizedStringResource {
        .init(
            "stay_message_check_button_check_in_eligible",
            defaultValue: "Start Check In",
            table: "Trip Details",
            bundle: .atURL(Bundle.module.bundleURL),
            comment: "Check Button title Check Out Eligible"
        )
    }

    static var checkButtonTitleCheckInModifiable: LocalizedStringResource {
        .init(
            "stay_message_check_button_check_in_modifiable",
            defaultValue: "Edit Check In",
            table: "Trip Details",
            bundle: .atURL(Bundle.module.bundleURL),
            comment: "Check Button title Check In Modifiable"
        )
    }

    static var checkButtonTitleCheckOutEligible: LocalizedStringResource {
        .init(
            "stay_message_check_button_check_out_eligible",
            defaultValue: "Check Out",
            table: "Trip Details",
            bundle: .atURL(Bundle.module.bundleURL),
            comment: "Check Button title Check Out Eligible"
        )
    }

    // MARK: - Calendar & Maps

//    static var allowCalendarAccess: LocalizedStringResource {
//        .init(
//            "allow_calendar_access_alert_title",
//            defaultValue: "Allow Calendar Access",
//            table: "Trip Details",
//            bundle: .atURL(Bundle.module.bundleURL),
//            comment: "Allow Calendar Access alert title"
//        )
//    }
//
//    static var allowCalendarAccessMessage: LocalizedStringResource {
//        .init(
//            "allow_calendar_access_alert_message",
//            defaultValue: "To add to this stay, please allow access to your calendars.",
//            table: "Trip Details",
//            bundle: .atURL(Bundle.module.bundleURL),
//            comment: "Allow Calendar Access alert message"
//        )
//    }

    static var openAppleMapsLabel: LocalizedStringResource {
        .init(
            "open_apple_maps_button_label",
            defaultValue: "Open in Apple Maps",
            table: "Trip Details",
            bundle: .atURL(Bundle.module.bundleURL),
            comment: "Open in Apple Maps button label"
        )
    }

    static var copyAddressLabel: LocalizedStringResource {
        .init(
            "copy_address_button_label",
            defaultValue: "Copy Address",
            table: "Trip Details",
            bundle: .atURL(Bundle.module.bundleURL),
            comment: "Copy Address button label"
        )
    }
}

// MARK: - Previews

#Preview("Future Trip") {
    TripDetailsStaySection()
        .previewLocale("en_US", showControl: true)
        .environment(DataStore.mockStore())
        .environment(TripBuilder.future)
        .hotelBrand(.fairfield)
}

#Preview("Pre-Arrival") {
    TripDetailsStaySection()
        .previewLocale("en_US", showControl: true)
        .environment(DataStore.mockStore())
        .environment(TripBuilder.preArrival)
        .hotelBrand(.sheraton)
}

#Preview("Check-In Eligible") {
    TripDetailsStaySection()
        .previewLocale("en_US", showControl: true)
        .environment(DataStore.mockStore())
        .environment(TripBuilder.checkInEligible)
        .hotelBrand(.westin)
}

#Preview("Check-In Modifiable") {
    TripDetailsStaySection()
        .previewLocale("en_US", showControl: true)
        .environment(DataStore.mockStore())
        .environment(TripBuilder.checkInModifiable)
        .hotelBrand(.fourPoints)
}

#Preview("Day of Arrival") {
    TripDetailsStaySection()
        .previewLocale("en_US", showControl: true)
        .environment(DataStore.mockStore())
        .environment(TripBuilder.dayOfArrival)
        .hotelBrand(.courtyard)
}

#Preview("In Stay") {
    TripDetailsStaySection()
        .previewLocale("en_US", showControl: true)
        .environment(DataStore.mockStore())
        .environment(TripBuilder.inStay)
        .hotelBrand(.sheraton)
}

#Preview("Check-Out Eligible") {
    TripDetailsStaySection()
        .previewLocale("en_US", showControl: true)
        .environment(DataStore.mockStore())
        .environment(TripBuilder.checkOutEligible)
        .hotelBrand(.stRegis)
}

#Preview("Checked Out") {
    TripDetailsStaySection()
        .previewLocale("en_US", showControl: true)
        .environment(DataStore.mockStore())
        .environment(TripBuilder.checkedOut)
        .hotelBrand(.acHotels)
}
