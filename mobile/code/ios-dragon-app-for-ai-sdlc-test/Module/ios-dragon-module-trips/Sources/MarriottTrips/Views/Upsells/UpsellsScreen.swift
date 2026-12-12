//
//  UpsellsScreen.swift
//  MarriottTrips
//
//  Created by Paul Kim on 9/3/25.
//

import SwiftUI
import CommonUI
import Common

struct UpsellsScreen: View {
    
    @Environment(DataStore.self) private var dataStore: DataStore
    @Environment(Trip.self) private var trip: Trip
    @Environment(\.dismiss) private var dismiss
//    @Environment(\.viewFetcher) private var viewFetcher
    @Environment(\.navControl) private var navControl
  
    @State private var scrollOffset: CGFloat = 0

    private var layout: Trip.UpsellsScreenLayout {
        trip.upsellsScreenLayout
    }
    
    var body: some View {
        ScrollView {
            // Your Current Room Section
            CurrentRoomSection()
                
            // Your Upgrade Options Section
            GroupBox(Localizable.yourUpgradeOptionsLabel) {
                VStack(spacing: .space.demiXLarge) {
                    ForEach(trip.upsells.options) { option in
                        UpsellOptionCard(option: option)
                            .shadow(type: .shadow04)
                    }

                    // Redeem Nightly Upgrade Awards
                    if trip.showAwardUpgradeEntry {
                        redeemAwardsSection
                    }
                }
            }
            .groupBoxStyle(.boxShadow)
        }
//        .safeAreaPadding(.horizontal, .spaceRole.appMargin)
        .background(.theme.background.base)
//        .scrollIndicators(.never)
        .onScrollOffsetChange { scrollOffset = $0 }
        .collapsibleHeaderSimple(title: String(localized: Localizable.upgradeYourRoomTitle), scrollOffset: $scrollOffset)
        .loadTask(id: trip.id) {
            try await dataStore.send(
                action: .updateTrip(trip, segments: [.room]),
                requestId: "update room for trip with confirmation number \(trip.confirmationNumber)"
            )
            try await dataStore.send(
                action: .updateTrip(trip, segments: [.upsells]),
                requestId: "update upsells for trip with confirmation number \(trip.confirmationNumber)"
            )
        }
    }
    
    // MARK: - Current Room Section
    
//    var currentRoomSection: some View {
//        Section {
////            VStack(alignment: .leading, spacing: .space.large) {
//                
//                
//                currentRoomCard
////            }
//        } header: {
//            Text(Localizable.yourCurrentRoomLabel)
//                .textStyle(.subtitleLarge)
//                .foregroundStyle(.theme.text.default)
//            //                .padding(.horizontal, .space.large)
//        }
//        .sectionStyle(.boxShadow)
////        .padding(.top, .space.large)
//    }
    
//    var currentRoomCard: some View {
//        HStack(spacing: .space.large) {
//            // Room image
//            AsyncImageView(source: trip.room.images.first)
//                .frame(width: 80, height: 80)
//                .clipShape(RoundedRectangle(cornerRadius: .borderRadius.medium))
//            
//            VStack(alignment: .leading, spacing: .space.small) {
//                Text(currentRoomTitle)
//                    .textStyle(.subtitleMedium)
//                    .foregroundStyle(.theme.text.default)
//                    .lineLimit(2)
//                
//                Button(action: {}) {
//                    HStack(spacing: .space.small) {
//                        Text(Localizable.roomDetailsLabel)
//                            .textStyle(.buttonSmall)
//                            .foregroundStyle(.theme.text.default)
//                        Image(systemName: "chevron.right")
//                            .font(.caption)
//                            .foregroundStyle(.theme.text.default)
//                    }
//                }
//            }
//            
//            Spacer()
//        }
////        .padding(.space.large)
////        .background(.theme.background.card)
////        .clipShape(RoundedRectangle(cornerRadius: .borderRadius.medium))
////        .shadow(type: .shadow02)
////        .padding(.horizontal, .space.large)
//    }
    
    // MARK: - Upgrade Options Section
    
    var upgradeOptionsSection: some View {
        GroupBox(Localizable.yourUpgradeOptionsLabel) {
            VStack(spacing: .space.medium) {
                ForEach(trip.upsells.options) { upsell in
                    UpsellCardView(upsell: upsell)
                }
            }
        }
        .groupBoxStyle(.boxShadow)
    }
    
