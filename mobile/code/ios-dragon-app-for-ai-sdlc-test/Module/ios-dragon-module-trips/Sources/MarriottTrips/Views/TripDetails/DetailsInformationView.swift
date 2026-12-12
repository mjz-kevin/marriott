//
//  File.swift
//  MarriottTrips
//
//  Created by Alan Downs on 3/4/25.
//

import SwiftUI
import CommonUI
import Common

struct DetailsInformationView: View {

    @Environment(Trip.self) private var trip: Trip
    @Environment(\.colorTheme) var theme: Theme
    @Environment(\.navControl) private var navControl
    @Environment(\.analytics) private var analytics

    @State private var hasInitializedCarousel: Bool = false

    private var hasRoomLinkListItems: Bool {
        !trip.reservationDetailsLayout.roomLinkListItems.isEmpty
    }

    var body: some View {
        GroupBox {
            VStack(alignment: .leading, spacing: 0) {
                roomCard
                    .shadow(type: .shadow04)
                    .padding(.bottom, hasRoomLinkListItems ? .space.large : 0)
                linkList
            }
        } label: {
            detailsHeader
        }

//        GroupBox {
//            VStack(alignment: .leading, space: .spaceLarge) {
//                
//                
//            }
//        }
        .groupBoxStyle(.boxShadow)
        .padding(.top, -.space.xLarge)
    }
    
    var confirmationNumberLabel: LocalizedStringResource {
        ReservationDetailsScreen.Localizable.confirmationNumber(trip.confirmationNumber)
    }
    
    var propertyName: String? {
        trip.property.name
    }
    
    var stayDatesAndLengthText: Text {
        Text(trip.stayLocalDateRange, format: .localDate.interval.monthDay)
        + Text(" ")
        + Text("(\(trip.localizations.lengthOfStay))")
    }
    
    var roomAndGuestCountText: Text? {
        switch (trip.localizations.roomCount, trip.localizations.guestCount) {
        case let (.some(roomCount), .some(guestCount)):
            return Text(roomCount) + Text(", ") + Text(guestCount)
        case let (.some(roomCount), .none):
            return Text(roomCount)
        case let (.none, .some(guestCount)):
            return Text(guestCount)
        case (.none, .none):
            return nil
        }
    }
    
    var carouselAspectRatio: CGFloat { 311 / 132 }
    
    private var confirmationNumberText: some View {
        Text(confirmationNumberLabel)
            .textCase(.uppercase)
            .textStyle(.overline)
            .foregroundStyle(.theme.text.alternate)
            .accessibilityIdentifier("confirmationNumber")
    }

    var detailsHeader: some View {
        VStack(alignment: .leading, spacing: .space.large) {
            if let channelSourceLabel = trip.reservationDetailsLayout.channelSourceLabel {
                VStack(alignment: .leading, spacing: .space.medium) {
                    Text(channelSourceLabel)
                        .textStyle(.bodyExtraSmall)
                        .foregroundStyle(.theme.text.default)
                    confirmationNumberText
                }
            } else {
                confirmationNumberText
            }

            if let propertyName {
                Text(propertyName)
                    .textStyle(.subtitleMedium)
                    .foregroundStyle(.theme.text.default)
                    .accessibilityIdentifier("propertyName")
            }
            
            VStack(alignment: .leading, spacing: .space.small) {
                stayDatesAndLengthText
                roomAndGuestCountText
            }
            .textStyle(.bodySmall)
            .foregroundStyle(.theme.text.default)
        }
    }
    
    var roomCard: some View {
        VStack(spacing: 0) {
            HeroCarousel(sources: trip.room.images)
                .aspectRatio(carouselAspectRatio, contentMode: .fit)
                .onPreferenceChange(CarouselStatePreferenceKey.self) { state in
                    guard let state = state else { return }
                    if hasInitializedCarousel {
                        analytics.track(event: TripsAnalytics.TripReservationDetailPage.reservationDetailBannerSwipe(state.index, trip))
                    } else {
                        hasInitializedCarousel = true
                    }
                }

            VStack(alignment: .leading) {
                HStack {
                    VStack(alignment: .leading, spacing: 0) {
                        Text(trip.room.fullDisplayText ?? "")
                            .fixedSize(horizontal: false, vertical: true)
                            .textStyle(.subtitleMedium)
                            .foregroundStyle(.theme.text.default)
                            .multilineTextAlignment(.leading)
                            .accessibilityIdentifier("roomInformation")

                        TertiaryButton(ReservationDetailsScreen.Localizable.roomDetailsButtonLabel, type: .rightIcon(icon: .system(type: .arrow_right))) {
                            analytics.track(event: TripsAnalytics.TripReservationDetailPage.roomDetailsCTA(trip))
                            navControl.push(ExternalDestination.roomDetailsView(
                                productId: trip.room.productId,
                                roomName: trip.room.name,
                                roomDescription: trip.room.description,
                                property: trip.property
                            ))
                        }
                    }
                }
                .padding(16)
                .frame(maxWidth: .infinity, alignment: .leading)
            }
        }
        .background(.theme.background.card)
        .cornerRadius(14)
    }
    
    @ViewBuilder
    var linkList: some View {
        if hasRoomLinkListItems {
            ListStack {
                ForEach(trip.reservationDetailsLayout.roomLinkListItems) { item in
                    switch item {
                    case .awards:
                        // TODO: need to update leading icon https://www.figma.com/design/yqBK2HQexHrxhPx8ZNuA4H/Trips-CN-App?node-id=2073-130267&m=dev
                        ListLink(ReservationDetailsScreen.Localizable.nightlyAwardsUpgrade, leadingIcon: .loyalty(type: .suite_night_awards)) {
                            navControl.startSubpath(tag: NavigationTag.beforeAwards(tripId: trip.id).tag)
                            navControl.push(TripDestination.awards(isFromNotificationScreen: false))
                        }
                        .accessibilityIdentifier("upgradeAward")

                    case .upsells:
                        ListLink(ReservationDetailsScreen.Localizable.upgradeYourRoom, leadingIcon: .loyalty(type: .extra_free_nights)) {
                            navControl.push(TripDestination.upsells)
                        }
                        .accessibilityIdentifier("roomUpgrade")

                    case .customize:
                        // TODO: - reimplement when ready
                        EmptyView()
//                    ListLink(ReservationDetailsScreen.Localizable.customizeStayLabel, leadingIcon: .hospitality(type: .bed)) {
//                        navControl.push(TripDestination.customizeStay)
//                    }
//                    .accessibilityIdentifier("customizeStay")
                    }
                }
                .accessibilityElement(children: .contain)
            }
        }
    }
}


#Preview("Details Information") {
//    BonvoyNavigationStack {
        DetailsInformationView()
            .previewLocale(Locale.current.identifier, showControl: true)
            .environment(DataStore.mockStore())
            .hotelBrand(.sheraton)
            .trip(TripBuilder.dayOfArrival)
//    }
}
