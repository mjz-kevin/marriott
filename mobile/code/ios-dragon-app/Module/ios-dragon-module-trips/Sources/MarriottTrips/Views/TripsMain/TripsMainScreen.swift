//
//  SwiftUIView.swift
//  MarriottTrips
//
//  Created by Alan Downs on 12/23/24.
//

import SwiftUI
import CommonUI

struct TripsMainScreen: View {
    @Environment(DataStore.self) private var dataStore: DataStore
    @Environment(\.authEnvironment) var authEnvironment
    @Environment(\.navControl) var navControl
    @Environment(\.tripsPresenter) private var presenter

    // TODO: -
    @State var showMissingStayTip: Bool = false
    
    var body: some View {
        @Bindable var presenter = presenter

        VStack(spacing: 0) {
            header

            TabView(selection: $presenter.selectedTab) {
                CurrentTripsView()
                    .tag(TripCategory.current)

                PastTripsView()
                    .tag(TripCategory.past)

                CancelledTripsView()
                    .tag(TripCategory.cancelled)
            }
//            .padding(.horizontal, .space.xLarge)
//            .frame(maxWidth: .infinity)
            .background(.theme.background.base)
            .tabViewStyle(.page(indexDisplayMode: .never))
            // TODO: -
//            .refreshable {
//                Task {
//                    try? await dataStore.send(action: .fetchTrips, requestId: "Trips main - refresh")
//                }
//            }
        }
        .onReceive(dataStore.showTripDetailsPublisher) { trip in
            navControl.popToRoot()
            navControl.push(TripsDestination.tripContainer(rootDestination: .details, with: trip))
        }
        .onReceive(dataStore.pushTripDetailPublisher) { confirmationNumber in
            navControl.popToRoot()
            navControl.push(TripsDestination.tripDetailByConfirmationNumber(confirmationNumber))
        }
//        .loadTask(id: presenter.selectedTab) {
////            try await dataStore.send(
////                action: .fetchGuestTrips(
////                    category: presenter.selectedTab,
////                    loadMore: false
////                ),
////                requestId: "Trips main - Current trips"
////            )
////            try await dataStore.fetchTrips(category: presenter.selectedTab, limit: 10, offset: 0, segments: .activeTripCard, force: true, context: nil)
//            try await dataStore.fetchAllTrips(category: presenter.selectedTab, segments: .activeTripCard, force: false, context: nil)
//        }
//        .sheetAdaptable(isPresented: $showMissingStayTip) {
//            switch selectedSegment {
//            case .current:
//                SheetModalView(type: .upcomingTripMissing, isPresented: $showMissingStayTip)
//            case .past:
//                SheetModalView(type: .pastTripMissing, isPresented: $showMissingStayTip)
//            case .cancelled:
//                EmptyView()
//            }
//        }
    }
    
    var header: some View {
        VStack(spacing: .space.medium) {
            Text(Localizable.tripsMainTitle)
                .textStyle(.titleSmall)
                .foregroundStyle(.theme.text.default)
                .accessibilityIdentifier("tripsHeader")
                .frame(maxWidth: .infinity, alignment: .leading)
                .padding(.top, .space.demiXLarge)
            
            segmentedControl
        }
        .appMargin()
        .background(.theme.background.content)
    }
    
    var segmentedControl: some View {
        @Bindable var presenter = presenter
        return NavigationTabView(selectedTab: $presenter.selectedTab)
    }

    @ViewBuilder var tooltipTitleView: some View {
        VStack {
            switch presenter.selectedTab {
            case .current:
                ToolTipButton(Localizable.missingUpcomingStayLabel) {
                    showMissingStayTip = true
                }
                .foregroundStyle(.theme.text.alternate)
                
            case .past:
                ToolTipButton(Localizable.missingPastStayLabel) {
                    showMissingStayTip = true
                }
                .foregroundStyle(.theme.text.alternate)
            case .cancelled:
                EmptyView()
            }

            SpaceToken.demiXLarge.spacerView()
        }
        .accessibilityIdentifier("missingStayTooltip")
    }
    
