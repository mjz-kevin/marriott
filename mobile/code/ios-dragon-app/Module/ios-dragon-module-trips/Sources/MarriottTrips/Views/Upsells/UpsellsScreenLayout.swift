//
//  UpsellsScreenLayout.swift
//  MarriottTrips
//
//  Created by Paul Kim on 11/12/25.
//

import Foundation

extension Trip {
    var upsellsScreenLayout: UpsellsScreenLayout {
        UpsellsScreenLayout(trip: self)
    }

    struct UpsellsScreenLayout {
        let trip: Trip
    }
}

extension Trip.UpsellsScreenLayout {
    // MARK: - Computed Properties

    /// Title for the current room display
    var currentRoomTitle: String {
        trip.room.fullDisplayText ?? String(localized: Localizable.currentRoomLabel)
    }

    /// List of upsell options to display (limited to 8)
//    var upsellOptions: [UpsellOption] {
//        Array(trip.upsells.options.prefix(8))
//    }

    // MARK: - Localization

    struct Localizable {
        static let screenTitle = LocalizedStringResource(
            "upsells_screen_title",
            defaultValue: "Room Upgrades",
            table: "Upsells",
            bundle: .atURL(Bundle.module.bundleURL)
        )

        static let currentRoomSectionTitle = LocalizedStringResource(
            "upsells_current_room_section_title",
            defaultValue: "Your Current Room",
            table: "Upsells",
            bundle: .atURL(Bundle.module.bundleURL)
        )

        static let currentRoomLabel = LocalizedStringResource(
            "upsells_current_room_label",
            defaultValue: "Current Room",
            table: "Upsells",
            bundle: .atURL(Bundle.module.bundleURL)
        )

        static let upgradeOptionsSectionTitle = LocalizedStringResource(
            "upsells_upgrade_options_section_title",
            defaultValue: "Upgrade Options",
            table: "Upsells",
            bundle: .atURL(Bundle.module.bundleURL)
        )

        static let redeemAwardsTitle = LocalizedStringResource(
            "upsells_redeem_awards_title",
            defaultValue: "Redeem Nightly Upgrade Awards",
            table: "Upsells",
            bundle: .atURL(Bundle.module.bundleURL)
        )

        static let redeemAwardsDescription = LocalizedStringResource(
            "upsells_redeem_awards_description",
            defaultValue: "Use your awards to upgrade your room",
            table: "Upsells",
            bundle: .atURL(Bundle.module.bundleURL)
        )
    }
}
