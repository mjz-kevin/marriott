//
//  TierBackType.swift
//  CommonUI
//
//  Created by iwang632 on 2026/5/6.
//

import Common
import SwiftUI

public enum TierBackType: String, Codable, Sendable {
    case all="All", square="Square", halfSquare="HalfSquare", small="Small"

    public var gradientRatio: LoyaltyGradientRatio {
        switch self {
        case .all: .oneToTwoPointFive
        case .square: .oneToOne
        case .halfSquare: .twoToOne
        case .small: .fourToOne
        }
    }
}

public extension LoyaltyTier {
    func backView(
        for tierType: TierBackType,
        animationEnabled: Bool = true
    ) -> some View {
        LoyaltyGradientView(
            tier: self,
            ratio: tierType.gradientRatio,
            animationEnabled: animationEnabled
        )
    }
}
