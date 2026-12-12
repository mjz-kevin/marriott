//
//  StyledOverlayLabelType.swift
//  Common
//
//  Created by Greg Gruse on 12/6/22.
//  Added by Bain Kennedy on 11/19/24.
//

import Foundation

/// Defines the overlay label's type shown
public enum StyledOverlayLabelType: String, CaseIterable, Codable, Sendable {
    case memberExclusive
    case limitedTimeOffer
    case newPromotion
}

public extension StyledOverlayLabelType {
    
    var overlayText: LocalizedStringResource {
        switch self {
        case .memberExclusive:
            return LocalizedStringResource(
                "home_overlay_member_exclusive",
                defaultValue: "Member Exclusive",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Overlays - Member Exclusive"
            )
        case .limitedTimeOffer:
            return LocalizedStringResource(
                "home_overlay_limited_time_offer",
                defaultValue: "Limited Time Offer",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Limited Time Offer - styled overlay label"
            )
        case .newPromotion:
            return LocalizedStringResource(
                "home_overlay_new_promotion",
                defaultValue: "New Promotion",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "New Promotion - styled overlay label"
            )
        }
    }
}
