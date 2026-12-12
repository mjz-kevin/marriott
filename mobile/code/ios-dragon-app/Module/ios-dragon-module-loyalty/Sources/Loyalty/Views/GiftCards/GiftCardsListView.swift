//
//  GiftCardsListView.swift
//  Loyalty
//
//  Created by czhan767 on 2026/6/11.
//

import SwiftUI
import Common
import CommonUI

struct GiftCardsListView: View {
    @Environment(\.colorTheme) private var colorTheme

    let walletLists: GiftCardWalletLists

    @State private var isUnavailableExpanded = false

    init(walletLists: GiftCardWalletLists, initiallyUnavailableExpanded: Bool = false) {
        self.walletLists = walletLists
        _isUnavailableExpanded = State(initialValue: initiallyUnavailableExpanded)
    }

    private var displayedCards: [GiftCard] {
        walletLists.displayCards(includingUnavailable: isUnavailableExpanded)
    }

    var body: some View {
        VStack(alignment: .leading, spacing: SpaceToken.spaceLarge.size) {
            if !displayedCards.isEmpty {
                GiftCardsStackView(
                    cards: displayedCards,
                    accessibilityIdentifierPrefix: "giftCardsStack"
                )
            }

            if !walletLists.unavailableCards.isEmpty {
                unavailableToggleButton(
                    title: isUnavailableExpanded
                        ? .GiftCards.giftCardsHideUnavailableCards
                        : .GiftCards.giftCardsShowUnavailableCards,
                    chevronUp: isUnavailableExpanded
                )
            }
        }
        .accessibilityIdentifier("giftCardsListView")
    }

    private func unavailableToggleButton(title: LocalizedStringResource, chevronUp: Bool) -> some View {
        Button {
            withAnimation(.easeInOut(duration: 0.25)) {
                isUnavailableExpanded.toggle()
            }
        } label: {
            HStack(spacing: SpaceToken.spaceSmall.size) {
                Text(title)
                    .textStyle(.bodySmall)
                    .foregroundStyle(colorTheme.textColor.defaultText.colorValue)
                Image(icon: .system(type: chevronUp ? .arrow_up : .arrow_down))
                    .resizable()
                    .scaledToFit()
                    .frame(width: 16, height: 16)
                    .foregroundStyle(colorTheme.iconColor.iconDefault.colorValue)
            }
            .frame(maxWidth: .infinity)
        }
        .buttonStyle(.plain)
        .trackInteractionAnalytics(for: .onTap) {
            LoyaltyAnalytics.GiftCardHomepage.hideUnhideCTA
        }
        .accessibilityIdentifier(chevronUp ? "giftCardsHideUnavailableButton" : "giftCardsShowUnavailableButton")
    }
}

#Preview("Gift Cards List - All Statuses", traits: .loyalty, .chinese) {
    ScrollView {
        GiftCardsListView(walletLists: GiftCardsPreviewData.walletLists)
            .padding(.horizontal, SpaceToken.spaceXLarge.size)
            .padding(.vertical, SpaceToken.spaceLarge.size)
    }
}

#Preview("Gift Cards List - Unavailable Expanded", traits: .loyalty, .chinese) {
    ScrollView {
        GiftCardsListView(
            walletLists: GiftCardsPreviewData.walletLists,
            initiallyUnavailableExpanded: true
        )
        .padding(.horizontal, SpaceToken.spaceXLarge.size)
        .padding(.vertical, SpaceToken.spaceLarge.size)
    }
}
