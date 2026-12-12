//
//  PromotionRegisteredHomeView.swift
//  Loyalty
//
//  Created by iwang632 on 2025/9/2.
//

import SwiftUI
import CommonUI

struct PromotionRegisteredHomeView: View {
    enum Constants {
        enum ProgressBar {
            static let height: CGFloat = 8
            static let cornerRadius: CGFloat = 5
        }
    }

    let promotion: BasePromotionModel
    let currentTier: LoyaltyTier?
    var cornerSize: CGSize {
        .init(width: Constants.ProgressBar.cornerRadius, height: Constants.ProgressBar.cornerRadius)
    }

    var body: some View {
        StandardCard(cardType: .type1) {
            VStack(alignment: .leading, spacing: .none) {
                Text(promotion.displayedTitle)
                    .lineLimit(3)
                    .multilineTextAlignment(.leading)
                    .textStyle(.subtitleLarge)
                    .foregroundStyle(.theme.text.default)
                    .fixedSize(horizontal: false, vertical: true)
                    .accessibilityIdentifier("promotionTitle")
                Spacer()
                VStack(alignment: .leading, spacing: .space.medium) {
                    Text(PromotionsOffersModel.Localizable.earnUtilDate(with: promotion.expirationDate))
                        .textStyle(.labelSmall)
                        .foregroundStyle(.theme.text.alternate)
                        .padding(.bottom, .space.medium)
                        .accessibilityIdentifier("promotionEarnUntilDate")
                    if promotion.showProgressBar {
                        Text(promotion.progressBarLabel)
                            .textStyle(.overline)
                            .foregroundStyle(.theme.text.alternate)
                            .padding(.bottom, .space.medium)
                            .accessibilityIdentifier("promotionProgressBarLabel")
                        progressBar
                            .accessibilityIdentifier("promotionProgressBar")
                    }
                }
            }
            .frame(maxHeight: .infinity)
            .padding(.space.demiXLarge)
            .background(.theme.background.content)
        }
        .accessibilityElement(children: .contain)
        .accessibilityIdentifier("\(PromotionsSection.registeredPromotion.identifierString)\(promotion.id)")
    }

    var progressBar: some View {
        GeometryReader { geo in
            RoundedRectangle(cornerSize: cornerSize)
                .foregroundStyle(.theme.uiElement.divider)
                .overlay(
                    currentTier?.bannerGradient()
                        .mask(alignment: .leading) {
                            RoundedRectangle(cornerSize: cornerSize)
                                .frame(width: geo.size.width * CGFloat(promotion.progressBarValue), alignment: .leading)
                        }
                )
        }
        .frame(height: Constants.ProgressBar.height)
    }
}

#Preview {
    PromotionRegisteredHomeView(
        promotion: RegisteredPromotion(promotion: GuestPromotion.mockPromotion).configuration(),
        currentTier: .platinum
    )
    .frame(height: 150, alignment: .top)
    .appMargin()
}
