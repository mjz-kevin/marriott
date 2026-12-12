//
//  LoyaltyAnalytics.swift
//  Loyalty
//
//  Created by iwang632 on 2025/12/12.
//

import Common
import CommonData

extension AnalyticsIdentifier {
    static let AAnalyticsAddCreditCard: AnalyticsIdentifier = "addCreditCard"
}

struct LoyaltyAnalytics {
    private init() {}
}

extension LoyaltyAnalytics {
    enum AccountLanding: AnalyticsEvent {
        case screenViewed
        case qrCodeCTA
        case memberBenefitsCTA
        case renewUpgradeTooltipCTA
        case showMemberTierCTA
        case accountActivityCTA
        case rewardsCTA
        case tripsCTA
        case wishlistCTA
        case customerSupportCTA
        case coBrandCardPlacementCTA
        case walletViewWalletCTA
        case walletAccountActivityCTA
        case walletAwardsCTA
        case walletEarnPointsCTA
        case walletRedeemPointsCTA
        case walletBuyPointsCTA
        case walletBuyAndGiftPointsCTA
        case wishlistViewWishlistCTA
        case wishlistHotelCardCTA
        case wishlistStartBrowseCTA
        case profileCTA
        case earnPointsCTA
        case redeemPointsCTA
        case buyAndGiftPointsCTA
        case transferPointsCTA

        var type: AnalyticsEventType {
            switch self {
            case .screenViewed: .state
            case .qrCodeCTA: .action("QR Code CTA")
            case .memberBenefitsCTA: .action("Member Benefits CTA")
            case .renewUpgradeTooltipCTA: .action("Renew and Upgrade Tooltip")
            case .showMemberTierCTA: .action("Show Member Tier")
            case .accountActivityCTA: .action("Account Activity CTA")
            case .rewardsCTA: .action("Rewards CTA")
            case .tripsCTA: .action("Trips CTA")
            case .wishlistCTA: .action("Wishlist CTA")
            case .customerSupportCTA: .action("Customer Support CTA")
            case .coBrandCardPlacementCTA: .action("Co-brand Card Placement CTA")
            case .walletViewWalletCTA: .action("View Wallet CTA")
            case .walletAccountActivityCTA: .action("Account Activity CTA")
            case .walletAwardsCTA: .action("Awards CTA")
            case .walletEarnPointsCTA: .action("Earn Points CTA")
            case .walletRedeemPointsCTA: .action("Redeem Points CTA")
            case .walletBuyPointsCTA: .action("Buy Points CTA")
            case .walletBuyAndGiftPointsCTA: .action("Buy and Gift Points CTA")
            case .wishlistViewWishlistCTA: .action("View Wishlist CTA")
            case .wishlistHotelCardCTA: .action("Hotel Card CTA")
            case .wishlistStartBrowseCTA: .action("Start Browse CTA")
            case .profileCTA: .action("Header Click")
            case .earnPointsCTA: .action("Header Click")
            case .redeemPointsCTA: .action("Header Click")
            case .buyAndGiftPointsCTA: .action("Header Click")
            case .transferPointsCTA: .action("Header Click")
            }
        }

        var pageName: String {
            "Account Hub"
        }

        var properties: [AnalyticsIdentifier: any Codable]? {
            switch self {
            case .screenViewed:
                nil
            case .qrCodeCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Account Hub|Account Header|QR Code CTA"]
            case .memberBenefitsCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Account Hub|Member Info|Member Benefits CTA"]
            case .renewUpgradeTooltipCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Account Hub|Night Arc|Renew and Upgrade Tooltip"]
            case .showMemberTierCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Account Hub|Night Arc|Member Tier"]
            case .accountActivityCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Account Hub|Account Quick Action|Account Activity CTA"]
            case .rewardsCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Account Hub|Account Quick Action|Rewards CTA"]
            case .tripsCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Account Hub|Account Quick Action|Trips CTA"]
            case .wishlistCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Account Hub|Account Quick Action|Wishlist CTA"]
            case .customerSupportCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Account Hub|Account Quick Action|Customer Support CTA"]
            case .coBrandCardPlacementCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Account Hub|Wallet|Co-brand Card Placement CTA"]
            case .walletViewWalletCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Account Hub|Wallet|View Wallet CTA"]
            case .walletAccountActivityCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Account Hub|Wallet|Account Activity CTA"]
            case .walletAwardsCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Account Hub|Wallet|Awards CTA"]
            case .walletEarnPointsCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Account Hub|Wallet|Earn Points CTA"]
            case .walletRedeemPointsCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Account Hub|Wallet|Redeem Points CTA"]
            case .walletBuyPointsCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Account Hub|Wallet|Buy Points CTA"]
            case .walletBuyAndGiftPointsCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Account Hub|Wallet|Buy and Gift Points CTA"]
            case .wishlistViewWishlistCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Account Hub|Wishlist|View Wishlist CTA"]
            case .wishlistHotelCardCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Account Hub|Wishlist|Hotel Card CTA"]
            case .wishlistStartBrowseCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Account Hub|Wishlist|Start Browse CTA"]
            case .profileCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Account Hub:MemberHeader:Click"]
            case .earnPointsCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Account Hub:EarnPoints:Click"]
            case .redeemPointsCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Account Hub:RedeemPoints:Click"]
            case .buyAndGiftPointsCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Account Hub:BuyAndGiftPoints:Click"]
            case .transferPointsCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Account Hub:TransferPoints:Click"]
            }
        }
    }
}