    @ViewBuilder var mobileKeyView: some View {
        // TODO: check if any current trips have a mobile key request pending
        ZStack {
            HStack(alignment: .center, spacing: .space.medium) {
                VStack {
                    Image(icon: .hospitality(type: .keyless_entry))
                        .resizable()
                        .frame(width: 16, height: 16)
                        .foregroundStyle(.theme.icon.default)
                        .accessibilityIdentifier("keylessIcon")
                    Spacer()
                }
                
                VStack(alignment: .leading, spacing: .space.small) {
                    Text(Localizable.mobileKeyViewMessageTitle)
                        .textStyle(.subtitleSmall)
                        .foregroundStyle(.theme.text.default)
                        .accessibilityIdentifier("mobileKeySubtitle")
                    
                    Text(Localizable.mobileKeyViewMessageBody)
                        .textStyle(.bodyExtraSmall)
                        .foregroundStyle(.theme.text.alternate)
                        .accessibilityIdentifier("mobileKeyBody")
                }
            }
            .padding(SpaceToken.spaceLarge.size)
            .frame(maxWidth: .infinity, alignment: .leading)
            .cornerRadius(14)
            .border(.theme.border.default, borderStyle: .borderStyleSolid, borderWidth: .borderWidthThin, borderRadius: .borderRadiusCardDefault)
        }
    }
    
    @ViewBuilder var tooltipSheetView: some View {
        VStack {
            Rectangle()
                .fill(.theme.icon.alternate)
                .frame(width: 42, height: 4)
                .cornerRadius(2.5)
                .padding(8)
            
            Text(Localizable.missingUpcomingStayLabel)
                .textStyle(.subtitleMedium)
                .foregroundStyle(.theme.text.default)
                .accessibilityIdentifier("tooltipSubtitle")
            
            SpaceToken.spaceLarge.spacerView()
            
            Divider()
            
            Text(Localizable.missingUpcomingSheetMessage)
                .multilineTextAlignment(.leading)
                .foregroundStyle(.theme.text.default)
                .padding(.horizontal, 32)
                .accessibilityIdentifier("missingStayText")
            
            PrimaryButton("Find a Reservation") {
                // TODO: show modal? or view, then send request
            }
            .padding(.vertical, .space.demiXLarge)
            .padding(.horizontal, 32)
            .accessibilityIdentifier("findReservationButton")
        }
        .overlay(alignment: .topTrailing) {
            Image(icon: .system(type: .clear))
                .resizable()
                .frame(width: 24, height: 24)
                .foregroundStyle(.theme.icon.default)
                .padding(.top, 24)
                .padding(.trailing, 32)
                .onTapGesture {
                    showMissingStayTip = false
                }
                .accessibilityIdentifier("dismissButton")
        }
        .clipShape(
            .rect (
                topLeadingRadius: 24,
                bottomLeadingRadius: 0,
                bottomTrailingRadius: 0,
                topTrailingRadius: 24
            )
        )
    }
}

extension TripsMainScreen {
    struct Localizable {
        static var tripsMainTitle: LocalizedStringResource {
            .init(
                "trips_main_title",
                defaultValue: "Trips",
                table: "Trips Main",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Trips page title"
            )
        }
        
        static var missingUpcomingStayLabel: LocalizedStringResource {
            .init(
                "trips_missing_upcoming_stay_label",
                defaultValue: "Missing an upcoming stay?",
                table: "Trips Main",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Trips Missing upcoming stay label"
            )
        }
        
        static var missingPastStayLabel: LocalizedStringResource {
            .init(
                "trips_missing_past_stay_label",
                defaultValue: "Missing a past stay?",
                table: "Trips Main",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Trips Missing past stay label"
            )
        }
        
        static var mobileKeyViewMessageTitle: LocalizedStringResource {
            .init(
                "mobile_key_view_message_title",
                defaultValue: "You accepted a Mobile Key.",
                table: "Trips Main",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Mobile Key View message title"
            )
        }
        
