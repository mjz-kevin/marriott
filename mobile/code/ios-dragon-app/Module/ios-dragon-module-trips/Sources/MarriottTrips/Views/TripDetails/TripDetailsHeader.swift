//
//  TripDetailsHeader.swift
//  MarriottTrips
//
//  Created by Paul Kim on 10/5/25.
//

import AEPAnalytics
import SwiftUI
import CommonUI

struct TripDetailsHeader: View {
    @Environment(Trip.self) private var trip: Trip
    @Environment(\.navControl) private var navControl
    @Environment(\.dismiss) var dismiss
    @TripStorage(\.notificationReadState) var readState
    @State private var showCallUsDialog = false
    @State private var showGetDirectionsDialog = false

    var hasUnreadNotifications: Bool {
        readState.hasUnread(in: trip.displayableNotifications)
    }

    var brandName: String {
        trip.property.data?.name ?? ""
    }

    var body: some View {
        ZStack(alignment: .top) {
            VStack(spacing: 8) {
                if let brandCode = trip.property.brand.id {
                    BrandLogoImage(brandCode: brandCode, alignment: .center, renderingMode: .template(AnyShapeStyle(.white)))
                        .frame(height: 80)
                        .accessibilityIdentifier("brandLogo")
                }

                Text(brandName)
                    .textStyle(.subtitleMedium)
                    .foregroundStyle(.theme.text.defaultInverse)
                    .accessibilityIdentifier("propertyBrandName")
                
                headerQuickActions
            }
        }
        .aspectRatio(375 / 180, contentMode: .fit)
        .frame(maxWidth: .infinity)
        .padding(.top, 4)
        .padding(.bottom, .space.xLarge)
        .padding(.horizontal, .space.xLarge)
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
    }

    @ViewBuilder
    private var notificationButton: some View {
        Button {
            navControl.push(TripDestination.notifications(isFromAward: false))
        } label: {
            ZStack(alignment: .topTrailing) {
                Image.icon(.system(type: .bell), size: .medium, color: .defaultInverse)
                    .padding(11)
            }
            .frame(width: 46, height: 46)
            .background(Color.theme.solidOverlay.blur)
            .cornerRadius(8)
        }
        .accessibilityIdentifier("notificationButton")
        .indicatorBadge(isVisible: hasUnreadNotifications, size: .large)
    }

    @ViewBuilder
    private var headerQuickActions: some View {
        HStack(spacing: .space.large) {
            Button {
                navControl.push(ExternalDestination.hotelDetailsView(property: trip.property))
            } label: {
                Image.icon(.system(type: .alert), size: .small)
                    .padding(8)
            }
            .trackInteractionAnalytics(for: .onTap, {
                TripsAnalytics.TripsDetailPage.wyhLink("Hotel Details", trip)
            })
            .accessibilityIdentifier("alertButton")

            Button {
                let phones = trip.property.phoneNumbers
                if phones.count == 1, let phone = phones.first {
                    callPhone(phone)
                } else {
                    showCallUsDialog = true
                }
            } label: {
                Image.icon(.system(type: .phone), size: .small)
                    .padding(8)
            }
            .trackInteractionAnalytics(for: .onTap, {
                TripsAnalytics.TripsDetailPage.QuickAction.callUs(trip)
            })
            .accessibilityIdentifier("phoneButton")

            Button {
                showGetDirectionsDialog = true
            } label: {
                Image.icon(.hospitality(type: .directions), size: .small)
                    .padding(8)
            }
            .trackInteractionAnalytics(for: .onTap, {
                TripsAnalytics.TripsDetailPage.QuickAction.getDirections(trip)
            })
            .accessibilityIdentifier("directionsButton")
        }
        .foregroundStyle(.theme.icon.defaultInverse)
    }

    private func callPhone(_ phoneNumber: String) {
        guard let url = URL(string: "tel://\(phoneNumber)"),
              UIApplication.shared.canOpenURL(url) else { return }
        UIApplication.shared.open(url)
    }
}

#Preview("Trip Details Header") {
    TripDetailsHeader()
        .previewLocale(Locale.current.identifier, showControl: true)
        .trip(TripBuilder.inStay)
        .hotelBrand(.sheraton)
}
