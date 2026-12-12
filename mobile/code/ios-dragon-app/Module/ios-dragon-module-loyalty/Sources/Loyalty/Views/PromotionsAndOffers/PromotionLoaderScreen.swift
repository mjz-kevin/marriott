//
//  PromotionLoaderScreen.swift
//  Loyalty
//
//  Created by mhou516 on 2026/3/16.
//

import SwiftUI
import CommonUI

struct PromotionLoaderScreen: View {
    @Environment(LoyaltyEnvironment.self) var loyaltyEnvironment

    let promotionId: String

    @State private var isLoading = true
    @State private var promotionExists = false

    var body: some View {
        Group {
            if isLoading {
                ProgressView()
                    .frame(maxWidth: .infinity, maxHeight: .infinity)
                    .scaffold(largeTitle: "")
            } else if promotionExists {
                PromotionDetailScreen(promotionId: promotionId, shouldAutoRegister: false)
            } else {
                PromotionsAndOffersScreen()
            }
        }
        .hideBonvoyTabBar()
        .task {
            if loyaltyEnvironment.promotionsModel?.promotions.contains(where: { $0.id == promotionId }) == true {
                promotionExists = true
            } else {
                await loyaltyEnvironment.refreshPromotions()
                promotionExists = loyaltyEnvironment.promotionsModel?.promotions.contains(where: { $0.id == promotionId }) == true
            }
            isLoading = false
        }
    }
}
