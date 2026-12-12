//
//  TripDetailsReservationSection.swift
//  MarriottTrips
//
//  Created by Paul Kim on 9/21/25.
//

import AEPAnalytics
import SwiftUI
import CommonUI

struct TripDetailsReservationSection: View {
    var isReservationSummaryLoading: Bool = false

    @Environment(Trip.self) private var trip: Trip
    @Environment(\.navControl) private var navControl
    
    var body: some View {
//        .accessibilityIdentifier("yourReservationTitle")
        GroupBox(TripDetailsScreen.Localizable.yourReservationTitle) {
            VStack(alignment: .leading, spacing: 0) {
                roomCard
                reservationLinkList
            }
        }
        .groupBoxStyle(.boxShadow)
    }

    @ViewBuilder
    private var roomCard: some View {
        Group {
            if isReservationSummaryLoading {
                RoomListItemSkeleton()
            } else {
                RoomListItem()
                    .onTapGesture {
                        navControl.push(TripDestination.reservationDetails)
                    }
                    .trackInteractionAnalytics(for: .onTap) {
                        TripsAnalytics.TripsDetailPage.viewReservationDetail(trip)
                    }
            }
        }
        .padding(.bottom, .space.large)
    }

    @ViewBuilder
    private var reservationLinkList: some View {
        ListStack {
            ForEach(trip.detailsLayout.reservationLinkListItems) { item in
                switch item {
                case .requestUpgrade:
                    TripsLinkListItem(icon: .hospitality(type: .upgrade_requested), text: TripDetailsScreen.Localizable.requestUpgradeLabel) {
                        navControl.startSubpath(tag: NavigationTag.beforeAwards(tripId: trip.id).tag)
                        navControl.push(TripDestination.awards(isFromNotificationScreen: false))
                    }
                    .accessibilityIdentifier("requestUpgradeItem")
                case .modifyOrCancelReservation:
                    TripsLinkListItem(icon: .system(type: .edit), text: TripDetailsScreen.Localizable.modifyReservationLabel) {
                        navControl.push(TripDestination.modifyReservation)
                    }
                    .accessibilityIdentifier("modifyOrCancelReservationButton")
                }
            }
        }
        .listStackStyle(.separatedList)
    }

    struct RoomListItemSkeleton: View {
        var body: some View {
            HStack(spacing: 0) {
                SkeletonImage()
                    .frame(width: 109, height: 109)
                    .accessibilityIdentifier("roomImagesSkeleton")

                VStack(alignment: .leading, spacing: .space.medium) {
                    SkeletonText(size: .medium, length: .full)
                    SkeletonText(size: .medium, length: .full)
                    SkeletonText(size: .medium, length: .half)
                }
                .padding(.horizontal, .spaceRole.cardMarginDefault)
                .frame(maxWidth: .infinity, alignment: .leading)
            }
            .background(.theme.background.content)
            .cornerRadius(.borderRadius.cardDefault)
            .shadow(color: .black.opacity(0.07), radius: 10, x: 0, y: 4)
        }
    }

    struct RoomListItem: View {
        @Environment(Trip.self) private var trip

        var guestCountAndLengthText: Text {
            if let guestCount = trip.localizations.guestCount {
                return Text(guestCount) + Text(", ") + Text(trip.localizations.lengthOfStay)
            } else {
                return Text(trip.localizations.lengthOfStay)
            }
        }

        var body: some View {
            HStack(spacing: 0) {
                AsyncImageView(source: trip.room.images.first)
                    .frame(width: 109, height: 109)
                    .aspectRatio(1, contentMode: .fill)
                    .accessibilityElement(children: .contain)
                    .accessibilityIdentifier("roomImages")
                VStack(alignment: .leading, spacing: .space.medium) {
                    Text(title)
                        .textStyle(.subtitleSmall)
                        .accessibilityIdentifier("roomDescription")
                    guestCountAndLengthText
                        .accessibilityIdentifier("guestInfo")
                    .textStyle(.bodyExtraSmall)
                }
                .padding(.horizontal, .spaceRole.cardMarginDefault)
                .frame(maxWidth: .infinity, alignment: .leading)
            }
            .background(.theme.background.content)
            .foregroundStyle(.theme.text.default)
            .cornerRadius(.borderRadius.cardDefault)
            .shadow(color: .black.opacity(0.07), radius: 10, x: 0, y: 4)
            .contentShape(Rectangle())
        }

        var title: String {
            trip.room.fullDisplayText ?? ""
        }

    }

}

#Preview {
    ScrollView {
        TripDetailsReservationSection()
            .previewLocale(Locale.current.identifier, showControl: true)
            .environment(DataStore.mockStore())
            .environment(TripBuilder.future)
            .hotelBrand(.fairfield)
    }
}