        static var mobileKeyViewMessageBody: LocalizedStringResource {
            .init(
                "mobile_key_view_message_body",
                defaultValue: "If the key owner approves, you'll be able to use your phone as a key.",
                table: "Trips Main",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Mobile Key View message title"
            )
        }
        
        static var missingUpcomingSheetMessage: LocalizedStringResource {
            return .init(
                "trips_missing_upcoming_sheet_message",
                defaultValue: "When a trip isn't listed here, it's usually because:",
                table: "Trips Main",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Missing Upcoming Stay sheet message"
            )
        }
        
        static var missingUpcomingSheetMessageLine1: LocalizedStringResource {
            return .init(
                "trips_missing_upcoming_sheet_message_line_1",
                defaultValue: "You were not signed in when you booked.",
                table: "Trips Main",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Missing Upcoming Stay sheet message line 1"
            )
        }
        
        static var missingUpcomingSheetMessageLine2: LocalizedStringResource {
            return .init(
                "trips_missing_upcoming_sheet_message_line_2",
                defaultValue: "It was booked on a third-party site. We’ll find your reservation, but it is ineligible to earn points.",
                table: "Trips Main",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Missing Upcoming Stay sheet message line 2"
            )
        }
        
        static var missingPastSheetMessage: LocalizedStringResource {
            return .init(
                "trips_missing_past_sheet_message",
                defaultValue: "You’ll only see points-earning stays from the past 12 months and they may take up to two weeks to appear. Stays booked through third-party websites, at group rates, through tour operators, or using a voucher/award are not eligible for points and won’t appear in your past stays.",
                table: "Trips Main",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Missing Past Stay sheet message"
            )
        }
        
        static var findAStayButtonLabel: LocalizedStringResource {
            return .init(
                "trips_find_a_stay_button_label",
                defaultValue: "Find a Missing Stay",
                table: "Trips Main",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Find a stay button label"
            )
        }
        
        static var emptyUpcomingTrips: LocalizedStringResource {
            return .init(
                "trips_empty_upcoming",
                defaultValue: "You have no upcoming trips. When you do, they'll appear here.",
                table: "Trips Main",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Empty Upcoming trips subtext"
            )
        }
        
        static var emptyPastTrips: LocalizedStringResource {
            return .init(
                "trips_past_upcoming",
                defaultValue: "You have no past trips. When you do, they'll appear here.",
                table: "Trips Main",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Empty Past trips subtext"
            )
        }
        
        static var emptyCanceledTrips: LocalizedStringResource {
            return .init(
                "trips_canceled_upcoming",
                defaultValue: "You have no canceled trips. When you do, they'll appear here.",
                table: "Trips Main",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Empty Canceled trips subtext"
            )
        }
        
        static var bookATripButtonLabel: LocalizedStringResource {
            return .init(
                "book_a_trip_label",
                defaultValue: "Book a Trip",
                table: "Trips Main",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Book a trip button label"
            )
        }
        
        static var tripCardTripDetail: LocalizedStringResource {
            return .init(
                "trip_card_quick_action_trip_detail",
                defaultValue: "Trip Details",
                table: "Trips Main",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Trip Card Quick Action Trip Details"
            )
        }
        
        static var tripCardMobileKey: LocalizedStringResource {
            return .init(
                "trip_card_quick_action_mobile_key",
                defaultValue: "Mobile Key",
                table: "Trips Main",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Trip Card Quick Action Mobile Key"
            )
        }
        
        static var tripCardRequestServices: LocalizedStringResource {
            return .init(
                "trip_card_quick_action_request_services",
                defaultValue: "Request Services",
                table: "Trips Main",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Trip Card Quick Action Request Services"
            )
        }
        
        static var tripCardMessage: LocalizedStringResource {
            return .init(
                "trip_card_quick_action_message",
                defaultValue: "Message",
                table: "Trips Main",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Trip Card Quick Action Message"
            )
        }
        
