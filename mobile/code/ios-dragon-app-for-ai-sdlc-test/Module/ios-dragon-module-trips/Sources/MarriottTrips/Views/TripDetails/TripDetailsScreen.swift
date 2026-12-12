//
//  TripDetailsScreen.swift
//  MarriottTrips
//
//  Created by Paul Kim on 5/14/25.
//

import SwiftUI
import CommonUI
import AEPAnalytics

struct TripDetailsScreen: View {

    @Environment(DataStore.self) private var dataStore: DataStore
    @Environment(Trip.self) private var trip: Trip
    @Environment(\.navControl) private var navControl
    @Environment(\.viewFetcher) var viewFetcher
    @Environment(\.dismiss) var dismiss
    @TripStorage(.notificationReadState) var readState
    @State private var isFetchingTripDetails = true

    private var isReservationSummaryLoading: Bool {
        isFetchingTripDetails && !trip.detailsLayout.isReservationSummaryLoaded
    }

    var body: some View {
        GeometryReader { proxy in
            StickyMenuContainer(
                floatingContent: { floatingNavBar },
                stickyContent: { stickyNavBar }
            ) {
                VStack(spacing: 0) {
                    Spacer().frame(height: proxy.safeAreaInsets.top)
                    TripDetailsHeader()
                    contentSections
                }
            }
            .hideBonvoyTabBar()
            .buttonStyle(.scale)
            .navigationBarBackButtonHidden()
            .background(alignment: .top) { backgroundImage }
            .loadTask(id: trip.id) { await fetchTripDetails() }
        }
        .trackViewAnalytics(for: .onAppear) {
            TripsAnalytics.TripsDetailPage.screenViewed
        }
    }

    var floatingNavBar: some View {
        HStack {
            Button {
                dismiss()
            } label: {
                Image.icon(.system(type: .arrow_back), size: .medium, color: .defaultInverse)
                    .padding(11)
                    .frame(width: 46, height: 46)
                    .background(Color.theme.solidOverlay.blur)
                    .cornerRadius(8)
            }
            .accessibilityIdentifier("backButton")

            Spacer()

            if let brandCode = trip.property.brand.id {
                Rectangle()
                    .fill(.clear)
                    .frame(height: 80)
            }

            Spacer()

            Button {
                navControl.push(TripDestination.notifications(isFromAward: false))
            } label: {
                ZStack(alignment: .topTrailing) {
                    Image
                        .icon(.system(type: .bell),
                              size: .medium,
                              color: .defaultInverse)
                        .padding(11)
                }
                .frame(width: 46, height: 46)
                .background(Color.theme.solidOverlay.blur)
                .cornerRadius(8)
            }
            .accessibilityIdentifier("notificationButton")
            .indicatorBadge(isVisible: hasUnreadNotifications, size: .large)
            .trackInteractionAnalytics(for: .onTap, {
                TripsAnalytics.TripsDetailPage.heroUpdates(trip)
            })
        }
        .safeAreaPadding(.horizontal, .spaceRole.appMargin)
    }

    var stickyNavBar: some View {
        AppBar(
            title: trip.property.data?.name ?? "",
            leading: .back(action: dismiss.callAsFunction),
            actions: [
                .custom(AnyView(bellItem))
            ],
            isShowDivider: true
        )
    }

    var bellItem: some View {
        Image(icon: Icon.system(type: .bell))
            .indicatorBadge(isVisible: hasUnreadNotifications, size: .small)
            .onTapGesture {
                navControl.push(TripDestination.notifications(isFromAward: false))
            }
            .trackInteractionAnalytics(for: .onTap, {
                TripsAnalytics.TripsDetailPage.heroUpdates(trip)
            })
    }

    var hasUnreadNotifications: Bool {
        readState.hasUnread(in: trip.displayableNotifications)
    }

    // MARK: - Content Sections

