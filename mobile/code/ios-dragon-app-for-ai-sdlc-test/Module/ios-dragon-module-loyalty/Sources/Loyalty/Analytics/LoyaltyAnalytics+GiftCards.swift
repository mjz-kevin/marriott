//
//  LoyaltyAnalytics+GiftCards.swift
//  Loyalty
//
//  Created by mhou516 on 2026/6/16.
//

import Common
import CommonData

extension LoyaltyAnalytics {
    // gift card detail
    enum GiftCards: AnalyticsEvent {
        case homeScreenViewed
        case useCardCTA
        case lockCardCTA
        case reportLostCTA
        case removeCardCTA

        var type: AnalyticsEventType {
            switch self {
            case .homeScreenViewed:
                .state
            case .useCardCTA:
                .action("use card CTA")
            case .lockCardCTA:
                .action("Lock CTA")
            case .reportLostCTA:
                .action("report lost CTA click")
            case .removeCardCTA:
                .action("remove card CTA click")
            }
        }

        var pageName: String {
            "Gift card detail"
        }

        var properties: [AnalyticsIdentifier: any Codable]? {
            switch self {
            case .homeScreenViewed:
                [.AAnalyticsUri: "Gift card home"]
            case .useCardCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Gift card detail|use card CTA"]
            case .lockCardCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Gift card detail|lock card CTA"]
            case .reportLostCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Gift card detail| report lost CTA"]
            case .removeCardCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Gift card detail| remove card CTA"]
            }
        }
    }
    
    // gift card home over view
    enum GiftCardHomepage: AnalyticsEvent {
        /// PV / guest landing on the page
        case screenViewed
        /// blank state add gift card button
        case addCardButtonCTA
        /// toolbar add gift card icon
        case addCardIconCTA
        /// buy gift card section
        case purchaseCardCTA
        /// FAQ question tap
        case faqCTA
        /// fold/unfold card cover
        case hideUnhideCTA
        /// tap card cover to open detail
        case cardCoverClick

        var type: AnalyticsEventType {
            switch self {
            case .screenViewed:
                .state
            case .addCardButtonCTA:
                .action("Add a card button CTA")
            case .addCardIconCTA:
                .action("Add a card icon CTA")
            case .purchaseCardCTA:
                .action("Purchase card CTA")
            case .faqCTA:
                .action("FAQ CTA")
            case .hideUnhideCTA:
                .action("hide/unhide CTA")
            case .cardCoverClick:
                .action("card cover click")
            }
        }

        var pageName: String {
            "Gift card homepage"
        }

        var properties: [AnalyticsIdentifier: any Codable]? {
            switch self {
            case .screenViewed:
                nil
            case .addCardButtonCTA, .addCardIconCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Gift card home|Add a card CTA"]
            case .purchaseCardCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Gift card home|Purchase card CTA"]
            case .faqCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Gift card home|FAQ CTA"]
            case .hideUnhideCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Gift card home|hide/unhide CTA"]
            case .cardCoverClick:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Gift card home|card cover click"]
            }
        }
    }
}