        static var tripCardGetDirections: LocalizedStringResource {
            return .init(
                "trip_card_quick_action_get_direction",
                defaultValue: "Get Directions",
                table: "Trips Main",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Trip Card Quick Action Get Direction"
            )
        }
        
        static var tripCardCheckIn: LocalizedStringResource {
            return .init(
                "trip_card_quick_action_check_in",
                defaultValue: "Check In",
                table: "Trips Main",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Trip Card Quick Action Check In"
            )
        }
        
        static var tripCardCheckOut: LocalizedStringResource {
            return .init(
                "trip_card_quick_action_check_out",
                defaultValue: "Check Out",
                table: "Trips Main",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Trip Card Quick Action Check Out"
            )
        }
        
        static var tripCardCallUs: LocalizedStringResource {
            return .init(
                "trip_card_quick_action_call_us",
                defaultValue: "Call Us",
                table: "Trips Main",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Trip Card Quick Action Check Out"
            )
        }
        
        static var tripCardShare: LocalizedStringResource {
            return .init(
                "trip_card_quick_action_share",
                defaultValue: "Share",
                table: "Trips Main",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Trip Card Quick Action Share"
            )
        }
        
        static var tripCardModifyReservation: LocalizedStringResource {
            return .init(
                "trip_card_quick_action_modify_reservation",
                defaultValue: "Modify Reservation",
                table: "Trips Main",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Trip Card Quick Action Modify Reservation"
            )
        }
        
        static var tripCardRequestUpgrade: LocalizedStringResource {
            return .init(
                "trip_card_quick_action_request_upgrade",
                defaultValue: "Request Upgrade",
                table: "Trips Main",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Trip Card Quick Action Request Upgrade"
            )
        }
        
        static var mobileKeyShowId: LocalizedStringResource {
            return .init(
                "mobile_key_show_id_title",
                defaultValue: "Show Your ID",
                table: "Trips Main",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Show Your ID title"
            )
        }
        
        static var mobileKeyShowIdBody: LocalizedStringResource {
            return .init(
                "mobile_key_show_id_body",
                defaultValue: "To use your Mobile Key, please show a photo ID at the front desk.",
                table: "Trips Main",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Show Your ID body"
            )
        }
        
        static var mobileKeyGotItButtonLabel: LocalizedStringResource {
            return .init(
                "mobile_key_got_it_button_label",
                defaultValue: "Got It",
                table: "Trips Main",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Got It Button Label"
            )
        }
        
        static var mobileKeyReadyTitle: LocalizedStringResource {
            return .init(
                "mobile_key_ready_title",
                defaultValue: "Your Mobile Key is Ready",
                table: "Trips Main",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Your Mobile Key is Ready title"
            )
        }
        
        static var mobileKeyReadyBody: LocalizedStringResource {
            return .init(
                "mobile_key_ready_body",
                defaultValue: "Use your phone as a key to unlock this room and others around the hotel",
                table: "Trips Main",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Your Mobile Key is Ready body"
            )
        }
        
        static var viewMobileKeyButtonLabel: LocalizedStringResource {
            return .init(
                "mobile_key_view_button_label",
                defaultValue: "View Mobile Key",
                table: "Trips Main",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "View Mobile Key button label"
            )
        }
        
        static var mobileKeyPermissionsTitle: LocalizedStringResource {
            return .init(
                "mobile_key_permissions_title",
                defaultValue: "Allow Bluetooth for Mobile Key",
                table: "Trips Main",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Mobile Key is Ready permissions title"
            )
        }
        
        static var mobileKeyPermissionsBody: LocalizedStringResource {
            return .init(
                "mobile_key_permissions_body",
                defaultValue: "Mobile Key requires Bluetooth for secure keyless entry. To use Mobile Key, please allow Bluetooth permission for the app.",
                table: "Trips Main",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Mobile Key is Ready permissions body"
            )
        }
        
