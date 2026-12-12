//
//  PromotionNewView.swift
//  Loyalty
//
//  Created by iwang632 on 2025/8/29.
//

import SwiftUI
import Common
import CommonUI

struct PromotionNewView: View {
    let promotion: BasePromotionModel
    var isHomeScreen: Bool = false
    var shouldShowOverLay: Bool = true
    var action: (() -> Void)? = nil
    var detailAction: (() -> Void)? = nil
    var newViewHeight: Double {
        isHomeScreen ? Constants.promotionNewHomeSquareSizeHeight : Constants.promotionNewLandingSquareSizeHeight
    }

    init(promotion: BasePromotionModel, isHomeScreen: Bool = false, shouldShowOverLay: Bool = true, action: (() -> Void)? = nil, detailAction: (() -> Void)? = nil) {
        self.promotion = promotion
        self.isHomeScreen = isHomeScreen
        self.shouldShowOverLay = shouldShowOverLay
        self.action = action
        self.detailAction = detailAction
    }

    enum Constants {
        static let promotionNewHomeSquareSizeHeight: Double = 311.0
        static let promotionNewLandingSquareSizeHeight: Double = 252.0
    }

    var mainContent: some View {
        VStack(alignment: .leading, spacing: .space.small) {
            Spacer()
            Text(promotion.title)
                .textStyle(.subtitleExtraLarge)
                .foregroundStyle(.theme.text.defaultInverse)
                .padding([.horizontal, .bottom], .space.large)
                .allowsHitTesting(false)
                .accessibilityIdentifier("promotionTitle")
            HStack(spacing: .space.small) {
                if let detailText: String = promotion.detailText, !detailText.isEmpty {
                    Button {
                        self.action?()
                    } label: {
                        Text(detailText)
                            .textStyle(.bodySmall)
                            .foregroundStyle(.theme.text.defaultInverse)
                            .frame(maxWidth: .infinity)
                    }
                    .padding(7)
                    .overlay(Capsule().strokeBorder(Color.white, lineWidth: 2))
                    .accessibilityIdentifier("promoDetailButton")
                }
                Spacer()

                if let registerText: String = promotion.registerText, !registerText.isEmpty {
                    Button {
                        self.detailAction?()
                    } label: {
                        Text(registerText)
                            .textStyle(.bodySmall)
                            .foregroundStyle(.black)
                            .frame(maxWidth: .infinity)
                    }
                    .buttonStyle(.plain)
                    .padding(7)
                    .frame(maxWidth: .infinity)
                    .background {
                        Capsule()
                            .foregroundStyle(.white)
                    }
                    .accessibilityIdentifier("promoRegisterButton")
                }
            }
            .padding(.space.large)
        }
        .frame(height: newViewHeight)
    }
    
    @ViewBuilder
    private var overLayLabel: some View {
        if shouldShowOverLay {
            StyledOverlayLabel(tag: .style(promotion.overlayTextType))
        }
    }

    public var body: some View {
        ZStack {
            Button {
                self.action?()
            } label: {
                AsyncImageView(url: promotion.imageURL)
                    .accessibilityElement(children: .contain)
                    .accessibilityIdentifier("promoImage")
                    .frame(height: newViewHeight)
                    .shadeImageOverlay()
                    .clipShape(RoundedRectangle(cornerRadius: 10))
                    .shadow(type: .shadow05)
                    .overlay(alignment: .topLeading) {
                        overLayLabel
                    }
                    .foregroundStyle(.theme.text.default)
            }
            .accessibilityIdentifier("newPromotionButton")
            .buttonStyle(.navStyle)
            mainContent
        }
        .accessibilityElement(children: .contain)
//        .accessibilityIdentifier("newPromotion\(promotion.id)")
        .accessibilityIdentifier("\(PromotionsSection.newPromotion.identifierString)\(promotion.id)")
    }
}

#Preview {
    PromotionNewView(promotion: NewPromotion.mockPromotion)
        .appMargin()
}