    // MARK: - Redeem Awards Section
    
    var redeemAwardsSection: some View {
        Button {
            navControl.startSubpath(tag: NavigationTag.beforeAwards(tripId: trip.id).tag)
            navControl.push(TripDestination.awards(isFromNotificationScreen: false))
        } label: {
            HStack(spacing: .space.large) {
                Image(systemName: "moon.stars.fill")
                    .foregroundStyle(.theme.icon.decorative)
                    .font(.title3)
                
                Text(Localizable.redeemNightlyUpgradeAwardsLabel)
                    .textStyle(.subtitleMedium)
                    .foregroundStyle(.theme.text.default)
                
                Spacer()
                
                Image(systemName: "chevron.right")
                    .foregroundStyle(.theme.text.alternate)
                    .font(.caption)
            }
            .padding(.space.large)
            .background(.theme.background.card)
            .clipShape(RoundedRectangle(cornerRadius: .borderRadius.medium))
            .shadow(type: .shadow02)
        }
        .buttonStyle(.scale)
    }
    
}

fileprivate struct CurrentRoomSection: View {

    @Environment(Trip.self) private var trip: Trip
    @Environment(\.navControl) var navControl

    private var layout: Trip.UpsellsScreenLayout {
        trip.upsellsScreenLayout
    }

    var roomName: String {
        layout.currentRoomTitle
    }
    
    var buttonTitle: LocalizedStringResource {
        UpsellsScreen.Localizable.roomDetailsLabel
    }
    
    var body: some View {
        GroupBox(String(localized: UpsellsScreen.Localizable.yourCurrentRoomLabel)) {
            HStack(spacing: .space.large) {
                // Room image
                AsyncImageView(source: trip.room.images.first)
                    .frame(width: 80, height: 80)
                    .clipShape(RoundedRectangle(cornerRadius: .borderRadius.medium))
                
                VStack(alignment: .leading, spacing: .space.small) {
                    Text(roomName)
                        .textStyle(.subtitleMedium)
                        .foregroundStyle(.theme.text.default)
                        .lineLimit(2)
                    
                    Button {
                        navControl.push(ExternalDestination.roomDetailsView(
                            productId: trip.room.productId,
                            roomName: trip.room.name,
                            roomDescription: trip.room.description,
                            property: trip.property
                        ))
                    } label: {
                        HStack(spacing: .space.small) {
                            Text(buttonTitle)
                                .textStyle(.buttonSmall)
                                .foregroundStyle(.theme.text.default)
                            Image(systemName: "chevron.right")
                                .font(.caption)
                                .foregroundStyle(.theme.text.default)
                        }
                    }
                }
                
                Spacer()
            }
        }
        .groupBoxStyle(.boxShadow)
    }
}

fileprivate struct UpsellOptionCard: View {

    @Environment(Trip.self) var trip
    @Environment(\.viewFetcher) private var viewFetcher
    @Environment(\.navControl) private var navControl

    var option: UpsellOption

    var priceValue: Decimal {
        option.averageNightlyRate.majorUnits
    }

    var currencyCode: String {
        option.averageNightlyRate.currencyCode
    }

    var body: some View {
        VStack(spacing: 0) {
            HeroCarousel(sources: option.images)
                .aspectRatio(311/132, contentMode: .fit)
            VStack(alignment: .leading, spacing: .space.large) {
                VStack(alignment: .leading, spacing: .space.medium) {
                    Text(option.nameAndDescription ?? "")
                        .textStyle(.subtitleMedium)
                    Button {
                        navControl.push(ExternalDestination.roomDetailsView(
                            productId: option.productId,
                            roomName: option.name,
                            roomDescription: option.description,
                            property: trip.property
                        ))
                    } label: {
                        HStack(spacing: 0) {
                            Text(UpsellsScreen.Localizable.roomDetailsLabel)
                                .textStyle(.buttonSmall)
                            Image.icon(.system(type: .arrow_right), size: .small)
                                .foregroundStyle(.theme.icon.default)
                        }
                    }
                }
                HorizontalDivider()
                HStack {
                    HStack(alignment: .lastTextBaseline) {
                        Text("+\(option.averageNightlyRate, format: .monetaryAmount.ungrouped)")
                            .textStyle(.priceActive)
                        Text("\(currencyCode) / \(UpsellsScreen.Localizable.perNightLabel)")
                            .textStyle(.labelExtraSmall)
                    }
                    .frame(maxWidth: .infinity, alignment: .leading)
                    
                    Button {
                        viewFetcher.requestModifyBooking(confirmationNumber: trip.confirmationNumber, property: trip.property, type: .roomUpgrade(productId: option.productId))
                    } label: {
                        Text(UpsellsScreen.Localizable.upgradeButtonLabel)
                            .textStyle(.buttonSmall)
                            .padding(.horizontal, .space.large)
                            .padding(.vertical, .space.medium)
                            .foregroundStyle(.theme.text.defaultInverse)
                    }
                    .background(.black)
                    .cornerRadius(.infinity)
                }
            }
            .padding(.spaceRole.cardMarginDefault)
        }
        .background(.theme.background.card)
        .cornerRadius(.borderRadius.large)
    }
}

