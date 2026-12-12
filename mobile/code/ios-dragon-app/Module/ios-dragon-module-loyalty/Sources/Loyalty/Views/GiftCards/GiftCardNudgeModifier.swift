//
//  GiftCardNudgeModifier.swift
//  Loyalty
//
//  Created by iwang632 on 2026/6/25.
//

import SwiftUI
import CommonUI
import CommonData

struct GiftCardNudgeModifier: ViewModifier {
    let loyaltyEnvironment: LoyaltyEnvironment
    let shouldPresentNudge: Bool
    @State private var giftCardNudgeCard: GiftCard?
    @State private var hasAttemptedGiftCardNudgePresentation = false
            
    func body(content: Content) -> some View {
        content
            .sheetAdaptable(item: $giftCardNudgeCard,
                            onDismiss: { dismiss() }) { giftCard in
                GiftCardNudgeView(giftCard: giftCard) {
                    dismiss()
                }
            }
            .oneTimeTask {
                await presentGiftCardNudgeIfNeeded()
            }
    }
    
    private func dismiss() {
        giftCardNudgeCard = nil
        loyaltyEnvironment.markGiftCardsViewed()
    }
    
    private func presentGiftCardNudgeIfNeeded() async {
        guard shouldPresentNudge,
              !hasAttemptedGiftCardNudgePresentation,
              giftCardNudgeCard == nil else { return }
        hasAttemptedGiftCardNudgePresentation = true

        if let giftCard = await loyaltyEnvironment.prepareGiftCardNudgeOnWalletEntry() {
            giftCardNudgeCard = giftCard
        }
    }
}

extension View {
    func presentGiftCardNudge(
        shouldPresentNudge: Bool,
        loyaltyEnvironment: LoyaltyEnvironment
    ) -> some View {
        modifier(
            GiftCardNudgeModifier(
                loyaltyEnvironment: loyaltyEnvironment,
                shouldPresentNudge: shouldPresentNudge
            )
        )
    }
}
