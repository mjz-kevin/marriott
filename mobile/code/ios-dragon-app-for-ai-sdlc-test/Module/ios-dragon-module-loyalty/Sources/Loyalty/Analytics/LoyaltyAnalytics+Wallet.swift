//
//  LoyaltyAnalytics+Wallet.swift
//  Loyalty
//
//  Created by iwang632 on 2026/3/17.
//

import Common
import CommonData

extension LoyaltyAnalytics {
    enum WalletDetail: AnalyticsEvent {
        case screenViewed
        case moreOptionsCTA
        case earnPointsCTA
        case redeemPointsCTA
        case buyPointsCTA
        case buyAndGiftPointsCTA
        case transferPointsCTA
        case multiplyPointsCTA
        case donatePointsCTA
        case memberCardCTA
        case QRCodeCTA
        case awardsCTA
        case paymentMethodsCTA
        case accountActivityCTA

        var type: AnalyticsEventType {
            switch self {
            case .screenViewed: .state
            case .moreOptionsCTA: .action("More Options CTA")
            case .earnPointsCTA: .action("Earn Points CTA")
            case .redeemPointsCTA: .action("Redeem Points CTA")
            case .buyPointsCTA: .action("Buy Points CTA")
            case .buyAndGiftPointsCTA: .action("Buy and Gift Points CTA")
            case .transferPointsCTA: .action("Transfer Points CTA")
            case .multiplyPointsCTA: .action("Multiply Points CTA")
            case .donatePointsCTA: .action("Donate Points CTA")
            case .memberCardCTA: .action("Member Card")
            case .QRCodeCTA: .action("QR Code CTA")
            case .awardsCTA: .action("Awards CTA")
            case .paymentMethodsCTA: .action("Payment Methods CTA")
            case .accountActivityCTA: .action("Account Activities CTA")
            }
        }

        var pageName: String {
            "Wallet Detail"
        }

        var properties: [AnalyticsIdentifier: any Codable]? {
            switch self {
            case .screenViewed:
                nil
            case .moreOptionsCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Wallet Detail|More Options CTA"]
            case .earnPointsCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Wallet Detail|More Options|Earn Points CTA"]
            case .redeemPointsCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Wallet Detail|More Options|Redeem Points CTA"]
            case .buyPointsCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Wallet Detail|More Options|Buy Points CTA"]
            case .buyAndGiftPointsCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Wallet Detail|More Options|Buy and Gift Points CTA"]
            case .transferPointsCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Wallet Detail|More Options|Transfer Points CTA"]
            case .multiplyPointsCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Wallet Detail|More Options|Multiply Points CTA"]
            case .donatePointsCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Wallet Detail|More Options|Donate Points CTA"]
            case .memberCardCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Wallet Detail|Card Carousel|Member Card"]
            case .QRCodeCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Wallet Detail|Card Carousel|QR Code CTA"]
            case .awardsCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Wallet Detail|Key Action List|Awards CTA"]
            case .paymentMethodsCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Wallet Detail|Key Action List|Payment Methods CTA"]
            case .accountActivityCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Wallet Detail|Key Action List|Account Activities CTA"]
            }
        }
    }
}