    @ViewBuilder
    private var contentSections: some View {
        VStack(spacing: .space.medium) {
            ForEach(trip.detailsLayout.sections) { section in
                switch section {
                case .stay:
                    TripDetailsStaySection()
                        .stickyTrigger(threshold: 0.5)
                            .accessibilityElement(children: .contain)
                            .accessibilityIdentifier("staySection")
                case .loyalty:
                    if let loyaltyInfo = dataStore.loyaltyInfo {
                        TripDetailsLoyaltySection(loyaltyInfo: loyaltyInfo)
                            .accessibilityElement(children: .contain)
                            .accessibilityIdentifier("loyaltyInfo")
                    }
                case .hotel:
                    TripDetailsHotelSection()
                            .accessibilityElement(children: .contain)
                            .accessibilityIdentifier("hotelSection")
                case .reservation:
                    TripDetailsReservationSection(isReservationSummaryLoading: isReservationSummaryLoading)
                            .accessibilityElement(children: .contain)
                            .accessibilityIdentifier("reservationSection")
                case .offer:
                    ExclusiveOffersView()
                            .accessibilityElement(children: .contain)
                            .accessibilityIdentifier("offersSection")
                }
            }
        }
        .background(.theme.background.base)
        .mask(
            UnevenRoundedRectangle(
                cornerRadii: .init(
                    topLeading: 32,
                    bottomLeading: 0,
                    bottomTrailing: 0,
                    topTrailing: 32
                ),
                style: .circular
            )
            .ignoresSafeArea(edges: .horizontal)
        )
        .background(.theme.background.base)
        .clipShape(UnevenRoundedRectangle(cornerRadii: .init(topLeading: 32, bottomLeading: 0, bottomTrailing: 0, topTrailing: 32), style: .circular))
        .ignoresSafeArea(edges: .horizontal)
    }

    // MARK: - Background

    @ViewBuilder
    private var backgroundImage: some View {
        Color.clear
            .ignoresSafeArea(edges: .top)
            .aspectRatio(CGSize(width: 375, height: 240), contentMode: .fit)
            .frame(maxWidth: .infinity)
            .background {
                ZStack {
                    AsyncImageView(source: trip.property.primaryImage)
                        .accessibilityElement(children: .contain)
                        .accessibilityIdentifier("primaryImage")
                        .ignoresSafeArea(edges: .top)
                        .overlay {
                            Color.theme.solidOverlay.solid
                                .opacity(0.65)
                                .ignoresSafeArea()
                        }
                        .overlay {
                            Color.theme.solidOverlay.solid
                                .opacity(0.65)
                                .ignoresSafeArea()
                        }
                        .ignoresSafeArea(edges: .top)

                }
            }
    }

    // MARK: - Helper Methods

    private func fetchTripDetails() async {
        print("TripDetailsScreen task starting for trip: \(trip.id)")
        isFetchingTripDetails = true
        defer { isFetchingTripDetails = false }
        do {
            try await dataStore.send(
                action: .updateTrip(trip, segments: .tripDetailsScreen, force: true),
                requestId: "TripDetailsScreen - updateTrip \(trip.confirmationNumber)"
            )
        } catch {
            print("Failed to fetch trip details: \(error)")
        }
    }

}

extension TripDetailsScreen {
    
    struct Localizable {
        static var whileYoureHereLabel: LocalizedStringResource {
            return .init(
                "trip_detail_while_youre_here_label",
                defaultValue: "While You're Here",
                table: "Trip Details",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Trip Detail While You're Here Label"
            )
        }
        
        static var spaLabel: LocalizedStringResource {
            return .init(
                "trip_detail_spa_label",
                defaultValue: "Spa",
                table: "Trip Details",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Trip Detail Spa Label"
            )
        }
        
        static var golfLabel: LocalizedStringResource {
            return .init(
                "trip_detail_golf_label",
                defaultValue: "Golf",
                table: "Trip Details",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Trip Detail Golf Label"
            )
        }
        
        static var fitnessLabel: LocalizedStringResource {
            return .init(
                "trip_detail_fitness_label",
                defaultValue: "Fitness",
                table: "Trip Details",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Trip Detail Fitness Label"
            )
        }
        
        static var attractionsLabel: LocalizedStringResource {
            return .init(
                "trip_detail_attractions_label",
                defaultValue: "Attractions",
                table: "Trip Details",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Trip Detail Attractions Label"
            )
        }
        
        static var hotelDetailsLabel: LocalizedStringResource {
            return .init(
                "trip_detail_hotel_details_label",
                defaultValue: "Hotel Details",
                table: "Trip Details",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Trip Detail Hotel Details Label"
            )
        }
        
        static var parkingAndTransitLabel: LocalizedStringResource {
            return .init(
                "trip_detail_parking_transit_label",
                defaultValue: "Parking and Transit",
                table: "Trip Details",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Trip Detail Parking and Transit Label"
            )
        }
        
        static var planYourStayLabel: LocalizedStringResource {
            return .init(
                "trip_detail_plan_your_stay_label",
                defaultValue: "Plan Your Stay",
                table: "Trip Details",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Trip Detail Plan Your Stay Label"
            )
        }
        