        static var goToSettingsButtonLabel: LocalizedStringResource {
            return .init(
                "go_to_settings_button_label",
                defaultValue: "Go to Settings",
                table: "Trips Main",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Go to Settings button label"
            )
        }
        
        static var enableBlueToothTitle: LocalizedStringResource {
            return .init(
                "enable_bluetooth_title",
                defaultValue: "Turn on Bluetooth for Mobile Key",
                table: "Trips Main",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Enable Bluetooth title"
            )
        }
        
        static var enableBluetoothBody: LocalizedStringResource {
            return .init(
                "enable_bluetooth_body",
                defaultValue: "Mobile Key requires Bluetooth for secure keyless entry. To use Mobile Key, please make sure your device’s Bluetooth is on.",
                table: "Trips Main",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Enable Bluetooth body"
            )
        }
        
        static var mobileKeySetPasscodeTitle: LocalizedStringResource {
            return .init(
                "mobile_key_set_passcode_title",
                defaultValue: "Set Passcode for Mobile Key",
                table: "Trips Main",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Set Passcode for Mobile Key title"
            )
        }
        
        static var mobileKeySetPasscodeBody: LocalizedStringResource {
            return .init(
                "mobile_key_set_passcode_body",
                defaultValue: "Mobile Key requires your phone to be protected by a passcode, Touch ID or Face ID. To use Mobile Key, please go to your device’s settings and set a passcode.",
                table: "Trips Main",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Set Passcode for Mobile Key body"
            )
        }
        
        static var mobileKeySecureAccountTitle: LocalizedStringResource {
            return .init(
                "mobile_key_secure_account_title",
                defaultValue: "Secure Your Account for Mobile Key",
                table: "Trips Main",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Secure Your Account for Mobile Key title"
            )
        }
        
        static var mobileKeySecureAccountBody: LocalizedStringResource {
            return .init(
                "mobile_key_secure_account_body",
                defaultValue: "To continue with Mobile Key, turn on enhanced security to protect your account with two-step verification.",
                table: "Trips Main",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Secure Your Account for Mobile Key body"
            )
        }
        
        static var turnOnButtonLabel: LocalizedStringResource {
            return .init(
                "turn_on_button_label",
                defaultValue: "Turn On",
                table: "Trips Main",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Turn On button label"
            )
        }
        
        static var skipButtonLabel: LocalizedStringResource {
            return .init(
                "skip_button_label",
                defaultValue: "Skip",
                table: "Trips Main",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Skip button label"
            )
        }
        
        static var checkInButtonTitle: LocalizedStringResource {
            return .init(
                "check_in_button_title",
                defaultValue: "Check in",
                table: "Trips Main",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Check in title"
            )
        }
        
        static var checkOutButtonTitle: LocalizedStringResource {
            return .init(
                "check_out_button_title",
                defaultValue: "Check Out",
                table: "Trips Main",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Check Out title"
            )
        }
        
        static var unlockDoorButtonTitle: LocalizedStringResource {
            return .init(
                "unlock_door_button_title",
                defaultValue: "Unlock Door",
                table: "Trips Main",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Unlock Door title"
            )
        }
        
        static var serviceRequestsButtonTitle: LocalizedStringResource {
            return .init(
                "service_requests_button_title",
                defaultValue: "Service Requests",
                table: "Trips Main",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Service Requests title"
            )
        }
        
        static var frontDeskChatButtonTitle: LocalizedStringResource {
            return .init(
                "chat_with_front_desk_button_title",
                defaultValue: "Chat With Front Desk",
                table: "Trips Main",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Chat With Front Desk title"
            )
        }
        
        static var hotelDetailsButtonTitle: LocalizedStringResource {
            return .init(
                "hotel_details_button_title",
                defaultValue: "Hotel Details",
                table: "Trips Main",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Hotel Details title"
            )
        }
    }
}

#Preview {
    TripsMainScreen()
        .previewFontLoading()
        .environment(DataStore.mockStore())
}