// MARK: - Localizable

extension UpsellsScreen {
    
    struct Localizable {
        static var upgradeYourRoomTitle: LocalizedStringResource {
            return .init(
                "upsells_upgrade_your_room_title",
                defaultValue: "Upgrade Your Room",
                table: "Upsells",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Upsells Upgrade Your Room Title"
            )
        }
        
        static var yourCurrentRoomLabel: LocalizedStringResource {
            return .init(
                "upsells_your_current_room_label",
                defaultValue: "Your Current Room",
                table: "Upsells",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Upsells Your Current Room Label"
            )
        }
        
        static var roomDetailsLabel: LocalizedStringResource {
            return .init(
                "upsells_room_details_label",
                defaultValue: "Room Details",
                table: "Upsells",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Upsells Room Details Label"
            )
        }
        
        static var yourUpgradeOptionsLabel: LocalizedStringResource {
            return .init(
                "upsells_your_upgrade_options_label",
                defaultValue: "Your Upgrade Options",
                table: "Upsells",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Upsells Your Upgrade Options Label"
            )
        }
        
        static var redeemNightlyUpgradeAwardsLabel: LocalizedStringResource {
            return .init(
                "upsells_redeem_nightly_upgrade_awards_label",
                defaultValue: "Redeem Nightly Upgrade Awards",
                table: "Upsells",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Upsells Redeem Nightly Upgrade Awards Label"
            )
        }
        
        static var currentRoomLabel: LocalizedStringResource {
            return .init(
                "upsells_current_room_label",
                defaultValue: "Current Room",
                table: "Upsells",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Upsells Current Room Label"
            )
        }

        static var perNightLabel: LocalizedStringResource {
            return .init(
                "upsell_card_per_night_label",
                defaultValue: "Night",
                table: "Upsells",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Upsell Card per night label"
            )
        }

        static var upgradeButtonLabel: LocalizedStringResource {
            return .init(
                "upsell_card_upgrade_button_label",
                defaultValue: "Upgrade",
                table: "Upsells",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Upsell Card upgrade button label"
            )
        }
    }
}

// MARK: - Preview

#Preview("Upsells Screen") {
    NavigationStack {
        UpsellsScreen()
    }
    .environment(DataStore.mockStore())
    .environment(\.viewFetcher, ViewFetcher.mockFetcher)
//    .trip(TripBuilder.preArrival)
    .tripsPreview(trip: TripBuilder.preArrival)
//    .previewLocale("en_US", showControl: false)
}

#Preview("Upsells Screen - Check-In Eligible") {
    UpsellsScreen()
        .environment(DataStore.mockStore())
        .trip(TripBuilder.checkInEligible)
        .previewLocale("en_US", showControl: false)
}


#Preview {
    CurrentRoomSection()
        .environment(DataStore.mockStore())
        .trip(TripBuilder.checkInEligible)
        .previewLocale(Locale.current.identifier, showControl: true)
}

#Preview {
    UpsellOptionCard(option: TripBuilder.defaultUpsellOptions[0])
        .environment(DataStore.mockStore())
        .trip(TripBuilder.checkInEligible)
        .previewLocale(Locale.current.identifier, showControl: true)
}