        static var diningLabel: LocalizedStringResource {
            return .init(
                "trip_detail_dining_label",
                defaultValue: "Dining",
                table: "Trip Details",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Trip Detail Dining Label"
            )
        }
        
        static var viewAllLabel: LocalizedStringResource {
            return .init(
                "trip_detail_view_all_label",
                defaultValue: "View All",
                table: "Trip Details",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Trip Detail View All Label"
            )
        }
        
        static var offersContentLabel: LocalizedStringResource {
            return .init(
                "trip_detail_offer_content_label",
                defaultValue: "Offers content",
                table: "Trip Details",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Trip Detail Offers content label"
            )
        }

        static var roomDetailsButtonLabel: LocalizedStringResource {
            return .init(
                "trip_detail_room_details_button",
                defaultValue: "Room Details",
                table: "Trip Details",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Trip Detail room details button label"
            )
        }
        
//        static var tripDurationNightLabel: LocalizedStringResource {
//            return .init(
//                "trip_detail_duration_night_label",
//                defaultValue: "Night",
//                table: "Trip Details",
//                bundle: .atURL(Bundle.module.bundleURL),
//                comment: "Trip Detail duration night label"
//            )
//        }
        
//        static func lengthOfStayLabel(_ nights: Int) -> LocalizedStringResource {
//            return .init(
//                "length_of_stay_label",
//                defaultValue: "\(nights) Nights",
//                table: "TripCard",
//                bundle: .atURL(Bundle.module.bundleURL),
//                comment: "Length of stay label with number"
//            )
//        }
        
//        static var tripDurationNightsLabel: LocalizedStringResource {
//            return .init(
//                "trip_detail_duration_nights_label",
//                defaultValue: "Nights",
//                table: "Trip Details",
//                bundle: .atURL(Bundle.module.bundleURL),
//                comment: "Trip Detail duration nights label"
//            )
//        }

//        static func lengthOfStayLabel(_ nights: Int) -> LocalizedStringResource {
//            return .init(
//                "trip_detail_length_of_stay_label",
//                defaultValue: "^[\(nights) night](inflect: true)",
//                table: "Trip Details",
//                bundle: .atURL(Bundle.module.bundleURL),
//                comment: "Length of stay with pluralization"
//            )
//        }
//        
//        static func numberOfGuestsLabel(_ count: Int) -> LocalizedStringResource {
//            return .init(
//                "trip_detail_number_of_guests_label",
//                defaultValue: "^[\(count) guest](inflect: true)",
//                table: "Trip Details",
//                bundle: .atURL(Bundle.module.bundleURL),
//                comment: "Number of guests with pluralization"
//            )
//        }
        
        static var yourReservationTitle: LocalizedStringResource {
            return .init(
                "your_reservation_title",
                defaultValue: "Your Reservation",
                table: "Trip Details",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Your Reservation Title"
            )
        }
        
        static var requestUpgradeLabel: LocalizedStringResource {
            return .init(
                "your_reservation_request_upgrade_label",
                defaultValue: "Request Upgrade",
                table: "Trip Details",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Your Reservation Request Upgrade"
            )
        }
        
        static var modifyReservationLabel: LocalizedStringResource {
            return .init(
                "your_reservation_request_modify_label",
                defaultValue: "Modify or Cancel Reservation",
                table: "Trip Details",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Your Reservation Modify Reservation"
            )
        }
        
        static var reservationDetailsLabel: LocalizedStringResource {
            return .init(
                "your_reservation_details_label",
                defaultValue: "Reservation Details",
                table: "Trip Details",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Your Reservation Reservation Details label"
            )
        }
        
        static var singleGuestLabel: LocalizedStringResource {
            return .init(
                "your_reservation_single_guest",
                defaultValue: "Guest",
                table: "Trip Details",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Your Reservation Guest label"
            )
        }
        
        static var multipleGuestsLabel: LocalizedStringResource {
            return .init(
                "your_reservation_multiple_guests",
                defaultValue: "Guests",
                table: "Trip Details",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Your Reservation Guests label"
            )
        }
        
        static var getDirectionsConfirmation: LocalizedStringResource {
            return .init(
                "get_directions_confirmation_dialog",
                defaultValue: "Get Directions",
                table: "Trip Details",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Get Directions confirmation dialog text"
            )
        }
        
    }
}

#Preview("Trip Details Screen") {
    TripDetailsScreen()
        .previewLocale(Locale.current.identifier, showControl: true)
        .environment(DataStore.mockStore())
        .environment(\.viewFetcher, ViewFetcher.mockFetcher)
        .environment(TripBuilder.inStay)
        .hotelBrand(.sheraton)
}
