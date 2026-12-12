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
}

public extension LoyaltyTier {
    public func backImage(for tierType: TierBackType) -> Image {
        let imagePrefixName: String = name.split(separator: " ").first?.lowercased() ?? "member"
        let tierTypeName: String = tierType.rawValue
        return Image(imagePrefixName + tierTypeName, bundle: .module)
    }
}
