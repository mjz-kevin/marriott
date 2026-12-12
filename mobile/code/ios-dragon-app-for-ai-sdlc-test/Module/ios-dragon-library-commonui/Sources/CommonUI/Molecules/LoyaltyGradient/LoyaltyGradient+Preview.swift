//
//  LoyaltyGradient+Preview.swift
//  CommonUI
//

import Common
import SwiftUI

#Preview("Loyalty Gradient Ratios") {
    ScrollView {
        VStack(spacing: 16) {
            ForEach(LoyaltyGradientRatio.allCases, id: \.self) { ratio in
                VStack(alignment: .leading, spacing: 8) {
                    Text(String(describing: ratio))
                        .font(.caption)
                    LoyaltyGradientView(tier: .gold, ratio: ratio, animationEnabled: false)
                        .frame(width: 400, height: previewHeight(for: ratio, width: 400))
                        .clipShape(RoundedRectangle(cornerRadius: 8))
                }
            }
        }
        .padding()
    }
}

#Preview("Loyalty Gradient Tiers") {
    ScrollView {
        VStack(spacing: 12) {
            ForEach(LoyaltyTier.allCases, id: \.self) { tier in
                LoyaltyGradientView(tier: tier, ratio: .fourToOne, animationEnabled: false)
                    .frame(width: 400, height: 100)
                    .clipShape(RoundedRectangle(cornerRadius: 8))
            }
        }
        .padding()
    }
}

private func previewHeight(for ratio: LoyaltyGradientRatio, width: CGFloat) -> CGFloat {
    ratio.height(forWidth: width)
}
