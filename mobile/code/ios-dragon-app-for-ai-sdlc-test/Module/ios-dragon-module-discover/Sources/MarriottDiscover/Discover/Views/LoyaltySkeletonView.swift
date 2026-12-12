//
//  LoyaltySkeletonView.swift
//  MarriottDiscover
//
//  Created by layne on 2026/5/12.
//

import SwiftUI
import CommonUI

struct LoyaltySkeletonView: View {
    private var cardWidth: CGFloat {
        UIScreen.main.bounds.width - .space.xLarge * 2
    }

    var body: some View {
        VStack(spacing: 0) {
            SkeletonImage()
                .frame(height: LoyaltyView.Constants.heroBannerHeight)
                .overlay(alignment: .bottomLeading) {
                    VStack(alignment: .leading, spacing: .space.medium) {
                        SkeletonText(size: .large, length: .full)
                        SkeletonText(size: .small, length: .half)
                        SkeletonText(size: .small, length: .half)
                    }
                    .padding(.horizontal, .space.xLarge)
                    .padding(.bottom, HeroBanner.HeroView.Constants.titlesContainerBottomPadding)
                }
            
            VStack(spacing: 0) {
                HStack(spacing: .space.demiXLarge) {
                    SkeletonText(size: .medium, length: .full)
                    SkeletonText(size: .medium, length: .full)
                    SkeletonText(size: .medium, length: .full)
                    SkeletonText(size: .medium, length: .full)
                }
                .frame(height: LoyaltyView.Constants.contentContainerTabHeight)
                .padding(.horizontal, .space.xLarge)
                .background(.theme.background.content)
                .clipShape(
                    .rect(
                        topLeadingRadius: LoyaltyView.Constants.contentContainerCornerRadius,
                        topTrailingRadius: LoyaltyView.Constants.contentContainerCornerRadius
                    )
                )
                .overlay(alignment: .bottom) {
                    Rectangle()
                        .fill(.theme.uiElement.divider)
                        .frame(height: 1)
                }
                
                VStack(alignment: .leading, spacing: 0) {
                    SkeletonText(size: .medium, length: .quarter)
                        .padding(.horizontal, .space.large)
                    SkeletonText(size: .medium, length: .full)
                        .frame(width: cardWidth)
                        .padding(.leading, .space.large)
                        .padding(.top, .space.small)
                    HStack(spacing: .space.large) {
                        SkeletonImage()
                            .frame(width: cardWidth)
                            .clipShape(RoundedRectangle(cornerRadius: .borderRadius.cardDefault))
                            .layoutPriority(1)
                        SkeletonImage()
                            .clipShape(
                                .rect(
                                    topLeadingRadius: .borderRadius.cardDefault,
                                    bottomLeadingRadius: .borderRadius.cardDefault
                                )
                            )
                            .layoutPriority(0)
                    }
                    .frame(maxWidth: .infinity, maxHeight: .infinity)
                    .padding(.top, .space.xLarge)
                    .padding(.leading, .space.large)
                }
                .padding(.top, .space.large)
            }
            .padding(.top, -LoyaltyView.Constants.contentContainerTabHeight)
            .background(.theme.background.content)
        }
    }
}

#Preview {
    LoyaltySkeletonView()
}
