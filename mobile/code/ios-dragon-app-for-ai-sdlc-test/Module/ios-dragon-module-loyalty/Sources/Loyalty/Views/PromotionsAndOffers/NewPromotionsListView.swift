//
//  SwiftUIView.swift
//  Loyalty
//
//  Created by Sebastian Dombrowski on 11/6/25.
//

import SwiftUI
import CommonUI

struct NewPromotionsListView: View {
    @Environment(LoyaltyEnvironment.self) private var loyaltyEnvironment
    var shouldShowOverLay: Bool = true
    var onPromotionSelected: (_ promotionId: String, _ shouldAutoRegister: Bool) -> Void

    init(
        shouldShowOverLay: Bool = true,
        onPromotionSelected: @escaping (_ promotionId: String, _ shouldAutoRegister: Bool) -> Void
    ) {
        self.shouldShowOverLay = shouldShowOverLay
        self.onPromotionSelected = onPromotionSelected
    }

    var body: some View {
        @Bindable var loyaltyEnvironment = loyaltyEnvironment
        let newPromotions = loyaltyEnvironment.promotionsModel?.newPromotions ?? []

        Group {
            if !newPromotions.isEmpty {
                ScrollableHStack(type: .fixedWidthLarge) {
                    ForEach(newPromotions) { promotion in
                        PromotionNewView(promotion: promotion, isHomeScreen: true, shouldShowOverLay: shouldShowOverLay, action: {
                            onPromotionSelected(promotion.promotion.id, false)
                        }, detailAction: {
                            onPromotionSelected(promotion.promotion.id, true)
                        })
                        .containerRelativeFrame(.horizontal, count: 1, span: 1, spacing: SpaceToken.spaceLarge.size)
                    }
                }
                .frame(height: 311)
                .safeAreaPadding(.horizontal, .zero)
                .scrollClipDisabled()
                .padding(.top, with: .spaceXLarge)
            }
        }
        .task(id: loyaltyEnvironment.altCustomerId) {
            guard loyaltyEnvironment.altCustomerId != nil else { return }
            await loyaltyEnvironment.refreshPromotions()
        }
    }
}

#Preview {
    NewPromotionsListView(onPromotionSelected: { _, _ in })
}
