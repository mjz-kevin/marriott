//
//  SwiftUIView.swift
//  MarriottTrips
//
//  Created by Alan Downs on 12/23/24.
//

import SwiftUI
import CommonUI

struct TripCardView: View {
    @Environment(DataStore.self) private var dataStore: DataStore
    @Environment(\.navControl) var navControl
    @Environment(Trip.self) var trip: Trip
    @UserPreferences(RoomVisibilitySettings.self) private var roomVisibility

    var confirmationNumberLabel: LocalizedStringResource {
        Localizable.confirmationNumberLabel(trip.confirmationNumber)
    }
    
    var cancellationNumberLabel: LocalizedStringResource? {
        guard let cancellationNumber: String = trip.cancellationNumber else { return nil }
        return Localizable.cancellationNumberLabel(cancellationNumber)
    }
    
    var lengthOfStayLabel: LocalizedStringResource {
        trip.localizations.lengthOfStay
    }
    
    var roomNumberLabel: LocalizedStringResource? {
        trip.localizations.roomNumbers.first
    }
    
    // TODO: add missing points in Trip
    var pointsEarnedLabel: LocalizedStringResource {
        trip.localizations.pointsEarned
    }

    var body: some View {
        // TODO: fix spacing around the roomNumbers section
        VStack(spacing: 0) {
            ForEach(trip.cardLayout.sections, id: \.self) { section in
                switch section {
                case .hero:
                    TripCardHeroView()
                case .tripSummary:
                    tripSummaryView
//                        .onTapGesture {
//                            navControl.push(TripsDestination.tripContainer(rootDestination: .details, with: trip))
//                        }
                    HorizontalDivider()
                case .roomNumbers:
                    roomNumberSection
                case .quickActions:
                    TripCardQuickActionsView()
                }
            }
        }
        .frame(maxWidth: .infinity)
        .background(.theme.background.card)
//        .clipShape(RoundedRectangle(cornerRadius: 16, style: .continuous))
        .cornerRadius(14)
        .accessibilityElement(children: .contain)
        .accessibilityIdentifier("tripCard")
    }
    
    @ViewBuilder var tripSummaryView: some View {
        VStack(alignment: .leading, spacing: .space.small) {
            Text(trip.property.name ?? "")
                .textStyle(.subtitleMedium)
                .foregroundStyle(.theme.text.default)
                .accessibilityIdentifier("propertyName")
            
            (
                Text(trip.stayLocalDateRange, format: .localDate.interval.monthDay)
                + Text(" ")
                + Text(lengthOfStayLabel)
            )
            .textStyle(.bodySmall)
            .foregroundStyle(.theme.text.default)
            .accessibilityIdentifier("stayDurationText")
            
            if trip.cardLayout.isConfirmationNumberLabelVisible {
                Text(confirmationNumberLabel)
                    .textStyle(.bodySmall)
                    .foregroundStyle(.theme.text.default)
                    .accessibilityIdentifier("confirmationNumberLabel")
            }
            
            if trip.cardLayout.isCancellationNumberLabelVisible, let cancellationNumberLabel: LocalizedStringResource  {
                Text(cancellationNumberLabel)
                    .textStyle(.bodySmall)
                    .foregroundStyle(.theme.text.default)
                    .accessibilityIdentifier("confirmationNumberLabel")
            }
            
            if trip.cardLayout.isPointsEarnedLabelVisible {
                Text(pointsEarnedLabel)
                    .textStyle(.bodySmall)
                    .foregroundStyle(.theme.text.default)
                    .accessibilityIdentifier("pointsEarnedLabel")
            }
        }
        .padding(.spaceRole.cardMarginDefault)
        .frame(maxWidth: .infinity, alignment: .leading)
    }
    
    @ViewBuilder var roomNumberSection: some View {
        if let roomNumberLabel {
            VStack(spacing: 0) {
                ListToggle(
                    text: String(localized: roomNumberLabel),
                    isVisible: $roomVisibility.roomNumbersVisible,
                    type: .medium,
                    textMask: .allNumbers
                )
            }
            .background(.theme.background.base)
            .cornerRadius(.borderRadius.small)
            .padding(.horizontal, .space.large)
            .padding(.vertical, .space.medium)
        }
    }
    
}

