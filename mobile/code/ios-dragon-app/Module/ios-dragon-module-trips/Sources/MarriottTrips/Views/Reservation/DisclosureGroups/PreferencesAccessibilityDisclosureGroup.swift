//
//  PreferencesAccessibilityDisclosureGroup.swift
//  MarriottTrips
//
//  Created by Paul Kim on 9/22/25.
//

import SwiftUI
import CommonUI
import Common

struct PreferencesAccessibilityDisclosureGroup: View {

    @Environment(Trip.self) var trip
    @Environment(\.analytics) private var analytics
    @State private var isExpanded: Bool = false

    var roomPreferences: [RoomPreferences] {
        // Group addOns by ordinal
        let groupedByOrdinal = Dictionary(grouping: trip.addOns) { addon in
            addon.ordinal ?? 1
        }

        // Sort by ordinal and create RoomPreferences
        return groupedByOrdinal.keys.sorted().map { ordinal in
            let addOns = groupedByOrdinal[ordinal] ?? []

            let guaranteed = addOns.filter { addon in
                addon.requestStatus == .guaranteed
            }

            let nonGuaranteed = addOns.filter { addon in
                addon.requestStatus != .guaranteed
            }

            return RoomPreferences(
                roomOrdinal: ordinal,
                guaranteedAddOns: guaranteed,
                nonGuaranteedAddOns: nonGuaranteed
            )
        }
    }

    @ViewBuilder
    func preferencesBulletedList(
        label: LocalizedStringResource,
        addOns: [AddOn]
    ) -> some View {
        if !addOns.isEmpty {
            Text(label)

            ForEach(addOns, id: \.id) { addon in
                HStack(alignment: .top, spacing: 0) {
                    Text("•")
                        .padding(.horizontal, .space.small)
                    Text(addon.description.capitalized)
                }
            }
        }
    }

    @ViewBuilder
    func roomPreferencesView(for preferences: RoomPreferences) -> some View {
        Text(ReservationDetailsScreen.Localizable.roomOrdinalLabel(preferences.roomOrdinal))

        // Guaranteed list
        preferencesBulletedList(
            label: ReservationDetailsScreen.Localizable.guaranteedPreferencesLabel,
            addOns: preferences.guaranteedAddOns
        )

        // Non-guaranteed list
        preferencesBulletedList(
            label: ReservationDetailsScreen.Localizable.notGuaranteedPreferencesLabel,
            addOns: preferences.nonGuaranteedAddOns
        )
    }

    var hasContent: Bool {
        !trip.addOns.isEmpty
    }

    var subtitleText: String {
        let isSmokeFree = trip.property.isSmokeFree
        if isSmokeFree {
            let smokeFree = String(localized: ReservationDetailsScreen.Localizable.smokeFreeHotelLabel)
            let notGuaranteed = String(localized: ReservationDetailsScreen.Localizable.notAllPreferencesGuaranteedLabel)
            return "\(smokeFree) \(notGuaranteed)"
        } else {
            return String(localized: ReservationDetailsScreen.Localizable.notAllPreferencesGuaranteedLabel)
        }
    }

    var body: some View {
        if !trip.addOns.isEmpty {
            DisclosureGroup(ReservationDetailsScreen.Localizable.preferencesAccessibilityDisclosureGroupTitle, isExpanded: $isExpanded) {
                Text(subtitleText)

                // Room preferences as separate direct children
                if hasContent {
                    ForEach(roomPreferences, id: \.roomOrdinal) { preferences in
                        roomPreferencesView(for: preferences)
                    }
                }
            }
            .lineSpacing(3)
            .textStyle(.bodySmall)
            .disclosureGroupStyle(.policy)
            .onChange(of: isExpanded) { _, newValue in
                if newValue {
                    analytics.track(event: TripsAnalytics.TripReservationDetailPage.preferencesAccessibilityExpand(trip))
                }
            }
        } else {
            EmptyView()
        }
    }
}

struct RoomPreferences {
    var roomOrdinal: Int
    var guaranteedAddOns: [AddOn]
    var nonGuaranteedAddOns: [AddOn]
}

extension ReservationDetailsScreen.Localizable {

    static var preferencesAccessibilityDisclosureGroupTitle: LocalizedStringResource {
        return .init(
            "reservation_details_preferences_accessibility_disclosure_group_title",
            defaultValue: "Preferences & Accessibility",
            table: "Reservation Details",
            bundle: .atURL(Bundle.module.bundleURL),
            comment: "Preferences and accessibility disclosure group title"
        )
    }

    static var smokeFreeHotelLabel: LocalizedStringResource {
        return .init(
            "reservation_details_smoke_free_hotel_label",
            defaultValue: "This hotel is smoke-free.",
            table: "Reservation Details",
            bundle: .atURL(Bundle.module.bundleURL),
            comment: "Smoke-free hotel label"
        )
    }

    static var notAllPreferencesGuaranteedLabel: LocalizedStringResource {
        return .init(
            "reservation_details_not_all_preferences_guaranteed_label",
            defaultValue: "Please note that not all preferences are guaranteed, we will do our best to accommodate.",
            table: "Reservation Details",
            bundle: .atURL(Bundle.module.bundleURL),
            comment: "Not all preferences guaranteed label"
        )
    }

    static func roomOrdinalLabel(_ ordinal: Int) -> LocalizedStringResource {
        return .init(
            "reservation_details_room_ordinal_label",
            defaultValue: "Room \(ordinal)",
            table: "Reservation Details",
            bundle: .atURL(Bundle.module.bundleURL),
            comment: "Room ordinal label for preferences"
        )
    }

    static var guaranteedPreferencesLabel: LocalizedStringResource {
        return .init(
            "reservation_details_guaranteed_preferences_label",
            defaultValue: "Guaranteed:",
            table: "Reservation Details",
            bundle: .atURL(Bundle.module.bundleURL),
            comment: "Guaranteed preferences label"
        )
    }

    static var notGuaranteedPreferencesLabel: LocalizedStringResource {
        return .init(
            "reservation_details_not_guaranteed_preferences_label",
            defaultValue: "Not Guaranteed:",
            table: "Reservation Details",
            bundle: .atURL(Bundle.module.bundleURL),
            comment: "Not guaranteed preferences label"
        )
    }

}

#Preview {
    PreferencesAccessibilityDisclosureGroup()
        .previewLocale(Locale.current.identifier, showControl: true)
        .trip(TripBuilder.checkInEligible)
        .padding(.horizontal)
}
