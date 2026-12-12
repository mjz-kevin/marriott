//
//  GiftCardsStackView.swift
//  Loyalty
//
//  Created by czhan767 on 2026/6/11.
//

import SwiftUI
import Common
import CommonUI

struct GiftCardsStackView: View {
    let cards: [GiftCard]
    var accessibilityIdentifierPrefix: String = "giftCardsStack"

    private let stackOffset: CGFloat = 50

    var body: some View {
        ZStack(alignment: .top) {
            ForEach(Array(cards.enumerated()), id: \.element.id) { index, card in
                stackedCard(card: card, index: index)
                    .offset(y: CGFloat(index) * stackOffset)
                    .zIndex(Double(index))
            }
        }
        .padding(.bottom, CGFloat(max(0, cards.count - 1)) * stackOffset)
        .frame(maxWidth: .infinity, alignment: .top)
        .accessibilityIdentifier(accessibilityIdentifierPrefix)
    }

    @ViewBuilder
    private func stackedCard(card: GiftCard, index: Int) -> some View {
        let preview = GiftCardPreviewView(
            giftCard: card,
            showsStackBorder: true,
            showsPromotionalLabel: false,
            accessibilityIdentifierPrefix: "\(accessibilityIdentifierPrefix)Card\(index)"
        )
        
        NavigationLink {
            GiftCardDetailScreen(giftCard: card)
        } label: {
            preview
        }
        .buttonStyle(.plain)
        .trackInteractionAnalytics(for: .onTap) {
            LoyaltyAnalytics.GiftCardHomepage.cardCoverClick
        }
        .accessibilityIdentifier("\(accessibilityIdentifierPrefix)FrontCardLink")
    }
}

#Preview("Gift Cards Stack", traits: .loyalty, .chinese) {
    NavigationStack {
        GiftCardsStackView(cards: GiftCardsPreviewData.walletLists.displayCards(includingUnavailable: true))
            .padding(.horizontal, SpaceToken.spaceXLarge.size)
            .padding(.vertical, SpaceToken.spaceLarge.size)
    }
}