extension TripCardView {
    struct Localizable {
        static func confirmationNumberLabel(_ number: String) -> LocalizedStringResource {
            return .init(
                "trip_card_confirmation_number_label",
                defaultValue: "Confirmation No. \(number)",
                table: "Trip Card",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Confirmation number label with number"
            )
        }
        static func cancellationNumberLabel(_ number: String) -> LocalizedStringResource {
            return .init(
                "trip_card_cancellation_number_label",
                defaultValue: "Cancellation No. \(number)",
                table: "Trip Card",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Cancellation number label with number"
            )
        }
    }
}


#Preview("All Phases") {
    let trips: [(String, Trip)] = [
        ("Future", TripBuilder.future),
        ("Pre-Arrival", TripBuilder.preArrival),
        ("Check-In Eligible", TripBuilder.checkInEligible),
        ("Check-In Modifiable", TripBuilder.checkInModifiable),
        ("Day of Arrival", TripBuilder.dayOfArrival),
        ("In Stay", TripBuilder.inStay),
        ("Check-Out Eligible", TripBuilder.checkOutEligible),
        ("Checked Out", TripBuilder.checkedOut),
        ("Past", TripBuilder.past),
        ("Cancelled", TripBuilder.cancelled)
    ]

    ScrollView {
        VStack(spacing: .spaceRole.cardMarginDefault) {
            ForEach(trips, id: \.0) { title, trip in
                VStack(alignment: .leading, spacing: .space.medium) {
                    Text(title)
                        .textStyle(.subtitleMedium)
                        .foregroundStyle(.theme.text.default)

                    TripCardView()
                        .environment(DataStore.mockStore())
                        .environment(trip)
                }
            }
        }
        .padding(.spaceRole.cardMarginDefault)
    }
    .background(.theme.background.base)
    .hotelBrand(.marriottHotels)
    .previewLocale(Locale.current.identifier, showControl: true)
}

#Preview("Future Trip") {
    TripCardView()
        .previewLocale(Locale.current.identifier, showControl: true)
        .environment(DataStore.mockStore())
        .environment(TripBuilder.future)
        .hotelBrand(.fairfield)
}

#Preview("Pre-Arrival") {
    TripCardView()
        .previewLocale(Locale.current.identifier, showControl: true)
        .environment(DataStore.mockStore())
        .environment(TripBuilder.preArrival)
        .hotelBrand(.sheraton)
}

#Preview("Check-In Eligible") {
    TripCardView()
        .previewLocale(Locale.current.identifier, showControl: true)
        .environment(DataStore.mockStore())
        .environment(TripBuilder.checkInEligible)
        .hotelBrand(.westin)
}

#Preview("Check-In Modifiable") {
    TripCardView()
        .previewLocale(Locale.current.identifier, showControl: true)
        .environment(DataStore.mockStore())
        .environment(TripBuilder.checkInModifiable)
        .hotelBrand(.fourPoints)
}

#Preview("Day of Arrival") {
    TripCardView()
        .previewLocale(Locale.current.identifier, showControl: true)
        .environment(DataStore.mockStore())
        .environment(TripBuilder.dayOfArrival)
        .hotelBrand(.courtyard)
}

#Preview("In Stay") {
    TripCardView()
        .border(.red)
        .previewLocale(Locale.current.identifier, showControl: true)
        .environment(DataStore.mockStore())
        .environment(TripBuilder.inStay)
        .hotelBrand(.sheraton)
}

#Preview("Check-Out Eligible") {
    TripCardView()
        .previewLocale(Locale.current.identifier, showControl: true)
        .environment(DataStore.mockStore())
        .environment(TripBuilder.checkOutEligible)
        .hotelBrand(.stRegis)
}

#Preview("Checked Out") {
    TripCardView()
        .border(.red)
        .previewLocale(Locale.current.identifier, showControl: true)
        .environment(DataStore.mockStore())
        .environment(TripBuilder.checkedOut)
        .hotelBrand(.acHotels)
}



