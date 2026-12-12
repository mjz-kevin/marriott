//
//  SwiftUIView.swift
//  Loyalty
//
//  Created by Sebastian Dombrowski on 11/6/25.
//

import SwiftUI
import CommonUI

struct NewPromotionsListView: View {
    @Environment(LoyaltyEnvironment.self) var loyaltyEnviroment
    @State var navigationControl: BonvoyNavigationControl = .init()
    @State var newPromotions: [NewPromotion] = []
    var onNavigationRequested: () -> Bool
    
    public init(
        onNavigationRequested: @escaping () -> Bool
    ) {
        self.onNavigationRequested = onNavigationRequested
    }
    
    
    @ViewBuilder
    var body: some View {
        Group {
            if !newPromotions.isEmpty {
                ScrollableHStack(type: .fixedWidthLarge) {
                    ForEach(newPromotions) { promotion in
                        PromotionNewView(promotion: promotion, isHomeScreen: true, action: {
                            if onNavigationRequested() {
                                loyaltyEnviroment.navigateToPromotionDetailScreen(promotion: promotion.promotion)
                            }
                        }, detailAction: {
                            if onNavigationRequested() {
                                loyaltyEnviroment.navigateToPromotionDetailScreen(promotion: promotion.promotion, shouldAutoRegister: true)
                            }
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
        .task {
            await loyaltyEnviroment.refreshPromotions()
            newPromotions = loyaltyEnviroment.promotionsModel?.newPromotions ?? []
        }
    }
    
}

#Preview {
    NewPromotionsListView(onNavigationRequested: {
        print("on navigation requested")
        return true
    })
}