extension LoyaltyAnalytics {
    enum AccountProfile: AnalyticsEvent {
        case screenViewed
        case preferenceScreenViewed
        case paymentMethodScreenViewed
        case personInfoCTA
        case saveCTA  // TODO: verify the data for this button
        case preferenceCTA
        case walletCTA
        case paymentMethodCTA
        case saveBankCardCTA

        var type: Common.AnalyticsEventType {
            switch self {
            case .screenViewed, .preferenceScreenViewed, .paymentMethodScreenViewed: .state
            case .personInfoCTA: .action("Header Click")
            case .saveCTA: .action(nil)
            case .preferenceCTA: .action("Header Click")
            case .walletCTA: .action("Wallet CTA")
            case .paymentMethodCTA: .action("Header Click")
            case .saveBankCardCTA: .action("Add Credit Card")
            }
        }

        var pageName: String {
            switch self {
            case .screenViewed:
                "Settings|Account Profile|Edit Personal Info"
            case .preferenceScreenViewed:
                "Preference Hub"
            case .paymentMethodScreenViewed:
                "Settings|Credit Card"
            case .saveBankCardCTA:
                "Settings|Add Credit Card"
            case .personInfoCTA, .saveCTA, .preferenceCTA, .paymentMethodCTA, .walletCTA:
                "Member Profile"
            }
        }

        var properties: [Common.AnalyticsIdentifier : any Codable]? {
            switch self {
            case .screenViewed, .preferenceScreenViewed, .paymentMethodScreenViewed, .saveCTA:
                nil
            case .walletCTA:
                [.AAnalyticsLinkClicks: 1, .AAnalyticsUri: "Account Hub|Member Profile|Wallet CTA"]
            case .personInfoCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Member Profile:EditProfile:Click"]
            case .preferenceCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Member Profile:Preferences:Click"]
            case .paymentMethodCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Member Profile:PaymentMethods:Click"]
            case .saveBankCardCTA:
                [.AAnalyticsAddCreditCard: 1]
            }
        }
    }
}

extension LoyaltyAnalytics {
    enum AccountSignInModal: AnalyticsEvent {
        case signedInscreenViewed
        case signedOutScreenViewed
        case signInCTA
        case joinMarriottCTA
        case moreBenefitCTA
        case redeemPointsCTA
        case earnPointsCTA

        var type: Common.AnalyticsEventType {
            switch self {
            case .signedInscreenViewed, .signedOutScreenViewed: .state
            case .signInCTA: .action("Login")
            case .joinMarriottCTA: .action("Join")
            case .moreBenefitCTA: .action("Benefit CTA")
            case .redeemPointsCTA: .action("RedeemPointTab")
            case .earnPointsCTA: .action("EarnPointTab")
            }
        }

        var pageName: String {
            switch self {
            case .signedInscreenViewed:
                "Account Hub"
            case .signedOutScreenViewed, .joinMarriottCTA, .signInCTA, .moreBenefitCTA, .redeemPointsCTA, .earnPointsCTA:
                "Account|SignoutState"
            }
        }

        var properties: [Common.AnalyticsIdentifier : any Codable]? {
            switch self {
            case .signedInscreenViewed, .signedOutScreenViewed:
                nil
            case .joinMarriottCTA:
                [.AAnalyticsUri: "Account|SignoutState|Join", .AAnalyticsLinkClicks: "1"]
            case .signInCTA:
                [.AAnalyticsUri: "Account|SignoutState|Login", .AAnalyticsLinkClicks: "1"]
            case .moreBenefitCTA:
                [.AAnalyticsUri: "Account|SignoutState|BenefitCTA", .AAnalyticsLinkClicks: "1"]
            case .redeemPointsCTA:
                [.AAnalyticsUri: "Account|SignoutState|RedeemPointTab", .AAnalyticsLinkClicks: "1"]
            case .earnPointsCTA:
                [.AAnalyticsUri: "Account|SignoutState|EarnPointTab", .AAnalyticsLinkClicks: "1"]
            }
        }
    }
}

extension LoyaltyAnalytics {
    enum Content: AnalyticsEvent {
        case merchandising(pageName: String, lane: String, tracking: Tracking?, position: Int, type: DynamicContentType)

        var type: Common.AnalyticsEventType {
            .state
        }

        var pageName: String {
            switch self {
            case let .merchandising(pageName, _, _, _, _):
                pageName
            }
        }

        var properties: [Common.AnalyticsIdentifier : any Codable]? {
            switch self {
            case let .merchandising(_, lane, tracking, position, type):
                dynamicContent(lane: lane, tracking: tracking, position: position, type: type)
            }
        }
    }
}
