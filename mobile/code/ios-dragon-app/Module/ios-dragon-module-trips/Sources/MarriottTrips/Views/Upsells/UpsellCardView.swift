//
//  UpsellCardView.swift
//  MarriottTrips
//
//  Created by Paul Kim on 8/13/2025.
//

import SwiftUI
import Foundation
import CommonUI
import Common

struct UpsellCardView: View {
    let upsell: UpsellOption
    @Environment(Trip.self) var trip
    @State private var currentImageIndex = 0
    
    var title: String {
        upsell.description ?? upsell.name ?? ""
    }

    var upgradePriceLabel: String {
        // TODO: use monetaryamountformatstyle
        // Try to compute upgrade price difference
        if case .cash(let cashMode) = trip.room.rate.mode,
           let currentRate = cashMode.averageNightlyRatePerUnit,
           currentRate.amount.currencyCode == upsell.averageNightlyRate.currencyCode {
            
            let upgradeCost = upsell.averageNightlyRate.majorUnits - currentRate.amount.majorUnits
            
            return upgradeCost.formatted(
                .number
                .sign(strategy: .always())
                .precision(.fractionLength(upsell.averageNightlyRate.decimalPlaces))
            )
        } else {
            // Fallback: Show absolute price when we can't compute the difference
            return upsell.averageNightlyRate.formatted(.monetaryAmount.standard)
        }
    }
    
    var perNightLabel: String {
        "\(upsell.averageNightlyRate.currencyCode) / \(String(localized: Localizable.perNightLabel))"
    }
    
    var body: some View {
        VStack(spacing: 0) {
            imageCarousel

            VStack(spacing: .space.large) {
                roomInformation

                Divider()
                    .background(.theme.border.default)

                priceSection
            }
            .padding(.space.large)
        }
        .background(.theme.background.card)
        .clipShape(RoundedRectangle(cornerRadius: .borderRadius.large))
        .shadow(type: .shadow02)
    }

    // MARK: - Image Carousel

    var imageCarousel: some View {
        AsyncImageCarousel(marriottImageSources: upsell.images)
            .aspectRatio(311/132, contentMode: .fit)
    }
    
    // MARK: - Room Information
    
    var roomInformation: some View {
        VStack(alignment: .leading, spacing: .space.medium) {
            Text(title)
                .textStyle(.subtitleMedium)
                .foregroundStyle(.theme.text.default)
                .lineLimit(2)
            
            Button(action: {}) {
                HStack(spacing: .space.small) {
                    Text(Localizable.roomDetailsButtonLabel)
                        .textStyle(.buttonSmall)
                        .foregroundStyle(.theme.text.default)
                    Image(systemName: "chevron.right")
                        .font(.caption)
                        .foregroundStyle(.theme.text.default)
                }
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
    }
    
    // MARK: - Price Section
    
    var priceSection: some View {
        HStack {
            // Price
            VStack(alignment: .leading, spacing: .space.small) {
                HStack(alignment: .lastTextBaseline, spacing: .space.small) {
                    Text(upgradePriceLabel)
                        .textStyle(.priceActive)
                        .foregroundStyle(.theme.text.default)
                    
                    Text(perNightLabel)
                        .textStyle(.labelExtraSmall)
                        .foregroundStyle(.theme.text.alternate)
                }
            }
            
            Spacer()
            
            Button {
                // Handle upgrade action
            } label: {
                Text(Localizable.upgradeButtonLabel)
                    .textStyle(.buttonSmall)
                    .foregroundStyle(.theme.text.defaultInverse)
                    .padding(.horizontal, .space.large)
                    .padding(.vertical, .space.medium)
                    .background(.theme.background.action)
                    .clipShape(Capsule())
            }
        }
    }
}


extension UpsellCardView {
    
    struct Localizable {
        static var perNightLabel: LocalizedStringResource {
            return .init(
                "upsell_card_per_night_label",
                defaultValue: "Night",
                table: "Upsells",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Upsell Card per night label"
            )
        }
        
        static var roomDetailsButtonLabel: LocalizedStringResource {
            return .init(
                "upsell_card_room_details_button_label",
                defaultValue: "Room Details",
                table: "Upsells",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Button text to view room details"
            )
        }
        
        static var upgradeButtonLabel: LocalizedStringResource {
            return .init(
                "upsell_card_upgrade_button_label",
                defaultValue: "Upgrade",
                table: "Upsells",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Button text to upgrade room"
            )
        }
    }
    
}
        

// MARK: - Preview

#Preview {
    ScrollView {
        VStack(spacing: .space.large) {
            ForEach(TripBuilder.defaultUpsellOptions) { upsell in
                UpsellCardView(upsell: upsell)
                    .padding(.horizontal, .space.large)
                    .environment(TripBuilder.preArrival)
            }
        }
        .padding(.vertical, .space.large)
    }
    .background(.theme.background.base)
}
