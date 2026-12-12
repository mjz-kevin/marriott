//
//  PromotionStandardView.swift
//  Loyalty
//
//  Created by iwang632 on 2025/8/27.
//

import SwiftUI
import CommonUI

struct PromotionStandardView: View {
    @Environment(LoyaltyEnvironment.self) var loyaltyEnvironment
    @Environment(\.openURL) var openURL
    
    enum Constants {
        enum ProgressBar {
            static let height: CGFloat = 8
            static let cornerRadius: CGFloat = 5
        }
    }

    let promotion: BasePromotionModel
    let currentTier: LoyaltyTier?

    var body: some View {
        StandardCard(cardType: .type1) {
            VStack(alignment: .leading, spacing: .none) {
                VStack(alignment: .leading, spacing: .space.medium) {
                    Text(promotion.displayedTitle)
                        .multilineTextAlignment(.leading)
                        .textStyle(.subtitleLarge)
                        .foregroundStyle(.theme.text.default)
                        .fixedSize(horizontal: false, vertical: true)
                        .accessibilityIdentifier("promotionTitle")
                    Text(PromotionsOffersModel.Localizable.earnUtilDate(with: promotion.expirationDate))
                        .textStyle(.labelSmall)
                        .foregroundStyle(.theme.text.alternate)
                        .accessibilityIdentifier("promotionExpirationDate")
                }
                if promotion.showProgressBar {
                    VStack(alignment: .leading, spacing: .space.medium) {
                        Text(promotion.progressBarLabel)
                            .textStyle(.overline)
                            .foregroundStyle(.theme.text.alternate)
                            .accessibilityIdentifier("promotionProgressBarLabel")
                        progressBar
                            .accessibilityIdentifier("progressBar")
                    }
                    .padding(.top, .space.large)
                }
                earnedAwardsTilesView
                    .padding(.top, .space.large)
            }
            .fixedSize(horizontal: false, vertical: true)
            .padding(.space.demiXLarge)
            .background(.theme.background.content)
        }
        .accessibilityElement(children: .contain)
        .accessibilityIdentifier("\(PromotionsSection.registeredPromotion.identifierString)\(promotion.id)")
    }

    var progressBar: some View {
        GeometryReader { geo in
            RoundedRectangle(cornerSize: .init(width: Constants.ProgressBar.cornerRadius, height: Constants.ProgressBar.cornerRadius))
                .frame(height: Constants.ProgressBar.height)
                .foregroundStyle(.theme.uiElement.divider)
                .overlay(
                    currentTier?.bannerGradient()
                        .mask(alignment: .leading){
                            RoundedRectangle(cornerSize: .init(width: Constants.ProgressBar.cornerRadius, height: Constants.ProgressBar.cornerRadius))
                                .frame(width: geo.size.width * CGFloat(promotion.progressBarValue), alignment: .leading)
                        }
                )
        }
    }

    var earnedAwardsTilesView: some View {
        VStack(alignment: .leading, spacing: .space.medium) {
            if promotion.showPointsTile {
                pointsEarnedTile(promotion.pointsEarned ?? 0, PromotionsOffersModel.Localizable.pointsEarnedTitle)
                    .accessibilityElement(children: .contain)
                    .accessibilityIdentifier("pointsEarnedTile")
            }

            if promotion.showNightsTile {
                freeNightAwardTile(PromotionsOffersModel.Localizable.eliteNightsCreditText, promotion.promotion.hurdleAchieved ?? 0)
                    .accessibilityElement(children: .contain)
                    .accessibilityIdentifier("freeNightAwardTile")
            }
            if promotion.showViewDetailButton {
                navigationButton
                    .padding(.top, .space.medium)
            }
        }
    }

    func pointsEarnedTile(_ points: Int, _ title: LocalizedStringResource) -> some View {
        if promotion.noProgress {
            Counter(type: .noProgressPoints)
        } else {
            Counter(type: .activePoints(points: points))
        }
    }

    func freeNightAwardTile(_ title: LocalizedStringResource, _ value: Int) -> some View {
        if promotion.noProgress {
            Counter(type: .noProgressAward(
                label: title.localizedString,
                icon: .loyalty(type: .free_night_award))
            )
        } else {
            Counter(type: .activeAward(
                label: title.localizedString,
                icon: .loyalty(type: .free_night_award),
                count: value)
            )
        }
    }

    var navigationButton: some View {
        Button {
            loyaltyEnvironment.delegate?.switchToShopSuggestionScreen()
        } label: {
            HStack(spacing: .space.small) {
                Text(PromotionsOffersModel.Localizable.promotionBookNowTitle)
                    .textStyle(.buttonSmall)
                    .foregroundStyle(.theme.text.default)
                    .accessibilityIdentifier("promotionBookNowTitle")
                Image.icon(.system(type: .arrow_forward),
                           size: .small,
                           color: ThemeStyleToken.Icon.default)
                .accessibilityIdentifier("promotionBookNowIcon")
            }
        }
        .accessibilityIdentifier("bookNowButton")
    }
}

#Preview("Promotions Registered View", traits: .loyalty) {
    PromotionStandardView(
        promotion: RegisteredPromotion(promotion: GuestPromotion.mockPromotion).configuration(),
        currentTier: .gold
    )
    .appMargin()
}

